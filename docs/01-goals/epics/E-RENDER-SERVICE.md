---
id: E-RENDER-SERVICE
title: Render-Service (REST-API, Auth, Jobs)
derived_from: product-backlog.adoc:25-97 legacy (git history) (Epic 1, ohne TF-5/TI-3)
---

## E-RENDER-SERVICE — der Render-Service als Produkt-API

`blocpress-render` macht die Pipeline als REST-Dienst nutzbar: synchron mit
mitgeschickter Vorlage, synchron per Vorlagenname aus der Produktionsdatenbank
und asynchron über eine Job-Queue — abgesichert per JWT.

**Warum.** Der Render-Service ist laut Altbestand die *einzige öffentlich
exponierte API* des Systems. Alles, was Fachanwendungen von blocpress sehen,
läuft hier durch — deshalb gehören Schnittstelle, Authentifizierung und
Lastverhalten (Großdokumente, Batch-Läufe) in ein gemeinsames Thema.

## Stories

<!-- generated:stories -->
- [US-0004](../stories/US-0004.md) — Dokument synchron per REST rendern
- [US-0005](../stories/US-0005.md) — Freigegebene Vorlage per Name rendern (versioniert)
- [US-0006](../stories/US-0006.md) — Asynchron rendern über eine Job-Queue
- [US-0007](../stories/US-0007.md) — Render-API optional per JWT absichern
- [US-0038](../stories/US-0038.md) — Fehlerpfade und Dashboard von render testen
- [US-0041](../stories/US-0041.md) — Abgelaufene und ausgemusterte Vorlagen sofort sperren
- [US-0045](../stories/US-0045.md) — Asynchrone Aufträge und Dashboard robust machen
- [US-0065](../stories/US-0065.md) — render ohne Datenbank als Engine betreiben
- [US-0072](../stories/US-0072.md) — Warme LibreOffice-Instanzen in render
- [US-0073](../stories/US-0073.md) — REST-API von render aus openapi.yml
<!-- /generated -->

## Requirements

<!-- generated:requirements -->
| REQ | Statement | Status |
|---|---|---|
| [REQ-0063](../requirements/REQ-0063.md) | WHEN the production store changes, the render service shall use the changed state for the next rendering, regardless of which instance made the change. | umgesetzt |
| [REQ-0068](../requirements/REQ-0068.md) | WHERE the render service runs in engine mode, the render service shall start and render templates sent with the request without a database. | umgesetzt |
| [REQ-0069](../requirements/REQ-0069.md) | WHERE the render service runs in engine mode, IF a request targets rendering by name, jobs, the dashboard or the import, THEN the render service shall reject it with HTTP 404 and a message that names the mode, without internal details. | umgesetzt |
| [REQ-0070](../requirements/REQ-0070.md) | WHERE the render service runs in engine mode, the render service shall run no scheduled task and shall report readiness without a database check. | umgesetzt |
| [REQ-0098](../requirements/REQ-0098.md) | WHEN the render service starts, the render service shall start one LibreOffice instance per worker and report readiness only after all instances accept conversions. | umgesetzt |
| [REQ-0099](../requirements/REQ-0099.md) | The render service shall convert documents in a running LibreOffice instance without starting a new LibreOffice process per conversion. | umgesetzt |
| [REQ-0100](../requirements/REQ-0100.md) | IF a conversion reports no progress for the configured idle time, 30 seconds by default, THEN the render service shall terminate and replace the instance and fail the request with an error that names the limit. | umgesetzt |
| [REQ-0101](../requirements/REQ-0101.md) | WHEN an instance has completed the configured number of conversions or its memory exceeds the configured limit, the render service shall replace it before its next conversion. | umgesetzt |
| [REQ-0102](../requirements/REQ-0102.md) | IF an instance terminates unexpectedly, THEN the render service shall replace it and fail only the conversion that was running. | umgesetzt |
| [REQ-0103](../requirements/REQ-0103.md) | The render service shall run no more conversions in parallel than the memory limit of its container allows for its base need plus the need per instance, and at least one. | umgesetzt |
| [REQ-0104](../requirements/REQ-0104.md) | IF a conversion exceeds the configured maximum duration, 10 minutes by default, THEN the render service shall terminate and replace the instance and fail the request with an error that names the limit. | umgesetzt |
| [REQ-0105](../requirements/REQ-0105.md) | The OpenAPI description of the render service (openapi.yml) shall describe every endpoint the render service offers, and the render service shall offer no endpoint that it does not describe. | vorgeschlagen |
| [REQ-0106](../requirements/REQ-0106.md) | Every REST resource of the render service shall implement the interface generated from its OpenAPI description, so that the build fails when code and description disagree. | vorgeschlagen |
| [REQ-0107](../requirements/REQ-0107.md) | WHEN a client sends a JSON request with an inline template to POST /api/render/template/json, the render service shall render the document. | vorgeschlagen |
| [REQ-0108](../requirements/REQ-0108.md) | IF a client sends a request that is not multipart/form-data to POST /api/render/template, THEN the render service shall reject it with HTTP 415. | vorgeschlagen |
| [REQ-0114](../requirements/REQ-0114.md) | WHEN the dashboard lists render jobs, the render service shall read from the database only the jobs of the requested page and none of their result data. | vorgeschlagen |
<!-- /generated -->
