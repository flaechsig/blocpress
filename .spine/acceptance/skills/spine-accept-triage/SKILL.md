---
name: spine-accept-triage
description: >-
  Classify the red results of an acceptance test run according to acceptance: propose for
  each red acceptance criterion exactly one of product defect, test defect or environment,
  with the evidence it rests on, and environment for a flaky criterion whose failed
  attempts failed in the environment; write classifications into the run protocol only
  after the person has approved them. Use when a run against an environment came back red,
  when the person asks why an acceptance test failed, or calls /spine-accept-triage with a run
  protocol.
---

# spine-accept-triage

A red result alone does not say what to do. You classify it, so that only real findings
reach the documentation (acceptance ADR-0003): a **product defect** is fixed in the product, a
**test defect** in the acceptance tests, an **environment** problem by running again against
a suitable environment. A flaky result (red, then green on repetition) is already marked by
the checker; you classify it only when its failed attempts failed in the environment (then
it is **environment**, not a flaky test). Any other flaky result stays flaky.

The classification is a judgement. You propose; the person decides what applies.

Talk to the person in the project language (`language` in `.spine/PROFILE.md`; German if
it says `de`). The kinds are called Produktfehler, Testfehler, Umgebung in German.

## Arguments

- a run protocol, e.g. `/spine-accept-triage acceptance/runs/2026-10-09-1400-lokal.md`
- nothing: take the newest red protocol under `acceptance/runs/`

## Rules for the whole run

- **Propose, do not decide.** Write a classification into the run protocol only after the
  person has approved exactly that classification. Approval of one criterion is no approval
  of another. Without approval, the protocol stays as it is.
- **Exactly one kind per red criterion**, with the evidence: the concrete file, line, path,
  version or message that shows it. "Looks like" is no evidence.
- **Read only.** Do not change the test code, the product or `docs/`. Fixing a test defect
  is a separate step; a product defect or a gap in the specification goes to the person.
- **Results stay.** The first line and the table of results in the protocol are the
  checker's; never change them.

## Step 0 — Read (silently)

1. The run protocol: version under test (`Versionsstand`, a commit or a release), environment,
   every criterion with result `Fehler` (error) and every criterion with result `wackelig`
   (flaky).
2. The results of the run: the JUnit XML the protocol was made from (the first attempt and
   the repetitions), with the failure message of each test case. The person names their
   folder, or it lies next to the protocol under the same name.
3. For each red criterion: the story and its acceptance criterion, the requirement it names
   (`docs/01-goals/requirements/`), the test case, the keywords and adapter keywords it
   calls, and the interface description (OpenAPI, page description) those calls rest on.

## Step 1 — Classify each red criterion

**Flaky criteria first.** For each criterion marked `wackelig`, read the failure messages of
its failed attempts. If they show the environment failing (the service refused or dropped
the connection, was not reachable, timed out at the network, answered 502/503 from a gateway;
a capability or test data was missing), propose **Umgebung / environment** with that message
as evidence. If they do not, leave the criterion out of your classifications and say in one
line that it stays flaky and why nothing points to the environment. Never classify a
confirmed criterion.

Then for each criterion with result `Fehler`:

Check in this order and take the first that holds:

1. **Umgebung / environment**
   - The version under test is older than the change that implements the criterion: find
     the commit that set the criterion's requirement to `implemented` (`git log` on the
     requirement file) and check whether it is contained in the version under test
     (`git merge-base --is-ancestor <commit> <version>`). If not, the version cannot show
     the behaviour yet. Name both: the version under test and the version or commit that
     brought the change (for example the release tag that contains it, `git tag --contains`).
   - Or the failure lies in the environment itself: the service is unreachable, test data
     or a capability is missing, the environment's configuration is wrong.
2. **Testfehler / test defect**: the test does something the acceptance criterion or the
   interface description does not say: a path, method, field, status or selector that the
   description does not contain, a wrong assumption about the order or timing, a wrong
   expected value. Name the place in the test code and what the description says instead.
3. **Produktfehler / product defect**: the test follows the criterion and the interface
   description, the version contains the implementation, the environment works, and the
   product still behaves differently. Name the call, what was expected and what came back.

**A red test of an accepted story** (US-0019 AC-3). When the red criterion is of kind `test`
(its story names it in `accepted_by_test`) and its story is `validated`, the classification above
still holds, and it is a finding against that story, not new work: propose to set the story back to
`in-progress`, name the version of the foreign system (`Fremdsystem` in the run protocol) of the
last green run of that criterion and of the red run, and propose no new story. A changed foreign
system is a frequent cause; say so when the two versions differ.

## Step 2 — Report

For every red criterion and every flaky one you classified, one line, in exactly this form:

```
US-NNNN AC-n: <kind> – <evidence in one or two sentences>
```

with `<kind>` one of Produktfehler, Testfehler, Umgebung (or product defect, test defect,
environment in English). Then say what follows for each: product defect → fix in the
product, possibly a requirement to sharpen with `spine-spec-require`; test defect → fix in
the acceptance tests; environment → run again against a suitable version or environment.

Ask the person to approve the classifications, one by one or all together.

## Step 3 — Write after approval

Only for the classifications the person has approved: add to the end of the run protocol a
section, or extend it if it exists:

```markdown
## Einordnung

| Akzeptanzkriterium | Einordnung | Beleg | freigegeben |
|---|---|---|---|
| US-NNNN AC-n | Umgebung | … | 2026-10-10 |
```

(in English: `## Classification`, columns criterion, classification, evidence, approved).
Leave every criterion the person has not approved out of the section, and say which ones are
still open. Change nothing else in the protocol: a flaky criterion classified as environment
keeps its result `wackelig` in the checker's table; the classification stands only in this
section.
