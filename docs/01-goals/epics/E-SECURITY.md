---
id: E-SECURITY
title: Sicherheit
---

## E-SECURITY — Sicherheit

Maßnahmen aus Security-Tests (security): Schwachstellen in Konfiguration, Abhängigkeiten,
Images und Pipeline, die ein Test bestätigt hat. Jede Story nennt in `addresses` das Risiko
(`SEC-NNNN` oder `R-NNNN`) in [Kapitel 11](../../11-risks/README.md), an dem sie arbeitet.

**Warum.** blocpress verarbeitet Vorlagen, aus denen Dokumente an Kunden entstehen. Wer
Vorlagen in Produktion ändern oder die Dienste lahmlegen kann, trifft genau das; Befunde
eines Tests sollen deshalb nachvollziehbar zu einer Behebung führen.

## Stories

<!-- generated:stories -->
- [US-0054](../stories/US-0054.md) — Vorlagen-Import in render nur authentifiziert annehmen
- [US-0055](../stories/US-0055.md) — CORS in Workbench und render auf bekannte Origins beschränken
- [US-0056](../stories/US-0056.md) — Quarkus-Plattform auf einen Stand ohne bekannte Lücken heben
- [US-0057](../stories/US-0057.md) — Quickstart ohne öffentlich bekannten JWT-Schlüssel
- [US-0058](../stories/US-0058.md) — Container ohne root-Rechte betreiben
- [US-0059](../stories/US-0059.md) — Actions im Release-Workflow auf Commit-SHA pinnen
- [US-0060](../stories/US-0060.md) — Bausteine nur aus der eigenen Bibliothek
- [US-0064](../stories/US-0064.md) — Security-Header in Workbench, Studio und render
- [US-0066](../stories/US-0066.md) — Engine nur mit API-Schlüssel
- [US-0067](../stories/US-0067.md) — Voller Modus nur mit gültigem Token
- [US-0074](../stories/US-0074.md) — Engine nur für benannte Clients oder mit Issuer
<!-- /generated -->

## Requirements

<!-- generated:requirements -->
| REQ | Statement | Status |
|---|---|---|
| [REQ-0033](../requirements/REQ-0033.md) | WHEN a template rendered by name contains a section linked to a path ending in /bausteine/{name}.odt, the render service shall inline the building block of that name valid at render time from its production store, without accessing the linked location. | umgesetzt |
| [REQ-0034](../requirements/REQ-0034.md) | IF a linked section of a template rendered by name does not match a path ending in /bausteine/{name}.odt or no valid building block of that name exists, THEN the render service shall reject the request with HTTP 422 without technical details of the failure. | umgesetzt |
| [REQ-0035](../requirements/REQ-0035.md) | IF a template sent with the request contains a linked section, THEN the render service shall reject the request with HTTP 422. | umgesetzt |
| [REQ-0036](../requirements/REQ-0036.md) | The render service shall render by name only templates and shall inline only building blocks. | umgesetzt |
| [REQ-0050](../requirements/REQ-0050.md) | The container images of render, workbench and studio shall run the service process as a non-root user with a numeric UID. | umgesetzt |
| [REQ-0051](../requirements/REQ-0051.md) | The Kubernetes manifests shall run every blocpress container with runAsNonRoot, allowPrivilegeEscalation set to false, all capabilities dropped and the seccomp profile RuntimeDefault. | umgesetzt |
| [REQ-0052](../requirements/REQ-0052.md) | The Kubernetes manifests shall mount the root filesystem of every blocpress container read-only and provide writable space only through emptyDir volumes. | umgesetzt |
| [REQ-0053](../requirements/REQ-0053.md) | The quickstart image shall not contain a built-in key for verifying tokens. | umgesetzt |
| [REQ-0056](../requirements/REQ-0056.md) | WHEN the workbench transfers a template to production or removes it from production, the workbench shall forward the Authorization header of the triggering request to the render service unchanged. | umgesetzt |
| [REQ-0057](../requirements/REQ-0057.md) | WHEN a user changes the status of a template in the workbench interface, the interface shall send the user's token with the request. | umgesetzt |
| [REQ-0065](../requirements/REQ-0065.md) | The workbench and the studio shall send the headers X-Content-Type-Options with the value nosniff and X-Frame-Options with the value DENY with every response. | umgesetzt |
| [REQ-0066](../requirements/REQ-0066.md) | The workbench and the studio shall send with every response a Content-Security-Policy that permits scripts only from their own origin, from https://esm.sh and from the import map of their start page, and that forbids embedding in other pages. | umgesetzt |
| [REQ-0067](../requirements/REQ-0067.md) | The render service shall send the header X-Content-Type-Options with the value nosniff with every response. | umgesetzt |
| [REQ-0076](../requirements/REQ-0076.md) | WHERE the render service runs in full mode, IF no issuer or no verification key is configured, THEN the render service shall refuse to start with an error naming the missing setting. | vorgeschlagen |
| [REQ-0077](../requirements/REQ-0077.md) | The render service shall reject requests to import or remove production templates with HTTP 401 if they carry no valid bearer token, and with HTTP 403 if the token lacks the group reviewer. | vorgeschlagen |
| [REQ-0079](../requirements/REQ-0079.md) | IF a client requests the status or result of a job submitted under another subject, THEN the render service shall respond with HTTP 404. | vorgeschlagen |
| [REQ-0095](../requirements/REQ-0095.md) | WHERE the render service runs in full mode, the render service shall reject every request except health, the static interface, /q/openapi and /q/swagger-ui with HTTP 401 unless it carries a bearer token valid for the configured issuer. | vorgeschlagen |
| [REQ-0096](../requirements/REQ-0096.md) | The workbench shall reject every request except health, the static interface, /q/openapi, /q/swagger-ui and WebDAV session paths with HTTP 401 unless it carries a bearer token valid for the configured issuer. | vorgeschlagen |
| [REQ-0109](../requirements/REQ-0109.md) | WHERE the render service runs in engine mode, IF neither a client (BLOCPRESS_API_CLIENTS or BLOCPRESS_API_CLIENTS_FILE) nor an issuer is configured, THEN the render service shall refuse to start with an error naming these settings. | vorgeschlagen |
| [REQ-0110](../requirements/REQ-0110.md) | WHERE the render service runs in engine mode, the render service shall reject every request except health, the static interface, /q/openapi and /q/swagger-ui with HTTP 401 unless it carries the secret of a configured client, as a bearer token or as basic credentials with the client's name, or a bearer token valid for the configured issuer. | vorgeschlagen |
| [REQ-0111](../requirements/REQ-0111.md) | The render service shall compare client secrets in constant time. | vorgeschlagen |
| [REQ-0112](../requirements/REQ-0112.md) | WHEN a request is authenticated as a configured client, the render service shall use the client's name as the subject of the request. | vorgeschlagen |
| [REQ-0113](../requirements/REQ-0113.md) | The render image shall provide a command that generates a random secret for a given client name and prints the secret and the configuration entry for it. | vorgeschlagen |
<!-- /generated -->
