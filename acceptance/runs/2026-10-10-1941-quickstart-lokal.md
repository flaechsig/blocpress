Ergebnis: rot, 0 von 6 Akzeptanzkriterien bestätigt

- Zeitpunkt: 2026-10-10 19:41
- Versionsstand: 2.7.1
- Umgebung: quickstart-lokal

| Akzeptanzkriterium | Ergebnis | Testfall |
|---|---|---|
| US-0017 AC-1 | Fehler (wiederholt: 2×) | US-0017 AC-1: Nach der Freigabe erzeugt render ein Dokument |
| US-0017 AC-2 | Fehler (wiederholt: 2×) | US-0017 AC-2: Das Dokument entspricht der freigegebenen Fassung |
| US-0017 AC-3 | Akzeptanzkriterium unklar |  |
| US-0017 AC-4 | nicht ausführbar (nicht gelaufen) | US-0017 AC-4: Freigabe scheitert, wenn render nicht erreichbar ist |
| US-0017 AC-5 | nicht ausführbar (nicht gelaufen) | US-0017 AC-5: Nach gescheiterter Freigabe bleibt die Vorlage eingereicht |
| US-0017 AC-6 | Akzeptanzkriterium unklar |  |

## Einordnung

| Akzeptanzkriterium | Einordnung | Beleg | freigegeben |
|---|---|---|---|
| US-0017 AC-1 | Umgebung | PUT /api/workbench/templates/{id}/status antwortete in allen drei Versuchen 503 statt 200, weil render im Container während des ganzen Laufs von außen angehalten war (`docker exec bp-acc pkill -STOP -f /app/render/application`); v2.7.1 enthält die Umsetzung von REQ-0014 (Commit 25dde27). | 2026-10-10 |
| US-0017 AC-2 | Umgebung | Gleiche Ursache: Die Freigabe antwortete 503 statt 200, weil render angehalten war; der Vergleich mit der freigegebenen Fassung wurde nie erreicht. | 2026-10-10 |
