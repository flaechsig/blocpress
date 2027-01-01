---
name: robot-browser
title: Robot Framework with Browser and RequestsLibrary
detect: acceptance/tests/*.robot
keywords: [Robot Framework, Playwright, Browser, Python]
run_command: acceptance/lauf.sh <environment> <version> <output>
reports: out/acceptance
requires: [Python 3.9 or later, Node.js (for Browser), robotframework, robotframework-browser, robotframework-requests]
tested_with: [Robot Framework 7.5, Browser 20.6.0 with Chromium, RequestsLibrary 0.9.7, Python 3.12, Node.js 24, two probe runs on blocpress 2026-10-10]
---

# Integration: Robot Framework with Browser

Fulfils the contract of ADR-0006 for Robot Framework. The user interface is driven by the
Browser library (Playwright), APIs by the RequestsLibrary. Each section below covers one
obligation.

## Installation

In a virtual environment of the product, not system-wide:

```
python3 -m venv .venv-acceptance
.venv-acceptance/bin/pip install robotframework robotframework-browser robotframework-requests
.venv-acceptance/bin/rfbrowser init chromium
```

`rfbrowser init` downloads Node packages and the browser (some hundred MB). Keep the
environment out of version control:

```
echo '.venv-acceptance/' >> .gitignore
```

`acceptance/lauf.sh` finds Robot in `.venv-acceptance` by itself; `ROBOT=<path>` overrides it,
and without both it takes `robot` from the `PATH`.

## 1. Test names

One file per story under `acceptance/tests/`, named after the story. Each Robot test case
is one acceptance criterion; its name starts with story ID and criterion ID:

```robotframework
*** Test Cases ***
US-0017 AC-4: Nach der Freigabe erzeugt render ein Dokument
    Der Reviewer gibt die Vorlage frei
    Render erzeugt aus der Vorlage ein PDF
```

Robot writes this name unchanged into the JUnit XML. The name of the test case line must
start at column 0, as Robot requires; acceptance finds test cases the same way.

## 2. Results

Every attempt writes JUnit XML with `--xunit`. Version and environment go in as metadata;
Robot writes them into the `<properties>` of the JUnit XML, where acceptance reads them:

```
--metadata Versionsstand:<version> --metadata Umgebung:<environment> --xunit junit0.xml
```

`<version>` is the version **of the product in the environment**, as a commit hash or a
release version (REQ-0020), not the version of the test code. Take it from the deployed
service (a version endpoint, an image label) or from the deployment that installed it.
Beware of labels inherited from a base image: `org.opencontainers.image.version` may name
the base system (`24.04`), not the product. Check that the value is a version of the product.

When the run holds criteria of kind `test` (named in `accepted_by_test`, hub ADR-0056), it also
names the foreign system they accept against and its version, `--metadata "Fremdsystem:Claude
Code 2.1.287, Modell haiku"`; without it `protocol` writes no protocol (US-0019 AC-2). The run
protocol names it, so that a later red run can be compared with the last green one.

The output folder of a run is `out/acceptance` (`reports` above; a project that wants another
one copies the integration into `acceptance/integrations/`). The gate must not read it: name the gate's report folders in `test_reports` of the
profile, else spine reads every JUnit XML of the repository and counts the acceptance run as gate
(`coverage` reports it, US-0018).

`python3 .spine/acceptance/acceptance.pyz protocol junit0.xml junit1.xml junit2.xml` turns the attempts into the run
protocol (first attempt first, then the repetitions).

## 3. Layers

| Layer (ADR-0014) | In Robot | Folder |
|---|---|---|
| Test case | test case, only business keywords | `acceptance/tests/` |
| Keywords | user keywords in resource files, business language, only business values; no URLs, paths, selectors, driver calls, status codes or response fields | `acceptance/keywords/` |
| Adapter | user keywords that call Browser, RequestsLibrary or Process; the only place with URLs, paths, selectors, driver calls, status codes and fields of requests and responses. Its keywords return business values (a list of IDs, a date, a title) or check the expected answer themselves | `acceptance/adapter/` |

Test case files import only resource files from `keywords/` (`Resource`), never a driver
library (`Library  Browser`). `python3 .spine/acceptance/acceptance.pyz coverage` reports URLs, selectors and driver
libraries in test case files (REQ-0018), and in keyword files also paths, calls of driver
keywords, status codes and fields of responses (REQ-0036).

A change of technique (REST to GraphQL, API to user interface) then touches only the
adapter. One adapter keyword per expected answer, not one with a status parameter:
`Freigabe wird abgelehnt` checks the status itself; `Freigabe scheitert mit Status    503`
in a keyword would put interface technique into the keyword layer.

## 4. Location and call

```
acceptance/
  README.md          the applied technique (section 7)
  lauf.sh            one run against an environment (below)
  tests/             test cases, one file per story
  keywords/          business keywords
  adapter/           Browser, RequestsLibrary, Process
  umgebungen/        one variable file per environment
  runs/              run protocols, overview and req-results.json for spine
                     (written by acceptance protocol; all committed on the run branch)
```

An environment is a Robot variable file `acceptance/umgebungen/<name>.py`. It holds the base
URLs and the capabilities of the environment (ADR-0010), never credentials:

```python
UMGEBUNG = "quickstart-lokal"
STUDIO_URL = "http://127.0.0.1:18080"
RENDER_URL = "http://127.0.0.1:18081"

# capability -> (bring it about, end it); a test case names it as tag braucht:<name>
FAEHIGKEITEN = {
    "ausfall-render": (
        "docker exec blocpress pkill -STOP -f /app/render/application",
        "docker exec blocpress pkill -CONT -f /app/render/application",
    ),
}
```

Credentials come from the environment of the shell (for example `ACC_TOKEN`) and are read
in the adapter with `Get Environment Variable`.

`acceptance/lauf.sh` runs the test cases once, excludes those whose capabilities the
environment lacks, repeats red test cases up to twice (REQ-0012) and writes one JUnit XML per
attempt. Further robot options go after the output folder and are passed on unchanged, also
with spaces (`--test "US-0017 AC-1*"`). An attempt without red test cases ends the run:

```sh
#!/bin/sh
# One run against an environment (acceptance, integration robot-browser).
#   acceptance/lauf.sh <environment> <version> <output> [robot options]
# Robot comes from $ROBOT, else from .venv-acceptance next to acceptance/, else from PATH.
set -u
ENV="$1"; VERSION="$2"; OUT="$3"; shift 3
HERE="$(cd "$(dirname "$0")" && pwd)"
ROBOT="${ROBOT:-$HERE/../.venv-acceptance/bin/robot}"
[ -x "$ROBOT" ] || ROBOT=robot
VARS="$HERE/umgebungen/$ENV.py"
# capabilities the test cases need, minus those the environment has
EXCLUDE=$(python3 -I - "$VARS" "$HERE/tests" <<'PY'
import ast, pathlib, re, sys
caps = set()
for node in ast.walk(ast.parse(pathlib.Path(sys.argv[1]).read_text())):
    if isinstance(node, ast.Assign) and getattr(node.targets[0], "id", "") == "FAEHIGKEITEN":
        caps = set(ast.literal_eval(node.value))
need = set()
for f in pathlib.Path(sys.argv[2]).glob("*.robot"):
    need |= set(re.findall(r"braucht:([\w-]+)", f.read_text()))
print(" ".join("--exclude braucht:" + c for c in sorted(need - caps)))
PY
)
mkdir -p "$OUT"
# "$@" keeps robot options with spaces intact, e.g. --test "US-0017 AC-1*";
# EXCLUDE is a list of options without spaces and is split on purpose
"$ROBOT" "$@" --variablefile "$VARS" --metadata "Versionsstand:$VERSION" --metadata "Umgebung:$ENV" \
  --log NONE --report NONE $EXCLUDE --outputdir "$OUT" --output lauf0.xml --xunit junit0.xml \
  "$HERE/tests" > "$OUT/robot0.txt"
for i in 1 2; do
  # repeat only what failed in the attempt before; nothing failed: done
  grep -qE "<(failure|error)" "$OUT/junit$((i-1)).xml" 2>/dev/null || break
  "$ROBOT" "$@" --variablefile "$VARS" --metadata "Versionsstand:$VERSION" --metadata "Umgebung:$ENV" \
    --log NONE --report NONE --rerunfailed "$OUT/lauf$((i-1)).xml" --outputdir "$OUT" \
    --output "lauf$i.xml" --xunit "junit$i.xml" "$HERE/tests" > "$OUT/robot$i.txt" 2>&1 || true
done
ls "$OUT"/junit*.xml
```

A complete run:

```
ACC_TOKEN=… acceptance/lauf.sh quickstart-lokal 2.7.1 /tmp/lauf --variable VORLAGE_DATEI:…
python3 .spine/acceptance/acceptance.pyz protocol /tmp/lauf/junit*.xml
python3 .spine/acceptance/acceptance.pyz coverage
```

`protocol` writes the run protocol, `acceptance/runs/README.md` and `acceptance/runs/req-results.json`
(the latest result per criterion and environment, read by spine, ADR-0019) and prints the merge
message for the run branch (ADR-0002). The result is red, incomplete (nothing red, but not every
criterion confirmed) or green (ADR-0018).

## 5. Templates for derivation

**Test case** (`acceptance/tests/US-NNNN.robot`): one test case per acceptance criterion,
named as in section 1, only keywords from `keywords/`, capabilities as tags.

```robotframework
*** Settings ***
Documentation     Test cases for US-0017.
Resource          ../keywords/freigabe.resource

*** Test Cases ***
US-0017 AC-6: Freigabe scheitert, wenn render nicht erreichbar ist
    [Tags]    braucht:ausfall-render
    Eine Vorlage ist eingereicht
    Render fällt aus
    Die Freigabe wird abgelehnt
    Die Vorlage ist weiterhin eingereicht
    [Teardown]    Render ist wieder da
```

**Keywords** (`acceptance/keywords/<theme>.resource`): business language, they call adapter
keywords and know neither URLs, selectors, status codes nor the fields of a response.

```robotframework
*** Settings ***
Resource          ../adapter/workbench_api.resource
Resource          ../adapter/umgebung.resource

*** Keywords ***
Die Freigabe wird abgelehnt
    Freigabe wird abgelehnt    ${VORLAGE_ID}

Render fällt aus
    Fähigkeit herbeiführen    ausfall-render
```

**Adapter** (`acceptance/adapter/<interface>.resource`): the only place with libraries, URLs,
selectors, status codes and response fields. Base the API calls on the interface description
of the product (OpenAPI): paths, methods, fields, status codes and query parameters, not
assumptions (REQ-0016). Translate technical values into business values here.

```robotframework
*** Settings ***
Library           RequestsLibrary

*** Keywords ***
Freigabe wird abgelehnt
    [Arguments]    ${id}
    ${body}=    Create Dictionary    newStatus=APPROVED
    PUT    ${STUDIO_URL}/api/workbench/templates/${id}/status    json=${body}
    ...    expected_status=503    timeout=90
```

**Capabilities** (`acceptance/adapter/umgebung.resource`):

```robotframework
*** Settings ***
Library           Process

*** Keywords ***
Fähigkeit herbeiführen
    [Arguments]    ${name}
    ${r}=    Run Process    ${FAEHIGKEITEN}[${name}][0]    shell=True
    Should Be Equal As Integers    ${r.rc}    0    msg=${r.stderr}

Fähigkeit beenden
    [Arguments]    ${name}
    Run Process    ${FAEHIGKEITEN}[${name}][1]    shell=True
```

## 6. Test data per run

Data a run creates is named uniquely, so that a run does not depend on the state of an
earlier one:

```robotframework
${name}=    Set Variable    ACC-${{ __import__('datetime').datetime.now().strftime('%Y%m%d%H%M%S%f') }}
```

Use `datetime`, not `time.strftime`: the latter does not know `%f` and writes it literally.

## 7. README of the applied technique

`acceptance/README.md` in the product names what was used, for example:

```markdown
# Acceptance tests

Applied technique (acceptance, integration robot-browser).

- **Tool:** Robot Framework 7.5, Browser 20.6 (Chromium), RequestsLibrary 0.9.7
- **Layers:** tests/ test cases, keywords/ business keywords, adapter/ libraries and selectors
- **Environments:** umgebungen/<name>.py, capabilities as tags braucht:<name>
- **Credentials:** from the environment: ACC_TOKEN
- **Run:** acceptance/lauf.sh <environment> <version> <output> (Robot from .venv-acceptance), then python3 .spine/acceptance/acceptance.pyz protocol
```

## Pitfalls

Found in the probe runs on blocpress:

- **Selector syntax.** Playwright selectors, not CSS extensions:
  `css=.template-card:has-text("…")`. `text=…` fails if the text occurs twice (strict mode);
  name the element: `css=button:has-text("…")`.
- **Status texts carry more.** A badge showed `V1 SUBMITTED`; compare with `*=` (contains)
  where the observed text is part of a label.
- **Preconditions of the interface.** The studio asks for a token before it shows anything.
  The adapter logs in; the acceptance criterion did not name it (a gap to report).
- **Endpoints.** `GET …/templates/{id}` returned the file, not its status. Read the interface
  description instead of guessing.
- **Waiting.** Asynchronous effects (a search index) may need waiting. Do not add a wait the
  acceptance criterion does not justify; a red result shows the gap.

## Prerequisites

- Python 3.9 or later, Node.js for the Browser library
- the products' environments reachable from where the run starts
