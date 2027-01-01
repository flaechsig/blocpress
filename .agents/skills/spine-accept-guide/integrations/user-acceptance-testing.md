# Checklist: the acceptance environment of a user acceptance test

What the environment of a guided user acceptance test must do (acceptance ADR-0022, point 8).
`spine-accept-guide` checks it before it writes a protocol; a point that is not met is named to
the person before the acceptance test starts. How a project meets each point depends on its
technique; the folder is always `acceptance/environment/`.

## Folder

```
acceptance/environment/
  start.sh          builds the product, copies the artifact, starts it (versioned)
  testdata/         invented files, one per case of the criteria (versioned)
  …                 everything else arises at run time and is ignored by .gitignore
```

Only `start.sh` and `testdata/` are versioned. Home directory, copies of the artifact, logs and
the data the application writes are excluded in `.gitignore` (for example
`acceptance/environment/*` with `!acceptance/environment/start.sh` and
`!acceptance/environment/testdata/`).

## Checklist

1. **Starts empty on request.** One call starts the application with no data at all (for
   example `start.sh --empty`), so that every criterion can be checked from the beginning. Without
   the option it may keep the data of the previous session.
2. **A home directory of its own.** The application runs with a home directory (or data and
   configuration folders) below `acceptance/environment/`, never the person's own. The person's
   own data is the same after the acceptance test as before: nothing read from it, nothing
   written into it. Check the variables and options the application uses for its folders
   (`HOME`, `XDG_*`, `-Duser.home`, `APPDATA`, a path in its configuration).
3. **Only invented test data.** Every file under `testdata/` is invented: no real names, account
   numbers, addresses or amounts of the person or anybody else. Each case the criteria name has
   a file of its own, including the unhappy ones: a broken file, an unknown format, an empty
   file, a duplicate. The file name says the case (`5-without-account.csv`, `8-broken.csv`).
4. **Starts from a copy of the artifact.** `start.sh` builds the product, copies the built
   artifact (jar, binary, bundle) below `acceptance/environment/` and starts the copy. A build
   during the acceptance test (by an agent in another worktree, or by mistake in the project)
   then cannot replace the files under the running application. The copy holds everything the
   artifact needs to start: a jar whose manifest names libraries relative to itself needs them
   copied next to it (for example `lib/`). Start the copy once before the acceptance test.
5. **Nothing is built during the acceptance test.** Agents work in worktrees of their own; in
   the project folder, nobody builds until the protocol is filled in. The rule stands in the
   protocol and in the project's `AGENTS.md`.
6. **The environment is checked first.** If something is slow or odd, the environment is
   checked before a finding counts as a product defect: the graphics driver, a stale process of
   an earlier start, missing permissions, the version that is running (`start.sh` should print
   it).

## What the guide checks

| Point | Look at | Not met when |
|---|---|---|
| 1 | `start.sh` | no option or variable for an empty start |
| 2 | `start.sh`, configuration of the product | the application runs with the person's own home or data folder |
| 3 | `testdata/`, the criteria | a file holds real-looking personal data; a case of a criterion, a broken file or an unknown format has no file |
| 4 | `start.sh` | the artifact is started where the build writes it (`target/`, `build/`, `dist/`) |
| 5 | `AGENTS.md`, the protocol | the rule is missing |
| 6 | the run of `start.sh` | — (applies when a finding comes in) |
