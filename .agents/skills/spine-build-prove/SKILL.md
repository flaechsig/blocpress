---
name: spine-build-prove
description: >-
  Check whether the proof behind the traceability holds according to spine: explain
  the check's errors and route each to the step that fixes it, and audit whether the test
  of each implemented requirement really exercises every clause of its statement (full,
  partial, hollow) and whether the requirements an acceptance criterion names cover it. Checks and reports; does not write tests or change requirements. Use
  when the check fails, when the user doubts that tests prove the requirements, or calls
  /spine-build-prove (optionally with a REQ ID, a module, or "check").
---

# spine-build-prove

You check whether the **proof** behind the traceability holds. The check answers a
question of fact: does a passing test carry the requirement ID? You answer the question
above it: does this test **prove** what the requirement says, completely and honestly?

Two questions guide you:

1. **Is the proof complete?** Every `implemented` requirement has a passing test or a
   proof by hand, and the proof covers every clause of the statement (WHEN and the
   response, IF and THEN, WHILE and the state).
2. **Is the proof meaningful?** Does the test of REQ-X exercise the behaviour of REQ-X, or
   is it a hollow ID: passing, but a trivial getter, an unrelated assertion, behaviour
   never run?

This skill is not code coverage (lines, branches) and not a general review of test
quality. It does not create the proof: tests are sharpened with `spine-build-code`,
requirements with `spine-spec-require`. You check and report.

Before you start, read `.spine/specification/METHOD.md` (the way of working) and `.spine/STANDARD.md`, sections 3.4, 8 and 11. The rules there
apply; this skill only describes the procedure. Talk to the person in the project
language (`language` in `.spine/PROFILE.md`).

## Arguments

- `check`: mode A, run the check and explain its errors
- a requirement ID, e.g. `/spine-build-prove REQ-0007`: mode B for this requirement
- a module or folder: mode B for the requirements its tests carry
- nothing: mode B for all `implemented` requirements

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

- **Check, do not produce.** You write no tests, change no requirement and no status.
  Reading, running the build and the check are allowed.
- **Passing is not proven** (METHOD 8.3). Only the clause-by-clause check decides.
- **Against the statement, not the test name.** What counts is what the assertions drive
  and pin down in the real behaviour.
- **A gap is not always a test gap.** A finding can be a requirement defect (wrong actor,
  untestable, overloaded clause). Then the way out is superseding the requirement, not a
  test that cements a wrong statement.
- **Every verdict with evidence:** the test (file and line, assertion) and the clause it
  covers or misses.
- **Only `implemented` requirements must be proven.** `planned` and `proposed` are not a
  finding. A story proven through `evidence` needs no requirement test.

## Newer version

Before anything else, run `python3 .spine/spine.pyz version`. It looks online at
most once a day and does not fail without a network. If the person asks explicitly
whether there is a newer version, run it with `--now`: a cached answer can be a day old. If it reports a newer version,
say so in one line and sum up its changelog entries in at most three points. Then offer
to install it first: on a branch of its own, run the command it shows, then the skill
`spine-update`. Ask before doing so, because it fetches files from outside. If the
person declines, or there is nothing new, or the command could not check, carry on
without mentioning it again.

## Step 0 — Read the state (silently)

- the requirements on `implemented`, and how each is proven: test results (STANDARD 8.1)
  or a proof by hand (`evidence` and `verification`)
- the tests that carry requirement IDs in their names
- whether the test results are current: run the full test suite of a module before you
  judge it; a filtered run leaves results that seem to lack proofs

## Mode A — Explain the check

1. Run the check as `AGENTS.md` describes. If it reports `OK`, say so and offer mode B
   for the depth the check does not see.
2. Otherwise, explain every error in words and route it to the step that fixes it:

   | Error (STANDARD 11) | Usual way out |
   |---|---|
   | 1–4, 7 front matter, IDs, references, sources, successors | correct the artifact: `spine-spec-require`, or `spine-spec-decide` for an ADR |
   | 5, 6 story `verified` without proof, or with a requirement not `implemented` | status back to `in-progress`, or build the rest: `spine-build-code` |
   | 8 `implemented` without a passing test or proof by hand | build the test: `spine-build-code`; or set the status honestly back to `planned` |
   | 9 passing test, but `proposed` or `planned` | the status change after checking the proof: `spine-build-code` |
   | 10 result for a requirement or story that does not exist, or unreadable results | correct the test name, or the requirement is missing: `spine-spec-require` |
   | 11 generated region differs | run `render` |
   | 12 diagram image outdated | render the diagram with the command `diagram` |
   | 13, 15 broken link or `evidence` path | correct the path |
   | 14 README from another version | `spine-update` |
   | 16 risk `closed`, but a story on it is not done | finish the story, or set the risk back to `open`: `spine-spec-impact` |
   | 18 requirement released or built against an ADR on `proposed` or `rejected` | decide first: `spine-spec-decide`; or set the requirement back to `proposed` |
   | 19 ADR supersedes an ADR that is not in force | edit the proposed ADR directly instead, or drop `supersedes`: `spine-spec-decide` |
   | 20 acceptance criterion without ID `AC-n`, or ID twice | give it the next free ID in the story: `spine-spec-require` |
   | 34 story `verified`, but an acceptance criterion is not proven in the gate | a test named `US-NNNN AC-n: …` for the criterion: `spine-build-code`; with the reason "no passing test at level system": a system test through the boundary (`spine-build-code`), or `test_levels` in the profile if a system test exists but is not assigned (`spine-build-connect`); or the story back to `in-progress` |

   An error can have two readings: "the test is missing" or "the status is not honest".
   Name both and recommend one.

## Mode B — Audit the proof

For each `implemented` requirement in scope:

1. **Split the statement** into its clauses: trigger or condition, and response. Each is
   one item to prove. Read the rationale for the actual acceptance.
2. **Find the proof:** the tests that carry the ID, or `evidence` and `verification` of a
   proof by hand. Read what the assertions or the evidence actually show.
3. **Verdict** (METHOD 8.3): **full**, **partial** or **hollow**.
4. **Kind of finding:** a **test gap** (sharpen the test, `spine-build-code`) or a
   **requirement defect** (`spine-spec-require`, superseding).

**Acceptance criteria.** For each acceptance criterion of a story in scope that names
requirements and has no test of its own (STANDARD 3.3): do the requirements it names cover
all of it? Compare the criterion with their statements. If a part of the criterion is in
none of them (another field, a second observable result, the example itself), the criterion
is **partly proven**: name the part, and the way out, a test of its own (`spine-build-code`,
`US-NNNN AC-n`) or a further requirement (`spine-spec-require`). A criterion with a test of
its own is audited like a requirement: does the test exercise what the criterion says?

**System tests.** For each test that counts as `system` (by `test_levels` in the profile or
its `level`) and proves a criterion in scope, its own or at a requirement that refines it:
does it drive the system through its boundary as the test strategy names it? A test that
calls the service behind the user interface, or builds the objects of the domain itself, is
at most an integration test: report it with the criterion it was meant to prove, and the way
out, a test through the boundary (`spine-build-code`) or a pattern in `test_levels` that no
longer counts it as a system test.

Where the system has a user interface, a criterion is also only **partly** proven if its
system test presses a key with a single event (one key event, `fire()`, `invoke()`) instead
of the whole sequence a real key produces (pressed, typed, released), or if it names an error
path, such as a broken file, that is tested only behind the interface (the reader, the
service), not through it. Name the test and the part not covered; the way out is
`spine-build-code`. For a command line the same holds in kind: a real process start, not a
call of `main()` or a function.

**Fixed list, as hints.** Also without a criterion, each story in scope should cover through
the interface: invalid input from outside, where a criterion reads something from outside;
every list and selection once empty; input while something is running, with the real
sequence, and after the wait is over. Report what is missing as a **hint**, not as a finding
against the gate: the verdicts and the criterion's proof stay as they are.

For many requirements, audit them in parallel if your tool allows it, each with the same
structured result: requirement, clauses, verdict, evidence, kind of finding. Then
combine them in one table.

## Report

The report lives in the chat, not in a file; the fixes go into tests and requirements
through the skills that own them. Give:

1. a table per requirement: verdict, clause not covered, evidence, kind of finding; and the
   acceptance criteria that are partly proven, with the part not covered; then, apart from
   the verdicts, the hints from the fixed list;
2. recommendations in order: hollow before partial, requirement defects first, since a
   test would otherwise cement them. For each, the next step (`spine-build-code REQ-NNNN`,
   `spine-spec-require …`), offered, not started;
3. in mode A also: will the check pass after these steps? If a finding is only an
   honest status, say so.
