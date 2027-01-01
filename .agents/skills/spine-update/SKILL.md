---
name: spine-update
description: >-
  Finish an update of spine in a project: translate the README again where its English
  source changed, remove files spine no longer delivers, and run the checker. Use after
  running the spine installation command again, or when the user calls /spine-update.
---

# spine-update

The installation command has just written a new version of spine into `.spine/`,
`.agents/skills/spine-*` and `.claude/skills`: the hub and every spoke, each spoke in
`.spine/<module>/`. You finish the update. Everything the project wrote itself stays
untouched, except where a step below says otherwise and the person approves.

**The spokes in use stay as they are** (STANDARD 2.3). `modules` in `.spine/PROFILE.md` names
them; without the field, specification and implementation are in use, and every spoke whose
manifest is already in `.spine/spokes/`. You never add or remove a spoke in this run. If a spoke
would help the project (step 1.3, or the project clearly has a task for it), name it in the
summary as a suggestion for later: the person adds it to `modules` when they want it.

Talk to the person in the project language (`language` in `.spine/PROFILE.md`).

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

## Branch

Before writing anything, check the current branch (`git branch --show-current`). On the
main branch, propose a branch for this work (`docs/<topic>`, METHOD 2.7) and create
it after approval. Never write to the main branch.

## Step 1 — Read the state (silently)

0. **Work of the person not yet committed:** `git status --porcelain`, without what the
   installation command just wrote (`.spine/`, `.agents/skills/`, `.claude/skills`, and
   `logs/.gitignore`, `certs/.gitignore` that it adds where security is in use). These
   changes belong to the person; the migration only runs on a clean working tree (step 3.0).
1. The installed version: first line of `.spine/STANDARD.md` (`<!-- spine X · … -->`).
1a. **Spokes in use:** `modules` in the profile, or, without the field, specification,
   implementation and the spokes with a manifest in `.spine/spokes/`. The step `modules`
   (step 3.1) sets them up again from the new version.
2. The README version: first line of `docs/README.md` (`<!-- spine Y · … -->`).
3. **The folders of docspine** (ADR-0038): `.docspine/`, `.secspine/`, `.accspine/`, skill
   folders `.agents/skills/docspine-*`, `secspine-*`, `accspine-*`, manifests
   `.spine/spokes/secspine.yaml` and `accspine.yaml`. Also every place outside these folders
   that calls an old tool: build files and CI configuration (for example `pom.xml`,
   `build.gradle`, `Makefile`, `package.json`, `.github/workflows/`, `.gitlab-ci.yml`) that
   call `.docspine/docspine.pyz`, `.secspine/secspine.py` or `.accspine/accspine.pyz`, and
   where `AGENTS.md`, comments or the names of steps and jobs in these files name the tools
   docspine, secspine or accspine. What belongs to secspine (`.secspine/`,
   `secspine-*`, its manifest, the calls of `secspine.py`) goes only once security is
   in use (step 1.1a); likewise accspine only with acceptance in use. Every installation
   brings `.spine/security/` and `.spine/acceptance/`; that alone does not mean the spoke is in
   use. Otherwise the project would lose a tool it uses: keep these, and name adding the
   spoke to `modules` as a suggestion for later. The findings under `security-review/` and the
   acceptance tests under `acceptance/` are the project's own work: they stay as they are.
3b. **The push lock of secspine:** whether the pre-push hook (`git rev-parse --git-path
   hooks`, file `pre-push`) calls `.secspine/secspine.py`. It is not in the repository; after
   the move every push would fail on the missing file.
3a. **Skills a module no longer delivers:** the hub's skill folders (`spine-init`,
   `spine-adopt`, `spine-update`) that `.spine/MANIFEST` does not list. Those of the spokes
   are the job of the step `modules` (step 3.1): it sets up the skills of the spokes in use,
   removes those of the others, and within a spoke's own prefix (`spine-spec-`,
   `spine-build-`, `spine-sec-`, `spine-accept-`) the folders it no longer delivers. Never
   remove other `spine-*` folders.
4. **The migration** (ADR-0037): run `python3 .spine/spine.pyz migrate --dry-run`. It
   lists every mechanical change from the model version in the profile to the checker's:
   files of older versions, the profile in its old place, `requires` at ADRs that becomes
   `decisions`, old acceptance sections, the model version. You do not make these changes
   yourself, and you do not look for them by hand.
5. Diagram sources (DOT, PlantUML) under `docs/` whose SVG carries no checksum yet
   (`diagram-not-current` (error 12) since version 0.17), and whether Graphviz or PlantUML is installed.
6. Requirements that mention an ADR in their text without naming it in `decisions`
   (`requires` at the ADR is the migration's job).
7. Chapter 11 as a single file `docs/11-risks.md` that numbers its risks or debts (for
   example `R-9`, `SEC-4`, `TD-2`), and stories that refer to them in their text. Since
   version 0.21 these can be files with IDs (STANDARD 3.8).
8. Acceptance tests that name a story whose criteria the migration numbers: they will need
   the ID of the criterion they test.
9. Risks whose `addresses` name stories that only touch them (since 0.23 a story names a
   risk only if it is needed to close it, STANDARD 3.8).
10. **The check of the new version:** `python3 .spine/spine.pyz check --without-tests`. Leave
   out what the update resolves by itself (the old layout, the migration, generated regions,
   the README). Every other finding is a rule the project did not know yet: it goes into the
   proposal, with a way to resolve it.
11. **Stories that only list requirements** (since 0.65): run `python3 .spine/spine.pyz query
   story` and take the stories with `inventory: true`, finished stories that list requirements
   and have no criterion of their own, such as a story „Bestand …“ per epic. Each can be retired
   into its epic: its requirements then name the epic in `epic` (STANDARD 3.4). Note each with
   its epic and the number of its requirements. None found: nothing to propose.

## Step 2 — Propose

Tell the person what the update brought: the entries in `.spine/CHANGELOG.md` that
are newer than the README's version. Then list what you would do:

- **Your own work:** if step 1.0 found changes of the person, name them and say that they
  are set aside for the update and restored afterwards, uncommitted.
- **README:** translate `.spine/README.en.md` again into `docs/README.md` if its
  version differs from the installed version; otherwise "README is current".
- **Migration:** the list from `migrate --dry-run` (step 1.4), unchanged, in plain words.
  It runs after the installation is committed, as a change of its own.
- **Move to `.spine/`** (step 1.3): `.docspine/PROFILE.md` to `.spine/PROFILE.md` (only if
  the latter does not exist), then remove the folders, skill folders and manifests found,
  except those you must keep because a spoke is not in use.
  In the project's `AGENTS.md`, replace the old paths and skill names with the new ones
  (table below). Calls of the old tools in build files and CI configuration (step 1.3)
  change to their new paths. Where `AGENTS.md`, a comment or the name of a step or job names
  docspine, secspine or accspine, it now says spine, security or acceptance. Change nothing
  else in these files; findings and acceptance tests stay untouched.
- **Push lock** (step 1.3b, only once security is in use): move the hook with
  `python3 .spine/security/security.py install-hook`, which replaces the line of secspine.
- **Spokes:** the spokes in use (step 1.1a), unchanged; the step `modules` sets up their
  skills from the new version and removes those of spokes not in use and those no longer
  delivered.
- **Skills in `AGENTS.md`:** if the project's `AGENTS.md` has a section of spine without the
  region `skills`, it gets the empty region at the end of that section; the tool fills it
  with which task is done with which skill, and when to note something in the journal.
- **Leftover skills:** delete the hub's skill folders found in step 1.3a.
- **Stories that only list requirements** (step 1.11): show the list, each story with its epic
  and its requirements, and ask whether to retire them into their epics. This is the person's
  decision; propose it as a choice of its own, which the person may decline or limit to some
  stories.
- **Findings of the new check** (step 1.10): each with what you would do, for example a risk
  that is `closed` but no story works on it becomes `accepted` or `superseded` (with
  `superseded_by`), depending on what its text says. Where the text does not tell, ask.
- **Diagram images:** render the images found in step 1.5 once with
  `python3 .spine/spine.pyz diagram`, so that they carry the checksum of their
  source (STANDARD 9). If the tool is missing, name it; the check reports the images
  until they are rendered.
- **Decisions named only in the text** (step 1.6): list them as candidates for
  `decisions` and let the person decide each one. After the migration the check may report
  `built-on-open-decision` (error 18) where a requirement was built against an ADR that is
  still `proposed`; show it and ask whether to accept the ADR or set the requirement back.
- **Acceptance tests** (step 1.8): give each the ID of the criterion it tests, as the
  migration numbered them.
- **`addresses` (review):** show the risks found in step 1.9 with the stories that only
  touch them, and let the person decide which to remove.
- **Risks with IDs (optional):** if step 1.7 found numbered risks, offer to move them
  into `docs/11-risks/`, one file each. Numbers are kept (`R-9` → `R-0009`); a status
  such as "fixed" becomes `closed` only if every story that works on the risk is
  `verified`, otherwise `open`, and you name it. References in the text of stories
  become `addresses`; notes like "fixed on …" in stories and in chapter 11 are dropped,
  because the risk shows its stories. Text that is not a risk (footnotes, "checked, no
  risk") goes into `docs/11-risks/README.md` above the generated region. This step can
  also be done later; without it nothing breaks.

If there is nothing to do, say "Nothing to do" and carry out only steps 3.0, 3.1 and 3.5 to 3.7, without asking again.

Wait for approval.

## Step 3 — Carry out (after approval)

In this order, so that each part is a change of its own:

0. **Set aside the work of the person** (step 1.0), and only that:
   `git stash push --include-untracked -m "before spine-update" -- <their paths>`. Never
   stash what the installation wrote.
1. **Installation:** if the project's `AGENTS.md` has a section of spine (it names
   the checker, before the move under its old name, step 1.3) but no line
   `<!-- generated:skills -->`, add at the end of that
   section the empty region on two lines of their own, `<!-- generated:skills -->` and
   `<!-- /generated -->`; change nothing else in the file and never write the region's
   content yourself. If `AGENTS.md` has no section of spine, append one at the end, titled
   "Documentation (spine)" in the project language: where the documentation is
   (`docs/README.md`, `.spine/PROFILE.md`), the check before a commit (the project's test
   command if you know it, then `python3 .spine/spine.pyz render` and
   `python3 .spine/spine.pyz check`), and as its last lines the empty region. If `AGENTS.md`
   does not exist, create it with only that section. Leave the rest of the file as it is.
   Then run `python3 .spine/spine.pyz modules`, even if the installation
   command already did: an older version's command only unpacked. It sets up the spokes in
   use and leaves the profile as it is. Then commit what the installation wrote and
   `modules` changed (`.spine/`, `.agents/skills/`, `.claude/skills`, `AGENTS.md`, and the
   `.gitignore` files it added for a spoke), message `spine <version> installiert` in the project
   language. `migrate` only runs on a clean working tree.
2. **Move:** carry out the move to `.spine/` with `git mv` for the profile and `git rm` for
   the rest. In the same commit, update the project's `AGENTS.md`: replace only
   these names, leave every other line as it is; a spoke that is still kept (step 1.3) keeps
   its old names.

   | Old | New |
   |---|---|
   | `.docspine/docspine.pyz` | `.spine/spine.pyz` |
   | `.docspine/` (profile, standard, …) | `.spine/` |
   | `docspine-init`, `-adopt`, `-update` | `spine-init`, `spine-adopt`, `spine-update` |
   | `docspine-require`, `-decide`, `-impact` | `spine-spec-require`, `spine-spec-decide`, `spine-spec-impact` |
   | `docspine-gate`, `-build`, `-prove` | `spine-build-connect`, `spine-build-code`, `spine-build-prove` |
   | `.secspine/secspine.py`, `secspine-<verb>` | `.spine/security/security.py`, `spine-sec-<verb>` |
   | `.accspine/accspine.pyz`, `accspine-<verb>` | `.spine/acceptance/acceptance.pyz`, `spine-accept-<verb>` |
   | docspine, where the text names the tool | spine |
   | secspine, accspine, where the text names the tool | security, acceptance |

   Build files and CI configuration that call an old tool change in the same commit, the
   same way; only the calls, the comments and the names of steps and jobs that name a tool.
   Leave `security-review/` and `acceptance/` as they are.

   Commit it on its own, message `spine: Umzug nach .spine` in the project language. The
   migration needs the profile in `.spine/`.

   Then, if approved (step 1.3b), run `python3 .spine/security/security.py install-hook`. It
   changes only `.git/hooks/pre-push`, nothing to commit.
3. **Migration:** run `python3 .spine/spine.pyz migrate`. It does exactly what the dry
   run listed and does not commit. Commit its changes on their own, message naming the
   model version. If it stops because of uncommitted changes, show them and ask; never
   carry out its steps by hand.
4. **The rest**, as approved:

- Translate the README as STANDARD 2.4 describes, with the installed version in the first
  line.
- Move, delete and edit as approved. Delete with `git rm` where the file is tracked, so
  the deletion shows up in the next commit.
- Resolve the findings of the new check as approved.
- Stories that only list requirements, as approved (step 1.11): for each, run
  `python3 .spine/spine.pyz decide retire US-NNNN --by E-NAME` with its own epic, after `render`
  run `check`, and commit with the message `decide` printed, one commit per story, without a
  trailer: the retirement is the person's decision. Never set `epic` or the status by hand.

5. **Generated regions:** run `python3 .spine/spine.pyz render`. A new version often changes
   what render writes (for example the head of every story), so it may rewrite many files.
   If it changed anything, commit exactly these files on their own, message
   `spine <version>: generierte Bereiche erneuert` in the project language. Never leave them
   uncommitted: they would show up as foreign changes in the person's next work.
6. **Check:** run `python3 .spine/spine.pyz check`, as in step 4.
7. **Restore the work of the person** with `git stash pop` once everything is committed. It
   stays uncommitted, as it was. If the pop conflicts, stop and show it. Do not run render
   after that: the working tree holds only the person's own work, as before the update.

## Step 4 — Check

The check runs in step 3.6, after render and before the person's work comes back. It must
report `OK`. Fix errors caused by the update and commit the fixes; if an error points to the
project's own content, show it and ask.

## Step 5 — Close

Summarise in a few lines: old and new version, what changed in the project, the spokes in
use (unchanged), and that the person's own work set aside in step 3.0 is back, uncommitted
as before. If a spoke not in use would help (step 1.3), suggest it: the person adds it to
`modules` in the profile and runs `python3 .spine/spine.pyz modules`, or asks you to do it.
