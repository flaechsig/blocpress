<!-- security · source: tool/STANDARD.md · delivered with spine, in its version · do not edit in projects -->

# security — Standard

> The backbone of a security test is the **chain of findings**: from a suspicion through
> reproducible proof and impact to the remedy, linked by a fixed ID and verified by the
> checker. security is meant to be for spine what a security test is for development: the
> same way of working, a different backbone.
>
> security tests **your own, authorized** systems. Scope and authorization (phase 0 in the
> playbook) come before every package.

## 1. Idea

security works in **phases** (section 6). It provides the **tools** used in those phases
and keeps the results together:

- `security-review/` — all artifacts of the test in one folder: one finding per file
  (`F-NN.md`, `BB-NN.md`; the tool recognizes findings by their ID pattern), plus the
  hand-maintained notes `scope.md` and `enumeration.md` and the generated `report.md`.
- `logs/` — raw tool output, unchanged. Every finding points to its log.
- `screenshots/` — image evidence.

## 2. The finding

A file `security-review/<ID>.md`. Frontmatter (English keys) + body text
(in the project language). Template: `.spine/security/finding-template.md`.

### 2.1 Required frontmatter

| Key | Values |
|---|---|
| `id` | immutable, pattern `F-NN`, `BB-NN` or `F-NNNN`. Once assigned, it stays. |
| `title` | one line |
| `status` | `candidate` → `confirmed`/`dismissed` → `fixed` → `verified` |
| `severity` | `info` \| `low` \| `medium` \| `high` \| `critical` |
| `target` | what was tested, e.g. `registry:5001` |
| `source` | who/what found the suspicion: `manual`, `semgrep`, `trivy`, `gitleaks`, `zap`, `nuclei`, `naabu`, `nmap` |
| `discovered` | `YYYY-MM-DD` |

Optional: `cwe` (e.g. `CWE-306`), `owasp` (e.g. `A05:2021`), `evidence` (list of
paths to `logs/`/`screenshots/`), `story` (reference to a development story it triggered).

### 2.2 Required sections (Markdown `##`)

The section headings follow the project language: `## What`, `## Reproduction`,
`## Impact`, `## Remedy` in English; `## Was`, `## Reproduktion`, `## Auswirkung`,
`## Maßnahme` in a German project.

- `## What` (`## Was`) — the suspicion in two or three sentences.
- `## Reproduction` (`## Reproduktion`) — the smallest steps that trigger it. **Required from `confirmed` on.**
- `## Impact` (`## Auswirkung`) — what an attacker can really achieve. **Required from `confirmed` on.**
- `## Remedy` (`## Maßnahme`) — the concrete countermeasure. **Required from `confirmed` on.**

At `verified`, add **how** the fix was rechecked (one sentence + log).

## 3. Lifecycle (the gates)

```
candidate ──confirmed──> confirmed ──fixed──> fixed ──rechecked──> verified
    └────────dismissed──> dismissed
```

- A `candidate` may be changed freely. From `confirmed` on, the **finding as a fact** no
  longer changes retroactively — corrections come as a status change or a new finding.
- `dismissed` is not deleted: the rejected suspicion with its reason is part of the
  evidence (no longer noise, but documented).
- No step without understanding (playbook rule 4). No proof that puts data at risk.

## 4. IDs

Immutable, as in spine. Existing `F-`/`BB-` IDs stay. New findings: next free `F-`
number. The checker reports duplicates.

## 5. The checker

`python3 .spine/security/security.py <command>` (standard library only):

- `check` — every finding is formally valid; from `confirmed` on, reproduction/impact/remedy
  are present; referenced evidence files exist; IDs are unique. Reports `OK` or lists the
  defects.
- `render` — rebuilds `security-review/report.md` from the findings.
- `list` — overview: ID, severity, status, title.
- `new <ID> "<title>"` — creates a finding from the template.
- `version` — shows the installed version and checks for updates.
- `pre-push` — block before the push (ADR-0009): refuses it if the pushed state contains a
  `docs/11-risks/SEC-NNNN.md` with `status: open` without `publish`. Meant as a Git hook;
  without a hook, the command checks `HEAD`.
- `install-hook` — creates `.git/hooks/pre-push`, which calls `pre-push`, or appends the
  call to an existing hook. Does not set `core.hooksPath`.

Before closing any phase: `check` must report OK, then `render`.

## 6. Tools per phase (skills)

| Phase (playbook) | Skill | Role |
|---|---|---|
| 2 Enumeration | `spine-sec-enum` | map the attack surface → `logs/` + `security-review/enumeration.md` |
| 3 Vulnerabilities | `spine-sec-scan` | scanner fleet, raw output → `logs/`, create candidates |
| 4 Verification | `spine-sec-verify` | confirm/dismiss one suspicion, minimal PoC |
| (nightly run) | `spine-sec-triage` | what came in, what is new, what is noise |
| 6 Report | `spine-sec-report` | `check` + `render`, assess risk, name gaps |

Principle of all skills: **ask the system, not the human.** Stack, open ports, whether
Docker is running, which scanners are available — detect it yourself. Ask the human only
where scope, authorization or a real judgment is at stake.

## 7. Scanner fleet

security does not rewrite the scanners; it orchestrates existing ones. If one is missing
locally but Docker is available, it runs as a container. Mapping in `spine-sec-scan`:

| Layer | Tool | belongs to phase |
|---|---|---|
| Source code (SAST) | Semgrep | 3 |
| Dependencies/containers/IaC (SCA) | Trivy | 3 |
| Secrets in Git history | gitleaks | 3 |
| Running app/API (DAST) | OWASP ZAP | 3 |
| Known vulnerabilities (templates) | Nuclei | 3 |
| Ports | naabu (optionally nmap for service version) | 2 |

Scanners deliver **candidates** (`status: candidate`), not findings. Only `spine-sec-verify`
(the human with the tool) turns them into `confirmed` or `dismissed`. Scanner noise stays
noise until it is confirmed.
