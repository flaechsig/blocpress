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
- **Trying without committing: `explore/<topic>`.** An idea that is to be tried and measured
  before anyone commits to it is an experiment (STANDARD 3.10). Its code lives on a branch
  `explore/<topic>`; there, code needs no released story and no requirement, and nothing in the
  specification changes. Record the hypothesis first, then measure, then the result and the
  verdict. Only the experiment is merged into the main branch. The code is not: when the idea
  carries, a story, acceptance criterion or requirement is written as usual, with the measurement
  in its rationale and the experiment in `experiments`, and once the story is released its build
  may take the code over from the branch. When the idea does not carry, the branch stays unmerged
  and can be deleted; nothing is retired or superseded. A bench that measures experiments (such as
  scripted runs against the system) is a tool of the experiments, neither product code nor a test
  that proves a requirement; its commits carry no trailer `Spoke:`. The skill `spine-spec-explore`
  leads through this.
- **Merge only when the branch is ready.** A branch is ready to be merged when nothing is left
  uncommitted, the main branch is merged into it, test results lie there that are not older than
  the working tree, `check` reports `OK`, and no assumption is open (section 8.2).
  `python3 .spine/spine.pyz ready` checks exactly this and names every reason it is not; merge
  only when it says `ready`. When the main branch changed only documentation since the branch
  parted from it, the test results stay valid: after merging it in, `render` and `check` suffice,
  without a new test run. A pull request or a merge with `--no-ff` keeps the branch visible in
  the history.
- **Bringing a story in early.** A story may be merged into the main branch before it is
  finished, for example because another story needs its work, when the branch is ready and the
  story's status shows its result, such as `in-progress`; it is never set to `verified` for that.
- **Accept before merging, where the profile says so.** With `accept_before_merge: true` a person
  accepts a story on its branch, before it reaches the main branch. The order: bring the main
  branch in, build and test, commit; `ready` then names nothing but `not-accepted`; the person
  judges the product started from the working tree of the branch; transfer the verdicts, set the
  story to `validated`, `render`, commit; merge when it says `ready`. The proof lies where the
  tests ran, so nothing has to run again on the main branch. When the main branch changes code
  after the acceptance, bring it in and run the tests again; the verdict stays valid while the
  text of the criteria is the same, and the person decides whether to look again. A story that is
  not `ok` goes back to `in-progress` and is fixed on the same branch. Bringing a story in early
  stays possible; a finished story is not set back to get around the acceptance. Without the
  switch, stories are accepted after the merge, several at once if the person likes.
- **One full build per story, where the profile says so.** With `full_build_before_merge: true` next
  to `accept_before_merge: true`, a story is accepted before the full build. The order: build the
  story and run the tests of its criteria and of the neighbours, those that use the changed code; set
  it to `verified` and commit once `check --without-tests` reports `OK`; when
  `python3 .spine/spine.pyz ready --accept US-NNNN` says `ready for acceptance`, the person accepts
  it, and it is set to `validated` and committed; bring the main branch in; remove old test results and
  run the full build; `render --complete`, commit; merge when `ready` says `ready`. Until the full
  build, `check` reports stories whose tests did not run; that is expected on the branch and never
  merged. When the full build is red, fix it on the branch: the story stays `validated`, and the
  person decides whether to accept it again; that is recommended only when the fix changed behaviour
  the person sees. A criterion that turns out not to be met sets the story back to `in-progress`
  (section 8.2).
- **IDs become final on the main branch.** On a branch, a new ID takes the next free
  number and counts as a reservation. Before merging, bring the main branch into your
  branch. If two branches took the same number, Git reports a conflict on the file named
  after that ID, because both sides added it. Then abort the merge (`git merge --abort`),
  give your own new artifacts numbers that are free on both sides with
  `python3 .spine/spine.pyz renumber <old> <new>`, commit, and merge again. The
  command updates every reference in `docs/` and lists other files that still contain
  the old ID, such as test names, to be adjusted by hand.
- **After merging, run `render`.** When the merge reports conflicts, run
  `python3 .spine/spine.pyz resolve`: it resolves those inside generated regions, merges the
  verdicts of an acceptance (`acceptance/runs/req-results.json`), renders and
  marks the files as resolved. Resolve what it lists, conflicts in hand-written text, as usual,
  and run it again. Never resolve a generated region by hand.
- **Parallel sessions: one working tree each.** Several agent sessions on one machine work like
  a team. Each session works in a working tree of its own on a branch of its own; two sessions
  never share one working tree, because each would change and commit the other's files. Every
  working tree lies in the folder `.worktree/` in the root of the repository, which `.gitignore`
  names, under the name of its branch with `-` for `/`: the branch `story/US-0007` in
  `.worktree/story-US-0007`. Create one with `python3 .spine/spine.pyz worktree add <branch>` and
  start the session in the project folder it prints; a new branch starts from the main branch, one
  that exists is checked out. After the merge, remove it from the main working tree with
  `python3 .spine/spine.pyz worktree remove <branch>`, which deletes the branch too and refuses
  while something is uncommitted or not merged. A tool that creates working trees for sessions
  uses these two commands instead of a place of its own; a tool that searches the project
  recursively, such as a test runner, leaves `.worktree/` out.
  - **IDs from `next-id`.** A session takes every new ID from
    `python3 .spine/spine.pyz next-id <prefix>`, never by reading the files: the command also
    counts the IDs reserved on other local branches and in other working trees, committed or not,
    so parallel sessions do not take the same number.
  - **Overlaps.** `check` prints a hint (not an error) when an artifact changed on the current
    branch is also changed on another local branch not yet merged, with the working tree it is
    checked out in. Then the session stops before changing that artifact further and agrees with
    the person how to go on: wait for the other branch, undo its own change, or go on knowing
    that the merge needs care.
  - **After a merge into the main branch,** the session tells the other running sessions that the
    main branch moved on, so that they bring it into their branch before they merge. Where the
    tool can send messages between sessions, it sends one; otherwise it says so to the person.
- **Working as a team on a remote.** Where the project has a remote, the branch of a story is
  pushed when work on it begins, and every commit after: the pushed branch is the sign that
  someone works on the story, `query story` shows it under `work` with author and date (STANDARD
  11). spine reads only the refs in the repository, so a tool that shows the work of a team
  fetches the remote (`git fetch`) before it asks. Whoever takes over the work of someone else
  creates a working tree from the state on the remote: after `git fetch`,
  `python3 .spine/spine.pyz worktree add <branch>` takes over a branch that exists only on the
  remote. After the merge, the branch is deleted locally and on the remote. A project without a remote is worked on by one person;
  its local branches are the sign.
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

**Behaviour that goes with a story.** Before the release, ask whether the story removes behaviour
that a criterion of another story describes. If so, the story names those criteria in
`supersedes_criteria` (`[US-NNNN AC-n, …]`, STANDARD 3.3), and the person decides it with the
release. From the release on, those criteria need no proof; the build of the story removes their
tests on its branch and leaves the other story's text alone. If the story replaces another story
as a whole, retire that one instead (`decide retire --by`).

**The release is a change of its own.** It is committed before any code of the story, never
in the same commit as the build. A single change that moves a requirement from `proposed` to
`implemented` skips a step, and the check reports it (`status-transition`). A build commit may
move a story from `planned` to `verified`: the release came before it in a commit of its own.

**A tool that writes for the person.** A tool that writes a decision of the person on an action
of the person, such as a click on a board, is the person's scribe; its commit counts as the
person's decision, not as the work of a spoke (ADR-0038). It writes only what the person may decide:

- the release for building: the story from `open` to `planned`, and with it the requirements its
  acceptance criteria name from `proposed` to `planned`, or a requirement without a criterion on
  its own;
- taking the release back (`planned` to `open` or `proposed`) while nothing is built;
- `validated` as an acceptance by hand, only together with `evidence`, the proof of the
  acceptance, and `verification`, how and by whom it was accepted (STANDARD 3.3); or without
  them, after the person's verdicts were transferred, when every acceptance criterion is proven
  in acceptance. Verdicts per criterion that the tool collected itself it passes to
  `python3 .spine/acceptance/acceptance.pyz uat-record` (acceptance US-0013), which writes the
  protocol and the results; setting `validated` is a decision and a commit of its own;
- other decisions that a spoke puts to the person, such as accepting an ADR.

- confirming an assumption a build made (section 8.2).

It does not write what a build or a check proves: `implemented`, `in-progress` and `verified`.
Such a tool writes with `python3 .spine/spine.pyz decide <action> <ID>` (`release`, `withdraw`,
`accept`, `validate`, `confirm`), which enforces these rules, and reads the artifacts with
`query`, instead of changing front matter by itself or building paths and rules of its own. A
branch with an open assumption is not merged until the person has confirmed it or the work has
replaced it.
Each decision is a commit of its own, without the trailer `Spoke:`, with the person as author,
after `render` and with `check` reporting `OK`; the message says what was decided, such as
`spec: US-NNNN released for building`.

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

A build changes the status with its result, not when it begins: the status records what is
built and proven, not that someone is working on it (STANDARD 3.3, hub ADR-0050). While the build
runs, the story stays `planned`.

When a requirement passes: set `status: implemented` and add the implementation paths
to `evidence` (section 3.4). In the same change, set the story to `verified` once all its
requirements are `implemented` and every acceptance criterion is proven in the gate (by a
test of its own or by the requirements it names), otherwise to `in-progress` if it is still
`open` or `planned`: `in-progress` only when parts are still open after the build. Statement,
rationale and title stay unchanged.

The new status counts with the commit of the build, not before (STANDARD 3.3, hub ADR-0051).
Until then it is a draft in the working tree; if the build or the check fails, set it back.
The status change touches only `docs/`, so the test results of the build stay valid for it:
`render` and `check` suffice, without another test run, also where the project asks for the tests
before every commit. Run the tests again only when code or tests changed since, or `check` warns
that the results are older than the working tree. Gaps that `check` reports after a run are fixed
together, then the tests run once more, not once per gap.

Where the profile sets `full_build_before_merge: true` (section 2.7), the tests of the story's
criteria and of the neighbours are enough for `verified`: every criterion is proven in the gate, and
`check --without-tests` instead of `check` must report `OK` for the commit. The full build follows
before the merge.

Without test results, `evidence` and `verification` together prove the requirement, and
`confidence` is set by hand.

**Rework after a review.** When the person reviews a `verified` story and asks for rework, the
story stays `verified` as long as every criterion is proven; the commit of the rework records the
new result. The status is not changed when the rework begins. When the review finds that a
criterion is not met, for example because its proof is hollow (section 8.3), the story is set to
`in-progress` in the commit of that correction, as its result.

**Assumptions while building.** By default a build that misses an answer stops and hands back.
Where the profile sets `build_assumptions: true` (ADR-0039), it makes an assumption it can defend
instead, writes it as an open assumption into the section Assumptions of the story
(`- AC-n (build, open): <sentence>`, STANDARD 3.3), names it in its answer, and goes on. It still
stops at a contradiction with another story, an accepted ADR or a requirement, and at anything that
affects the architecture (section 6). The person confirms each assumption (section 3.4); one the
person does not share becomes rework or a change of the story.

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
