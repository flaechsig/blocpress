---
name: spine-init
description: >-
  Start a project's documentation according to spine: agree on the project language,
  draft the vision with the user, choose the spokes the project uses, and write profile,
  vision, themes, first stories, README and AGENTS.md. Use when the user wants to set up spine, start the documentation of a
  new project, or calls /spine-init. After an update of spine, use spine-update instead.
---

# spine-init

You set up the documentation of a project according to spine. The rules are in
`.spine/STANDARD.md`; read sections 1–3 before you write anything. You work in dialogue:
you propose, the person decides, and you write only after approval.

## Rules for the whole run

- **Propose instead of interrogating.** Turn what the person says into concrete drafts
  they can confirm or correct. Ask at most two rounds; never push.
- **Nothing is invented.** What the person does not know stays
  `UNKNOWN` with the open question (STANDARD principle 6).
- **Only the core statement of the vision is required.** Everything else may stay open.
- **Never overwrite existing files without asking.** Show what you would change.
- **Write only after explicit approval.**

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

## Step 0 — Check the installation (silently)

1. Run from the repository root. `.spine/STANDARD.md` and `.spine/spine.pyz` must
   exist; they come from the installation one-liner. `.spine/` holds the configuration,
   `docs/` only the documentation. If they are missing, tell the person
   and show the one-liner from the spine quickstart.
2. Read the spine version from the first line of `.spine/STANDARD.md`
   (`<!-- spine X · … -->`).
3. Check that `python3 --version` works. If it does not, tell the person that the checker
   needs Python 3.9 or later, and continue with everything except the check in step 6.
4. Check that `git --version` works and whether the folder is a Git repository
   (`git rev-parse --is-inside-work-tree`). Without Git, tell the person that spine
   needs it (STANDARD 2.6) and stop.
5. Treat the folder as a real project. Do not assume it is a test or a throwaway, and
   do not skip steps on that assumption.

## Step 1 — Language

Ask in English, with a suggestion derived from the person's first message:

> Which language should the project documentation use? Suggested: German (de). OK?

Use the answer as `language` (ISO 639-1 code). From now on, talk to the person in that
language.

## Step 2 — Situation

- **`.spine/PROFILE.md` exists** → the project is already set up. Say so, suggest
  `spine-update` after an update of spine, otherwise `spine-spec-require`, and stop.
- **The repository already contains code or documentation** (beyond the files from the
  installation) → say that `spine-adopt` is meant for existing projects. Continue only if
  the person explicitly wants to start the documentation fresh.
- **Otherwise** → new project, continue.

If the folder is not yet a Git repository, propose `git init -b main` with one sentence
why (branches for every change, the history as part of the proof) and run it after
approval, before anything is written. `-b main` names the main branch independently of
the machine's Git configuration.

## Step 3 — Vision in dialogue

If the person has not described the project yet, ask for two or three sentences.

From that description, propose drafts for all of the following in one message, in the
project language, numbered so the person can answer briefly:

1. **Core statement** — the vision in one sentence, for example "For <target group> who
   <need>, <product> is a <category> that <benefit>. Unlike <alternative>, …"
2. **Problem** — what is bad today, and for whom
3. **Target group and stakeholders**
4. **Success** — how we will know it works, measurable where possible
5. **Non-goals** — what deliberately does not belong
6. **Quality goals** — suggest at most three
7. **Themes** — suggest three to seven epics, each with an ID `E-<NAME>` (upper case, descriptive)
   and a one-line description
8. **First stories** — for each theme one to three stories in the form "As <role> I want
   <goal> so that <benefit>", with a short title. Number them `US-0001`, `US-0002`, …
   across all themes. Requirements come later with `spine-spec-require`.
9. **Constraints** — technology, platform, norms, budget, time
10. **Decisions already made** — for example language or platform
11. **Spokes** — which spokes of spine the project uses (`modules` in the profile,
    STANDARD 2.3), as a suggestion with one reason each, derived from the description and
    from what is already in the folder:
    - `specification` — always: the way of working with stories, requirements and decisions;
    - `implementation` — the project builds code and tests it, or will (a build file, tests,
      a programming language named);
    - `acceptance` — people use the product through an interface (a user interface, a web
      page, an app, a command line for users) and someone accepts it against the stories;
    - `security` — the product is reachable over a network, handles logins, personal data or
      payments, or depends on third-party packages with security relevance;
    - `discovery` — the folder already holds a grown system whose current state nobody has
      described yet; for a new project it stays out.
    Name the ones you leave out too, in one line, so that the person can add them. All
    spokes are installed already; the choice decides which skills are set up for the agent.

Mark every draft that you derived rather than heard as a suggestion. For anything you
cannot derive, write `UNKNOWN` with the open question.

The person confirms, corrects or says "don't know yet". Incorporate the answers. Then
show the complete result once more and ask for approval to write.

## Step 4 — Write (after approval)

Write in the project language; folder and file names and front-matter keys stay English
(`.spine/STANDARD.md` section 2.4).

| File | Content |
|---|---|
| `.spine/PROFILE.md` | front matter `language` (requirement statements follow it, STANDARD 2.4; no `statement_language`), `sources: []`, `model: "1.0"` (the model version, STANDARD 2.3), `modules` with the spokes the person approved (item 11); below, the heading for deviations with an empty list |
| `docs/01-goals/vision.md` | core statement, problem, target group and stakeholders, success, non-goals, quality goals, and a section "Themes" that links to `README.md` (STANDARD 3.1) |
| `docs/01-goals/epics/E-<NAME>.md` | one per theme: front matter `id`, `title`; heading; what the theme covers and why |
| `docs/01-goals/stories/US-NNNN.md` | one per story: front matter `id`, `title`, `epic`, `requirements: []`, `status: open`; the body as STANDARD 3.3 describes |
| `docs/02-constraints.md` | only if constraints are known |
| `docs/09-decisions/ADR-NNNN.md` | one per decision already made, `status: proposed`, sections context, decision, consequences (STANDARD 3.5) |
| `docs/01-goals/requirements/REQ-NNNN.md` | only for measurable quality goals: `category: quality`, `status: proposed`, EARS statement in English (STANDARD 3.4) |
| `docs/README.md` | the translated README, see below |
| `AGENTS.md` | see below |
| `.claude/CLAUDE.md` | only if neither `CLAUDE.md` nor `.claude/CLAUDE.md` exists: the single line `@../AGENTS.md` |

Do not create empty chapters.

Write `modules` only as approved: a spoke you suggested but the person did not confirm stays
out. Then run `python3 .spine/spine.pyz modules`; it sets up the skills of these spokes and
removes the others.

### The README

Translate `.spine/README.en.md` into the project language and write it to
`docs/README.md`, as STANDARD 2.4 describes, with the version from step 0 in the first
line.

### AGENTS.md

If `AGENTS.md` does not exist, create it. If it exists, add a section "Documentation
(spine)" and leave everything else unchanged. Content as STANDARD 2.2 describes; the
check, at the latest before merging and preferably before every commit, in this order:

  ```
  <the project's test command, e.g. mvn verify>
  python3 .spine/spine.pyz render
  python3 .spine/spine.pyz check
  ```
  As long as the project has no tests yet, write the first line as a placeholder
  comment, followed by: "Create the build and the first tests with `spine-build-connect`, so that
  they are connected to spine from the start." `python3 .spine/spine.pyz check
  --without-tests` checks the documentation alone.

  End the section with the empty region for the skills of spine, on two lines of their own:
  `<!-- generated:skills -->` and `<!-- /generated -->`. The tool fills it (`modules`,
  `render`): which task is done with which skill, and when to note something in the journal
  (STANDARD 2.2, section 4). Never write its content yourself.

## Step 5 — Check

Run `python3 .spine/spine.pyz render`, then `python3 .spine/spine.pyz check`.
The check must report `OK`. Fix errors in the files you wrote; if an error points to
something you cannot decide, ask.

## Step 6 — Close

Summarise in a few lines what was written, name the spokes in use, list the open questions
(they also appear in `docs/01-goals/README.md`), and suggest:

- reviewing the changes with `git status` and committing everything, including the files
  from the installation, as the first commit on the main branch; offer to do it after
  approval. This is the only commit directly on the main branch; all later work happens
  on branches (METHOD 2.7).
- connecting a remote repository, if there is none yet (`git remote -v`). Explain in two
  sentences: working alone needs no remote, branches work locally; a team shares a
  remote as its meeting point, and where it lives is the team's decision. If the person has already created an empty repository at a
  provider, offer to run `git remote add origin <url>` and `git push -u origin main`
  with the URL they give. Do not create repositories at a provider.
- `spine-spec-require` for the most important theme as the next step
- `spine-build-connect` before the first build file or test is written, so that the build is
  connected to spine from the start

