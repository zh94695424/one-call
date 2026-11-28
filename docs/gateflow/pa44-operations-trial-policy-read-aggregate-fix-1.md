# PA44 operations trial-policy read — aggregate fix 1

Task: `pa44-aggregate-fix1-qwen4max-20261128-01` (one-shot bounded aggregate fix).
Worktree HEAD: `773b32e45c4858fb2c5efd392ca1374898ffe2fb`. Base merge:
`e0dd92c268859006dc73ce641185d64c64652036`. This artifact records the two
accepted aggregate-review dispositions and their validation. Product/test source
bytes and behavior are unchanged; no container suite rerun was required.

## 1. Inputs re-verified

- Aggregate deepreview A `docs/reviews/code-review-20261128-222756.md`
  SHA256 `8c4bb383f054ebc9bf0e3a6d31323907ae902c30b52dc3c0ef5accd3b53d86f5`
  (no material finding). Aggregate deepreview B
  `docs/reviews/code-review-20261128-221827.md` SHA256
  `fb5f2c7f1a642757d991d7f60fedacee6d32e03419e49ca404149ad3c884539f`
  (two Low evidence/guard gaps). Both hashes equal the Control intake values.
- Control adjudication accepted exactly two bounded items: (1) port the 18
  already-successful PA44 packaged-JAR web-profile probes into the committed CI
  `default and opt-in web jar smokes` block; (2) replace the S1 evidence's
  unreproducible ERROR-branch subdigest citation with a reproducible anchor and a
  supersession note. A2-F01 / B-F2 / R1 / R2 / R4 / R5 remain classified deferrals.
- Existing full-run packed JAR reused (no rebuild):
  `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar`, **40283268 bytes**, SHA256
  `931f305ab2591589af7cfa3f686aa4861d6355693c406184e9988dd6c27d1919` — equals the
  code-fix-1 full-run JAR. JDK `/opt/jdk21` = OpenJDK **21.0.13** (the full-run JDK).

## 2. Finding dispositions

### B F-01 (Low) — missing committed packaged-JAR probes for the new route → FIXED

Added a PA44 probe block to `.github/workflows/ci.yml` inside the
`default and opt-in web jar smokes` step, immediately after the PA43 orders block
and before the catalog-versions block, in the same shape as the orders probes.
The block contributes **18 probes per `error_path`** (×2 error paths = 36 new):

- canonical `GET /api/v1/operations/trial-policies`: no bearer → 401
  UNAUTHENTICATED; `Authorization: bad` → 401 UNAUTHENTICATED; opaque
  `Bearer smoke-opaque` under the default web profile / no persistence → 503
  SERVICE_UNAVAILABLE; malformed `Accept: text/html` + `X-Trace-Id: untrusted`
  → 401 UNAUTHENTICATED.
- `POST/PUT/PATCH/DELETE/HEAD/OPTIONS` → generic 404 NOT_FOUND (HEAD asserts empty
  body, `application/problem+json`, `Cache-Control: no-store`, no
  `WWW-Authenticate`/`Set-Cookie`, per the existing helper).
- 8 rejected aliases → 404: trailing slash, `;x`, `%25`, `/extra/extra`, `%2F`,
  double slash (`/api/v1/operations//trial-policies`), UUID subpath, and
  `%73`-encoded tail (`/api/v1/operations/trial-policie%73`).
- Native TRACE and container ERROR dispatch are **excluded** (plan §13 R1); no
  TRACE probe is added for this route.

Every probe runs through the existing unified assertion loop, so problem
shape/`type`/`title`/`status`/`code`, `Cache-Control`/`Pragma`/
`X-Content-Type-Options`/`WWW-Authenticate`, fresh unique UUID `traceId`, no
`Set-Cookie`, and the `smoke-opaque|untrusted|jdbc:|password|exception|timestamp|<html`
redaction regex are all enforced identically to PA42/PA43. The prior **264 probes
are byte-intact** (extraction diff = +12 lines / −0 lines).

### B F-02 (Low) — unreproducible ERROR-branch subdigest citation → FIXED

Appended an 18-line supersession note to
`docs/gateflow/pa44-operations-trial-policy-read-s1-implementation.md` directly
under the `fd51077da7337b66…` bullet. The original accepted sentence is preserved
verbatim (no rewrite of accepted meaning); the note marks the subdigest superseded
as a citation because it is not reproducible from any stated extraction/
normalization definition, and re-anchors the unchanged byte-identity finding to:

- the committed frozen guard
  `backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java:404`
  (complete ERROR-branch text equality vs `EXPECTED_REQUIRED_ERROR`, lines 56–74,
  under `PROBE_REQUIRES_ERROR_DELTA = true` at line 238), the whole-source frozen
  equality (line 409) and the whole-source LF SHA256 pin `6ed8e23abc05cc51…`
  (lines 227 and 412–413); and
- the independently re-established base↔HEAD byte-identity (section 3).

No new unstated hash was invented in the S1 evidence; the note cites only the
already-committed `6ed8e23a…` pin and the guard line numbers discovered from source.

## 3. ERROR-branch base↔HEAD truth (independently established)

`git diff e0dd92c2…773b32e4 -- …/OperationsBoundaryFilter.java` is a single hunk:
the orders-detail regex line loses its trailing `)` and one
`"/api/v1/operations/trial-policies".equals(path)` read-gate line is added
(3 diff lines, all in the read gate). Brace-matched extraction of the
`if (request.getDispatcherType() == DispatcherType.ERROR) { … }` block from both
committed blobs (LF-normalized) is **byte-identical**: 17 lines, LF SHA256
`f836e91ada4405f19fc21c37fd1f843f7d439a0082d590dd5484d20aa6ff03e7` on both sides.
This corroborates review A's independent substring recomputation (`a43f230e…`,
1427 bytes, equal both sides) and review B's conclusion that the ERROR branch is
frozen. The `fd51077d…` value itself remains unreproducible and is superseded.

## 4. Changed paths and hashes (exactly 3)

| Path | Change | Lines | Raw SHA256 | LF SHA256 |
| --- | --- | --- | --- | --- |
| `.github/workflows/ci.yml` | +12 (PA44 probe block) | 3766 | `0f2fbb8df7749a9a…` | `41fe54a3255ef38f…` |
| `docs/gateflow/pa44-operations-trial-policy-read-s1-implementation.md` | +18 (supersession note) | 543 | `228cd4b67676ac64…` | `228cd4b67676ac64…` (raw=LF) |
| `docs/gateflow/pa44-operations-trial-policy-read-aggregate-fix-1.md` | new (this artifact) | — | — | — |

Pre-fix committed blobs for reference: ci.yml LF
`3c35abcba52bd6c0f03686c686107ac6e097e2a316aa71152d8a3e79bfdf9651`; S1 evidence LF
`de3d6323c586942337b24f5d38ec50c2256b5c8fdc24bd580cd7f1d8588704d5` (the value pinned
by code-fix-1). ci.yml worktree is uniformly CRLF (3766/3766 lines); the S1 note is
LF, matching that file's existing convention.

## 5. Validation (JDK21, existing full-run JAR; no product/test byte change)

1. **CI web-smoke extraction + parse**: extracted the modified
   `default and opt-in web jar smokes` Python block verbatim (10-space YAML dedent,
   CRLF→LF) to `/tmp/pa44-aggfix1-ci-websmoke.py`. Unified diff vs the prior
   committed extraction `/tmp/pa44-fix1-ci-websmoke.py` = **+12 / −0** lines;
   `compile()` OK.
2. **CI web-smoke run**: `python3 /tmp/pa44-aggfix1-ci-websmoke.py` from `backend/`
   with JDK21 on PATH → **PASS, exit 0**, **300 JAR probes** (150 per `error_path`
   × `/error` + `/internal/pa34-error`), of which **36 are PA44** (18 per
   error_path). Default boot has no `Tomcat|Netty|Jetty|Undertow|HikariPool`; web
   profile exact problem shapes/headers/fresh traceIds; `HikariPool` absent; JVMs
   cleaned up. Output: `/tmp/pa44-aggfix1-websmoke.out`.
3. **Standalone PA44 18-probe script** (S1 ad-hoc `/tmp/pa44-jar-probes.py`,
   unchanged): → **PASS, exit 0, 18 probes**; native TRACE/ERROR dispatch excluded
   (plan R1). Output: `/tmp/pa44-aggfix1-jar-probes.out`.
4. **No duplication / no weakening**: reconstructed the CI probe tuple list and the
   standalone list; the 18 PA44 tuples are **identical** (method, path, headers,
   status, code, title, order) to the standalone 18-case script, are 18 unique
   keys, and have **zero overlap** with the prior 132 tuples per error_path. No
   TRACE probe exists for trial-policies. (The single full-list duplicate
   `GET /error Accept:text/html → 404` is pre-existing in the committed 264-probe
   block — present in `/tmp/pa44-fix1-ci-websmoke.py` — and is untouched by this fix.)
5. **YAML / Python parse**: `yaml.safe_load(ci.yml)` OK (jobs `java-runtime`,
   `contract-regressions`); all 3 `python3 - <<'PY'/'PYCODE'` heredoc blocks
   `compile()` OK.
6. **Textual guards that read ci.yml** (offline surefire, JDK21): the five classes
   `SharingQueryBoundaryTests` (8), `EvidenceRoleIvrAssociationAclBoundaryTests` (8),
   `CustomerCatalogOfferReadAclBoundaryTests` (8), `CustomerOrderReadBoundaryTests`
   (5), `CustomerOrderCreationBoundaryTests` (8) → **37 tests, 0 errors / 0 failures
   / 0 skipped**. All are `contains`-substring assertions; the additive PA44 block
   preserves every pinned substring.
7. **Committed inventory checker** (verbatim re-extraction
   `/tmp/pa44-aggfix1-ci-inventory.py`, content-identical to the prior committed
   extraction): → **PASS, exit 0**: `137/1241 + 50/785 = 187/2026; annotation
   lines2027; POM50; historical PA43 130/1202 + 48/775 and all older identities
   retained; zero skips/errors/failures` (plus the retained PA41 historical line).
   The five refreshed guard XMLs preserve exact source=CI=POM=XML identity.
8. **Boundary**: `git diff --check` clean; `git diff --name-only` for
   `backend/src`, `backend/pom.xml`, `api`, migrations is **empty** (product/test/
   POM/OpenAPI/migration bytes unchanged). Final tracked delta = exactly ci.yml +
   S1 evidence + this new artifact; the Controller's pre-existing uncommitted
   Control intake edit, the untracked `.codex` marker and the two untracked review
   artifacts are untouched.

## 6. Residual risks and blockers

- **No blocker.** No product defect was exposed; every CI probe passed on the first
  run, so no CI probe wiring repair was needed.
- Inherited classified residuals unchanged: R1 rejected-alias ERROR-dispatch parity
  (deferred-with-owner; ERROR branch proven byte-frozen here), R2 `version_no`
  capacity-or-index closure before production enablement, R4 live same-versionNo
  UUID tie unreachable, R5 sibling-local timestamp truth; A2-F01 budget-clock
  ordinal guard and B-F2 cursor/controller duplication remain deferred-with-owner.
- The pre-existing `GET /error Accept:text/html → 404` duplicate probe in the
  committed block is noted but out of scope (not introduced or altered here).
- No container suite rerun was performed because product/test bytes are unchanged;
  prior full-suite evidence (code-fix-1) is retained. Key custody/rotation, TLS and
  live/production verification remain NOT EXECUTED; this artifact is not a
  production-readiness, merge/PR or approve conclusion.

## 7. Boundary confirmation

- Modified only `.github/workflows/ci.yml`, the S1 implementation evidence, and this
  new aggregate-fix artifact. No product/test/POM/README/OpenAPI/migration/ACL/
  plan/Control/review edit; no new implementation path; no `.codex`/`.pa44-*` file
  created; helper scripts and outputs live only in `/tmp`.
- No test deleted, skipped or weakened; no `@Test` inventory change; the 264 prior
  CI probes and all frozen inventory/hash guards are intact.
- No external action, stage, commit, push, PR, approval, ready/reviewer request
  performed. Public API/HTTP/SQL/JSON behavior and cursor wire format unchanged.

## 8. Finding-namespace note (PR review fix 1, 2026-11-29, per PR review B F-02)

Append-only bookkeeping clarification; no prior wording, adjudication or disposition
in this document is renamed in place or otherwise changed. Two distinct findings from
different review rounds share the similar `B-F2` / `B F-02` spelling:

- `CODE-B-F2` — the code-review-round finding `B-F2` (also spelled conceptually as the
  deferred code-review finding): cursor-envelope/controller-glue duplication and the
  normalized filter-digest family contract. This is the finding referenced in §1
  ("A2-F01 / B-F2 / R1 / R2 / R4 / R5 remain classified deferrals") and in §6; it
  remains `deferred-with-owner` to the boundary-normalization work unit.
- `AGG-B-F02` — the aggregate-review-round finding written `B F-02` in §2
  (unreproducible ERROR-branch subdigest citation in the S1 evidence), FIXED by the
  append-only supersession note in
  `docs/gateflow/pa44-operations-trial-policy-read-s1-implementation.md`.

Future references should use the namespaced labels `CODE-B-F2` and `AGG-B-F02` to
avoid cross-round identifier collision (e.g. misreading the fixed aggregate item as
still deferred, or vice versa). The original historical wording above is preserved
verbatim and every prior adjudication stands unchanged. Details and validation:
`docs/gateflow/pa44-operations-trial-policy-read-pr-review-fix-1.md`.
