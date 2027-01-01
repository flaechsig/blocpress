<!-- spine 0.74 · from standard/en/README.md · übersetzt, nicht von Hand editieren -->

# Dokumentation nach spine

Diese Dokumentation ist in Anlehnung an [arc42](https://arc42.org) aufgebaut und wird
mit [docspine](https://github.com/flaechsig/docspine) geführt, kurz spine (so heißen der
Ordner `.spine/`, das Prüfwerkzeug und die Skills `spine-*`): Anforderungen, Architektur
und Entscheidungen bilden **ein Dokument**, verteilt auf viele kleine Dateien, verbunden
über feste IDs und von einem Prüfwerkzeug kontrolliert. Die Dokumentation ist das Rückgrat
der Entwicklung: Tests weisen Requirements nach, und der Build prüft, dass Doku und Code
übereinstimmen. Diese Seite erklärt den Aufbau und die Arbeitsweise. Was im Einzelnen gilt, steht in
`.spine/STANDARD.md`, die Werte dieses Projekts in `.spine/PROFILE.md`.

- **Worum es geht:** [Vision](01-goals/vision.md)
- **Wo es steht:** [Epics, Stories und ihr Status](01-goals/README.md)

## Aufbau

Die Dokumentation ist **ein Dokument**, angelehnt an die zwölf Kapitel von
[arc42](https://arc42.org). Kapitel 1 enthält zusätzlich die ganze Spezifikation,
damit Anforderungen und Architektur nicht in zwei Dokumenten auseinanderlaufen.
Kapitel 9 besteht aus den einzelnen Entscheidungen, Kapitel 10 wird erzeugt, und ein
Kapitel existiert erst, wenn es Inhalt hat.

| Kapitel | Inhalt |
|---|---|
| 1 Ziele | Vision, Epics, Stories und Requirements, Experimente; Übersicht mit Status |
| 2 Randbedingungen | was von außen feststeht: Technik, Normen, Organisation |
| 3 Kontext | Nachbarsysteme und Nutzer |
| 4 Strategie | der grundlegende Lösungsansatz |
| 5 Bausteine | die Teile des Systems, ein Baustein je Datei |
| 6 Laufzeit | wie die Teile zusammenwirken, ein Szenario je Datei |
| 7 Verteilung | wo was läuft |
| 8 Konzepte | fachliche und technische Konzepte, die übergreifend gelten |
| 9 Entscheidungen | Architekturentscheidungen (ADRs) |
| 10 Qualität | Qualitätsanforderungen, generiert |
| 11 Risiken | Risiken und technische Schulden |
| 12 Glossar | Begriffe |

Ordner, Dateinamen und Metadaten sind englisch, die Inhalte stehen in der
Projektsprache. Die genaue Gliederung steht in `.spine/STANDARD.md`, Abschnitt 2.1.

## Steuernde Dateien

Neben den Inhalten steuern einige Dateien, wie mit der Dokumentation gearbeitet wird:
die Regeln (`STANDARD.md`), die Werte dieses Projekts (`PROFILE.md`), der Einstieg für
KI-Agenten (`AGENTS.md`) und die Skills. Einige davon kommen aus spine und werden im
Projekt nicht geändert. Welche, und warum, steht in `.spine/STANDARD.md`,
Abschnitt 2.2.

## Wie die Teile zusammenhängen

```mermaid
flowchart LR
    V[Vision] --> E[Epic] --> S[Story] --> R[Requirement]
    T[Test] --> R
    RS[Laufzeitszenario] --> S
    B["Baustein<br/>(über den Code-Pfad)"] --> R
    A["ADR<br/>(Entscheidung → prüfbare Folge)"] --> B
```

- Jede Aussage hat **genau eine Quelldatei**. Andere Stellen verweisen über die ID oder
  blenden den Inhalt in einem generierten Bereich ein (`<!-- generated:… -->`). Solche
  Bereiche nie von Hand ändern.
- **IDs sind unveränderlich.** Ändert sich eine Anforderung inhaltlich, entsteht eine
  neue, und die alte wird abgelöst.
- **Ob etwas umgesetzt ist, entscheidet das Prüfwerkzeug**, nicht ein Mensch und nicht
  eine KI: Ein Requirement gilt als umgesetzt, wenn ein Test oder ein Beleg es nachweist.

## Arbeitsweise

Die Arbeit läuft als Kreislauf. Jeder Schritt hat einen Skill (`spine-*`), der durch ihn
führt. Die Skills folgen dem offenen Agent-Skills-Standard und funktionieren mit
verschiedenen KI-Werkzeugen. Ohne Skills geht es genauso, die Regeln stehen in
`.spine/STANDARD.md`.

```mermaid
flowchart TD
    start([Start: Vision]) --> req["Anfordern<br/>Epic · Story · Kriterien"]
    req --> imp{"Wirkung auf die<br/>Architektur?"}
    imp -- Entscheidung fällig --> dec["Entscheiden<br/>ADR"]
    imp -- Kapitel betroffen --> arch["Architektur<br/>nachziehen"]
    imp -- keine Wirkung --> rel
    dec --> rel
    arch --> rel
    rel["Freigeben<br/>Story open → planned"] --> build["Umsetzen<br/>Code · Test · Status"]
    build --> prove["Nachweisen<br/>prüft der Test wirklich<br/>die Anforderung?"]
    prove --> chk{"Prüfung OK?"}
    chk -- ja --> req
    chk -- nein --> build
    build -. Lücke entdeckt .-> req
```

| Schritt | Was passiert | Skill |
|---|---|---|
| **Start** | Aus einer ersten Beschreibung entstehen Vision, Themen und Randbedingungen. Offenes bleibt als Frage stehen. | `spine-init` |
| **Anfordern** | Ein Bedürfnis wird zu einer Story mit Akzeptanzkriterien: wer, was, warum, woran prüfbar. Ein Requirement kommt nur hinzu, wo es ein Kriterium mit einer Regel, einer Zahl oder einer Grenze verfeinert. | `spine-spec-require` |
| **Ausprobieren** | Eine noch nicht entschiedene Idee wird als Experiment ausprobiert und gemessen, auf einem Branch `explore/<thema>`: Hypothese, Messung, Urteil. Zugesagt wird damit nichts; eine bestätigte Idee wird zu einem Kriterium oder Requirement, das sich auf das Experiment stützt, von einer widerlegten bleibt nur das Experiment. | `spine-spec-explore` |
| **Wirkung prüfen** | Muss die Architektur etwas berücksichtigen, ändern oder entscheiden? | `spine-spec-impact` |
| **Entscheiden** | Eine fällige Entscheidung wird mit Alternativen und Begründung festgehalten. | `spine-spec-decide` |
| **Freigeben** | Eine beschriebene Story wird zum Bau freigegeben (`open` → `planned`), mit ihren Kriterien und den Requirements, die sie verfeinern. Das entscheidet ein Mensch. | `spine-spec-require` |
| **Umsetzen** | Code und Test entstehen für eine freigegebene Story; jeder Test trägt die ID des Kriteriums (`US-0012 AC-3`) oder des Requirements, das er nachweist. Sind sie grün, wechselt der Status. | `spine-build-code` |
| **Nachweisen** | Prüft der Test wirklich, was das Kriterium oder das Requirement fordert, oder trägt er nur die ID? | `spine-build-prove` |

Die Skills kommen aus der Nabe und aus den Speichen, die das Projekt nutzt (`modules` in
`.spine/PROFILE.md`): standardmäßig Spezifikation (`spine-spec-*`) und Umsetzung
(`spine-build-*`), dazu Security (`spine-sec-*`) und Abnahme (`spine-accept-*`), wo das
Projekt sie braucht. Installiert sind alle in `.spine/`; für den Agenten eingerichtet sind
nur die genutzten. Ein Skill darf eine weitere Speiche vorschlagen; hinzu kommt sie erst,
wenn ein Mensch zustimmt.

Spezifizieren und Bauen sind getrennt: Die Schritte der Spezifikation schreiben nie
Code, und gebaut wird erst nach einer Freigabe. Man kann sich erst durch die ganze
Spezifikation arbeiten und später bauen, oder jede Story gleich freigeben und
umsetzen.

Vier Regeln gelten in jedem Schritt:

- **Der Mensch sagt, was gilt.** Skills und KIs schlagen vor, geschrieben wird nach
  Freigabe.
- **Nichts erfinden.** Was niemand weiß, bleibt `UNKNOWN` mit der offenen Frage dazu.
- **Lücken führen zurück.** Zeigt sich beim Umsetzen, dass eine Anforderung fehlt oder
  die Architektur nicht trägt, geht es zurück zum passenden Schritt, statt die Lücke im
  Code zu überbrücken.
- **Jede Änderung auf einem eigenen Branch.** In den Hauptzweig zusammengeführt wird erst,
  wenn die Prüfung `OK` meldet. Erst dort werden IDs endgültig; so kann ein kleines Team
  parallel arbeiten (`.spine/specification/METHOD.md`, Abschnitt 2.7). Mehrere Sitzungen auf
  einem Rechner arbeiten genauso, jede in einem eigenen Arbeitsverzeichnis; `next-id` vergibt
  Nummern, die noch keine von ihnen nutzt.

## Status und Nachweis

Eine Story durchläuft diese Zustände. Ein Mensch gibt sie frei, das Bauen bringt sie weiter,
und die Prüfung bestätigt `verified` anhand der Testergebnisse.

```mermaid
stateDiagram-v2
    [*] --> open: beschrieben
    open --> planned: freigegeben (Mensch)
    planned --> in_progress: erster Teil gebaut
    planned --> verified: in einer Änderung gebaut
    open --> in_progress
    in_progress --> verified: jedes Kriterium im Gate belegt
    verified --> validated: jedes Kriterium in der Abnahme belegt
    verified --> in_progress: Nachweis bricht
    in_progress: in-progress
```

`superseded` und `retired` sind endgültig. Ein Requirement verfeinert ein
Akzeptanzkriterium und wird mit seiner Story freigegeben:

```mermaid
stateDiagram-v2
    [*] --> proposed: beschrieben
    proposed --> planned: mit seiner Story freigegeben
    planned --> implemented: Test besteht
    implemented --> planned: Nachweis bricht
    proposed --> rejected
    proposed --> superseded
    planned --> superseded
    implemented --> superseded: abgelöst (Requirement oder ADR)
```

Ein Akzeptanzkriterium hat keinen Status, den jemand setzt. Die Tabelle der Kriterien in
jeder Story zeigt, wie jedes belegt ist, bei jedem Lauf von `render` aus den
Testergebnissen abgeleitet:

| Anzeige | Bedeutung |
|---|---|
| ✅ belegt | ein eigener Test (`US-NNNN AC-n: …`) besteht und keiner schlägt fehl, jedes Requirement, das es verfeinert, ist umgesetzt und besteht, und es selbst oder eines dieser Requirements hat einen bestandenen Systemtest |
| ❌ fehlgeschlagen | ein eigener Test oder einer eines verfeinernden Requirements schlägt fehl |
| ⚠️ ohne Systemtest | alles besteht, aber nur Tests der Teile dahinter: weder das Kriterium noch ein verfeinerndes Requirement hat einen bestandenen Test, der das System von außen bedient |
| — ohne Test | weder ein eigener Test noch ein verfeinerndes Requirement belegt es |

Das **Gate** ist die Schranke vor dem Zusammenführen: der Build mit seinen Tests und die
Prüfung. Was dort belegt ist, macht eine Story `verified`: richtig gebaut. Die **Abnahme**
prüft an einer laufenden Umgebung, ob das Ergebnis seinen Zweck erfüllt: das Richtige gebaut;
sie macht eine Story `validated`. Die Spalte erscheint nur in Projekten mit Abnahme. Sie sagt
auch, wie ein Kriterium dort belegt wurde, `· manuell` (das Urteil eines Menschen, etwa in einem
begleiteten Abnahmetest), `· automatisiert` oder `· manuell + automatisiert`, und verlinkt das
Protokoll hinter dem Urteil. Hat sich der Text eines Kriteriums nach einem Urteil geändert,
zählt das Urteil nicht mehr, und die Zelle zeigt ⚠️ Text geändert: Ein neuer Inhalt bekommt
eine neue ID, eine berichtigte Formulierung ein erneuertes Urteil. Welche Teststufen ein
Projekt hat, welches Werkzeug jede ausführt und was im Gate zählt, ist seine Teststrategie, ein
Konzept in Kapitel 8 (`docs/08-concepts/`).

Wer das Prüfwerkzeug in einen Build einbinden oder ein bestehendes Projekt übernehmen will,
findet Anleitung und Installation auf der [spine-Seite](https://github.com/flaechsig/docspine).

## Dank

spine erfindet wenig neu, sondern verbindet bewährte Arbeiten:

- **[arc42](https://arc42.org)** von Gernot Starke und Peter Hruschka: die Gliederung
  dieses Dokuments und der Gedanke, Architektur pragmatisch und schrittweise zu
  dokumentieren.
- **[IREB](https://www.ireb.org)** (International Requirements Engineering Board) mit
  dem CPRE-Lehrplan: die Begriffe und Grundsätze des Requirements Engineering, auf
  denen Vision, Story und Requirement aufbauen.
- **[EARS](https://alistairmavin.com/ears/)** (Easy Approach to Requirements Syntax) von
  Alistair Mavin und Kollegen: der Satzbau, der Anforderungen eindeutig und prüfbar macht.
- **[Architecture Decision Records](https://adr.github.io)**, beschrieben von Michael
  Nygard: Entscheidungen samt Begründung festhalten und nie umschreiben, nur ablösen.
- **[ISTQB](https://www.istqb.org)** (International Software Testing Qualifications Board)
  mit dem Foundation-Level-Lehrplan: die Begriffe Testbasis, Testbedingung, Teststufe,
  Verifizierung und Validierung.
- **[Mermaid](https://mermaid.js.org)** von Knut Sveidqvist und der Community:
  Diagramme als Text.
- **[Agent Skills](https://agentskills.io)**, von Anthropic als offener Standard
  veröffentlicht, und **[AGENTS.md](https://agents.md)**: werkzeugübergreifende Wege,
  KI-Agenten Abläufe und Einstieg mitzugeben.
- Die **Docs-as-Code**-Bewegung: Dokumentation wie Code im Repo führen, prüfen und
  versionieren.
