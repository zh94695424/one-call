# PA47 — Plan fix 1: portable implementation-base proof

## 1. Authority and exact scope

- Task: `pa47-jar-smoke-contract-alignment-plan-fix1-gpt-20261202-01`; GPT/high author; December 2, 2026 (Asia/Shanghai). Gate: documentation-only plan fix, not implementation or re-review entry.
- Binding authority: active PA47 Control in `docs/gateflow/project-execution-control.md`, cumulative PA47 plan, and both submitted reviews `docs/reviews/plan-review-20261202-092100.md` (A: `pass-with-risks`) and `docs/reviews/plan-review-20261202-092101.md` (B: `pass`). Resolve only accepted finding `PA47-PLAN-A-01`.
- Plan-review checkpoint and observed task HEAD: `66bec38a6fbc03c6e01095f15d684e1394b9af0d`. This is distinct from merged PA46 product base `aa293d68d84cc45a78fb8fd4abe7db7e31a89c49`; neither is silently treated as a later authorized implementation HEAD.
- Exact task writes: update `docs/gateflow/pa47-jar-smoke-contract-alignment-plan.md` and create exactly this file. Pre-existing Control changes, both untracked review artifacts and untracked `.codex` remain untouched. No CI, source, tests, migrations, POM, docs/12/14/17, README, Control, reviews or Git metadata writes are authorized.

## 2. Finding and correction

The accepted finding concerns the strongest scope guard, not the product classification: the original recipe named a pre-checkpoint HEAD and a specific worktree gitdir. A fresh checkpoint or different worktree could therefore fail the comparison spuriously or tempt an implementer to skip it.

The cumulative plan now:

1. Names the full plan-review checkpoint, distinguishes the merged product base, and discovers the actual implementation HEAD. A later Controller-frozen base requires explicit authorization via `PA47_APPROVED_IMPLEMENTATION_BASE`, checkpoint ancestry, and identical workflow blob; mismatches stop before editing.
2. Discovers the current worktree gitdir using `git rev-parse --git-dir`, falling back to the current root's `.git` directory or `gitdir:` file. Relative paths resolve against that root. Windows drive paths are translated only on a non-Windows host, using `wslpath` or a verified `/mnt/<drive>` mount. No sibling worktree name is embedded and no metadata repair/edit is permitted.
3. Captures actual base, pre-edit status and raw working workflow bytes into a unique temporary evidence directory before applying any change. It records both Git blob and checkout-materialized identities, then asserts byte equality between the working file and the actual base under current checkout rules using `git cat-file --filters`.
4. Uses those captured raw bytes for the post-edit whole-file comparison, requires unchanged HEAD, and accepts exactly three audit-only tuple substitutions. It rejects unrelated edits and newline churn instead of relying on newline-normalizing text reads. The complete workflow diff and protected paths still require inspection.

Checkout conversion is explicit, not a relaxed assertion. In this checkout the committed workflow uses LF and the working file has 3,919 CRLF pairs; the working file equals the base materialized by Git's configured checkout rules. A raw blob-to-working comparison alone would incorrectly reject this existing checkout. The recipe records both hashes without changing the file, checkout rules or Git metadata.

## 3. Unchanged substantive decisions

- Exactly three missing/malformed-credential audit GET expectations change from `401 / UNAUTHENTICATED / Authentication required` to strict `503 / SERVICE_UNAVAILABLE / Service unavailable`; the opaque-bearer 503 stays unchanged and remains a distinct verifier-unavailability path.
- All six audit wrong-method and eight alias 404 probes remain unchanged: 18 audit probes per error path, 36 overall. No audit TRACE behavior is added or reinterpreted.
- All shared exact-status, problem-shape, cache/security-header, conditional `WWW-Authenticate`, UUID/trace-uniqueness, no-cookie and no-secret/no-leak assertions remain unchanged, including HEAD handling. Default/web startup, both error paths, unrelated probes, `HikariPool` absence, timeouts and JVM cleanup remain mandatory.
- The future implementation still changes only `.github/workflows/ci.yml`. Production/filter/auth/service behavior, tests/expectations, migrations, security contracts, test inventory, POM and product documentation remain unchanged. No adapter or fake bean is introduced.
- Require a newly packaged current JAR with recorded identity and successful execution of the complete corrected smoke for both `/error` and `/internal/pa34-error`; historical artifacts and scoped tests cannot substitute. No approximately 1.5-hour suite rerun is required for the three CI tuples; CI's existing full verify and skip policy remain unchanged.
- All five residual classifications and dispositions remain unchanged: `Fixed in this slice`, `Validation environment limitation`, `Coverage limitation, accepted`, `Regression risk, bounded`, and `Inherited production residuals, out of scope`. Environment blockers remain unresolved blockers, never acceptance or a green runtime claim.

## 4. Validation and stop boundary

Validation for this documentation-only fix covers artifact syntax, portable discovery, actual-base/pre-edit guards, byte-exact positive and negative guard cases in memory, preservation of unchanged plan sections, whole-file whitespace/diff review, and task-local two-path scope. Before/after raw file hashes cover the entire working tree, including the workflow, source/tests, Control/reviews and `.codex`, so pre-existing changes are not misattributed to this task.

Validation results:

- All five Bash blocks pass `bash -n`; all four embedded Python programs compile. Actual discovery and the pre-edit guard succeed at the recorded plan-review checkpoint without metadata edits.
- Portable discovery checks cover ordinary relative gitdir output, fallback `.git` directory, relative `gitdir:` file, mounted Windows drive translation, `wslpath` translation and unavailable-path rejection.
- In-memory whole-file guard checks accept only the exact three substitutions and reject zero/two substitutions, unrelated byte changes, newline churn, opaque-bearer changes and 404 changes. Additional checks reject merged-base substitution, pre-edit working/base mismatch, workflow-base drift and post-capture HEAD change; an explicitly authorized later base with identical workflow passes a simulated guard check.
- Accepted substantive sections 2/3/4.B/4.C/5 are preserved verbatim, except the separately authorized final stop-boundary sentence. The complete tracked diff and entire new fix artifact pass whitespace checking.
- Workflow identity remains 282,307 working bytes, SHA256 `cdcf0c98ab746997544b66cacc4e319bf6439652dec1c0bb078968efa83f6b34`; the 278,388-byte base blob has SHA256 `4bd9d7bc81b4710aab985f1e5386df48ebee1805c862539e63e849162e3e04c6`. Checkout-materialized base bytes equal the untouched working workflow.

No CI edit, JAR build, HTTP/JVM smoke, Java test or long suite execution is performed or claimed. The implementation snippets remain future-gate instructions; checking them here does not implement the three replacements. No commit, push, PR action, merge, approval, mark-ready action, reviewer request or external comment is performed.

Stop after these two fix artifacts and their validation. Fresh independent plan re-review requires separate Controller dispatch; this task neither enters re-review nor accepts its own correction.
