---
name: spine-accept-transfer
description: >-
  Transfer the findings of acceptance test runs into the spine documentation according
  to acceptance: approved classifications and recorded derivation gaps become prepared calls
  of spine-build-prove or spine-spec-require, and problems that persist over five runs become a
  proposed risk or debt for chapter 11. Never writes docs/ itself; runs the spine skills
  only after approval. Use after runs were classified, when gaps from derivation are
  pending, or when the person calls /spine-accept-transfer.
---

# spine-accept-transfer

The specification learns from the runs (acceptance ADR-0004). You decide which finding goes
where, prepare the call of the spine skill that owns it, and run it only after the person
has approved it (ADR-0016). What is written into `docs/` is decided by spine and the
person, never by you.

Talk to the person in the project language (`language` in `.spine/PROFILE.md`).

## Rules for the whole run

- **Never write `docs/` yourself.** Changes to `docs/` happen only through the skills of
  spine (`spine-build-prove`, `spine-spec-require`, `spine-spec-impact`) and only after the
  person has approved the transfer (ADR-0005, ADR-0016).
- **Only approved classifications.** Use the rows of the section `## Einordnung` (or
  `## Classification`) of the run protocols; a red result without approved classification is
  not transferred. Point to `spine-accept-triage` for those.
- **Nothing for the noise.** Test defects, green results and a single environment problem
  are not transferred; say why in one line.

## Step 0 — Read (silently)

1. The run protocols under `acceptance/runs/`, newest first: environment, version, results
   per criterion, and the approved classifications with their evidence.
2. `acceptance/luecken.md`: the gaps found during derivation, one dated line each.
3. For each criterion concerned: its story (`docs/01-goals/stories/`) with the current
   acceptance criteria, and the requirement it names with its status.
4. Whether the spine skills are installed (`.agents/skills/spine-spec-*` and `spine-build-*`, or
   the same under `.claude/skills/`).

## Step 1 — Decide per finding

| Finding | Transfer |
|---|---|
| product defect, the criterion's requirement is `implemented` | `/spine-build-prove REQ-NNNN`: suspected hollow test (REQ-0024) |
| product defect where each requirement is met on its own, but their combination breaks; or behaviour that no requirement demands | `/spine-spec-require US-NNNN "<the missing rule>"` (REQ-0025) |
| gap from `luecken.md` whose criterion still exists with this ID | `/spine-spec-require US-NNNN "<sharpen AC-n: …>"` as proposal or open question (REQ-0025) |
| gap whose criterion has a new ID by now, or no longer exists | nothing, already handled |
| the same criterion `wackelig` (flaky) or classified `Umgebung` in each of the last **five** runs of the same environment | proposal of a risk `R-` or debt `TD-` for chapter 11 via `/spine-spec-impact` (REQ-0026) |
| fewer than five such runs, a single environment problem | nothing yet; say how many of five |
| test defect, green result | nothing |

Count runs per environment: only protocols of the same environment, consecutive, newest
first. A run in between where the criterion was green breaks the series.

## Step 2 — Report

One line per finding, in exactly this form:

```
US-NNNN AC-n → <target> – <occasion with evidence>
```

with `<target>` one of `/spine-build-prove REQ-NNNN`, `/spine-spec-require US-NNNN "…"`,
`R-/TD- für Kapitel 11 über /spine-spec-impact` or `nichts` (`nothing`). Then ask the person
to approve the transfers, one by one or all together.

## Step 3 — After approval

- With the spine skills installed: run each approved call in this session, one after
  the other. Each spine skill asks its own approval for what it writes into `docs/`.
- Without them: do not imitate them. Give the approved calls as a list for the person and
  name the installation of spine as the way to run them.

Report which calls ran, which are still open, and that nothing else changed.
