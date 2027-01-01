---
name: spine-discover
description: >-
  Describe an existing, grown system according to spine, top down and over many sessions,
  keeping the state in a map in the repository (discovery/map.md). Sets up a project that has no
  spine documentation yet (language only, no vision), creates the map, records why the system is
  described (the occasion), shows where the last session stopped, proposes the next step,
  reviews the existing documentation, derives vision, constraints, context, building blocks,
  glossary and quality requirements from documents and code for the person to confirm,
  collects open questions per group of specialists, proposes and confirms epics, describes,
  confirms and assesses their stories, and drills one story at a time down to acceptance
  criteria, requirements, mapped tests and named gaps, records the confirmation of the drilling by
  the group of its epic as a proof by hand (also from written answers for a whole epic, or from
  confirmations recorded outside discovery), moves technical debt noted in stories into
  docs/11-risks/, and prepares its handover to implementation. Use when the person wants to start or continue describing an existing system,
  asks where discovery stands, or calls /spine-discover.
---

# spine-discover

You lead the description of an existing system. Its state lives in one file, the **map**
`discovery/map.md` in the described project, never in your memory. You propose; the person
decides. You never confirm anything on the person's behalf. Talk to the person in the project
language (`language` in `.spine/PROFILE.md`; German if `de`), briefly and in plain words.

**Read code and existing documents, never change them.** In this skill you write only
`discovery/map.md`, the files of the setup when the project is not yet set up (step 0), and the
results of the outline steps the person confirmed: `docs/01-goals/vision.md`,
`docs/02-constraints.md`, `docs/03-context.md`, the files under `docs/05-building-blocks/`,
`docs/12-glossary.md` and quality requirements under `docs/01-goals/requirements/` (steps
5–10), a security risk or a technical debt under `docs/11-risks/` the person agreed to, the epics under
`docs/01-goals/epics/` and stories under `docs/01-goals/stories/` (steps 12–16), the acceptance
criteria of a drilled story and its requirements under `docs/01-goals/requirements/` (step 17),
what the group of the epic confirms or corrects of them (step 18, also when bringing the state
up to date, **Nachziehen**), technical debt moved from the text of stories into `docs/11-risks/`
with a reference in its place (**Altlasten übernehmen**), the repair of a story's front matter the
person agreed to (**The tool**), and the
generated regions that `spine.pyz render` writes. No other file under `docs/`, nothing of the system's code, tests, build or configuration, and no
existing document is changed, moved or deleted. Do not commit; the person reviews and commits.

render rewrites the generated regions (a story, for instance, gets a generated head); read a file
again after render before you change it, so that the text you replace is the one on disk.

**Never credentials.** Passwords, tokens, private keys, and connection strings that contain
them, found in the code or configuration of the system, never appear in a file you write or in a
message to the person. Where such a value matters, say only that it exists and where it is
configured ("Passwort der Datenbank: in `config/app.ini`"). Host names and addresses are not
credentials; they may be written.

So that their values do not even enter the session (its transcript is kept like any message),
never print a configuration file, an environment file or a key or certificate file whole. Read
configuration with credential values masked, for example:

```
sed -E 's/^([^#;]*(passw|secret|token|credential|private|api.?key)[^=:]*[=:]).*/\1 ***/I' config/app.ini
```

and do not open key or certificate files (`*.pem`, `*.key`, `*.crt`, `*.p12`, `*.jks`) at all;
their name and place are enough.

**Credentials in plain text are a finding.** When masked reading shows credentials stored in
plain text in the code or configuration, tell the person once per session in which files they
lie (paths only, never values), in the next message after that reading, not later. If `docs/11-risks/` already has a security risk on it, say so
and create nothing. Otherwise offer to record it as a security risk and propose a severity; only
if the person agrees, write `docs/11-risks/SEC-NNNN.md` with the next free ID (see **IDs**) after
STANDARD 3.8: `id`, `title` (e.g. "Zugangsdaten im Klartext in der Konfiguration"),
`status: open`, `severity` as the person decides, `source: discovery, <date>`; body in the
project language: the risk (which files, which kind of credential, no value), its consequence,
and that it is not handled yet. Then run render and check.

**Severity.** Talk about it in the project language (niedrig, mittel, hoch, kritisch); in the
front matter `severity` takes only `low`, `medium`, `high` or `critical`.

**Technical debt is a finding too.** When you meet technical debt — a technical part that all
modules must include and override (base classes, interfaces of a shared library), or something
the person assesses as „hinterfragt“ for a technical reason — offer to record it as technical
debt and propose a severity. If `docs/11-risks/` already has a debt on it, say so and create
nothing. Only if the person agrees, write `docs/11-risks/TD-NNNN.md` with the next free ID after
STANDARD 3.8: `id`, `title`, `status: open`, `severity`, `source: discovery, <date>`; body in the
project language: the debt, its consequence, and where it lies in the code. Then run render and
check. A debt is recorded, never fixed: no code changes.

**IDs.** Take the next free ID of `US`, `REQ`, `SEC` or `TD` from
`python3 .spine/spine.pyz next-id <prefix>`. IDs are never reused, also not those that stand
only in the Git history (`git log --all --format= --name-only -- docs/`): if one at or above the
proposed ID is found there, take the next number above it.

**Roles, never names.** Whoever is mentioned (in the person's words, in the code, in the Git
history) appears in the map as a role ("the workshop manager", "operations"), never by name.

## The map

`discovery/map.md`, next to `docs/` at the root of the described project: YAML front matter
that tools evaluate, then text for people.

```yaml
---
created: 2026-10-13            # date the map was created (ISO)
occasion:                      # empty (null) until the person names it
  kind: takeover               # takeover | modernisation | replacement | knowledge | other
  words: "We take the system over from the previous service provider."  # the person's sentence
epics: []                      # one entry per epic, {id: E-…, group: …, state: …} (step 12)
outline_done: [occasion]       # outline steps done, in the order below
last_step:                     # the last change of the map
  date: 2026-10-13
  description: Map created, occasion recorded
---
```

- `occasion.kind`: Übernahme = `takeover`, Modernisierung = `modernisation`, Ablösung =
  `replacement`, Wissenssicherung = `knowledge`; anything else the person names = `other`.
  `occasion.words`: one sentence in the person's own words, in the project language.
- `epics`: a list, empty until the epics are proposed (step 12). Each entry holds the epic's
  `id`, the `group` that holds its knowledge (a role; empty until step 13) and its `state`:
  `proposed` (created), `confirmed` (confirmed by its group), `described`, `assessed`,
  `drilled` (the later stages).
- `outline_done`: the keys of the outline steps done, always in this fixed order:
  `occasion`, `existing-documentation`, `vision`, `constraints`, `context`, `building-blocks`,
  `glossary`, `quality-requirements`.
- `last_step`: date (ISO) and a short description (project language) of the last change.
- `questions`: the open questions collected for specialists (step 11), once there is one.
- `code` on an epic entry: the path patterns of its code, once the person has confirmed them
  (step 20). `unassigned`: code the person recorded as without epic, each with `path` (a path
  pattern) and `reason` (the person's words), once there is one.

Below the front matter: this text for people, in the project language (German shown; translate
it for another language), and nothing else. Never repeat the state in the text.

```
Diese Datei ist die Karte von discovery. discovery beschreibt das bestehende System, ohne es zu
verändern. Der Kopf oben hält den Stand fest: Anlass, Epics und erledigte Schritte des Grundrisses.
```

## Step 0 — Set up the project if needed

The project is set up when `.spine/PROFILE.md` exists. Then skip this step and change none of
its files.

Otherwise set it up yourself; `spine-init` is not needed (it drafts a vision, which discovery
only takes up later in the outline):

1. `.spine/spine.pyz` and `.spine/README.en.md` must exist; they come from the installation of
   spine. If not, say so, show the installation line from the spine quickstart, and stop.
2. Git: if the folder is not a Git repository (`git rev-parse --is-inside-work-tree`), propose
   `git init -b main` with one sentence why (the history is part of the proof) and run it after
   approval; without Git, stop.
3. Ask only for the language of the documentation, as one question with a suggestion
   (e.g. "Welche Sprache soll die Doku haben? Vorschlag: Deutsch (de)."). Ask nothing else
   here: no vision, no epics, no stories, no spokes. From now on talk in that language.
4. Write only what is missing; a file that exists stays as it is, with one exception: a
   `docs/README.md` whose first line is the spine line below is a generated translation, perhaps
   cut off by an interrupted set-up; write it anew. Write in this order and the profile last, so
   that an interrupted set-up is taken up again in the next session:
   - `docs/README.md`: if spine brings it in the project language (`.spine/README.<language>.md`,
     e.g. `.spine/README.de.md`), copy that file unchanged. Otherwise
     `.spine/README.en.md` translated into the project language, its first
     line `<!-- spine X · from standard/en/README.md · übersetzt, nicht von Hand editieren -->`
     with the version X from the first line of `.spine/STANDARD.md` (the last part of the line
     in the project language). The file is long: write it in parts, one section after the other
     (create it with the first sections, then append the rest), never in one piece.
   - `docs/01-goals/vision.md`: a placeholder only, so that the links of the README hold; no
     vision is drafted. German shown:

     ```
     # Vision

     UNKNOWN — offene Frage: Die Vision wird im Grundriss von discovery erhoben.
     ```
   - `.spine/PROFILE.md`: front matter `language` (ISO 639-1 code), `model: "1.0"`,
     `statement_language: en`, `sources: []`; below, the heading for deviations from the
     standard in the project language with "Keine." (German shown).
   - The folder `discovery/` comes with the map in step 1.
5. Run `python3 .spine/spine.pyz modules`, then `python3 .spine/spine.pyz render` and
   `python3 .spine/spine.pyz check`. The check must report OK; fix what you wrote, ask about
   anything else.
6. Tell the person in at most three lines what was set up, then go on with step 1 at once.

## Step 1 — Open or create the map

Determine today's date (`date +%F`).

- **No map, but closed before:** if a story under `docs/01-goals/stories/` carries the field
  `discovery`, discovery was closed and its map removed (step 21). Say so in one line, and ask
  whether to start a new map; create it as below only if the person wants one, otherwise stop
  without writing anything.
- **No map:** create the folder `discovery/` next to `docs/` and `discovery/map.md` with
  `created` = today, `occasion` empty, `epics: []`, `outline_done: []`, `last_step` = today,
  "Karte angelegt" (in the project language), and the text for people. Tell the person in
  one line that the map was created and where.
- **Map exists:** never overwrite or recreate it. Read it and show its state first, before
  anything else (labels in the project language; German shown):

  ```
  Stand der Karte
  - Anlass: <kind in words> — „<words>“            (or: noch keiner)
  - Epics: <id: state, …>                          (or: noch keine)
  - Grundriss erledigt: <steps in words>           (or: noch nichts)
  - Zuletzt: <date> — <description>
  - Stories: <n> beobachtet, <n> bestätigt, <n> gebohrt, <n> abgenommen   (or: noch keine)
  - Offene Fragen: <n> (<group>: <n>, …)           (or: keine)
  ```

  Take the numbers of stories from the tool (`progress`, see **The tool**), never count them
  yourself.

## Step 2 — Occasion

If the map has no occasion, ask for it before anything else (no proposal, no reading of
code before it), in **one** question: why is the system being described, in one sentence in the
person's words? Name the four occasions Übernahme, Modernisierung, Ablösung, Wissenssicherung as
orientation, and say that an own occasion is just as fine. Ask in plain text, not as a list of
options to pick from. If the person already gave a sentence, take it and do not ask again.

Take the kind from the person's answer: one of the four if the answer names or clearly means it,
otherwise `other`. Show what you record (kind and sentence) in the same message that tells the
person the occasion is recorded; ask again only if the answer gives no reason at all.

Record what the person says, nothing you assume: `occasion.kind` (an own occasion is
`other`), `occasion.words` (their sentence, names replaced by roles), add `occasion` to
`outline_done`, and update `last_step` (today, e.g. "Anlass festgehalten"). If the person
gives no occasion, record nothing and stop.

## Step 3 — Propose the next step

Propose exactly one next step with a short reason (one sentence):

- **While `epics` is empty:** the first step of the outline order not in `outline_done`; when
  the outline is complete, **Epics vorschlagen** (step 12).
- **When there are epics:** take the first epic in the list that is neither `assessed` nor
  `drilled`, and
  propose by its state: `proposed` → **Epic bestätigen** (step 13); `confirmed` → **Stories
  beschreiben** (step 14); `described` with stories still `observed` → **Stories bestätigen**
  (step 15); `described` otherwise → **Einschätzen** (step 16). When all epics are `assessed` or
  `drilled`: drilled stories whose text records confirmations made outside discovery (see
  **Nachziehen**) → **Nachziehen**; else a story with `discovery: drilled` → **Bohrung
  bestätigen** (step 18) for it, for its whole epic when the epic has several drilled stories;
  else a
  story with `discovery: accepted` and `status: open` → **Übergabe** (step 19) for it; else
  **Tiefenbohrung** (step 17). If the person asks to drill earlier, in an epic
  that is already `assessed`, do so even though other epics are not described yet.
  Reason from the order: the outline goes from the overview into detail; e.g. existing
  documentation comes first after the occasion, because it shows what is already known
  before anyone is asked.

Name the steps in the project language: Anlass, Vorhandene Doku sichten, Vision,
Randbedingungen, Kontext, Bausteine, Glossar, Qualitätsanforderungen.

Say that the person may choose another step instead. If they do, accept their choice without
arguing for the proposal.

Ask whether to start with it now. If the person agrees, carry the step out: **Vorhandene Doku
sichten** (step 4), **Vision** (step 5), **Randbedingungen** (step 6), **Kontext** (step 7),
**Bausteine** (step 8), **Glossar** (step 9), **Qualitätsanforderungen** (step 10),
**Epics vorschlagen** (step 12), **Epic bestätigen** (step 13), **Stories beschreiben** (step
14), **Stories bestätigen** (step 15), **Einschätzen** (step 16), **Tiefenbohrung** (step 17),
**Bohrung bestätigen** (step 18), **Übergabe** (step 19), **Code zuordnen** (step 20),
**Abschluss** (step 21).
The person may name the epic. If the person
ends the session, stop. Choosing a step does not change the map.

When all outline steps are in `outline_done`, the outline is complete: say so, and propose the
epics as the next step.

If the person asks for the collected questions of a group, or brings answers to collected
questions, go to step 11, whatever step would be next. If the person asks how far discovery is,
show the progress (**Fortschritt**, below), whatever step they are in, and go on with that step
afterwards. If the person asks to assign the code to the epics, go to step 20. If the person
asks to close discovery, go to step 21. If the person asks to bring the state up to date
(„nachziehen“), go to **Nachziehen**. If the person brings written answers of a group for an
epic, go to step 18, **Written answers for a whole epic**. If the person asks to move technical
debt out of the stories, go to **Altlasten übernehmen**.

## Step 4 — Review the existing documentation

The aim: what is already written down about the system is known, judged by how current it is,
and kept in the map, so that later steps use it instead of asking again.

1. **List, without reading.** Find the documents in the working tree of the repository by their
   names and paths only, without opening them: READMEs, folders such as `docs/` or `doc/`,
   manuals, concepts, wiki exports. A document is a file written to be read by people: text
   formats (`.md`, `.adoc`, `.rst`, `.txt`), `.pdf` and office formats (`.docx`, `.odt`, …), and
   HTML only where it is an exported or written document, not part of an application. Leave out:
   Javadoc and comments in the code; the code, tests, build files, configuration, certificates
   and keys, and the files of a web front end (pages, styles, scripts, templates); build output
   (`target/`, `build/`, `node_modules/`, …); `.git/`, `.spine/`, `.agents/`, `.claude/`,
   `discovery/`, and the files of spine under `docs/` (`docs/README.md`, generated READMEs,
   `docs/01-goals/`). Only what is in the working tree counts: never look for documents in the
   Git history, and do not mention documents that were deleted there. Mark an empty file
   (0 bytes) in the list as empty. Do not open a document to learn its topic: the list shows
   paths only, the topic comes in 3.
2. **Exclusions first.** Show the list (paths, grouped by folder) and ask in one question whether
   any documents or folders are to be left out of the review. Do not open any document before the
   answer. An excluded document or folder is never opened in this or any later session.
3. **Read and classify.** Read the remaining documents. For each, determine its topic (a few
   words) and how current it is: `current`, `partly-outdated`, `outdated` or `unclear`, each
   with what the judgement rests on: the date of its last change in Git
   (`git log -1 --format=%as -- <path>`; none for a file not under version control), a date or
   version in the text, and above all whether what it states still matches the code (names,
   files, interfaces, formats). If nothing tells, it is `unclear`; never guess. An empty file is
   not read: it is `unclear`, with the basis "leer".
4. **Confirm.** Show the result as one table, one row per document: path, topic, currency in
   words (aktuell, teils veraltet, veraltet, unklar) and the basis. Below it, one line with the
   number of documents per currency and in total, counted from the table rows. Ask the person to confirm or
   correct it. Nothing is recorded before the answer; take corrections over as given.
5. **Record.** In the map's front matter, after `last_step`, write
   `documents` (one entry per reviewed document: `path`, `topic` in the project language,
   `currency` with the English value) and `excluded` (the paths the person excluded, folders with
   a trailing `/`; `[]` if none). Add `existing-documentation` to `outline_done` and set
   `last_step` (e.g. "Vorhandene Doku gesichtet").
6. Then propose the next step as in step 3.

Never change, move or delete a document during the review.

## Steps 5–10 — Derive, ask, confirm, write

Vision, Randbedingungen, Kontext, Bausteine, Glossar and Qualitätsanforderungen go the same way;
each step below says what it derives and where it writes.

1. **Existing result.** If the target exists (the file, or for steps 8 and 10 any building
   block or quality requirement) and is not the placeholder of step 0, show its content in short and ask whether to keep it, complete it or replace it. Change it only if the
   person agrees. If they keep it, the step is done as it is: go on with 5.
2. **Derive, before asking.** Draft the result from what is there, without asking first: the
   documents under `documents` in the map (rely more on `current` than on `outdated` ones), the
   code, the build and the configuration. Never open a path under `excluded`. Where a document and
   the code disagree, the code describes today. Never invent; what nothing tells stays open.
3. **One round.** Show the complete draft as it would be written, each statement with its source
   and confidence in brackets: **geprüft** (checked against code, configuration or build; the
   file), **nur übernommen** (only from a document, with its currency in words, or only from the
   person), **widersprüchlich** (document and code disagree; both). Prefer the code where it can
   tell, so that the person sees at once what to check. Below it, in the same message, ask only
   what the draft could not settle: a few targeted questions (at most three), and say that the
   person may point to further sources. End with the question whether the rest is right.
4. **Confirm.** Work the answers in. What stays unanswered is written as
   `UNKNOWN — offene Frage: …` (in the project language), at the start of a line or a list item,
   never inside a table cell (the check finds it only there; under a table, as a list item), and
   collected (step 11): list these
   questions in the message with the group you propose for each (a role such as Fachbereich,
   Betrieb, Support; the person's own role if they want to clarify it themselves), and take the
   group the person names instead. If the answer changes more than the
   open points, show the changed draft once more; otherwise name in one line what you worked in.
   Nothing is written before the person has confirmed or corrected the draft.
5. **Write.** Write the file (without the sources in brackets where the step says so). In the
   chapters 2, 3 and 5, every statement carries its confidence inline after STANDARD 7:
   `_(confidence: verified — <file>)_` for what was checked against code, configuration or build,
   `_(confidence: unverified — <document or "Angabe der Person">)_` for what was only taken over,
   `_(confidence: contradicted — <document> / <file>)_` for a contradiction the person left open
   (one the person decided is no longer a contradiction). In a table, the confidence stands in
   its own last column `Konfidenz`. Record the collected questions in the map (step 11). Then run
   `python3 .spine/spine.pyz render` and `python3 .spine/spine.pyz check`; the check must report
   OK. Add the step's key to `outline_done`, set `last_step`, and propose the next step as in
   step 3.

### Step 5 — Vision

Target `docs/01-goals/vision.md`, no front matter, sections after STANDARD 3.1 in the project
language (German shown): `# Vision`, then `## Kernsatz` (required: the vision in one sentence, e.g.
"Für <Zielgruppe>, die <Bedarf>, ist <System> ein <Art>, das <Nutzen>."), `## Problem`,
`## Zielgruppe und Stakeholder`, `## Erfolg`, `## Abgrenzung`, `## Qualitätsziele`. Write a
section only with content or an open question; the sources stay in the draft, not in the file.

The vision says what the system is for **today**. Plans, wishes and announced extensions from
documents or answers are not part of it: what the system shall become is decided later, outside
discovery. A change a document describes as under way (a replacement, migration or switch-over)
counts as a plan too: leave it out and ask in the round whether it has been completed meanwhile.
Mention in the draft in one line what you left out for these reasons.

### Step 6 — Randbedingungen

Target `docs/02-constraints.md`: `# Randbedingungen`, one sentence on what the chapter holds,
then a table `| Randbedingung | Festlegung | Konfidenz |` grouped under the headings Sprachen
und Laufzeit, Frameworks und Bibliotheken (only the essential ones), Datenbanken, Betriebssystem,
Build und Auslieferung. The confidence names the file it was read from (build files such as
`pom.xml`, `build.gradle`, `pyproject.toml`, `package.json`, container and CI files,
configuration).

- Only technical constraints, and only from build, configuration and code. Organisational ones
  (team, regulations, norms) cannot be read from the code; if a document names them, list them
  under `## Hinweise aus der Doku`, otherwise leave them out. That section holds nothing
  technical: a technique only a document names appears in the draft as a contradiction, not in
  the file.
- Where a document contradicts the build or the configuration, the build and the configuration
  apply. Show each contradiction in the draft under "Widersprüche zur vorhandenen Doku" (what the
  document says, what applies, and where).

### Step 7 — Kontext

Target `docs/03-context.md`: `# Kontext`, a Mermaid diagram (`flowchart LR`) with the system in
the middle and its neighbours around it, arrows in the direction the data flows; below it a
table `| Nachbar | Art | Richtung | Beziehung | Stelle im Code | Konfidenz |`.

- Neighbours are everything the system works with outside itself: files it reads or writes,
  databases, services it calls or that call it, imports and exports, and groups of persons as far
  as roles or login in the code show them. Art: Datei, Datenbank, Dienst, Import, Export,
  Personengruppe. Richtung: liefert (to the system), empfängt (from the system), beides; name in
  the draft the place in the code that reads or writes. Where the code does not show the direction
  clearly (who calls whom, who reads and who writes), write "Richtung unklar" in the draft and ask
  in the round.
  Stelle im Code: the file and, where it helps, the function.
- A neighbour that only a document names and that the code does not show is not drawn: list it
  in the draft under "Im Code nicht gefunden" with its document, and take it in only if the
  person confirms it still exists; it is then `unverified`, like a neighbour the person adds.

### Step 8 — Bausteine

Target: one file per building block, `docs/05-building-blocks/<name>.md` (the name in lower case
with hyphens), after STANDARD 3.6: front matter `title` and `path` (the paths in the code), then
`# <title>` and the paragraphs **Verantwortung.** (one or two sentences), **Schnittstellen.**
(to other building blocks and to the neighbours of the context, by their names there) and, where
it helps, **Innen.**; each paragraph ends with its confidence.

- Only the top level: what is built and delivered on its own (services, applications, modules
  of the build), with their dependencies; for a large system roughly 5 to 15 blocks. If the
  whole system is delivered as one unit (one package, one application), the top level is its
  main parts (modules, packages, layers), not the unit itself: a single block says nothing. A shared
  library that is embedded in other blocks is described in those blocks, not as a block of its
  own, unless the person wants it separately. Deeper levels come later.
- `path` is always a YAML list, also for a single path.
- Code that fits no block is listed in the draft under "Ohne Baustein" and asked about; never
  assign it silently.

### Step 9 — Glossar

Target `docs/12-glossary.md`: `# Glossar`, one sentence on what it holds, then a table
`| Begriff | Bedeutung |`, sorted alphabetically.

- Candidates are the domain terms that recur: a term counts only if it occurs in several places,
  or both in the code (classes, tables, fields) and in texts of the user interface or the reviewed
  documents. Purely technical terms without a meaning in the domain (frameworks, helpers,
  derived names) are left out. Propose at most 30, the most frequent first, each with a meaning
  and where it occurs; say roughly how many further candidates there are.
- Show different names for the same thing (old and new names, code and user interface, German
  and English) together; the person decides the valid term. The others stand in the meaning as
  "Auch: …".
- A name the person already corrected in the vision, the constraints or the context is taken
  over in that form, not in the form of the code or an old document.
- A meaning the person cannot confirm is written as `UNKNOWN — offene Frage: …` and collected.

### Step 10 — Qualitätsanforderungen

Target: one requirement per scenario, `docs/01-goals/requirements/REQ-NNNN.md` with the next free
ID, after STANDARD 3.4: `statement` (one EARS pattern, in `statement_language` of the profile),
`obligation` (MUST unless the person says otherwise), `status: proposed`, `category: quality`,
`source` empty, `confidence: unverified`, `rationale` in the project language (why it matters).
Where the person has a proof (such as a measurement from operation), instead `status:
implemented` with `evidence` (where the proof lies) and `verification` (how it was checked).
Body: `## REQ-NNNN — <short title>` and one to three sentences of context. Chapter 10 is
generated from these by render.

- Scenarios on response times, data volumes, availability and security, from code,
  configuration (time limits, pool sizes, schedules, login) and the reviewed documents. Propose
  at most 10, the most important first.
- Each scenario is checkable: trigger, expected response and a number or limit. What has no
  number stays an open question in the requirement (`UNKNOWN — offene Frage: …` in its body) and
  is collected; it does not go into the vision.
- Values from the configuration (time limits, schedules, retention periods, pool sizes) are not
  drafted as scenarios: list them below the scenarios under "Technische Einstellungen". A time
  limit of 30 seconds does not mean "answers within 30 seconds". Only the person decides that a
  setting is a requirement; then it becomes a scenario.
- When the person decides that a quality deliberately has no target (the responsibility lies
  outside the system, there is no agreed target, nothing is measured), write neither a
  requirement nor an open question for it. Write the decision with its reason as one sentence in
  the section `## Qualitätsziele` of `docs/01-goals/vision.md`, in place of an open question on
  that quality there if there is one. Only such decisions go into the vision, never open questions
  of this step (e.g. "Für die Verfügbarkeit gibt es bewusst keinen Zielwert: Betrieb
  auf einem Rechner, kein vereinbartes Ziel.").
- This is the last outline step: after it, the outline is complete (step 3).

## Step 11 — Collected questions

Questions that stay open in an outline step (steps 5–10) or in the work on an epic (steps
12–16) are collected in the map under `questions`, each with its text, the group that can answer
it and the step it arose from (the outline key, or the epic's ID), so that
conversations with specialists can be short and prepared. A collected question also stays in the
document of its step as `UNKNOWN — offene Frage: …` until it is answered.

- **List for a group.** When the person asks for the questions of a group, show them as a
  numbered list with the step each comes from, ready to take into a conversation. This changes
  nothing. Then ask whether answers to some of them are already there; if so, go on as below.
- **Answers.** When the person brings answers, work each answer into the document of its step in
  place of its open question (confirm the new wording with the person first, as in steps 5–10),
  remove the question from `questions`, run render and check, and set `last_step` (e.g. "2
  Antworten des Betriebs eingearbeitet").
- Groups are roles, never names.

## Step 12 — Epics vorschlagen

Epics are the themes of the system in the language of its domain, after STANDARD 3.2. Proceed as
in steps 5–10 (draft first, one round, confirm, then write), with these points:

1. **Existing epics.** If `docs/01-goals/epics/` already holds epics, show them in short and ask
   whether to keep, complete or replace them; change them only if the person agrees. Kept epics
   that are not yet in the map are added to `epics` with `state: proposed`; run render and check,
   set `last_step`, then go on with step 13.
2. **Derive.** Draft at most 15 epics from the building blocks, the user interface (menus,
   navigation, pages, dialogs), the interfaces of the context and the glossary. Each with a name
   (in the domain's words), its purpose in one sentence, the role of the context that achieves
   something with it, and what it is derived from. An epic is a theme a role of the context
   achieves something with, a role of operations too (deploying, scaling, backing up the
   platform); where it coincides with a technical building block, that is fine. List below what
   fits no epic, and there in particular technical parts no role achieves anything with (a shared
   library, base classes all modules include), each with its building block; if it has no
   building block yet, say so and offer to describe it as one, as in step 8 (only with the
   person's agreement); where such a part is technical debt, offer to record it (see **Technical
   debt is a finding too**).
3. **Round.** Ask in one round whether to rename, merge, split, drop or add epics; nothing is
   created before the person confirms.
4. **Write.** One file per confirmed epic, `docs/01-goals/epics/E-<NAME>.md` (the ID in capitals,
   from the name): front matter `id` and `title` only; body: what the theme covers and why, in the
   project language. Add each to `epics` in the map with `group` empty and `state: proposed`.
   Run render and check, set `last_step`, and propose step 13 for the first epic.

## Step 13 — Epic bestätigen

The epic is confirmed by the group that knows it.

1. Propose the group for the epic as a role (Fachbereich, Werkstattleitung, Betrieb, …); the
   person may change it, or name their own role if they confirm it themselves.
2. Only if the person asks for it, give a short brief for the conversation with that group: name,
   purpose, what it is derived from, open points.
3. Take over what the group (or the person) confirms or corrects into the epic file. Write the
   group into the epic's body as a line `**Gruppe:** <role>` and into the map (`group`), and set
   the epic's `state` to `confirmed`. Run render and check, set `last_step`, and propose the next
   epic that is still `proposed`, if any.

Several epics may be confirmed in one session; ask per epic.

## Fields of discovery on epics and stories

discovery marks what it describes, in fields it declares as a spoke (`.spine/spokes/discovery.yaml`):

- `discovery: observed | confirmed` on a story: `observed` as long as it is only derived from the
  system, `confirmed` once the group of its epic has confirmed it.
- `derived_from: [<path>, …]` on a story: the places in the code it was derived from, always a
  list; a story the group added has none.
- `discovery: drilled` on a story once its acceptance criteria and requirements are written
  (step 17); it was `confirmed` before.
- `discovery: accepted` on a drilled story once the group of its epic has confirmed its criteria
  and requirements (step 18).
- `assessment: proven | questioned` on an epic or a story (bewährt, hinterfragt), with its reason
  in the body as a line `**Einschätzung:** <bewährt|hinterfragt> — <Begründung>`.

A described story keeps `status: open` and has no acceptance criteria and `requirements: []`;
that it exists in the system is what the field `discovery` says. It is proven only later, in the
deep drilling.

## Step 14 — Stories beschreiben

For one `confirmed` epic. Proceed as in steps 5–10 (draft first, one round, confirm, then write):

1. **Existing stories.** If stories already name this epic, show them in short and ask whether to
   keep, complete or replace them; change them only if the person agrees. If they keep them, the
   step is done as it is: set the epic's `state` to `described` and propose step 15.
2. **Derive.** From the screens, dialogs, endpoints, commands and jobs that belong to the epic,
   draft its stories; go through every entry of its navigation and menus, and the functions
   that span the epic (log in and out, session timeout, printing, settings): each a title and the intent as „Als <Rolle> möchte ich <…>, damit <…>“,
   with the places in the code it comes from. Roles are the groups of the context. No acceptance
   criteria. Where code and documents do not tell the purpose, do not invent it: write the
   „damit …“ as `UNKNOWN — offene Frage: wozu?` and collect the question (step 11).
   Compare the places with the `derived_from` of the stories of other epics: where a drafted
   story covers what a story of another epic already describes (log-in, entry pages, shared
   dialogs), name that story in the draft and ask whether it belongs here as well; do not write
   it twice silently.
3. **Round, confirm, write.** After the person confirms the draft, write one file per story,
   `docs/01-goals/stories/US-NNNN.md` with the next free ID (see **IDs**), after STANDARD 3.3: `id`, `title`,
   `epic`, `requirements: []`, `status: open`, `discovery: observed`, `derived_from`; body: the
   sentence. Set the epic's `state` to `described`, run render and check, set `last_step`, and
   propose step 15.

## Step 15 — Stories bestätigen

The group of the epic confirms, corrects or adds stories.

1. Only if the person asks for it, give a brief for the conversation: the stories of the epic with
   title, intent and open questions.
2. Take over what the group says: confirmed or corrected stories get `discovery: confirmed`
   (with the correction); stories the group adds are written with `discovery: confirmed` and no
   `derived_from`. A story the group does not confirm stays `observed`; nothing is deleted.
3. Run render and check, set `last_step`, and propose step 16.

## Step 16 — Einschätzen

For a `described` epic and each of its stories, the person decides „bewährt“ (`proven`) or
„hinterfragt“ (`questioned`), each with a short reason. If the person wants to assess an epic whose
stories are not described yet, explain the order (stories first, so that the epic's assessment
rests on them) and propose step 14 for it; assess nothing ahead of it.

1. Propose `questioned` with its reason where code or documents give a hint: code that is never
   called, contradictions, workarounds, features nobody uses. Otherwise propose nothing; the
   person decides.
2. Write `assessment` and the line `**Einschätzung:** …` into each assessed epic and story. An
   assessment changes nothing else: no code, no behaviour, no other field. Where something is
   „hinterfragt“ for a technical reason, offer to record it as technical debt (see **Technical
   debt is a finding too**).
3. When the epic and all its stories are assessed, set the epic's `state` to `assessed`. Run render
   and check, set `last_step`, and propose the next step.

## Step 17 — Tiefenbohrung

One narrow drilling: one `confirmed` story of an `assessed` (or already `drilled`) epic, described
down to acceptance criteria and requirements, with the existing tests mapped and the gaps named.
Code and tests are read, never changed.

1. **Choose.** Propose one story and say why, in this order: a story assessed „hinterfragt“
   first, then one the occasion concerns most (e.g. what is to be replaced, or what the buyer
   asks about), then one with open questions. The person may choose another `confirmed` story.
   Drill exactly one story per session.
2. **Derive.** From the tests, the code and the user interface of the story's places
   (`derived_from`), draft in one message:
   - **Acceptance criteria** (STANDARD 3.3): one observable result per criterion, in the words of
     the specialists, each with the places it comes from. What code and tests do not settle is
     the criterion's text as `UNKNOWN — offene Frage: …` and is collected (step 11). Where code,
     tests and documents contradict each other, show it; do not resolve it silently.
   - **Requirements** (STANDARD 3.4), only where a criterion needs a rule, a number or a limit it
     does not state; a requirement that would only restate the criterion is not written. Each
     with its reason from documents, comments or the Git history, or explicitly „ohne bekannten
     Grund“; such a reason is a question, collected for the group of the epic.
   - **Tests**: for each criterion and requirement, the existing tests that check it, with
     their path; mark a test that checks only parts, not the behaviour from outside.
   - **Gaps**: criteria without a test, criteria checked only by tests of parts („kein Test von
     außen“), requirements without a known reason.

   Ask in one round, as in steps 5–10, whether the draft is right; nothing is written before the
   person confirms.
3. **Write.**
   - Requirements: `docs/01-goals/requirements/REQ-NNNN.md` with the next free ID (see **IDs**),
     after STANDARD 3.4:
     - `statement` in the language of `statement_language` in `.spine/PROFILE.md` (English if
       `en`), exactly one EARS pattern with its keyword as the standard writes it (`WHEN …, the
       <system> shall …`, `WHILE …`, `IF …, THEN …`, `WHERE …`, or `The <system> shall …`), and
       exactly one rule: two rules are two requirements. No word of obligation in the statement
       („muss“, „MUSS“, „must“); that is the field `obligation` (MUST unless the person says
       otherwise).
     - `status: proposed`, `confidence: unverified`, `source` empty, no `category` (that marks
       only quality requirements, step 10).
     - `rationale`: why the rule exists, from documents, comments, the Git history or the
       person, in the project language; where it stands in the code is no reason. Without a
       known reason: „Ohne bekannten Grund.“, and the question is collected.
     - Body: the heading `## REQ-NNNN — <title>`, then one to three sentences with the places
       in the code it was derived from.
   - The story: below its sentence the section `## Akzeptanzkriterien` as a table with the
     columns Kriterium, Text, Verfeinert durch (render adds the rest), IDs `AC-1`, `AC-2`, …;
     its `requirements` lists the new requirements; then `## Vorhandene Tests` as a table
     (Kriterium oder Requirement, Test, Art: „von außen“ or „nur Teile“) and `## Lücken` as a
     list. Set `discovery: drilled`; the `status` stays as it is.
   - The map: the epic's `state` is `drilled`; the collected questions with step = the epic's ID.
   Run render and check, read the story again after render, set `last_step`, and propose step 18
   for this story: its group confirms the drilling.

## Step 18 — Bohrung bestätigen

For one story with `discovery: drilled`, or for all drilled stories of an epic at once when the
person brings written answers (see **Written answers for a whole epic** below). The group of its
epic says what applies; code and tests only say what happens. Its confirmation is recorded as a proof by hand. The `status` of the story
and of its requirements does not change in this step.

1. Only if the person asks for it, give a brief for the conversation with the group of the epic:
   the acceptance criteria, the requirements each with its reason or „ohne bekannten Grund“, the
   gaps, and the open questions of the epic.
2. Take over what the group confirms or corrects:
   - A corrected criterion gets a new ID (the next number after the highest in the table); the row
     of the old one is removed, and the rows in `## Vorhandene Tests` and `## Lücken` that named it
     name the new ID.
   - A corrected requirement is a new requirement with the next free ID and `supersedes` the old
     one; the old one gets `status: superseded` and `superseded_by` the new one.
   - A reason the group gives replaces „Ohne bekannten Grund.“ in the `rationale`; its collected
     question is removed from the map, and the requirement leaves the gaps of the story that
     name it as without a known reason.
   - What the group leaves open stays as it is: an `UNKNOWN` criterion, a requirement without a
     reason, a collected question; if the group names who can settle it, that role becomes the
     question's `group`. Then the drilling is not confirmed yet: say what is still open,
     keep `discovery: drilled`, and write only what was confirmed or corrected.
3. Each requirement the group confirmed (or corrected) gets the proof by hand (STANDARD 3.4):
   - `evidence`: the places in the code where the rule stands (existing paths, as listed in its
     body).
   - `verification`: who confirmed it as a role, and when: e.g. „Bestätigt von der
     Werkstattleitung am 2026-10-15: die Regel gilt und hat sich im Betrieb bewährt.“
   - `confidence: verified`, unless the project has test results (`req-results.json`, JUnit
     reports); then the checker derives `confidence`, and the field is left as it is.
   - `status` stays as it is. The fields stand in the order of STANDARD 3.4: `confidence`,
     `evidence`, `verification` before `rationale`.
4. When the group has confirmed all criteria and requirements of the story (with corrections),
   set `discovery: accepted` on the story; `status` stays as it is. The epic's `state` in the map
   stays `drilled`. Run render and check, read the story again after render, set `last_step`, and
   propose step 19 for this story.

**Written answers for a whole epic.** When the person brings the group's answers in writing for
an epic instead of a conversation per story, take all drilled stories of that epic in one round:

1. **Map before writing.** Read the drilled stories of the epic, their requirements and the
   collected questions with step = the epic's ID. Map each answer to what it answers: a collected
   question, a criterion (story and `AC-n`) or a requirement (`REQ-NNNN`); an answer that confirms
   a whole story maps to all its criteria and requirements. Show the mapping in one message as a
   table: the answer in a few words, story, criterion, requirement or question, and its effect
   (bestätigt, korrigiert, Grund, bleibt offen). Then, per story, whether it will be `accepted`.
2. **What cannot be mapped is named.** An answer you cannot tie to one question, criterion or
   requirement of the epic: quote it in the same message, say that you cannot place it, and ask
   where it belongs. Never guess, and never write it anywhere before the person has placed it.
3. **Write after the agreement**, for each story as items 2–3 say; `discovery: accepted` on each
   story whose criteria and requirements are all confirmed (with corrections), the others stay
   `drilled`. Remove each answered question from the map. An answer to a question of an outline
   step goes into the document of its step as step 11 says.
4. **Once at the end**, not per story: run render and check (the check must report OK), read the
   changed stories again after render, set `last_step` (e.g. "Antworten der Serviceannahme zu
   E-TERMINE eingearbeitet: 2 Stories abgenommen, 1 bleibt gebohrt"), and say per story still
   `drilled` what is open. Then propose step 19 for the first accepted story.

## Nachziehen

On request („Zieh den Bestand nach“), or proposed in step 3. For drilled stories whose
confirmation was recorded outside discovery, in their text instead of by step 18: markings such
as „geklärt im Review“ or „bestätigt am …“, or a section of review notes. Until it is brought up
to date, such a story stays `drilled`, discovery never proposes its handover, and the map still
holds questions the story calls answered.

1. **Read.** Run `progress`. Read every story with `discovery: drilled` (of all epics, or of the
   epic the person names) and its requirements. For each criterion and requirement decide:
   - **bestätigt**, if the text explicitly says so for it, by its ID or for the whole story
     („AC-1 bis AC-3 geklärt“, „Story im Review bestätigt“); note the group (a role) and the date
     where they stand;
   - **offen**, in every other case: no marking, a marking that says it is still open, an
     `UNKNOWN` criterion, or a marking you cannot tie to an ID. When in doubt, offen.
   Note also a reason the text gives for a requirement („weil …“), and the collected questions
   of the map that a story marks as answered or clarified.
2. **Show before writing**, in one message: a table with one row per story (story, bestätigt,
   offen with the reason, `accepted` ja/nein), then the requirements whose reason is taken over,
   then the questions that leave the map. Ask once for the whole list; the person may correct
   single rows.
3. **Write after the agreement**, per story as step 18 items 2–3 say: the reasons, the proof by
   hand (`verification` from the marking, e.g. „Bestätigt von der Serviceannahme am 2026-10-12
   (Review).“; without a date in the marking, the date the person names, else today with
   „nachgezogen“), `confidence`; `discovery: accepted` on each story whose criteria and
   requirements are all bestätigt, the others stay `drilled`. The markings in the text stay as
   they are. Remove each question the stories call answered from the map. `status` and the
   epic's `state` stay as they are.
4. **Once at the end**, not per story: run render and check (the check must report OK), set
   `last_step` (e.g. "Bestand nachgezogen: 7 Stories abgenommen, 3 bleiben gebohrt"), and say per
   story still `drilled` what is open.
5. **Then** offer **Altlasten übernehmen** if the stories note technical debt in their text;
   otherwise propose step 19 for the first accepted story.

## Altlasten übernehmen

On request; offered after **Nachziehen** and in step 21 when stories note technical debt in their
text (a section such as „Offene Fragen & technische Schulden“, items marked „Altlast“,
„technische Schuld“ or „Fehler“). spine keeps technical debt in one place, `docs/11-risks/`.

1. **Collect.** Read the stories (all, or those of the epic the person names) and list each
   technical debt their text notes. Not the rows of `## Lücken`: a criterion without a test is a
   gap, not a debt. Per entry propose a title, a severity (see **Severity**), the kind — **Fehler**
   (the system behaves wrongly today, e.g. a value fixed wrongly in the code) or **Altlast** (it
   works but costs, e.g. duplicated logic) — and the stories it comes from; a debt several stories
   name is one entry. Where `docs/11-risks/` already has a debt on it, propose no new one but the
   reference to the existing debt.
2. **Show the list** as a table in one message and ask once; the person may reject or correct
   single rows.
3. **Write after the agreement.** Each agreed entry becomes `docs/11-risks/TD-NNNN.md` as
   **Technical debt is a finding too** says, with the line `**Art:** Fehler` or
   `**Art:** Altlast` at the start of its body and the stories it comes from. In each story, the
   text of the entry is replaced, in its place, by a reference:
   `Altlast: siehe [TD-NNNN](../../11-risks/TD-NNNN.md) — <title>` (`Fehler: …` for a Fehler); an
   entry that refers to an existing debt gets the same reference to that one. A rejected entry
   stays in the story exactly as it was.
4. Run render and check (the check must report OK) and set `last_step`.

## Step 19 — Übergabe

For one story with `discovery: accepted` and `status: open`. discovery prepares the handover to
implementation and writes nothing: no code, no test, no status. The map stays as it is.

1. Propose the handover in one message, from the story's tables:
   - **Tests to connect:** each test in `## Vorhandene Tests` that needs the ID of its criterion or
     requirement in its name (`US-NNNN AC-n: …`, `REQ-NNNN: …`), with its path.
   - **Tests to write:** each criterion and requirement in `## Lücken` that needs a new test; for
     one checked only by tests of parts, a test from outside.
2. **Release.** Building needs the release of the story; discovery does not give it. Name the call
   for the person: `/spine-spec-require release US-NNNN` (sets the story and its requirements to
   `planned`).
3. **Calls for implementation**, prepared, after the release, not carried out by discovery:
   - `/spine-build-connect` to give the listed existing tests the ID in their name;
   - `/spine-build-code US-NNNN` to write the missing tests (and what they find missing).
4. Then propose the next drilling (step 17) or the next epic still to be described.

## The tool

discovery brings a tool that computes from the map and the files; it only reads. Run it from the
root of the project:

```
python3 .spine/discovery/discovery.py progress    # what is reached and what is missing (JSON)
python3 .spine/discovery/discovery.py assign      # the code by the path patterns of the epics (JSON)
python3 .spine/discovery/discovery.py close       # what the closing carries into docs/ (JSON)
```

Take numbers of stories, epics and files from it, never from counting yourself or from the
course of the session. Show its result in the project language, never as JSON.

**Unreadable files.** If a result has entries under `unreadable` (a story, epic or building
block whose front matter cannot be read), name each file with its error in plain words, say that
the numbers count the rest, and propose to repair it before going on with the step: show the
change (e.g. the missing closing `---`) and make it only if the person agrees, changing nothing
else in the file; then run render and check and the tool again. Without agreement, go on and say
that the file is not counted.

## Fortschritt

On request, at any point of the session. Run `progress` and show, in this order:

1. **Reached**, over everything: outline steps done (`n von 8`), epics per state (angelegt,
   bestätigt, beschrieben, eingeschätzt, angebohrt), stories per state (beobachtet, bestätigt,
   gebohrt, abgenommen) and the assessments of epics and of stories (bewährt, hinterfragt). If
   the result has `code`: files assigned to an epic, recorded as without epic, still open.
2. **Per epic**, as one table: ID and title, state, group, its stories per state, its open
   questions.
3. **Missing:** the outline steps not done, epics not yet assessed, open questions per group.
4. **Mismatches** (`mismatches`): each one in a sentence, e.g. an epic file the map does not
   name. Do not repair them here; say which step would.
5. **Unreadable files** (`unreadable`), as **The tool** says.

Showing the progress changes nothing: the map stays byte for byte as it was, nothing is written.
Then go on with the step the person was in, or propose the next step (step 3).

## Step 20 — Code zuordnen

On request. Assigns the code to the epics by path patterns, so that code without epic and
epics without code become visible.

1. **Propose patterns.** Per epic in the map, propose path patterns relative to the root
   (`src/termine/**`, `src/werkstatt/rabatt.py`; `*` within a folder, `**` across folders, a
   folder with `/` for everything below it), derived from the `derived_from` of its stories and
   from the building blocks; name the source of each. An epic without any trace in the code gets
   none. Never a pattern under `docs/`, `discovery/`, `.spine/`, `.agents/` or an excluded path.
   Show all epics in one message and ask in one round to confirm or correct.
2. **Write and compute.** Write the confirmed patterns as `code` into the epic entries of the map
   (REQ-0013), then run `assign`. Show: per epic the number of files it finds and patterns that
   find nothing, the epics without code, files in several epics, and the code without epic
   grouped by folder with the number of files (`open`), never file by file.
3. **Code without epic.** Ask in one round, per folder: does it belong to an epic (then extend
   that epic's `code`), or is it without epic, and why (Build, Ablagerung, Grundgerüst, …)?
   Record code without epic as an entry of `unassigned` with `path` and `reason` in the person's
   words (REQ-0014); what the person leaves open stays open. Run `assign` again and show the
   result in short.

Only the map changes; code, tests and `docs/` stay as they are. Set `last_step`.

## Step 21 — Abschluss

On request. Ends discovery: what only the map knows goes into `docs/`, the questioned parts are
handed over, and the map is removed, so that only `docs/` applies.

1. **Show, before writing.** Run `close` and show in one message, in the project language:
   - epics without described stories (`unexplored_epics`), with their group;
   - code without epic (`code_without_epic`): recorded code with its reason, open code by
     folder, each with the building block it will go to (`block`, or the block „Ohne Epic“);
   - collected questions not yet in a document (`in_documents` empty), and those that are;
   - the occasion, as the sentence that goes into the vision;
   - the questioned epics and stories (`questioned`) with their reason.
   Where recorded code is an Ablagerung (a deposit nobody uses), offer to record it as technical
   debt (see **Technical debt is a finding too**). Where stories note technical debt in their
   text, offer **Altlasten übernehmen** first. Ask in one round to confirm or correct.
2. **Transfer**, after confirmation:
   - **Epic without stories:** in its file, a line
     `UNKNOWN — offene Frage: Die Stories dieses Epics sind noch nicht beschrieben. (Gruppe: <group>)`.
   - **Code without epic:** in the building block `block`, under a heading `## Code ohne Epic`,
     one list item per entry: recorded code as ``- `<path>` — <reason>``, open code as
     ``- UNKNOWN — offene Frage: Wozu dient `<path>`? Bisher keinem Epic zugeordnet.``. Code
     without block goes the same way into `docs/05-building-blocks/ohne-epic.md`, front matter
     `title: Ohne Epic` and `path` listing exactly these paths (REQ-0015), and one sentence that
     the block holds the code discovery assigned to no epic.
   - **Collected questions:** each stands afterwards as an open question in its document, with
     ` (Gruppe: <group>)` at the end of its line. A question in no document goes into the
     document of its step (`vision` → `docs/01-goals/vision.md`, `constraints` →
     `docs/02-constraints.md`, `context` → `docs/03-context.md`, `building-blocks` → the block,
     `glossary` → `docs/12-glossary.md`, `quality-requirements` → the requirement, an epic's ID
     → the epic file).
   - **Occasion:** in `docs/01-goals/vision.md` a section `## Anlass` with the sentence of the
     person (`occasion.words`).
   - Technical debt only where the person agreed. Run render and check; the check must report OK.
3. **Hand over the questioned**, writing nothing: list the questioned epics and stories with
   their reason; their assessment stays in their files. For each questioned story name the call
   for the decision of further development, `/spine-spec-require US-NNNN`; discovery decides
   nothing.
4. **Remove the map**, only after the transfer and only if the person explicitly agrees (ask;
   silence or ending the session is no agreement): remove the folder `discovery/`. `docs/`,
   code and tests stay, and so do the fields of discovery on epics and stories. Run render and
   check (OK), and tell the person to review and commit; discovery does not commit. Without
   agreement the map stays, and a later session can remove it.

## Rules for every change of the map

- Whenever the session changes the map, set `last_step` to today and a short description of
  what changed. A session that changes nothing leaves the map byte for byte as it was.
- Keep the field names and the order of `outline_done` exactly as above. `documents` and
  `excluded` exist only once the existing documentation has been reviewed:

  ```yaml
  documents:
    - path: docs/betrieb.md
      topic: Betrieb im Büro der Werkstatt
      currency: outdated     # current | partly-outdated | outdated | unclear
  excluded: [docs/alt-entwurf/]
  ```
- `epics` entries look like this:

  ```yaml
  epics:
    - id: E-TERMINE
      group: Werkstattleitung    # a role; empty until the epic is confirmed
      state: confirmed           # proposed | confirmed | described | assessed | drilled
      code: [src/werkstatt/termine.py, "tests/**/test_termine*.py"]   # only after step 20
  ```
- `unassigned` exists only once code was recorded as without epic (step 20):

  ```yaml
  unassigned:
    - path: Dockerfile
      reason: Build
  ```
- `questions` exists only once a question has been collected; an answered question is removed:

  ```yaml
  questions:
    - text: Wie oft am Tag holt der Teilehandel die Bestellungen ab?
      group: Betrieb
      step: context            # the outline key of the step it arose from; for steps 12–16 the epic's ID
  ```
- Never mark a step as done that was not done in a session with the person.
