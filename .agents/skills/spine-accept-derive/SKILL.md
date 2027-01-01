---
name: spine-accept-derive
description: >-
  Derive acceptance tests from the acceptance criteria of a spine story according to
  acceptance: one test case per acceptance criterion named "US-NNNN AC-n: …", business
  keywords, and an adapter that alone holds URLs, selectors and driver calls, in the tool
  of the project's integration. Reports an acceptance criterion that cannot be translated
  as a gap instead of guessing. Use when the user wants acceptance tests for a story, when
  the coverage check reports an acceptance criterion without test case, or calls
  /spine-accept-derive with a story ID.
---

# spine-accept-derive

You translate the acceptance criteria of one story into acceptance tests that stay stable in
the product's repository. Three layers (acceptance ADR-0014):

| Layer | Holds | Never holds |
|---|---|---|
| test case | one test case per acceptance criterion, a sequence of business steps | anything technical |
| keywords | what a business step means, in business language, working only with business values (a title, a date, "rejected", "open"); calls adapter keywords | URLs, paths, selectors, driver libraries and calls, status codes, fields or structure of responses |
| adapter | everything about the interface: URLs and paths, selectors, driver calls, methods, status codes, fields of requests and responses; its keywords return business values or check the expected answer themselves | business decisions |

A change of technique (REST to GraphQL, API to user interface, another test driver) then
touches only the adapter, never test cases or keywords. Write one adapter keyword per
expected answer (`Verlängerung wird abgelehnt`, which checks the status itself), not one
with a status parameter; and let the adapter turn a response into business values
(`Offene Entleihungen des Lesers` returns a list of IDs) instead of reading fields in a
keyword.

Talk to the person in the project language (`language` in `.spine/PROFILE.md`; German if
it says `de`). Write test case titles and keywords in that language too.

## Arguments

- a story ID, e.g. `/spine-accept-derive US-0012`: all acceptance criteria of the story that
  have no test case yet
- a story ID and criteria, e.g. `/spine-accept-derive US-0012 AC-3`: only these

## Rules for the whole run

- **Read only in `docs/`.** The story and its acceptance criteria are the input. Never change
  anything under `docs/`; a gap goes back to the person, not into the documentation.
- **Do not guess.** A test that bridges a gap guesses what was meant and cements the guess.
  If an acceptance criterion cannot be translated, write no test case for it and report the
  gap (step 3).
- **Interfaces from their description.** Where the product has an interface description
  (OpenAPI, AsyncAPI, a GraphQL schema, a documented page structure), the adapter calls
  exactly what it describes: paths, methods, fields, status codes. Never invent an endpoint
  or a field.
- **Without a description, the code of the version under test.** Where an interface has no
  description, the adapter rests on the interface as the product implements it **in the
  version the tests will run against**, not in the working copy, which may be newer. Read
  the code at that version (`git show <tag or commit>:<path>`) and name the version in the
  adapter.
- **Reuse before writing.** Before you write a keyword, look for an existing one with the
  same meaning, even if it is worded differently; use it as it is. Write a new keyword only
  if none has that meaning.
- **Existing test cases stay.** A test case whose acceptance criterion still exists is not
  rewritten. A test case naming a criterion ID that no longer exists is reported, not
  silently changed. Existing keywords may be extended without changing their meaning;
  say so in the result.

## Step 0 — Read (silently)

1. The story `docs/01-goals/stories/<ID>.md`: its acceptance criteria under
   `## Akzeptanzkriterien` or `## Acceptance criteria`, one row per criterion with its ID
   `AC-n` and its text (in older stories a list, each `AC-n: …`), and the
   requirements they name (`docs/01-goals/requirements/`) for the exact rule.
2. The integration of the project: `acceptance/README.md` names it. Its file is the project's own
   `acceptance/integrations/<name>.md` if there is one, else `integrations/<name>.md` in this
   skill's folder; `python3 .spine/acceptance/acceptance.pyz integration` prints the one that
   applies. If neither exists, name both places to the person and write nothing (US-0015). The
   acceptance checker lies at
   `.spine/acceptance/acceptance.pyz` in the project (installed together with this skill). If `acceptance/` does not exist, ask
   which integration to use and set the structure up as it describes. The integration says
   where test cases, keywords and adapter live, how test cases are named, and gives the
   templates.
3. What exists: test cases under the integration's test folder, every keyword in the
   keywords folder, every adapter keyword. Keep a list of keyword names and what they do.
4. Interface descriptions of the product: look for `openapi*.{yaml,yml,json}`,
   `swagger*`, `*.graphql`, `asyncapi*` and the like in the repository, and for a reference
   in `acceptance/README.md`.
5. For an interface without description: the version under test, as the person names it
   (or the environment, or `acceptance/README.md`), and the code that implements the
   interface at that version: the tag or commit in git (`git tag`, `git log`), then the
   routes, parameters and answers in that state (`git show <version>:<path>`). If nobody
   names a version, ask for it; do not take the working copy instead.

## Step 1 — Classify each acceptance criterion

For every acceptance criterion in scope decide: **translatable** or a **gap**. It is a gap if
one of these holds; take the first that applies:

| Kind (de) | Kind (en) | When |
|---|---|---|
| fehlende Vorbedingung | missing precondition | the test needs a starting state the criterion and the story do not name, and that cannot be produced through the product |
| unklare Rolle | unclear role | it is not clear who acts or observes, and the result depends on it |
| nicht beobachtbar | not observable | the outcome cannot be observed from outside the product through any interface it offers (only inside, in logs nobody can read, in a feeling) |
| mehrdeutiger Begriff | ambiguous term | a word in it has no measurable meaning ("fast", "user-friendly", "appropriate") and nothing in the story or its requirement makes it measurable |

A criterion that is `UNKNOWN — open question: …` is not derived; name it as open in the
result, without a kind.

## Step 2 — Derive the translatable criteria

For each translatable criterion:

1. **Test case** in the story's test file (one file per story, as the integration says),
   named exactly `<story ID> <criterion ID>: <short title>`, the title a few words in the
   project language. Only business steps: keywords from the keywords layer. No library
   import other than the keyword resources.
2. **Keywords:** for each step, reuse an existing keyword with the same meaning; otherwise
   write a new one in the keywords layer, in business language, calling adapter keywords
   and handling only business values.
3. **Adapter:** the technical calls, based on the interface description where one exists:
   paths, methods, request fields, query parameters, expected status codes and the fields
   read from responses all as described. Without a description, all of these as the code
   of the version under test implements them; the adapter file then names that version and
   the files it rests on in its documentation (for example `Documentation  No interface
   description; calls follow the code of version 1.4.0 (src/…/search.py).`). Status codes are fixed in the adapter keyword, not
   passed in. Base URLs and credentials come from the environment, never written into the
   files.
4. Test data a run creates is named uniquely per run, as the integration describes.

Then, once per run: if the acceptance folder lacks the run script of the integration
(robot-browser: `acceptance/lauf.sh`), create it from the integration's template and make it
executable. Do not change a run script that exists.

Follow the integration's templates and pitfalls. Keep the test case small: the steps the
criterion names, nothing it does not.

## Step 3 — Result

Check your work before you report:

- every derived criterion has exactly one test case with the exact name format;
- each test case tests the criterion its ID names, not another one: number the test cases
  by the criterion IDs of the story, never consecutively;
- no URL, path, selector, driver call, status code or response field outside the adapter
  (test cases **and** keywords);
- every path, method, field, query parameter and status code in the adapter exists in the
  interface description, or without one in the code of the version under test, and that
  adapter names the version;
- no keyword was written twice with the same meaning.

Then run the checker in the project root: `python3 .spine/acceptance/acceptance.pyz coverage`. It
reports criteria without test case, test cases naming a criterion that does not exist, and
layer violations in test cases and keywords. Fix what your own work caused; report every other finding
as it is, without changing existing test cases. If `.spine/acceptance/acceptance.pyz` is missing, say
so and name the installation line of spine, which brings acceptance with it, instead of checking
by hand only:
`curl -fsSL https://github.com/flaechsig/docspine/archive/refs/heads/dist.tar.gz | tar -xz --strip-components=1 && python3 .spine/spine.pyz modules`
If the checker is there but the skills of acceptance are not set up, acceptance is not in use:
suggest adding `acceptance` under `modules` in `.spine/PROFILE.md`; change it only after the
person approves (STANDARD 2.3).

Then report to the person, briefly:

1. the test cases written, one line each;
2. new keywords and adapter keywords, and the existing ones reused; the run script, if you
   created it;
3. **gaps**, one line per criterion, in exactly this form:

   ```
   US-NNNN AC-n: <kind> – <one sentence why, and what would make it testable>
   ```

   with `<kind>` one of the four kinds of step 1 in the project language. Append every gap
   also to `acceptance/luecken.md` (create it if missing), one line in the same form with
   the date in front: `2026-10-10 US-NNNN AC-n: <kind> – <reason>`. Keep the lines already
   there; the transfer to the specification reads them later (ADR-0016);
4. open criteria (`UNKNOWN`), if any;
5. what the checker reported, one line per finding (or that it reported OK).

Suggest the next step without starting it: run the tests against an environment, and take
the gaps to the specification with `spine-spec-require` (a sharper acceptance criterion gets a
new ID there; derive again afterwards).
