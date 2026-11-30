# PA45 Operations Audit Read Foundation — Implementation Evidence

- **Task label:** `pa45-audit-read-implementation-qwen4max-20261130-01`
- **Gate:** `implementation S1`
- **Work unit:** `PA45-operations-audit-read-foundation`
- **Slice:** `pa45-audit-read-end-to-end` (exactly one end-to-end slice)
- **Runtime/provider:** Codex runner / Qwen4 Max `qwen4max`
- **Accepted-plan checkpoint HEAD / baseline:** `e4d9e473b36e94246ae719aecb263242dd3d16d9`
- **Product baseline source:** merged `main` `723ed5549446bb450244a45c7f98dc20db7692fd`
- **Binding plan:** `docs/gateflow/pa45-operations-audit-read-foundation-plan.md` (LF SHA256 `ec0f61e7d2fd39bc79af57330a08923da0089f92f8e10f6305ae4dfd2c891daf`), plan fix `docs/gateflow/pa45-operations-audit-read-foundation-plan-fix-1.md`, all four plan-review/re-review artifacts, frozen design docs, OpenAPI, V001–V020 and current Operations code/tests were read before implementation.
- **Branch:** working worktree `codex-call` (no commit/stage/push/PR/review action performed; stopped before code review).

## 1. Scope and boundary

Exactly the 40 allowlist paths in plan §11 (items 1–40) were created/modified, plus this one evidence artifact. No other repository path was changed. No Control, accepted plan/fix, existing review, frozen OpenAPI, V001–V020, PA25 script, docs/17 or runbook byte was modified. No migration/grant/role/schema/pool/index/ACL/OpenAPI change; no audit mutation; no filter/search/export/live-tail/detail route; no raw snapshot/request_id/credential/provider/recording output; no unrelated refactor or UI/cache/read model. The ERROR-dispatch branch of `OperationsBoundaryFilter` and the customer baseline are byte-frozen.

## 2. Changed paths (exactly 40) with raw + canonical-LF SHA256

Hashes are measured from the final working-tree bytes. "Raw" is the SHA256 of the file as checked out (CRLF where present); "Canonical-LF" is the SHA256 after `\r\n`→`\n` normalization (the representation the guards pin).

| # | Path | Raw SHA256 | Canonical-LF SHA256 |
| --- | --- | --- | --- |
| 1 | `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java` | `f448c22f63c38717c6ee3fbba599e76e37ae7c48c6584e61bff1403e169e8f49` | `f448c22f63c38717c6ee3fbba599e76e37ae7c48c6584e61bff1403e169e8f49` |
| 2 | `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadPorts.java` | `a24419ba121a1abf5b62a5a85132edd2411b3ad334525453d73776f6729df95c` | `a24419ba121a1abf5b62a5a85132edd2411b3ad334525453d73776f6729df95c` |
| 3 | `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadRequest.java` | `6afac49287ba0e9bd02497e3345b847132fb3848d541baed4a81164b9f26a189` | `6afac49287ba0e9bd02497e3345b847132fb3848d541baed4a81164b9f26a189` |
| 4 | `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditCursorCodec.java` | `659d97297bb5ba0dd4ab043d771d002b63b8609d864d9ede6e5180d1a7eaa284` | `659d97297bb5ba0dd4ab043d771d002b63b8609d864d9ede6e5180d1a7eaa284` |
| 5 | `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java` | `2e9286800f2e60b91ff79b796869c62fdf93a7ea1df6c15a2051454888172335` | `2e9286800f2e60b91ff79b796869c62fdf93a7ea1df6c15a2051454888172335` |
| 6 | `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java` | `9a8809126c5f926e9ec4693ee2420b0da61f39666f676bdc11f99c8360771475` | `9a8809126c5f926e9ec4693ee2420b0da61f39666f676bdc11f99c8360771475` |
| 7 | `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java` | `9649fd79d9d9d1d6a367a080c89b38832a159bd6615ea5482a371a23def6a65a` | `9649fd79d9d9d1d6a367a080c89b38832a159bd6615ea5482a371a23def6a65a` |
| 8 | `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditReader.java` | `acdf62bef6175b8cb0940b4eaf9e699b50cccb41338f8c9562ef7440e8be368f` | `acdf62bef6175b8cb0940b4eaf9e699b50cccb41338f8c9562ef7440e8be368f` |
| 9 | `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsReadContext.java` | `f0026d512f2f907b33bfa29e9aa259c7882a125c02cd7066455b02d5a860c9b7` | `30d63b98111356ba4a5063fd65172a93e7141bd457f3230e1fca7e397cc42fb4` |
| 10 | `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java` | `f9fc45bf39af1e74009df9e8901853ed27638531532a622ec606f8dcbdbdc502` | `f7dd06c9f32f247d64598286d7debae115e13a98b9b9b027c57da0f7258b9dee` |
| 11 | `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | `b90112f545ea8a0f0320d2d99e9e1a7a870b9cdf05ec982b3677dfc10579a225` | `4caa0f9d04b89ceb4857bb7d228ab91d7ad6f5fc5dff9e740318d8f55b8465b4` |
| 12 | `backend/src/main/java/com/onecall/core/operations_audit/package-info.java` | `efc8fe3444a7ea7cfeda704e38fcaa7b6b719d4aa045eef7d1230e8cdac7323e` | `efc8fe3444a7ea7cfeda704e38fcaa7b6b719d4aa045eef7d1230e8cdac7323e` |
| 13 | `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadRequestTests.java` | `5d3418c53bd10111a92288486fbee68ba5e58cfc205ebf777cd850f55459df95` | `5d3418c53bd10111a92288486fbee68ba5e58cfc205ebf777cd850f55459df95` |
| 14 | `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditCursorCodecTests.java` | `f0627a7d4fa1274e0cb8809ea6b9ddaf947bbec3623eca9bb5acc47dae054bdc` | `f0627a7d4fa1274e0cb8809ea6b9ddaf947bbec3623eca9bb5acc47dae054bdc` |
| 15 | `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadServiceTests.java` | `a6b0fdef29edcf0c9861c1713f3c33690bc48873744b1329a4a317df17741932` | `a6b0fdef29edcf0c9861c1713f3c33690bc48873744b1329a4a317df17741932` |
| 16 | `backend/src/test/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditReaderTests.java` | `7a2393d7dfbce26e0e92764c4d995f97ba1b8f47db393db3d7f9c0caf13ad6cb` | `7a2393d7dfbce26e0e92764c4d995f97ba1b8f47db393db3d7f9c0caf13ad6cb` |
| 17 | `backend/src/test/java/com/onecall/archtests/OperationsAuditReadWebTests.java` | `a423c699253d6fa5aacfdc2540e495f340fe58befd128564295da36413ce714c` | `a423c699253d6fa5aacfdc2540e495f340fe58befd128564295da36413ce714c` |
| 18 | `backend/src/test/java/com/onecall/archtests/OperationsAuditReadConfigurationTests.java` | `df638254d1a28739f21c8958527d66b605b3bc112f66174ae61646a20c42ed52` | `df638254d1a28739f21c8958527d66b605b3bc112f66174ae61646a20c42ed52` |
| 19 | `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java` | `da9e33512c9ed61ed3bbd5f7d34fbd62ba44dbf18b45e2f2ac86ea3a1731e8d9` | `da9e33512c9ed61ed3bbd5f7d34fbd62ba44dbf18b45e2f2ac86ea3a1731e8d9` |
| 20 | `backend/src/test/java/com/onecall/archtests/container/OperationsAuditFactsReadIT.java` | `c79a42bb5d80303b1a163ce70f91e870b5ce3470042a84f00dd07edca35e050f` | `c79a42bb5d80303b1a163ce70f91e870b5ce3470042a84f00dd07edca35e050f` |
| 21 | `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java` | `d7c54665aae78594b0adcd513907a10853d768894abab9febaaa90c5927791fd` | `d7c54665aae78594b0adcd513907a10853d768894abab9febaaa90c5927791fd` |
| 22 | `backend/src/test/java/com/onecall/archtests/operations/OperationsAuditReadTestProviders.java` | `7246fefef51fdd97e2c74b1dabe8e051019506d36c99f767b88f93f31513adef` | `7246fefef51fdd97e2c74b1dabe8e051019506d36c99f767b88f93f31513adef` |
| 23 | `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadFixture.java` | `b38734ce92b512afcc0991e4bf224f2d303583e70e305d24c4ef15f85861f7d4` | `b38734ce92b512afcc0991e4bf224f2d303583e70e305d24c4ef15f85861f7d4` |
| 24 | `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | `bdca2f6bbddc03002ca86595ec2218cbbea36552b41e34c5ad8e3b75822fd54d` | `388f2601152352f8556f5cc6f87b0f8ddeb6b4f3282e6d9d29741e405336a2a2` |
| 25 | `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` | `a0e3e47b435f1883d56b8c583b78004af32a46e4976e51f742d44bbc92f8f392` | `37d170a86d87e61602b7c132938022cb5261e652e6ab42f8e75a0b5d6d00c401` |
| 26 | `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java` | `15a8e3f5af6ee0220500311972a5cb7fc7a4debdc69b8e544727bef88304d114` | `e54cf440b6e23aca1081b898164a82ef3d0e7499af06d441dbfda11950b21f1d` |
| 27 | `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | `b43cf2051314e6fcfd3ac96e6643c4834e0766a9aa5ed3926c506751a318bae1` | `ab42ca9c1d06f454c44e7dca7a2ad6db797e035dfd7b8d67d6516463775dd2f5` |
| 28 | `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | `292b652972fc072a44e8612cdb967e82fda0e88552e3623f6fe5d826e8a44017` | `ac6d3f755e130e95460ece3927c4ddcb21c9b6b5f948b09571d0ff28453dcb67` |
| 29 | `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `8d930123e87141729414e4e1bad8a99991b4aa071a983b3a36a0c3b9f9679838` | `a50f3ba07249451f0374fea9da8b863f0f08d34afc4cd8937ad888f2be494854` |
| 30 | `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `2753950b4010a921b5e26e5d885a3bb026edaef95621c4d050a0d7464de5bb9a` | `cf8a3984d50c5fc7b15e5c8b9b55c9287cffc53f4e4a1712e200b58cedd3d37d` |
| 31 | `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `bb792f4c182ca54c5c2e8634b3f64bb21b99d6181d57c5e3d19d115931596d46` | `d50c908f49eb3ff0349b4bd4e6c849ea4ff9cdcaa976d63bf08155a58593f846` |
| 32 | `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `092cd260349513879be26e9de6e61373981ec9d081342682a224589f3ef94e60` | `f12e5d5525f67f2031dd9a3066817b8fe38833c65f1fd95b7d55c6a1f022ba49` |
| 33 | `backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java` | `cf0aa05c779175d8882e92695101ffbb56acaf13d3cc35a76ce02048b9ba987b` | `a03ebb961d2de471b50c490ffe4118d9c1844ddf57d09a7667cbc262873cfa6a` |
| 34 | `backend/src/test/java/com/onecall/archtests/OperationsCatalogProductReadConfigurationTests.java` | `5b24466f2b5cc7b3bc3f41e6062b7ba720dcd871efe8055211e051b6b1c0b85f` | `f991cbc9e18cfcff09777302d5d43e1fbccec38e416febf9e1382d1bab080e94` |
| 35 | `backend/src/test/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadServiceTests.java` | `a2d81f9b2d6b29ee778b5f18ca0d261a2354700bba2e521d1484a0ece5377f40` | `ccea75ee90d7cc0ff861b3ac2d65efcf11a9db7ef23851dea0fe9b2bff6f2c1b` |
| 36 | `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java` | `7e4e82667a2db7b322ad6dd533a1e0fe1dedf1d4f757ab7ca197de88c8a8d16b` | `85e02655bc67a915f39ab51c77cd07bcb6c7ad0a8e631d894abf6b4628339a9b` |
| 37 | `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java` | `ade6f283c870d5259aaae10c6eae4afa3005c19267b6349d1cea849a923d4387` | `5f4b1a6f4c14ee55f13924b2e6a3f864057c5dba30e0e6f5434186f7997b74c3` |
| 38 | `.github/workflows/ci.yml` | `e3c1e2b6c1ec69d9bb550b8d46c60ec58155441d948c506df5e613c57744e11b` | `2de641ac7bdcc52177586e2fb30e9a0937eca2a3d9bccaa123b707181dd82f0f` |
| 39 | `backend/pom.xml` | `f7812acbe3f86e723b9e048af4b509403475c497ed0e3d37f5ad125950132b3f` | `01e3e5b589671340dc8c3263fe43d9ca59b5d129bff67f0cee1c5bf24d209775` |
| 40 | `backend/README.md` | `9bb39fad758b431c1e241711e2a4c984007abfada4203355ae20647f7dc9031c` | `7fe99d5f8a605ee75380c91fde1c4bb750a5c1b97c186e5e8cbe8829c85f0239` |

## 3. Measured inventory and re-pinned hashes (from final bytes)

| Quantity | Measured value |
| --- | --- |
| Production Java files (`src/main/java`) | 357 |
| Test Java files (`src/test/java`) | 250 |
| Main resources files | 23 |
| Main total (production + resources) | 380 |
| Aggregate manifest excl. V019/V020 | 378 |
| Aggregate manifest excl. V018/V019/V020 | 377 |
| Discovered Modulith directed edges | 15 |
| `OperationsReadContext.Role` values | 7 (SUBJECT, ACTIVATION, TRIAL, EVIDENCE, ORDER, IVR, AUDIT) |
| Surefire unit classes / methods | 144 / 1282 |
| Failsafe IT classes / methods | 52 / 798 |
| Combined ordinary methods | 2080 |
| `@Test` annotation lines | 2081 (one historical comment line) |
| POM failsafe includes | 52 |

Re-pinned hashes (measured with the existing guard algorithms):

- Main manifest excl. V019/V020 (378 entries): `e9c1923e370bb9285ba628af93bd73ce8e4ab16a122cb5d00ccd2620b05a7ccc`
- Main manifest all (380 entries): `0052524fe00d207fc7afe53fa1c4ba1507fafa11ddc68de4bd42da9b7ace32c3`
- Main manifest excl. V018/V019/V020 (377 entries): `d97e5e1bd25dedc353f572df1ae75ad553499d5259eac5bd9f9ded60ffedcb31`
- Test method-identity-set digest (TreeSet of `fqcn#method`): `8b30ac7227d11541c6f46f617db570e291499ca7464c7c0f656490f43f59a755`
- `OperationsBoundaryFilter` no-error variant LF SHA256: `41725ba42a09caa0f2de926ee4d335f804e8fcdc63f8fa852b99b0578ab48007`
- `OperationsBoundaryFilter` probe-required-error variant LF SHA256 (= current file LF): `f7dd06c9f32f247d64598286d7debae115e13a98b9b9b027c57da0f7258b9dee`
- `OperationsReadContext.java` canonical-LF SHA256: `30d63b98111356ba4a5063fd65172a93e7141bd457f3230e1fca7e397cc42fb4`
- `backend/README.md` canonical-LF SHA256: `7fe99d5f8a605ee75380c91fde1c4bb750a5c1b97c186e5e8cbe8829c85f0239`
- 28-entry current-pin composite SHA256: `2525cc6c67c24c5359e754a5d7963a20d154b10d66d858ade1e18d963861aad0`

Frozen values preserved (re-verified, unchanged): customer baseline `4c254b856c643f13a6f5f2172ecd16707daaa36f4e5a1e3f8e675657bf37e237`; historical 27-pin composite `738652e487145167e32c07fc315ed0bb2dbdf4f4f4e2295712eb11a4b57cb75e`; README historical body `fb6ab282e38c7a308ad963b9481a856682dd488ff30cc8eb412ab80f55fb3beb`; OpenAPI `ce8de66d…`; PA25 `798c586a…`; docs/17 `9f5590b0…`; runbook `71e1943d…`; V001–V020 bytes and signed Flyway checksums.

Inventory arithmetic: production 349→357 (+8 new production files), test 239→250 (+11 new test files), main total 372→380, aggregates 370→378 and 369→377, edges 14→15 (one new `operations_audit -> operations_iam`), Role 6→7, unit 137/1241→144/1282 (+7 classes / +41 methods), IT 50/785→52/798 (+2 classes / +13 methods), annotations 2027→2081, POM 50→52. Unit method subtotal 4+6+15+2+6+2+6 = 41; IT subtotal 9+4 = 13.

## 4. Validation commands and exact results

1. **Focused unit/boundary loop (plan §12.4, includes every breaking unit guard):**
   `./mvnw -B -ntp -Dtest=OperationsAuditReadRequestTests,OperationsAuditCursorCodecTests,OperationsAuditReadServiceTests,JooqOperationsAuditReaderTests,OperationsAuditReadWebTests,OperationsAuditReadConfigurationTests,OperationsAuditReadBoundaryTests,OperationsSubjectReadServiceTests,OperationsCatalogProductReadConfigurationTests,ModuleBoundaryTests,OperationsIvrSessionReadBoundaryTests,OperationsTrialPolicyReadBoundaryTests,OperationsOrderReadBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests test`
   Result: **BUILD SUCCESS — Tests run: 139, Failures: 0, Errors: 0, Skipped: 0** (19 classes: 7 new unit suites = 41 methods + 12 breaking guards = 98 methods).

2. **Full clean container + module + inventory gate:**
   `./mvnw -B -ntp -Pcontainer-smoke clean verify`
   Result: **BUILD SUCCESS (EXIT=0; Total time 01:18 h)** — Surefire `Tests run: 1282, Failures: 0, Errors: 0, Skipped: 0`; Failsafe `Tests run: 798, Failures: 0, Errors: 0, Skipped: 0` (144 unit + 52 IT classes = 196; 2080 ordinary methods; 2081 annotation lines; POM 52 includes). PostgreSQL 16.16 testcontainers; zero skips/errors/failures. Key IT results: `CustomerCatalogOfferReadPrivilegesIT` 16/0/0/0 (item-36 six-role edit), `OperationsAuditFactsReadIT` 9/0/0/0, `OperationsAuditReadRoleLeastPrivilegeIT` 4/0/0/0, `OperationsIvrSessionReadsIT` 24/0/0/0 (README/composite re-pin).

3. **OpenAPI contract regression:**
   `cd api/openapi && npm ci && npm run check:s3`
   Result: **EXIT=0 — PASS check-doc-map (s3); operations=49 (customer 18 / operations 21 / ivr 6 / public-share 3 / provider-callback 1); doc_missing=0 doc_extra=0; a0_catalog=44; duplicate_operation_ids=0.** OpenAPI bytes unchanged.

All validation ran with the Linux JDK 21 toolchain (`JAVA_HOME=/opt/jdk21`, `PATH=/opt/jdk21/bin:$PATH`) against PostgreSQL 16 testcontainers, matching the accepted PA45A precedent. Zero skips/errors/failures across the focused loop and the full gate.

## 5. Success-signal evidence mapping (plan §1 items 1–7)

1. **Exact frozen projection / closed snapshots / bounded revision / no raw leak:** `OperationsAuditReadBoundaryTests.frozenOpenApiPropertiesRequiredSetsAndMigrationsRemainExact`, `namedInterfacePortAndExactResponseRecordsAreFrozen`; `OperationsAuditReadServiceTests.activeAdminAndOpsUseCurrentRowAndExactProjection`, `snapshotRevisionIsBoundedToIntegerDomainAndOutOfRangeProjectsNull`; `OperationsAuditFactsReadIT.bothEmployeeRolesReadExactProjectionAndCurrentAuthority` (assertFactKeys vs frozen OpenAPI), `requestIdCanaryNeverAppearsAndRawSnapshotsAreNeverReturned`.
2. **cursor+limit only; stable keyset; cross-page tie-break; tail matrix:** `OperationsAuditReadRequestTests.defaultsBoundsAndCardinalityAreExact`, `malformedLimitBeatsCursorAndUnknownKeysAreNotFilters`; `OperationsAuditReadServiceTests.sameOccurredAtUuidTieBreakAndStrictOrderUseUnsignedFakeFacts`, `tailMatrixPinsNextCursorAndHasMoreForEmptyBelowEqualAndAboveLimit`, `sentinelOnlyDeterminesOrderingAndHasMore`; `OperationsAuditFactsReadIT.equalOccurredAtGroupCrossesPageBoundaryWithUnsignedUuidTieBreak`, `tailMatrixAndProjectionClassesAreExactOnPostgres16`, `cursorPagingRemainsStableAcrossLimitAndEmployeeChanges`.
3. **Cursor binding/tamper rejection; filterless digest seam:** `OperationsAuditCursorCodecTests.authenticatedRoundTripIsRandomizedOpaqueAndLimitIndependent`, `digestMismatchSeamIsFilterMismatchOnlyAfterAuthentication`, `structuralDigestGuardsRejectNullAndWrongLengthAtTheSeam`, `canonicalFrameAndAnchorValidationAreStrict`, `uuidSignBoundaryAnchorsRoundTripWithUnsignedOrdering`, `rotationRetainsOnlyExplicitKeysAndConfigurationFailsClosed`; `OperationsAuditFactsReadIT.authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing` (tamper/cross-endpoint 400).
4. **ADMIN/OPS current-row authority; trusted audience; deterministic precedence:** `OperationsAuditReadServiceTests.authorityPrecedesParsingPropertiesAndOwners`; `OperationsAuditReadWebTests.authenticationAuthorityAndValidationPrecedenceHaveExactMappings`, `rejectedRoutesAndMethodsNeverAuthenticateOrResolveAuditPorts`; `OperationsAuditFactsReadIT.bothEmployeeRolesReadExactProjectionAndCurrentAuthority`, `authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing`, `rejectedRoutesAndMethodsReturnGeneric404WithoutBusinessPorts`.
5. **Role/session/backend/pool restoration; zero writes on every path:** `OperationsAuditReadRoleLeastPrivilegeIT.provisionedLoginHasExactlyExistingSafeSetEdgesAndNoDirectObjectAccess`, `readOnlyTransactionDeniesWritesAndRowLocksWithoutPretendingOwnersAreReadOnly`, `auditScopeWitnessesOneReadOnlyRepeatableReadBackendAndRestoresAfterFailure`, `constraintsRejectImpossibleAuditFactsWithoutDisablingAnything`; `OperationsAuditReadServiceTests.transactionCompletionAndRoleCleanupOverrideDomainOrSuccess`; `OperationsAuditFactsReadIT.authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing` and `productionShapedNonProjectableSnapshotsProjectNullWithNoLeakOrWrite` (business + security inventory unchanged); `explainsActualPreparedQueryWithAuditScopedReadOnlyTransaction`.
6. **request_id canary never appears:** `OperationsAuditFactsReadIT.requestIdCanaryNeverAppearsAndRawSnapshotsAreNeverReturned` (seeded `PA45-REQ-CANARY-<uuid>`; asserted absent from every body/problem detail).
7. **A2 null projection; usable endpoint; traversal past non-projectable rows:** `OperationsAuditReadServiceTests.nonProjectableSnapshotsProjectToNullWithoutRawLeak`, `snapshotRevisionIsBoundedToIntegerDomainAndOutOfRangeProjectsNull`; `OperationsAuditFactsReadIT.productionShapedNonProjectableSnapshotsProjectNullWithNoLeakOrWrite` (real order/claim/purchase-consent zero-admitted shapes, array, enc-only, wrong-typed, out-of-Integer revision, JSON-null reasonCode shape; 200 on every in-range page; union of in-range pages equals all 12 in-range seeded rows; no raw/enc/canary leak; zero writes).

## 6. Finding status and residual-risk owners (plan §13)

Accepted prior-review findings → disposition:
- **PA45A-01 / B-F1 (allowlist incomplete / false-green focused loop):** accepted → addressed; the focused command includes every breaking unit guard, and the full gate proves the IT-only guards.
- **A-01 (wrong-typed/out-of-range admitted values reachable):** accepted → addressed by A2 projection + `snapshotRevisionIsBoundedToIntegerDomainAndOutOfRangeProjectsNull` and the N-series IT.
- **A-02 / B-F1 (historical Role.values() sweep breaks under AUDIT):** accepted → addressed by the item-36 six-role edit; compensating current-graph AUDIT proof cited below (R10).
- **B-F2 (uniform fail-closed-500 unusable on merged writers):** accepted → superseded by user-confirmed A2.
- **PA45A-04 (array→null misrepresentation / asymmetric policy):** accepted → resolved by explicit A2 null semantics (R6), not by pretending stored content is absent.
- **RR-B1..B6:** R8 (producer repair), R9 (write-capable principals), R10 (proof narrowing), R11 (key-ring sharing), R3/§11.4 (README re-pin coupling), R2 (index/tie-break cost) — dispositions as in plan §13.

Residual risks (classified, no new goal):
- **R1** ERROR-dispatch parity — deferred-with-owner → later Operations hardening.
- **R2** index/performance — covered by existing design (`ix_audit_occurred_at` + 2000ms statement timeout + bounded limit+1); tracked with production enablement.
- **R3** final inventory values — fixed in this slice by re-measurement (§3); fresh holder sweep returns an empty unlisted set.
- **R4** audit access-event conformance — deferred-with-owner → PA45/Security + later audit access-event persistence/database work unit (verbatim restatement §7).
- **R5** timestamp single-truth — deferred-with-owner → later Operations contract-hardening.
- **R6** A2 redacted information loss — accepted consequence, user-confirmed; owner PA45/Security; destination later access-event work unit.
- **R7** shared snapshot semantics — documentation-only; pool witness cited (`auditScopeWitnessesOneReadOnlyRepeatableReadBackendAndRestoresAfterFailure`).
- **R8** producer-side zero-admitted snapshots / absent repair — deferred-with-owner → PA45/Operations + later work unit.
- **R9** write-capable principal set — deferred-with-owner → PA45/Security + later work unit.
- **R10** historical security-proof narrowing — accepted, disclosed; compensating proof cited (§8).
- **R11** cursor key-ring sharing — accepted, documented; AAD triple isolation proven by codec tests.
- **R12** storage-legal scalar values outside the frozen API representation — deferred-with-owner; closes `CR-B-M01` (scalar analogue to the R6/R8/R9 storage classes). `audit.append_fact` can store `occurred_at` values outside the frozen API range because V001 has no range/precision CHECK on `occurred_at` (§9); the endpoint deliberately treats such an emitted row as the sanitized scalar 500 class (`INTERNAL`; never A2). The append-only table (row-level immutable trigger) has no in-slice repair path. An out-of-range **oldest** value makes only the affected tail page unavailable; an out-of-range **far-future** value sorts first under `occurredAt desc, auditId desc` and can make page one — effectively the endpoint — unavailable. The `append_fact` EXECUTE surface is broader than the seven roles previously enumerated (R9). Any Java UTF-16-vs-PostgreSQL character-length divergence belongs to the same storage-representation class. Owner: PA45/Security; destination: the later, separately confirmed audit access-event/remediation database work unit, which must decide a range/constraint or skip-and-flag policy. No behavior change in this slice and no production-readiness claim.
- **R13** unbounded jsonb width / Java parse cost — deferred-with-owner; carries `CR-B-L01` (resource-class companion to R2). A bounded row count (`limit+1`) can still carry unbounded `before_snapshot`/`after_snapshot` text; the reader materialises up to two snapshot texts per row and parses them while holding one of the four Operations read-pool connections. This is a latency/memory/pool-contention risk, not a correctness or leakage finding. Owner: PA45/Backend/Operations; destination: later read-path performance/resource hardening and production enablement.
- **R14** port-record stringification — deferred-with-owner; carries `CR-B-L02` (latent defense-in-depth). `OperationsAuditReadPorts.AuditFacts` and `OperationsAuditReadPorts.Anchor` use default record `toString()`, so a future diagnostic/logging path could print raw snapshot text. No current API, error, logging or test path emits it. Owner: PA45/Backend; destination: later logging/secret-hygiene hardening — add a redacted `toString()` and a regression assertion in that work unit.

## 7. Verbatim restatements

**Access-event deferral (R4):** "This zero-write slice does not implement `AUDIT_READ`, `AUDIT_READ_DENIED`, `SECURITY_SENSITIVE_READ` or `SECURITY_REDACTION_BLOCKED`; frozen docs/17 is unamended; conformance is deferred-with-owner to PA45/Security and a later, separately confirmed audit access-event persistence/database work unit; no production readiness is claimed."

**A2 null semantics:** "Under user-confirmed policy A2, SQL NULL projects to JSON null and any non-null stored snapshot that cannot form a valid non-null frozen `RedactedAuditSnapshot` — arrays, zero-admitted objects, wrong-typed admitted values, out-of-`Integer`-domain revisions — also projects to JSON null; null means either absent storage or no safely projectable redacted view; redacted information loss is accepted; no stored snapshot content is emitted and no access-event or remediation write occurs; audit-snapshot repair/migration is deferred-with-owner; no production readiness is claimed."

## 8. Compensating AUDIT proof (R10) and Role.values() holder dispositions

The item-36 edit narrows the historical 7-SET/11-edge pool sweep in `CustomerCatalogOfferReadPrivilegesIT.operationsPoolProof()` from `Role.values()` to the explicit six historical roles (SUBJECT, ACTIVATION, TRIAL, EVIDENCE, ORDER, IVR), excluding AUDIT, because the historical graph has no audit SET edge. The `set_option` count `"7"` assertion at `:522`, the `operationsPoolProof()` call, the historical derived-script pins and `upgrade()` `target("019")` stay frozen. The compensating AUDIT proof is `OperationsAuditReadRoleLeastPrivilegeIT` on the **current** 8-SET/12-membership graph (`auditScopeWitnessesOneReadOnlyRepeatableReadBackendAndRestoresAfterFailure` exercises `Role.AUDIT`), plus the §12.2 single-loop rule in `OperationsAuditReadRoleLeastPrivilegeIT` (`for (var role : List.of(OperationsReadContext.Role.AUDIT))`). The exercised-role union across the historical six-role sweep and the current AUDIT loop still covers all 7 `Role.values()`.

Reproduced `grep -rn "Role.values()" backend/src/test backend/src/main` (OperationsReadContext.Role consumers only; other hits are different enums):
- `OperationsSubjectReadServiceTests.java:165` — `containsExactly` enum pin → AUDIT added (item 35).
- `OperationsIvrSessionReadBoundaryTests.java:93` — textual scan guard asserting exercised-role union equals `Role.values()` → `OperationsAuditReadRoleLeastPrivilegeIT.java` added to the scan list (item 25).
- `EvidenceRoleIvrAssociationAclIT.java:796` — current-graph loop → unchanged (already exercises AUDIT on the current graph).
- `CustomerCatalogOfferReadPrivilegesIT.java:552` — formerly the historical `Role.values()` sweep → replaced by the explicit six-role list (item 36); no longer a `Role.values()` consumer.
- Non-`OperationsReadContext.Role` hits (`OrganizationRole.values()` in `CustomerContextServiceTests.java:76` and `CustomerMeWebTests.java:111`; `PublicShareView.ArtifactRole.values()` in `SharingQueryBoundaryTests.java:254`) are different enums, unaffected.

## 9. occurred_at storage-impossible prose narrowing and N-series out-of-range seed

The plan's "malformed scalar rows are storage-impossible through append_fact" prose is narrowed: `audit.audit_fact` has **no** CHECK on `occurred_at` precision or API range (V001:409–`:417` constrain actor/object/reason/request/trace only), so an out-of-API-range `occurred_at` is **storage-legal/insertable** but not emittable. The isolated N-series therefore seeds one such row (`SEED_OUT_OF_RANGE`, `occurred_at = '0001-01-01 00:00:00+00 BC'`, verified parseable on PostgreSQL 16) as the oldest row. During full-page traversal it is a sentinel-only row (order-only; never emitted; HTTP 200 on every in-range page; union of in-range pages equals all 12 in-range seeded rows). Following the final cursor makes it the lead emitted row, where the service's local `occurredAt` API-range validation rejects it as the scalar 500 class (`INTERNAL`, sanitized; never A2). This is the deliberate, documented extension per re-review finding 1 and the user prompt; it adds no new path. The N-series loop uses `limit=6` so the 12 in-range rows fill two pages and the BC row is the page-2 sentinel.

## 10. CI HTTP probe family

The audit route was added to the existing CI HTTP probe family (`.github/workflows/ci.yml`, after the trial-policies family): GET 401 (no token / bad token / Accept-html), 503 (smoke-opaque); POST/PUT/PATCH/DELETE/HEAD/OPTIONS 404; aliases (`/`, `;x`, `%25`, `/extra/extra`, `%2F`, `//audit`, `/audit/00000000-0000-0000-0000-000000000001`, `/audi%74`) 404. The two IT method families (`OperationsAuditReadWebTests` real-filter-chain and `OperationsAuditFactsReadIT` real-HTTP) additionally prove the same admission/rejection behavior on PostgreSQL 16.

## 11. Docs decision, completion status, next entry point

- **Docs decision:** `backend/README.md` gains the `## PA45 Operations Audit Read Foundation — 2026-11-30` section (after PA45A, before the historical marker) describing the capability, exact projection/paging, reused resources, PA45A role use, explicit A2 null semantics, RATE_LIMITED declared-but-never-emitted parity with PA44, zero-write/access-event deferral and no-production-readiness. The historical representation is byte-identical. Frozen specs (OpenAPI/V001–V020/PA25/docs17/runbook) are unamended; durable evidence lives in this artifact.
- **Completion status:** COMPLETE — implementation S1 slice `pa45-audit-read-end-to-end` implemented and validated; all three required validation commands green; exactly 40 implementation paths + this artifact changed; no commit/stage/push/PR/review action; stopped before code review.
- **Blockers:** none.
- **Next entry point:** implementation gate review (this artifact stops before code review; no commit/stage/push/PR/review action performed).

## 12. Controller code-review adjudication record (code review fix 1)

Appended by the bounded docs-only fix task `pa45-code-review-fix1-qwen4max-20261130-01` (gate `code review fix`, Codex runner / Qwen4 Max `qwen4max`). Only this artifact's bytes changed; the 40 implementation paths, source/test/CI/POM/README bytes, all §2–§3 hashes, §4 validation results, prior-gate finding statuses, R1–R11, the A2/R4 verbatim wording (§7) and the 42-path candidate semantics are preserved. Behavior is unchanged; this record is documentation only, not runtime re-verification, and no deferral below is reinterpreted as runtime verification.

Review record:
- **Invalid first Reviewer A attempt:** the harness/sandbox could not read the required `deepreview` skill; preserved as process evidence only and never read as the formal A conclusion.
- **Formal Reviewer A2** (`pa45-code-review-a2-ds-20261130-01`): `pass-with-risks` — 0 blocker / 0 medium / 1 low.
- **Formal Reviewer B** (`pa45-code-review-b-qwen38flash-20261130-01`): `pass-with-risks` — 0 blocker / 1 medium / 2 low.

Controller adjudication of the accepted findings:
- **`CR-B-M01`** (storage-legal out-of-API-range `occurred_at` → unrecoverable sanitized scalar 500, including head-of-list impact for a far-future value): **accepted**; closed by residual **R12** (§6) with owner and later database/security destination.
- **`CR-B-L01`** (bounded rows can carry unbounded jsonb width; snapshot text materialized/parsed while holding one of four pool connections): **deferred-with-owner** through residual **R13** (§6).
- **`CR-B-L02`** (`AuditFacts`/`Anchor` default record `toString()` could expose raw snapshot text via future diagnostics): **deferred-with-owner** through residual **R14** (§6).
- **`CR-A2-L01`** (misleading test name suggesting an empty page never resolves the owner): **rejected-with-reason** as a formal change request — the exact method name is binding in the accepted plan and the CI method inventory, the test asserts the actual empty-page contract, and there is no runtime defect. The method name is preserved; the finding remains visible as nonfunctional naming debt only.

Blocker status: none (0 blockers in both formal reviews; no accepted finding requires a behavior change in this slice). This fix stops before re-review; no commit/stage/push/PR/merge/approval/mark-ready/reviewer request/external comment or other gate action was performed.
