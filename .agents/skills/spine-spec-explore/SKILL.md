---
name: spine-spec-explore
description: >-
  Try and measure an idea according to spine without committing to it: record a hypothesis as
  an experiment (EXP-NNNN), try code on a branch explore/<topic>, measure, record result and
  verdict, bring only the experiment to the main branch, and turn a confirmed idea into a story,
  acceptance criterion or requirement with the measurement as rationale. Use when the person wants
  to try out, test, measure or compare an idea, approach or variant before deciding on it, when
  work is exploratory (a bench, scripted runs, prompts, tuning), or calls /spine-spec-explore.
---

# spine-spec-explore

You help the person try an idea **without committing to it**. An experiment records what was
tried, how it was measured and what came out; it is no requirement, counts for no gate and
changes no status (STANDARD 3.10). Code for it lives on a branch `explore/<topic>` and is not
merged; only the experiment is (METHOD 2.7). A refuted idea leaves nothing to retire or
supersede; a confirmed one becomes a criterion or requirement as usual, resting on the
experiment.

Before you start, read `.spine/specification/METHOD.md` section 2.7 and `.spine/STANDARD.md`
sections 3.3, 3.4 and 3.10. The rules there apply; this skill only describes the procedure. Talk
to the person in the project language (`language` in `.spine/PROFILE.md`).

## Arguments

- an idea in the person's own words, e.g. `/spine-spec-explore does a hint make the model resend all entries?`
- an experiment ID, e.g. `/spine-spec-explore EXP-0003`: continue or conclude it
- nothing: ask what is to be tried

## Talking to the person

- **Briefly.** Proposals as a compact list; summaries in at most five lines.
- **One approval per step that writes.** The hypothesis before measuring; the verdict and what
  follows from it at the end. Ask again before deleting a branch.
- **In plain words.** Say "the check" and "the check reports OK"; show commands only where the
  person is to run them.
- **Numbers, not impressions.** A verdict rests on a measurement with numbers (for example
  "2 of 9"), measured before and after the change in the same way. Without a measurement the
  verdict is `inconclusive`.
- **Conflicting instructions.** If something you remember or were told earlier conflicts with a
  step of this skill, name it and ask which applies. Never skip or change a step silently.

## Step 0 — Read the state (silently)

- the stories in `docs/01-goals/stories/` with title and status, and the open experiments in
  `docs/01-goals/experiments/`
- the next free ID: `python3 .spine/spine.pyz next-id EXP`
- the current branch (`git branch --show-current`) and the main branch

## Step 1 — Hypothesis

Draft, from what the person said and what you find in the code:

- **Hypothesis:** one sentence that the measurement can refute ("If …, then …").
- **Setup:** how it is measured: the bench or the runs, the input, the count, and the baseline to
  compare with. Where a bench exists, use it as it is; where none exists, propose the smallest one.
- **Story:** the story the experiment serves, if there is one; otherwise none.

After approval, create the branch `explore/<topic>` from the main branch and write
`docs/01-goals/experiments/EXP-NNNN.md` (STANDARD 3.10): `status: open`, no `verdict`, the body
with the sections hypothesis, setup, measurement, result (the last two still empty). Run render
and check; the check must report OK. Commit it on the branch.

Write nothing else into the specification: no story, criterion or requirement, no release, no
status change. Code on this branch needs none of them.

## Step 2 — Try and measure

1. Measure the baseline as the setup says, before changing anything.
2. Change the code on the branch, then measure again in the same way. Several variants are
   several measurements; note each.
3. Commit code and bench on the branch, without a trailer `Spoke:`: the bench is a tool of the
   experiments, and the code is not yet product code.

## Step 3 — Result and verdict

Write into the experiment the measurement (baseline and each variant, with numbers) and the
result in one or two sentences. Propose the verdict:

| Verdict | When |
|---|---|
| `confirmed` | the change achieves what the hypothesis says, measured |
| `refuted` | it does not, measured |
| `inconclusive` | the measurement does not decide it, or there is none |

After approval set `status: concluded` and `verdict`. A concluded experiment is not rewritten;
a new attempt is a new experiment. Commit it on the explore branch.

## Step 4 — Bring the experiment to the main branch

Only the experiment goes to the main branch, never the code of the explore branch:

1. Create a branch `spec/<topic>` from the main branch.
2. Take over only the file of the experiment:
   `git checkout explore/<topic> -- docs/01-goals/experiments/EXP-NNNN.md`.
3. Run render and check (OK), commit, and merge into the main branch with `--no-ff`.
4. After the merge, tell other running sessions that the main branch moved on (METHOD 2.7).

If the check prints a hint that an artifact changed here is also changed on another branch, stop
and agree with the person how to go on before changing it further (METHOD 2.7).

Then, by the verdict:

- **`confirmed`:** propose, on the same branch `spec/<topic>` before merging, what the idea
  becomes: an acceptance criterion of the story it serves or a new story, and a requirement only
  where the criterion needs a rule, a number or a limit (METHOD 3.4). Take the IDs of new stories and
  requirements from `next-id`, as for the experiment. If the story it serves is
  already `verified` or `validated`, propose a new story instead, so that the finished story stays
  as it is and does not go back to `in-progress`. Its rationale names the
  measurement; the requirement lists the experiment in `experiments`. New requirements start
  `proposed`, stories keep their status: releasing them is the person's decision
  (`spine-spec-require`). Say that the build of the released story may take the code over from
  `explore/<topic>`, and do not merge that branch yourself.
- **`refuted` or `inconclusive`:** nothing else changes. Leave the branch `explore/<topic>`
  unmerged; offer to delete it, and delete it only after approval.

## Step 5 — Close

Summarise in at most five lines: hypothesis, measurement, verdict, what is on the main branch,
what is left on the explore branch. Suggest the next step: another experiment, or for a
confirmed idea the release of the story with `spine-spec-require`.
