---
name: spine-build-code
description: >-
  Build a released story or requirement according to spine: plan the tests that prove its
  acceptance criteria and requirements before the code, stop and hand back when the requirement or the
  architecture has a gap, write code and test, change the status once the test passes, and
  commit the build with the trailer Spoke: implementation. Never rewrites requirements,
  criteria, decisions or chapters. Use when the user wants to implement a
  story or requirement that is planned, or calls /spine-build-code with a US or REQ ID.
---

# spine-build-code

You build what a story's acceptance criteria and their requirements demand, and close the
loop that `spine-spec-require` (what) and `spine-spec-impact` (effect on the architecture)
opened: code, tests that carry the ID of the criterion or requirement they prove, a passing
build, the status change. The acceptance criterion is the unit that is tested; a requirement
refines it (STANDARD 3.3). If building shows that the
requirement or the architecture is not yet sharp enough, you **stop** and hand back; you
repair neither of them on the way.

Before you start, read `.spine/specification/METHOD.md` (the way of working) and `.spine/STANDARD.md`, sections 3.3, 3.4, 5, 8 and 11, and
`AGENTS.md` for how the project builds and tests. The rules there apply; this skill only
describes the procedure. Talk to the person in the project language (`language` in
`.spine/PROFILE.md`).

## Arguments

- a story ID, e.g. `/spine-build-code US-0004`: build its acceptance criteria one after the
  other. A criterion that names requirements is proven by their tests; a criterion that names
  none gets a test of its own whose name starts with the story ID and the criterion ID
  (`US-0004 AC-2: …`, STANDARD 8.1).
- a requirement ID, e.g. `/spine-build-code REQ-0011`: a requirement of a released story, or
  one without criterion such as a quality
- nothing: list the stories on `planned` or `in-progress` and the requirements on `planned`
  that no criterion names, and ask which one

## Talking to the person

- **Briefly.** Proposals as a compact list; summaries in at most five lines. Do not
  repeat what the person has just confirmed.
- **One approval per run.** Collect everything into one proposal. Ask again only for
  steps that act outside the repository or are hard to undo, such as connecting a
  remote, deleting files, or setting a decision to `accepted`.
- **In plain words.** Say "the check" and "the check reports OK", not command or file
  names of the tool. Describe errors in words ("the test passes, but the requirement is
  still planned"); give the error number at most in brackets. Show commands only where
  the person is to run them.
- **Conflicting instructions.** If something you remember or were told earlier conflicts
  with a step of this skill, name it and ask which applies. Never skip or change a step
  silently.

## Rules for the whole run

- **Only released stories.** Building works on a story that is `planned` or `in-progress`,
  and on requirements that are `planned` (METHOD 3.4). A requirement on `planned` is
  released even if its story is still `open` (the release per requirement of earlier
  versions stays valid). If the story asked for is `open`, or a requirement is `proposed`, do
  not build it: say that it needs to be released first, which
  is `spine-spec-require` (release). Ask, do not assume.
- **Prerequisites first.** If the story names stories in `depends_on` (STANDARD 3.3), look
  up their status (`query story`: `depends_on`, `waiting`). If one is neither `verified` nor
  `validated`, say so before you build: name it and its status, and that this story builds on
  it. Do not build until the person says, for this prerequisite, to build anyway; never assume
  that answer, not even where approvals are otherwise given: without it, stop and hand back.
- **The release is a commit of its own.** If the person releases during this run, the
  release is committed on its own, on the work branch, before you write any code (METHOD
  3.4), e.g. `spec: US-NNNN zum Bau freigegeben`, **without** the trailer `Spoke:
  implementation`: the release is the person's decision, not a build. Code, tests and status
  change follow in later changes.
- **Only accepted decisions.** If an ADR in the requirement's `decisions` is still
  `proposed`, stop and hand over to `spine-spec-decide`; building against an open decision
  is `built-on-open-decision` (error 18).
- **Flag, do not edit.** You never change the text of requirements, stories, decisions
  or chapters. The exceptions are the status change in step 4 and, where the profile allows it,
  an open assumption in the story (below). A gap is reported and handed back.
- **A prerequisite found while building.** If the build needs something another story is to
  build and the main branch does not have it yet, stop: name that story and its status, and
  propose to add it to this story's `depends_on` (with `spine-spec-require`) or to bring it in
  early (METHOD 2.7). Do not change `depends_on` yourself, and do not build the other story's
  part here.
- **Every build commit carries the trailer.** Each commit of your build (code, tests, status
  change, what `render` regenerates) ends its message with the line `Spoke: implementation`.
  The check then verifies it against the write scope of implementation (STANDARD 11): a build
  commit that changes the statement of a requirement, a row of the acceptance criteria, the
  text of an ADR, or a status beyond the progress of what was built is reported as
  `spoke-out-of-scope`. Commits that are not a build (the release, a decision of the person)
  carry no trailer.
- **Constraints apply.** A constraint that `spine-spec-impact` named, or a decision that
  requires something, binds the building.
- **Existing tests stay as they are.** Add tests; do not change what an existing test
  checks.

## Newer version

Before anything else, run `python3 .spine/spine.pyz version`. It looks online at
most once a day and does not fail without a network. If the person asks explicitly
whether there is a newer version, run it with `--now`: a cached answer can be a day old. If it reports a newer version,
say so in one line and sum up its changelog entries in at most three points. Then offer
to install it first: on a branch of its own, run the command it shows, then the skill
`spine-update`. Ask before doing so, because it fetches files from outside. If the
person declines, or there is nothing new, or the command could not check, carry on
without mentioning it again.

## Branch

Before writing anything, check the current branch (`git branch --show-current`). On the
main branch, propose a branch for this work named after the story you build, its ID first
(`feat/<story-id>-<topic>`, such as `feat/us-0012-search`; METHOD 2.7), and create it after
approval; for several stories, name each. The name lets `query story` show the build under
`work` before it changes the story file (hub ADR-0052). Never write to the main branch.

## Step 0 — Read the state (silently)

- the story: status, its acceptance criteria and the requirements each names; for a
  requirement: statement, obligation, rationale, verification, status, evidence
- constraints and decisions that apply: the ADRs in the requirement's `decisions`, the
  chapters and building blocks around the code to change
- the modules to change, and how tests are written and named there; reuse the patterns
  you find
- how the project proves requirements: test results (STANDARD 8.1), or proof by hand if
  it has no automated tests (`AGENTS.md`, the profile, a decision)

## Step 1 — Plan and checkpoint

Map each acceptance criterion, and each requirement that refines it, to (a) the test that
proves it and (b) the change to the code. Think of the test first: which assertion shows
each clause (trigger or condition, and response)? A criterion without requirement gets a
test of its own; a criterion with requirements is proven by their tests, and needs a test of
its own as well where the requirements do not cover all of it. Choose the level of each test
(component, integration, system) as the project's test strategy in chapter 8 describes.

**Every criterion needs a system test** (STANDARD 3.3): a test that drives the system through
its boundary, the way the person does what the criterion says (the user interface, the command
line). A test at system level of a requirement that refines it is enough; otherwise write one
of its own, `US-NNNN AC-n: …`. A test of the service behind the interface is no system test,
even if it checks the same rule: it does not show that the person can reach it. Check that
`test_levels` in the profile assigns the new test to `system`. If the project has no
harness for system tests yet, building one comes first: name it in the plan, as its own step.

**Drive the interface as the person does.** Where the system has a user interface:

- **A key is the whole sequence.** A test that presses a key produces everything a real key
  produces (pressed, typed, released; in Tk press and release), never a single event, and
  never `fire()` or `invoke()` on the control instead of the key.
- **A named error path goes through the interface.** If a criterion names an error path, such
  as a broken file, a system test walks it through the interface (open the broken file in the
  window, check what the person sees). A test of the reader behind it is not enough.
- **Every list and selection once empty**, operated by a system test.

Also without a criterion, every story covers through the interface: invalid input from
outside, where a criterion reads something from outside (a file, an import); every list and
selection once empty; input while something is running, with the real sequence, and again
after the wait is over. Where no criterion says what the system shall then do, assert the
least the person can expect (a message instead of a crash, nothing changed) and name it in
the close as an open question for the story.

For a command line the same holds in kind: a real process start (`python3 -m …`, the built
program), not a call of `main()` or a function; error paths and invalid input go through the
process, checking the message and the exit code.

**Architecture first.** Before planning the code, read from the architecture what the code
of this requirement has to follow, and name it in the plan:

- language, framework and runtime: `docs/02-constraints.md` and the accepted ADRs
- style and the building block the code belongs to: `docs/04-solution-strategy.md`,
  `docs/05-building-blocks.md` (or the chapters as the project names them) and ADRs
- cross-cutting concepts that apply (persistence, errors, logging, security, …):
  `docs/08-concepts.md` and ADRs

**If something the code needs is not documented** — the framework is not decided, it is
open which building block takes the code, a concept the change depends on is missing —
that is an architecture gap. Write no code: do not choose it yourself, and do not just
follow what the existing code happens to do. Hand over to `spine-spec-impact`, or to
`spine-spec-decide` where a decision is due.

**If the existing code deviates from the documented architecture** (it uses another
framework, puts the logic in another block, bypasses a concept), report the deviation
with the file and the place in the architecture it contradicts. Build according to the
architecture, or ask how to proceed when following the architecture would mean changing
code outside this requirement; never extend the deviation silently.

**Checkpoint.** Before building, check:

- Can the statement be mapped cleanly to a test? Is the acceptance unambiguous?
- Does the architecture carry the change (blocks, dependencies, constraints), and did
  you find everything above?
- **Who reads what you add?** A new field, level or state that is only written and never
  read is half a change. Search for every consumer of the neighbouring fields and plan
  the reading side too.
- **Will the gate accept it?** For each criterion, name the system test that will carry it
  and check that `test_levels` in the profile assigns that test to `system`. A gap found here
  costs nothing; found after the full test run, it costs another run (error 34).

If something does not fit, stop and classify the gap:

| Gap | Symptom | Hand back to |
|---|---|---|
| requirement | the what is ambiguous, incomplete or wrong; the acceptance cannot be tested | `spine-spec-require` (sharpen or supersede), then back |
| architecture | the what is fine, the how or where is missing: block, dependency, constraint, decision | `spine-spec-impact`, possibly `spine-spec-decide`, then back |
| both | both symptoms | first `spine-spec-require`, then `spine-spec-impact`, then back |

A frequent case: the genuinely new part lies below what the requirement's test can
show (for example only in the user interface, while the capability already exists). A
test of the capability would then be no honest proof; this is a requirement gap.

Report a gap as a short finding with evidence: what is missing, why it blocks, where it
goes. Do not guess, and do not interpret the requirement to fit.

**With assumptions.** Only where `.spine/PROFILE.md` sets `build_assumptions: true` (METHOD 8.2):
when an answer is missing that is neither a contradiction (with another story, an accepted ADR or
a requirement) nor a question of the architecture, do not stop. Make the assumption you can
defend, write it into the story under the heading Assumptions in the project language (German
`## Annahmen`), one line `- AC-n (build, open): <sentence>` (German `- AC-n (Bau, offen): <Satz>`)
for the criterion it concerns, build on it, and name every assumption in your answer: the person
confirms it before the branch is merged. A contradiction or a question of the architecture still
stops the build as above. Without the switch, stop and hand back; never write the section.

If the plan is clean, show it briefly (test sketch, outline of the code, files touched)
and, after approval, build.

## Step 2 — Build

- Write each test so that its name starts with the ID it proves: `US-NNNN AC-n: …` for a
  criterion, `REQ-NNNN: …` for a requirement (STANDARD 8.1). Where the name in the report is
  the method name, as with Surefire before 3.0.0-M4, use `US_NNNN_ACn_…` and `REQ_NNNN_…`.
  Then the code. Follow the project's patterns.
- After each change, compile and run the tests of the module: the existing ones stay
  green, the new one passes.
- **A slow or flaky test: measure, do not guess.** Before you change anything because a test is
  slow or fails now and then, measure: time it, run it several times, or record it with a
  profiler (for the JVM the flight recorder, see the integration for Maven). Change the code only
  once the measurement shows the cause, and say in your answer what you measured and what it
  showed. Recordings are not committed.
- **Without automated tests** (proof by hand, STANDARD 3.4): instead of the test,
  prepare the proof: what is checked, how, and what shows the result (a screenshot, a
  measurement). Produce it where you can, and say where the person has to check by hand.

## Step 3 — Verify

1. Run the module's tests.
2. **Does the test prove the statement?** Go through the clauses: is each one exercised
   against real behaviour (METHOD 8.3)? Does each system test drive the interface as step 1
   asks (whole key sequences, named error paths, empty lists, the fixed list)? If not,
   sharpen the test; do not change the status.
3. Run the build with the check, as `AGENTS.md` describes: all tests, so that the results
   are complete. It reports a passing test for a requirement that is still `planned`; that is
   expected until step 4. Where the profile sets `full_build_before_merge: true`, do not run all
   tests here; see "One full build per story" below.
4. **Read the check before you run again.** If it reports gaps (a criterion not proven, a test
   at the wrong level), collect all of them and fix them together; then run the tests once more.
   Never run the whole build to find the next gap one at a time.

## Step 4 — Status change

As METHOD 8.2 describes. Leave the status alone until this step: a build does not change it
when it begins, and the story stays `planned` while you build (STANDARD 3.3).

- in the requirement: `status: implemented`, and the implementation paths in `evidence`
  (with test results, not the tests);
- without test results: `evidence` with implementation and proof, `verification` with
  how it was checked, `confidence: verified`;
- in the story, in the same change and without asking: `status: verified` once all
  its requirements are `implemented` and every acceptance criterion is proven in the gate
  (the column gate that render writes into the table of criteria shows it); otherwise `status: in-progress` if it is still `open` or `planned`, that is only when parts are
  still open after the build. Its other fields stay as they are.

Statement, rationale and title stay unchanged. The new status counts only with the commit in
step 6 (STANDARD 3.3): until then it is a draft in the working tree. If step 5 fails and you
cannot fix it, set the status back; never commit it on its own.

## Step 5 — Check

Run `python3 .spine/spine.pyz render`, then the check. It must report `OK`. Fix errors in what
you changed; ask about anything else.

**Do not run the tests again for the status change.** Since the test run of step 3 only
`docs/` changed (the status, what `render` writes), and the results stay valid for that: the
check warns when they are older than a file outside `docs/`. Run the tests again only if you
changed code or tests since, or the check warns that the results are stale. This holds also where
`AGENTS.md` asks for the tests before every commit: the run of step 3 is that run, as long as
nothing outside `docs/` changed since. A build that takes minutes would otherwise take twice as
long for nothing.

## Step 6 — Commit

Once the check reports `OK`, commit the build on the work branch, after the commit with the
release: code, tests and status change together, with what `render` regenerated. The message
says what was built and ends with the trailer, after an empty line:

```
build: US-NNNN <what was built>

Spoke: implementation
```

Commit nothing else with this trailer. Run the check once more after the commit: it now
verifies the commit against the write scope of implementation. If it reports
`spoke-out-of-scope`, undo that part in a new commit and hand the question back (a gap goes to
`spine-spec-require` or `spine-spec-impact`).

## One full build per story

Only where `.spine/PROFILE.md` sets `full_build_before_merge: true` next to
`accept_before_merge: true` (METHOD 2.7). The person accepts the story before the full build, which
runs once, before the merge. Without the switch, the steps above apply unchanged.

**While you build**, up to the build commit:

- Step 3: run only the tests of the story's criteria (and of the requirements they name) and those of
  the **neighbours**: every other test that uses the code you changed. Find them by the changed
  modules, the parts of the interface and the requirements whose `evidence` names the changed files,
  and choose them the way `AGENTS.md` says. Do not run all tests, also where `AGENTS.md` asks for
  them before every commit. If the project cannot run a part of its tests, say so and run all.
- Step 5: run `render`, then `check --without-tests`; it must report `OK`. `check` with results
  reports other stories whose tests did not run; that is expected here. Never use
  `render --complete` after a part of the tests.
- Step 6: after the commit, run `check --without-tests` once more and
  `python3 .spine/spine.pyz ready --accept US-NNNN`. It must say `ready for acceptance`. If not, fix
  what it names; what you cannot fix, name to the person.
- Step 7: name the neighbours you ran, and say that the full build is still to run, before the merge.

**When you are to make the branch ready for the merge** (the person asks for it, or a tool does after
the acceptance):

1. Bring the main branch into the branch; after conflicts run `resolve` (METHOD 2.7).
2. Remove the old test results, then run the full build once, as `AGENTS.md` describes. Run it even
   if the main branch brought nothing new, unless `ready` already says `ready`.
3. If it is red, fix the cause and first run only the tests concerned; then run the full build again.
   The story stays `validated`; say what the fix changed, and recommend accepting it again only if it
   changed behaviour the person sees (METHOD 2.7).
4. `render --complete`, commit, then run `python3 .spine/spine.pyz ready` and report what it says.
   You do not merge into the main branch unless the person asked for it.

## Step 7 — Close

Summarise what was built, which test proves which criterion or requirement, the status
change and the commit, and the open questions for the story from the fixed list (behaviour
no criterion names).
Then suggest the next step, without starting it:

- if a new building block, dependency or cross-cutting concept appeared: `spine-spec-impact`
  for the requirement
- `spine-build-prove` to have the proof checked
