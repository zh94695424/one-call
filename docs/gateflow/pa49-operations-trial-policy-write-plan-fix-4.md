# PA49 Operations Trial-Policy Write — Plan Fix 4

## Custody And Exit

- Task: `pa49-trial-policy-write-plan-fix4-gpt-20261204-01`; date: 2026-12-04, Asia/Shanghai.
- Provider/runtime: OpenAI / Codex CLI / GPT. Control's routing declaration is not independent attestation of this session's serving model/tier.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`.
- Read-only resolved input HEAD: `ea34ee9c09f3dfea040579950fab2cfd154642a3`. No commit or tested implementation SHA is produced.
- Exit `0` means the bounded plan/documentation task and static checks complete, not plan acceptance, implementation authorization, M1/M2 acceptance or runtime compatibility success.
- Read the complete PA49 Control checkpoint through the confirmed 2026-12-04 extension, cumulative plan/fixes, eight original/re-review artifacts, cumulative implementation and M1 blocker/evidence reports, current dirty implementation intent and existing activation/policy/contract sources. Earlier accepted dispositions are preserved; they do not accept this revised scope/checkpoint.
- Exactly two authored repository paths: `docs/gateflow/pa49-operations-trial-policy-write-plan.md` and this new report. Existing dirty partial implementation paths, draft V022 and known wrong binder import remain unchanged. No actual source/test/OpenAPI/config/migration/README/Control/review edit.

## Input And Output Hashes

Hashes are SHA256 of actual filesystem bytes; no normalization is silently substituted for custody. The report's own hash is calculated after its final write and returned separately, not embedded recursively.

| Artifact | SHA256 |
| --- | --- |
| Input cumulative plan, 111,985 bytes | `ef71ebc2105b9ec94c2d7adec448af2266fc740843b55eaf2f96bf164df1ec26` |
| Output cumulative plan, 137,189 bytes / 682 lines | `fab88a8d408ac38147f48e2cd73b9b047ec3fc9b3ab6c962ac96dd5955981815` |
| Full input Control, unchanged | `bc08d074731874b5e8125e7711d577063dd288e5172e4c47398395f107b2d33a` |
| Current implementation/blocker report, unchanged | `4d05a47386f5c5f39d64bb1c0b350c21aa3acad43f64ee1793b9fb3b2eb71502` |
| Current M1 evidence report, unchanged | `42bc7f0486b001c21d85ca0c5a21fb9668220ab5e33e497115e11c9f378f76de` |
| Local fix-1 artifact, unchanged | `1bfbee8c24b130a7140f0b8eb1a9252ad3f5b9ea7278ccf0f484d86a04cf9d54` |
| Local fix-2 artifact, unchanged | `00fdfff3b6293acd8878d969207f13deee7e2449e1416f3fd4627fd63c7b491c` |
| Local fix-3 artifact, unchanged | `25551c205001645da1345ed1eeb2e1630f44f01be470065f1bad299db019cb18` |
| Existing OpenAPI raw, unchanged | `0ef64251846ce6f23e136bdcaa39e45a6cc9d54d5f86470b8589d8d14fc94c68` |
| Existing OpenAPI LF, unchanged | `ce8de66d9bbc3c3e2fbbc6469f146e6d7e9b58223d3fd7c2187e95c26a6e7e30` |

Plain Git cannot resolve the existing Windows `.git` pointer. Read-only inspection uses `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call30`, `GIT_COMMON_DIR=/mnt/d/codex-call/.git` and the explicit worktree. No Git configuration/metadata repair, staging or private `.codex` access/change occurred. Existing autocrlf warnings do not constitute a source rewrite; raw before/after hashes control preservation.

## Plan-Level Closure

These are author-level bounded changes for fresh independent A/B plan re-review, not acceptance or an executed fix of the dirty implementation.

| Requirement / finding | Revised plan closure |
| --- | --- |
| `PA49-IMPL-BLOCK-04`, confirmed metadata source | §§1/4.2 require client-supplied promptVersion/contentSha256 on create and replace; fixed server policyCode FIRST-TRIAL is not input. Former three-field bodies now fail422. No dual contract, legacy copying, fallback or derivation from versionNo/H. |
| Exact prompt/hash validation | §4.2 supplies exact future inline YAML properties/required sets, closed binder semantics and independent vectors. Prompt is nonblank UTF-8,1–64 code points, no NUL/unpaired surrogate; no normalization/trim. Content is exactly lowercase64-hex, with minLength=maxLength64 as well as regex so a trailing newline cannot be accepted by anchor semantics. Unknown fields and policyCode input fail422. |
| Canonical storage/integrity/replay | §4.3 fixes closed seven-key S, UTF-16 key ordering/UTF-8 canonical bytes, metadata-inclusive H and eight-key P in existing snapshot JSON. Relational agreement, independent H recomputation and exact metadata precede replay/publication/recovery. Changed create metadata conflicts; valid replacement changes one revision; published metadata is immutable. No column/V022 privilege growth. |
| Existing activation acceptance/refusal | §4.4 leaves ActivationTrialPolicySnapshot/DefaultActivationTrialService/activation command/issuance production bytes unchanged: direct published snapshot metadata already loads correctly. Required future HTTP ADMIN create→optional replace→publish→real customer activation proof checks exact metadata success, each well-formed changed tuple→409 CONSENT_REQUIRED/no writes or issuance, exact activation replay and changed-event metadata refusal. Existing parser tests gain grouped canonical and negative cases without fallback. |
| No false hash-verification claim | §4.4 explicitly distinguishes PA49 owner hash recomputation from existing activation parser's H-format check. Consistently rehashed test-only corruption still cannot satisfy an old consent tuple; it is not document-provenance proof or a new activation integrity subsystem. Runtime role published tamper is denied; admin-only corruption is isolated test setup. |
| Exact API/contract/client amendment | §§4.2/7.5.2 authorize later edits only to the two request schemas and matching contract-rules/client-compat checks/fixtures. Both Draft and State retain their exact nine-key response/required sets, explicit nulls and no metadata echo. Publish/disable, routes, errors and catalog remain frozen. Existing price/currency negative fixtures must supply metadata so they still fail for their intended reason. |
| Newly affected frozen OpenAPI byte oracles | §7.5.2 enumerates all sixteen Java digest owners and both IVR verifier families. Preserve historical raw/LF constants/maps via exact inverse of the two approved amendments, independently pin complete current YAML and require all current/inverse/tamper proofs. No global hash refresh, permissive regex stripping, absent metadata acceptance or checking only historical projection. |
| Accepted implementation blockers/precedence | §§1/4.2/7.5.3 incorporate Control's exact-route404/auth401, structural422, current-role403, post-authority target404 precedence; ModuleBoundary exact3→5 assertion; PA44 canonical POST401/Bearer-only maintenance; both IVR historical V022 exclusions. No unrelated assertions or method identities change. |
| Prior findings and obligations | §§5–6, new-file allocations and original method allocation table are preserved. V022 +4 only, M1 independent disposition, NOT VALID legacy census, IAM audit+Outbox same-connection role/witness restoration, exact no-write recovery, fact redaction/dedupe and full validation remain binding. |

## Future Path And Test Ledger

- Four exact future implementation blocks:9 new production Java;10 new test/support Java plus1 V022;16 existing production/config/docs;66 existing test/support =102 distinct paths. This is not permission to edit them at this gate.
- Compared with fix-3's94, +2 carry already-authorized ModuleBoundary/PA44 web maintenance. +6 belong to this extension: `api/openapi/onecall-v1.openapi.yaml`, `api/openapi/contract-rules.mjs`, `api/openapi/client-compat.ts`, the existing `SharingQueryBoundaryTests`, `OperationsCatalogProductReadBoundaryTests` and `ActivationTrialServiceTests` paths. Exact full paths are in cumulative §§7.3–7.4. No new helper, parser production path, Java class or method identity.
- Baseline remains359/253 Java,24 resources/21 migrations, unit145/1304, IT54/826, annotation lines2131, POM54. Task-entry dirty source is368/253 Java,25 resources/22 migration files; tests/POM have not advanced. File presence is not a migrated database or tested implementation.
- Proposed totals remain368/263 Java,25 resources/22 migrations; unit151/1360, IT57/856;208 classes/2216 actual methods, annotation lines2217, POM57. Six new unit classes allocate56 and three IT classes30 methods,86 total. All new metadata/compatibility assertions are grouped within the same meaningful allocation; existing test identities remain unchanged.
- Main latest manifest remains393; historical variants388/389. Monitored ACL450 stays450, customer92, graph7 logins/12 memberships/8 Operations SET edges, with an independently measured entitlement +4 column delta only. No audit/Outbox grant or extra policy metadata column.
- Docs14/docs15 retain all raw prefix bytes and the eight-owner independent suffix protocol; actual suffix pins await reviewed implementation bytes. README/runbook preserve historical21/450/20/449/92 and PA36 body/one marker/four consumers; separate current22/450 overlay remains mandatory. Both IVR historical filters exclude V022 with V019–V021 and retain exact18-migration history while latest advances22.

## Static Validation

Only read-only local inspection and static scope/hash/arithmetic/OpenAPI consistency checks ran. Python parsed YAML/XML and simulated the proposed amendment in memory; Node evaluated the planned string regex vectors only. No existing contract suite, generated client, Java test, Maven/npm build, container/database, network or hosted gate ran.

| Check actually performed | Result |
| --- | --- |
| Before/after SHA256 custody of2,806 tracked/untracked regular paths, excluding pre-existing private .codex | PASS: only cumulative plan changed among existing files; other2,805 remain identical, including all dirty partial implementation files, V001–V022 draft, Control/reviews/fixes/reports and actual API files. Sole new authored repository file is this report; no staged delta. |
| Exact path/existence/duplicate ledger | PASS: blocks9/11/16/66;102 unique paths; all82 existing future paths exist. Sixteen OpenAPI whole-file digest owners match source and are enrolled, including both newly required owners. |
| Prior-design preservation | PASS: cumulative §§5–6 unchanged; new Java/migration allocation blocks unchanged; original test allocation table unchanged; original implementation validation command body retained. |
| Independent Java/test/POM scan and arithmetic | PASS: observed dirty368/253,25/22; unchanged unit145/1304,IT54/826,annotations2131,POM54. Proposed151/1360+57/856=208/2216,annotations2217,POM57,Java368/263,manifest393; no runtime/XML evidence inferred. |
| Static ACL/graph reconciliation | PASS:450+0=450/customer92/+4-only/7–12–8 retained; no effective-database-privilege claim. |
| Existing OpenAPI raw/LF hash and parsed contract | PASS: historical pins above; exact create/replace old three-key schemas and unchanged nine-key Draft/State sets verified independently from YAML. |
| In-memory proposed OpenAPI semantic diff | PASS: exactly two schemas gain the two required constrained strings, closed five-key sets, no policyCode input; all other schemas/routes/responses semantically identical. Actual YAML remains untouched. |
| In-memory current/inverse byte custody | PASS: exact historical LF and raw CRLF bytes recovered by strict inverse; complete proposed LF/CRLF positives pass independent simulation pins. Seven old/missing/duplicate/prompt/hash/trailing/unrelated tamper cases reject. Simulation pins are not actual implementation contract pins. |
| Contract/client source consistency | PASS static: both draft maps, current mutation infrastructure and all named positive/price/currency client fixture sites exist; revised plan enrolls them and requires missing/null/type/unknown/pattern/response negatives. Rules/client tests are not executed or claimed updated. |
| Planned metadata pattern vectors | PASS static: prompt6 positive/6 negative regex cases; content1 positive/6 negative including trailing newline. UTF-8/code-point/binder/HTTP enforcement remains future runtime evidence. |
| Canonical S/H and exact metadata distinctions | PASS static: seven-key golden below; changed prompt, changed content and NFC/NFD variants give five distinct H values. No actual writer/parser/activation test was run. |
| Existing activation direct-read/compare chain | PASS source-only: parser root fields, actual stored snapshot pass-through and exact code/version/prompt/content comparisons exist; no fallback/consumer edit proposed. Real PA49-created policy activation remains a required unrun M2 proof. |
| Docs14/docs15 custody | PASS: historical raw/LF hashes match cumulative §7.5.1 and both actual files still have zero PA49 markers; no historical hash refresh or overlay authored. |
| Markdown hygiene, hashes and Git whitespace | PASS: final newline/balanced fences/no trailing whitespace and exact authored scope; Git diff --check. No source line-ending conversion or Git repair. |

The first static schema-count assertion caught an author-added mistaken ten-key State description: the actual frozen State has nine keys, as does Draft. The plan wording and temporary checker were corrected to the actual schema; no API/response file was changed. No initial failure is represented as a runtime test result.

Independent synthetic canonical vector (version1/seconds60/days1, promptVersion `prompt-α-😀`, contentSha256 `a` repeated64):

```json
{"campaign_key":"FIRST-TRIAL","contentSha256":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","granted_seconds":60,"policyCode":"FIRST-TRIAL","promptVersion":"prompt-α-😀","valid_days":1,"version_no":1}
```

H of the exact UTF-8 JSON above, excluding the code-fence newline, is `c5e766550c71f515390de789bfa000e6fdf8f633b072498e82ef087690f81307`. Prompt `prompt-β-😀` changes H to `8282e4965b719ffeab74831dddf0b6691444ae69795e68bbde871129035a0a50`; content `b` repeated64 changes H to `45058983d14bc7922945b97b8d341c2c0b897e921e748b53833972fe8566647d`. Prompt NFC `é` gives `a188e07a7104047b299f18adb1e15e918e1ff0caaf7d5a9d05064ee9e03e4a1c`; NFD `e`+U+0301 gives `6f8c4ea7e403efda3378751a4e36fefe6e3f05df8193e57e434b12998765a4ee`. These are static synthetic identity vectors, not production prompt defaults, provenance or runtime success.

## Residuals And Stop

- Controller: fresh independent targeted A/B plan re-review and disposition are next, not performed/requested here. This revision does not inherit prior-scope acceptance. Later implementation dispatch must assign report/M1 custody and reviewed current-YAML/overlay-pin ownership before evidence acceptance.
- API/Test/Entitlement: actual schema/binder/contract/client/current+inverse oracle implementation, exact response preservation, metadata-bound canonical writer and real HTTP create/publish→activation success/refusal/replay/tamper proof are unimplemented/unrun obligations. If another unavoidable path or meaningful test allocation is needed, stop for adjudication rather than weaken closed oracles.
- Existing partial implementation: known wrong binder import, absent new tests/enrollment/overlays/provisioning, incomplete M1/M2 and blocked Docker access remain disclosed. Linux Java/Maven discovery is recorded in prior reports, not rerun or contradicted; no partial source was repaired or validated as capability.
- Database/Data Integrity/Security: V022 minimality/upgrade/fresh22/failed-upgrade rollback, NOT VALID legacy census, effective +4 amplification/unchanged450 graph, unchanged issuer and application rollback retaining V022 still need real independent evidence and later real-data ownership. No new privilege is authorized if a test fails.
- IAM/transactions: post-read revocation window, physical-connection role restoration, real commit-ack fault/zero-duplicate proof and bounded no-write recovery may still yield conflict/stale/503; no resend or durable exactly-once request guarantee.
- Consent provenance/SRE/Platform: supplied contentSha256 is identity, not a new server-verified document repository. Production monitoring/retention/scale, real credentials/providers, deployment and live acceptance remain deferred. No new blocking product-default question was introduced; actual evidence and governance gates remain open.

Stop after these two documentation paths and static validation, before fresh A/B re-review. No actual source/test/OpenAPI edit, suite/build/generation, migration/database/container execution, agent/reviewer dispatch, stage/commit/push/PR/merge/approval/ready/reviewer request/external comment/issue mutation or Control edit occurred. **Plan acceptance and activation/runtime success are not claimed.**
