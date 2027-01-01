---
name: spine-accept-guide
description: >-
  Guide a user acceptance test according to acceptance (ADR-0022): check the acceptance
  environment against the checklist, write the protocol from the delivered template
  (uat-protocol), read the filled protocol back (uat-read), classify findings with the
  environment checked first, put decisions to the person with the full text of the affected
  criteria and stories, and transfer the verdicts and set stories to validated only after the
  person has approved, in a commit with the trailer Spoke: acceptance; when the text of an
  accepted criterion changed, ask whether only the wording or the content changed and renew the
  fingerprint of its verdicts only for wording, after approval. Use when the person wants
  to accept stories by hand, asks for an acceptance or retest protocol, has filled in a protocol,
  sees "text changed" in the column Acceptance, or calls /spine-accept-guide.
---

# spine-accept-guide

In a user acceptance test the person the stories are written for judges the result (ISTQB:
user acceptance testing). You prepare it, keep it clean and bring the verdicts back into the
documentation (acceptance ADR-0022): a protocol from the acceptance criteria, filled in by the
person, read back row by row; short retests of only the open points; verdicts in
`acceptance/runs/req-results.json`; `validated` for stories whose every criterion is accepted.

The person judges; you propose. Talk to the person in the project language (`language` in
`.spine/PROFILE.md`; German if it says `de`). The result words are ok, nicht ok, unsicher,
nicht geprüft in German (ok, not ok, unsure, not checked in English).

## Arguments

- stories, e.g. `/spine-accept-guide US-0001 US-0002`: prepare an acceptance test of them
- `retest`: prepare a retest of the open points
- a filled protocol, e.g. `/spine-accept-guide acceptance/protocols/2026-10-12-acceptance.docx`:
  read it back, classify, transfer after approval
- a criterion whose text changed after its verdict, e.g. `/spine-accept-guide US-0001 AC-2`, or
  the person reports "text changed" in the column Acceptance: see "Changed text of an accepted
  criterion"
- nothing: if a protocol under `acceptance/protocols/` is newer than the last transfer, read it
  back; otherwise ask which stories to accept

## Tools

The checker of acceptance does the mechanical part; never write or read the document by other
means, and never change the template:

```
python3 .spine/acceptance/acceptance.pyz uat-protocol --plan [--story US-NNNN ...] [--retest]   # proposed plan (JSON)
python3 .spine/acceptance/acceptance.pyz uat-protocol --input <plan.json> [--tester … --environment …]
python3 .spine/acceptance/acceptance.pyz uat-read <protocol.docx>            # what the protocol says (JSON)
python3 .spine/acceptance/acceptance.pyz uat-read <protocol.docx> --write    # transfer, only after approval
python3 .spine/acceptance/acceptance.pyz uat-rehash US-NNNN AC-n [AC-n ...]  # verdicts given for another text (JSON)
python3 .spine/acceptance/acceptance.pyz uat-rehash US-NNNN AC-n --write     # renew their fingerprint, only after approval
```

Every verdict the transfer writes carries `criterion_hash`, the fingerprint of the criterion's text
it was given for. If the text changes afterwards, the verdict no longer counts: the column
Acceptance shows "⚠️ Text geändert" ("⚠️ text changed"), and a retest takes the criterion again.

The checklist of the acceptance environment is `integrations/user-acceptance-testing.md` next to
this skill.

## Rules for the whole run

- **Approval before anything that counts.** Transfer verdicts (`uat-read --write`), set a story
  to `validated` and commit only after the person has approved exactly that. Approval of the
  transfer is no approval of `validated`, and approval for one story is none for another. Without
  approval, `acceptance/runs/req-results.json`, the stories and the history stay as they are.
- **Only `validated`.** Under `docs/` you change nothing but `status: validated` in the front
  matter of approved stories (and what `render` regenerates). Rewording a criterion, changing a
  story or a requirement is the specification spoke's work (`spine-spec-require`), after the
  person's decision; a product defect is fixed in the project (`spine-build-code`). Setting a
  story back to `in-progress` belongs to that change or to the person, not to you.
- **Nothing is built during the acceptance test.** From writing the protocol until it is read
  back, do not build, test or start the product in the project folder, and do not run
  `start.sh`: the person starts the application. Work that needs a build goes to a worktree of
  its own.
- **On the branch, before the merge**, where `.spine/PROFILE.md` sets `accept_before_merge: true`
  (METHOD 2.7): accept a story on the branch that built it, in the working tree of that branch,
  and commit there. Before writing the protocol, run `python3 .spine/spine.pyz ready`; go on only
  when it names nothing but `not-accepted`, and otherwise name what it says and stop: verdicts on
  untested or older code prove nothing. After the commit of step 6 run it again and report what it
  says. You do not merge; a story that stays `verified` holds the merge up until it is accepted or
  goes back to `in-progress`.
- **Before the full build**, where the profile sets `full_build_before_merge: true` as well: instead of
  `ready`, run `python3 .spine/spine.pyz ready --accept US-NNNN` for every story to accept, before
  writing the protocol. If each says `ready for acceptance`, go on, also when the full build is still
  to run or the main branch is ahead. If one does not, write no protocol and name its reasons. In
  step 6 run `check --without-tests` instead of `check`: the tests of other stories may not have run.
  After the commit say that the full build on the state of the main branch is still to run before the
  merge; you neither run it nor merge.
- **Environment first.** A finding counts as a product defect only after the environment has
  been checked (checklist, point 6).
- **The filled document is the evidence.** Never overwrite or edit a filled protocol; it is
  committed as it is.

## Step 0 — Read (silently)

1. `.spine/PROFILE.md` (language), `AGENTS.md` (how the product is built and started).
2. The stories to accept (`docs/01-goals/stories/`): status, every acceptance criterion with its
   text. Stories that build on each other (import before assignment, create before rename).
3. `acceptance/runs/req-results.json`: earlier verdicts (`execution: manual`) and automated
   acceptance results; `acceptance/protocols/`: earlier protocols, newest first.
4. `acceptance/environment/`: `start.sh`, `testdata/`, and `.gitignore`.

## Step 1 — Check the environment

Go through the checklist (`integrations/user-acceptance-testing.md`) and report each point as
met or not met, with the evidence: file and line, or the missing file.

- If point 1 (empty start), 2 (own home), 3 (invented data, a file per case including a broken
  file and an unknown format) or 4 (start from a copy) is not met, **do not write the protocol
  yet.** Name what is missing and what would fix it, and ask whether to fix it first or to go on
  anyway. Changes to `start.sh` or `testdata/` only after approval.
- If `acceptance/environment/` does not exist, say so and offer to set it up along the checklist
  after approval.
- If the person decides to go on anyway, name the open point in the preparation of the protocol.

## Step 2 — Write the protocol

1. Get the proposal: `uat-protocol --plan` with the stories in the order they build on each
   other, or `--retest` for a retest. A first acceptance holds every criterion of the stories,
   except those accepted before and covered by green automated acceptance tests (`left_out`); a
   retest holds only the open points: not ok, unsure, newly worded, never checked manually.
   Prefer several short retests to repeating the whole acceptance test.
2. Shape the plan, keeping its criteria:
   - **Sections in an order where each builds on the one before** (first import, then assign,
     then rename). A section may join criteria of several stories; title it by what the person
     does.
   - **One walkthrough per story** (hub ADR-0056, US-0019 AC-4): the plan has a row for the story
     as a whole (`"story": "US-NNNN"`, no criteria) when the story has criteria of kind `gate` or
     `test`; the person goes through the story once as they would use it and gives one verdict on
     it. Rows per criterion are only for criteria of kind `person`; criteria of kind `gate` and
     `test` get no row of their own. Keep the walkthrough row, as the last row of its story.
   - Per row, `check`: the concrete steps in the words of the person, with the test data file to
     use (`Importiere 3-kaputt.csv.`); `expected`: what the person must see; `finding`: keep what
     the plan proposes, and add the note of the earlier protocol for a row that was not ok.
   - `preparation`: how to start (`acceptance/environment/start.sh --empty`), and that nothing
     is built in the project until the protocol is read back.
   - Header: `tester` (the person who accepts; ask if unknown), `environment` (how it is started,
     e.g. `leer, acceptance/environment/start.sh --empty`); the version comes from Git.
3. Write the plan to a file, run `uat-protocol --input <file>`, and delete the plan file. The
   protocol lands in `acceptance/protocols/<date>-acceptance.docx` or `<date>-retest-<n>.docx`.
4. If the plan lists stories under `in_progress` (validated, but a criterion was newly worded and
   has no verdict), tell the person that these stories have to go back to `in-progress`, as part
   of the change of the criterion or by the person; their new criteria are in the protocol.
5. Tell the person: the path of the protocol, how to start the environment, that the result is
   written as one of the four words, and that nobody builds in the project until it is read back.

## Step 3 — Read back

Run `uat-read <protocol>` (without `--write`). Show the person, briefly: how many rows are ok,
not ok, unsure, not checked; every row that is not ok or unsure with its note; the notes per
section and the general notes. If `unclear` lists a result that is none of the four words, ask
the person to correct the document; do not guess.

## Step 4 — Classify the findings

For each row not ok or unsure, and each note that reports a problem, one line:

```
US-NNNN AC-n: <kind> – <evidence>
```

with `<kind>` one of Umgebung, Produktfehler, Protokollfehler (the check in the protocol was
wrong), Kriterium unklar (the criterion does not say what the person expects) — environment,
product defect, protocol defect, criterion unclear in English. Check in this order, as
`spine-accept-triage` does:

1. **Environment** first, above all for slowness or odd behaviour: the version that ran, the
   graphics driver, a stale process, missing test data, a start from the build folder. Without
   evidence from the environment, propose to check it before anything else (what to look at),
   and do not call it a product defect yet.
2. **Protocol defect**: the check or the expected result in the protocol says something the
   criterion does not.
3. **Product defect**: the product behaves differently from the criterion in a working
   environment.
4. **Criterion unclear**: the product does what the criterion says, but the person expects
   something else.

## Step 5 — Put decisions to the person

Where a finding needs a decision (reword a criterion, change a story, fix a defect), show for
each decision:

- the **full text** of every affected criterion, as `US-NNNN AC-n: „<text>“`;
- **every affected story**: the story of the finding and every other story with a criterion on
  the same behaviour (search the stories for it), with ID, title, status and the criteria that
  concern it;
- the options and what follows: a reworded criterion gets a new ID, the verdicts of the old ID
  are dropped, a `validated` story goes to `in-progress`; a defect is fixed in a worktree, not
  during the acceptance test.

The decision is the person's; the change itself is made by `spine-spec-require` or
`spine-build-code` after the decision.

## Step 6 — Transfer after approval

Ask for approval of the transfer and name what it does: the ok and not ok rows become results;
unsure rows drop an earlier verdict and add none; not checked rows change nothing. Name the
stories that would then be complete (every criterion accepted by its kind and, where the story has a
walkthrough, the verdict on the whole story ok; no automated acceptance test red)
and ask separately whether to set them to `validated`.

After approval:

1. `uat-read <protocol> --write`. Its `transfer` names `ready`: the stories whose every criterion
   is accepted now, and `not_ready` with the criteria still missing.
2. For each story in `ready` that the person approved: `status: validated` in its front matter,
   nothing else. Stories with an unsure or not ok criterion stay `verified`.
3. If the checker of spine is there, `python3 .spine/spine.pyz render`, then
   `python3 .spine/spine.pyz check`.
4. One commit with the filled protocol, `acceptance/runs/req-results.json` and the changed
   stories, ending with the trailer:

   ```
   acc: Abnahme <date> übertragen (<n> ok, <m> nicht ok)

   Spoke: acceptance
   ```

   Commit nothing else with this trailer: changes outside the write scope of acceptance would be
   reported as `spoke-out-of-scope`.

## Step 7 — Regression

For every criterion accepted in this protocol, propose deriving an automated acceptance test:
`/spine-accept-derive US-NNNN` (one line per story with the criteria), for what can be automated.
Name the criteria that cannot (speed, look, feel); they stay in the next protocol. Criteria with
a green automated test drop out of the next acceptance protocol by themselves.

## Changed text of an accepted criterion

When a criterion shows "⚠️ Text geändert" in the column Acceptance, `uat-protocol --plan` gives
the finding "bisher ok, Text seither geändert", or the person reports it:

1. Run `uat-rehash US-NNNN AC-n` (without `--write`). It lists the verdicts given for another
   text, with today's text.
2. Find the text the verdict was given for: the version of the story at the date of the
   protocol in the verdict's `test`, from the history (`git log -p --
   docs/01-goals/stories/US-NNNN.md`) or, if the change is not committed yet, `git diff`; the
   protocol itself holds the text as expected result (`uat-read` does not show it, but the
   criterion's row in the document does).
3. Show the person both texts, in full, as `US-NNNN AC-n: „<text>“`: then and now. Name your
   assessment and ask: **did the content change, or only the wording?** The content changed when
   a person who accepted the old text could reject the new one: a new or dropped condition,
   another result, another number or limit. Only the wording changed when the same check gives
   the same result: spelling, word order, a clearer word for the same thing.
4. **Content changed:** the criterion gets a new ID (STANDARD 3.3); the old ID is never given
   again. That change belongs to the specification (`spine-spec-require`), not to you; propose
   it. The verdicts of the old ID drop with the next transfer, and the new criterion comes into
   the next retest. Renew nothing.
5. **Only the wording changed, and the person approves exactly that:** `uat-rehash US-NNNN AC-n
   --write`, then one commit with `acceptance/runs/req-results.json`, ending with the trailer:

   ```
   acc: Fingerabdruck von US-NNNN AC-n erneuert (nur Formulierung)

   Spoke: acceptance
   ```

   Without approval, or when you are unsure which of the two it is, renew nothing: the verdict
   then stays without effect, and the criterion comes into the next retest.

Setting a story to `validated` afterwards is a decision of its own (step 6).

## Report

At most ten lines: what was checked, written, read, transferred and committed; what is open
(environment points, decisions, unsure rows, stories not yet complete); the next step.
