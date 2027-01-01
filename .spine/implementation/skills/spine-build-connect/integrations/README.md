# Integrations

How spine connects to a project's build and tests, one file per tool chain. The
contract they fulfil is neutral and lives in `STANDARD.md` section 11 (in a project:
`.spine/STANDARD.md`); each file here describes how one tool chain meets it.

| Integration | Language | Build tool | Test framework |
|---|---|---|---|
| [maven-junit5](maven-junit5.md) | Java | Maven | JUnit 5 |

## Adding an integration

Copy `maven-junit5.md` and keep its structure, so that people and the skill
`spine-build-connect` can rely on it:

- **Front matter:** `name`, `title`, `detect` (a file that identifies the tool chain), the
  three axes `language`, `build_tool` and `test_framework` (they also name the tool chain in a
  project's decisions and constraints), `test_command`, `test_reports`,
  `requires`, `tested_with`.
- **Test framework:** how a test carries its requirement ID.
- **Build tool:** how the ID gets into the report (or how `req-results.json` is written),
  how `check` runs after the tests and fails the build, and a minimal, tested new build.
- **Language:** what is particular to the language (examples, source folders).
- **Prerequisites.**

Only what has been tried goes in; `tested_with` names the versions.
