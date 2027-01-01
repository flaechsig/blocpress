---
id: E-ADMINISTRATION
title: Rollen und Audit (über den Identity-Provider)
derived_from: product-backlog.adoc:291-321 legacy (git history) (Epic 5)
---

## E-ADMINISTRATION — Rollen und Audit

Rollenprüfung bei jedem API-Aufruf und lückenloses Audit-Log der
Workflow-Änderungen. Benutzer und Rollen verwaltet **nicht** blocpress, sondern
ein externer Identity-Provider; die Rollen stehen als Claim im JWT. Umsetzung in
den bestehenden Modulen — kein eigenes Modul `blocpress-admin`
([ADR-0003](../../09-decisions/ADR-0003.md)).

**Warum.** Freigaben und Produktionsdeploys sollen nur berechtigte Rollen
auslösen dürfen, und ein Audit-Log macht Freigaben nachträglich nachvollziehbar.
Betreiber haben einen Identity-Provider; eine zweite Benutzerverwaltung in
blocpress brächte keinen Mehrwert. Noch nicht begonnen.

## Stories

<!-- generated:stories -->
- [US-0020](../stories/US-0020.md) — Benutzer und Rollen verwalten
- [US-0021](../stories/US-0021.md) — Rollen bei jedem API-Aufruf prüfen
- [US-0022](../stories/US-0022.md) — Workflow-Änderungen im Audit-Log festhalten
- [US-0044](../stories/US-0044.md) — Absicherung durchgängig
- [US-0068](../stories/US-0068.md) — Nachvollziehen, wer in Produktion gebracht hat
<!-- /generated -->

## Requirements

<!-- generated:requirements -->
| REQ | Statement | Status |
|---|---|---|
| [REQ-0058](../requirements/REQ-0058.md) | WHEN the workbench sends a template to the render service for a preview or a regression test, the workbench shall forward the Authorization header of the triggering request unchanged. | umgesetzt |
| [REQ-0059](../requirements/REQ-0059.md) | WHEN a user requests a preview or a regression test in the workbench interface, the interface shall send the user's token with the request. | umgesetzt |
| [REQ-0080](../requirements/REQ-0080.md) | WHEN the render service imports a template, the render service shall store the subject of the verified token and the time with the production template, never values from the request body. | vorgeschlagen |
<!-- /generated -->
