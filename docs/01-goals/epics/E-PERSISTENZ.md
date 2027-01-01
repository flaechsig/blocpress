---
id: E-PERSISTENZ
title: Template-Speicherung (workbench / production)
derived_from: product-backlog.adoc:100-125 legacy (git history) (Epic 2)
---

## E-PERSISTENZ — Template-Speicherung und Stufentrennung

Vorlagen werden in zwei getrennten Datenhaltungen geführt: `workbench`
(Entwicklung/Test, alles erlaubt) und `production` (nur freigegebene Vorlagen,
physisch kopiert).

**Warum.** Die physische Kopie nach `production` ist der Compliance-Nachweis,
dass nur validierte und freigegebene Vorlagen produktiv gedruckt werden. Die
ursprünglich gedachten vier Schemata (workbench, proof, production, admin) wurden
am 2026-03-01 auf zwei reduziert — eine separate Proof-/Admin-Instanz ist dafür
nicht nötig.

## Stories

<!-- generated:stories -->
- [US-0008](../stories/US-0008.md) — Produktion nur aus freigegebenen Vorlagen
- [US-0052](../stories/US-0052.md) — Dienste legen ihr Datenbankschema selbst an
- [US-0061](../stories/US-0061.md) — Ein Name, eine Zeitachse
<!-- /generated -->

## Requirements

<!-- generated:requirements -->
| REQ | Statement | Status |
|---|---|---|
| [REQ-0028](../requirements/REQ-0028.md) | WHEN workbench or render starts against a PostgreSQL database that is empty or was created before schema migrations existed, the service shall bring the schema to the state its entities expect before it accepts requests, without losing existing data. | umgesetzt |
| [REQ-0037](../requirements/REQ-0037.md) | The render service shall keep every approved version in its production store; IF a version is retired, THEN the render service shall end its validity instead of deleting it. | umgesetzt |
| [REQ-0038](../requirements/REQ-0038.md) | The render service shall use the version that is valid at the moment of rendering, also when a version is cached. | umgesetzt |
| [REQ-0039](../requirements/REQ-0039.md) | IF a name is already used by a template or a building block, THEN the workbench shall reject creating an item of the other type with that name. | umgesetzt |
| [REQ-0040](../requirements/REQ-0040.md) | WHEN a version is approved, the workbench shall end the validity of the version valid until then at the start of validity of the new one, so that at most one version of a name is valid at any time. | umgesetzt |
| [REQ-0041](../requirements/REQ-0041.md) | IF the start or end of validity of a version is set to a time before the change, THEN the workbench shall reject the change. | umgesetzt |
| [REQ-0042](../requirements/REQ-0042.md) | IF a draft of a name exists, THEN the workbench shall reject creating another draft of that name. | umgesetzt |
| [REQ-0043](../requirements/REQ-0043.md) | WHEN the database is migrated to the rules of unique names, one valid version and one draft per name, the workbench shall report each name used by both types, each name with more than one draft and each overlap of validity, and shall leave these data unchanged. | umgesetzt |
| [REQ-0064](../requirements/REQ-0064.md) | IF an approved version of the name starts later than the version to be approved, THEN the workbench shall reject the approval with HTTP 409. | umgesetzt |
<!-- /generated -->
