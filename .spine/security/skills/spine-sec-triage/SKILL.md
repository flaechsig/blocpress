---
name: spine-sec-triage
description: >-
  Morning triage after a (nightly or manual) scan run: hold new raw logs in logs/
  against the existing findings, create real new suspicions as candidates,
  sort out noise and duplicates, give a prioritized short overview. Use after
  a scanner run, or when invoked as /spine-sec-triage.
---

# spine-sec-triage

You turn the raw scan yield into a short, sorted list: what is **new**, what is
**noise**, what is worth verifying. You create candidates; you confirm nothing (that is
`spine-sec-verify`).

## Procedure

Write findings and your answer to the person in the project language (`language` in
`.spine/PROFILE.md`).

1. **What is new?** Hold the most recent `logs/03_*`/`logs/0x_*` against the existing
   `security-review/` (`python3 .spine/security/security.py list`). Do not duplicate hits that
   already have a finding.
2. **Separate the noise**: merge known false positives, informational notes, and duplicates
   across scanners. Noise stays in the log and does not become a finding.
3. **New candidates**: for each real new suspicion `python3 .spine/security/security.py new F-NN "…"`
   with the number from `python3 .spine/security/security.py next-id`,
   front matter + `## What`, `source` set to the scanner, `evidence` set to the log. The section
   headings follow the project language (German project: `## Was` / `## Reproduktion` /
   `## Auswirkung` / `## Maßnahme`).
4. **Prioritize**: short list, sorted by severity, with one sentence per entry on what
   should be verified next.
5. `python3 .spine/security/security.py check` — must report OK.

## Tone

- Brief. An overview, not a retelling of every log entry.
- Honest about uncertainty: "Scanner says X, not yet confirmed" is the right tone
  for candidates.
- Do not exaggerate. A quiet run with no new real suspicion is a good result.
