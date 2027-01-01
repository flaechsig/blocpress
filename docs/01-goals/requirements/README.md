# Requirements

<!-- generated:index -->
Die Requirements: prüfbare Regeln in EARS, die ein Akzeptanzkriterium einer Story verfeinern oder eine Qualität festlegen, die kein Kriterium nennt. Jedes wird durch einen Test belegt, der seine ID trägt.

| REQ | Titel | Story | Status |
|---|---|---|---|
| [REQ-0001](REQ-0001.md) | Feld-Ersetzung aus JSON | [US-0001](../stories/US-0001.md) | umgesetzt |
| [REQ-0002](REQ-0002.md) | Bedingte Elemente per JEXL | [US-0002](../stories/US-0002.md) | umgesetzt |
| [REQ-0003](REQ-0003.md) | Schleifen über Array-Pfade | [US-0002](../stories/US-0002.md) | umgesetzt |
| [REQ-0004](REQ-0004.md) | Export nach PDF/RTF | — | abgelöst |
| [REQ-0005](REQ-0005.md) | Sprache der Vorlage hat Vorrang | [US-0033](../stories/US-0033.md) | umgesetzt |
| [REQ-0006](REQ-0006.md) | Einstellbare Ersatzsprache | [US-0033](../stories/US-0033.md) | umgesetzt |
| [REQ-0007](REQ-0007.md) | Kein stiller Rückfall auf das en-Format | [US-0033](../stories/US-0033.md) | umgesetzt |
| [REQ-0008](REQ-0008.md) | Optionale JWT-Absicherung der Render-API | [US-0007](../stories/US-0007.md) | abgelöst |
| [REQ-0009](REQ-0009.md) | Kein JWT-Betrieb ohne Schlüssel | [US-0007](../stories/US-0007.md) | abgelöst |
| [REQ-0010](REQ-0010.md) | Platzhalter und Bedingungen in Kopf- und Fußzeilen | [US-0035](../stories/US-0035.md) | umgesetzt |
| [REQ-0011](REQ-0011.md) | Textbausteine einbinden | [US-0032](../stories/US-0032.md) | umgesetzt |
| [REQ-0012](REQ-0012.md) | Export nach PDF/RTF (Konvertierung in core) | [US-0003](../stories/US-0003.md) | umgesetzt |
| [REQ-0013](REQ-0013.md) | Ablehnen mit Begründung | [US-0016](../stories/US-0016.md) | umgesetzt |
| [REQ-0014](REQ-0014.md) | Freigabe überträgt nach production | [US-0017](../stories/US-0017.md) | umgesetzt |
| [REQ-0015](REQ-0015.md) | Freigabe scheitert, wenn render nicht erreichbar ist | [US-0017](../stories/US-0017.md) | umgesetzt |
| [REQ-0016](REQ-0016.md) | Regressionslauf vergleicht mit der Baseline | [US-0018](../stories/US-0018.md) | umgesetzt |
| [REQ-0017](REQ-0017.md) | Ohne Baseline kein Fehler | [US-0018](../stories/US-0018.md) | umgesetzt |
| [REQ-0018](REQ-0018.md) | Bekannte Abweichungen ignorieren | [US-0018](../stories/US-0018.md) | umgesetzt |
| [REQ-0019](REQ-0019.md) | Alle Regressionstests auf einmal, Diff-PDF | [US-0018](../stories/US-0018.md) | umgesetzt |
| [REQ-0020](REQ-0020.md) | Ablaufdatum aus dem Review-Zyklus | [US-0019](../stories/US-0019.md) | umgesetzt |
| [REQ-0021](REQ-0021.md) | Fällige Reviews abrufen | [US-0019](../stories/US-0019.md) | umgesetzt |
| [REQ-0022](REQ-0022.md) | Abgelaufene Vorlagen sperren | [US-0019](../stories/US-0019.md) | umgesetzt |
| [REQ-0023](REQ-0023.md) | Ausmustern entfernt aus production | [US-0019](../stories/US-0019.md) | umgesetzt |
| [REQ-0024](REQ-0024.md) | Vorlage einreichen | [US-0016](../stories/US-0016.md) | umgesetzt |
| [REQ-0025](REQ-0025.md) | Determinismus beim Rendern | [US-0001](../stories/US-0001.md) | umgesetzt |
| [REQ-0026](REQ-0026.md) | Klare Validierungsmeldungen beim Hochladen | [US-0009](../stories/US-0009.md) | umgesetzt |
| [REQ-0027](REQ-0027.md) | Worker-Zahl aus dem CPU-Kontingent | [US-0037](../stories/US-0037.md) | umgesetzt |
| [REQ-0028](REQ-0028.md) | Schema beim Start migrieren | [US-0052](../stories/US-0052.md) | umgesetzt |
| [REQ-0029](REQ-0029.md) | WebDAV über das Studio | [US-0046](../stories/US-0046.md) | umgesetzt |
| [REQ-0030](REQ-0030.md) | Suchindex folgt jeder Änderung | [US-0043](../stories/US-0043.md) | umgesetzt |
| [REQ-0031](REQ-0031.md) | Überschriften, Kopf- und Fußzeilen durchsuchbar | [US-0043](../stories/US-0043.md) | umgesetzt |
| [REQ-0032](REQ-0032.md) | Index neu aufbauen | [US-0043](../stories/US-0043.md) | umgesetzt |
| [REQ-0033](REQ-0033.md) | Bausteine einbinden per Name | [US-0060](../stories/US-0060.md) | umgesetzt |
| [REQ-0034](REQ-0034.md) | Unbekannte Bausteine abweisen | [US-0060](../stories/US-0060.md) | umgesetzt |
| [REQ-0035](REQ-0035.md) | Mitgeschickte Vorlagen ohne Bausteine | [US-0060](../stories/US-0060.md) | umgesetzt |
| [REQ-0036](REQ-0036.md) | Vorlage und Baustein unterscheiden | [US-0060](../stories/US-0060.md) | umgesetzt |
| [REQ-0037](REQ-0037.md) | Versionen behalten | [US-0061](../stories/US-0061.md) | umgesetzt |
| [REQ-0038](REQ-0038.md) | Gültige Version auch im Cache | [US-0061](../stories/US-0061.md) | umgesetzt |
| [REQ-0039](REQ-0039.md) | Name eindeutig über die Typen | [US-0061](../stories/US-0061.md) | umgesetzt |
| [REQ-0040](REQ-0040.md) | Eine gültige Version je Zeitpunkt | [US-0061](../stories/US-0061.md) | umgesetzt |
| [REQ-0041](REQ-0041.md) | Kein Rückdatieren | [US-0061](../stories/US-0061.md) | umgesetzt |
| [REQ-0042](REQ-0042.md) | Ein Entwurf je Name | [US-0061](../stories/US-0061.md) | umgesetzt |
| [REQ-0043](REQ-0043.md) | Konflikte bei der Migration melden | [US-0061](../stories/US-0061.md) | umgesetzt |
| [REQ-0044](REQ-0044.md) | WebDAV-Pfade für Entwurf und Freigabe | [US-0062](../stories/US-0062.md) | umgesetzt |
| [REQ-0045](REQ-0045.md) | Vorschau mit Bausteinen | [US-0062](../stories/US-0062.md) | umgesetzt |
| [REQ-0046](REQ-0046.md) | Vorlage nur mit freigegebenen Bausteinen | [US-0063](../stories/US-0063.md) | vorgeschlagen |
| [REQ-0047](REQ-0047.md) | Verwendung eines Bausteins zeigen | [US-0063](../stories/US-0063.md) | vorgeschlagen |
| [REQ-0048](REQ-0048.md) | Baustein nur mit bestandenen Regressionstests | [US-0063](../stories/US-0063.md) | vorgeschlagen |
| [REQ-0049](REQ-0049.md) | Genutzte Bausteine nicht zurückziehen | [US-0063](../stories/US-0063.md) | vorgeschlagen |
| [REQ-0050](REQ-0050.md) | Images laufen ohne root | [US-0058](../stories/US-0058.md) | umgesetzt |
| [REQ-0051](REQ-0051.md) | Restriktiver securityContext | [US-0058](../stories/US-0058.md) | umgesetzt |
| [REQ-0052](REQ-0052.md) | Schreibgeschütztes Dateisystem | [US-0058](../stories/US-0058.md) | umgesetzt |
| [REQ-0053](REQ-0053.md) | Kein eingebauter Schlüssel im Quickstart | [US-0057](../stories/US-0057.md) | umgesetzt |
| [REQ-0054](REQ-0054.md) | Import nur für Reviewer bei eingeschalteter Absicherung | [US-0054](../stories/US-0054.md) | abgelöst |
| [REQ-0055](REQ-0055.md) | Import ohne Absicherung bleibt offen | [US-0054](../stories/US-0054.md) | abgelöst |
| [REQ-0056](REQ-0056.md) | Workbench reicht das Token durch | [US-0054](../stories/US-0054.md) | umgesetzt |
| [REQ-0057](REQ-0057.md) | Oberfläche schickt das Token beim Statuswechsel | [US-0054](../stories/US-0054.md) | umgesetzt |
| [REQ-0058](REQ-0058.md) | Token bei Vorschau und Regression durchreichen | [US-0044](../stories/US-0044.md) | umgesetzt |
| [REQ-0059](REQ-0059.md) | Oberfläche schickt das Token bei Vorschau und Regression | [US-0044](../stories/US-0044.md) | umgesetzt |
| [REQ-0060](REQ-0060.md) | Ausmustern scheitert, wenn render nicht entfernt | [US-0042](../stories/US-0042.md) | umgesetzt |
| [REQ-0061](REQ-0061.md) | Freigegebene Vorlagen nicht löschen | [US-0042](../stories/US-0042.md) | umgesetzt |
| [REQ-0062](REQ-0062.md) | Keine Rückstufung freigegebener Versionen | [US-0042](../stories/US-0042.md) | umgesetzt |
| [REQ-0063](REQ-0063.md) | Änderungen in production wirken sofort auf allen Instanzen | [US-0041](../stories/US-0041.md) | umgesetzt |
| [REQ-0064](REQ-0064.md) | Nicht vor eine künftige Version freigeben | [US-0061](../stories/US-0061.md) | umgesetzt |
| [REQ-0065](REQ-0065.md) | nosniff und kein Einbetten | [US-0064](../stories/US-0064.md) | umgesetzt |
| [REQ-0066](REQ-0066.md) | Content-Security-Policy | [US-0064](../stories/US-0064.md) | umgesetzt |
| [REQ-0067](REQ-0067.md) | nosniff in render | [US-0064](../stories/US-0064.md) | umgesetzt |
| [REQ-0068](REQ-0068.md) | Engine ohne Datenbank | [US-0065](../stories/US-0065.md) | umgesetzt |
| [REQ-0069](REQ-0069.md) | DB-Pfade im Engine-Modus abweisen | [US-0065](../stories/US-0065.md) | umgesetzt |
| [REQ-0070](REQ-0070.md) | Keine Scheduler und kein DB-Healthcheck im Engine-Modus | [US-0065](../stories/US-0065.md) | umgesetzt |
| [REQ-0071](REQ-0071.md) | Engine startet nicht ohne Schlüssel-Hash | [US-0066](../stories/US-0066.md) | abgelöst |
| [REQ-0072](REQ-0072.md) | Engine prüft den API-Schlüssel | [US-0066](../stories/US-0066.md) | abgelöst |
| [REQ-0073](REQ-0073.md) | Zeitkonstanter Vergleich | [US-0066](../stories/US-0066.md) | abgelöst |
| [REQ-0074](REQ-0074.md) | Hilfsbefehl für Schlüssel und Hash | [US-0066](../stories/US-0066.md) | abgelöst |
| [REQ-0075](REQ-0075.md) | Voller Modus nur mit gültigem Token | — | abgelöst |
| [REQ-0076](REQ-0076.md) | Voller Modus startet nicht ohne Issuer | [US-0067](../stories/US-0067.md) | vorgeschlagen |
| [REQ-0077](REQ-0077.md) | Import und Löschen nur für Reviewer | [US-0067](../stories/US-0067.md) | vorgeschlagen |
| [REQ-0078](REQ-0078.md) | Workbench prüft das Token | — | abgelöst |
| [REQ-0079](REQ-0079.md) | Job-Ergebnisse nur für den Einreicher | [US-0067](../stories/US-0067.md) | vorgeschlagen |
| [REQ-0080](REQ-0080.md) | Wer hat importiert | [US-0068](../stories/US-0068.md) | vorgeschlagen |
| [REQ-0081](REQ-0081.md) | Quickstart erzeugt Schlüssel und Bootstrap-Token | [US-0069](../stories/US-0069.md) | vorgeschlagen |
| [REQ-0082](REQ-0082.md) | Quickstart stellt Tokens aus | [US-0069](../stories/US-0069.md) | vorgeschlagen |
| [REQ-0083](REQ-0083.md) | Kein Bootstrap mit eigenem Issuer | [US-0069](../stories/US-0069.md) | vorgeschlagen |
| [REQ-0084](REQ-0084.md) | WebDAV-Sitzung anlegen | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0085](REQ-0085.md) | Sitzungskennung nur als Hash | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0086](REQ-0086.md) | Zugriff über den Sitzungspfad | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0087](REQ-0087.md) | Ungültige Sitzung ohne Passwortdialog | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0088](REQ-0088.md) | Sitzung widerrufen | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0089](REQ-0089.md) | Widerruf beim Abmelden | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0090](REQ-0090.md) | Sitzungspfad beim Speichern entfernen | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0091](REQ-0091.md) | Sitzungspfad beim Ausliefern einsetzen | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0092](REQ-0092.md) | Autor einer WebDAV-Änderung | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0093](REQ-0093.md) | Sitzungskennung nicht ins Log | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0094](REQ-0094.md) | In LibreOffice öffnen | [US-0070](../stories/US-0070.md) | vorgeschlagen |
| [REQ-0095](REQ-0095.md) | Voller Modus nur mit gültigem Token, API-Beschreibung frei | [US-0067](../stories/US-0067.md) | vorgeschlagen |
| [REQ-0096](REQ-0096.md) | Workbench prüft das Token, mit Ausnahmen | [US-0067](../stories/US-0067.md) | vorgeschlagen |
| [REQ-0097](REQ-0097.md) | Tabellen-Schleifen in linearer Zeit | [US-0071](../stories/US-0071.md) | umgesetzt |
| [REQ-0098](REQ-0098.md) | Instanzen beim Start | [US-0072](../stories/US-0072.md) | umgesetzt |
| [REQ-0099](REQ-0099.md) | Konvertieren in der laufenden Instanz | [US-0072](../stories/US-0072.md) | umgesetzt |
| [REQ-0100](REQ-0100.md) | Zeitlimit ohne Fortschritt | [US-0072](../stories/US-0072.md) | umgesetzt |
| [REQ-0101](REQ-0101.md) | Instanz ersetzen nach Nutzung oder Speicher | [US-0072](../stories/US-0072.md) | umgesetzt |
| [REQ-0102](REQ-0102.md) | Abgestürzte Instanz ersetzen | [US-0072](../stories/US-0072.md) | umgesetzt |
| [REQ-0103](REQ-0103.md) | Worker auch nach Speicher | [US-0072](../stories/US-0072.md) | umgesetzt |
| [REQ-0104](REQ-0104.md) | Höchstdauer einer Konvertierung | [US-0072](../stories/US-0072.md) | umgesetzt |
| [REQ-0105](REQ-0105.md) | API-Beschreibung vollständig | [US-0073](../stories/US-0073.md) | vorgeschlagen |
| [REQ-0106](REQ-0106.md) | Ressourcen implementieren die erzeugten Interfaces | [US-0073](../stories/US-0073.md) | vorgeschlagen |
| [REQ-0107](REQ-0107.md) | JSON-Variante auf eigenem Pfad | [US-0073](../stories/US-0073.md) | vorgeschlagen |
| [REQ-0108](REQ-0108.md) | Multipart-Variante nur Multipart | [US-0073](../stories/US-0073.md) | vorgeschlagen |
| [REQ-0109](REQ-0109.md) | Engine startet nicht ohne Client oder Issuer | [US-0074](../stories/US-0074.md) | vorgeschlagen |
| [REQ-0110](REQ-0110.md) | Engine nur für benannte Clients oder mit Token | [US-0074](../stories/US-0074.md) | vorgeschlagen |
| [REQ-0111](REQ-0111.md) | Zeitkonstanter Vergleich der Geheimnisse | [US-0074](../stories/US-0074.md) | vorgeschlagen |
| [REQ-0112](REQ-0112.md) | Client-Name als Subjekt | [US-0074](../stories/US-0074.md) | vorgeschlagen |
| [REQ-0113](REQ-0113.md) | Hilfsbefehl für Clients | [US-0074](../stories/US-0074.md) | vorgeschlagen |
| [REQ-0114](REQ-0114.md) | Auftragsliste lädt nur die angefragte Seite | [US-0045](../stories/US-0045.md) | vorgeschlagen |
<!-- /generated -->
