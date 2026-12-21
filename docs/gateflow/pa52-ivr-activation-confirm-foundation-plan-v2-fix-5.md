# PA52 renewed Option A plan v2 — fix 5 evidence

Task: `pa52-plan-v2-fix5-gpt-20261221-213619` · Date: 2026-12-21 · Gate: `plan fix 5`.

## 1. Authority, baseline and stop boundary

**Plan-only evidence: no implementation, native validation, acceptance or review.**
Control active PA52 checkpoint, especially fix-4 A/B intake and accepted
PA52-S1-B4 at `docs/gateflow/project-execution-control.md:724`, governs this
bounded correction. Reviewer A's `plan-review-20261221-213358.md` identified the
live assertion; B's `plan-review-20261221-212926.md` pass did not cover it.

- Branch: `codex/pa52-ivr-activation-confirm-foundation`.
- Starting/unchanged HEAD: `3a96bbebd1a4f49decc151262b1dd153ab998c52`.
- Frozen pre-fix-5 plan LF SHA256:
  `340f2b452c4942d65ac360ee758df582c2f364b839c781b5b8b22f41de9d56aa`.
- Amended plan LF SHA256: `4d394c300612efe96fd2ea8ec173855e65dd0f89958dcbe413e7dff3bb464045`.
- Only writes: `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2.md` and this new `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2-fix-5.md`.
- Preexisting zero-byte untracked `.codex` stays untouched; index stays empty.

Prior accepted evidence remains immutable: fix-1
`65981068938f02d5778b37dc74f91093a3373e5a90e9c58549dbb5b908110f86`, fix-2
`b7de8a6429dea1c3947f6713cd9650682590a4d768ba7ad855099e00741b0e21`, fix-3
`dac33bf742b71e62be7d0b6781fffb2ac7d6a47c87097c9cfdea17f5327c700d`, fix-4
`9ea1506380b74b6fef0783b053f7322d62568913f9a1267b565654b2665e554e`.
No review, Control, historical plan, S1 blocked report, current doc, migration,
Java/test/POM/CI/helper or runtime file is edited.

## 2. Direct source/workflow evidence and bounded decision

At committed HEAD, item15's original line279 in
`IvrInboundResolveBoundaryTests.enrollsExactSourceCiPomAndXmlMethods` is an
unconditional four-string assertion over a direct live workflow read at line269.
Workflow lines215/216/3420/3421 supply those strings. The source is
119684 LF bytes / `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330`;
workflow is 309958 LF bytes / `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02`.
These blobs equal §9.3's existing witnesses; no new predecessor is invented.
Raw checkout CRLF bytes are not the hash authority.

The original line279 in `enrollsExactSourceCiPomAndXmlMethods` reads live
`../.github/workflows/ci.yml`, not reconstructed bytes. Replace exactly these
four quoted literals in that one assertion (one occurrence each):

| Current live literal | Prospective live literal | Workflow origin |
| --- | --- | --- |
| `!= 1478:` | `!= 1532:` | line215, live Surefire comparison |
| `expected exactly 1478 Surefire unit/module tests` | `expected exactly 1532 Surefire unit/module tests` | line216, that comparison's failure message |
| `current_method_totals == [1478, 944]` | `current_method_totals == [1532, 984]` | line3420, live source method totals |
| `current_line_scan_total == 2423` | `current_line_scan_total == 2517` | line3421, live annotation scan |

Keep `String ci=Files.readString(Path.of("../.github/workflows/ci.yml"))`, the
unconditional `assertThat(ci).contains(...)`, the method name, all six existing
test identities, and PA51's `unit==54`/`integration==40` checks. The four old
quoted literals occur1 each in S0 and0 in S7; new quoted literals occur0 each
in S0 and1 each in S7. Do not replace bare numbers, encoded historical bytes,
PA51 reconstructed totals168/1478+65/944 or line2423. The live source/CI/fresh
XML totals remain177/1532+69/984,246/2516 and2517; these are not PA51 witnesses.


For each full old/new token, committed live workflow occurrence counts are1/0;
the isolated four-token prospective workflow is0/1. Its exact LF hash is
`02907a8f98235cb11ca318968d4fcd616345dca3ca41622c6839bf55abb6091b` (309958 bytes).
**This is only the isolated four-token workflow fixture, not a prospective S1
workflow hash**: the full S1 workflow still requires §9.1's maps, includes,
XML/current totals, JAR/firewall and reconstructed historical witnesses. Its
runtime body3/4/5 hashes must be computed on actual implementation bytes; no
fake complete-workflow/current-body pin is supplied here.

The seven B3 live consumers remain precisely as accepted in §9.2.1: direct Java
counts, POM/helper and workflow current assertions change, while their historical
adapter calls/pins remain. Item16's current440/27 and1532/984/2517 obligations
also remain. The outbound line519 and catalog line140 historical419 checks rely
on exact new-path predicate composition, not changed constants. OQ-A is resolved
by the four direct live replacements; OQ-B stays a hard requirement with future
native proof owned by Backend/CI/Controller. R-A's item15 ambiguity is removed;
review R-B/R-C and plan R3 execution risks are not declared runtime-closed.

## 3. Exact full-file composition and inverse guards

The amended plan's §9.2.2 fixes H1–H6 for the previously required PA52 adapter
composition and H7 for B4. There is one permitted complete prospective item15
file; no generic adapter variation may be combined with a live-only hash.
All hunk bytes, including indentation and terminal LF, are the following exact
zero-context diff. Each removed and added block occurs once at its stage.

```diff
--- a/backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java
+++ b/backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java
@@ -210,1 +210,1 @@
-    public static boolean isNewProductionPath(Path path){return NEW_MAIN.containsKey(path(path));}
+    public static boolean isNewProductionPath(Path path){return IvrActivationConfirmBoundaryTests.isNewProductionPath(path)||NEW_MAIN.containsKey(path(path));}
@@ -211,1 +211,1 @@
-    public static boolean isNewTestIdentity(String identity){int split=identity.indexOf('#');return split>0&&METHODS.getOrDefault(identity.substring(0,split),Set.of()).contains(identity.substring(split+1));}
+    public static boolean isNewTestIdentity(String identity){if(IvrActivationConfirmBoundaryTests.isNewTestIdentity(identity))return true;int split=identity.indexOf('#');return split>0&&METHODS.getOrDefault(identity.substring(0,split),Set.of()).contains(identity.substring(split+1));}
@@ -212,1 +212,2 @@
-    public static byte[] prePa51Source(Path path,byte[] bytes){
+    public static byte[] prePa51Source(Path path,byte[] bytes){
+        bytes=IvrActivationConfirmBoundaryTests.prePa52Source(path,bytes);
@@ -242,1 +243,2 @@
-            String name=path(file);byte[] bytes=Files.readAllBytes(file);current.add(name);
+            if(IvrActivationConfirmBoundaryTests.isNewProductionPath(file))continue;
+            String name=path(file);byte[] bytes=IvrActivationConfirmBoundaryTests.prePa52Source(file,Files.readAllBytes(file));current.add(name);
@@ -249,1 +251,1 @@
-            Path file=Path.of("..").resolve(name);byte[] bytes=Files.readAllBytes(file);byte[] restored=prePa51Source(file,bytes);
+            Path file=Path.of("..").resolve(name);byte[] bytes=IvrActivationConfirmBoundaryTests.prePa52Source(file,Files.readAllBytes(file));byte[] restored=prePa51Source(file,bytes);
@@ -273,1 +275,1 @@
-            Path source=Path.of("src/test/java/"+entry.getKey().replace('.','/')+".java");var names=pattern.matcher(Files.readString(source)).results().map(m->m.group(1)).toList();
+            Path source=Path.of("src/test/java/"+entry.getKey().replace('.','/')+".java");var names=pattern.matcher(new String(IvrActivationConfirmBoundaryTests.prePa52Source(source,Files.readAllBytes(source)),StandardCharsets.UTF_8)).results().map(m->m.group(1)).toList();
@@ -279,1 +281,1 @@
-        assertThat(ci).contains("!= 1478:","expected exactly 1478 Surefire unit/module tests","current_method_totals == [1478, 944]","current_line_scan_total == 2423");
+        assertThat(ci).contains("!= 1532:","expected exactly 1532 Surefire unit/module tests","current_method_totals == [1532, 984]","current_line_scan_total == 2517");
```

| Hunk | Original line | Predecessor block LF SHA256 | Prospective block LF SHA256 |
| --- | --- | --- | --- |
| H1 | 210 | `c242084f7c162fae8f62c83bf1979d0288071b21be642153996e25d5f1800e1c` | `34bb149d4acdc98f78f23a2e5e82decee1ec4b445d8b0387710c54cd4c68207c` |
| H2 | 211 | `9e9c176f68af0b046656845309300bc714a51db3e261c11bf97f45276a5d12f0` | `c371ee81062a626a1de8ecef726078990b45f2d95972290364eb2143d6c2ded9` |
| H3 | 212 | `b09a99d37bc5fa53afa27d4ff831c9b6f7a176f9e5bb2cd9888679e841af2682` | `469d0b7eeaa558625306270bb884cfe5fabb69acb084374c0430d7d8b7378f95` |
| H4 | 242 | `e3e99ec45618efa8e38066513b647c97140bf914d956b7b122cdccba058e0f12` | `a3c56540e6d557c56a022f3fba5950ea665ae834d749629c369391b34ec2c3db` |
| H5 | 249 | `dd8c82767d92533c019477ba87a7740bbe57a80abe1ee113cb337edeed90837a` | `eed6eba9d1a911fe829b01ab7684ed7a1e584885ed595084414cd8d4392d8f47` |
| H6 | 273 | `4be8fb5ec6488f1a76c1427af9842301044ace451d1682a9fe3ad895c1cff378` | `382fb7c3d557b69e2921edc494545cf72f43e03a2f3d9b97840c4a410a8da720` |
| H7 | 279 | `69d0fbb5f8d7db1024f317905ea46d7137f710308939d64115b41eacb3ec51ee` | `fe6601dc4fb8c7713e3df6902c5fc7e74a60ddffc786a1e29622a2008d2cdc82` |

| Full state | LF bytes | LF SHA256 |
| --- | --- | --- |
| S0 (committed PA52 predecessor) | 119684 | `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330` |
| S1 (internal stage only) | 119745 | `5c54d8fdfcf2b399f171d6cf735df35ce3944b2a2a2e87beb029b0db55034eb1` |
| S2 (internal stage only) | 119822 | `d1c4d7aee99c4ce7c719702bfc621e3d29e6acb9420f637e19a68ee62cafe97f` |
| S3 (internal stage only) | 119897 | `6178182ab7fc2f3b42988da347e399bb2ef216281274fd724b9f07fd7f625622` |
| S4 (internal stage only) | 120036 | `3f384f63d3cc26a26cc7a64d1823eefd266b1e196b1f431ed0bf5ebbe213276d` |
| S5 (internal stage only) | 120090 | `c17a774a87c8ad466b7847bdbe1cc1c7e325880d50bcdece8b1eccbb62cc0d93` |
| S6 (adapter-only; forbidden external state) | 120183 | `693a5431d7e6162d7a9d59197cdf1bc11e27f6685306a6095e5e66d6bdc86400` |
| S7 (complete prospective PA52 current) | 120183 | `e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663` |

Live-only (H7(S0)) is 119684 bytes /
`391671b3e5245f78fa198a2fa7ba50542688d2cc705e729e3712d260e2a58f1d` and forbidden as current. Adapter-only S6 is also
forbidden. Final current S7 is 120183 bytes /
`e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663`; only this complete pin belongs in item15's
PA52 inverse. Forward requires S0 and H1→H7 full-stage/block/count checks;
inverse requires S7 and H7→H1 full-stage/block/count checks, returning exact S0.
Public adapter inputs accept S0/S7 only; intermediate hashes are internal
checkpoints, not extra accepted states. No unordered seven-replacement check
may bless a reverse-order permutation. Apply PA51/older only after full PA52
stripping; preserve all old registry/hash/Base64 values verbatim.

## 4. Positive, tamper and unchanged-scope obligations

The same six item15 methods remain, in order:
- `publishesOnlyTwoNarrowOwnerInterfacesWithoutCycle`.
- `keepsWebFreeOfSqlCryptoAndForeignInternals`.
- `pinsExactProductionAllowlistAndPredecessorInverse`.
- `enrollsExactSourceCiPomAndXmlMethods`.
- `forbidsUnapprovedWritesProvidersAndSensitiveProjections`.
- `pinsImmutableMigrationsOpenApiAndExistingFirewall`.

No method identity/count/annotation or helper addition occurs. Native future
proof must execute these six and all seven B3 classes/53 methods at normal
backend cwd/final tree, followed by full clean native verification/fresh XML.
The new explicit eight-class command is in §10; §11 requires the report to
name item15's full/stage/hunk hashes and every per-token negative/restoration.

Required positives: actual live four-string assertion and exact inventory;
S0/S7 LF and disposable pure-CRLF; complete ordered round trip; historical
PA51/older hashes; exact21-path recognition ahead of PA51,94 new identities,
and downstream419 manifests. Required expected failures: each old live token
restored independently in the test; each corresponding live workflow token
corrupted independently with the test unchanged; omitted/extra new path or
identity; reverse order/adjacent swaps; S1–S6/live-only/mixed third states;
missing/duplicate/altered hunk/hash/stage/path; prefix/suffix; incomplete registry;
and changed historical literal/hash/Base64. No retained historical comment may
satisfy a live assertion. These are future native requirements, not test results.

The documentation-only byte derivation independently passes forward/reverse
equality and43 expected-rejection probes:6 intermediate inputs,1 live-only,
2 prefix/suffix,28 hunk mutations (7×reverted/deleted/duplicated/altered), and6
adjacent reverse-order swaps. This is a disposable Python byte audit, **not**
execution of a Java adapter, product tests, CI or native validation. Missing or
duplicated registry records/full/hash metadata and live-workflow semantic
failures remain mandatory future native negative cases, not fabricated results.

Unchanged closure:67 exact paths =30 existing +21 new production +15 tests/support
+1 report; §9.3 remains32 witnesses. No expansion, historical hash repinning,
new inverse entry or schema change. Final440 production Java/467 main files/
27 resources/24 migrations/306 test Java; unit177/1532, IT69/984, aggregate246/2516,
annotation2517,69 includes,91 Python identities;94 proposed new method identities;
53 existing identities in the seven B3 classes, plus the separate6 in item15.

Preserve B1/B2/B3, renewed Option A/exact-four roles/same-connection owner seams,
purpose-aware shared Decision and legacy constructor, codec isolation, exact
nine-key Outbox/no decidedAt, ACTIVATION_CONFIRMATION, structural422/eventId400,
shared selector, exact confirmation bypass/filter order, replay-before-effects,
savepoint/whole rollback/concurrency/uncertain commit/redaction and no schema,
role/function/migration/V025 expansion. Q1–Q3/R1–R7 owners remain unchanged.

## 5. Documentation audit and stop

Only read-only repository inspection, committed-blob and disposable prospective
byte calculations, document preservation/registry/identity checks and whitespace
checks are performed. Scripts/fixtures under `/tmp/pa52-plan-fix5` are scratch,
not repository delivery. No compiler, Maven/build, product test suite, container,
database, HTTP/JAR, OpenAPI, CI or S1 native validation is run or claimed.
All32 predecessor witnesses and the seven existing B3 prospective diffs remain
unchanged; §8's94 proposed identities, §1–6 contracts, §9.4 migration table and
all other tracked/untracked files are checked against the frozen starting tree.

Recorded documentation results: `python3 /tmp/pa52-plan-fix5/derive.py` exits0
with exact forward/reverse bytes and43 expected-rejection byte probes;
`python3 /tmp/pa52-plan-fix5/audit.py` exits0 with67 paths,32 unchanged committed
witnesses, all seven unchanged B3 prospective witnesses/53 identities,94 proposed
new identities, six retained item15 methods and the exact seven-hunk composition.
The scoped `git diff --check -- docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2.md`
exits0. The new-file `git diff --no-index --check /dev/null` comparison exits1
because it is an added file; there are no whitespace diagnostics. Both scoped
checks emit only Git's configured LF-to-CRLF checkout warning, not a file rewrite.

Author-side audit corrections, not product failures: one scratch-helper patch
failed an exact-context match and wrote nothing; the first byte audit mistakenly
expected only one live workflow read across the entire old class (there are two),
then scoped that check to the named method and passed. An initial unscoped
`git -c core.autocrlf=false diff --check` interpreted this CRLF checkout as broad
text changes and emitted unrelated CRLF whitespace diagnostics; it was stopped.
The normal-config, document-scoped checks above replace that invalid full-tree
check. No repository normalization, unrelated repair or source edit was made.

Only the two authorized documents are written using apply_patch. No staging,
commit, push, PR creation/update, merge, approval, ready action, reviewer request,
external comment, subagent or review entry. HEAD/index are unchanged. Stop here;
implementation/validation and any subsequent gate require separate authority.
