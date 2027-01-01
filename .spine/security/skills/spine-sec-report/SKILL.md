---
name: spine-sec-report
description: >-
  Phase 6 of the pentest (report): check the findings and regenerate security-review/report.md,
  assess the risk of each finding (severity × likelihood), name open gaps. Use when an interim
  status or the final report is due, or when /spine-sec-report is invoked.
  In projects with architecture docs (spine), also transfer the confirmed findings into
  chapter 11 following the rules of spine (one SEC risk per finding).
---

# spine-sec-report

You deliver the report — the actual deliverable of the test. The report is **generated**,
not written by hand: the truth lives in `security-review/`.

## Steps

Write findings, risks, stories, the report and your answer to the person in the project
language (`language` in `.spine/PROFILE.md`).

1. `python3 .spine/security/security.py check` — must report OK. Fix defects (missing
   Reproduction/Remedy sections in confirmed findings, dead evidence paths, duplicate IDs) in
   the findings first. The section headings follow the project language (German project:
   `## Was`, `## Reproduktion`, `## Auswirkung`, `## Maßnahme`).
2. `python3 .spine/security/security.py render` — writes `security-review/report.md`.
3. **Review**, do not embellish: is the risk rating of each finding right (severity ×
   likelihood)? Is the remedy concrete and actionable? Is proof of the fix missing for
   `verified`?
4. **Name the gaps**: what was **not** tested (scope limits, open phases, e.g. an
   authenticated test still pending). Honesty about the coverage belongs in the
   report.
5. Give the person a short status + the path to the report. Do not copy the whole report into
   the chat.

## spine mode: distill findings into the architecture docs

If you detect architecture documentation following spine in the project (`.spine/STANDARD.md`),
the **lasting** insight belongs there, not only in `security-review/` (ADR-0007).
What goes into `docs/` is governed by **spine**, not by security (ADR-0008): format, IDs, references
and checks are defined in `.spine/STANDARD.md`. You write there only according to these rules.

Which path applies is decided by the spine version in the first line of
`.spine/STANDARD.md` (`<!-- spine X · … -->`):

### spine 0.21 or newer: one `SEC-` per finding

First read `.spine/STANDARD.md` section 3.8 (risks and debts). Then —
**propose, then execute after approval**:

1. **If chapter 11 still exists as a single file `docs/11-risks.md`**, first propose the migration
   with `spine-update` and continue afterwards. Without migration, take the transition path
   below; never create both side by side.
2. **One file per confirmed finding** `docs/11-risks/SEC-NNNN.md`. The number comes from the
   checker: `python3 .spine/spine.pyz next-id SEC` (also counts numbers on other
   branches). `status: open`, `severity` **unchanged from the finding**, `source` with test and date
   (example in a German project: „Security-Test 2026-10-07“; in an English one: "Security test
   2026-10-07"). Text: risk, consequence, remedy — in your own words, without
   logs, payloads or paths from `security-review/` (those are local).
3. **Reconcile instead of duplicating.** You read the existing risks via the checker
   (`python3 .spine/spine.pyz query risk`). If an existing risk already covers the finding: if it is a
   `SEC-`, extend it there. If it is an `R-` that turns out to be a security topic, propose a new
   `SEC-` with `supersedes: R-NNNN`; the `R-` becomes `superseded`.
4. **Stories for the fix** are something you propose; they are created following the rules of
   spine (`spine-spec-require`). The story names its risk in `addresses`. No manual references
   in either direction, no "fixed on …" — spine shows the state
   on the risk. An epic (e.g. `E-SECURITY`) is a proposal; the name belongs to the project.
5. **Dismissed findings** do not become a risk. A relevant "checked, no risk" belongs as text
   in `docs/11-risks/README.md`, above the generated section.
6. **You do not change the severity of a confirmed finding**, neither in the finding nor in the risk.
   If you consider it wrong, say so in the report; the person can change it, via a
   status change of the finding or a new finding (ADR-0011). The checker reports a
   later change of `severity` by security (`spoke-out-of-scope`).
7. **Commit yourself, with trailer.** You commit the risks and changes in `docs/11-risks/`
   yourself, on the security branch, with the line `Spoke: security` at the end of the
   commit message. Only then does the checker verify that security stays within its area
   (hub ADR-0036). You create a story for the fix with `spine-spec-require` in a separate
   commit **without** this line: stories do not belong to the area of security.
8. **Fixed** is not set by security: a `SEC-` becomes `closed` when its stories are `verified`;
   spine checks that. In a retest round, security only checks whether the finding is really
   gone (`spine-sec-verify`).

### Older spine version: transition

Until the project has spine 0.21 or newer, the previous path applies: per confirmed finding one
row in a separate section "Security test findings" (German project: „Security-Test-Befunde“) in
`docs/11-risks.md`, prefix `SEC-1`, `SEC-2`, …, columns ID, risk, severity, status
(`offen`/`behoben`), story (German project: ID, Risiko, Schwere, Status, Story). Propose
the update of spine at the same time.

### In both cases

- **`security-review/` is work in progress** — add it to the project's `.gitignore`
  (security already protects `logs/` and `certs/`). The `report.md` stays local.
- Run the spine check (`render`, then `check`) until it reports OK.
- **Fixing** the findings is the job of the target project (its own branches), not of security.
- **Public repo** (ADR-0009): the new `SEC-` and their stories stay on the
  security branch until they are `closed`; fix branches branch off from it. Point this out,
  and point out the pre-push block (`security.py install-hook`) if it is missing.

## Rules

- Never change `report.md` by hand — its header says so, `render` overwrites it. Always make
  changes in the findings.
- Do not talk a severity up and do not play one down. The risk is severity × likelihood
  in the real context of this system.
- Fixed findings stay in the report (as `verified`) — the path from suspicion to fix is the
  proof that testing took place.
