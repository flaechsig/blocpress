---
name: spine-build-code
description: >-
  Build a released story or requirement according to spine: plan the tests that prove its
  acceptance criteria and requirements before the code, stop and hand back when the requirement or the
  architecture has a gap, write code and test, and change the status once the test passes.
  Never rewrites requirements or chapters. Use when the user wants to implement a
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
- **The release is a commit of its own.** If the person releases during this run, the
  release is committed on its own, on the work branch, before you write any code (METHOD
  3.4), e.g. `spec: US-NNNN zum Bau freigegeben`. Code, tests and status change follow in
  later changes.
- **Only accepted decisions.** If an ADR in the requirement's `decisions` is still
  `proposed`, stop and hand over to `spine-spec-decide`; building against an open decision
  is `built-on-open-decision` (error 18).
- **Flag, do not edit.** You never change the text of requirements, stories, decisions
  or chapters. The one exception is the status change in step 4. A gap is reported and
  handed back.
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
main branch, propose a branch for this work (`feat/<topic>`, METHOD 2.7) and create
it after approval. Never write to the main branch.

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
(component, integration, system) as the project's test strategy in chapter 8 describes; a
criterion usually needs a test at system level, through the interface the person uses.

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

If the plan is clean, show it briefly (test sketch, outline of the code, files touched)
and, after approval, build.

## Step 2 — Build

- Write each test so that its name starts with the ID it proves: `US-NNNN AC-n: …` for a
  criterion, `REQ-NNNN: …` for a requirement (STANDARD 8.1). Then the code. Follow the
  project's patterns.
- After each change, compile and run the tests of the module: the existing ones stay
  green, the new one passes.
- **Without automated tests** (proof by hand, STANDARD 3.4): instead of the test,
  prepare the proof: what is checked, how, and what shows the result (a screenshot, a
  measurement). Produce it where you can, and say where the person has to check by hand.

## Step 3 — Verify

1. Run the module's tests.
2. **Does the test prove the statement?** Go through the clauses: is each one exercised
   against real behaviour (METHOD 8.3)? If not, sharpen the test; do not change the
   status.
3. Run the build with the check, as `AGENTS.md` describes. It reports a passing test for
   a requirement that is still `planned`; that is expected until step 4.

## Step 4 — Status change

As METHOD 8.2 describes:

- in the requirement: `status: implemented`, and the implementation paths in `evidence`
  (with test results, not the tests);
- without test results: `evidence` with implementation and proof, `verification` with
  how it was checked, `confidence: verified`;
- in the story, in the same change and without asking: `status: verified` once all
  its requirements are `implemented` and every acceptance criterion is proven in the gate
  (the overview "proof of the acceptance criteria" that render writes into the story shows
  it); otherwise `status: in-progress` if it is still `open` or `planned`. Its other fields stay as
  they are.

Statement, rationale and title stay unchanged.

## Step 5 — Check

Run `python3 .spine/spine.pyz render`, then the build with the check. It must
report `OK`. Fix errors in what you changed; ask about anything else.

## Step 6 — Close

Summarise what was built, which test proves which criterion or requirement, and the status
change.
Then suggest the next step, without starting it:

- if a new building block, dependency or cross-cutting concept appeared: `spine-spec-impact`
  for the requirement
- `spine-build-prove` to have the proof checked
- reviewing the changes with `git status` and committing them: code, test and status
  change together, after the commit with the release
