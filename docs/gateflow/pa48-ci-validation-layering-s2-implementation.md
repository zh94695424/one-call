# PA48 — S2 implementation and local evidence

- Task: `pa48-ci-validation-layering-s2-implementation-gpt-20261202-01`.
- Work unit/gate: `PA48-ci-validation-layering` / implementation / `PA48-S2`.
- Date: 2026-12-02; runtime/provider: Codex Runner / gpt, dispatched as
  `gpt-6.1-sol` / high. This is an implementation return, not gate acceptance.
- Local checkout HEAD: `d81ff56f8d9e1b9fb076d5abc98045d18645a513` (Controller's
  S2 dispatch checkpoint, with accepted S1 `e7f1f3a...` in its history).
- Stop boundary: before independent S2 code review. No hosted-green claim.

The verified branch base is `39f8fdf9fcf29cfcb73c9faa2a4f025fd3b5dee9`;
accepted S1 is an ancestor of local HEAD. For audit only, applying the helper's
projection to committed pre-edit HEAD yields
`0c891cfd7ccde5a11cccb81cb1cf5eba55ba49fa3a07ba57a4036c14409d49ae`,
with workflow blob `f933bd29b98e7a7b0407716565835f201908a34d`.
These are **not** identities of a committed/tested S2 candidate: the S2 patch
remains uncommitted and there is no current hosted event merge, origin run,
job, artifact ID or attested digest to claim. The later candidate gate must
record those actual identities after authorized execution.

## 1. Inputs and exact write boundary

Read the PA48 Control section through the current S2 dispatch, cumulative plan
and fix-1, both final plan re-reviews (`145316`, `145724`), accepted S1
implementation/evidence, both S1 code reviews (`155544`, `155229`), current
workflow/helper/tests/operations document, POM and source/test layout. No
subagents were used. The final implementation changes exactly these paths:

1. `.github/workflows/ci.yml`.
2. `.github/scripts/ci_validation.py`.
3. `.github/scripts/test_ci_validation.py`.
4. `docs/operations/ci-validation-layering.md`.
5. This new `docs/gateflow/pa48-ci-validation-layering-s2-implementation.md`.

Before edits, captured 2,768 public tracked input SHA256 values and the complete
decoded/raw S1 workflow under `/tmp/pa48-s2/`. Protected inputs are checked
against that snapshot, not normalized or edited. The checkout's Windows gitdir
pointer cannot be resolved by default WSL Git; read-only inspection explicitly
maps `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call29` and
`GIT_COMMON_DIR=/mnt/d/codex-call/.git`. No pointer/config repair, index write or
private configuration read occurred. Private `.codex`, `.pa8-*`, existing
generated targets and dependency output were neither opened nor copied.

## 2. Implemented behavior

The final five jobs are `classify`, `fast-java`, `fast-contracts`, `full-runtime`,
`full-evidence`. Classify and both fast jobs have no needs; full needs only
classify and uses the exact accepted fail-safe condition. The resolver needs
all four, runs under `always()` and checks every result itself. Classification
failure/missing output cannot silently suppress required full; fast failure
cannot suppress full and full success cannot hide a fast failure.

Events, pins and fast commands remain S1-identical. There are no paths filters
or extra events. Only same-repository PR `synchronize` can reuse. All other
actions/events, forks, base changes and unknown/malformed metadata require
full. Retarget/`edited` is not in the accepted trigger list: Controller recovery
is manual full, not a new trigger or implicit reuse. No PR `before` field is
read, even when a fabricated one is present.

Classifier discovery authenticates current workflow ID, the bounded latest-20
successful PR run window, older run/latest attempt/exact attempt metadata,
repository/workflow/path/event/PR/head/base repositories and base SHA. Exactly
one successful `full-runtime` job must bind to the same run/attempt/head.
Exactly one live attempt-qualified artifact must bind to the same run,
repository and PR head. Numeric job/artifact IDs belong to the API envelope;
the pre-upload JSON does not invent an artifact ID. Discovery/attempt/latest
metadata inconsistencies, truncation/duplicates, 403/404/rate limits, malformed
or missing information and timeouts all conservatively require full.

The 20-run window is intentional, not unbounded pagination: a larger overall
`total_count` is allowed only with all 20 window entries present. Job/artifact
lists must be complete within 100 entries and have no pagination link.
All API calls are GETs through Python standard library. Requests have remaining
deadline timeouts; Git uses argv/timeouts; the CLI additionally enforces a
45-second wall-clock alarm across the operation. HTTPS artifact redirects
never receive the repository authorization header.

Only the approved exact `re.fullmatch` allowlist of regular `100644 blob`
evidence docs is excluded. Every other tree record remains runtime-sensitive.
`runtime_identity` hashes `pa48-runtime-v1\0` and untouched NUL-ended Git tree
records in Git order; malformed paths/records are rejected. Reuse requires
verified exact base, origin PR-head ancestry and a nonempty
`git diff --raw -z --no-renames origin_head..current_head --` consisting solely
of allowlisted additions/modifications. `core.abbrev=40` ensures the raw diff
has unambiguous full object IDs. Deletions, rename-shaped delete/add pairs,
modes, symlinks, malformed UTF-8/control/traversal/backslash/nested paths and
consumed/unknown paths cannot qualify. No base-to-head substitution exists.

The checked-out current merge must equal `GITHUB_SHA`, with exact event
base/head parents. Parent validation reads the commit object directly, avoiding
depth-one `rev-list` parent elision in full's unchanged checkout. The current
merge projection is compared with the authenticated origin digest; no origin
synthetic merge is fetched, projected, required locally or tested for ancestry.
The positive fixture uses a valid but locally absent historical merge SHA.

Full retains its entire original ownership and steps. After the unchanged
firewall, independent `attest` recomputes actual current identity and writes
only `${RUNNER_TEMP}/pa48-full-evidence/evidence.json`. Its strict fields are
schema `pa48-full-v1`, numeric repository/run/attempt, job `full-runtime`,
workflow path/blob, event/action/PR number, tested/head/base SHAs, runtime-tree
digest and inventory `145/1304/54/826`. Non-PR PR fields are null. These counts
attest to the already-completed unchanged checks, not source-scan execution.
Wrong job/checkout/merge, stale output directory or publication failure fails.

Upload v4 sends exactly that JSON under
`pa48-full-evidence-${{ github.run_id }}-${{ github.run_attempt }}` with
`if-no-files-found: error`, retention 30 days and no overwrite. No JAR, classes,
reports, generated bundle or target cache is transferred. There is no reused-run
attestation or promotion of a green resolver to full-origin status.

ZIP download is capped at 64 KiB and accepted JSON at 16 KiB. Parsing stays in
memory and rejects duplicate/extra/path-traversal/NUL/symlink/nonregular or
encrypted entries, bad CRC/truncation, malformed JSON, duplicate keys, nonfinite
values, extra/missing fields, invalid/nonzero SHA or wrong strict JSON types.

Resolver consumes `NEEDS_JSON=${{ toJSON(needs) }}`, requires classify/both fast
success and exact current identity. Full-required must have full success and
current-attempt verified evidence; reuse must have full skipped plus a second
verification of the exact saved origin, base/head ancestry/docs diff and
current projection. Any other state fails. Current run overall success is not
required while the resolver is running; cancelled current/origin workflows
cannot qualify. Summaries distinguish `FULL EXECUTED` from `FULL REUSED` and
disclose origin/current tested/head/base/tree and run/attempt/job/artifact IDs.

Only full retains the exact S1 PR/ref concurrency group with cancellation;
neither fast job/classify nor the workflow has a concurrency lock. Workflow
permission remains contents read; only classify/resolver add actions read.
`GH_TOKEN` appears only on their API steps. No PAT, secrets, write permissions,
privileged events, comments, approvals or custom check publication were added.

## 3. Preservation and permanent tests

`PA48-S1-CR-01` is absorbed by permanent assertions for the complete trigger
header (including absence of path filters), explicit PR actions, permissions,
timeouts, event-SHA checkout/credential settings, full-only concurrency, all
six decoded body fingerprints, and every fast-contract command and working
directory. A hash of the entire normalized fast-contract job also freezes pins,
step names/order and all arguments. Static YAML checks additionally compare the
entire fast Java/contract mappings and original full step mappings with S1.

| Original full step | Decoded run SHA256, unchanged |
| --- | --- |
| assert toolchains and jdk pin | `8143727d8befaa8dcb401919b35d07ea41eeeab1f20b2b07b734e8b4b05f2444` |
| require docker daemon | `4c32d9892772d9b9ea466ddf678b974fceb79404511fad4fdfe177a3dec663e3` |
| build, module checks, container smoke | `73c31634e01787727e3abbb00c3d7568e4052da5c68ceb5aec3e9b4d6221d54b` |
| assert container smoke actually ran | `e7b3da5a9a42fb2d4823a757db6d59aacec4db11438d698895f4c78ab058943d` |
| default and opt-in web jar smokes | `ee2581d6e72fd7fd2f49bb438b05ecf2b796a26e0f58f163dc502da046d5a9d0` |
| production jar dependency firewall | `dc398411eae4b6c6eb279b86020fa36bdf54b10e19f404c6627b5bfd71c6f945` |

Fast-contract full normalized job SHA256 remains
`d577aac6384bd66ed71bf36b8a36a0ec2e6d2cd0947610ab29cccda610105d75`.
The full original raw CRLF command span also compares byte-identically. New
workflow lines are formatted to the existing CRLF convention, without
normalizing protected files; helpers/docs use UTF-8 and LF with final newline.

Offline fixtures extend accepted S1's 40 tests to **86 tests**, with socket
connection/DNS blocked. Git mutations occur only in disposable temporary
repositories, with system/global Git configuration disabled. API responses,
artifact archives, wall clock and monotonic deadlines are injected/mocked;
tests perform no live API/network calls or product test modifications.

Coverage includes eligible reuse without `before`/historical merge; all event
transitions, fork/main/manual and malformed metadata; exact parent/checkout;
raw path/status/mode/type/identity failures; ancestry/empty docs diff;
repository/workflow/path/PR/head/base/run/attempt/job/artifact provenance;
latest/discovery/attempt disagreement; duplicate/truncated lists, 20-window,
deadline/API errors; ZIP/JSON boundaries; failed/skipped/cancelled/missing needs;
current-attempt execution while overall run is in progress; independent
re-verification and proof loss; real shallow full checkout; safe CLI outputs;
and burst candidates that never turn incomplete/cancelled full into evidence.
Concurrency tests model contracts/results, not GitHub's scheduler or capacity.

## 4. Commands, exits and local results

All commands are local and bounded. Logs/snapshots and the temporary independent
static checker are in `/tmp/pa48-s2/`, not repository output or hosted evidence.

| Exact command | Exit / result |
| --- | --- |
| `/mnt/c/Temp/actionlint-1.7.12/actionlint -version` | `0`: `1.7.12`; `installed by downloading from release page`; `built with go1.26.1 compiler for linux/amd64` |
| `/mnt/c/Temp/actionlint-1.7.12/actionlint .github/workflows/ci.yml` | `0`; empty stdout/stderr on actual final workflow |
| `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` | `0`; `Ran 86 tests in 1.361s`, `OK` (well below 60 seconds) |
| `python3 -B /tmp/pa48-s2/validate_static.py` | `0`; YAML `BaseLoader` preserves `on`, exact graph/conditions/outputs/permissions/concurrency, S1 mappings/raw full region/fingerprints, Python syntax, source/POM inventory, protected hashes and exact public scope all pass |
| `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call29 GIT_COMMON_DIR=/mnt/d/codex-call/.git git diff --check` | `0`; no whitespace errors; existing LF→CRLF advisory warnings, not failures or protected-file edits |

`validate_static.py` parses both helper ASTs and all three preserved inline
Python bodies without executing them. It recounts **145 unit classes / 1,304
methods**, **54 IT classes / 826 methods**, and the exact matching **54 POM
Failsafe includes**. It verifies all **2,764 protected tracked input hashes**,
four changed tracked paths and only this new public untracked artifact, while
excluding private paths without opening them. All five files are strict UTF-8,
final-newline, BOM-free and whitespace-clean. Workflow is **4,002 CRLF-only
lines**, 285,637 bytes, SHA256
`156f6b2a99d4b732c335f05df538abfb195154a2f2c2b42fae03e1d855956e8e`.

Protected raw byte SHA256 values (all before/after equal):

| Protected input | SHA256 |
| --- | --- |
| `backend/pom.xml` | `df150295fe5a9f24842fb16e95c97f8f05f1ead34784a6d067ce53dcc2b075c5` |
| Control | `8deb85fc3aa9ea8f242b21c70f2675f2b36965a314248a8583db760ce675df44` |
| PA48 plan | `a6ca2ac42be2b32ea8644c5590a3ba5395594733d578e3335a3636397ad71758` |
| PA48 plan fix-1 | `4c68928b7847e0e1e7f590d728b209257d469b6c406b82f00b8a908da182333d` |
| Accepted S1 implementation/evidence | `6a41c57db8577aad55a221ec080ba463bc130c258fef2a6d0880443198e3a837` |
| Final plan re-review A `145316` | `11a8985633c742e32ce52fe7eeab03ce9d81063afe6df65e638ea14ea97b3221` |
| Final plan re-review B `145724` | `7a61d65ac7da8c3fa302ea31655c7a2c0c09d9f3cd0c263ae17700b1060c96fd` |
| S1 code review A `155544` | `8b842bae4666e20758d8c68a0158d0bc843762be2edfa1caee0b6e7a958b626c` |
| S1 code review B `155229` | `3f7c1c24c8acac618145277b13a3a5bc1c8424be1850d2bb4a042234097faacb` |

First-party consumer scan, exit `0`:

```sh
rg -n 'project-execution-control\.md|docs/reviews/|pa[0-9]+-[a-z0-9-]+-final-closeout\.md|final-closeout|pa34-operations-activation-history-read-foundation-plan|pa35-operations-ivr-session-read-foundation-plan' backend/src api/openapi protocol security deployment acceptance --glob '!**/target/**' --glob '!**/node_modules/**'
```

Its five matches are the already-known A4 closeout consumer and PA34/PA35
architecture/integration consumers, all excluded from the allowlist and retained
in runtime identity. No newly consumed allowlisted evidence document was found.
This is a source-scan result, not proof against future dynamic consumers.

The read-only HEAD identity audit used
`GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call29 GIT_COMMON_DIR=/mnt/d/codex-call/.git python3 -B -`
with the helper's `Git`, `runtime_identity`, `merge-base --is-ancestor`,
`merge-base` and `rev-parse`; exit `0`, output in `head-identity.log`.

The first intermediate test run intentionally exposed the two S1-only job-graph
assertions after introducing the five-job graph (38 passed, 2 failed). They were
replaced with exact S2 assertions without relaxing independent fast/full or any
S1 body/pin/command contract. Subsequent incremental suites passed at 70, 71,
80 and 86 tests. No failing product test was fixed, skipped or suppressed.

## 5. Proof states and residual ownership

| State / limitation | Meaning / owner and destination |
| --- | --- |
| Fast success | Independent feedback only; Controller still requires resolver/full evidence for the final candidate. |
| Full executed | This attempt's real full job, publication and strict record must verify after all original checks; local static/source validation is not that proof. |
| Full reused | Current fast success plus authenticated older full-origin, equal exact base, ancestor-head docs diff and equal current merge projection; never “full ran on this docs head.” |
| No proof during classify | Full is required. Lookup window, expiry, unavailable objects, API denial or uncertain metadata never grants a skip. |
| Proof lost during resolve | Resolver fails; Controller obtains authorized manual full dispatch/revalidation on the intended final ref/candidate. A synchronize rerun can reuse again and is not force-full. |
| Hosted API/scheduling/artifact behavior unrun | Controller owns later authorized B→A→C, exact job/artifact/API identity intake, execution timings, visibility, cancellation/order and actual 145/1304 + 54/826 / Testcontainers / both JAR smokes / firewall proof. |
| Equal tree is not immutable infrastructure | Controller owns environment-freshness manual full decisions; no stronger runner/environment guarantee is asserted. |
| Concurrency not FIFO / late cancellation | Controller reconciles the final candidate and recovers with full; no fast-before-full order or global capacity guarantee. |
| Future evidence-document consumers | CI/Backend owner updates exclusion policy alongside the owning consumer change, rather than weakening tests. Existing PA34/PA35/A4 consumers remain included now. |
| Repository lacks branch protection/ruleset | Repository owner retains separate administration decision; Gateflow Controller still owns final-candidate evidence custody. |
| Inherited PA46/PA47 production limits | Existing Backend/Security/Operations owners and Control destinations; not expanded or closed by PA48. |

No Maven/runtime/full suite, npm contract execution, hosted B→A→C, live API query,
hosted scheduling or artifact upload/download was run in this authoring gate.
The unchanged accepted S1 fast execution evidence remains historical evidence,
not a new S2 execution or hosted-green assertion. Source inventory scans are
not executed product tests. No product source/test/POM/OpenAPI/protocol/security/
migration/README/architecture/plan/Control/blocker/review/S1 artifact changed.

No commit, push, new branch, PR creation/update, merge, approval, ready action,
reviewer request, external comment or remote mutation occurred. No code review
was started. Stop here for Controller intake and independent S2 code review.
