# Integrations

How acceptance connects to the test tool of a project, one file per tool chain. The contract
they fulfil is tool-neutral and lives in ADR-0006; each file here describes how one tool
chain meets it.

| Integration | Tool chain |
|---|---|
| [robot-browser](robot-browser.md) | Robot Framework with Browser (Playwright) and RequestsLibrary |

A run with criteria of kind `test` names the foreign system and its version in the property
`Fremdsystem` of its results (US-0019 AC-2), as the integration of each tool passes it on.

## Adding an integration

Copy `robot-browser.md` and keep its structure, so that people and the skills can rely on it:

- **Front matter:** `name`, `title`, `detect`, `keywords`, `run_command`, `reports`, `requires`,
  `tested_with`; for a tool that does not write `.robot` files also `test_name` and `technique`:
  - `reports`: the folder an acceptance run writes its reports to. It must not lie where the gate
    reads its reports (`test_reports` in the profile, or the whole repository without it);
    `coverage` reports that as an error (US-0018).
  - `test_name`: a regular expression for the line that names a test case, such as
    `'@DisplayName\("US-\d{4} AC-\d+'`. Outside `.robot` files only such lines count as test cases
    (US-0016).
  - `technique`: regular expressions for what belongs into the adapter only, such as
    `'lookup\("#'`. `coverage` reports them in test cases and keywords; without them it checks
    layers only in `.robot` files and says so once (US-0016).
- One section for each obligation of ADR-0006: test names, results, layers, location and
  call, templates for derivation, test data per run, the README of the applied technique.
- **Repetition** of red test cases and **capabilities** of environments (ADR-0009, ADR-0010).
- **Pitfalls** found while trying it.

An integration is delivered only once it has been tried on a real project; `tested_with`
names the versions.

## An integration of the project

A tool chain spine does not deliver yet lives in the project, as
`acceptance/integrations/<name>.md` with the same structure (US-0015). `acceptance/README.md`
names it like a delivered one; the project's file comes first.
`python3 .spine/acceptance/acceptance.pyz integration` prints the file that applies, or the
places it looked in.

## Checklists

Not a tool chain, but what the project has to provide for a step of acceptance:

| Checklist | For |
|---|---|
| [user-acceptance-testing](user-acceptance-testing.md) | the acceptance environment of a user acceptance test (ADR-0022), checked by `spine-accept-guide` |
