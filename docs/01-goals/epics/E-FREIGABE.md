---
id: E-FREIGABE
title: Prüfung und Freigabe
derived_from: product-backlog.adoc:229-288 legacy (git history) (Epic 4) und :156-157, :176-187 (Epic 3, Workflow/Regression)
---

## E-FREIGABE — Prüfung, Freigabe und Compliance-Review

Vorlagen durchlaufen einen Workflow (DRAFT → SUBMITTED → APPROVED, Ablehnung
zurück nach DRAFT), werden über Regressionstests gegen Baseline-PDFs abgesichert,
bei Freigabe automatisch nach `production` übergeben und nach Ablauf ihres
Gültigkeitszeitraums gesperrt.

**Warum.** Dokumente mit Außenwirkung (Verträge, Rechnungen) dürfen nur in
geprüfter Form produktiv gehen und müssen periodisch überprüft werden.
Das Vier-Augen-Prinzip ist bewusst **organisatorisch**, nicht technisch
erzwungen (Entscheidung 2026-03-01) — eine schlanke Umsetzung mit Option auf
späteres Verschärfen.

> **Abweichung zum Altbestand:** Der Altbestand verortet dieses Thema im Modul
> `blocpress-proof`. Entschieden 2026-10-03: kein eigenes Modul, die Freigabe
> bleibt in `blocpress-workbench` ([ADR-0003](../../09-decisions/ADR-0003.md)).

## Stories

<!-- generated:stories -->
- [US-0016](../stories/US-0016.md) — Vorlage einreichen, freigeben oder ablehnen
- [US-0017](../stories/US-0017.md) — Freigabe deployt automatisch nach Produktion
- [US-0018](../stories/US-0018.md) — Änderungen per Regressionstest absichern
- [US-0019](../stories/US-0019.md) — Vorlagen periodisch überprüfen (Compliance-Review)
- [US-0040](../stories/US-0040.md) — Fällige Reviews aktiv melden
- [US-0042](../stories/US-0042.md) — Ausmustern und Zurückziehen zuverlässig machen
- [US-0050](../stories/US-0050.md) — Freigabe nur mit bestandenen Regressionstests
- [US-0053](../stories/US-0053.md) — Diff-PDF aus der Oberfläche abrufen
- [US-0063](../stories/US-0063.md) — Freigabe berücksichtigt Bausteine
<!-- /generated -->

## Requirements

<!-- generated:requirements -->
| REQ | Statement | Status |
|---|---|---|
| [REQ-0013](../requirements/REQ-0013.md) | WHEN a reviewer rejects a submitted template with a reason, the workbench shall set the template back to DRAFT, store the reason and deploy nothing to production. | umgesetzt |
| [REQ-0014](../requirements/REQ-0014.md) | WHEN a reviewer approves a submitted template, the workbench shall transfer the unchanged template content to the production store of the render service exactly once. | umgesetzt |
| [REQ-0015](../requirements/REQ-0015.md) | IF the render service cannot be reached during an approval, THEN the workbench shall reject the approval with status 503 and keep the template SUBMITTED. | umgesetzt |
| [REQ-0016](../requirements/REQ-0016.md) | WHEN a regression run compares a rendering with the stored expected PDF, the workbench shall report identical content as passed and changed content as failed. | umgesetzt |
| [REQ-0017](../requirements/REQ-0017.md) | WHERE no expected PDF is stored for a test data set, the workbench shall report the regression run as without baseline instead of failing it. | umgesetzt |
| [REQ-0018](../requirements/REQ-0018.md) | WHERE an ignored pattern matches a deviation, the workbench shall report that deviation as accepted without hiding other deviations. | umgesetzt |
| [REQ-0019](../requirements/REQ-0019.md) | WHEN the designer runs all regression tests of a template, the workbench shall run every test data set and provide the deviations as a diff PDF. | umgesetzt |
| [REQ-0020](../requirements/REQ-0020.md) | WHEN a reviewer approves a template with a review cycle of N years, the workbench shall set its expiry date to its valid-from date plus N years and transfer that expiry date to production. | umgesetzt |
| [REQ-0021](../requirements/REQ-0021.md) | WHEN templates due for review are requested, the workbench shall list every approved template whose expiry date lies within the configured lead time (default 60 days) and no other. | umgesetzt |
| [REQ-0022](../requirements/REQ-0022.md) | IF the expiry date of a template has passed, THEN the render service shall not render it by name and answer with status 404. | umgesetzt |
| [REQ-0023](../requirements/REQ-0023.md) | WHEN a reviewer retires an approved template, the workbench shall set it to RETIRED and remove it from production. | umgesetzt |
| [REQ-0024](../requirements/REQ-0024.md) | WHEN the designer submits a template in DRAFT, the workbench shall set it to SUBMITTED and deploy nothing to production. | umgesetzt |
| [REQ-0046](../requirements/REQ-0046.md) | IF a template to be approved links a building block without a valid approved version, THEN the workbench shall reject the approval. | vorgeschlagen |
| [REQ-0047](../requirements/REQ-0047.md) | WHEN a building block is under review, the workbench shall list the approved templates that link it. | vorgeschlagen |
| [REQ-0048](../requirements/REQ-0048.md) | IF a regression test of an approved template that links a building block fails with the new version of that building block, THEN the workbench shall reject the approval of the building block. | vorgeschlagen |
| [REQ-0049](../requirements/REQ-0049.md) | IF a building block to be retired is linked by an approved template, THEN the workbench shall reject the retirement. | vorgeschlagen |
| [REQ-0060](../requirements/REQ-0060.md) | IF the render service does not confirm the removal when a template is retired, THEN the workbench shall reject the retirement with HTTP 503 and keep the template APPROVED. | umgesetzt |
| [REQ-0061](../requirements/REQ-0061.md) | IF deleting an approved template is requested, THEN the workbench shall reject the deletion with HTTP 409. | umgesetzt |
| [REQ-0062](../requirements/REQ-0062.md) | IF a status change from APPROVED to SUBMITTED is requested, THEN the workbench shall reject it. | umgesetzt |
<!-- /generated -->
