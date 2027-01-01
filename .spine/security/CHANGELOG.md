# Changelog

What changed in what security delivers to projects. The newest version comes first; entries
up to 0.10 are in German.

## From spine 0.26 on

- **Delivered with spine** (hub ADR-0044). security comes with the one installation of spine,
  in `.spine/security/`, at the version of spine. A project uses it once `security` is named
  under `modules` in `.spine/PROFILE.md`; `python3 .spine/spine.pyz modules` then sets up the
  skills `spine-sec-*`, the manifest and the `.gitignore` of `logs/` and `certs/`. Later
  changes are listed in the changelog of spine.

## 0.11

- **A command line that does nothing unexpected** (REQ-0011, REQ-0012). `security.py pre-push`
  called by hand checks HEAD and no longer waits for input from Git; only the hook, which gets
  name and URL of the remote, reads the refs. `-h`, `--help`, an unknown command or extra
  arguments print the usage and change nothing; before, `install-hook --help` installed the hook.
- **English, and the project's language in the project** (hub ADR-0040, REQ-0008 to REQ-0010).
  `security.py`, the skills, the standard and the finding template are English. What security
  writes into a project follows `language` in `.spine/PROFILE.md`: the sections of a finding
  (German: `Was`, `Reproduktion`, `Auswirkung`, `Maßnahme`; English: `What`, `Reproduction`,
  `Impact`, `Remedy`), the template of `new` and the report. Other languages get English.
  Existing findings of a German project stay valid.
- **Downloaded from the repository spine** (hub ADR-0039, REQ-0006). Install and update with
  `curl -fsSL https://github.com/flaechsig/spine/archive/refs/heads/dist-security.tar.gz | tar -xz --strip-components=1`;
  `security.py version` checks there and names this line when a newer version exists. Releases
  are tagged `security/v<version>`.
- **New name and folder** (ADR-0012, hub ADR-0038). secspine is now security, the spoke for
  security of the spine family. It installs to `.spine/security/` (tool `security.py`, standard,
  template); its skills are named `spine-sec-*`, its manifest `.spine/spokes/security.yaml`, its
  commits carry `Spoke: security`. `security.py install-hook` moves a hook with the old line
  `.secspine/secspine.py` to the new path. `spine-update` removes `.secspine/` and `secspine-*`
  once security is installed.

## 0.10

An der Nabe angemeldet (ADR-0011, braucht docspine ab 0.24). Die Installation liefert
`.spine/spokes/secspine.yaml`: Präfix `SEC`, Feld `publish`, Wert `info` für `severity` und der
Schreibbereich. `secspine-report` vergibt Nummern mit `next-id SEC`, liest Risiken mit
`query risk`, übernimmt die Schwere eines bestätigten Funds unverändert und committet seine
Änderungen an `docs/` selbst mit `Spoke: secspine`; Stories zur Behebung in einem eigenen Commit
ohne diese Zeile.

## 0.9

Offene Lücken nicht veröffentlichen (ADR-0009). Arbeitsweise: Bei öffentlichem Hauptzweig
bleiben offene `SEC-` mit ihren Stories auf dem Security-Branch, Fix-Branches zweigen davon ab,
nach `main` geht alles, wenn die `SEC-` behoben sind. Notbremse: `secspine.py pre-push`
verweigert einen Push, dessen Stand ein offenes `SEC-` ohne `publish: <Datum>` enthält;
`secspine.py install-hook` richtet ihn als Git-Hook ein (ergänzt einen vorhandenen Hook, setzt
kein `core.hooksPath`). `secspine-run` bietet das beim ersten offenen `SEC-` an.


## 0.8

Im spine-Modus gelten die Regeln von docspine (ADR-0008). Ab docspine 0.21 legt
`secspine-report` je bestätigtem Fund ein `docs/11-risks/SEC-NNNN.md` an, statt eine
Tabellenzeile zu schreiben; Stories nennen ihr Risiko in `addresses`, Verweise von Hand und
„behoben am …“ entfallen. Ein `R-`, das sich als Security-Thema herausstellt, wird durch ein
`SEC-` abgelöst. Ältere spine-Versionen behalten die Tabelle als Übergang. `secspine-run`
zählt offene `SEC-`Risiken und die Stories dazu als offene Lücken vor Merge und Push.


## 0.7

`secspine-run` arbeitet auf einem eigenen `security/<datum>`-Branch und schließt ihn am Ende
sichtbarkeits-bewusst: privat/ohne Remote per --no-ff mergen, bei öffentlichem Hauptzweig mit
offenen Funden auf dem Branch belassen (kein Offenlegen). Nie pushen ohne Zustimmung (US-0014).


## 0.6

Neuer Skill `secspine-run`: Standardlauf Scan → Verifikation → Bericht ohne Rückfrage, Halt
erst vor der Dokumentations-Frage. Kandidaten werden schadensfrei aus der Analyse verifiziert;
aktive Nachweise werden markiert statt blind ausgeführt und am Ende gemeldet (US-0014). Der
spine-Modus gleicht Funde mit schon dokumentierten Risiken ab, statt sie doppelt zu führen.


## 0.5

`secspine.py version` zeigt die installierte Version und prüft über den dist-Zweig auf
Updates (nur Python-stdlib, offline-sicher). Erster Teil von US-0007.


## 0.4

spine-Modus (US-0012): `secspine-report` destilliert bestätigte Funde nach Freigabe in
arc42 Kapitel 11 (eigener Abschnitt, Präfix `SEC-`, Status-Spalte), legt Aufträge als Stories
im Epic `E-SECURITY` an und verlinkt beidseitig; behobene Einträge bleiben erhalten.
Installer schützt `logs/` und `certs/` per mitgeliefertem `.gitignore` (auch beim curl-Install).


## 0.3.1

Fix: `render` legt den Ordner `security-review/` an, falls er fehlt (vorher Absturz,
wenn noch kein Befund angelegt war).


## 0.3

Engagement-Ablage mit englischen Namen (spine-Konvention: Namen englisch, Inhalt in
Projektsprache): Ordner `security-review/` mit `scope.md`, `enumeration.md`, dem generierten
`report.md` und den Befund-Dateien `F-NN.md` in einem Ordner. Das Prüfwerkzeug erkennt
Befunde am ID-Muster. Ersetzt `befunde/` mit `00_scope.md`/`06_bericht.md`.


## 0.2

Portscan standardmäßig mit naabu (MIT) statt nmap; nmap bleibt optional für die
Versionserkennung (ADR-0006). Hintergrund: nmaps NPSL schränkt die kommerzielle Nutzung ein,
secspine ist 0BSD. enum-Skill und Scanner-Flotte im Standard nennen naabu zuerst.

## 0.1

Erste ausgelieferte Fassung. Enthält die Befund-Kette (`STANDARD.md`,
`finding-template.md`), das Prüfwerkzeug `secspine.py` (nur Python-Standardbibliothek)
und die Phasen-Skills `secspine-enum`, `secspine-scan`, `secspine-verify`,
`secspine-triage`, `secspine-report`.
