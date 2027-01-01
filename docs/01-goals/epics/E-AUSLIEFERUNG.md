---
id: E-AUSLIEFERUNG
title: Auslieferung (Docker, Quickstart, Native)
derived_from: product-backlog.adoc:66-74, :355-358, :416-419 legacy (git history)
---

## E-AUSLIEFERUNG — wie blocpress beim Betreiber ankommt

Die Quarkus-Module werden als Docker-Images ausgeliefert — einzeln, als
All-in-one-Quickstart-Image und als GraalVM-Native-Variante; dazu Beispiele und
eine Landing Page für den Einstieg.

**Warum.** Ein Dokumenten-Service wird eingebettet, nicht installiert. Der Weg
vom ersten `docker run` zum ersten gerenderten Dokument muss in Minuten gehen.

## Stories

<!-- generated:stories -->
- [US-0026](../stories/US-0026.md) — Module als Docker-Images mit Healthcheck
- [US-0027](../stories/US-0027.md) — In Minuten ausprobieren (Quickstart)
- [US-0028](../stories/US-0028.md) — Native Images für schnellen Start
- [US-0034](../stories/US-0034.md) — render für die eigene Last richtig bemessen
- [US-0037](../stories/US-0037.md) — Worker-Zahl aus dem CPU-Kontingent ableiten
- [US-0039](../stories/US-0039.md) — blocpress mit docker-compose vollständig starten
- [US-0046](../stories/US-0046.md) — Quickstart-Image betriebstauglich machen
- [US-0051](../stories/US-0051.md) — blocpress in Kubernetes betreiben (Tutorial und Manifeste)
- [US-0069](../stories/US-0069.md) — Quickstart als eigener Issuer
<!-- /generated -->

## Requirements

<!-- generated:requirements -->
| REQ | Statement | Status |
|---|---|---|
| [REQ-0027](../requirements/REQ-0027.md) | The render service shall run as many LibreOffice conversions in parallel as the CPU quota of its container allows in whole cores, at least one, and no more than the configured worker limit where one is set. | umgesetzt |
| [REQ-0029](../requirements/REQ-0029.md) | WHEN a client sends a WebDAV request (OPTIONS, HEAD, PROPFIND, LOCK, UNLOCK, GET, PUT) to the studio below /api/webdav, the studio shall forward it with its body and WebDAV headers to the workbench and return the workbench response with its status and headers, making a Location that points to the workbench server-relative. | umgesetzt |
| [REQ-0081](../requirements/REQ-0081.md) | WHEN the quickstart starts for the first time without a configured issuer, the quickstart shall generate a key pair and a bootstrap token with all roles in /data and write the token to the log once. | vorgeschlagen |
| [REQ-0082](../requirements/REQ-0082.md) | The quickstart image shall provide a command that issues a token for a given subject and roles, signed with its key. | vorgeschlagen |
| [REQ-0083](../requirements/REQ-0083.md) | WHERE an issuer is configured, the quickstart shall generate neither a key pair nor a bootstrap token. | vorgeschlagen |
<!-- /generated -->
