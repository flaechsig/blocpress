# Akzeptanztests

Angewandte Technik (acceptance, Integration robot-browser).

- **Werkzeug:** Robot Framework 7.5, RequestsLibrary, Process; Browser (Chromium) installiert,
  in US-0017 nicht genutzt (die Kriterien werden über die API geprüft)
- **Installation:** `.venv-acceptance` nach `.agents/skills/spine-accept-derive/integrations/robot-browser.md`
- **Ebenen:** `tests/` Testfälle, `keywords/` Fachwörter, `adapter/` Bibliotheken, URLs, Statuscodes
- **Schnittstellen:** render nach `blocpress-render/src/main/resources/META-INF/openapi.yml`;
  die Workbench hat keine API-Beschreibung, ihre Endpunkte stammen aus `TemplateResource`
  der getesteten Version
- **Umgebungen:** `umgebungen/<name>.py`, Fähigkeiten als Tags `braucht:<name>`
- **Zugangsdaten:** keine (Quickstart ohne Absicherung)
- **Testdaten:** Rechnung aus `site/samples/quickstart/` (Vorlage und Daten), Name je Lauf eindeutig
- **Lauf:** `ROBOT=.venv-acceptance/bin/robot acceptance/lauf.sh <umgebung> <versionsstand> <ausgabe>`,
  danach `python3 .spine/acceptance/acceptance.pyz protocol <ausgabe>/junit*.xml`
