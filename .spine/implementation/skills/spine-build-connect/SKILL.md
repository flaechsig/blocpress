---
name: spine-build-connect
description: >-
  Connect spine to a project's build and tests, or set up a new build connected from
  the start: recognise the tool chain, apply the matching integration step by step with
  explanations, and check the result; an existing traceability gate is replaced. Use
  before the first build file or test is written, after spine-adopt, when the user wants
  the spine check in the build or test results to prove requirements, or when the
  user calls /spine-build-connect.
---

# spine-build-connect

You connect spine to the project's build and tests, following the integration
contract in `.spine/STANDARD.md` section 11. How a particular tool chain meets the
contract is described in the integrations next to this file: `.agents/skills/spine-build-connect/integrations/*.md`. You explain every change before
you make it; the person approves. Talk to the person in the project language
(`language` in `.spine/PROFILE.md`).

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

- **Explain, then write.** For each change: what, where, and why. Write only after
  approval.
- **Change as little as possible.** Add to existing build files; do not reorder or
  reformat them. If the project already configures a plugin, extend that configuration
  instead of adding a second one. Keep newer versions the project already uses.
- **Never change what a test checks.** Renaming a test's display name is allowed after
  approval; its assertions stay as they are.
- **Use only what an integration describes.** Do not invent configuration for a tool
  chain without an integration; see "No matching integration".
- **The architecture leads.** Which language, build tool and test framework the project
  uses is an architecture decision. An accepted ADR with the field `integration` decides
  which integration applies; what you detect in the repository only proposes one. Without
  such an ADR, you propose it and configure nothing until the person has accepted it.
- **Commits carry the trailer.** Each commit of your changes ends its message with the line
  `Spoke: implementation`, so that the check verifies it against the write scope of
  implementation (STANDARD 11): you may create an ADR on `proposed` and set released
  requirements to `implemented`, but not change the text of a requirement, an acceptance
  criterion or an ADR that exists. What is the person's decision (setting an ADR to
  `accepted`, releasing a requirement) is committed on its own, without the trailer.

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

## Step 1 — Read the state (silently)

- the front matter of every file in `.agents/skills/spine-build-connect/integrations/`: `name`,
  `detect`, `language`, `build_tool`, `test_framework`, `test_command`, `test_reports`,
  `requires`
- **the decided integration:** an ADR in `docs/09-decisions/` with `status: accepted` and
  the field `integration: <name>`. If there is one, it is the integration of this run.
  Check that the repository fits it: the file named in its `detect` exists, and no build
  file of another build tool is the project's build (for example `build.gradle` where the
  ADR says Maven). If it does not fit, that is a contradiction between architecture and
  code: report it and configure nothing.
- **otherwise, the candidate:** the integration whose `detect` file exists in the
  repository root, or, without a build yet, whose language, build tool and test framework
  are named in `docs/02-constraints.md` or in decisions. A proposed ADR with `integration`
  counts as a candidate, not as a decision.
- `.spine/PROFILE.md`: is `test_reports` already set?
- the build file of the matching integration: what is already configured?
- the tests: which carry a requirement ID in their name, which do not, and which refer
  to a requirement in another way (for example a JUnit tag, a comment or an annotation of
  the project's own)
- an existing traceability gate: build modules, plugins, scripts or CI steps that check
  or report requirement coverage, and generated views they write
- the requirements with `status: implemented` and how they are proven today
- requirements with `status: proposed` or `planned` whose tests already pass
- whether the prerequisites in `requires` are available (for example `python3 --version`)

## Step 2 — Explain the plan

Name the integration and why it applies: decided by an accepted ADR, or detected as a
candidate. If several candidates match, or if no build exists and nothing names a tool
chain, ask which one applies.

**Without an accepted ADR**, the plan of this run is only the decision: show the ADR and
the constraint below (points 5 and 6), write them after approval, commit them as in step 5,
and stop. The test
strategy (point 5a) can be written in the same run. Setting the
ADR to `accepted` is the person's decision, asked for on its own; the configuration
(points 0 to 4 and 7) follows in a run after that, or in this run once the person has
accepted it.

**With an accepted ADR**, show, as a numbered list, each change with a short
explanation:

0. **New build** (only if no build file exists) — create it from the integration's
   section "New build", with the project's names filled in. It contains the settings of
   points 1 and 2 from the start.
1. **Test results** — what the integration requires so that requirement IDs appear in the
   reports (for example a reporter setting), and which tests would need an ID in their
   name. List those tests; do not rename them yet.
   Tests that refer to a requirement in another way get the ID in their display name
   instead; list them with the old and the new form.
2. **Check in the build** — the configuration that runs `check` after the tests.
   **Existing gate:** replace it rather than run both. List what is removed (modules,
   plugins, scripts, CI steps, generated views) and where the check takes its place. If
   the old gate checks something the spine check does not, name it and ask whether it
   is kept as a step of its own.
3. **Profile** — nothing to do, the check finds the reports itself. Set `test_reports`
   only if the search must be limited (STANDARD 8.1).
4. **AGENTS.md** — the workflow in this order: `python3 .spine/spine.pyz render`,
   then the integration's `test_command`, then `python3 .spine/spine.pyz render --complete`,
   which brings the columns Gate and Acceptance up to the complete run (STANDARD 11). After
   running only some tests, plain `render` leaves proven cells as they are.
5. **Constraints** — in `docs/02-constraints.md`, the language, build tool and test
   framework of the integration as a constraint of the project, and the prerequisites from
   `requires` that are new for it.
5a. **Test strategy** — a concept in chapter 8, `docs/08-concepts/test-strategy.md` (in the
   project language, for example `teststrategie.md`), unless one exists: the test levels the
   project has (component, integration, system, acceptance; STANDARD 8.1), for each the tool
   that runs it and what it tests, read from the existing tests (for example "system: tests
   that start the whole application and drive its user interface, JUnit in the build"), and
   which levels count in the gate. Acceptance never counts in the gate; if the project has no
   acceptance level yet, say so. The level depends on what a test tests, not on the tool.
   Name the boundary of the system, the way a person meets it (the user interface, the command
   line, the public interface of a library or service): a system test drives it.
5b. **Test levels in the profile** — the same levels for the checker (STANDARD 2.3, 8.1):
   `test_levels` in `.spine/PROFILE.md`, a map from level to patterns on the name of a test
   (the class name in a JUnit report, the field `test` in `req-results.json`), read from the
   existing tests, for example `system: ["*.ui.*WindowTest"]`, `integration: ["*.store.*Test"]`.
   Every test the strategy calls a system test must match a `system` pattern; check it against
   the tests that exist. A project that writes `req-results.json` itself needs no levels in its
   test script; a `level` written at a result wins over the pattern. An acceptance criterion
   counts as proven only with a passing system test (STANDARD 3.3); if the project has none
   yet, say so and name the stories this affects. Lower `criterion_level` only if the person agrees, with the reason among the
   deviations of the profile.
6. **Decision** — only if no accepted ADR names the integration: an ADR with
   `status: proposed` and the field `integration: <name>` that names language, build tool
   and test framework, why they apply, and the rejected alternative, running the check by
   hand (STANDARD 11). The person decides its status.

7. **Status** — once the reports are read, a passing test for a requirement that is not
   yet `implemented` fails the build. Propose the status change of METHOD 8.2 in the
   same step, for released (`planned`) requirements only; for `proposed` ones, ask first
   whether to release them (STANDARD 3.4).

Mention what the person should expect: a documentation error will now fail the build,
and the tests must run before `check` (`check --without-tests` checks the documentation
alone).

Wait for approval. The person may approve single points.

## Step 3 — Carry out (after approval)

Make the approved changes. Rename test display names only for the tests the person
approved, and only to add the requirement ID. When a test referred to a requirement in
another way, remove that reference in the same change, so that each test names its
requirement in one place.

## Step 4 — Check

Run `python3 .spine/spine.pyz render`, then the integration's `test_command`. The
build must succeed and the check in it must report `OK`. If it fails, show the error and
its cause; fix what this run changed, and ask about anything else.

Report which requirements are now proven by test results, and which still need a test or
a proof by hand.

## Step 5 — Commit and close

Once the check reports `OK`, commit the changes on the work branch, the message ending with
the trailer after an empty line:

```
build: <tool chain> an spine angebunden

Spoke: implementation
```

Run the check once more after the commit; it now verifies the commit against the write scope
of implementation. Summarise the changes and the commit.

## No matching integration

If no integration matches the project:

1. Say so, and explain the contract in your own words.
2. Ask how the project runs its tests and whether its test tool can write JUnit XML.
3. Propose a way that meets the contract: JUnit XML with the requirement ID in the test
   name if the tool supports it, otherwise a small step that writes `req-results.json`
   (STANDARD 8.1), plus a call of `check` after the tests.
   **No automated tests at all** (for example a game checked by screenshots in an
   emulator): nothing can deliver test results. Propose a step of its own that runs
   `check --without-tests` (for example a `make check` target or a CI step), outside
   the build so that a build does not fail on documentation alone; requirements then
   become `implemented` only with a proof by hand (`evidence` and `verification`,
   STANDARD 3.4). Name a harness that writes `req-results.json` as a later option, and
   record the choice in an ADR with `status: proposed`.
4. Write nothing that you have not tried in this project. Suggest describing the result
   as a new integration for spine (see `integrations/README.md` in the spine
   repository), so the next project can reuse it.
