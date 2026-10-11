# Changelog

What changed in what docspine delivers to projects (`.docspine/`, `.agents/skills/docspine-*`).
The newest version comes first. `docspine-update` shows the entries between the installed and
the new version.

## 0.24

- **A successor must hold** (REQ-0145). An artifact superseded by an ADR that is neither
  `accepted` nor `superseded` is reported (`superseded-by-open-decision`, error 35).
- **The acceptance criterion is the unit** (ADR-0041, REQ-0135 to REQ-0143). An acceptance
  criterion is tested itself; a requirement only refines it with a rule, a number or a limit,
  and a criterion without requirement is no longer an error (former error 17). A test in the
  build named `US-0012 AC-3: …` proves the criterion in the gate. Every result may carry a test
  level after ISTQB (`level`: `component`, `integration`, `system`, `acceptance`); results at
  level `acceptance`, and those below `acceptance/runs/`, count only for `validated`. A story
  that is `verified` needs every criterion proven in the gate (`criterion-not-proven`, error
  34); a story whose criteria are all proven needs neither requirements nor `evidence`. `render` writes the proof of each criterion into the story. A story can be released for
  building: status `planned`. The test strategy of a project is a concept in chapter 8.
  `spine-spec-require` writes requirements only where they refine a criterion and releases a
  whole story (specification REQ-0087, REQ-0088); `spine-build-code` builds released stories
  and gives a criterion without requirement a test of its own, `spine-build-prove` reports a
  criterion its requirements cover only in part, and `spine-build-connect` writes the test
  strategy (implementation REQ-0095 to REQ-0098).
- **`spine-update` also moves the spokes** (REQ-0131 to REQ-0134). Calls of
  `.secspine/secspine.py` and `.accspine/accspine.pyz` in build files and CI configuration move
  to `.spine/security/security.py` and `.spine/acceptance/acceptance.pyz`; comments and the
  names of steps and jobs that name docspine, secspine or accspine now say spine, security or
  acceptance. A push lock of secspine in `.git/hooks/pre-push` is moved with
  `security.py install-hook`. Findings under `security-review/` and acceptance tests under
  `acceptance/` stay as they are.
- **`spine-update` leaves nothing behind** (REQ-0127 to REQ-0130). Calls of
  `.docspine/docspine.pyz` in build files and CI configuration move to `.spine/spine.pyz` with
  the folder, and where `AGENTS.md` or comments next to such a call name the tool docspine, they
  now say spine. The skill runs the new check before it proposes and lists what the update does
  not resolve by itself, for example a risk that is `closed` without a story. Changes of the
  person that are not committed are set aside for the update and restored afterwards.
- **Downloaded from the repository spine** (ADR-0039). Install and update with
  `curl -fsSL https://github.com/flaechsig/spine/archive/refs/heads/dist.tar.gz | tar -xz --strip-components=1`;
  `version` reads the newest version from there. Releases are tagged `spine/v<version>`. The
  spokes security and acceptance have their own branches, `dist-security` and `dist-acceptance`.
- **The architecture leads the building** (implementation ADR-0038). Integrations name
  `language`, `build_tool` and `test_framework` and are arranged by these axes.
  `spine-build-connect` records the integration as an ADR with the field `integration`
  and the constraint in chapter 2, and configures the build only once that ADR is accepted;
  if the build does not fit an accepted ADR, it reports the contradiction. `spine-build-code`
  reads language, framework, style and building block from the architecture before
  building, hands over when something is missing, and reports code that deviates.
- **One family, one folder** (ADR-0038). docspine is now the hub of spine. Everything lives
  below `.spine/`: the checker `.spine/spine.pyz`, `STANDARD.md`, the profile; the spokes
  specification and implementation, which come with the same download, in
  `.spine/specification/` (`METHOD.md`) and `.spine/implementation/`, each module with its own
  `MANIFEST`. The skills are named `spine-init`, `spine-adopt`, `spine-update`,
  `spine-spec-require`, `spine-spec-decide`, `spine-spec-impact`, `spine-build-connect` (was
  `gate`), `spine-build-code` (was `build`) and `spine-build-prove`. A project still in
  `.docspine/` is `old-layout`. **After the update, call `/spine-update`:** it moves the profile
  to `.spine/` and removes `.docspine/` and the `docspine-*` skills, as a commit of its own
  before the migration.
- **The model has a version, and the checker migrates** (ADR-0037). The profile records
  `model: "1.0"`. Without it, or with an older one, the check reports `model-not-migrated`;
  with a newer one `model-too-new`. `migrate --dry-run` lists the mechanical changes, `migrate`
  makes them on a clean working tree without committing: files of older versions, the
  profile in its old place, `requires` at ADRs that becomes `decisions`, old acceptance
  sections renamed and numbered, the model version. **After the update, call
  `/docspine-update`:** it commits the installation, runs the migration as a change of its
  own and does what needs judgement.
- **Skills follow the new rules** (METHOD 3.4, 8.2). `docspine-build` commits a release given
  during building on its own before any code, and sets the story to `in-progress` or
  `verified` in the same change as the requirement. `docspine-require` writes no requirement
  that only restates an acceptance criterion. `docspine-adopt` lists a done story that names
  a rejected or superseded requirement as a contradiction in its plan.
- **Spokes write only in their registered scope** (ADR-0036). A commit with the trailer
  `Spoke: <name>` may only do what `writes` in that spoke's manifest allows
  (`spoke-out-of-scope`). `validated` is reserved for the spoke responsible for acceptance or a
  person with evidence and verification (`reserved-status`).
- **The checker is the access for spokes** (standard 11, ADR-0034): `query <kind>` prints
  artifacts as JSON, `next-id <prefix>` the next free ID, counting local branches.
- **The way of working is its own document** (ADR-0034). Branches and teams, specifying and
  building, architecture impact, status change when building and the honest proof moved from
  `STANDARD.md` to `.docspine/METHOD.md`, with their section numbers. `STANDARD.md` keeps the
  model, the contract and the checker. The skills read both.
- **Spokes register what they add; broken links of the chain are reported** (ADR-0034).
  A spoke brings `.spine/spokes/<name>.yaml` with the prefixes, fields and values it adds and
  the model versions it works with (`spoke-model-mismatch`). A field, or a value of an
  optional field, that neither the model nor a spoke defines is `unknown-field`. New:
  `story-names-superseded`, `verified-with-open-question`, `risk-closed-without-story`.
- **Git is checked, and so are status changes** (standard 2.6, 3). The checker reports
  `not-a-git-repository`, checks every status change of a story or requirement since the
  main branch, commit by commit, and reports a change the model does not permit
  (`status-transition`), for example a requirement built without release. Release for
  building in a commit of its own. The main branch is `main_branch` in the profile,
  otherwise the target of `origin/HEAD`, `main` or `master`. A `validated` story needs a
  passing acceptance test for every criterion, or a proof by hand
  (`validated-without-acceptance`).
- **The model is a schema** (standard 3, ADR-0034). Kinds, fields, values, statuses and their
  transitions are defined in `model.yaml` inside the checker, model version 1.0. Nothing
  changes for a valid project. New story status `validated`: verified and accepted.
- **Rules with names** (standard 11, ADR-0035). Every finding names its rule by name and
  number: `status-behind-result (error 9): …` instead of `error 9: …`. The numbers stay.
  New command `explain <name or number>`: meaning, reason, typical cause and remedy of a
  rule. Skills refer to rules by name from now on.

## 0.23

- **Acceptance criteria with IDs** (standard 3.3, ADR-0031, replaces ADR-0030). The section
  is now `## Acceptance criteria` (German `## Akzeptanzkriterien`), and every acceptance
  criterion starts with its ID: `- AC-1: … (REQ-0040)`, or `- AC-2: UNKNOWN — open
  question: …`. New error 20: an acceptance criterion without ID, or an ID twice in the
  story. When the content of an acceptance criterion changes, it gets a new ID.
  Acceptance tests name the criterion they test (`US-0012 AC-3: …`, or `"criterion"` in
  `req-results.json`); error 10 reports a criterion the story does not have, so a test of a
  changed criterion stands out. **After the update, call `/docspine-update`:** it renames
  the section and numbers the existing items.
- **`addresses` means "needed to close the risk"** (standard 3.8, ADR-0032). A story that
  only touches, prepares or goes beyond a risk does not name it. The overview of chapter 11
  now shows the status of every story; run `render`. `docspine-update` lists risks whose
  stories should be reviewed.
- **Age of the version hint.** When `version` answers from its cache, it says when it last
  checked. The skills use `--now` when the person asks explicitly for a newer version.

## 0.22

- **Requirements name their decision** (standard 3.4, 3.5, ADR-0027). A requirement that
  follows from an ADR names it in the new field `decisions`; the ADR shows these
  requirements in a generated region. The ADR field `requires` is no longer used and is
  reported as error 1. New error 18: a requirement is `planned` or `implemented` although
  an ADR in its `decisions` is `proposed` or `rejected`. New error 19: an ADR supersedes
  an ADR that is not in force. **After the update, call `/docspine-update`:** it moves
  `requires` into `decisions` and lists requirements that mention an ADR only in their
  text. The context region of requirements now says "follows from" instead of "required
  by"; run `render`.
- **Acceptance as completeness probe** (standard 3.3, ADR-0030). A story may list its
  acceptance under `## Acceptance` (in the project language, e.g. `## Akzeptanz`): one
  observable result per item, in the words of whoever asked for it. Every item names its
  requirement or starts with `UNKNOWN`; new error 17 reports an item with neither, error 3
  a requirement that does not exist. Stories without the section are not affected.
  `docspine-require` writes the acceptance from the user's view before it drafts
  requirements.
- **Acceptance tests** (standard 8.1). A test case that names a story (`US-NNNN`) counts
  only for that story, never for a requirement in the same name, and is not part of the
  gate. `req-results.json` accepts entries with `"story"` instead of `"req"`. Error 10 also
  reports results for stories that do not exist.

## 0.21

- **Risks, security risks and technical debt with IDs** (standard 3.8, ADR-0029). Chapter 11
  can be a folder `docs/11-risks/` with one file per entry: `R-NNNN`, `SEC-NNNN` or
  `TD-NNNN`, status `open`, `accepted`, `closed` or `superseded`, optional `severity`. A
  story names what it works on in the new field `addresses`. `render` shows the stories at
  each risk and writes an overview grouped by kind into `docs/11-risks/README.md`. New
  error 16: a risk is `closed` while a story that addresses it is not done. `renumber`
  keeps the prefix of a risk. A single file `11-risks.md` without IDs still works;
  `docspine-update` offers to migrate numbered risks.
- **Other tools** (such as secspine) write into `docs/` only by these rules (standard 3.8).

## 0.20

- **Skills are named `docspine-*`** instead of `spine-*` (standard 2.2, ADR-0026), so that
  skills of several tools of the spine family (docspine, secspine, …) can live side by
  side in one project. Call `/docspine-init`, `/docspine-require` and so on. After the
  update, call `/docspine-update`: it removes the old folders `.agents/skills/spine-*`.
  Project skills named `docspine-*` must be renamed, because the prefix is now reserved.

## 0.19

- **Building blocks show only requirements in force** (standard 4). The generated
  region `realized` leaves out superseded and rejected requirements; they stay as
  history in their own files. Run `render` once after the update.

## 0.18

- **Hint on newer versions** (standard 11, ADR-0025). The new command
  `python3 .docspine/docspine.pyz version` shows whether a newer version exists, with
  its changelog entries and the installation command. It looks online at most once a
  day, keeps the answer in the user's cache folder (`--now` looks at once), and does
  not fail without a network. `spine-require`, `-impact`, `-decide`, `-build`, `-prove`
  and `-gate` run it when they start and offer to install a newer version.
- **The prefix `spine-` is reserved** for skills from docspine (standard 2.2). Project
  skills use other names, because an update overwrites `.agents/skills/spine-*` and
  removes folders docspine no longer delivers. The test for tool-specific folders now
  also covers the docspine skills: removing them must not lose any rule.
- **Four new skills complete the cycle:** `spine-impact` checks what a requirement means
  for the architecture and gives one verdict; `spine-decide` records a decision as an
  ADR; `spine-build` builds a released requirement, test first, hands back when the
  requirement or the architecture has a gap, and changes the status; `spine-prove`
  explains the check's errors and audits whether tests really prove the requirements.

## 0.17

- **Outdated diagram images are reported** (error 12, standard 9). The new command
  `python3 .docspine/docspine.pyz diagram` renders DOT and PlantUML sources to SVG with
  Graphviz or PlantUML and records a checksum of the source in the SVG; the check
  compares it. Existing SVGs without a checksum are reported until rendered once with
  `diagram`. Graphviz and PlantUML are needed only for this command.
- **`spine-adopt` learnt from its second run:** file extensions change in the move
  commit, so Git keeps the history; links resolve from the old location; relations the
  standard does not allow are listed in the plan; unchecked content of agent files goes
  to `docs/legacy/`.
- **`spine-adopt` learnt from its third run (3dPacMan):** a project may live in a
  subfolder of a repository; a `.gitignore` higher up that hides the installation is
  named; requirements written as prose get an EARS statement as a suggestion while the
  original text stays; an obligation without equivalent (`KANN`, `MAY`) becomes `SHOULD`
  with a note; a story with several epics keeps the first; features built after the
  documentation last changed become contradictions; links into build output become
  plain paths.
- **`spine-gate` without tests:** for a project without automated tests the check runs
  as a step of its own without test results, and requirements are proven by hand.

## 0.16

- **New skill `spine-adopt`** brings an existing project with code and documentation under
  docspine: it takes stock, proposes a target for every part in one plan, and moves the
  documentation on a branch, file moves before content changes so the history is kept.
- **`spine-gate` replaces an existing traceability gate** instead of running beside it, and
  moves requirement references from tags or comments into the test's display name.

## 0.15

- **Maven integration: integration tests.** Failsafe needs the same reporter setting as
  Surefire, otherwise requirements proven by integration tests count as not proven.
- **Narrow diagrams** (standard 9): Markdown readers cannot scale Mermaid diagrams; prefer
  top to bottom, few participants, short labels, details below the diagram.

## 0.14

- **Code spans stay in listed lines:** open questions and contradictions in the overview
  (`01-goals/README.md`) lost text in backticks. They are now listed as written.

## 0.13

- **The checker finds JUnit XML reports itself** anywhere in the repository; the profile
  field `test_reports` becomes optional and only limits the search.
- **The check may run as a separate step right after the build** (integration contract,
  standard 11), run by the continuous integration. The Maven integration uses this for
  multi-module projects instead of an extra module.
- **Maven integration corrected:** the reporter needs `usePhrasedTestCaseClassName`
  as well, otherwise a requirement ID in the display name of a class is lost. Notes on
  parameterized tests (`{displayName}` in the name pattern) and on multi-module projects
  (the check runs in a small last module).

## 0.12

- **Rules moved from the skills into the standard:** how the README is translated (2.4),
  what `AGENTS.md` contains (2.2), the requirement heading (3.4), quality goals become
  requirements (3.1), connecting the build is an ADR (11). `UNKNOWN` keeps its English
  keyword with the question in the project language (principle 6). The skills refer to
  these sections instead of repeating them.
- **`spine-init` names the main branch `main`** (`git init -b main`), independently of
  the machine's Git configuration. The remote instructions in the standard use the
  project's own main branch name.
- **Skills name conflicting instructions.** If an earlier instruction or a remembered
  note conflicts with a step, the skill says so and asks, instead of skipping the step
  silently (found in a trial: an old note suppressed `git init`, first commit and remote).
- **Error 12 is marked as not yet checked** in the standard. It applies only to large
  diagrams in DOT or PlantUML with a committed SVG; Mermaid diagrams cannot go stale.

## 0.11

- **Diagrams in Mermaid,** also on the README: ASCII art slipped out of place in many
  fonts (standard section 9).
- **Open decisions** in `docs/01-goals/README.md`: ADRs on `proposed` are listed, and
  the count of decisions links to the decisions folder.
- **Skills talk less:** compact proposals, short summaries, one approval per run except
  for steps that act outside the repository or are hard to undo, errors in plain words
  instead of numbers, "the check" instead of tool names.
- **`spine-init`** treats every folder as a real project, explains why Git, and that a
  remote is only needed for a team.

## 0.10

- **Small teams** (up to about five people, standard 2.7): every change on its own branch,
  merged only when `check` reports `OK`; IDs become final on the main branch.
- **New command `renumber OLD NEW`:** gives an artifact a new ID when two branches took
  the same number, updates every reference in `docs/`, and lists other files that still
  contain the old ID (such as test names).
- **Skills propose a branch** before writing on the main branch; `spine-init` makes the
  first commit and helps connecting a remote repository the team has created.

## 0.9

- **`spine-gate` also sets up a new build,** connected from the start, when the project
  has none yet; it picks the integration from the tool chain named in the constraints.
  The Maven integration has a tested minimal `pom.xml` for this.
- **`spine-gate` proposes the status change** for requirements whose tests already pass,
  in the same step, because a passing test on a `planned` requirement fails the build
  (error 9).
- **`spine-init`** recommends `spine-gate` before the first build file or test, also in
  `AGENTS.md`.
- **Specifying and building are separate.** `proposed` means described, `planned` means
  released for building; a person decides the release. Specification skills write no
  code; new requirements are always `proposed`; building works only on `planned`
  requirements. `spine-require` suggests the next story by default instead of building.
- **Git is a prerequisite** (standard 2.6), like Python. `spine-init` checks it, offers
  `git init` for a new folder, and offers the first commit at the end.
- **Positioning:** docspine is a way of developing with the documentation as its spine,
  from vision to code and proof. Designed for one person; small teams follow in 0.10.

## 0.8

- **New skill `spine-gate`:** recognises the tool chain, applies the matching integration
  step by step with explanations, and checks the result. The integrations travel with it
  in `.agents/skills/spine-gate/integrations/`.

## 0.7

- **Integration contract** in the standard (section 11): deliver test results, run
  `check` after the tests and fail the build on errors, keep `render` outside the build.
  `render` may run any time before `check`.
- **Integrations per tool chain** in the docspine repository under `integrations/`. First:
  `maven-junit5`, now including `check` in the Maven build (`exec-maven-plugin`).

## 0.6

- **Stricter proof.** An implemented requirement needs a passing test result or a proof
  by hand: `evidence` **and** `verification`. Implementation paths alone no longer count.
  Requirements proven by hand without `verification` now report error 8.
- **`check --without-tests`** checks the documentation without test results.
- **Order:** run the tests, then `render`, then `check`. `spine-init` writes this order
  into `AGENTS.md`, with the project's test command first.

## 0.5

- **Test results from JUnit XML reports.** The checker reads the reports named in the
  new profile field `test_reports`; each test case counts for every `REQ-NNNN` in its
  name or class name. For JUnit 5, put the ID in `@DisplayName`. Example for Maven:
  `examples/maven-junit5/` in the docspine repository. `req-results.json` still works.

## 0.4

- **New skill `spine-require`:** turns a need into a story with requirements (EARS), in
  dialogue, and checks the result.

## 0.3

- **No more `docs/STATUS.md`.** Counts, open questions, contradictions and chapters
  without content now appear in `docs/01-goals/README.md`, below the epics and stories.
  `spine-update` removes the old `docs/STATUS.md`.

## 0.2

- **Configuration moved to `.docspine/`.** `STANDARD.md` and `PROFILE.md` now live in
  `.docspine/`; `docs/` contains only documentation. `spine-update` moves an existing
  `docs/PROFILE.md` and removes `docs/STANDARD.md`.
- **No version in the profile.** The field `docspine:` in `PROFILE.md` is no longer used;
  `spine-update` removes it. Error 14 now compares the README with the installed standard.
- **New skill `spine-update`** to finish an update. `spine-init` only sets up.
- **`spine-init` writes first stories** for each theme.
- **The README** is based on arc42 and mentions the configuration files instead of
  linking them. Its English source is `.docspine/README.en.md`.
- **New:** `.docspine/MANIFEST` (delivered files), `.docspine/CHANGELOG.md` (this file),
  `.docspine/LICENSE` (0BSD).

## 0.1

First delivered version: standard, checker (`check`, `render`), skill `spine-init`.
