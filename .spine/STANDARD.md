<!-- spine 0.24 · source: standard/en/STANDARD.md · do not edit in projects -->

# spine Standard

Version 0.24 (draft)

This document defines the rules for projects that follow spine, a way of developing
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
   is not yet merged, a new ID is a reservation (section 2.7).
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
docs/                         the documentation
  README.md                   how to work with this documentation (translated from spine)

  01-goals/                   chapter 1: introduction and goals
    README.md                 entry: counts, epics and stories, open questions, gaps (generated)
    vision.md
    epics/E-<NAME>.md
    stories/US-NNNN.md
    requirements/REQ-NNNN.md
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
| `.spine/<module>/` | what a spoke delivers (for example `specification/METHOD.md`), with its own `MANIFEST` | no, from spine |
| `.spine/spokes/<module>.yaml` | manifests of the spokes (section 11) | no, from spine |
| `AGENTS.md` | entry point for AI agents: where things are, how to check | yes |
| `.agents/skills/spine-*` | guided workflows for AI agents | no, from spine |
| `.agents/skills/<other>` | project-specific workflows | yes |
| `.claude/` and similar | tool-specific settings; refer to `AGENTS.md` only | yes |

Configuration lives in `.spine/`; `docs/` contains only documentation. The README
mentions the configuration files but does not link to them.

Everything that comes from spine is overwritten when the standard is updated.
Changes to it belong in spine, not in the project. The prefix `spine-` is reserved
for skills from spine: project skills use other names. Skills of the hub are named
`spine-<verb>` (`spine-init`, `spine-adopt`, `spine-update`), skills of a spoke
`spine-<short name>-<verb>` with the short names `spec` (specification), `build`
(implementation), `sec` (security) and `accept` (acceptance) (ADR-0038). An update removes
only skill folders that the same module delivered before and no longer delivers: a spoke
only folders with its own prefix, the hub only its own names; nothing removes `spine-*` as
a whole. Up to version 0.24 the skills were named `docspine-*`, `secspine-*` and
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
statement_language: en      # language of requirement statements, default en
sources:                    # permitted values for a requirement's source
  - GDPR Art. 32
  - RFC 6749 (OAuth 2.0)
test_reports:               # optional: limits where JUnit XML reports are read (section 8.1)
  - target/surefire-reports
---
```

Below the front matter, the file lists deviations from this standard, each with a
reason. An empty list is the normal case.

### 2.4 Language

Configuration is in English; documentation is in the project language.

| What | Language |
|---|---|
| `STANDARD.md`, skills | English, copied unchanged |
| `README.md` | `language`, translated from spine's English source |
| text, headings, `title`, `rationale` | `language` |
| generated regions and views | `language` |
| requirement `statement` | `statement_language` (default `en`, because WHEN and IF blur in many languages) |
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

`NNNN` is four digits with leading zeros. A new artifact takes the next free number.
The `id` in the front matter must match the file name.

### 2.6 Prerequisites

- **Git.** The project is a Git repository; the checker reports `not-a-git-repository`
  otherwise. Decisions are superseded rather than rewritten, the history is part of the
  proof (section 10), and the checker checks every status change since the main branch,
  commit by commit; releasing a requirement for building is therefore a commit of its own. The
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
derived from its stories (section 3.3). The list of its stories is a generated region.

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
superseded_by: ADR-NNNN       # only with superseded or retired
---
```

Body: `As <role> I want <goal> so that <benefit>.`, then why, then acceptance criteria in
the users' terms. A story contains no decisions (those are ADRs).

**Acceptance criteria.** A story may state its acceptance criteria under the heading
`## Acceptance criteria` (in the project language, section 12). An acceptance criterion is a
requirement in the words of the person and the unit that is tested (ADR-0041):

- a list in the words of whoever asked for the story, not a formal notation such as
  Given/When/Then; formalising belongs to the tests;
- every acceptance criterion starts with its ID `AC-<n>:`, unique within the story;
- one observable result per acceptance criterion ("the template appears in the list of
  approved templates", not "approval works");
- an acceptance criterion names the requirements that **refine** it (`REQ-NNNN`): a
  requirement adds a test condition the criterion does not state, such as a rule, a number
  or a limit. A requirement that would only restate the criterion is not written; the
  criterion is then tested itself (section 8.1);
- an open question stands after the ID (`AC-4: UNKNOWN — open question: …`, principle 6).

```markdown
## Acceptance criteria

- AC-1: The template appears in the list of approved templates.
- AC-2: A name that differs only in upper and lower case is taken as the same (REQ-0040).
- AC-3: UNKNOWN — open question: what does a designer without approval rights see?
```

An acceptance criterion is **proven in the gate** if it has a passing test of its own or
names a requirement, none of its tests in the gate failed, and every requirement it names is
`implemented` and passed. It is **proven in acceptance** if a test at level `acceptance`
passed and none failed (section 8.1). `render` shows both for each criterion in a generated
region of the story (`<!-- generated:criteria -->`); without test results it leaves the region
as it is. The region is a view: the check does not compare it (error 11), because tests often
run after `render`; what counts is the check against the test results. Whether the requirements a criterion names cover it completely, the checker cannot
see; that is the audit of section 8.3.

Requirements without an acceptance criterion remain for what no criterion states, above all
qualities (`category: quality`), security and data protection. A requirement describes
behaviour at the boundary of the system; how it is spread over layers shows in tests and
`evidence`, not in a second requirement.
When the content of an acceptance criterion changes, it gets a new ID; an ID is never
given again within the story. Corrections of wording that keep the content keep the ID.
A story without the section stays valid.

| `status` | Meaning | Proof required |
|---|---|---|
| `open` | candidate, not committed | none |
| `planned` | released for building, with all its acceptance criteria | none |
| `in-progress` | core built, parts open | none |
| `verified` | fully implemented and confirmed | `requirements`, acceptance criteria or `evidence`; every listed requirement is `implemented`; every acceptance criterion is proven in the gate |
| `validated` | verified and accepted: every acceptance criterion is proven in acceptance, or a person accepted the story by hand | as `verified`; set by the spoke responsible for acceptance or by a person, never by building |
| `superseded` | replaced by a decision, will not be built this way | `superseded_by` |
| `retired` | was implemented, removed | `superseded_by` |

A story without requirements is allowed. It is proven through its acceptance criteria, each
by a test of its own (section 8.1), or, without criteria, through `evidence`.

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
source: <external norm, or empty for own requirement>   # must be listed in the profile
decisions: [ADR-NNNN]         # optional: the decisions the requirement follows from
confidence: unverified        # only without test results, see below
evidence: []                  # paths to the implementation; see below
verification: <how fulfilment is checked>               # optional
supersedes: REQ-NNNN          # optional
superseded_by: REQ-NNNN | ADR-NNNN   # only with superseded
rationale: >-
  <why, in language>
---
```

Body: a heading `## REQ-NNNN — <short title>`, then one to three sentences of context.

**EARS patterns.** The statement follows exactly one pattern:

| Pattern | Form |
|---|---|
| ubiquitous | `The <system> shall <response>.` |
| event-driven | `WHEN <trigger>, the <system> shall <response>.` |
| state-driven | `WHILE <state>, the <system> shall <response>.` |
| unwanted behaviour | `IF <condition>, THEN the <system> shall <response>.` |
| optional feature | `WHERE <feature>, the <system> shall <response>.` |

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

### 3.5 Decision (ADR)

```yaml
---
id: ADR-NNNN
title: <short title>
status: proposed | accepted | rejected | superseded
date: YYYY-MM-DD              # date of the decision
supersedes: ADR-NNNN          # optional
superseded_by: ADR-NNNN       # only with superseded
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
on it is immutable and can only be superseded.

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

## 4 Relations and generated regions

Relations are stated **only in the front matter, in one direction**:

| From | Field | To |
|---|---|---|
| Story | `epic` | Epic |
| Story | `requirements` | Requirements |
| Story | `addresses` | Risks and debts |
| Runtime scenario | `stories` | Stories |
| Requirement | `decisions` | ADRs |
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
| `status` | `01-goals/README.md` | counts, epics and stories with status, open questions, open decisions, contradictions, missing chapters |
| `stories` | epic | its stories with status |
| `requirements` | story | statements and status of its requirements |
| `context` | requirement | epic and story it belongs to, ADRs it follows from |
| `requirements` | ADR | the requirements that follow from it, with status |
| `realized` | building block | requirements whose evidence lies under its path, without superseded and rejected ones |
| `scenarios` | story | runtime scenarios that realise it |
| `stories` | risk | the stories that address it, with status |
| `risks` | `11-risks/README.md` | all risks and debts, grouped into architecture risks, security risks and technical debt, with status, severity and stories with their status |

Generated regions must not be edited by hand. A region that differs from what the
checker would generate is an error. On merge conflicts inside a region, discard the
region and regenerate.

Hand-written back references (for example "part of US-0042") must not be written.

## 5 Changing instead of rewriting

**Requirement.** A change in content creates a new requirement:
1. Create `REQ-MMMM` with `supersedes: REQ-NNNN`.
2. In `REQ-NNNN`, set only `status: superseded` and `superseded_by: REQ-MMMM`.
   Statement and rationale stay as history.

**Story.** A story that will not be built as described goes to `superseded`; one that
was built and is removed goes to `retired`. Both name the decision in `superseded_by`.

**ADR.** An accepted decision is not edited. A new ADR names the old one in
`supersedes`; the old one gets `status: superseded` and `superseded_by`.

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

**Test levels.** Every result has a level, after ISTQB: `component`, `integration`, `system`
or `acceptance`. The level depends on what is tested, not on the tool or where the test
runs: a test that starts the whole application and drives its user interface is a system
test, even in the build. Only one distinction matters to the checker: results at level
`acceptance` count for acceptance (`validated`) and never in the gate; all others count in
the gate (`verified`) and never for acceptance. A result without a level counts in the gate,
except in a `req-results.json` below `acceptance/runs/`, where acceptance writes its
protocols. Which levels a project has, which tool runs each and which count in the gate is
its **test strategy**, a concept in chapter 8 (`docs/08-concepts/`).

**`req-results.json`.** For tools without such reports, a project writes results in
this format, in any number of files with this name:

```json
{
  "results": [
    { "req": "REQ-0012", "result": "passed", "test": "OrderServiceTest.rejectsEmptyCart" },
    { "story": "US-0004", "criterion": "AC-2", "result": "passed", "test": "OrderWindowTest.addsItem" },
    { "story": "US-0004", "criterion": "AC-2", "result": "failed", "test": "e2e/order-flow", "level": "acceptance" }
  ]
}
```

`result` is `passed`, `failed` or `skipped`; `level` is optional. How the file is produced
is up to the project.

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

The checker is a command-line tool that runs without a build system, as
`python3 .spine/spine.pyz <command>`:

- `check` — validates everything below and fails on any error.
- `check --without-tests` — the same, but skips what needs test results (errors 8, 9
  and 10), for quick checks of the documentation alone.
- `render` — writes generated regions and views.
- `explain <name or number>` — prints what a rule means, why it exists, its typical cause
  and how to fix it.
- `query <kind>` — prints every artifact of a kind as JSON: ID, path, status and front matter,
  for stories also their acceptance criteria. Spokes read the documentation this way instead
  of parsing it (ADR-0034).
- `next-id <prefix>` — prints the next free ID of a prefix, counting IDs reserved on local
  branches too (section 2.7). Spokes number their artifacts this way.
- `migrate [--dry-run]` — brings the project to the model version of the checker
  (ADR-0037). It runs the steps of every version after the one in the profile's `model`,
  in order, and records the new version. It only does what is mechanically unambiguous: for
  model 1.0, it removes files of older versions, moves the profile into place, turns
  `requires` at an ADR into `decisions` at its requirements, and renames and numbers the
  acceptance criteria. It runs only on a clean working tree and does not commit;
  `--dry-run` lists the changes and writes nothing. A profile without `model`, or with an
  older one, is `model-not-migrated`; a newer one is `model-too-new`.
- `diagram [source …]` — renders DOT and PlantUML sources to SVG with their checksum
  (section 9); without arguments, every image that is not current. Needs Graphviz or
  PlantUML; the other commands do not.

**Order.** `render` runs any time before `check`; it does not need test results.
`check` runs after the tests. Without a test run, `check` cannot know what is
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
which writes only `.spine/`, `.agents/skills/spine-*` and `.claude/skills`. The download
`spine` brings the hub with the spokes specification and implementation; security and
acceptance have downloads of their own and write `.spine/<module>/`, their skills and
their manifest. After an update, the skill `spine-update` moves a project from the folders
of docspine (`.docspine/`, `.secspine/`, `.accspine/`) to `.spine/`, translates the README
again where needed and removes skills a module no longer delivers (by comparison with that
module's `MANIFEST`).
`python3 .spine/spine.pyz version` shows whether a newer version exists, with its
changelog entries and the installation command. It looks online at most once a day
(cache in the user's cache folder, `--now` looks at once) and does not fail without a
network. The skills from spine run it when they start.

**Errors.** Every rule has a name, the stable key that skills and spokes refer to, and a
number as its short form (ADR-0035). A finding names both:
`docs/…/REQ-0012.md: status-behind-result (error 9): …`. `explain` prints the long text.

| # | Name | Error |
|---|---|---|
| 1 | `field-invalid` | required front-matter field missing, value not permitted, or a field no longer used (`requires` in an ADR) |
| 2 | `id-mismatch` | ID does not match the file name, or is used twice |
| 3 | `unknown-reference` | reference to an ID that does not exist |
| 4 | `source-not-in-profile` | `source` not listed in the profile |
| 5 | `story-verified-without-basis` | story `verified` without `requirements`, acceptance criteria and `evidence` |
| 6 | `story-verified-requirement-open` | story `verified` refers to a requirement that is not `implemented` |
| 7 | `superseded-without-successor` | `superseded` or `retired` without `superseded_by` |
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
| 26 | `validated-without-acceptance` | story `validated`, but an acceptance criterion is not proven in acceptance and the story has no proof by hand |
| 27 | `spoke-model-mismatch` | a spoke manifest names model versions that exclude the project's model |
| 28 | `model-too-new` | the profile records a model version newer than the checker's |
| 29 | `not-a-git-repository` | the project is not inside a Git repository |
| 30 | `spoke-out-of-scope` | a commit with the trailer `Spoke: <name>` changes something outside the write scope of that spoke's manifest |
| 31 | `reserved-status` | a status the model reserves for a spoke (such as `validated`) was set without that spoke's trailer and without a proof by hand |
| 32 | `model-not-migrated` | the profile records no model version, or one older than the checker's |
| 33 | `old-layout` | the profile is still in the folder of docspine; `spine-update` moves it to `.spine/` |
| 34 | `criterion-not-proven` | story `verified` or `validated`, but an acceptance criterion is not proven in the gate |
| 35 | `superseded-by-open-decision` | an artifact is superseded by an ADR that is neither `accepted` nor `superseded` |

**Generated views:**

| File | Content |
|---|---|
| `01-goals/README.md` | the entry into the documentation: counts per status, epics and stories with status, open questions, open decisions (ADRs on `proposed`), contradictions, chapters without content and partly filled chapters. Generated regions are not searched for open questions or contradictions. |
| `10-quality.md` | all requirements with `category: quality` |

## 12 Terminology

Documentation in other languages (`README.md`, generated regions and views) uses these
terms. The German column is binding for projects with `language: de`.

| English | Deutsch |
|---|---|
| acceptance criteria / acceptance criterion | Akzeptanzkriterien / Akzeptanzkriterium |
| architecture impact | Architekturwirkung |
| building block | Baustein |
| checker | Prüfwerkzeug |
| confidence | Konfidenz |
| controlling files | steuernde Dateien |
| core statement | Kernsatz |
| decision (ADR) | Entscheidung (ADR) |
| epic | Epic |
| evidence | Beleg |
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
| story | Story |
| security risk | Security-Risiko |
| supersede | ablösen |
| test gap | Test-Lücke |
| technical debt | technische Schuld |
| test result | Testergebnis |
| verdict: full / partial / hollow | Verdikt: voll / teil / hohl |
