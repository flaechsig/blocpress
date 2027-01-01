---
id: E-WORKBENCH
title: Template-Entwicklung (Workbench)
derived_from: product-backlog.adoc:130-226 legacy (git history) (Epic 3)
---

## E-WORKBENCH — Arbeitsumgebung für Vorlagengestalter

`blocpress-workbench` ist der Arbeitsplatz der Gestalter: Vorlagen und
Textbausteine hochladen, validieren, mit Testdaten ausprobieren, die
Testabdeckung einer Vorlage einschätzen, Inhalte durchsuchen und direkt aus
LibreOffice per WebDAV bearbeiten.

**Warum.** Das Versprechen „Gestalten statt Programmieren" trägt nur, wenn der
Gestalter seine Vorlage *selbst* prüfen kann — ohne Entwickler, der Testdaten
baut oder Fehler im ODT sucht.

- UNKNOWN — offene Frage: Die Stories dieses Epics und von E-PERSISTENZ sind über Tests belegt, haben aber keine Requirements. Sollen sie wie E-FREIGABE Requirements bekommen? Dafür bekämen die Tests einen Anzeigenamen mit der Requirement-ID.

## Stories

<!-- generated:stories -->
- [US-0009](../stories/US-0009.md) — Vorlage hochladen und sofort Feedback erhalten
- [US-0010](../stories/US-0010.md) — Vorlagen im Dashboard überblicken
- [US-0011](../stories/US-0011.md) — Mit Testdaten ausprobieren
- [US-0012](../stories/US-0012.md) — Sehen, welche Fälle meine Testdaten abdecken
- [US-0013](../stories/US-0013.md) — Textbausteine wie Vorlagen verwalten
- [US-0014](../stories/US-0014.md) — Vorlagen direkt in LibreOffice öffnen und speichern
- [US-0015](../stories/US-0015.md) — Vorlagen und Bausteine durchsuchen
- [US-0043](../stories/US-0043.md) — Suchindex vollständig nachführen
- [US-0048](../stories/US-0048.md) — Workbench-Abläufe konsistent machen
- [US-0062](../stories/US-0062.md) — Entwerfen mit Bausteinen
- [US-0070](../stories/US-0070.md) — In LibreOffice über Arbeits-Links arbeiten
<!-- /generated -->

## Requirements

<!-- generated:requirements -->
| REQ | Statement | Status |
|---|---|---|
| [REQ-0026](../requirements/REQ-0026.md) | IF an uploaded template cannot be read as ODT, contains a user field name that does not follow dot notation, or contains a condition with a syntax error, THEN the workbench shall return a validation message that names the affected field or condition and the kind of error. | umgesetzt |
| [REQ-0030](../requirements/REQ-0030.md) | WHEN a template or text block is uploaded, saved via WebDAV, given new content, copied, given a new draft, deleted or changes its status, the workbench shall update the search index after the change has been committed, so that a search finds its current content and status; a retired template shall remain findable with status RETIRED, and a file whose text cannot be read shall be findable by name and status. | umgesetzt |
| [REQ-0031](../requirements/REQ-0031.md) | The workbench shall make the text of paragraphs, headings, headers and footers of templates and text blocks searchable. | umgesetzt |
| [REQ-0032](../requirements/REQ-0032.md) | IF the search index is missing or a change could not be written to it, THEN the workbench shall create the index and rebuild it from the database, and the workbench shall rebuild the index on request. | umgesetzt |
| [REQ-0044](../requirements/REQ-0044.md) | The workbench shall provide drafts via WebDAV under /api/webdav/design/{bausteine|templates}/{name}.odt and the valid approved version under /api/webdav/released/{bausteine|templates}/{name}.odt. | umgesetzt |
| [REQ-0045](../requirements/REQ-0045.md) | WHEN the workbench renders a preview or a regression test, the workbench shall inline each linked building block as its draft if one exists, otherwise as its valid approved version, before sending the template to the render service. | umgesetzt |
| [REQ-0084](../requirements/REQ-0084.md) | WHEN an authenticated user requests a WebDAV session, the workbench shall create a session bound to the user's subject and groups that expires after the configured lifetime, 10 hours by default, and return its base path /api/webdav/s/{session}/. | vorgeschlagen |
| [REQ-0085](../requirements/REQ-0085.md) | The workbench shall store a WebDAV session identifier only as a hash. | vorgeschlagen |
| [REQ-0086](../requirements/REQ-0086.md) | WHILE a WebDAV session is valid, the workbench shall accept WebDAV requests below its base path without a bearer token and treat them as requests of the session's subject and groups. | vorgeschlagen |
| [REQ-0087](../requirements/REQ-0087.md) | IF a request below /api/webdav/s/ refers to an unknown, expired or revoked session, THEN the workbench shall respond with HTTP 401 without a WWW-Authenticate challenge. | vorgeschlagen |
| [REQ-0088](../requirements/REQ-0088.md) | WHEN a user revokes a WebDAV session, the workbench shall reject further requests of that session. | vorgeschlagen |
| [REQ-0089](../requirements/REQ-0089.md) | WHEN the user logs out in the studio, the studio shall revoke the user's WebDAV session. | vorgeschlagen |
| [REQ-0090](../requirements/REQ-0090.md) | WHEN a document is stored through a WebDAV session path, the workbench shall replace session paths in its section links with the session-free path /api/webdav/…. | vorgeschlagen |
| [REQ-0091](../requirements/REQ-0091.md) | WHEN a document is delivered through a WebDAV session path, the workbench shall replace session-free paths in its section links with the base path of that session. | vorgeschlagen |
| [REQ-0092](../requirements/REQ-0092.md) | WHEN a document is stored through a WebDAV session path, the workbench shall record the session's subject as the author of the change. | vorgeschlagen |
| [REQ-0093](../requirements/REQ-0093.md) | The studio and the workbench shall not write WebDAV session identifiers to their logs. | vorgeschlagen |
| [REQ-0094](../requirements/REQ-0094.md) | The studio shall offer, for every template and building block, a link that opens it in LibreOffice through the WebDAV session and a way to copy that link. | vorgeschlagen |
<!-- /generated -->
