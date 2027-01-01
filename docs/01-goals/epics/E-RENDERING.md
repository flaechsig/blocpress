---
id: E-RENDERING
title: Render-Pipeline (Vorlage + Daten → Dokument)
derived_from: product-backlog.adoc:36-39 legacy (git history) (TF-5)
---

## E-RENDERING — Render-Pipeline

Das Herzstück: `RenderEngine.mergeTemplate(URL, JsonNode)` führt vier
sequentielle Schritte aus — Textblock-Expansion, Bedingungsauswertung,
Schleifen-Behandlung, Feld-Ersetzung — und macht aus einer ODT-Vorlage plus JSON
ein fertiges Dokument.

**Warum.** Ohne eine verlässliche, getestete Pipeline ist jede Vorlage ein
Sonderfall. Dieses Thema bündelt die Regeln, nach denen *jede* Vorlage gefüllt
wird.

## Stories

<!-- generated:stories -->
- [US-0001](../stories/US-0001.md) — Platzhalter automatisch aus JSON füllen
- [US-0002](../stories/US-0002.md) — Bedingungen und Listen in einer Vorlage
- [US-0032](../stories/US-0032.md) — Gemeinsame Textbausteine einbinden
- [US-0033](../stories/US-0033.md) — Zahlen und Daten im Sprachformat der Vorlage
- [US-0035](../stories/US-0035.md) — Platzhalter in Kopf- und Fußzeilen
- [US-0036](../stories/US-0036.md) — Word-Vorlagen (DOCX) als Quelle
- [US-0071](../stories/US-0071.md) — Große Tabellen in linearer Zeit mischen
<!-- /generated -->

## Requirements

<!-- generated:requirements -->
| REQ | Statement | Status |
|---|---|---|
| [REQ-0001](../requirements/REQ-0001.md) | WHEN a template contains a user field bound to a dot-notation name, the render engine shall replace the field with the value found at that path in the JSON data. | umgesetzt |
| [REQ-0002](../requirements/REQ-0002.md) | WHEN a conditional element (section, conditional-text, paragraph or span) carries a JEXL condition, the render engine shall evaluate it against the JSON data and keep or drop the element according to the OpenDocument hide-condition semantics. | umgesetzt |
| [REQ-0003](../requirements/REQ-0003.md) | WHEN a section or table row contains fields bound to a JSON array path, the render engine shall duplicate that group once per array element and index the field names accordingly. | umgesetzt |
| [REQ-0005](../requirements/REQ-0005.md) | WHEN a number, currency, percentage or date style referenced by a user field declares a language, the render engine shall format the value with that language's decimal and grouping separators, regardless of the configured default locale. | umgesetzt |
| [REQ-0006](../requirements/REQ-0006.md) | WHEN a number, currency, percentage or date style referenced by a user field declares no language, the render engine shall format the value using the default locale supplied by the caller, independent of the operating-system locale. | umgesetzt |
| [REQ-0007](../requirements/REQ-0007.md) | IF the configured default locale is not a valid BCP-47 tag or no number-format data is available for it at runtime, THEN the render service shall refuse to start with an error naming the locale. | umgesetzt |
| [REQ-0010](../requirements/REQ-0010.md) | WHEN a header or footer of any master page contains user fields, conditional text or conditional sections, the render engine shall resolve them with the same rules as in the document body, including number and date formatting. | umgesetzt |
| [REQ-0011](../requirements/REQ-0011.md) | WHEN a template contains a section linked to an external ODT document (text:section-source), the render engine shall inline that document's content before conditions, loops and fields are resolved, and shall fill the text block's fields from the JSON paths mapped in the section name. | umgesetzt |
| [REQ-0025](../requirements/REQ-0025.md) | WHEN the same template version is rendered again with identical JSON data, output format and default locale, the render engine shall produce a document with identical content. | umgesetzt |
| [REQ-0097](../requirements/REQ-0097.md) | WHEN a template with a table loop is merged, the render engine shall need at most eight times as long for 2000 rows as for 500 rows. | umgesetzt |
<!-- /generated -->
