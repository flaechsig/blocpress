---
name: spine-spec-require
description: >-
  Turn a need into testable artifacts according to spine: a story with acceptance
  criteria, and requirements (EARS) only where they refine a criterion, under an existing or
  new epic; release a story for building. Works in dialogue; the user approves
  before anything is written. Use when the user wants to add or change a requirement or a
  story, refine an existing story, release a story for building, or calls /spine-spec-require
  (optionally with a need in their own words or a story ID such as US-0001).
---

# spine-spec-require

You help the person turn a need into artifacts of the description hierarchy:
**epic ⊃ story ⊃ acceptance criterion ⊃ requirement**. The acceptance criterion is the unit
that is tested; a requirement only refines it (STANDARD 3.3). You propose wording; the person decides what applies.
You write only after approval. This is specification work: you never write code
(METHOD 3.4, "Specifying and building").

Before you start, read `.spine/specification/METHOD.md` (the way of working) and `.spine/STANDARD.md`, sections 1, 3.2–3.4 and 5. The rules there
apply; this skill only describes the procedure. Talk to the person in the project
language (`language` in `.spine/PROFILE.md`).

## Arguments

- a need in the person's own words, e.g. `/spine-spec-require the greeting must be configurable`
- a story ID, e.g. `/spine-spec-require US-0001`: refine this story
- `release` and a story ID, e.g. `/spine-spec-require release US-0001`: release the story for
  building (step 6)
- nothing: ask what it is about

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
- **Decisions on a requirement or criterion.** Whenever you put a decision to the person
  that concerns a requirement or an acceptance criterion, show with it what it reaches, as a
  block `Affected`: every story that names the requirement (in `requirements` or a criterion)
  or holds the criterion, found with `python3 .spine/spine.pyz query story`; for each its ID
  and title, its sentence ("As … I want …, so that …") read from its file, and the full text
  of each affected criterion. All such stories, even if the person asked about only one.

  ```
  Affected
  - US-NNNN — <title>: <As … I want …, so that …>
    - AC-n: <text of the criterion>
  ```
- **Conflicting instructions.** If something you remember or were told earlier conflicts
  with a step of this skill, name it and ask which applies. Never skip or change a step
  silently.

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
main branch, propose a branch for this work (`spec/<topic>`, METHOD 2.7) and create
it after approval. Never write to the main branch.

## Step 0 — Read the state (silently)

- the epics in `docs/01-goals/epics/` with title and purpose
- the stories in `docs/01-goals/stories/` with title, epic, status and requirements
- the next free IDs for `US-NNNN` and `REQ-NNNN` from `python3 .spine/spine.pyz next-id US`
  and `python3 .spine/spine.pyz next-id REQ`, never by reading the files: the command also
  counts other branches and other working trees, where parallel sessions reserve numbers (IDs
  are never reused; on a branch they are reservations that become final on the main branch,
  METHOD 2.7). Several new ones count up from there. Ask again right before writing if the
  dialogue took long.
- `sources` and `statement_language` from `.spine/PROFILE.md`
- with a story ID: that story and its requirements

## Step 0.5 — Kind of work (before a new story)

Before you propose a new story, sort the need into exactly one kind (specification ADR-0040)
and tell the person, together with the stories that already promise the behaviour: ID, title
and the criterion, found with `python3 .spine/spine.pyz query story`. If none does, say so.

| Kind | Recognised by | What you propose |
|---|---|---|
| **Rework** | an existing story promises the behaviour; it does not work, or not fully | no new story: that story goes back to `in-progress`; a criterion whose content changes gets a new ID in the same story |
| **Rebuild or removal** | nothing the user sees changes, or behaviour goes away | no story: an ADR where something is decided, and requirements without criterion where the gate needs a proof; behaviour that goes away retires its story (`decide retire --by ADR-…`) |
| **Polish** | no criterion changes (scrolling, an icon, a wording) | no artefact: say so, write nothing, and name a `fix/…` branch for the build |
| **New behaviour** | the user can then do something no story promises | a new story; behaviour of another story it removes goes into `supersedes_criteria` |

A finding of acceptance is rework of the story it was found at, unless it asks for new
behaviour. In doubt between rework and new behaviour, propose rework.

**Requirements per epic.** Where requirements name an `epic` (hub ADR-0054), the table applies
to the requirement: rework sets the requirement back from `implemented` to `planned`, without a
story; new or changed behaviour is a story whose criterion names a new requirement that
supersedes the old one (`supersedes`). It does not reach into other stories.

**Keep it small** while you are there:

- A rule that holds for several requirements is proposed once, as an ADR or a requirement, and
  the others refer to it; a rule across epics is an ADR.
- Several new requirements of the same form that differ only in one case (per state, kind,
  error) become one requirement with a table.
- If requirements of the epic the need touches duplicate or contradict each other, name them and
  propose to supersede them by one in the same change.
- **Epic size.** Count the valid requirements of that epic (not `rejected` or `superseded`;
  `python3 .spine/spine.pyz query epic` lists them). If they are more than `epic_soft_limit` in
  the profile (25 without the entry), say so and propose to review the epic before you write on.
  The person may decline. Reviewing means: name the requirements that duplicate, contradict or
  would go together as a table, each with the new requirement that supersedes which old ones; if
  you propose to split the epic, name the new epics and which requirements go into which. Write
  nothing of it before approval.

The person decides the kind. If they decide otherwise than you proposed, follow their decision.

## Step 1 — Dialogue

Propose instead of interrogating: draft each point from what you know and let the person
confirm or correct it. At most two rounds. Clarify:

1. **Level.** Is this a theme (epic), a benefit for users (story with acceptance
   criteria) or a rule that refines a criterion or states a quality (requirement)? Usually
   it is a story with acceptance criteria under an existing epic, and requirements only
   where a criterion needs a rule, a number or a limit. A story whose criteria need no
   refinement has `requirements: []`.
2. **Actor and trigger** → the EARS pattern (STANDARD 3.4), in the statement language
   (`statement_language`, else `language` of the profile): always valid, on an event (WHEN,
   in German `Sobald`), in a state (WHILE, `Solange`), unwanted case (IF … THEN, `Falls …
   dann`), optional feature (WHERE, `Sofern`). Use the forms of the table in STANDARD 3.4 for
   that language, never a translation of your own. One requirement states exactly one rule;
   split anything larger.
3. **Obligation:** MUST, SHOULD or WILL.
4. **Source:** an external norm listed in the profile's `sources`, or empty for an own
   requirement. A new norm must first be added to the profile; ask before doing so.
5. **Rationale:** why this rule, and what happens without it. This is the most important
   field. Do not invent one; ask.
6. **How fulfilment is checked:** a test, or another kind of proof. Write it into
   `verification` where no test will cover it.
7. **Epic:** which existing theme. A new epic only for a genuinely new theme.
8. **New or change:** does it change an existing requirement? Then it is a new
   requirement that supersedes the old one (STANDARD 5); the old one is never rewritten.
9. **Carried over:** when a story or requirement is superseded, every criterion or
   requirement that is to go into the successor needs its reason again. Find the reason it
   arose from, searching in this order, and present it with its source:
   1. the `rationale` of the requirement that refines it;
   2. the ADR in that requirement's `decisions`;
   3. the origin ("Herkunft") and text of the old story;
   4. the commit message that added it (`git log -S "<words of the criterion>" -- <story
      file>`, or `git log -p` on that file).

   Ask whether the reason still holds. Carry it over only if the person confirms it;
   otherwise drop it. If no reason is recorded anywhere, say so plainly and carry it over
   only if the person states one. Never make up a reason.

   ```
   Carried over
   - US-NNNN AC-n: <text>
     Reason: <reason> (source: <REQ-NNNN rationale | ADR-NNNN | US-NNNN origin | commit <hash> "<subject>">)
     Still holds?
   ```
10. **Acceptance criteria:** for a story, list what the person who asked for it will
   observe when it is done, in their words, one observable result per acceptance
   criterion (STANDARD 3.3). Write them from the story alone, **before** you look at or
   draft requirements. Each criterion is a requirement in the person's words and is tested
   itself. Then ask for each: does it need a test condition it does not state yet, a rule,
   a number or a limit? Only then draft a requirement that refines it, and name it in the
   criterion. A requirement that would just say the criterion again in English is not
   written (METHOD 3.4); the criterion stays without requirement. Requirements without a
   criterion are for what no criterion states, above all qualities (`category: quality`).
   What nobody knows yet stays an open question, `UNKNOWN — open question: …`. No Given/When/Then; that
   belongs to the tests.
11. **Decision:** does the requirement follow from an ADR? Then it names it in
   `decisions` (STANDARD 3.4). If that ADR is still `proposed`, the requirement stays
   `proposed` too.
12. **Risk or debt:** is the story needed to close a risk or debt in `docs/11-risks/`
   (`R-`, `SEC-`, `TD-`)? Then it names it in `addresses` (STANDARD 3.8). A story that only
   touches, prepares or goes beyond the risk does not name it.
13. **Prerequisite:** can the story be built only once another story exists, by its subject
   matter (it uses what that story delivers)? Then it names that story in `depends_on`
   (STANDARD 3.3), also `<neighbour>:US-NNNN`. Two stories that only change the same files
   are no prerequisite. If only one criterion waits on the other story, propose to split
   the story instead.

## Step 2 — Proposal

Show the complete draft in the chat: every file that would be created or changed, with
front matter and body. Wait for approval. On "change X", adjust and show again.

## Step 3 — Write (after approval)

- **Requirement** `docs/01-goals/requirements/REQ-NNNN.md` (STANDARD 3.4): `statement` in
  the statement language (`statement_language`, else `language`), `obligation`, `status: proposed` (always; the release for
  building is a separate decision); `source`; `rationale` in the project
  language; `verification` where needed; no `evidence` yet. Body as STANDARD 3.4
  describes.
- **Story** `docs/01-goals/stories/US-NNNN.md` (STANDARD 3.3): new, or the existing one
  with the new IDs added to `requirements`. Keep its status unless the person decides
  otherwise. Its acceptance criteria go under the heading `## Acceptance criteria` in
  the project language (STANDARD 12), as a table with one row per criterion (STANDARD 3.3):
  the column criterion with its ID `AC-n` (the next free number in the story; IDs are
  never given again), the text in the person's words (an open question starts with
  `UNKNOWN`), and refined by with the `REQ-NNNN` that refine it, or `—`. Leave the columns
  gate and acceptance empty; render fills them. A story whose criteria are still a list
  gets the table only through `migrate` (spine-update); add new criteria in the form the
  story has. When the content of an existing acceptance criterion
  changes, give it a new ID instead of rewriting it. A risk or debt it is needed to
  close goes into `addresses`; never write the risk ID
  into the text as a back reference, and never write the progress of a fix ("fixed on
  …") into the story. The risk shows its stories and their status itself. A story it
  cannot be built without goes into `depends_on`, not only into the text.
- **Epic** `docs/01-goals/epics/E-<NAME>.md`: only if a new theme was agreed.
- **Superseding:** in the old requirement set only `status: superseded` and
  `superseded_by`; the new one names it in `supersedes`.
- **Another module:** an artifact of another spine project is named as `<neighbour>:<ID>`
  (such as `hub:ADR-0043`), and only if the profile names that neighbour under
  `neighbours` (STANDARD 4).
- **Carried over:** the confirmed or stated reason goes into the `rationale` of the
  requirement that refines the carried-over criterion in the successor, as the reason
  itself, not only a reference to the old requirement. A criterion carried over without a
  refining requirement gets its reason in the origin of the new story.

Create referenced files before the files that refer to them. Do not write generated
regions; the checker does that.

## Step 4 — Check

Run `python3 .spine/spine.pyz render`, then `python3 .spine/spine.pyz check`.
The check must report `OK`. Fix errors in what you wrote; ask about anything else.

If the check prints a hint that an artifact changed here is also changed on another branch
(parallel sessions, METHOD 2.7), stop before changing that artifact any further. Name it to the
person in plain words: which artifact, which branch, and the working tree it is checked out in.
Agree how to go on: wait until the other branch is merged and bring the main branch in, undo your
change here, or go on knowing that the merge will need care.

## Step 5 — Close

Summarise what was written, and suggest the next step. Stay in the specification
unless the person asks otherwise:

- by default, the next story or requirement, naming the stories that still have none
- checking the effect on the architecture (METHOD 6) with `spine-spec-impact`
- reviewing the changes with `git status` and committing them

Mention as one option among these that the story can be released for building once the
person decides so (step 6). Do not start building.

## Step 6 — Release (only when the person asks for it)

The person releases a story for building, as in sprint planning. Check that the story is
`open`, has acceptance criteria, and that no criterion is still an open question; name what
is missing instead of releasing. Then check that it is ready to be built:

- **Provable from outside.** For each criterion: can a test prove it the way the person meets
  the system, through its boundary (a system test, STANDARD 8.1)? Name each criterion that cannot,
  with the reason (it speaks of internals, it has no observable result, it is not decidable), and
  propose a wording that can.
- **No contradiction.** Read the accepted ADRs (`query adr`). If a criterion contradicts one,
  name both and do not release until the person decides: change the criterion, or supersede the
  decision with `spine-spec-decide`.

Then, after approval, in one commit of its own:

- the story: `status: planned`;
- every requirement its acceptance criteria name and that is `proposed`: `status: planned`.

Where the project has the command, write it with `python3 .spine/spine.pyz decide release
US-NNNN`, which enforces these rules.

A requirement without a criterion (a quality) is released on its own the same way,
`proposed` → `planned`. Run render and check; the check must report `OK`. Releasing is not
building: do not write code.

**Prerequisites.** If the story names stories in `depends_on` that are neither `verified` nor
`validated`, release it all the same (planning ahead is allowed), and tell the person in your
answer which prerequisite is missing and its status: the story waits until it is built. `check`
then shows the hint `prerequisite-open`; it is no error.
