# Changelog

What changed in what accspine delivers to projects (`.accspine/`, `.agents/skills/accspine-*`).
The newest version comes first.

## From spine 0.26 on

- **Delivered with spine** (hub ADR-0044). acceptance comes with the one installation of spine,
  in `.spine/acceptance/`, at the version of spine. A project uses it once `acceptance` is
  named under `modules` in `.spine/PROFILE.md`; `python3 .spine/spine.pyz modules` then sets up
  the skills `spine-accept-*` and the manifest. Later changes are listed in the changelog of
  spine.

## 0.6

- **Abnahme als Teststufe** (hub ADR-0041, REQ-0048). Jedes Ergebnis in
  `acceptance/runs/req-results.json` trägt `level: acceptance`. Der Checker zählt es nur für
  `validated`, nie im Gate.
- **Download aus dem Repo spine** (hub ADR-0039, REQ-0047). Installieren und aktualisieren mit
  `curl -fsSL https://github.com/flaechsig/spine/archive/refs/heads/dist-acceptance.tar.gz | tar -xz --strip-components=1`.
  Releases tragen den Tag `acceptance/v<version>`.
- **Neuer Name und Ordner** (ADR-0021, hub ADR-0038). accspine heißt jetzt acceptance, die
  Speiche für Abnahme der spine-Familie. Sie installiert nach `.spine/acceptance/` (Werkzeug
  `acceptance.pyz`, mit eigenem `MANIFEST`), ihre Skills heißen `spine-accept-*`, ihr Manifest
  `.spine/spokes/acceptance.yaml`. Den Checker fragt sie unter `.spine/spine.pyz`; ein Projekt
  braucht dafür die Nabe von spine. `spine-update` räumt `.accspine/` und `accspine-*` ab,
  sobald acceptance installiert ist.

## 0.5

- **Acceptance criteria through the docspine checker** (ADR-0020). accspine asks
  `.docspine/docspine.pyz query story` and no longer reads the stories itself; a project needs
  docspine 0.24 or newer.
- **Registered with the hub.** The installation delivers `.spine/spokes/accspine.yaml`.

## 0.4

Findings from the run at blocpress (2026-10-10):

- `protocol`: a run is green only if every acceptance criterion is confirmed; with nothing red
  but open criteria it is **incomplete** (`unvollständig`), in the first line and in the merge
  message (ADR-0018).
- `protocol`: a test case that did not run although the environment has every capability it
  needs is **not run** (`nicht gelaufen`), no longer „not executable“.
- `protocol` writes `acceptance/runs/req-results.json` with the latest result per criterion and
  environment; docspine reads it and checks that the tests name existing criteria (ADR-0019).
  Commit it on the run branch with the protocol.
- `coverage` checks the keyword files under `acceptance/keywords/` too: URLs, paths, selectors,
  driver libraries and calls, status codes and fields of responses belong into the adapter.
- `accspine-derive`: for an interface without description, the adapter follows the code of
  the version under test (not the working copy) and names that version.
- `accspine-triage`: a flaky criterion whose failed attempts failed in the environment
  (connection refused, unreachable, gateway errors) is proposed as environment; other flaky
  criteria stay flaky. The result `wackelig` in the protocol's table stays as it is.

## 0.3.1

Fixes from the first run at a real project (blocpress, 2026-10-10), integration robot-browser:

- `acceptance/lauf.sh` keeps robot options with spaces whole (`--test "US-0017 AC-1*"` was
  split into separate paths). Copy the script again from the integration.
- `lauf.sh` finds Robot in `.venv-acceptance` by itself; `ROBOT=` still overrides it.
- `lauf.sh` repeats only when the attempt before has a red test case; a green run no longer
  leaves an `[ ERROR ] … All tests passed` in `robot1.txt`.
- Installation: keep `.venv-acceptance/` out of version control. Version of a run: beware of
  image labels inherited from the base image.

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
