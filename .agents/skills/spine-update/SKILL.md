---
name: spine-update
description: >-
  Finish an update of spine in a project: translate the README again where its English
  source changed, remove files spine no longer delivers, and run the checker. Use after
  running the spine installation command again, or when the user calls /spine-update.
---

# spine-update

The installation command has just written a new version of spine into `.spine/`,
`.agents/skills/spine-*` and `.claude/skills`. You finish the update. Everything the
project wrote itself stays untouched, except where a step below says otherwise and the
person approves.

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
   installation command just wrote (`.spine/`, `.agents/skills/`, `.claude/skills`). These
   changes belong to the person; the migration only runs on a clean working tree (step 3.0).
1. The installed version: first line of `.spine/STANDARD.md` (`<!-- spine X · … -->`).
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
   installed, that is `.spine/security/` exists; likewise accspine only with
   `.spine/acceptance/`. Otherwise the project would lose a tool it uses: keep these, and name
   the installation of the spoke as a next step. The findings under `security-review/` and the
   acceptance tests under `acceptance/` are the project's own work: they stay as they are.
3b. **The push lock of secspine:** whether the pre-push hook (`git rev-parse --git-path
   hooks`, file `pre-push`) calls `.secspine/secspine.py`. It is not in the repository; after
   the move every push would fail on the missing file.
3a. **Skills a module no longer delivers:** for each module that has a `MANIFEST` (the hub
   in `.spine/MANIFEST`, a spoke in `.spine/<module>/MANIFEST`), its skill folders that the
   manifest does not list. A module owns only its own folders: the hub `spine-init`,
   `spine-adopt`, `spine-update`; specification `spine-spec-*`; implementation
   `spine-build-*`; security `spine-sec-*`; acceptance `spine-accept-*`. Never remove other
   `spine-*` folders.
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
  except those you must keep because a spoke is not installed yet.
  In the project's `AGENTS.md`, replace the old paths and skill names with the new ones
  (table below). Calls of the old tools in build files and CI configuration (step 1.3)
  change to their new paths. Where `AGENTS.md`, a comment or the name of a step or job names
  docspine, secspine or accspine, it now says spine, security or acceptance. Change nothing
  else in these files; findings and acceptance tests stay untouched.
- **Push lock** (step 1.3b, only once security is installed): move the hook with
  `python3 .spine/security/security.py install-hook`, which replaces the line of secspine.
- **Leftover skills:** delete the skill folders found in step 1.3a.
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

If there is nothing to do, say "Nothing to do" and continue with step 4.

Wait for approval.

## Step 3 — Carry out (after approval)

In this order, so that each part is a change of its own:

0. **Set aside the work of the person** (step 1.0), and only that:
   `git stash push --include-untracked -m "before spine-update" -- <their paths>`. Never
   stash what the installation wrote.
1. **Installation:** commit what the installation command wrote (`.spine/`,
   `.agents/skills/`, `.claude/skills`), message `spine <version> installiert` in the
   project language. `migrate` only runs on a clean working tree.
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

5. **Restore the work of the person** with `git stash pop` once everything is committed. It
   stays uncommitted, as it was. If the pop conflicts, stop and show it.

## Step 4 — Check

Run `python3 .spine/spine.pyz render`, then `python3 .spine/spine.pyz check`.
The check must report `OK`. Fix errors caused by the update; if an error points to the
project's own content, show it and ask.

## Step 5 — Close

Summarise in a few lines: old and new version, what changed in the project, and that the
person's own work set aside in step 3.0 is back, uncommitted as before.
