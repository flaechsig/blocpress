<!-- spine 0.24 · source: standard/en/METHOD.md · do not edit in projects -->

# spine Method

The way of working of the spoke doc: how to specify, decide, build and prove with
the documentation that `STANDARD.md` defines. The section numbers are those the sections had in
`STANDARD.md`, so that references keep working (ADR-0034: the way of working belongs to the
spoke doc, not to the hub).

### 2.7 Branches and teams

spine is designed for one person or a small team of up to about five people.

- **Every change on its own branch.** Specification and building alike; never directly
  on the main branch. The only exception is the first commit that sets up the project.
  Suggested names: `spec/<topic>` for specification, `feat/<topic>` for building,
  `fix/<topic>`, `docs/<topic>`.
- **Merge only when `check` reports `OK`**, with the tests run. A pull request or a merge
  with `--no-ff` keeps the branch visible in the history.
- **IDs become final on the main branch.** On a branch, a new ID takes the next free
  number and counts as a reservation. Before merging, bring the main branch into your
  branch. If two branches took the same number, Git reports a conflict on the file named
  after that ID, because both sides added it. Then abort the merge (`git merge --abort`),
  give your own new artifacts numbers that are free on both sides with
  `python3 .spine/spine.pyz renumber <old> <new>`, commit, and merge again. The
  command updates every reference in `docs/` and lists other files that still contain
  the old ID, such as test names, to be adjusted by hand.
- **After merging, run `render`.** Resolve conflicts in hand-written text as usual. Inside
  a generated region, take either side and run `render`; never resolve a generated region
  by hand.
- **A team shares a remote repository** as its meeting point. Where it lives and who has
  access is the team's decision. Connecting an existing project: create an empty
  repository at the provider, then `git remote add origin <url>` and
  `git push -u origin <main branch>`, with the name of the project's main branch
  (`main` for projects set up by `spine-init`).

### 3.4 Specifying and building

**Specifying and building.** The release for building is a person's decision about a
story, as in sprint planning: the story changes from `open` to `planned`, and with it every
requirement its acceptance criteria name changes from `proposed` to `planned`. A
requirement without an acceptance criterion, such as a quality, is released on its own
(`proposed` → `planned`). Specification work (vision, stories, requirements, architecture,
decisions) writes no code. Building works only on released stories and requirements. This
lets a project specify completely before building, or release and build each story right
away.

**The release is a change of its own.** It is committed before any code of the story; a
single change that moves a requirement from `proposed` to `implemented`, or a story from
`planned` to `verified`, skips a step and the check reports it (`status-transition`).

**Granularity.** The acceptance criterion is the unit that is tested (STANDARD 3.3). A
requirement only refines a criterion: it adds a test condition the criterion does not
state, a rule, a number or a limit, and the criterion names it. A criterion that is already
testable as it stands gets no requirement; a requirement that would only restate it in
English is not written.

## 6 Architecture impact

For every new requirement or change, the question is: must the architecture take
something into account, change, or decide something? Exactly one verdict applies:

| Verdict | Meaning | Consequence |
|---|---|---|
| already covered | the existing architecture covers it | nothing changes; name any constraint the implementation must respect |
| affects chapter | the architecture changes | edit the chapter, with evidence and confidence |
| decision due | an architecture decision is contained | write an ADR |
| no impact | local to an element, below architecture level | nothing to document |

**What is architecture level:** building blocks and their dependencies, runtime
interactions, deployment and operation, cross-cutting concepts (security, caching,
persistence, …), quality requirements, risks, and anything that is a decision.

**What usually is not:** a single endpoint, a UI component, a field on an existing
entity, a rule, a template — as long as no block, dependency, concept or decision is
affected.

Check the effect, not the size. A small field can affect a cross-cutting concept; a
large feature can be entirely local.

### 8.2 Status change

When a requirement passes: set `status: implemented` and add the implementation paths
to `evidence` (section 3.4). In the same change, set the story to `verified` once all its
requirements are `implemented` and every acceptance criterion is proven in the gate (by a
test of its own or by the requirements it names), otherwise to `in-progress` if it is still
`open` or `planned`. Statement, rationale and title stay unchanged.

Without test results, `evidence` and `verification` together prove the requirement, and
`confidence` is set by hand.

### 8.3 Is the proof honest?

A passing test is the entry ticket, not the proof. For each implemented requirement:
split the statement into its clauses (trigger or condition, and response) and check
which clauses the test's assertions actually exercise.

| Verdict | Meaning |
|---|---|
| full | every clause is exercised against real behaviour |
| partial | the core runs, a clause or the actual acceptance is not exercised |
| hollow | the test carries the ID but does not exercise the behaviour |

A finding is either a **test gap** (sharpen the test) or a **requirement defect**
(wrong actor, untestable, overloaded clause). A requirement defect is fixed by
superseding the requirement, not by a test that cements a wrong statement.
