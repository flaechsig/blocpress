<!-- spine 0.74 · source: standard/en/STANDARD.md · do not edit in projects -->

# spine Standard

Version 0.24 (draft)

This document defines the rules for projects that follow docspine (short spine, the name of
its folders, files and skills), a way of developing
in which the documentation is the spine: from vision through requirements and decisions
to code and proof. It applies
equally to people and AI agents. `README.md` explains how to work with the
documentation; this file defines what applies. The project's own values and any
deviations are in `PROFILE.md`. Both files are configuration and live in `.spine/`.

The words **must**, **must not**, **should** and **may** are used in their usual
normative sense.

## 1 Principles

1. **One source per statement.** Every statement lives in exactly one source file.
   Other places refer to it by ID or show it in a generated region (section 4).
   Copied text is an error.
2. **IDs are immutable.** Once an artifact is on the main branch, its ID is never
   renumbered, reused or deleted. Status changes; the number does not. On a branch that
   is not yet merged, a new ID is a reservation (section 2.7). The one exception: on an
   accepted decision of the person, a project archives its epics, stories and requirements
   once as a whole into the neighbour `alt`, where every old ID stays with its content, and
   numbers anew (`archive`, section 11; hub ADR-0055).
3. **The rationale comes first.** What the system does will be visible in the code.
   Why it was decided that way is recorded only here.
4. **Observation is not intention.** Behaviour derived from code is a description,
   not a requirement. Requirements state what is wanted; descriptions state what is.
5. **People decide what applies.** Tools and AI agents propose; files are written
   after a person has approved.
6. **Nothing is invented.** What nobody knows stays `UNKNOWN`, together with the open
   question in the project language, for example `UNKNOWN — open question: …` or
   `UNKNOWN — offene Frage: …`. The word `UNKNOWN` itself is never translated. An open
   question starts a line or a list item with `UNKNOWN`, so that the checker can list it
   in `docs/01-goals/README.md`.
7. **The checker decides what is implemented**, not a person and not an AI agent
   (section 11).
8. **Documentation grows with the changes.** Nothing is documented in advance. A
   chapter exists only once it has content.

## 2 Structure

### 2.1 Layout

The documentation is one document, spread across many files. Its outline is based on
the twelve chapters of arc42, with four deviations: chapter 1 also holds the complete
specification, chapter 9 consists only of the individual decisions, chapter 10 is
generated, and a chapter exists only once it has content.

```
AGENTS.md                     entry point for AI agents (project-specific)
.spine/                    configuration and tool
  STANDARD.md                 this file (from spine)
  PROFILE.md                  project values and deviations
  spine.pyz                the checker (from spine)
  README.en.md                English source of docs/README.md (from spine)
  MANIFEST                    list of the files spine delivered (from spine)
  CHANGELOG.md                what changed in each version (from spine)
  <module>/                   a spoke: its files, skills/ and spoke.yaml (from spine)
  spokes/<module>.yaml        manifests of the spokes in use (set up from <module>/spoke.yaml)
docs/                         the documentation
  README.md                   how to work with this documentation (translated from spine)

  01-goals/                   chapter 1: introduction and goals
    README.md                 entry: epics and stories, open questions, gaps (generated)
    vision.md
    epics/E-<NAME>.md
    stories/US-NNNN.md
    requirements/REQ-NNNN.md
    experiments/EXP-NNNN.md   ideas tried and measured, outside the gate (section 3.10)
  02-constraints.md           chapter 2: constraints
  03-context.md               chapter 3: context and scope
  04-strategy.md              chapter 4: solution strategy
  05-building-blocks/<name>.md  chapter 5: building block view, one block per file
  06-runtime/<name>.md        chapter 6: runtime view, one scenario per file
  07-deployment.md            chapter 7: deployment view
  08-concepts/<name>.md       chapter 8: domain and technical concepts, among them the test strategy
  09-decisions/ADR-NNNN.md    chapter 9: architecture decisions
  10-quality.md               chapter 10: quality requirements (generated)
  11-risks/                   chapter 11: risks and technical debt
    README.md                 overview of all risks (generated region)
    R-NNNN.md, SEC-NNNN.md, TD-NNNN.md
  12-glossary.md              chapter 12: glossary
  diagrams/                   sources and images of large diagrams
  legacy/                     imported old documentation, temporary (section 10)
```

A chapter may be a single file or a folder; the layout above is binding for the
chapters it lists as folders. Projects may add their own folders under `docs/`
(for example `docs/guides/`). They are not checked, except that links into them must
resolve.

### 2.2 Controlling files

| File | Purpose | Edited by hand |
|---|---|---|
| `docs/README.md` | how to work with the documentation | no, translated from spine |
| `.spine/STANDARD.md` | the rules | no, from spine |
| `.spine/PROFILE.md` | project values and justified deviations | yes |
| `.spine/spine.pyz` | the checker | no, from spine |
| `.spine/README.en.md`, `.spine/MANIFEST`, `.spine/CHANGELOG.md` | source of the README, list of delivered files, changes per version | no, from spine |
| `.spine/<module>/` | what a spoke delivers (for example `specification/METHOD.md`), its skills in `skills/` and its manifest `spoke.yaml`, with its own `MANIFEST` | no, from spine |
| `.spine/spokes/<module>.yaml` | manifests of the spokes in use (section 11), set up from `.spine/<module>/spoke.yaml` | no, from spine |
| `AGENTS.md` | entry point for AI agents: where things are, how to check, which skill serves which task (generated region `skills`, section 4) | yes, except the region |
| `.agents/skills/spine-*` | guided workflows for AI agents: those of the hub and of the spokes in use | no, from spine |
| `.agents/skills/<other>` | project-specific workflows | yes |
| `.claude/` and similar | tool-specific settings; refer to `AGENTS.md` only | yes |
| `.spine/journal/` | the journal: where an agent had to read up in spine, or was told how to work, noted with `spine.pyz journal`; the material for feedback to spine. Not versioned (own `.gitignore`), kept by an update | by the agent, through the tool |

Configuration lives in `.spine/`; `docs/` contains only documentation. The README
mentions the configuration files but does not link to them.

Everything that comes from spine is overwritten when the standard is updated.
Changes to it belong in spine, not in the project. The prefix `spine-` is reserved
for skills from spine: project skills use other names. Skills of the hub are named
`spine-<verb>` (`spine-init`, `spine-adopt`, `spine-update`), skills of a spoke
`spine-<short name>-<verb>` or just `spine-<short name>`, with the short names `spec`
(specification), `build` (implementation), `sec` (security), `accept` (acceptance) and
`discover` (discovery) (ADR-0038, ADR-0047). An update removes only skill folders that the
same module delivered before and no longer delivers: a spoke only folders named
`spine-<short name>` or with its own prefix `spine-<short name>-`, the hub only its own
names; nothing removes `spine-*` as a whole. Up to version 0.24 the skills were named `docspine-*`, `secspine-*` and
`accspine-*`; `spine-update` removes those folders.

All rules are in files in the repository. Tool-specific files may make them easier to
use but must not contain rules of their own. The same holds for the skills from
spine: they describe workflows and refer to this standard for the rules. Test:
deleting a tool-specific folder or the folders `.agents/skills/spine-*` must not lose
any rule.

`AGENTS.md` is written in the project language. In a section on the documentation it
contains: one sentence on what the project is; where things are (`docs/README.md`,
`.spine/STANDARD.md`, `.spine/PROFILE.md`, `docs/01-goals/README.md`); and how to
check, in the order of section 11, at the latest before merging and preferably before
every commit. It must not contain architecture content; it points into the document.

### 2.3 Profile

`.spine/PROFILE.md` has this front matter:

```yaml
---
language: de                # language of all documents
model: "1.0"                # version of the model the documentation follows (section 11)
statement_language: en      # language of requirement statements, default: language
sources:                    # permitted values for a requirement's source
  - GDPR Art. 32
  - RFC 6749 (OAuth 2.0)
test_reports:               # optional: limits where JUnit XML reports are read (section 8.1)
  - target/surefire-reports
test_levels:                # optional: the level of a test by its name (section 8.1)
  system: ["*.ui.*WindowTest"]
  integration: ["*.store.*Test"]
criterion_level: system     # optional: the level an acceptance criterion needs, default system
build_assumptions: false    # optional: a build may assume where an answer is missing (section 3.3)
accept_before_merge: false  # optional: a story is accepted on its branch before the merge (METHOD 2.7)
full_build_before_merge: false  # optional, with accept_before_merge: accepted before the full build, which runs before the merge (METHOD 2.7)
criteria_need_requirements: false  # optional: every criterion of a released story names a requirement (section 3.4)
epic_soft_limit: 25         # optional: more valid requirements in an epic make the specification propose to review it
modules: [specification, implementation, acceptance]  # optional: the spokes in use (section 11)
neighbours:                 # optional: other spine projects referred to as <name>:<ID> (section 4)
  hub: ../hub
---
```

Below the front matter, the file lists deviations from this standard, each with a
reason. An empty list is the normal case.

`modules` names the spokes the project uses: `specification`, `implementation`, `security`,
`acceptance`, `discovery`. One installation brings all of them; only the skills and the manifest of a
spoke in use are set up for the agent (section 11), so that each session carries only the
skills the project needs. Without the field, `specification` and `implementation` are in use,
and a spoke that is already set up stays so. A skill may propose to use a spoke when its task
comes up; it changes `modules` only after the person approves.

`neighbours` names the other spine projects the documentation may refer to, each with a
name and its folder relative to the project, such as `hub: ../hub`; the folder must hold a
spine project (`.spine/PROFILE.md`). It is for repositories in which several spine projects
lie side by side, each with its own documentation and IDs. A project whose spokes all write
into one documentation tree does not need it (section 4).

### 2.4 Language

Configuration is in English; documentation is in the project language.

| What | Language |
|---|---|
| `STANDARD.md`, skills | English, copied unchanged |
| `README.md` | `language`, translated from spine's English source |
| text, headings, `title`, `rationale` | `language` |
| generated regions and views | `language` |
| requirement `statement` | `statement_language`, default `language`; spine knows the EARS patterns in `en` and `de` (section 3.4) |
| folder and file names | English |
| front-matter keys and values | English |

The installed version of spine is named in the first line of `.spine/STANDARD.md`.
The translated `README.md` starts with the version of the English source it was
translated from: `<!-- spine 0.1 · from standard/en/README.md -->`. After an update,
the README is translated again from `.spine/README.en.md`. Translations use the terms
in section 12, keep every link and anchor target unchanged, and in Mermaid diagrams
translate only the labels. With `language: en`, the README is copied unchanged.

### 2.5 IDs

| Artifact | ID | File |
|---|---|---|
| Epic | `E-<NAME>`, upper case, descriptive, not numbered | `01-goals/epics/E-<NAME>.md` |
| Story | `US-NNNN` | `01-goals/stories/US-NNNN.md` |
| Requirement | `REQ-NNNN` | `01-goals/requirements/REQ-NNNN.md` |
| Decision | `ADR-NNNN` | `09-decisions/ADR-NNNN.md` |
| Architecture risk | `R-NNNN` | `11-risks/R-NNNN.md` |
| Security risk | `SEC-NNNN` | `11-risks/SEC-NNNN.md` |
| Technical debt | `TD-NNNN` | `11-risks/TD-NNNN.md` |
| Experiment | `EXP-NNNN` | `01-goals/experiments/EXP-NNNN.md` |

`NNNN` is four digits with leading zeros. A new artifact takes the next free number.
The `id` in the front matter must match the file name.

### 2.6 Prerequisites

- **Git.** The project is a Git repository; the checker reports `not-a-git-repository`
  otherwise. Decisions are superseded rather than rewritten, the history is part of the
  proof (section 10), and the checker checks every status change since the main branch,
  commit by commit, each commit against its parents and the working tree against HEAD (during
  a merge not yet committed against HEAD and `MERGE_HEAD`, as the merge commit will be), so that
  merging the main branch into a branch does not turn an older commit of the branch into a
  change; a merge that keeps the status of one parent changes nothing. Releasing a requirement
  for building is therefore a commit of its own. The
  main branch is `main_branch` in the profile, otherwise the target of `origin/HEAD`,
  otherwise `main`, otherwise `master`.
- **Python 3.9 or later** for the checker (section 11).
- **Graphviz or PlantUML**, only to render DOT or PlantUML diagrams with the command
  `diagram` (section 9).

### 2.7 Branches and teams

Moved to `METHOD.md`, the way of working of the spoke doc (METHOD 2.7).

## 3 Artifacts

The model of the artifacts (kinds, fields, permitted values, statuses and the status
transitions they permit, relations) is a schema, `model.yaml`, that the checker carries and
reads (ADR-0034); model version 1.0. This section explains it; where the two differ, the
schema applies.

All source files are Markdown. Artifacts with an ID have YAML front matter.

### 3.1 Vision

`01-goals/vision.md`, no front matter. Sections:

| Section | Required |
|---|---|
| Core statement: the vision in one sentence | yes |
| Problem | no |
| Target group and stakeholders | no |
| Success: how we know it works | no |
| Non-goals: what deliberately does not belong | no |
| Quality goals | no |
| Themes: link to `01-goals/README.md` | no |

Missing answers are written as `UNKNOWN` with the open question (principle 6). The
vision is stable text and contains no status information. Measurable quality goals
become requirements with `category: quality` (section 3.4).

### 3.2 Epic

```yaml
---
id: E-NAME
title: <short title>
---
```

Body: what the theme covers and why. An epic has no `status` field; its status is
derived from its stories (section 3.3). The list of its stories and the list of its valid
requirements (section 3.4) are generated regions.

### 3.3 Story

```yaml
---
id: US-NNNN
title: <short title>
epic: E-NAME                  # must exist
requirements: [REQ-NNNN]      # each must exist; [] is allowed
status: open
evidence: []                  # optional: paths that prove the story
addresses: [SEC-NNNN]         # optional: risks and debts it is needed to close
depends_on: [US-NNNN]         # optional: stories it cannot be built without
supersedes_criteria: [US-NNNN AC-n]  # optional: criteria of other stories it supersedes
accepted_by_test: [AC-n]      # optional: criteria an acceptance test accepts (kind test)
accepted_by_person: [AC-n]    # optional: criteria a person accepts (kind person)
superseded_by: ADR-NNNN       # only with superseded or retired; US-NNNN, ADR-NNNN or its epic
---
```

Body: `As <role> I want <goal> so that <benefit>.`, then why, then acceptance criteria in
the users' terms. A story contains no decisions (those are ADRs).

**Prerequisites.** `depends_on` names the stories this story cannot be built without, by their
subject matter, also in a neighbour (`<neighbour>:US-NNNN`, section 4) (ADR-0053). It is not for
stories that only change the same files; that shows in Git (`work`, section 11). The dependency
belongs to the story: if only one criterion waits, split the story. A story that names itself or
closes a cycle is an error (`dependency-cycle`). A story may be released while a prerequisite is
not yet built, to plan ahead; `check` then prints a hint, not an error: `prerequisite-open` when the
story is `planned` or further and a prerequisite is neither `verified` nor `validated`,
`prerequisite-gone` when a prerequisite is `superseded` or `retired`. The overview shows what a
story that is not yet verified waits for.

**Kind of acceptance.** Every criterion has one kind (hub ADR-0056): `gate` by default, `test`
where it is named in `accepted_by_test` (a real foreign system is involved, an automated test at
level `acceptance` accepts it), `person` where it is named in `accepted_by_person` (only a person
can judge it). An entry that names no criterion of the story, or a criterion in both fields, is
`acceptance-kind-unknown`. `render` writes `— gate suffices` (German `— Gate genügt`) into the
cell **Acceptance** of a criterion of kind gate that has no acceptance result. A story is
`validated` when every criterion is accepted by its kind (gate: proven in the gate; test: a
passing automated result at level `acceptance`; person: a passing result by hand) and a person
accepted the story as a whole: a passing result for the story without criterion, by hand, at
level `acceptance`. A failing result in acceptance keeps a criterion of any kind from being
accepted, also one of kind gate that the gate proves. A story whose every criterion has a passing result at level `acceptance` is
accepted as before; those results stand for the verdict on the story. A build may raise a kind
(gate < test < person), never lower it: a commit with the trailer `Spoke: implementation` that
lowers one is `spoke-out-of-scope`. `query story` gives each criterion its `acceptance_kind`
and the state of its acceptance (`gate`, `acceptance`, and `accepted` by its kind), and each story
`accepted_as_whole` (a verdict on the whole, or every criterion proven in acceptance) and
`validation_missing`, what `validated` still needs: `{"what": "story_verdict"}` or
`{"what": "criterion", "criterion": …, "kind": …, "gate": …, "acceptance": …}` (US-0106 AC-8).

**Superseded criteria.** When a story removes behaviour that a criterion of another story
describes, it names that criterion in `supersedes_criteria` as `US-NNNN AC-n` (hub US-0101). The
person decides this with the release. While the story is `planned`, `in-progress`, `verified` or
`validated`, each criterion it names is superseded. A superseded criterion needs no proof: it is
neither `criterion-not-proven` nor `validated-without-acceptance` nor
`verified-with-open-question`, and `render` writes `↪ superseded by US-NNNN` (German
`↪ abgelöst durch US-NNNN`) into its cells **Gate** and **Acceptance**. The criterion keeps its row
and its ID in the old story, so a test that still names it on the main branch is no
`unknown-test-result`; the build of the superseding story removes that test on its branch. When the
superseding story goes back to `open` or is superseded or retired, the criterion needs its proof
again. An entry that is not of that form, names a criterion that does not exist or one of the
story itself is `superseded-criterion-unknown`; a criterion of the story itself whose content
changes gets a new ID instead. When every criterion of a story is superseded, `check` prints the
hint `criteria-superseded` to retire it (`decide retire --by`). A whole story that another one
replaces is retired with `superseded_by` instead.

**Assumptions.** Where the profile sets `build_assumptions: true`, a build that misses an answer
may make an assumption it can defend and go on, instead of stopping (METHOD 8.2). It records the
assumption in the story under the heading `## Assumptions` (in the project language, German
`## Annahmen`), one line each: `- AC-n (build, open): <sentence>` (German `(Bau, offen)`). The
person confirms it; the line then reads `- AC-n (build): <sentence>` (`decide confirm`, section 11).
An open assumption is a hint of `check` (`assumption-open`), not an error, and a branch with one is
not ready to be merged (`ready`). Only a line that begins with `- AC-n (build` (German `(Bau`) is
an assumption of the build; other text in the section is part of the specification and is not
checked. Such a line that does not follow the form or names a criterion the story does not have is
`assumption-malformed`; assumptions of the build in a project without the switch are
`assumption-without-mode`.

**Acceptance criteria.** A story may state its acceptance criteria under the heading
`## Acceptance criteria` (in the project language, section 12). An acceptance criterion is a
requirement in the words of the person and the unit that is tested (ADR-0041):

- a table with one row per criterion and the columns **Criterion**, **Text** and **Refined
  by**, with their names in the project language (section 12); the person writes these;
- the text is in the words of whoever asked for the story, not a formal notation such as
  Given/When/Then; formalising belongs to the tests;
- every row starts with the criterion's ID `AC-<n>`, unique within the story;
- one observable result per acceptance criterion ("the template appears in the list of
  approved templates", not "approval works");
- **Refined by** names the requirements that refine the criterion (`REQ-NNNN`), or `—`: a
  requirement adds a test condition the criterion does not state, such as a rule, a number
  or a limit. A requirement that would only restate the criterion is not written; the
  criterion is then tested itself (section 8.1);
- an open question is the text of its row (`UNKNOWN — open question: …`, principle 6);
- a `|` inside a cell is written `\|`.

```markdown
## Acceptance criteria

| Criterion | Text | Refined by | Gate |
|---|---|---|---|
| AC-1 | The template appears in the list of approved templates. | — | ✅ proven |
| AC-2 | A name that differs only in upper and lower case is taken as the same. | REQ-0040 | ✅ proven |
| AC-3 | UNKNOWN — open question: what does a designer without approval rights see? | — | open question |
```

An acceptance criterion is **proven in the gate** if it has a passing test of its own or
names a requirement, none of its tests in the gate failed, every requirement it names is
`implemented` and passed, and it or one of these requirements has a passing test at level
`system` (section 8.1). A criterion speaks of the system from outside, so a test of the parts
behind it is not enough: a rule may hold while the user cannot reach it. A requirement that
refines a criterion is proven at any level. A project for which a system test makes no sense
sets `criterion_level` in its profile to a lower level and gives the reason among its
deviations. A proof by hand (`evidence` and `verification`, section 3.4) counts at no level;
only in a project without any test results does it count as before.
Without a passing test at that level the gate shows ⚠️ no system test, and render writes a sentence under the table that says why and where the levels are set (`test_levels`, `criterion_level`). It is **proven in acceptance** if a test at level `acceptance`
passed and none failed (section 8.1), and no result there was given for another text of the
criterion: a result whose `criterion_hash` (section 8.1) is not the fingerprint of today's text
proves nothing, and the cell in **Acceptance** shows ⚠️ text changed instead, unless a valid
result failed. A result without `criterion_hash` counts as before. A `validated` story with such
a criterion is `validated-without-acceptance` (error 26). `render` writes both into the columns **Gate** and,
in projects with acceptance (the spoke installed, or a result at level `acceptance`),
**Acceptance**; it changes no other cell, and without test results it leaves the cells as
they are. Results older than the working tree (section 11) count as none: `render` leaves the
cells and the reached level as they are until the tests run again. A criterion that fresh
results say nothing about shows no test, unless its cell shows proven: since `render` cannot tell
a partial test run from a complete one, it leaves a proven cell that the results say nothing
about, or in **Gate** prove too low, and with it the reached level of the story, and says how many
cells it left; only `render --complete` writes it down. A red cell is always written.
`cell-ahead-of-results` (error 40) reports a proven cell that fresh results do not prove. The cell in **Acceptance** also names, as a word, how the results behind it came
about (`execution`, section 8.1): `✅ proven · manual`, `· automated` or `· manual +
automated`; when red, the kind that is red. It links the protocol of the result that decides
the cell: a red one, otherwise the newest manual verdict, otherwise the newest automated run.
The link is the path in the field `test` of that result, relative to the story; with an
environment in front (`<environment>: <path>`), only the path is linked and the environment is
shown as text. The newest is the one with the latest date (`YYYY-MM-DD`) in the file name of
its protocol, and among equal dates the one read later (later in its file). If `test` names no
file in the project, the cell has no link, and that is no error. The check does not compare these cells (error 11), because tests often run after
`render`; what counts is the check against the test results. Whether the requirements a
criterion names cover it completely, the checker cannot see; that is the audit of section
8.3. The checker still reads the list form of earlier versions (`- AC-1: … (REQ-0040).`);
`migrate` turns it into the table.

Requirements without an acceptance criterion remain for what no criterion states, above all
qualities (`category: quality`), security and data protection. A requirement describes
behaviour at the boundary of the system; how it is spread over layers shows in tests and
`evidence`, not in a second requirement.
When the content of an acceptance criterion changes, it gets a new ID; an ID is never
given again within the story. Corrections of wording that keep the content keep the ID.
The checker sees a change of the text through the **fingerprint** of the criterion: the first
16 hex digits of SHA-256 over its text as UTF-8, the text taken without its ID, without
**Refined by** (or the trailing `(REQ-…)` of the list form) and without the cells `render` writes,
`\|` read as `|`, in Unicode NFC, every run of whitespace one space and none at either end. A
change of whitespace alone keeps the fingerprint. The verdicts of the acceptance carry the
fingerprint of the text they were given for (section 8.1); after a correction of the wording, the
spoke responsible for acceptance writes the new fingerprint to them once the person has
approved.
A story without the section stays valid.

| `status` | Meaning | Proof required |
|---|---|---|
| `open` | candidate, not committed | none |
| `planned` | released for building, with all its acceptance criteria | none |
| `in-progress` | core built, parts open | none |
| `verified` | fully implemented and confirmed | `requirements`, acceptance criteria or `evidence`; every listed requirement is `implemented`; every acceptance criterion is proven in the gate |
| `validated` | verified and accepted: every acceptance criterion is accepted by its kind and a person accepted the story as a whole (or every criterion is proven in acceptance), or a person accepted the story by hand | as `verified`; set by the spoke responsible for acceptance or by a person, never by building |
| `superseded` | replaced by a decision, will not be built this way | `superseded_by` |
| `retired` | was implemented, removed | `superseded_by` |

A story `superseded` without `superseded_by` is discarded: it will not be built, and nothing takes
its place. Its file stays; the history is kept.

A story without requirements is allowed. It is proven through its acceptance criteria, each
by a test of its own (section 8.1), or, without criteria, through `evidence`.

**What the status records.** The status of a story or a requirement records what is built and
proven, not whether someone is working on it (ADR-0050). `in-progress` means that the core is
built and parts are open: a build sets it when parts are still open after it, never when it
begins. That a story is being worked on follows from Git: a local branch not yet merged into the
main branch belongs to a story if it or its working tree changes the story's own text, if its
name contains the story's ID (`feat/us-0012-search`), or if it adds a line outside `docs/`, `.spine/`
and the skills docspine installs (`.agents/skills/spine-*`, `.claude/skills/spine-*`) that names the
story or a requirement one of its criteria names, such as a test (ADR-0052). IDs count as words of
their own, with hyphen or underscore, in any case. What `render` writes is not the story's own text:
generated regions, the cells it fills in the criteria table, the note under it. While a merge is
pending in a working tree, its uncommitted changes count only where they also differ from the commit
merged in. `query story` names these branches for every story, each with why it counts (section 11);
a tool shows them apart from the status.

**A status counts with its commit.** What stands in a working tree and is not yet committed is a
draft of whoever works there; for everyone else the committed state counts (ADR-0051). A tool
reads the committed state, not the working tree of another session: `query <kind> --at <ref>`
(section 11).

The derived status of an epic: `verified` if all its stories are `verified` or `validated`, `open`
if none has started, otherwise `in-progress`. Stories with `superseded` or `retired`
are ignored for this.

### 3.4 Requirement

```yaml
---
id: REQ-NNNN
statement: <exactly one EARS pattern, in statement_language>
obligation: MUST | SHOULD | WILL
status: proposed
category: quality             # optional: marks a quality requirement
epic: E-NAME                  # optional: the epic whose behaviour it states
source: <external norm, or empty for own requirement>   # must be listed in the profile
decisions: [ADR-NNNN]         # optional: the decisions the requirement follows from
confidence: unverified        # only without test results, see below
evidence: []                  # paths to the implementation; see below
verification: <how fulfilment is checked>               # optional
supersedes: REQ-NNNN          # optional
superseded_by: REQ-NNNN | ADR-NNNN   # only with superseded
experiments: [EXP-NNNN]       # optional: the experiments it rests on (section 3.10)
rationale: >-
  <why, in language>
---
```

Body: a heading `## REQ-NNNN — <short title>`, then one to three sentences of context.

**EARS patterns.** The statement follows exactly one pattern, in the statement language
(`statement_language`, else `language`, section 2.4):

| Pattern | Form (`en`) | Form (`de`) |
|---|---|---|
| ubiquitous | `The <system> shall <response>.` | `<System> soll <Reaktion>.` |
| event-driven | `WHEN <trigger>, the <system> shall <response>.` | `Sobald <Auslöser>, soll <System> <Reaktion>.` |
| state-driven | `WHILE <state>, the <system> shall <response>.` | `Solange <Zustand>, soll <System> <Reaktion>.` |
| unwanted behaviour | `IF <condition>, THEN the <system> shall <response>.` | `Falls <Bedingung>, dann soll <System> <Reaktion>.` |
| optional feature | `WHERE <feature>, the <system> shall <response>.` | `Sofern <Merkmal>, soll <System> <Reaktion>.` |

In German, `Sobald` marks an event and `Falls … dann` an unwanted case; `Wenn` is not used,
because it means both. A statement of a valid requirement that follows no pattern of its
language is a hint of `check` (`statement-pattern`), not an error; a language spine has no
patterns for is not checked. A project whose language is not English and that kept English
statements records `statement_language: en`; `migrate` adds it where it is missing.

**Obligation.** `MUST` is binding, `SHOULD` recommended, `WILL` a stated intention.
EARS has no level of obligation, hence the separate field. Views in other languages
show translated values (in German: MUSS, SOLLTE, WIRD).

**Source.** External norms change independently. When one changes, it must be possible
to find all affected requirements in a minute.

| `status` | Meaning | Rule |
|---|---|---|
| `proposed` | described, not released for building | no passing test result |
| `planned` | released for building, not (fully) built | no passing test result |
| `implemented` | built | passing test result **or** a proof by hand: `evidence` **and** `verification` |
| `rejected` | discarded, never built | none |
| `superseded` | replaced by a requirement or a decision | `superseded_by` |

A requirement is atomic; there is no `in-progress`. Partly built means `planned`. If
that happens often, the requirement is cut too coarsely.

A new requirement is always `proposed`.

**Specifying and building.** How the release for building is used is the way of working of the
spoke doc (METHOD 3.4).

**Decisions.** A requirement that follows from a decision names it in `decisions` when
it is written; the decision exists by then. The release for building needs accepted
decisions: a requirement on `planned` or `implemented` must not name an ADR on
`proposed` or `rejected`.

**Confidence.** Has the statement been checked against the running system?
`verified | unverified | contradicted`.
- If test results exist for the requirement (section 8.1), `confidence` is not
  maintained; the checker derives it.
- Otherwise it is maintained by hand. `verified` then requires `evidence` and
  `verification`.

**Evidence.** `evidence` lists paths, and what belongs there depends on whether test
results exist:
- **With test results**, `evidence` lists only the **implementation**. The tests are
  named in the results and are not repeated here. The implementation paths are needed
  to match the requirement to its building block (section 4).
- **Without test results**, `evidence` and `verification` together are the proof by
  hand: `evidence` lists the implementation and whatever proves it (a screenshot, a
  measurement), `verification` says how fulfilment was checked. Implementation paths
  alone prove nothing.

**Quality requirements** carry `category: quality`. Chapter 10 is generated from them.

**Epic.** What the system does lasting is stated by its requirements, arranged by epic; a story
is the order to change it (hub ADR-0054). A requirement names its epic in `epic`. Without the
field it belongs to the epic of the story that lists it in `requirements`. A finished story that
only lists requirements, as a project that moved its behaviour into requirements carries one per
epic, is retired into its epic (`decide retire US-NNNN --by E-NAME`, section 11): its
requirements then name the epic, and `query story` marks such a story with `inventory`. A criterion of any
story may name it in Refined by; a story that lists it in `requirements` must belong to the epic
it names (`requirement-epic-mismatch`). A requirement that is neither `superseded` nor `rejected`,
names no epic and is named by no story is a hint of `check` (`requirement-without-home`), not an
error, because a requirement on its own, such as a quality, is permitted. The page of the epic
shows its requirements that are neither `superseded` nor `rejected`. An implemented requirement
needs its proof in the gate whether or not its story is finished.

**Criteria need requirements.** Where the profile sets `criteria_need_requirements: true`, every
acceptance criterion of a story on `planned` or `in-progress` names at least one requirement in
Refined by (`criterion-without-requirement`). The criterion holds for the acceptance of its story;
the requirement holds lasting and the gate proves it after the story is finished. Criteria of
finished stories and superseded criteria are exempt. Without the entry, a criterion without
requirement is proven by a test of its own (section 3.3).

### 3.5 Decision (ADR)

```yaml
---
id: ADR-NNNN
title: <short title>
status: proposed | accepted | rejected | superseded
date: YYYY-MM-DD              # date of the decision
supersedes: ADR-NNNN          # optional
superseded_by: ADR-NNNN       # only with superseded
experiments: [EXP-NNNN]       # optional: the experiments it rests on (section 3.10)
---
```

Sections:

| Section | Required |
|---|---|
| Context: the problem, the forces, the current state | yes |
| Decision: what applies; rejected alternatives with a short reason, if there were any | yes |
| Rationale: why this option | no, may be part of context or decision |
| Consequences: including the inconvenient ones | yes |

An ADR with `proposed` is under discussion and may be edited directly. From `accepted`
on it is immutable and can only be superseded, with one exception: while nothing refers to it,
it may be corrected. Nothing refers to it means: no requirement names it in `decisions`, no
artifact names it in `superseded_by`, and no artifact other than a proposed ADR names it in
`supersedes`; with `neighbours` in the profile, no neighbour refers to it as `<name>:ADR-NNNN`
either (section 4). A correction goes like this:

1. Set the ADR back to `status: proposed`.
2. Correct its text, and add a line under the consequences with the date and content of the
   correction, in the project language (`Corrected on YYYY-MM-DD: …`, German
   `Korrigiert am YYYY-MM-DD: …`). Earlier correction lines stay.
3. The person accepts it again (`status: accepted`), as a step of their own.

If something refers to the ADR, it is superseded by a new one (section 5). Since the main branch,
the checker reports an ADR set back to `proposed` while something refers to it
(`decision-reset-while-referred`) and a corrected ADR without the line
(`correction-not-noted`); references from neighbours it does not search.

The requirements that follow from an ADR name it in their `decisions` (section 3.4);
the ADR shows them in a generated region. An ADR on `proposed` may already name in
`supersedes` the ADR it is to replace; that one stays unchanged until the new one is
`accepted`. Only an ADR that is `accepted` or already `superseded` can be superseded.

Until version 0.21 the ADR listed its requirements in `requires`. That field is no
longer used; the update moves it into `decisions` of the requirements.

### 3.6 Building block

`05-building-blocks/<name>.md`:

```yaml
---
title: <name of the block>
path: [<code path>, …]        # where the block lives in the code
---
```

Body: responsibility, interfaces, important internals. The requirements the block
realises are a generated region (section 4).

### 3.7 Runtime scenario

`06-runtime/<name>.md`:

```yaml
---
title: <name of the scenario>
stories: [US-NNNN]            # optional: stories the scenario realises
---
```

### 3.8 Risk and technical debt

`11-risks/<ID>.md`, one file per risk or debt:

```yaml
---
id: SEC-NNNN                  # R-NNNN, SEC-NNNN or TD-NNNN
title: <short title>
status: open                  # open | accepted | closed | superseded
severity: medium              # optional: low | medium | high | critical
source: <where it came from>  # optional, free text, e.g. a security test and its date
supersedes: R-NNNN            # optional
superseded_by: SEC-NNNN       # only with superseded
---
```

| Prefix | Kind |
|---|---|
| `R-` | architecture risk: something that may happen |
| `SEC-` | security risk: a gap or weakness an attacker can use |
| `TD-` | technical debt: already there, and it costs continuously |

The kind is part of the ID on purpose: an open security risk can be recognised wherever
there is no front matter, in commit messages, branch names and diffs.

Body of a risk: the risk, its consequence, how it is handled. Body of a debt: the debt
and its consequence.

| `status` | Meaning | Rule |
|---|---|---|
| `open` | not handled yet | none |
| `accepted` | consciously accepted, nothing is done | none |
| `closed` | resolved | every story that addresses it is `verified` or `superseded` |
| `superseded` | replaced, for example by a risk of another kind | `superseded_by` |

A story names a risk in `addresses` only if it is needed to close it. A story that only
touches a risk, prepares its closing or goes beyond it does not name it; the connection
can be described in its text. Whether a risk is resolved is not
written into the story or repeated in the chapter; the risk shows its stories with
their status (section 4).

The kind of a risk does not change. When a risk turns out to be a security risk, a new
`SEC-NNNN` supersedes the `R-NNNN`.

A project without such files may keep chapter 11 as a single file `11-risks.md`
without IDs. Stories can then not refer to risks.

**Other tools.** spine defines what is in `docs/` and how it is checked, `SEC-`
included. It knows no other tools. A tool that writes into `docs/` (for example a
security test) writes artifacts by these rules and defines no format of its own for
them. How open security risks are handled (who sees them, what is pushed) belongs to
the security process, not to spine.

### 3.9 Other chapters

No required front matter. A chapter that is only partly filled carries
`arc42_status: PARTIAL` in its front matter. A missing file means the chapter is
`UNKNOWN`.

### 3.10 Experiment

`01-goals/experiments/EXP-NNNN.md`, one file per idea that is tried and measured:

```yaml
---
id: EXP-NNNN
title: <short title>
status: open                  # open | concluded
verdict: refuted              # only with concluded: confirmed | refuted | inconclusive
story: US-NNNN                # optional: the story it serves
---
```

Body: the hypothesis, the setup (for example a bench of scripted runs), the measurement, the
result, and the reason for the verdict. The numbers and the reason are the valuable part; they
stay when the idea is dropped.

An experiment is **no commitment**. It counts for no gate, changes no status, and needs no
release. Its code lives on a branch of its own (METHOD 2.7); only the experiment is merged, the
code only once a released story takes it over. When an idea carries, it becomes an acceptance
criterion or a requirement as usual, with the measurement in its rationale and the experiment in
`experiments`. A requirement or decision names there the experiments it rests on, also refuted
ones, such as for an option a decision rejects.

| `status` | Meaning | Rule |
|---|---|---|
| `open` | being tried | no `verdict` |
| `concluded` | measured and judged | `verdict` |

A concluded experiment is not rewritten; a new attempt is a new experiment.

## 4 Relations and generated regions

Relations are stated **only in the front matter, in one direction**:

| From | Field | To |
|---|---|---|
| Story | `epic` | Epic |
| Story | `requirements` | Requirements |
| Story | `addresses` | Risks and debts |
| Story | `depends_on` | Stories it cannot be built without |
| Runtime scenario | `stories` | Stories |
| Requirement | `epic` | Epic |
| Requirement | `decisions` | ADRs |
| Requirement, ADR | `experiments` | Experiments |
| Experiment | `story` | Story |
| Building block | `path` | Code; requirements are matched through their `evidence` paths |
| Requirement, story, ADR, risk | `superseded_by` | successor |

Every other direction, and every piece of content shown in more than one place, is
generated into a **generated region** inside a hand-written file:

```markdown
<!-- generated:<type> -->
…
<!-- /generated -->
```

| Type | In | Shows |
|---|---|---|
| `status` | `01-goals/README.md` | epics and stories with status, no counts per status (they would make every two branches that change a status conflict), experiments with status and verdict (where there are any), open questions, open decisions, contradictions, missing chapters |
| `head` | story | right after the front matter: ID and title as heading, link and title of the epic, status |
| `stories` | epic | its stories with status |
| `requirements` | epic | its requirements that are neither superseded nor rejected, with statement and status; only where it has any |
| `requirements` | story | statements and status of its requirements |
| `context` | requirement | the epic it names, the stories whose criteria name it, the story it belongs to with its epic, ADRs it follows from |
| `requirements` | ADR | the requirements that follow from it, with status |
| `realized` | building block | requirements whose evidence lies under its path, without superseded and rejected ones, each with its status as an icon (✅ implemented, 🔵 planned, ⚪ proposed) |
| `scenarios` | story | runtime scenarios that realise it |
| `stories` | risk | the stories that address it, with status |
| `experiments` | story | the experiments that name it, with status and verdict |
| `named` | experiment | the requirements and ADRs that name it in `experiments`, with status |
| `index` | `README.md` of `09-decisions/`, `01-goals/requirements/`, `01-goals/experiments/`, `05-building-blocks/`, `06-runtime/`, `08-concepts/` | a sentence on what the chapter holds after arc42, then its artifacts with title and, where they have one, status |
| `risks` | `11-risks/README.md` | all risks and debts, grouped into architecture risks, security risks and technical debt, with status, severity and stories with their status |
| `skills` | `AGENTS.md`, in the section of spine | which task is done with which skill, for the skills set up (those of the hub and of the spokes in use), and when to note something in the journal (section 2.2); `modules` fills it too. Written only where the region exists |

Generated regions must not be edited by hand. A region that differs from what the
checker would generate is an error. On merge conflicts inside a region, discard the
region and regenerate; `resolve` (section 11) does that for every such conflict of a merge.

Hand-written back references (for example "part of US-0042") must not be written.

**References to a neighbour.** A reference of the form `<neighbour>:<ID>`, such as
`acceptance:US-0012`, names an artifact of a neighbour the profile names under `neighbours`
(section 2.3). It is permitted in the fields `epic`, `requirements`, `decisions`, `depends_on`,
`supersedes`, `superseded_by`, `story` and `stories` and in the text of a document. The checker resolves it in the neighbour,
loaded without its test results, and reports `unknown-reference` if the profile does not name
the neighbour, its folder holds no spine project, or the ID does not exist there; the rules
that read the artifact behind a reference apply to it as to a local one. In particular,
`superseded_by` of a story or requirement may name a neighbour's artifact, and a decision of a
neighbour as successor must be `accepted` or `superseded`. In text, only exactly this form is
checked; free text such as "hub ADR-0043" is permitted and stays unchecked, and so do code
blocks, code spans and generated regions. `render` writes such a reference in a generated region
as a link to the neighbour's file; hand-written text stays as it is. A project without
`neighbours` behaves as before; a reference of this form is an error there.

## 5 Changing instead of rewriting

**Requirement.** A change in content creates a new requirement:
1. Create `REQ-MMMM` with `supersedes: REQ-NNNN`.
2. In `REQ-NNNN`, set only `status: superseded` and `superseded_by: REQ-MMMM`.
   Statement and rationale stay as history.

**Story.** A story that will not be built as described goes to `superseded`; one that
was built and is removed goes to `retired`. Both name the decision in `superseded_by`.

**ADR.** An accepted decision is not edited. A new ADR names the old one in
`supersedes`; the old one gets `status: superseded` and `superseded_by`. Only while nothing
refers to it may it be set back to `proposed` and corrected (section 3.5).

## 6 Architecture impact

Moved to `METHOD.md`, the way of working of the spoke doc (METHOD 6).

## 7 Statements about the current state

Descriptive statements in chapters 2–8 and 11 carry their confidence inline:

```markdown
_(confidence: verified — src/orders/OrderService.java, REQ-0012)_
```

| Value | Meaning |
|---|---|
| `verified` | checked against code, configuration or a proven requirement |
| `unverified` | taken over, not checked |
| `aspirational` | target state, not built |
| `contradicted` | documentation and code disagree |

A contradiction stays visible and is never resolved silently:

```markdown
> [!CAUTION]
> The documentation says X, the code does Y. (contradiction)
```

The checker lists every block marked `(contradiction)` in `docs/01-goals/README.md`. A person
decides how it is resolved.

## 8 Proof

### 8.1 Test results

The checker reads test results from two sources. A project may use either or both.

**JUnit XML reports.** Most test tools can write this format (Maven Surefire, Gradle,
pytest, Jest, Go, .NET). The checker finds the reports itself: every XML file in the
repository whose root is a test suite, outside `.git/`, `docs/`, `.spine/` and the
skill folders. New modules are found without configuration. To limit the search, the
profile names the locations; then only those are read:

```yaml
test_reports: [target/surefire-reports]
```

Every test case counts for each requirement ID (`REQ-NNNN`) that appears in its name or
class name. So the ID must be part of the test's name; for JUnit 5 that is
`@DisplayName("REQ-0012: rejects an empty cart")`. A test case with `<failure>` or
`<error>` counts as failed, with `<skipped>` as skipped, otherwise as passed. JUnit tags
(`@Tag`) do not appear in the reports and cannot be used.

A test case that names a story (`US-NNNN`) tests an acceptance criterion of that story. It
names the criterion right after the story: `US-0012 AC-3: …`. It counts only for the
criterion, never for a requirement, even if requirement IDs appear in the same name. A test
in the build, for example one that drives the application through its user interface, proves
the criterion in the gate. Some tools must be told to write display names into the report;
how to do that for a tool chain is described in the spine repository under `integrations/`.

Where a test name cannot hold a hyphen and the tool writes no display name into the report, as
with a Java method name under Surefire 2, the IDs are written with underscores: `US_0012_AC3_…`
for a criterion, `REQ_0012_…` for a requirement. They count like `US-0012 AC-3` and `REQ-0012`.
A test name that looks like an ID in neither form (`US0012`, `us-0012`, `US_12_AC3`) is not
read as one; the checker warns about it, without error.

**Test levels.** Every result has a level, after ISTQB: `component`, `integration`, `system`
or `acceptance`. The level depends on what is tested, not on the tool or where the test
runs: a test that starts the whole application and drives its user interface is a system
test, even in the build. Only one distinction matters to the checker: results at level
`acceptance` count for acceptance (`validated`) and never in the gate; all others count in
the gate (`verified`) and never for acceptance. A result without a level counts in the gate,
except in a `req-results.json` below `acceptance/runs/`, where acceptance writes its
protocols. Which levels a project has, which tool runs each and which count in the gate is
its **test strategy**, a concept in chapter 8 (`docs/08-concepts/`).

JUnit reports name no level. `test_levels` in the profile gives it: a map from a level to
patterns on the name of a test (`*` matches any text, dots included); a result gets the level
of the first pattern that matches, in the order of the profile. For a JUnit test case the
pattern is matched against its class name, for a result in `req-results.json` against its
field `test`. A result in `req-results.json` may name its level itself; its own level wins
over `test_levels`. Below `acceptance/runs/`, `test_levels` does not apply: a result there
without a level is at level `acceptance`. So a test script need not know the levels; they
stand in one place, the profile. A result without a level counts in the gate, but not as a
system test of an acceptance criterion.

**`req-results.json`.** For tools without such reports, a project writes results in
this format, in any number of files with this name. The checker reads them, and the JUnit reports,
everywhere in the repository except in a folder below the root that holds its own `.git`: a
nested repository or a worktree has results of its own (REQ-0073).

```json
{
  "results": [
    { "req": "REQ-0012", "result": "passed", "test": "OrderServiceTest.rejectsEmptyCart" },
    { "story": "US-0004", "criterion": "AC-2", "result": "passed", "test": "OrderWindowTest.addsItem" },
    { "story": "US-0004", "criterion": "AC-2", "result": "failed", "test": "e2e/order-flow", "level": "acceptance" },
    { "story": "US-0004", "criterion": "AC-3", "result": "passed", "level": "acceptance", "execution": "manual",
      "test": "test laptop: acceptance/protocols/2026-10-12-retest-3.docx", "criterion_hash": "3f9a0c1d2b4e5f60" }
  ]
}
```

`result` is `passed`, `failed` or `skipped`; `level`, `execution` and `criterion_hash` are
optional. `criterion_hash` is the fingerprint of the text of the criterion the result was given
for (section 3.3); `query story` gives it for every criterion. The verdicts of a guided user
acceptance test carry it; a result without it counts as before. How the file is produced is up to
the project.

**Execution.** Independent of its level, a result was produced either by a tool or by a
person: `execution` is `automated` (the default without the field) or `manual`. A manual
result is, for example, the verdict of a person in a guided user acceptance test; its `test`
names the environment and the protocol (`<environment>: <path>`, the path relative to the
project root). A manual result counts only at level `acceptance`; at any other level, or
without a level, the checker reports it (error 36), because the gate is proven by tests that
run in the build. A JUnit report gives the execution as a property of the test case, or of its
test suite for all its cases: `<properties><property name="execution" value="manual"/></properties>`.
Any other value than `automated` or `manual` is error 10.

From both sources together, a requirement counts as passed if at least one result in the
gate is `passed` and none is `failed`.

### 8.2 Status change

Moved to `METHOD.md`, the way of working of the spoke doc (METHOD 8.2).

### 8.3 Is the proof honest?

Moved to `METHOD.md`, the way of working of the spoke doc (METHOD 8.3).

## 9 Diagrams

Diagrams are always kept as text source in the repository, never only as images.

- **Mermaid** for all diagrams in the documentation, including entry pages: flows,
  sequences, class and domain models, state machines. GitHub, IDE previews and Markdown
  readers such as Obsidian render it.
- **Narrow diagrams:** a Markdown reader shows a Mermaid diagram at its natural width and
  cannot scale it. Prefer top to bottom (`flowchart TD`), few participants in a sequence,
  short labels on arrows; paths, parameters and details go into the text or a table
  below the diagram.
- **No ASCII art with box-drawing characters or arrows:** many fonts draw them wider
  than one character, and the lines slip out of place.
- **DOT or PlantUML with a committed SVG** under `docs/diagrams/` for large overviews
  where Mermaid's layout is not enough. The SVG is produced with
  `python3 .spine/spine.pyz diagram`, which renders the source with Graphviz or
  PlantUML and records a checksum of the source in the SVG. The checker compares it with
  the source and reports an image that is missing, was produced otherwise, or belongs to
  an older version of the source (error 12). `docs/legacy/` is not checked.
- **Images without a source** only where none can exist, such as screenshots.

## 10 Legacy

Applies only while `docs/legacy/` exists.

- Statements taken from legacy documentation enter with `confidence: unverified` and
  `derived_from: <path and line range>`.
- Three sources, three degrees of validity: the **code** says what happens, the
  **legacy documentation** what was once intended, a **person** what applies.
- A legacy document or section may be removed only when all four conditions hold:
  1. Its content is taken over: every relevant statement is in the new structure.
  2. Its references are moved: no `derived_from` points to it any more.
  3. It is not the only source: the content demonstrably exists elsewhere.
  4. A person has approved the removal.
- On removal, `derived_from` is replaced by `<name> legacy (git history)`.

## 11 Checker

A command refuses, before it writes anything, an ID it does not process and an option that belongs
to other commands (such as `render --dry-run`); the message names the commands the option belongs to.

The checker is a command-line tool that runs without a build system, as
`python3 .spine/spine.pyz <command>`:

- `check` — validates everything below and fails on any error.
- `check --without-tests` — the same, but skips what needs test results (errors 8, 9
  and 10), for quick checks of the documentation alone.
  Besides errors, `check` prints warnings that do not fail it: a test name that looks like an
  ID but is not read as one (section 8.1), where skills of spine are set up, an
  `AGENTS.md` without the region `skills`, and a file under `docs/` changed on the current branch
  that is also changed on another local branch not yet merged into the main branch, with the
  working tree that branch is checked out in (parallel sessions, METHOD 2.7); a file counts only
  when its own text changed on both branches, without the generated regions and the cells
  `render` writes into the table of acceptance criteria, which `resolve` merges; a story that waits on a
  prerequisite (section 3.3). A warning about a prerequisite starts with its fixed key,
  `prerequisite-open` or `prerequisite-gone`, so that a tool can tell it apart without reading the
  text. When every test result
  is older than the file changed last in the working tree outside `docs/`, `.spine/`,
  `acceptance/runs/`, `acceptance/protocols/` and the results themselves, as after switching to
  another branch, `check` and `render` both say so,
  with both times and that file: run the tests again before trusting the column gate. Results
  below `acceptance/runs/` count for this only where there are no others: a verdict given today
  does not make the results of an older test run fresh. Until then
  `render` leaves the columns **Gate** and **Acceptance** and the reached level as they are.
- `render` — writes generated regions and views.
- `render --without-tests` — the same, but reads no test results: it leaves the columns
  **Gate** and **Acceptance** and the reached level as they are, whatever results, fresh or old,
  lie in the folder. For tools that change a status without running the tests.
- `render --complete` — the same, but the test results come from a complete run: it also
  writes cells down from proven to no test or too low, and the reached level with them
  (section 3.3). Without it, a `render` after running only some tests would write down the
  proof of every story whose tests did not run.
- `proof <story>` — lists for every acceptance criterion of the story the test results that
  count for it in the gate, its own and those of the requirements it names, with result,
  level and report; for a criterion without any it names the forms a test name must take.
- `explain <name or number>` — prints what a rule means, why it exists, its typical cause
  and how to fix it.
- `query <kind> [--at <ref>]` — prints every artifact of a kind as JSON: ID, path, status and
  front matter, for stories also their acceptance criteria with the fingerprint of their text
  (`criterion_hash`, section 3.3) and the story that supersedes them (`superseded_by`, null if
  none) and under `work` the local branches not yet merged into the
  main branch that belong to the story, committed or not, each with the working tree it is checked
  out in, or none, and under `by` why, in this order: `story` (it changes the story's own text),
  `name` (its name names the story), `code` (it adds a line that names the story or one of its
  requirements); section 3.3; the branches `dist` and `public` of the delivery are left out. `by`
  does not tell building from specifying by itself: a branch `spec/us-0012-…` has `name` too. A
  tool that needs the difference looks at `code` or at the prefix of the branches it creates.
  `work` also names the remote-tracking branches (`refs/remotes/<remote>/…`) that belong to the
  story the same way, with `remote`, the name of the remote, and no working tree; a local branch has
  `remote` null. The pointer `<remote>/HEAD` and the main branch of a remote are left out. Every
  entry carries `author` and `date` of its last commit (ISO 8601). spine reads only the refs that
  lie in the repository and fetches nothing: a tool that shows the work of a team fetches first.
  For stories also `assumptions`, each with `criterion`, `text` and `confirmed`, and `inventory`,
  true for a finished story that only lists requirements (section 3.4).
  For requirements also `epic`, the epic it belongs to (its field, else that of the story that
  lists it; null if none), and for epics `requirements`, the IDs of its requirements that are
  neither superseded nor rejected (section 3.4).
  For stories also `depends_on`, each prerequisite as `{id, status}` (`status` is null if it cannot
  be read), and `waiting`, true if a prerequisite is neither `verified` nor `validated` or cannot
  be read (section 3.3); with `--at`, on the same ref, a neighbour's from its working tree. With `--at`, a
  commit, branch or tag, it reads the artifacts as committed there instead of the working tree.
  For epics `status`, derived from their stories as `render` shows it (`verified` when all are
  verified or validated, `open` when none has started, else `in-progress`; superseded and retired
  stories do not count); with `--at` from the stories on that ref. Every artifact carries
  `overlaps`: each other local branch not yet merged into the main branch that changes it too,
  while this branch changes it, as `{branch, worktree}` (`worktree` null when it is not checked
  out), the same `check` names as hints; empty with `--at`.
  `query overlaps` lists every file under `docs/` that overlaps so, chapters and concepts that
  are no artifact included, one entry per branch with `path`, `id` and `kind` (null for a file
  that is no artifact), `branch` and `worktree`; it does not take `--at`. A file overlaps only
  when its own text changed on both branches, as for the hints of `check`.
  Spokes and tools read the documentation this way instead of parsing it (ADR-0034).
- `worktree add <branch> [--from <ref>]` — creates the working tree of a branch for parallel
  work (METHOD 2.7) in `.worktree/<branch>` in the root of the repository, `/` in the branch
  written as `-`, and prints its path and the project folder in it. A new branch starts from the
  main branch, with `--from` from that commit, branch or tag; a local branch is checked out; a
  branch that exists only on `origin` is taken over from there. Where `.gitignore` in the root of
  the repository does not name `.worktree/`, it adds it. It refuses when the folder exists or the
  branch is checked out in another working tree.
- `worktree remove <branch>` — removes the working tree of the branch, wherever it lies, and
  deletes the branch; it refuses while the working tree has uncommitted changes or the branch is
  not merged into the main branch. When the branch is on `origin` too, it prints the command
  that deletes it there.
- `export [--current] [--at <ref>] [--output <file>]` — prints the documentation as one Markdown
  document, for a tool that sets it as a PDF or otherwise: chapters 1 to 12 in the order of arc42,
  each under its name in the project language; in a chapter its README first, then its files by
  name, then its subfolders; `docs/README.md` (how to work with spine) is left out. Every page
  starts with an anchor from its path alone (`<a id="page-01-goals-stories-us-0001">`); a link to a
  page in the document points to its anchor, a link or image to another file of the project to its
  path in the project folder; web addresses and inline code stay. Generated regions keep their
  content without their comments; the front matter does not appear, an artifact lists its fields
  under its title; the symbols in front of a status are dropped, the word stays; the headings of a
  page stand one level under that of the chapter. `--current` leaves out superseded, retired,
  rejected and closed artifacts, a link to one becomes text. `--at` exports a commit, branch or tag.
- `decide <action> <ID>` — writes a decision of the person as its scribe (METHOD 3.4): `release`
  a story (with the requirements its criteria name; it refuses when `supersedes_criteria` names a
  criterion that does not exist) or a requirement without a criterion,
  `withdraw` such a release while nothing of it is built, `accept` an ADR (and sets each ADR it
  names in `supersedes` to `superseded` with `superseded_by`, section 5; it refuses when one of them
  is neither accepted nor superseded), `reject` a proposed ADR,
  `retire` a story or requirement (a story not yet verified becomes `superseded`, with
  `--by <successor>`, a story or an ADR, or discarded without; a verified one becomes `retired` and needs `--by`;
  `--by E-NAME`, its own epic, retires a finished story that only lists requirements and has no
  criterion of its own: every requirement it lists gets `epic: E-NAME` (section 3.4); a
  requirement becomes `rejected`, or `superseded` with `--by`; an implemented one needs `--by`;
  with a requirement as successor it adds the requirement to `supersedes` of its successor),
  `validate` a verified
  story with `--evidence <path> …` and `--verification <text>` (accepted by hand), or without both
  when every acceptance criterion is proven in acceptance (it names the criteria that are not, and
  those whose text changed since the verdict; with `full_build_before_merge: true`, results of other
  stories that are missing are no error but a warning that the full build is still to run, a red test
  is one), `confirm` the open assumptions of a
  criterion (`decide confirm US-0001 AC-2`). A decision the rules do not permit changes nothing and
  says why. It changes only the fields concerned in the front matter, then runs `render` and
  `check`; it does not commit and prints the commit message. With `--dry-run` it writes nothing and
  lists the files it would write.
- `ready` — says whether the current branch is ready to be merged into the main branch (METHOD 2.7):
  `ready`, or `not ready` with one line per reason, each starting with its key: `main-branch`,
  `uncommitted`, `main-not-merged`, `no-results`, `stale-results`, `check`, `open-assumptions`,
  `not-accepted`. Results below `acceptance/runs/` alone are `no-results`: verdicts are no test run.
  `not-accepted` comes only where the profile sets `accept_before_merge: true`, one line per story,
  `not-accepted: US-NNNN: <what is missing>`: the story is `verified` on this branch and was not
  `verified` on the main branch, so this branch finishes it and it is not `validated` yet.
  Test results stay valid when the main branch changed only files under `docs/` since. It reads
  only the repository and fetches nothing. Where the profile sets `full_build_before_merge: true`,
  one file with test results outside `acceptance/runs/` that is older than the last change is enough
  for `stale-results`: results of an old full run together with a new partial run do not suffice.
  Remove old results before the full build, also those of tests that no longer exist.
- `ready --accept <story>` — with `accept_before_merge: true` and `full_build_before_merge: true`: says
  whether the story can be accepted before the full build (METHOD 2.7): `ready for acceptance`, or
  `not ready` with one line per reason: `main-branch`, `uncommitted`, `not-verified` (the story is not
  `verified`), `no-results`, `not-proven` and `stale-results` (each with the story and the criterion
  that results no older than the working tree do not prove in the gate), `failed-tests` (what red tests
  of the gate name, of any story), `check` (the errors of `check --without-tests`) and
  `open-assumptions` of this story. Missing results of other stories and a main branch that is ahead
  are no reason. Without the two switches it exits with 2.
- `resolve` — after a merge with conflicts: resolves every conflict that lies wholly inside a
  generated region with one side, then runs `render` and marks the files as resolved (`git add`);
  it does not commit. A conflict in hand-written text stays with its markers and is listed with
  file and line; then nothing is marked as resolved, and `resolve` runs again once the person has
  resolved it. The verdicts of an acceptance, `acceptance/runs/req-results.json`, it merges entry
  by entry against the common ancestor: verdicts on different stories or criteria are kept from
  both sides, and what one side replaced or dropped stays so; where both sides changed the same
  verdict differently, the conflict stays for the person. Without a conflict it says so and
  changes nothing.
- `next-id <prefix>` — prints the next free ID of a prefix, counting IDs reserved on local
  branches and files in other working trees of the repository, committed or not (METHOD 2.7).
  Spokes and skills number their artifacts this way. A file on a branch or in a working tree
  whose content lies unchanged at the same place in the archive (`archive`) does not count.
- `renumber OLD NEW [OLD NEW …]` — gives artifacts new IDs on a branch not yet merged and
  updates every reference in `docs/`; files outside `docs/` that still name an old ID are listed,
  not changed. Several pairs are renamed in one step, also where old and new numbers overlap
  (`US-0005 US-0004 US-0004 US-0003`); a new ID that exists and is not renumbered itself is refused.
- `archive <folder> --by ADR-NNNN [--dry-run]` — sets the specification up anew (hub ADR-0055):
  epics, stories and requirements move unchanged into a spine project under `<folder>`, which
  the profile names as the neighbour `alt`; references to them in the rest of `docs/` become
  `alt:<ID>`, links point into the archive, files outside `docs/` that name them are listed. It
  refuses without an accepted ADR of the project in `--by`, when the profile names `alt`
  already, or when the folder is not empty. Afterwards numbering starts at 0001, and the check of
  status transitions treats a file whose earlier content lies unchanged in the archive as new.
  Nothing is committed.
- `migrate [--dry-run]` — brings the project to the model version of the checker
  (ADR-0037). It runs the steps of every version after the one in the profile's `model`,
  in order, and records the new version. It only does what is mechanically unambiguous: for
  model 1.0, it removes files of older versions, moves the profile into place, turns
  `requires` at an ADR into `decisions` at its requirements, and renames and numbers the
  acceptance criteria. It runs only on a clean working tree and does not commit;
  `--dry-run` lists the changes and writes nothing. A profile without `model`, or with an
  older one, is `model-not-migrated`; a newer one is `model-too-new`.
- `modules` — sets up the spokes the profile names under `modules` (section 2.3): copies
  their skills from `.spine/<module>/skills/` to `.agents/skills/` and their manifest to
  `.spine/spokes/<module>.yaml`, and removes the skills and the manifest of every other spoke.
  A spoke removes only skill folders with its own prefix; project skills stay. It works
  without a profile, right after the installation.
- `diagram [source …]` — renders DOT and PlantUML sources to SVG with their checksum
  (section 9); without arguments, every image that is not current. Needs Graphviz or
  PlantUML; the other commands do not.

**Order.** `render` runs any time before `check`; it does not need test results.
`check` runs after the tests. After a complete test run, `render --complete` brings the
columns **Gate** and **Acceptance** up to it; `check` reports a cell it would write down
(error 40). Without a test run, `check` cannot know what is
implemented and reports it.

**Integration with build and tests.** A project connects spine to its build so that
the check cannot be forgotten. Whatever the tool chain, an integration must:

1. deliver test results as described in section 8.1 (JUnit XML reports with the
   requirement ID in the test name, or `req-results.json`);
2. run `check` after the tests and fail on any error: either inside the build, or as a
   separate step right after it. In the second case the continuous integration runs
   that step, so that nothing reaches the main branch unchecked;
3. leave `render` outside the build, so that a build never changes files under `docs/`.

How a particular tool chain meets this contract is described in the spine
repository under `integrations/`, one file per tool chain; in a project they are
installed with the skill `spine-build-connect` under `.agents/skills/spine-build-connect/integrations/`.

Connecting the build is an architecture decision and is recorded as an ADR (section 3.5).

**Versions.** Every change to what spine delivers raises its version, named in the
first line of `.spine/STANDARD.md`. `.spine/CHANGELOG.md` describes what changed.

**Installing and updating.** spine is installed and updated with the same command,
which writes only `.spine/`, `.agents/skills/spine-*` and `.claude/skills`. It brings the hub
and every spoke (specification, implementation, security, acceptance, discovery) in one version: the hub
to `.spine/` and its skills to `.agents/skills/`, each spoke to `.spine/<module>/`. The command
ends with `modules`, which sets up the spokes the profile names (section 2.3). After an
update, the skill `spine-update` runs `modules` again, so that the selection stays as it is,
moves a project from the folders of docspine (`.docspine/`, `.secspine/`, `.accspine/`) to
`.spine/`, and translates the README again where needed.
`python3 .spine/spine.pyz version` shows whether a newer version exists, with its
changelog entries and the installation command. It looks online at most once a day
(cache in the user's cache folder, `--now` looks at once) and does not fail without a
network. The skills from spine run it when they start.

**Spokes write in their scope.** A commit of a spoke ends with the trailer `Spoke: <name>`
(ADR-0036). The checker checks every such commit since the main branch against the write scope
in that spoke's manifest (`writes`): which artifacts it may create, which front-matter fields it
may change and which statuses it may set. The text of the specification is outside every scope
unless the manifest names it under `writes.text` (`story: [criteria]`, `adr: [body]`): a row of the
acceptance criteria of a story (the column Text; a row added or removed; not the cells `render`
writes, not **Refined by**) and the text of an ADR outside its generated regions. The statement
of a requirement is a field. A commit without trailer is the person's and is not restricted.

**Spokes show their state.** A spoke may name fields of a story under `show` in its manifest,
with labels for their values per language (`show: {story: {discovery: {de: {drilled: gebohrt}}}}`;
a value without label is shown as it stands). `render` writes their values after the status, in
the head of the story and in the overview of `01-goals/README.md`
(`Status: ⚪ offen · discovery: gebohrt`), as long as the story is not yet verified: a story that is
`verified`, `validated`, `superseded` or `retired` shows only its status, because the proof in the
build says more than the state a spoke keeps.

**Errors.** Every rule has a name, the stable key that skills and spokes refer to, and a
number as its short form (ADR-0035). A finding names both:
`docs/…/REQ-0012.md: status-behind-result (error 9): …`. `explain` prints the long text.

| # | Name | Error |
|---|---|---|
| 1 | `field-invalid` | required front-matter field missing, value not permitted, or a field no longer used (`requires` in an ADR); in the profile also `neighbours` that is no map of names to folders holding a spine project |
| 2 | `id-mismatch` | ID does not match the file name, or is used twice |
| 3 | `unknown-reference` | reference to an ID that does not exist, or a reference `<neighbour>:<ID>` that does not resolve in a neighbour the profile names (section 4) |
| 4 | `source-not-in-profile` | `source` not listed in the profile |
| 5 | `story-verified-without-basis` | story `verified` without `requirements`, acceptance criteria and `evidence` |
| 6 | `story-verified-requirement-open` | story `verified` refers to a requirement that is not `implemented` |
| 7 | `superseded-without-successor` | `superseded` or `retired` without `superseded_by`; a story `superseded` without it is discarded, no error |
| 8 | `implemented-without-proof` | requirement `implemented` without a passing test result and without a proof by hand (`evidence` and `verification`) |
| 9 | `status-behind-result` | requirement `planned` or `proposed`, but a passing test result exists |
| 10 | `unknown-test-result` | test result for a requirement, story or acceptance criterion that does not exist, or test results that cannot be read |
| 11 | `stale-generated-region` | generated region differs from what would be generated |
| 12 | `diagram-not-current` | diagram image missing, not produced with `diagram`, or produced from an older version of its source |
| 13 | `broken-link` | broken relative link |
| 14 | `readme-version-mismatch` | `README.md` was translated from a different spine version than the installed `STANDARD.md` |
| 15 | `evidence-path-missing` | an `evidence` path does not exist |
| 16 | `risk-closed-story-open` | risk `closed`, but a story that addresses it is neither `verified` nor `superseded` |
| 18 | `built-on-open-decision` | requirement `planned` or `implemented`, but an ADR in its `decisions` is `proposed` or `rejected` |
| 19 | `superseded-adr-not-accepted` | an ADR supersedes an ADR that is neither `accepted` nor `superseded` |
| 20 | `criterion-id-invalid` | an acceptance criterion has no ID `AC-<n>`, or its ID occurs twice in the story |
| 21 | `story-names-superseded` | a story that is open or in progress names a superseded or rejected requirement |
| 22 | `verified-with-open-question` | story `verified` or `validated`, but an acceptance criterion is still an open question |
| 23 | `unknown-field` | a field, or a value of an optional field, that neither the model nor a registered spoke defines |
| 24 | `risk-closed-without-story` | risk `closed`, but no story addresses it |
| 25 | `status-transition` | since the main branch, commit by commit, a story or requirement changed its status in a way `model.yaml` does not permit |
| 26 | `validated-without-acceptance` | story `validated`, but an acceptance criterion is not accepted by its kind, or no person accepted the story as a whole, and the story has no proof by hand |
| 27 | `spoke-model-mismatch` | a spoke manifest names model versions that exclude the project's model |
| 28 | `model-too-new` | the profile records a model version newer than the checker's |
| 29 | `not-a-git-repository` | the project is not inside a Git repository |
| 30 | `spoke-out-of-scope` | a commit with the trailer `Spoke: <name>` changes something outside the write scope of that spoke's manifest, such as the text of a requirement, of an acceptance criterion or of an ADR |
| 31 | `reserved-status` | a status the model reserves for a spoke (such as `validated`) was set without that spoke's trailer and without a proof by hand; a merge that takes the status over from one of its parents sets nothing |
| 32 | `model-not-migrated` | the profile records no model version, or one older than the checker's |
| 33 | `old-layout` | the profile is still in the folder of docspine; `spine-update` moves it to `.spine/` |
| 34 | `criterion-not-proven` | story `verified` or `validated`, but an acceptance criterion is not proven in the gate |
| 35 | `superseded-by-open-decision` | an artifact is superseded by an ADR that is neither `accepted` nor `superseded` |
| 36 | `manual-below-acceptance` | a test result with `execution: manual` at a level other than `acceptance`, or without a level |
| 37 | `decision-reset-while-referred` | since the main branch, an ADR was set back from `accepted` to `proposed` and is still `proposed`, but a requirement names it in `decisions`, an artifact in `superseded_by`, or an artifact other than a proposed ADR in `supersedes` |
| 38 | `correction-not-noted` | since the main branch, an ADR was set back from `accepted` to `proposed` and its text changed, but its consequences name no new correction with its date |
| 39 | `dependency-cycle` | a story names itself in `depends_on`, or the stories in `depends_on` form a cycle |
| 40 | `cell-ahead-of-results` | a cell in the column Gate or Acceptance shows proven, but the test results do not prove the criterion |
| 41 | `assumption-malformed` | a line under the assumptions of a story does not follow the form, or names a criterion the story does not have |
| 42 | `assumption-without-mode` | a story has assumptions, but the profile does not set `build_assumptions: true` |
| 43 | `superseded-criterion-unknown` | an entry of `supersedes_criteria` is not of the form `US-NNNN AC-n`, or names a criterion that does not exist or belongs to the story itself |
| 44 | `requirement-epic-mismatch` | a requirement names an epic, but a story of another epic lists it in `requirements` |
| 45 | `criterion-without-requirement` | the profile sets `criteria_need_requirements: true`, but a criterion of a released story names no requirement |
| 46 | `acceptance-kind-unknown` | `accepted_by_test` or `accepted_by_person` names no criterion of the story, or a criterion in both |

**Generated views:**

| File | Content |
|---|---|
| `01-goals/README.md` | the entry into the documentation: counts per status, epics and stories with status, experiments with status and verdict (where there are any), open questions, open decisions (ADRs on `proposed`), contradictions, chapters without content and partly filled chapters. Generated regions are not searched for open questions or contradictions. |
| `10-quality.md` | all requirements with `category: quality` |

## 12 Terminology

Documentation in other languages (`README.md`, generated regions and views) uses these
terms. The German column is binding for projects with `language: de`.

| English | Deutsch |
|---|---|
| acceptance criteria / acceptance criterion | Akzeptanzkriterien / Akzeptanzkriterium |
| criterion, text, refined by (columns) | Kriterium, Text, Verfeinert durch |
| gate, acceptance (columns) | Gate, Abnahme |
| architecture impact | Architekturwirkung |
| building block | Baustein |
| checker | Prüfwerkzeug |
| confidence | Konfidenz |
| controlling files | steuernde Dateien |
| core statement | Kernsatz |
| decision (ADR) | Entscheidung (ADR) |
| epic | Epic |
| evidence | Beleg |
| execution: automated, manual | Durchführung: automatisiert, manuell |
| fingerprint (`criterion_hash`); ⚠️ text changed | Fingerabdruck; ⚠️ Text geändert |
| generated region | generierter Bereich |
| legacy documentation | Altbestand |
| non-goal | Nicht-Ziel |
| obligation | Verbindlichkeit |
| open question | offene Frage |
| profile | Profil |
| proof | Nachweis |
| proof required | Belegpflicht |
| rationale | Begründung |
| requirement | Requirement, Anforderung |
| requirement defect | Requirement-Defekt |
| risk | Risiko |
| runtime scenario | Laufzeitszenario |
| source (norm) | Quelle |
| spoke | Speiche |
| story | Story |
| security risk | Security-Risiko |
| supersede | ablösen |
| test gap | Test-Lücke |
| technical debt | technische Schuld |
| test result | Testergebnis |
| verdict: full / partial / hollow | Verdikt: voll / teil / hohl |
