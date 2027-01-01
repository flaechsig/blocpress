---
name: spine-sec-verify
description: >-
  Phase 4 of the pentest (verification): confirm or dismiss a finding candidate —
  with the smallest possible, harmless proof — and set it to confirmed or dismissed,
  including reproduction, impact and remedy. Use for a single suspicion from
  security-review/, or when /spine-sec-verify is invoked (optionally with a finding ID).
---

# spine-sec-verify

For **one** suspicion you answer exactly one question: can it be triggered reproducibly and
**without harm**? The result is a status change, not a scan. Work against your
own, authorized target within scope.

## Argument

A finding ID, e.g. `/spine-sec-verify F-05`. Without an ID: run `python3 .spine/security/security.py list`,
show the `candidate` entries, propose one.

## Steps

Write the finding and your answer to the person in the project language (`language` in
`.spine/PROFILE.md`).

1. Read the candidate `security-review/<ID>.md` (`## What`). The section headings follow the
   project language (German project: `## Was`, `## Reproduktion`, `## Auswirkung`,
   `## Maßnahme`).
2. **Plan the smallest proof**: the minimal proof of concept that shows the suspicion,
   without modifying or deleting data or endangering availability. Reproduce write/
   delete tests only read-only, or roll them back cleanly at once (as with F-01:
   upload session opened → aborted at once, nothing written).
3. **Execute**, raw output to `logs/04_<short>_<date>.txt`, visual evidence to
   `screenshots/`.
4. **Verdict**:
   - Confirmed → `status: confirmed`. Now `## Reproduction`, `## Impact`,
     `## Remedy` are mandatory (otherwise `check` complains). Assess the real impact, not the
     theoretical one.
   - Dismissed → `status: dismissed`. Under `## What`, **why** it was dismissed. Do not delete.
5. Add the new logs/screenshots to `evidence:`.
6. `python3 .spine/security/security.py check` — must report OK.

## Rules

- No data loss, no availability endangered. When in doubt, stop and think
  (playbook phase 4).
- One finding per run. If a new, independent suspicion comes up along the way, it gets
  its own candidate (`security.py new`), but is verified separately.
- If the finding leads to a code change in the tested project, reference it with `story:`
  (e.g. a spine US) instead of describing the fix here.
- In the **standard run** (`spine-sec-run`), candidates are verified automatically as far as this
  is possible **harmlessly from the analysis**; an active/intrusive proof is not executed
  blindly, but marked as "needs manual check" and reported.
