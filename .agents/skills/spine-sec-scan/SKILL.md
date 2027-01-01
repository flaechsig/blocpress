---
name: spine-sec-scan
description: >-
  Phase 3 of the pentest (vulnerability analysis): run the scanner fleet against your own,
  authorized target — SAST (Semgrep), dependencies/containers/IaC (Trivy), secrets
  (gitleaks), running app/API (OWASP ZAP), known vulnerabilities (Nuclei) — raw output to logs/,
  one finding candidate in security-review/ per real suspicion. Picks the scanners
  to fit the stack and runs missing ones as Docker containers. Use after spine-sec-enum
  or when invoked as /spine-sec-scan.
---

# spine-sec-scan

You direct ready-made scanners against an **own, authorized** target and turn their
hits into **candidates** (`status: candidate`), not finished findings. Read the scope in
`security-review/scope.md` first; scan only within the scope. Write findings and your answer
to the person in the project language (`language` in `.spine/PROFILE.md`).

## Find the config yourself (do not ask)

- **Detect the stack**: look for source code, `Dockerfile`, `package.json`/`pom.xml`/`requirements.txt`,
  IaC (`*.tf`, k8s YAML) → which scanners make sense.
- **Is the target running?** Open ports from `security-review/enumeration.md` → if a web app/API
  is reachable, add DAST (ZAP).
- **What is available locally?** `command -v` for `semgrep trivy gitleaks nuclei`. If one is missing and
  `docker` is available, run it as a container (e.g. `semgrep/semgrep`, `aquasec/trivy`,
  `ghcr.io/gitleaks/gitleaks`, `projectdiscovery/nuclei`, `ghcr.io/zaproxy/zaproxy`).

## Fleet

| Scanner | Against | Log |
|---|---|---|
| Semgrep | source code (SAST) | `logs/03_semgrep_<date>.txt` |
| Trivy | dependencies, images, IaC | `logs/03_trivy_<date>.txt` |
| gitleaks | secrets in the Git history | `logs/03_gitleaks_<date>.txt` |
| ZAP Baseline | running app/API (DAST) | `logs/03_zap_<date>.txt` |
| Nuclei | known vulnerabilities (templates) | `logs/03_nuclei_<date>.txt` |

Long runs (ZAP Full, complete Nuclei) are candidates for nightly runs — here use the fast
variants (Baseline); the full runs are automated later.

### Proven invocations

Always redirect raw output to `logs/`. With Docker, mount the target **read-only**.

- **Trivy** (deps + secrets + IaC in one run):
  `trivy fs --scanners vuln,secret,misconfig --no-progress <target>`
- **gitleaks** (Git history):
  `docker run --rm -v "$PWD":/repo:ro ghcr.io/gitleaks/gitleaks:latest detect --source=/repo --no-banner -v`
- **Semgrep** (SAST): specify a **concrete rule set**, e.g. `--config p/default`.
  Do **not** combine `--config auto` with `--metrics=off` — `auto` requires metrics to be
  enabled and aborts otherwise (`Cannot create auto config when metrics are off`):
  `docker run --rm -v "$PWD":/src:ro semgrep/semgrep semgrep scan /src --config p/default --metrics=off`

Semgrep often reports many hits in test, dev and generated code (codegen templates,
dev TLS helpers). In triage that is context, not a separate finding per hit — separate real
production paths from test/dev/codegen.

## Turning hits into candidates

1. Raw output **always** to `logs/`, unchanged.
2. Review the scanner hits: merge duplicates and obvious false positives.
   Do not turn every scanner entry into a finding — that is noise.
3. For each real, distinct suspicion: take its number from
   `python3 .spine/security/security.py next-id`, then
   `python3 .spine/security/security.py new F-NN "<title>"` with that number, then fill in the front matter
   (`status: candidate`, `severity`, `target`, `source: <scanner>`, `evidence: [logs/…]`,
   `cwe`/`owasp` if known) and write the section `## What`. Reproduction/Impact/Remedy
   are left for `spine-sec-verify`. The section headings follow the project language
   (German project: `## Was` / `## Reproduktion` / `## Auswirkung` / `## Maßnahme`).
4. At the end, `python3 .spine/security/security.py check` — must report OK.

## Rules

- Scanners against production only with approval and gently (Baseline, no active attack scan).
- Hits are suspicions, not truth. Confirmation happens in phase 4 (`spine-sec-verify`).
- Take every new `F-` number from `security.py next-id`, never by reading `security-review/`:
  it also counts numbers on other branches and in other working trees, where parallel sessions
  reserve them (METHOD 2.7). `check` reports duplicates.
