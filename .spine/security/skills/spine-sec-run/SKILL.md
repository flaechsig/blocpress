---
name: spine-sec-run
description: >-
  Standard run of a security test on its own branch: scan, verification of all candidates
  and report in one go, without asking back, up to the question about the documentation; at
  the end, close the branch (visibility-aware). Use when a project should be run through
  once, or when /spine-sec-run is invoked. Individual phases: spine-sec-scan,
  spine-sec-verify, spine-sec-report.
---

# spine-sec-run

You carry out the **standard run** on a **branch of its own**, moving from phase to phase without
asking back, up to the one point where a human has to decide (transfer into the documentation),
and you close the branch at the end.

## Procedure

Write what you put into the project (findings, SEC risks, stories) and your answer to the person
in the project language (`language` in `.spine/PROFILE.md`).

0. **Create the branch.** The working tree must be clean; otherwise stop and say so. Remember
   the current branch as the **base** and create `security/scan-<date>` (`git checkout -b`).
   The whole run happens there, never directly on the main branch.
1. Read the **scope** (`security-review/scope.md`). If scope or authorization is missing for an
   **active** part, skip that part and report it as an open point at the end; do not block.
2. **Enumeration** only if a running target is in scope, otherwise skip → `spine-sec-enum`.
3. **Scan** → `spine-sec-scan`: create candidates.
4. **Verification of all candidates** → `spine-sec-verify` per candidate:
   - What can be verified **harmlessly through analysis** (reading code, reachability,
     configuration) is verified directly: `confirmed` or `dismissed`.
   - If a candidate needs an **active/intrusive** proof (live exploit, DAST against a running
     system) or a **human judgment**, it is **not executed blindly**: leave it as `candidate`,
     note it as "needs manual check", and keep going.
5. **Report** → `spine-sec-report`: `check`, then `render`.
6. **Stop at the documentation question.** If you detect architecture documentation (spine),
   propose the transfer into chapter 11 (spine-sec-report, spine mode) and **wait for
   authorization**. Without documentation, `security-review/` + the report are the result.

## Wrap-up: close the branch (visibility-aware)

1. **Commit** on the branch: the risks/stories that made it into the documentation and, if
   wanted, the install. `security-review/` stays working state/ignored depending on the mode;
   `logs/` and `certs/` are protected by the supplied `.gitignore`.
2. **Check**: in spine projects `python3 .spine/spine.pyz check`; it must report OK.
3. **Check visibility** (`git remote` + host): if the main branch is **public**, **do not
   merge and do not push** as long as confirmed findings are **open**; that would expose
   vulnerabilities. Then leave it on the branch and say: close it once fixed (or once the repo
   is private).
   Way of working until then (ADR-0009): fix branches branch off the security branch and are
   merged back into it; the security branch goes to `main` only when all of its `SEC-` are
   `closed`. The security branch itself is not pushed to a public remote.
   Only a human decides, case by case, to publish an open `SEC-`; it then carries
   `publish: <date>`.
   **Emergency brake:** If no lock is set up yet (`.git/hooks/pre-push` does not call
   `security.py pre-push`), offer to set it up with `python3 .spine/security/security.py
   install-hook`. Only after consent; an existing hook is extended, not replaced.
   In spine projects, the following also count as open: every `docs/11-risks/SEC-NNNN.md` with
   `status: open`, every story that names such a `SEC-` in `addresses`, and every commit
   message or branch name that describes the vulnerability. The prefix `SEC-` makes them
   findable with `git grep` and `git log --grep`.
4. **Close**: if the base is **private or has no remote** and no blocking points are open
   (documentation decision made), merge the branch back into the base with `git merge --no-ff`
   and delete it. **Push** only with explicit consent.

If something essential stays open (manual verification pending, documentation not authorized,
target public with open findings), the branch remains; you say what is missing to close it.

## At the end, you briefly report

- how many findings were confirmed / dismissed,
- which candidates still need **manual** verification (with the reason),
- what was **skipped** (missing scope/missing authorization),
- the open decision (documentation yes/no) and **whether the branch is closed** or still open.

## Rules

- **No active or destructive proof without explicit authorization**; when in doubt, mark
  instead of doing. This is the "stop beforehand": reported as info, not kept quiet.
- **Write nothing into the documentation without authorization** (step 6).
- **Never merge or push open findings into a public main branch**; this also applies to open
  `SEC-` in the documentation and the stories for them (ADR-0009).
- **Never bypass the lock** (`--no-verify`) without an explicit decision by the human.
- Individual phases remain callable individually; `spine-sec-run` is the convenient standard way.
