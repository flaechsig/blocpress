# Integrations

How acceptance connects to the test tool of a project, one file per tool chain. The contract
they fulfil is tool-neutral and lives in ADR-0006; each file here describes how one tool
chain meets it.

| Integration | Tool chain |
|---|---|
| [robot-browser](robot-browser.md) | Robot Framework with Browser (Playwright) and RequestsLibrary |

## Adding an integration

Copy `robot-browser.md` and keep its structure, so that people and the skills can rely on it:

- **Front matter:** `name`, `title`, `detect`, `keywords`, `run_command`, `requires`,
  `tested_with`.
- One section for each obligation of ADR-0006: test names, results, layers, location and
  call, templates for derivation, test data per run, the README of the applied technique.
- **Repetition** of red test cases and **capabilities** of environments (ADR-0009, ADR-0010).
- **Pitfalls** found while trying it.

An integration is delivered only once it has been tried on a real project; `tested_with`
names the versions.
