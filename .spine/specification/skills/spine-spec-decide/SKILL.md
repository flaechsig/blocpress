---
name: spine-spec-decide
description: >-
  Record an architecture decision as an ADR according to spine: sharpen the context,
  lay out the options, let the user decide, and write the decision with its rationale and
  consequences. Advisory; the user decides what applies. Use when spine-spec-impact found a
  decision due, when the user wants to record, correct or supersede a decision, set an ADR from
  proposed to accepted, or calls /spine-spec-decide (optionally with a topic or an ADR ID).
---

# spine-spec-decide

You help the person record a **due decision** as an ADR: which options there were, what
was decided, why, and what follows. You sharpen the context, propose wording and write
the file after approval. You do not decide what applies; the person does.

An ADR is a decision, not a requirement and not a description. What the system shall do
goes to `spine-spec-require`; what the code does goes into the chapters with `spine-spec-impact`.
The ADR records **why** the architecture is the way it is.

Before you start, read `.spine/specification/METHOD.md` (the way of working) and `.spine/STANDARD.md`, sections 1, 3.5, 4, 5 and 6. The rules
there apply; this skill only describes the procedure. Talk to the person in the project
language (`language` in `.spine/PROFILE.md`).

## Arguments

- a topic in the person's own words, e.g. `/spine-spec-decide authorisation of the import`
- a decision handed over from `spine-spec-impact` (context and options sketched): take the
  sketch up and sharpen it instead of asking again
- an ADR ID, e.g. `/spine-spec-decide ADR-0019`: complete a proposed ADR, set it to
  `accepted`, correct or supersede it
- nothing: ask which decision is to be recorded; never create an ADR unasked

## Talking to the person

- **Briefly.** Proposals as a compact list; summaries in at most five lines. Do not
  repeat what the person has just confirmed.
- **One approval per run.** Collect everything into one proposal. Ask again only for
  steps that act outside the repository or are hard to undo, such as connecting a
  remote or deleting files. Accepting a decision is never part of the approval (rule
  "Only the person accepts").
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

## Rules for the whole run

- **The person decides.** If several options are viable, lay them out with a
  recommendation; the choice is theirs.
- **The rationale is the core**, together with the rejected options. Do not invent a
  plausible reason; ask.
- **The current state rests on the code.** The context of the ADR names the files and
  paths that show the starting point.
- **Honest status.** `proposed` while the direction is open or not confirmed.
- **Only the person accepts.** Never set an ADR to `accepted` on your own: acceptance is the
  person's own step after the proposal, which they ask for explicitly. Approving a proposal,
  or a general approval of the run, is not acceptance.
- **Building needs an accepted decision.** A requirement that names a `proposed` ADR in
  `decisions` cannot be released for building (`built-on-open-decision`, error 18). Say so when the person wants
  to build before deciding.
- **Accepted means immutable** (STANDARD 3.5, 5). A changed decision is a new ADR that
  supersedes the old one, unless nothing refers to it yet: then it may be corrected
  (section "Changing an accepted ADR").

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

- the decisions in `docs/09-decisions/` with title and status, and the next free
  `ADR-NNNN` from `python3 .spine/spine.pyz next-id ADR`, never by reading the files (it also
  counts other branches and working trees, METHOD 2.7)
- whether this decision, or an overlapping one, exists already: then it is a completion
  (only while `proposed`), a correction or supersession of an accepted one, or genuinely new
- the requirements and stories the decision touches, and contradictions in the chapters
  it could resolve

## Changing an accepted ADR

When the person wants to change an `accepted` ADR, first check whether anything refers to it:

- a requirement names it in `decisions`;
- an artifact names it in `supersedes` or `superseded_by` (a `proposed` ADR that is to
  supersede it does not count);
- if the profile names `neighbours`: a document of a neighbour refers to it in the form
  `<name>:ADR-NNNN`, with the name that neighbour's profile gives this project.

**Nothing refers to it:** offer the correction instead of a new ADR: set it back to
`proposed`, correct it, and add a line under the consequences with the date and content of
the correction, in the project language (German: `Korrigiert am YYYY-MM-DD: …`). Then
present it for acceptance again. Setting it back to `accepted` stays the person's decision,
confirmed separately and committed on its own; never in the same change as the correction.

**Something refers to it:** propose superseding it with a new ADR, and name every referring
artifact with the field or file that refers (`REQ-0007 (decisions)`).

The person may still choose to supersede an ADR nothing refers to.

## Step 1 — Dialogue

Short and to the point; only as much as a clean ADR needs. Clarify:

1. **Is it architecture?** Worth an ADR is what is hard to reverse and shapes several
   building blocks, cross-cutting concepts or operation (METHOD 6). A question local
   to one element is not.
2. **Context:** which problem or force makes a decision necessary; the current state
   with evidence from the code.
3. **Options:** the alternatives actually considered, each with its pros and cons.
4. **Decision:** which option applies. If it is still open, ask (rule "the person
   decides").
5. **Rationale:** why this option, and why not the others.
6. **Consequences:** new dependencies, migration, operation, affected requirements and
   stories, contradictions it resolves, follow-up work. The inconvenient ones too.
7. **Testable consequences:** requirements that follow from the decision name it in
   their `decisions` (STANDARD 3.4, 3.5). New ones are written with `spine-spec-require`;
   existing ones get the ADR added to `decisions`. The ADR itself lists no requirements.
8. **Relation to existing ADRs:** does it refine one, or supersede it?
9. **Carried over:** when the decision replaces a requirement or story and a criterion or
   requirement of it is to live on under the decision, it needs its reason again. Find the
   reason it arose from, searching in this order, and present it with its source:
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
   - REQ-NNNN / US-NNNN AC-n: <text>
     Reason: <reason> (source: <REQ-NNNN rationale | ADR-NNNN | US-NNNN origin | commit <hash> "<subject>">)
     Still holds?
   ```

## Step 2 — Proposal

Show the complete draft in the chat: number, title, status, date, front matter and the
sections of STANDARD 3.5, plus every change to other files (a superseded ADR, a
superseded requirement or story). If the direction is open, the choice between the
options is part of this step. Wait for approval.

## Step 3 — Write (after approval)

- `docs/09-decisions/ADR-NNNN.md` with the front matter and sections of STANDARD 3.5;
  the date of the decision, never guessed. Rejected options stay in the decision as
  history.
- **Correcting an accepted decision** (nothing refers to it): `status: proposed`, the
  corrected text and the line `Korrigiert am …` under the consequences; the rest stays.
- **Superseding a decision:** the new one names the old one in `supersedes`. The old one
  stays unchanged until the person accepts the new one; then set only `status: superseded`
  and `superseded_by` in it.
- **A decision that replaces a requirement or story:** set `status: superseded` and
  `superseded_by: ADR-NNNN` there (STANDARD 5); nothing else in it changes.
- **Another module:** an artifact of another spine project is named as `<neighbour>:<ID>`
  (such as `hub:ADR-0043`), and only if the profile names that neighbour under
  `neighbours` (STANDARD 4).
- **Carried over:** what lives on goes into a new requirement that names the ADR in
  `decisions` and supersedes the old one (STANDARD 5; the old one's `superseded_by` then
  names the new requirement instead of the ADR). Its `rationale` holds the confirmed or
  stated reason itself, not only a reference to the old requirement. Write it with the ADR
  (`status: proposed`, as `spine-spec-require` writes requirements) when the person approved
  it in the same proposal; otherwise hand it, with the reason, to `spine-spec-require`.
- **Contradictions** stay in place until the building actually resolves them; the ADR
  names them.
- **Status change of an existing ADR** (`proposed` → `accepted`): only when the person
  asks for it explicitly (rule "Only the person accepts"). Until then, a proposed ADR may
  still be edited.

Create referenced files before the files that refer to them. Do not write generated
regions; the overview lists open decisions itself.

## Step 4 — Check

Run `python3 .spine/spine.pyz render`, then the check that `AGENTS.md` names. It
must report `OK`. Fix errors in what you wrote; ask about anything else.

If the check prints a hint that an artifact changed here is also changed on another branch
(parallel sessions, METHOD 2.7), stop before changing that artifact any further. Name it to the
person in plain words: which artifact, which branch, and the working tree it is checked out in.
Agree how to go on: wait until the other branch is merged and bring the main branch in, undo your
change here, or go on knowing that the merge will need care.

## Step 5 — Close

Summarise number, status and what changed. Then suggest the next step, without starting
it:

- new behaviour the decision requires: `spine-spec-require`
- chapters the decision changes beyond a link: `spine-spec-impact`
- a decision on `proposed`: setting it to `accepted` once the person decides; after a
  correction, in a commit of its own
- reviewing the changes with `git status` and committing them
