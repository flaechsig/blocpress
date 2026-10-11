---
name: spine-sec-enum
description: >-
  Phase 2 of the pentest (enumeration): record the attack surface of your own, authorized
  target (open ports and services, technology fingerprint, web endpoints), raw output
  to logs/, condensed summary to security-review/enumeration.md. Detects stack and environment
  by itself. Use when the scope is in place (phase 0) and the attack surface is to be described,
  or when /spine-sec-enum is invoked.
---

# spine-sec-enum

You record the attack surface of **your own, authorized** target. First read the scope
in `security-review/scope.md`; test only what is listed there. If there is no scope or no
authorization (GATE-2), you stop and ask. Everything else you find out yourself.

## Procedure

Write what you put into the project (`security-review/enumeration.md`) and your answer to the
person in the project language (`language` in `.spine/PROFILE.md`).

1. **Determine the target** from `security-review/scope.md` (addresses, ports, what is
   explicitly excluded).
2. **Ports/services**: preferably `naabu` (permissive, MIT), otherwise `nmap`. Raw output to
   `logs/02_ports_<date>.txt`. No aggressive/destructive scripts.
3. **Web fingerprint**: headers, TLS, technology of the reachable web services. To
   `logs/02_headers_<date>.txt`.
4. **Endpoints/paths**: survey existing routes (gently, no brute force against production
   without authorization). To `logs/02_paths_<date>.txt`.
5. **Condense**: `security-review/enumeration.md`, a list of the services (port, version) and
   endpoints. This is the gate result of this phase.

## Rules

- Log names by convention: `logs/<phase>_<tool>_<date>.txt`.
- Do not endanger availability; when in doubt, use a smaller dose.
- Whatever suspicions you notice do **not yet become a finding here**; that is done by
  `spine-sec-scan` (automated) and `spine-sec-verify` (confirmed). Here you only describe.
- Gate: proceed only once `security-review/enumeration.md` describes the attack surface.
