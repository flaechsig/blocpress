# AGENTS.md

blocpress füllt LibreOffice-Writer-Vorlagen (ODT) mit JSON-Daten und erzeugt daraus
fertige Dokumente (ODT, PDF, RTF).

## Dokumentation (spine)

Wo was steht:

- `docs/README.md`: wie die Dokumentation funktioniert
- `.spine/STANDARD.md`: die Regeln
- `.spine/PROFILE.md`: die Werte dieses Projekts
- `docs/01-goals/README.md`: Übersicht mit Status, offenen Fragen und Entscheidungen

Prüfen, spätestens vor dem Zusammenführen, am besten vor jedem Commit:

```
python3 .spine/spine.pyz render
mvn verify
python3 .spine/spine.pyz check
```

Die Tests tragen die Requirement-ID im `@DisplayName`, zum Beispiel
`@DisplayName("REQ-0001: …")`. `python3 .spine/spine.pyz check --without-tests`
prüft die Dokumentation allein.

<!-- generated:skills -->
Für diese Aufgaben gibt es einen Skill von spine. Lade ihn, bevor du dafür Doku, Tests oder Code änderst, auch wenn die Person ihn nicht nennt.

| Aufgabe | Skill |
| --- | --- |
| Doku eines neuen Projekts anlegen | `spine-init` |
| Ein bestehendes Projekt mit Code oder Doku unter spine bringen | `spine-adopt` |
| Ein Update von spine abschließen, nachdem die Installation erneut lief | `spine-update` |
| Story, Akzeptanzkriterien oder Requirements anlegen, ändern oder zum Bau freigeben | `spine-spec-require` |
| Eine Architekturentscheidung (ADR) festhalten, korrigieren oder ablösen | `spine-spec-decide` |
| Prüfen, was eine Anforderung oder Änderung für die Architektur bedeutet | `spine-spec-impact` |
| Eine Idee ausprobieren und messen, ohne etwas zuzusagen (Experiment) | `spine-spec-explore` |
| Eine freigegebene Story bauen oder ihre Kriterien mit Tests belegen | `spine-build-code` |
| Build und Tests an spine anbinden | `spine-build-connect` |
| Fehler des Checks klären; prüfen, ob die Tests die Kriterien wirklich belegen | `spine-build-prove` |
| Einen Security-Test der eigenen Anwendung ganz durchlaufen | `spine-sec-run` |
| Die Angriffsfläche erfassen | `spine-sec-enum` |
| Die Scanner gegen die eigene Anwendung laufen lassen | `spine-sec-scan` |
| Einen Befund-Kandidaten bestätigen oder verwerfen | `spine-sec-verify` |
| Neue Ergebnisse der Scanner sichten | `spine-sec-triage` |
| Den Security-Bericht erstellen | `spine-sec-report` |
| Abnahmetests aus den Akzeptanzkriterien ableiten | `spine-accept-derive` |
| Einen Abnahmetest durch Personen begleiten | `spine-accept-guide` |
| Rote Ergebnisse eines Abnahmelaufs einordnen | `spine-accept-triage` |
| Befunde aus Abnahmeläufen in die Doku übernehmen | `spine-accept-transfer` |

**Branch.** Ändere auf dem Hauptzweig nichts. Lege vor der ersten Änderung an Doku, Tests oder Code einen eigenen Branch an, auch ohne Skill.

**Journal.** Musst du mitten in der Arbeit im Standard (`.spine/STANDARD.md`), in der Arbeitsweise oder in einem Skill nachlesen, weil dir eine Regel fehlte, halte es fest:
`python3 .spine/spine.pyz journal read "<Auslöser>" "<was du nachgelesen hast>" "<was bis dahin anders lief>"`. Sagt dir die Person, wie du allgemein arbeiten sollst (nicht, was du gerade tun sollst), halte die Anweisung sinngemäß fest, ohne Namen, IDs, Pfade oder Zitate aus dem Projekt:
`python3 .spine/spine.pyz journal instruction "<Anweisung>"`.
<!-- /generated -->

## Bauen und testen

```
mvn clean package -DskipTests                       # bauen ohne Tests
mvn clean test -pl blocpress-core                   # Tests eines Moduls
mvn clean test -pl blocpress-core -Dtest=ShowVariableTest -Dsurefire.failIfNoSpecifiedTests=false
mvn verify -pl blocpress-core,blocpress-render -DskipITs=false        # Integrationstests (Docker)
mvn package -pl blocpress-core,blocpress-render -Dquarkus.container-image.build=true -DskipTests
mvn verify -pl blocpress-e2e -Pload -Dload.image=flaechsig/blocpress-render:2.5.1 -Dload.cpus=1 -Dload.workers=1 -Dload.levels=1,4,16
```

Der Lasttest läuft nie im normalen Build, siehe `docs/guides/render-sizing.md`.
Voraussetzungen: `docs/02-constraints.md`.

## Konventionen im Code

- Java 21, schlanke Abhängigkeiten, öffentliche Schnittstellen stabil halten.
- JaCoCo verlangt im Modul core mindestens 70 % Abdeckung der Anweisungen; der erzeugte
  OpenAPI-Code (`api.*`, `model.*`) zählt nicht mit.
- Unit-Tests vergleichen gerenderte ODT-Inhalte über den Text aus dem XML
  (`ResourceUtil.extractOdtContent()`).
- Testvorlagen liegen unter `src/test/resources/` als `.odt` mit passender `.json`-Datei.
