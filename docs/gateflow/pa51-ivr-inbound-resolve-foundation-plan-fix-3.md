# PA51 IVR inbound resolve foundation — bounded plan fix 3

Status: **READY FOR PLAN RE-REVIEW**, not accepted or implementation-authorized.

- Date: 2026-12-14.
- Runtime/provider: Codex CLI / GPT.
- Task: `pa51-inbound-resolve-plan-fix3-gpt-20261214-01`.
- Work unit: `PA51-ivr-inbound-resolve-foundation`.
- Starting commit: `f5f149e8a4c6af7cad6c329e99ef2170e316352c`.
- Authority: the PA51 sections, especially “PA51 plan re-review intake and bounded fix3 entry”, in `docs/gateflow/project-execution-control.md`; Reviewer A `docs/reviews/plan-review-20261214-194907.md`; Reviewer B `docs/reviews/plan-review-20261214-194618.md`; the current plan and actual `.github/workflows/ci.yml` run block.
- Authored paths only: revise `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan.md`; add this fix-3 artifact. Fixes 1/2, reviews and Controller evidence remain unchanged.

## 1. Accepted PA51-PR2-F1 closure

Reviewer A's high finding is closed **at plan level** by the minimal authorization and evidence amendments below. This is not a claim that CI was edited or implementation validation ran.

| Plan location | Exact bounded correction |
| --- | --- |
| Authoritative §7.5 `.github/workflows/ci.yml` row | Explicitly includes baseline `.github/workflows/ci.yml:214–215` inside `assert container smoke actually ran`: change only the live unit-total literal `1424 -> 1478` and `expected exactly 1424 Surefire unit/module tests` -> `expected exactly 1478 Surefire unit/module tests`. Planned current unit inventory is 168 classes / 1478 methods. No broad CI exception or historical-total edit. |
| §7.5.1 CI/live-token row | Repeats the exact live214–215 literal/message authorization alongside the preserved PA25 inverse and JAR anchors. All historical totals, old method sets, resource/dependency pins and predecessor obligations remain intact. |
| §9.2 S1 positive/negative evidence | Requires execution of the actual complete extracted `assert container smoke actually ran` run block using the existing extraction command, including214–215 and later3035–3408 checks. Fresh exact168/1478 +65/944 source=CI=POM=XML evidence must exit0 with zero skips/errors/failures. Disposable negative probes must reject count drift, missing/extra/duplicate/renamed/misclassified methods, count-correct substitutions and skipped/failed/error reports. Strict current-hunk/workflow-body validation rejects independent literal/message tampering before inverse; an injected unit-total mismatch must exit nonzero with the exact updated1478 diagnostic. Record mutation/command/exit/diagnostic and restore each disposable input. |

The actual unchanged CI block was extracted read-only for inspection: 212,222 UTF-8 LF bytes / 3,298 script lines, including the shell heredoc. Its currently checked-out early assertion is still:

```python
unit_suites = suites("target/surefire-reports/TEST-*.xml")
if sum(int(unit.get("tests", "0")) for unit in unit_suites) != 1424:
    sys.exit("expected exactly 1424 Surefire unit/module tests")
```

This demonstrates the omitted live consumer; it is not an execution result or permission to change other historical1424 literals. The existing complete-block extraction remains the S1 execution mechanism, not this illustrative excerpt. Existing planned boundary/helper test bodies carry the added negative assertions; no new path, class, method or annotation is authorized. The workflow itself remains unchanged in this plan gate (LF SHA256 `cdac83243f33b4afea5889205245ab6ffdcc5451e476d10482814e097317192b`).

## 2. Reviewer A scan-operator question

Plan §2.4 now requires the read-only scan to run **only** under an existing privileged PA25 diagnostic/database-owner identity that already has required SELECT visibility over every listed `ivr.call_record` caller/scan column, `ivr.inbound_session` field, `ivr.ivr_decision` field and `entitlement_metering.usage_reservation.call_id`. Database/SRE must report a permission blocker if any needed SELECT is missing. PA51 adds no role, grant, policy or service to satisfy the scan.

The authoritative §7.5 runbook row explicitly carries that same future runbook requirement. No runbook, role, ACL, policy or service was edited or provisioned. Existing page limit1000, timeout2000ms, cursor/completeness rules, sensitive-data exclusion, detection-only limitations and nonzero/unknown release-gate disposition remain unchanged. Actual operator visibility and scan execution remain deployment/S1 evidence, not facts established by this plan fix.

## 3. Preservation and review disposition

- Original confirmed goal/non-goals, one complete S1 slice and finite112-path implementation allowlist remain unchanged. No implementation authority is implied.
- Prior `PA51-PR-F1` live/current versus strict predecessor mapping is retained, with only the accepted CI omission amended. `PA51-PR-F2` PA25-before/independent sequencing, expected post-LOGIN topology rejection and PA51 credential validator authority remain unchanged.
- `PA51-PR-F3` remains application-transaction enforcement with structural-only V024, direct-role residual probes and bounded detection; `PA51-PR-F4` retains Controller-supplied fail-closed Git preflight. All four prior Reviewer A question dispositions remain intact.
- Reviewer B's actual conclusion remains `pass-with-risks`, with zero material findings. It is preserved, not recast as unconditional approval or a review of this new revision.
- R6 retains Backend/IVR runtime enforcement, Database/IVR/Backend external-writer inventory and scan triage at the release integration gate, and Database/SRE bounded runbook execution/completeness evidence. R7 retains Database/SRE/Platform + Backend deployment sequencing/negative evidence and credential-readiness ownership. External Q1–Q3 inputs remain fail closed.
- Baseline159/1424 +61/904, delta9/54 +4/40, proposed168/1478 +65/944, total233/2422, annotations2423 and65 POM includes are unchanged. No existing test identity or historical pin was repinned.

## 4. Artifact and invariant verification

Revised plan: `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan.md` — **145,618 bytes**, SHA256 **`aae10f57f918f2c7dae5d36b04b28c130f9dd90db3ea7b58f22bdeacd36daa2c`**. Its starting witness was142,447 bytes / SHA256 `724e41448a855f93af30b8a3e20f8cee1f733c35ee55b846d8c551fe81e193f2`.

The sole plan V024 SQL fence is byte-identical to the starting plan: **529 bytes / 13 LF-terminated lines**, no CR; unsigned line CRC32 **4008451382**, signed **-286515914**; LF SHA256 **`5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`**. The CRC concatenates UTF-8 line bytes without terminators. No migration file was created or changed.

Read-only checks verify the exact112-path union is identical before/after; the binding-goal/non-goal section, immutable23 migration inventory table, complete §8 test/arithmetic contract and complete §10 residual-owner section are byte-identical. All23 predecessor migration LF checksums/hashes match the retained table and committed content; existing checkout line endings are preserved. CI content is unchanged against HEAD under its applicable LF normalization. `git diff --check` and final exact changed-path checks are required before return. This artifact's final byte count/SHA256 are reported externally in the completion message to avoid a self-referential hash.

No Maven, PostgreSQL, scan, full CI run block, JAR/firewall, OpenAPI or other S1 implementation validation was executed or claimed. No source/test/CI/migration/docs14/runbook/Controller changes, subagents, staging, commits, pushes, PR/issue changes or external actions occurred. The pre-existing untracked `.codex` entry remains excluded and untouched.

## 5. Stop and handoff

`PA51-PR2-F1` and Reviewer A's scan-operator question are resolved in the revised plan; prior F1–F4 and fix2 wording not directly amended are preserved. No blocker was found for this bounded plan fix. Missing SELECT in a future operator environment remains an explicit permission blocker, not authority for ACL expansion. Stop after these two authored artifacts; fresh independent A/B plan re-review and Controller adjudication remain mandatory before any implementation.
