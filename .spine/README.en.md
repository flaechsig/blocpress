<!-- spine 0.74 · source: standard/en/README.md · do not edit in projects -->

# Documentation according to spine

This documentation is based on [arc42](https://arc42.org) and maintained with
[docspine](https://github.com/flaechsig/docspine), short spine (the name of its folder `.spine/`,
its checker and its skills `spine-*`): requirements, architecture and
decisions form **one document**, spread across many small files, connected by fixed IDs
and controlled by a checker. The documentation is the spine of the development: tests
prove requirements, and the build checks that documentation and code agree. This page
explains
the structure and the way of working. What applies in detail is in
`.spine/STANDARD.md`, this project's values are in `.spine/PROFILE.md`.

- **What it is about:** [Vision](01-goals/vision.md)
- **Where things stand:** [Epics, stories and their status](01-goals/README.md)

## Structure

The documentation is **one document**, based on the twelve chapters of
[arc42](https://arc42.org). Chapter 1 also holds the complete specification, so that
requirements and architecture do not drift apart in two documents. Chapter 9 consists
of the individual decisions, chapter 10 is generated, and a chapter exists only once
it has content.

| Chapter | Content |
|---|---|
| 1 Goals | vision, epics, stories and requirements, experiments; overview with status |
| 2 Constraints | what is fixed from outside: technology, norms, organisation |
| 3 Context | neighbouring systems and users |
| 4 Strategy | the fundamental solution approach |
| 5 Building blocks | the parts of the system, one block per file |
| 6 Runtime | how the parts interact, one scenario per file |
| 7 Deployment | where things run |
| 8 Concepts | domain and technical concepts that apply across the system |
| 9 Decisions | architecture decisions (ADRs) |
| 10 Quality | quality requirements, generated |
| 11 Risks | risks and technical debt |
| 12 Glossary | terms |

Folders, file names and metadata are in English; the content is in the project
language. The exact layout is in `.spine/STANDARD.md`, section 2.1.

## Controlling files

Besides the content, a few files control how the documentation is worked on: the rules
(`STANDARD.md`), this project's values (`PROFILE.md`), the entry point for AI agents
(`AGENTS.md`) and the skills. Some of them come from spine and must not be edited
in the project. Which ones, and why, is in `.spine/STANDARD.md`, section 2.2.

## How the parts fit together

```mermaid
flowchart LR
    V[Vision] --> E[Epic] --> S[Story] --> R[Requirement]
    T[Test] --> R
    RS[Runtime scenario] --> S
    B["Building block<br/>(via the code path)"] --> R
    A["ADR<br/>(decision → testable consequence)"] --> B
```

- Every statement has **exactly one source file**. Other places refer to it by ID or
  show its content in a generated region (`<!-- generated:… -->`). Never edit such
  regions by hand.
- **IDs are immutable.** If a requirement changes in content, a new one is created and
  the old one is superseded.
- **The checker decides whether something is implemented**, not a person and not an
  AI: a requirement counts as implemented when a test or a piece of evidence proves it.

## Way of working

Work runs as a cycle. Each step has a skill (`spine-*`) that guides through it. The
skills follow the open Agent Skills standard and work with various AI tools. Without
skills it works just the same; the rules are in `.spine/STANDARD.md`.

```mermaid
flowchart TD
    start([Start: vision]) --> req["Require<br/>epic · story · criteria"]
    req --> imp{"Impact on the<br/>architecture?"}
    imp -- decision due --> dec["Decide<br/>ADR"]
    imp -- chapter affected --> arch["Update<br/>architecture"]
    imp -- no impact --> rel
    dec --> rel
    arch --> rel
    rel["Release<br/>story open → planned"] --> build["Build<br/>code · test · status"]
    build --> prove["Prove<br/>does the test really check<br/>the requirement?"]
    prove --> chk{"Check OK?"}
    chk -- yes --> req
    chk -- no --> build
    build -. gap found .-> req
```

| Step | What happens | Skill |
|---|---|---|
| **Start** | A first description turns into vision, themes and constraints. Whatever is open stays as a question. | `spine-init` |
| **Require** | A need becomes a story with acceptance criteria: who, what, why, how to check. A requirement is added only where it refines a criterion with a rule, a number or a limit. | `spine-spec-require` |
| **Try** | An idea that is not decided yet is tried and measured as an experiment, on a branch `explore/<topic>`: hypothesis, measurement, verdict. Nothing is committed to; a confirmed idea becomes a criterion or requirement resting on the experiment, a refuted one leaves nothing behind but the experiment. | `spine-spec-explore` |
| **Check impact** | Must the architecture take something into account, change or decide something? | `spine-spec-impact` |
| **Decide** | A due decision is recorded with alternatives and rationale. | `spine-spec-decide` |
| **Release** | A described story is released for building (`open` → `planned`), with its criteria and the requirements that refine them. This is a person's decision. | `spine-spec-require` |
| **Build** | Code and test are written for a released story; each test carries the ID of the criterion (`US-0012 AC-3`) or of the requirement it proves. Once they pass, the status changes. | `spine-build-code` |
| **Prove** | Does the test really check what the criterion or requirement demands, or does it only carry the ID? | `spine-build-prove` |

The skills come from the hub and from the spokes the project uses (`modules` in
`.spine/PROFILE.md`): specification (`spine-spec-*`) and implementation (`spine-build-*`) by
default, security (`spine-sec-*`) and acceptance (`spine-accept-*`) where the project needs them.
All of them are installed in `.spine/`; only those in use are set up for the agent. A skill may
propose to use another spoke; it is added only after the person approves.

Specifying and building are separate: the specification steps never write code, and
building starts only with a release. You can work through the whole specification first
and build later, or release and build each story right away.

Four rules apply in every step:

- **People decide what applies.** Skills and AIs propose; files are written after
  approval.
- **Nothing is invented.** What nobody knows stays `UNKNOWN`, with the open question.
- **Gaps lead back.** If building shows that a requirement is missing or the
  architecture does not hold, go back to the matching step instead of bridging the gap
  in code.
- **Every change on its own branch.** Merged into the main branch only when the check
  reports `OK`. IDs become final there; this is what lets a small team work in parallel
  (`.spine/specification/METHOD.md`, section 2.7). Several sessions on one machine work the same
  way, each in a working tree of its own; `next-id` hands out numbers none of them uses yet.

## Status and proof

A story goes through these states. A person releases it; building moves it on; the check
confirms `verified` from the test results.

```mermaid
stateDiagram-v2
    [*] --> open: described
    open --> planned: released (person)
    planned --> in_progress: first part built
    planned --> verified: built in one change
    open --> in_progress
    in_progress --> verified: every criterion proven in the gate
    verified --> validated: every criterion proven in acceptance
    verified --> in_progress: proof breaks
    in_progress: in-progress
```

`superseded` and `retired` are final. A requirement refines an acceptance criterion and is
released with its story:

```mermaid
stateDiagram-v2
    [*] --> proposed: described
    proposed --> planned: released with its story
    planned --> implemented: test passes
    implemented --> planned: proof breaks
    proposed --> rejected
    proposed --> superseded
    planned --> superseded
    implemented --> superseded: replaced (requirement or ADR)
```

An acceptance criterion has no status anyone sets. The table of criteria in each story shows
how each one is proven, derived from the test results every time `render` runs:

| Shown | Meaning |
|---|---|
| ✅ proven | a test of its own (`US-NNNN AC-n: …`) passes and none fails, every requirement that refines it is implemented and passes, and it or one of these requirements has a passing system test |
| ❌ failed | a test of its own, or one of a refining requirement, fails |
| ⚠️ no system test | everything passes, but only tests of the parts behind it: neither it nor a refining requirement has a passing test that drives the system from outside |
| — no test | neither a test of its own nor a refining requirement proves it |

**Gate** is the barrier before merging: the build with its tests and the check. What is proven
there makes a story `verified`: built right. **Acceptance** checks against a running
environment whether the result serves its purpose: the right thing built; it makes a story
`validated`. The column appears only in projects that have acceptance. It also says how a
criterion was proven there, `· manual` (the verdict of a person, for example in a guided user
acceptance test), `· automated` or `· manual + automated`, and links the protocol behind the
verdict. If the text of a criterion changed after a verdict, the verdict no longer counts and the
cell shows ⚠️ text changed: a new content gets a new ID, a corrected wording a renewed verdict. Which test levels a project has, which tool runs each and what counts in the gate
is its test strategy, a concept
in chapter 8 (`docs/08-concepts/`).

Instructions for wiring the checker into a build or adopting an existing project, and
for installation, are on the [spine page](https://github.com/flaechsig/docspine).

## Acknowledgements

spine invents little; it combines proven work:

- **[arc42](https://arc42.org)** by Gernot Starke and Peter Hruschka: the outline of
  this document and the idea of documenting architecture pragmatically and step by step.
- **[IREB](https://www.ireb.org)** (International Requirements Engineering Board) with
  the CPRE syllabus: the terms and principles of requirements engineering on which
  vision, story and requirement build.
- **[EARS](https://alistairmavin.com/ears/)** (Easy Approach to Requirements Syntax) by
  Alistair Mavin and colleagues: the sentence structure that makes requirements
  unambiguous and testable.
- **[Architecture Decision Records](https://adr.github.io)**, described by Michael
  Nygard: record decisions with their rationale, never rewrite them, only supersede.
- **[ISTQB](https://www.istqb.org)** (International Software Testing Qualifications Board)
  with the Foundation Level syllabus: the vocabulary of test basis, test condition, test
  level, verification and validation.
- **[Mermaid](https://mermaid.js.org)** by Knut Sveidqvist and the community: diagrams
  as text.
- **[Agent Skills](https://agentskills.io)**, published by Anthropic as an open
  standard, and **[AGENTS.md](https://agents.md)**: tool-independent ways to give AI
  agents workflows and an entry point.
- The **docs-as-code** movement: keep, check and version documentation in the
  repository like code.
