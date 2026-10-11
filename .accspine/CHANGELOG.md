# Changelog

What changed in what accspine delivers to projects (`.accspine/`, `.agents/skills/accspine-*`).
The newest version comes first.

## 0.3

- New skill `accspine-transfer`: transfers approved classifications and recorded gaps into
  the docspine documentation as prepared calls of `docspine-prove` and `docspine-require`,
  and problems that persist over five runs of an environment as a proposed risk or debt for
  chapter 11. Runs the docspine skills only after approval; never writes `docs/` itself.
- `accspine-derive` records every gap also in `acceptance/luecken.md`, dated, keeping the
  lines already there.

## 0.2

- New skill `accspine-triage`: classifies each red acceptance criterion of a run as product
  defect, test defect or environment, with evidence; a version older than the change that
  implements the criterion is environment. Classifications go into the run protocol (section
  `## Einordnung`) only after the person has approved them.

## 0.1

- First delivery (ADR-0015): the checker `.accspine/accspine.pyz` (`coverage`, `protocol`)
  and the skill `accspine-derive`, which derives acceptance tests from the acceptance
  criteria of a docspine story, with the integration robot-browser.
- Install or update in the project root:
  `curl -fsSL https://github.com/flaechsig/accspine/archive/refs/heads/dist.tar.gz | tar -xz --strip-components=1`
