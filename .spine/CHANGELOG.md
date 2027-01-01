# Changelog

What changed in what docspine delivers to projects (`.docspine/`, `.agents/skills/docspine-*`).
The newest version comes first. `docspine-update` shows the entries between the installed and
the new version.

## 0.74

- **One full build per story** (hub US-0108, implementation US-0056, acceptance US-0020, METHOD 2.7).
  With `full_build_before_merge: true` next to `accept_before_merge: true` in the profile, a story is
  accepted once the tests of its criteria and of the neighbours are green; the full build runs once,
  before the merge, on the state of the main branch. Off by default.
  - `ready --accept US-NNNN` says whether the story can be accepted; missing results of other stories
    and a main branch that is ahead do not count.
  - `decide validate` then takes missing results of other stories as a warning, not as an error.
  - `ready` then names `stale-results` as soon as one file with results is older than the last change:
    an old full run together with a new partial run no longer counts. Remove old results first
    (`mvn clean verify`).
  - `spine-build-code` and `spine-accept-guide` follow this order.

## 0.73

- **No false `reserved-status` after merging the main branch** (hub US-0085). `check` compared a
  reserved status such as `validated` with the commit before it in the log. A branch that brought in
  the main branch was told that stories accepted there had been set without permission, while the
  merge was pending and, where an older commit of the branch touched the story, after it too. It now
  compares with the parents of each commit, as for `status-transition`. A status the branch, the
  pending merge or the merge commit sets itself is still reported.

## 0.72

- **Accept a story before the merge** (hub US-0107, METHOD 2.7). With `accept_before_merge: true`
  in the profile, `ready` names every story the branch brings to `verified` and that is not
  `validated` yet, `not-accepted: US-NNNN: <what is missing>`. Off by default; bringing a story in
  early, `in-progress`, stays possible. `spine-accept-guide` then accepts on the branch.
- **`resolve` merges verdicts** (US-0091). When two branches accepted stories at the same time, the
  conflict in `acceptance/runs/req-results.json` is resolved entry by entry; only a verdict both
  sides changed differently is left for the person.
- **A verdict no longer hides stale test results** (US-0078, US-0088). `check`, `render` and
  `ready` measured the age of the results by the newest file, so `uat-record` or
  `uat-read --write` made an old test run look fresh. Results below `acceptance/runs/` no longer
  count for that, and for `ready` they alone are `no-results`.

## 0.71

- **No results from nested repositories** (REQ-0073). The checker skips every folder below the
  root that holds its own `.git`, a nested repository or a worktree, when it looks for
  `req-results.json` and JUnit reports: the results of a test project under
  `acceptance/environment/` or of a worktree under `.worktree/` no longer count as the project's
  own (`unknown-test-result`).
- `decide validate` proposes the commit message `accept: US-NNNN validated, every criterion
  accepted by its kind` (ADR-0056).

## 0.70

- **A verdict on the story as a whole without a protocol document** (acceptance US-0013 AC-8).
  `uat-record` takes `story_verdict` (verdict and note), the walkthrough of hub ADR-0056, also
  without verdicts per criterion; it writes a row for it into the protocol and transfers it by the
  rules of the walkthrough in `uat-read --write`.
- **What acceptance still lacks, machine-readable** (hub US-0106 AC-8). `query story` gives each
  criterion its state in the gate and in acceptance and whether it is accepted by its kind, and each
  story `accepted_as_whole` and `validation_missing`.
- **A verdict on the story as a whole is kept** (acceptance US-0019 AC-4). A later transfer, such as
  a retest of one criterion, no longer drops the verdicts on whole stories it does not judge again.

## 0.69

- **A "not ok" stands, whatever the kind** (hub US-0106 AC-7, acceptance US-0019 AC-5). A failing
  acceptance result keeps a criterion of kind gate from being accepted, even when the gate proves
  it: `check` and `decide validate` name it, and `uat-read --write` lists it under what the story
  still lacks.

## 0.68

- **acceptance follows the kind of acceptance** (acceptance US-0019, hub ADR-0056). `coverage`
  asks for a test case only for criteria of kind `test`. A run with such criteria names the foreign
  system and its version (property `Fremdsystem`), or `protocol` writes no protocol. The guided
  acceptance test has one walkthrough row per story with criteria of kind gate or test, rows per
  criterion only for kind person; `uat-read --write` stores the verdict on the story as a result
  without criterion. `spine-accept-triage` treats a red test of kind test of a validated story as
  a finding against that story (back to in-progress, both versions of the foreign system named).
- **A kind of acceptance per criterion** (hub US-0106, ADR-0056). `accepted_by_test` and
  `accepted_by_person` name the criteria a test or a person accepts; every other criterion is
  accepted by the gate, and its acceptance cell says `— gate suffices`. `validated` needs each
  criterion accepted by its kind and one verdict of a person on the whole story (a result by hand
  without criterion); stories accepted criterion by criterion stay validated. A build may only raise
  a kind (error 30 otherwise); error 46 for an entry that names no criterion; `query story` gives
  `acceptance_kind`.
- **Options that belong to other commands are refused** (hub US-0063 AC-2, found by deskspine).
  `render --dry-run` wrote anyway; now every command refuses an option it does not process before
  it writes anything, and names the commands the option belongs to.
- **specification: kinds of work before a new story** (specification US-0054, US-0055, ADR-0040).
  `spine-spec-require` first sorts a need into rework, rebuild or removal, polish or new behaviour and
  names the stories that already promise it; with requirements per epic, rework sets the requirement
  back to `planned`. It proposes a rule once, related cases as one table, and duplicates superseded in
  the same change. An epic with more valid requirements than `epic_soft_limit` (profile, default 25)
  gets the proposal to review it, with what supersedes what and, when splitting, the new epics.
- **acceptance: an integration of the project** (acceptance US-0015). `acceptance/integrations/<name>.md`
  comes before the delivered one; `acceptance.pyz integration` prints the file that applies or names
  both places. `spine-accept-derive` reads it from there.
- **acceptance: coverage for other tools** (acceptance US-0016). An integration may name `test_name`
  (outside `.robot` only such lines count as test cases) and `technique` (reported in test cases and
  keywords as a layer violation); without them `coverage` says once that it checks layers only in
  `.robot` files.
- **acceptance: a run over some stories** (acceptance US-0017, REQ-0054 to REQ-0056 supersede
  REQ-0041 to REQ-0043). Only criteria with a test case count and get a result in
  `req-results.json`; the others are one line "without test case: N criteria", and their earlier
  result stays. A run with every such criterion confirmed is green.
- **acceptance: an own report folder** (acceptance US-0018). An integration names `reports`
  (robot-browser: `out/acceptance`); `coverage` reports an error if the gate reads it
  (`test_reports`, or the whole repository without it).

## 0.67

- **EARS in the language of the project** (hub US-0105). Without `statement_language`, requirement
  statements are written in the project's `language`. The standard gives every EARS pattern in
  English and German (`Sobald`, `Solange`, `Falls … dann`, `Sofern`, `<System> soll`). `check`
  gives the hint `statement-pattern` for a valid requirement whose statement follows no pattern of
  its language; languages without patterns are not checked. `migrate` records
  `statement_language: en` in a project whose language is not English and that sets none, so that
  its statements stay as they are. `spine-init` no longer writes `statement_language: en`, and
  `spine-spec-require` writes in the statement language with the forms of the standard.

## 0.66

- **Set up a specification anew** (hub US-0104, ADR-0055). `archive <folder> --by ADR-NNNN`
  moves epics, stories and requirements unchanged into a neighbour `alt` under `<folder>`,
  rewrites references in `docs/` to `alt:<ID>` and links into the archive, and lists files
  outside `docs/` that still name an old ID. It needs an accepted ADR of the project. Afterwards
  `next-id` starts at 0001 again, and the check of status transitions treats a file whose earlier
  content lies unchanged in the archive as new, without intermediate commits. `renumber` takes
  several pairs and renames them in one step, also where old and new numbers overlap. Neighbour
  references are permitted in `story` (experiment) and `stories` (runtime scenario) too.

## 0.65

- **Stories that only list requirements are retired into their epic** (hub US-0103, ADR-0054).
  `decide retire US-NNNN --by E-NAME` retires a finished story that lists requirements and has
  no criterion of its own into its own epic: each requirement it lists gets `epic: E-NAME`, the
  story becomes `retired` with `superseded_by: E-NAME`. `query story` marks such stories with
  `inventory: true`. `spine-update` lists them, asks the person, and retires the approved ones one
  commit each. For a project that carries one story „Bestand …“ per epic, such as deskspine.

## 0.64

- **Requirements belong to an epic** (hub US-0102, ADR-0054). A requirement may name its epic in
  the new field `epic`; without it, it belongs to the epic of the story that lists it. The page of
  an epic shows its valid requirements in a generated region, the context of a requirement names
  its epic and the stories whose criteria name it, and `query` gives `epic` for requirements and
  `requirements` for epics. New error 44 `requirement-epic-mismatch`: a story of another epic lists
  the requirement. New hint `requirement-without-home`: a valid requirement without epic that no
  story names. With `criteria_need_requirements: true` in the profile, error 45
  `criterion-without-requirement` reports every criterion of a released story that names no
  requirement. A project without the field and the entry checks as before; `render` adds the new
  regions to the epics.

## 0.63

- **One test run after the last change to the code** (implementation US-0055). `spine-build-code`
  no longer runs the tests again for the status change: since the test run only `docs/` changed,
  and the results stay valid for that, so `render` and `check` suffice, also where `AGENTS.md`
  asks for the tests before every commit. The tests run again only when code or tests changed or
  `check` warns that the results are stale. Before the first full run the skill checks that every
  criterion has a system test that `test_levels` assigns to `system`; gaps that `check` reports
  after a run are fixed together, not one per run. METHOD 8.2 says the same. For a project whose
  build takes minutes this saves at least one full build per story.

## 0.62

- **Single acceptance criteria superseded by another story** (hub US-0101, found by deskspine). A
  story names in `supersedes_criteria: [US-NNNN AC-n, …]` the criteria of other stories whose
  behaviour goes with it; the person decides it with the release. While the story is released
  (`planned` or further, not gone), those criteria need no proof: no error 34, 26 or 22 for them,
  and `render` writes `↪ superseded by US-NNNN` into their cells. They keep their row and ID, so the
  old test may stay on the main branch until the build of the new story removes it. `decide
  release` refuses an entry that names no criterion; `check` reports it as
  `superseded-criterion-unknown` (error 43). `query story` gives `superseded_by` per criterion, and
  `check` hints to retire a story whose criteria are all superseded.
- **Fixed:** a story set to `validated` with `decide validate` without a proof by hand (0.60) was
  reported as `reserved-status` (error 31). A validated story whose every criterion is proven in
  acceptance is no longer reported.

## 0.61

- **`decide retire` with a decision as successor** (hub US-0100, found by deskspine). A story can
  now be retired with `--by ADR-NNNN`, as STANDARD section 5 allows (`superseded_by: ADR-NNNN`):
  an open story becomes `superseded`, a verified one `retired`. Until 0.60 only a story was
  accepted as successor of a story.

## 0.60

- **Verdicts per criterion without a Word protocol** (acceptance US-0013, hub US-0099, wish from
  deskspine). `acceptance.pyz uat-record --input <file|->` takes the verdicts of one story as
  JSON (tester, environment, per criterion the verdict, a note and the fingerprint of the text the
  person saw), writes a protocol in Markdown under `acceptance/protocols/` and transfers the
  verdicts by the rules of `uat-read --write`. A fingerprint that is not that of today's text
  refuses the call and names today's text; `--dry-run` writes nothing. It sets no status and does
  not commit: it names the files and the commit message. `decide validate US-NNNN` without
  `--evidence` and `--verification` now sets a verified story to `validated` when every criterion
  is proven in acceptance, and otherwise names the criteria that are not.

## 0.59

- **Overlaps for every file of the documentation, without generated parts** (hub US-0098, wishes
  from deskspine). The hint of `check` and `overlaps` in `query` now cover every file under
  `docs/`, chapters and concepts included, and name a file only when its own text changed on both
  branches: generated regions and the cells `render` writes into the table of acceptance criteria
  do not count, `resolve` merges them. Two stories of one epic no longer overlap on the epic's
  table of stories. New: `query overlaps` lists every overlapping file with `path`, `id`, `kind`,
  `branch` and `worktree`.

## 0.58

- **`check` during a merge** (hub US-0097, found by deskspine). While a merge is not committed,
  `check` compares the status in the working tree with both sides, HEAD and `MERGE_HEAD`, as it
  compares a merge commit with its parents: a status the main branch reached step by step is no
  longer reported as a jump (error 25) before the merge is committed.

## 0.57

- **`worktree add` and `worktree remove`** (hub US-0096). Every working tree for parallel work
  now lies in `.worktree/<branch>` in the root of the repository, named after its branch with `-`
  for `/`; `worktree add` creates it (a new branch from the main branch, a local one checked out,
  one only on `origin` taken over) and adds `.worktree/` to `.gitignore`; `worktree remove`
  removes it wherever it lies and deletes the branch, once it is merged and nothing is
  uncommitted. METHOD 2.7 uses both instead of `git worktree add ../…`. Working trees created
  before stay where they are until their branch is merged.

## 0.56

- **`decide` writes both sides of a supersession** (hub US-0095, after a question from deskspine).
  `decide accept ADR-n` sets each ADR that ADR-n names in `supersedes` to `superseded` with
  `superseded_by: ADR-n`, as STANDARD section 5 asks; the commit message names them
  (`spec: ADR-n accepted, supersedes ADR-m`). It refuses when one of them is neither accepted nor
  superseded. `decide retire REQ-n --by REQ-m` adds REQ-n to `supersedes` of REQ-m.

## 0.55

- **`export`** (hub US-0094, agreed with deskspine). `spine export` prints the documentation as
  one Markdown document in the order of arc42, chapter names in the project language, an anchor
  per page, links between pages as links to anchors, images with their path in the project folder,
  generated regions without their comments, the fields of an artifact as a list under its title,
  status words without symbols. `--current` leaves out what is superseded, retired, rejected or
  closed; `--at` exports a tag or commit; `--output` writes a file. A tool sets the PDF from it.

## 0.54

- **`query` gives the status of an epic and the overlaps** (hub US-0093, after a report on 0.50).
  `query epic` names under `status` the status `render` shows for an epic, derived from its
  stories. Every artifact carries `overlaps`: the other local branches not yet merged that change
  it too, with `branch` and `worktree`, the same `check` names as hints. A tool no longer derives
  the one or parses the other.

## 0.53

- **`decide reject` and `decide retire`** (hub US-0092, after a report on 0.50). `reject` sets a
  proposed ADR to `rejected`. `retire` takes a story or requirement and chooses the status: a story
  not yet verified becomes `superseded` (with `--by US-NNNN` as successor, or discarded without
  one), a verified one `retired` and needs `--by`; a requirement becomes `rejected`, or
  `superseded` with `--by`. A story `superseded` without `superseded_by` is no longer error 7:
  it is discarded, and its file stays.

## 0.52

- **Merging without conflicts in generated regions** (hub US-0091, after a report on 0.50). The
  overview `01-goals/README.md` shows no counts per status any more: every branch that changed a
  status changed that line, and two branches conflicted on it when merged (43 of 44 conflicts in
  one team in a week). Epics and stories with their status stay; `query` lists every artifact
  with its status for a tool that wants the numbers.
- **`resolve`.** After a merge with conflicts, `spine resolve` resolves each conflict that lies
  wholly inside a generated region, runs `render` and marks the files as resolved; it does not
  commit. Conflicts in hand-written text stay and are listed with file and line. METHOD 2.7 names
  it.

## 0.51

- **Free text under Assumptions stays allowed** (hub US-0090, after a report on 0.50). Under
  `## Assumptions` only a line that begins with `- AC-n (build` (German `(Bau`) is an assumption of
  the build. Before, `check` read every line of the section as one, and a project that kept text
  of the specification there got errors 41 and 42 after the update to 0.50. Other text in the
  section is now left alone; nothing to migrate.

## 0.50

Rules from a team that works with spine on a shared remote (after a report from deskspine).

- **`decide`** (hub US-0086). `spine decide release|withdraw|accept|validate|confirm <ID>` writes a
  decision of the person as its scribe, as a board or another tool does it: it changes only the
  fields concerned, refuses what the rules do not permit and says why, then runs `render` and
  `check`. It does not commit; it prints the commit message. `--dry-run` lists what it would write.
- **`ready`** (hub US-0088). Says whether the current branch may be merged: not on the main
  branch, nothing uncommitted, main merged in, test results there and fresh, `check` OK, no open
  assumption. Each reason has a key. If the main branch changed only `docs/` since the branch
  started, the test results stay valid (METHOD 2.7).
- **Work on the remote** (hub US-0087). `query` lists under `work` the remote-tracking branches of
  a story too, with `remote`, `author` and `date` of the last commit. Run `git fetch` first.
- **Assumptions while building** (hub US-0089, specification ADR-0039, implementation US-0052).
  With `build_assumptions: true` in the profile the build answers a small open point itself,
  writes it as `- AC-n (build, open): …` under `## Assumptions` in the story and goes on; it still
  stops at a contradiction, at architecture and at an open prerequisite. `check` errors 41
  (`assumption-malformed`) and 42 (`assumption-without-mode`), hint `assumption-open`; `ready`
  refuses the merge until `decide confirm` confirmed each one. Default is `false`: the build stops
  as before.
- **METHOD** (specification US-0049 to US-0052). 2.7: push a story's branch when work on it
  starts, take over work with `git worktree add … origin/<branch>`, delete the branch after the
  merge, bring a story in early with its real status, merge only when `ready`. 3.4: confirming an
  assumption is a decision of the person. 8.2: rework after a review keeps `verified` unless a
  criterion is no longer met; then `in-progress` in the commit of the correction.
- **Skills.** `spine-spec-require` releases only criteria a test can prove from outside and that
  do not contradict an accepted ADR (specification US-0053). `spine-build-code` stops at a
  prerequisite another story is to build and names it instead of writing `depends_on`
  (implementation US-0053), and measures a slow or flaky test before changing anything; the Maven
  integration shows how with JFR (implementation US-0054).

## 0.49

- **Status changes after merging the main branch** (hub US-0085, after a report on 0.48). `check`
  compares the status in each commit with its parents, and the working tree with HEAD. Before, it
  read the main branch and every commit since in a row; after merging the main branch into a
  branch, an older commit of the branch that never changed a status was reported as a change the
  model does not permit (error 25), for example from verified back to planned. A merge that keeps
  the status of one parent changes nothing. ADRs set back to proposed (errors 37 and 38) are found
  the same way.

## 0.48

- **A partial test run no longer writes the proof down** (hub US-0084, after a report on 0.47).
  `render` leaves a cell in Gate or Acceptance at proven when the results say nothing about the
  criterion, or in Gate prove it too low, and with it the reached level of the story, and says how
  many cells it left. Before, `render` after running only the tests of one story wrote down the
  cells of every other story. `render --complete` writes them down after a complete run. New error
  40, `cell-ahead-of-results`: a cell shows proven that fresh results do not prove. Run
  `render --complete` after the complete build; `spine-build-connect` and the Maven integration
  put it into the workflow.

## 0.47

- **`render` keeps the gate on stale results** (hub US-0083, after a report on 0.46). When every
  test result is older than the working tree, `render` leaves the columns Gate and Acceptance and
  the reached level as they are, as without results, and the hint says so; before, a `render` in a
  folder with old results wrote proven cells down again. `render --without-tests` is now
  documented: it reads no results and leaves those cells as they are, whatever lies in the
  folder. Use it in tools that change a status without running the tests.

## 0.46

- **Prerequisites when specifying and releasing** (specification US-0048). `spine-spec-require`
  asks whether a new story builds on another one and names it in `depends_on`; when it releases a
  story whose prerequisite is not yet built, it releases it all the same and says which
  prerequisite is missing and its status.

## 0.45

- **A story names its prerequisites** (hub ADR-0053, US-0082; implementation US-0051). The new
  optional field `depends_on: [US-NNNN]` names the stories a story cannot be built without, also
  in a neighbour (`<neighbour>:US-NNNN`). `check` reports an unknown story (error 3) and a cycle
  (new error 39, `dependency-cycle`). A story released while a prerequisite is not yet built gets a
  hint, never an error, starting with a fixed key: `prerequisite-open`, or `prerequisite-gone` for a
  prerequisite that is superseded or retired. `query story` gives `depends_on` with the status of
  each prerequisite and `waiting`, on the same ref with `--at`. The overview shows "waits for".
  `spine-build-code` says before building when a prerequisite is not yet built and builds only if
  the person wants it anyway.

## 0.44

- **`work` without noise, and why a branch counts** (hub US-0081, after a report on 0.43).
  Lines in the skills docspine installs (`.agents/skills/spine-*`, `.claude/skills/spine-*`) no
  longer tie a branch to a story: the update to 0.43 showed as work on every project's US-0012 and
  US-0001. A change of a story file that only touches what `render` writes (generated regions, the
  gate cells of the criteria table, the note under it) no longer counts, committed or not. While a
  merge is pending in a working tree, what only comes in from the merged commit does not count.
  Each entry under `work` now has `by`: `story`, `name` and/or `code`, so that a tool can tell a
  specification (`story` only) from a build (`code`).

## 0.43

- **A build shows under `work` before it changes the story** (hub ADR-0052, US-0080;
  implementation US-0050). A build changes the story file only at its end, so `query story` did
  not name its branch while it ran. Now a local branch not yet merged belongs to a story also if
  its name contains the story's ID (`feat/us-0012-search`), even before it changes anything, or if
  it adds a line outside `docs/` and `.spine/` that names the story or a requirement one of its
  criteria names, such as a test, committed or not. `spine-build-code` proposes a branch named
  after the story it builds (`feat/<story-id>-<topic>`).

## 0.42

- **The status records the result, not the work** (hub ADR-0050, US-0075; specification US-0047;
  implementation US-0049). STANDARD 3.3 says so: `in-progress` still means "core built, parts
  open", and a build never sets it when it begins; a story stays `planned` while it is built.
  That a story is being worked on follows from Git: `query story` now names under `work` the local
  branches not yet merged into the main branch that change the story, each with its working tree
  (US-0077). Tools such as a board show that apart from the status.
- **A status counts with its commit** (hub ADR-0051, US-0075, US-0076). What stands uncommitted in
  a working tree is a draft. `query <kind> --at <ref>` reads the artifacts as committed on a
  commit, branch or tag, so that a tool need not read the working tree of a running session.
  `spine-build-code` says in step 4 that its status change counts only with the commit in step 6.
- **A tool that writes for the person** (specification ADR-0038, US-0045). METHOD 3.4 says what a
  tool may write on a click of the person (the release, taking it back, `validated` by hand with
  `evidence` and `verification`, decisions a spoke puts to the person) and in what form: a commit
  of its own, without the trailer `Spoke:`. It never writes `implemented`, `in-progress` or
  `verified`. The message of `reserved-status` (error 31) and `explain` say what `evidence` and
  `verification` must hold (US-0079).
- **Release and build** (specification US-0046). METHOD 3.4 no longer says that a story from
  `planned` to `verified` in one change skips a step: a build commit may do that; the release is
  a commit of its own before it.
- **Stale test results** (US-0078). When every test result is older than the file changed last
  outside `docs/` and `.spine/`, as after switching branches, `check` and `render` print a hint
  with both times: run the tests again before trusting the column gate and errors 8, 9 and 34.

## 0.41

- **Installed from flaechsig/docspine** (US-0074, ADR-0049, REQ-0174). Installation, update and
  the version check load from the public repository `flaechsig/docspine`, branch `dist`, which
  goes on from docspine 0.23. Projects on 0.40 or older still name the private repository
  `flaechsig/spine` and need one update by hand, in the root of the project:
  `curl -fsSL https://github.com/flaechsig/docspine/archive/refs/heads/dist.tar.gz | tar -xz --strip-components=1 && python3 .spine/spine.pyz modules`,
  then the skill `spine-update`. Projects still on `.docspine/` update with the same line;
  `spine-update` moves them.
- **The sources next to the delivery** (US-0074, REQ-0175, REQ-0176). With every version,
  `flaechsig/docspine` also shows the sources on `main`, one commit per version, without the
  example cases of the skills, the trial runs and the settings of an IDE. Their tests pass there:
  tests that need the example cases are skipped.
- **No overlap hint for the branches of the delivery** (US-0074). `check` no longer counts the
  branches `dist` and `public`, which `build.py dist` writes, as other work when it looks for
  artifacts changed on two branches.

## 0.40

- **Parallel sessions** (specification US-0042, METHOD 2.7). Several sessions on one machine
  work like a team: each in a working tree of its own on a branch of its own. METHOD 2.7 shows
  how to set one up and remove it, and asks a session to tell the others after a merge that the
  main branch moved on. The skills of specification take every new ID from `next-id` instead of
  reading the files.
- **IDs across working trees** (US-0069, REQ-0173). `next-id` also counts the files in the other
  working trees of the repository, committed or not, so parallel sessions do not take the same
  number.
- **Overlaps are shown** (US-0069). `check` prints a hint, not an error, when an artifact changed
  on the current branch is also changed on another local branch not yet merged, with the working
  tree it is checked out in. The skills stop there and agree with the person how to go on.
- **Finding numbers across working trees** (security US-0022). `security.py next-id` prints the
  next free `F-` number, counting other branches and working trees; `spine-sec-scan` and
  `spine-sec-triage` take their numbers from it.

## 0.39

- **Experiments** (US-0068, ADR-0048, STANDARD 3.10). An idea that is tried and measured is
  recorded as `EXP-NNNN` in `docs/01-goals/experiments/`, with hypothesis, setup, measurement,
  result and verdict (`confirmed`, `refuted`, `inconclusive`). It is no commitment: it counts for
  no gate, changes no status and needs no release. Requirements and ADRs name the experiments they
  rest on in `experiments`; the overview, the story and the experiment show the links. Projects
  without experiments stay as they are; the model stays 1.0.
- **Trying without committing** (specification US-0041, METHOD 2.7). Code for an experiment lives
  on a branch `explore/<topic>`; only the experiment is merged, the code once a released story
  takes it over. The skill `spine-spec-explore` leads through it.

## 0.38

- **A missing region `skills` is reported** (US-0066). Where skills of spine are set up but
  `AGENTS.md` has no region `skills`, or no `AGENTS.md` exists, the check warns, without
  error, and names `spine-update`. Where `AGENTS.md` has no section of spine, `spine-update`
  now appends one with the region instead of skipping it.
- **Where a proof comes from** (US-0067). `spine.pyz proof US-NNNN` lists for every
  criterion the tests that count for it in the gate, with result, level and report, and for a
  criterion without a test the forms a test name must take.

## 0.37

- **IDs with underscores in test names** (US-0062, STANDARD 8.1). Where the report holds the
  method name, as with Surefire before 3.0.0-M4, `US_0012_AC3_…` proves a criterion and
  `REQ_0012_…` counts for a requirement. A test name that looks like an ID in neither form
  (`US0012`, `us-0012`, `US_12_AC3`) gives a warning naming the permitted forms and the likely
  cause; it is no error. The guide for Maven names the version from which the display name
  reaches the report (implementation US-0044).
- **Commands reject IDs they do not take** (US-0063). `render US-0002` or `check US-0002` stop
  with a message instead of working on the whole project unnoticed.
- **The rule on branches in `AGENTS.md`** (US-0064). The region `skills` says to change nothing
  on the main branch and to create a branch before the first change, also without a skill.
  `spine-update` renders it in its own commit.
- **The level reached next to the status** (US-0065). In the overview of the stories and the head
  of each story not yet verified: the lowest level all criteria reach, and the next one with how
  many reach it, e.g. `level: component, integration 2/5`. Like the gate column it is a view:
  the check does not compare it, and without test results it stays as it is.

## 0.36

- **A sentence under the table explains "⚠️ no system test"** (US-0060 AC-4). Where a criterion
  is proven only below the level it requires, render writes one sentence under the table of the
  criteria: what the marker means and that `test_levels` and `criterion_level` in the profile set
  the levels. Like the gate column it is a view; the check does not compare it.

## 0.35

- **Skills of docspine in `AGENTS.md`** (US-0059, STANDARD 2.2, 4). The section of spine in
  `AGENTS.md` gets a generated region `skills`: which task is done with which skill, for the skills
  of the hub and of the spokes in use, with the rule to load the skill before changing
  documentation, tests or code, even if the person does not name it. `modules` and `render` fill
  it; `spine-init` and `spine-adopt` place it, `spine-update` adds it to existing projects.
- **The journal** (US-0057). `python3 .spine/spine.pyz journal read|instruction …` notes where an
  agent had to read up in spine or was told how to work, in `.spine/journal/` (not versioned, kept
  by updates). The trigger stands in the region `skills`, so it works without a skill loaded. It
  is the material for feedback to docspine.
- **Why a criterion is "⚠️ no system test"** (US-0060). The finding `criterion-not-proven` names the
  highest level at which a test passed (or that the tests have no level) and the profile fields
  `test_levels` and `criterion_level`.
- **The update commits the regenerated regions** (US-0061). `spine-update` runs render before the
  person's own work comes back and commits what it changed on its own, naming the version, so that
  regenerated regions no longer show up as foreign changes in the next piece of work.

## 0.34

- **The state of a spoke next to the status** (US-0056, STANDARD 11). A spoke may name fields of a
  story under `show` in its manifest; `render` writes their values after the status in the head of
  the story and in the overview of `01-goals/README.md`, until the story is verified. discovery
  uses it (discovery US-0039): a story described by discovery reads, for example,
  `Status: ⚪ offen · discovery: abgenommen`. After the update, `render` rewrites these regions in
  projects that use discovery; other projects do not change.

## 0.33

- **discovery brings the state up to date** (discovery US-0035, US-0036). `spine-discover`
  recognises drilled stories whose confirmation was recorded outside discovery (such as „geklärt
  im Review“) and, after one agreement for the whole list, sets those fully confirmed to
  `discovery: accepted` with the proof by hand, removes the questions they answer from the map and
  runs render and check once at the end („Nachziehen“). Written answers of a group can be worked in
  for a whole epic at once; an answer it cannot place is named, never guessed.
- **An unreadable story no longer stops discovery** (discovery US-0037). `discovery.py progress`
  and `close` list a story, epic or building block whose front matter cannot be read under
  `unreadable`, with the file and the error, and count the rest; the skill proposes the repair.
- **Technical debt from the text of stories** (discovery US-0038). `spine-discover` collects
  technical debt noted inside stories, proposes it as one list with severity and kind (Fehler or
  Altlast), and after the agreement writes it as `TD-NNNN` under `docs/11-risks/` with a reference
  in the story; an existing debt is referred to, not repeated.

## 0.32

- **discovery is delivered** (US-0055, ADR-0047, STANDARD 2.3). The installation brings the spoke
  discovery to `.spine/discovery/`: its tool `discovery.py` and the skill `spine-discover`, which
  describes a grown system top-down, epic by epic. `modules: [..., discovery]` in the profile sets
  the skill up; without it, it stays unused below `.spine/`. `spine-init` and `spine-adopt` name
  discovery when they ask for the spokes.
- **A spoke's skill may carry just its short name** (ADR-0047, REQ-0170, REQ-0171). Besides
  `spine-<short name>-<verb>`, a skill of a spoke may be named `spine-<short name>`, such as
  `spine-discover`; `modules` removes it with the other skills of the spoke when the spoke is no
  longer in use.

## 0.31

- **Correcting an accepted ADR while nothing refers to it** (US-0046, STANDARD 3.5 and 5). An
  accepted ADR may go back to `proposed` (`model.yaml`), be corrected and be accepted again by the
  person, as long as no requirement names it in `decisions`, no artifact names it in
  `superseded_by` and no artifact other than a proposed ADR names it in `supersedes`. The
  correction is noted under the consequences with its date (`Corrected on YYYY-MM-DD: …`, German
  `Korrigiert am YYYY-MM-DD: …`). Two new errors, both for changes since the main branch:
  `decision-reset-while-referred` (error 37) reports an ADR set back to `proposed` that something
  refers to, once at the ADR with every reference (errors 18, 19 and 35 are not reported again
  for it); `correction-not-noted` (error 38) reports an ADR set back and changed without a new
  note. References from neighbours are not searched.

## 0.30

- **References across module borders** (US-0053, ADR-0046, STANDARD 2.3 and 4). The new optional
  profile field `neighbours` names other spine projects next to this one, each with a folder
  relative to the project (`neighbours: {hub: ../hub}`). A reference `<neighbour>:<ID>`, such as
  `acceptance:US-0012`, may stand in `epic`, `requirements`, `decisions`, `supersedes` and
  `superseded_by` and in the text of a document; the checker resolves it in the neighbour and
  reports `unknown-reference` (error 3) if the neighbour is not named, its folder holds no spine
  project, or the ID does not exist there. `superseded_by` may name a neighbour's artifact, with
  the same rules as a local successor. `render` links such references in generated regions to
  the neighbour's file. Free text such as "hub ADR-0043", code and code spans stay unchecked.
  Nothing changes for a project without `neighbours`, unless its text already holds the exact
  form `name:ID` outside code: that is now reported as error 3.

## 0.29

- **Levels from the profile for `req-results.json` too** (US-0054, STANDARD 8.1). A result in a
  `req-results.json` without a `level` of its own gets the level of the first pattern of
  `test_levels` that matches its field `test` (`*` matches any text, dots included, in the order
  of the profile), as a JUnit test case gets it by its class name. A `level` at the result wins.
  Below `acceptance/runs/`, `test_levels` does not apply: a result there without a level stays
  at level `acceptance`. A test script that writes `req-results.json` need not know the levels;
  if it wrote them only to follow `test_levels`, it can stop. Check that the patterns match the
  field `test` your script writes (for Python's `unittest`, for example `module.Class.test_x`, so
  `test_cli.*`).
- **Carried-over criteria need their reason again** (specification US-0039). When a story or
  requirement is superseded, `spine-spec-require` and `spine-spec-decide` lay each criterion or
  requirement carried over before the person with the reason it arose from and its source
  (rationale, ADR, the old story's origin, the commit that added it), carry it over only if the
  reason still holds, say so when none is recorded, and write the reason into the rationale of
  the requirement that refines it in the successor (or, without one, into the new story's
  origin). `spine-spec-decide` writes such a requirement itself when the person approves it in
  the same proposal.
- **Correcting an accepted ADR nothing refers to** (specification US-0040). When the
  person wants to change an accepted ADR, `spine-spec-decide` first checks whether anything
  refers to it (a requirement's `decisions`, any `supersedes` or `superseded_by`, and
  `<name>:ADR-NNNN` in the neighbours the profile names). If nothing does,
  it offers to set the ADR back to `proposed`, correct it and note date and content of the
  correction under its consequences (`Korrigiert am YYYY-MM-DD: …`), then presents it for
  acceptance again, as the person's decision in a commit of its own. Otherwise it proposes
  superseding it and names the referring artifacts. It never sets an ADR to `accepted` itself:
  acceptance is the person's own step after the proposal, and a superseded ADR stays unchanged
  until the person accepts its successor.

## 0.28

- **A verdict holds only for the text it was given for** (US-0045, STANDARD 3.3). `query story`
  gives every criterion the fingerprint of its text (`criterion_hash`: the first 16 hex digits of
  SHA-256 over the text without ID, Refined by and generated cells, Unicode NFC, whitespace
  collapsed). `acceptance.pyz uat-read --write` writes it to every verdict. A result at level
  `acceptance` whose fingerprint is not that of today's text proves nothing: the column
  Acceptance shows `⚠️ text changed` (`⚠️ Text geändert`), a retest takes the criterion again,
  and a `validated` story with it is error 26. Results without `criterion_hash` count as before;
  automated acceptance runs do not write it.
- **Renewing the fingerprint after a corrected wording** (US-0045 AC-3). `acceptance.pyz
  uat-rehash US-NNNN AC-n` lists the verdicts given for another text, `--write` writes today's
  fingerprint to them. `spine-accept-guide` shows the text then and now and asks whether only the
  wording or the content changed: wording, after approval, is renewed and committed with
  `Spoke: acceptance`; a changed content gets a new ID through `spine-spec-require`.
- **Spokes leave the specification as decided** (implementation US-0042, ADR-0036). A commit with
  `Spoke: <name>` that changes a row of the acceptance criteria of a story (the column Text, or a
  row added or removed) or the text of an ADR outside its generated regions is
  `spoke-out-of-scope` (error 30), unless the manifest allows it under `writes.text`; the
  statement of a requirement was already a field outside the scope. `spine-build-code` and
  `spine-build-connect` now commit their work themselves, every commit with the trailer
  `Spoke: implementation`; the release and the person's decisions are committed without it.
- **Checklist of the acceptance environment:** the copy of the artifact holds everything it needs
  to start, for example the libraries a jar names relative to itself (acceptance ADR-0022).
- **Decisions show what they reach** (specification US-0038). `spine-spec-require`,
  `spine-spec-impact` and `spine-spec-decide` lay every decision about a requirement or an
  acceptance criterion before the person with a block `Affected`: every story that hangs on it
  (found with `query story`) with ID, title and its sentence "As … I want …, so that …", and the
  full text of each affected criterion.

## 0.27

- **Manual or automated, as a field of its own** (US-0051, acceptance ADR-0022). A test result
  may carry `execution: manual`; without the field it is `automated`. In `req-results.json` it
  is a field, in a JUnit report a property of the test case or its suite. Level (what is tested)
  and execution (how) are independent. A manual result at a level other than `acceptance`, or
  without a level, is the new error 36 `manual-below-acceptance`. The column Acceptance names
  the execution as a word: `✅ proven · manual`, `· automated` or `· manual + automated`, and
  when red, the kind that is red.
- **The protocol linked in the column Acceptance** (US-0044). `render` links the protocol named
  in the field `test` of the result that decides the cell: a red one, otherwise the newest
  manual verdict, otherwise the newest automated run (newest by the date in the file name, then
  later in its file). With the environment in front (`<environment>: <path>`), only the path is
  linked. A `test` that names no file in the project gives no link and no error.
- **Open questions in the table of acceptance criteria** are listed again under Open questions
  in `docs/01-goals/README.md` (REQ-0065); before, only the list form was found.
- **Guided user acceptance test in acceptance** (acceptance ADR-0022, US-0012). The new skill
  `spine-accept-guide` checks the acceptance environment against a checklist
  (`integrations/user-acceptance-testing.md`: empty start, own home, invented test data, start
  from a copy), writes a protocol from the delivered template
  (`.spine/acceptance/templates/protocol.docx`) with `acceptance.pyz uat-protocol` to
  `acceptance/protocols/<date>-acceptance.docx` or `<date>-retest-<n>.docx`, reads the filled
  document back with `uat-read` (ok, nicht ok, unsicher, nicht geprüft, in any spelling), and
  after the person's approval transfers the verdicts with `uat-read --write` to
  `acceptance/runs/req-results.json` (`level: acceptance`, `execution: manual`, `test`
  `<environment>: <protocol>`; the latest verdict per criterion and environment counts) and sets
  complete stories to `validated` in a commit with `Spoke: acceptance`. A retest holds only the
  open points; an automated acceptance run keeps the manual verdicts.

## 0.26

- **One delivery, spokes per project** (ADR-0044, REQ-0159, US-0052). The branch `dist` brings
  the hub and every spoke (specification, implementation, security, acceptance) in one version;
  security and acceptance are no longer installed on their own. Each spoke lies in
  `.spine/<module>/` with its skills in `skills/` and its manifest `spoke.yaml`. The new profile
  field `modules` names the spokes a project uses; only their skills are set up in
  `.agents/skills/` and only their manifests in `.spine/spokes/`. Without the field,
  specification and implementation are in use, and a spoke that is already set up (such as
  security installed on its own before) stays so. The new command `spine.pyz modules` sets up
  the selection; the installation line runs it after unpacking, and `spine-update` runs it
  again. `spine-init` and `spine-adopt` ask which spokes to use, with a suggestion from what
  they find in the project; a skill may propose another spoke, which is added only after the
  person approves.
- **security and acceptance without downloads of their own** (security REQ-0013, acceptance
  REQ-0049). Both come only with spine, in its version; `security.py version` reports the version
  of spine and its installation line, `acceptance.pyz --version` names the version of spine it
  came with. The branches `dist-security` and `dist-acceptance` are no longer written.
- **docspine is the product name** (ADR-0045). The README and the standard call the whole
  docspine and spine its short form; folders, files and skills keep the name spine.
- **Delivered only when everything is green.** `build.py dist` runs the tests and the example
  cases of every module first and delivers nothing if one of them is red.

## 0.25

- **Acceptance criteria proven from outside** (ADR-0043, REQ-0154 to REQ-0158). An acceptance
  criterion is proven in the gate only if it or a requirement that refines it has a passing
  test at level `system`: a test that drives the system the way the user does. The profile
  gives JUnit tests their level with `test_levels`; `criterion_level` lowers the requirement
  where a system test makes no sense, with a reason among the deviations. The story shows
  ⚠️ no system test. After the update the check reports every criterion of a `verified` story
  that only tests of its parts prove: write a system test, or set the story back.
- **Skills for building** (implementation US-0040). `spine-build-connect` writes `test_levels`
  to match the test strategy and names the boundary of the system; `spine-build-code` writes a
  system test for every criterion, and a harness for it first if there is none;
  `spine-build-prove` reports a system test that does not drive that boundary.

## 0.24

- **Orientation** (REQ-0151 to REQ-0153). Every story begins with a generated head: ID and
  title, its epic and its status. Every index begins with a sentence on what the chapter holds
  after arc42. A building block shows the status of each requirement it realizes as an icon.
- **Readable overviews** (REQ-0146 to REQ-0150). The acceptance criteria of a story are a table
  with the columns criterion, text and refined by; `render` fills the columns gate and, in
  projects with acceptance, acceptance (this replaces the separate overview). `migrate` turns
  the lists into the table; the steps of the checker's own model version run again, so this
  reaches projects already on model 1.0. `render` writes an index into the README of
  `09-decisions/`, `01-goals/requirements/`, `05-building-blocks/`, `06-runtime/` and
  `08-concepts/`. The README shows the states of story and requirement as diagrams, explains
  gate and acceptance and points to the test strategy in chapter 8.
- **A successor must hold** (REQ-0145). An artifact superseded by an ADR that is neither
  `accepted` nor `superseded` is reported (`superseded-by-open-decision`, error 35).
- **The acceptance criterion is the unit** (ADR-0041, REQ-0135 to REQ-0143). An acceptance
  criterion is tested itself; a requirement only refines it with a rule, a number or a limit,
  and a criterion without requirement is no longer an error (former error 17). A test in the
  build named `US-0012 AC-3: …` proves the criterion in the gate. Every result may carry a test
  level after ISTQB (`level`: `component`, `integration`, `system`, `acceptance`); results at
  level `acceptance`, and those below `acceptance/runs/`, count only for `validated`. A story
  that is `verified` needs every criterion proven in the gate (`criterion-not-proven`, error
  34); a story whose criteria are all proven needs neither requirements nor `evidence`. `render` writes the proof of each criterion into the story. A story can be released for
  building: status `planned`. The test strategy of a project is a concept in chapter 8.
  `spine-spec-require` writes requirements only where they refine a criterion and releases a
  whole story (specification REQ-0087, REQ-0088); `spine-build-code` builds released stories
  and gives a criterion without requirement a test of its own, `spine-build-prove` reports a
  criterion its requirements cover only in part, and `spine-build-connect` writes the test
  strategy (implementation REQ-0095 to REQ-0098).
- **`spine-update` also moves the spokes** (REQ-0131 to REQ-0134). Calls of
  `.secspine/secspine.py` and `.accspine/accspine.pyz` in build files and CI configuration move
  to `.spine/security/security.py` and `.spine/acceptance/acceptance.pyz`; comments and the
  names of steps and jobs that name docspine, secspine or accspine now say spine, security or
  acceptance. A push lock of secspine in `.git/hooks/pre-push` is moved with
  `security.py install-hook`. Findings under `security-review/` and acceptance tests under
  `acceptance/` stay as they are.
- **`spine-update` leaves nothing behind** (REQ-0127 to REQ-0130). Calls of
  `.docspine/docspine.pyz` in build files and CI configuration move to `.spine/spine.pyz` with
  the folder, and where `AGENTS.md` or comments next to such a call name the tool docspine, they
  now say spine. The skill runs the new check before it proposes and lists what the update does
  not resolve by itself, for example a risk that is `closed` without a story. Changes of the
  person that are not committed are set aside for the update and restored afterwards.
- **Downloaded from the repository spine** (ADR-0039). Install and update with
  `curl -fsSL https://github.com/flaechsig/spine/archive/refs/heads/dist.tar.gz | tar -xz --strip-components=1`;
  `version` reads the newest version from there. Releases are tagged `spine/v<version>`. The
  spokes security and acceptance have their own branches, `dist-security` and `dist-acceptance`.
- **The architecture leads the building** (implementation ADR-0038). Integrations name
  `language`, `build_tool` and `test_framework` and are arranged by these axes.
  `spine-build-connect` records the integration as an ADR with the field `integration`
  and the constraint in chapter 2, and configures the build only once that ADR is accepted;
  if the build does not fit an accepted ADR, it reports the contradiction. `spine-build-code`
  reads language, framework, style and building block from the architecture before
  building, hands over when something is missing, and reports code that deviates.
- **One family, one folder** (ADR-0038). docspine is now the hub of spine. Everything lives
  below `.spine/`: the checker `.spine/spine.pyz`, `STANDARD.md`, the profile; the spokes
  specification and implementation, which come with the same download, in
  `.spine/specification/` (`METHOD.md`) and `.spine/implementation/`, each module with its own
  `MANIFEST`. The skills are named `spine-init`, `spine-adopt`, `spine-update`,
  `spine-spec-require`, `spine-spec-decide`, `spine-spec-impact`, `spine-build-connect` (was
  `gate`), `spine-build-code` (was `build`) and `spine-build-prove`. A project still in
  `.docspine/` is `old-layout`. **After the update, call `/spine-update`:** it moves the profile
  to `.spine/` and removes `.docspine/` and the `docspine-*` skills, as a commit of its own
  before the migration.
- **The model has a version, and the checker migrates** (ADR-0037). The profile records
  `model: "1.0"`. Without it, or with an older one, the check reports `model-not-migrated`;
  with a newer one `model-too-new`. `migrate --dry-run` lists the mechanical changes, `migrate`
  makes them on a clean working tree without committing: files of older versions, the
  profile in its old place, `requires` at ADRs that becomes `decisions`, old acceptance
  sections renamed and numbered, the model version. **After the update, call
  `/docspine-update`:** it commits the installation, runs the migration as a change of its
  own and does what needs judgement.
- **Skills follow the new rules** (METHOD 3.4, 8.2). `docspine-build` commits a release given
  during building on its own before any code, and sets the story to `in-progress` or
  `verified` in the same change as the requirement. `docspine-require` writes no requirement
  that only restates an acceptance criterion. `docspine-adopt` lists a done story that names
  a rejected or superseded requirement as a contradiction in its plan.
- **Spokes write only in their registered scope** (ADR-0036). A commit with the trailer
  `Spoke: <name>` may only do what `writes` in that spoke's manifest allows
  (`spoke-out-of-scope`). `validated` is reserved for the spoke responsible for acceptance or a
  person with evidence and verification (`reserved-status`).
- **The checker is the access for spokes** (standard 11, ADR-0034): `query <kind>` prints
  artifacts as JSON, `next-id <prefix>` the next free ID, counting local branches.
- **The way of working is its own document** (ADR-0034). Branches and teams, specifying and
  building, architecture impact, status change when building and the honest proof moved from
  `STANDARD.md` to `.docspine/METHOD.md`, with their section numbers. `STANDARD.md` keeps the
  model, the contract and the checker. The skills read both.
- **Spokes register what they add; broken links of the chain are reported** (ADR-0034).
  A spoke brings `.spine/spokes/<name>.yaml` with the prefixes, fields and values it adds and
  the model versions it works with (`spoke-model-mismatch`). A field, or a value of an
  optional field, that neither the model nor a spoke defines is `unknown-field`. New:
  `story-names-superseded`, `verified-with-open-question`, `risk-closed-without-story`.
- **Git is checked, and so are status changes** (standard 2.6, 3). The checker reports
  `not-a-git-repository`, checks every status change of a story or requirement since the
  main branch, commit by commit, and reports a change the model does not permit
  (`status-transition`), for example a requirement built without release. Release for
  building in a commit of its own. The main branch is `main_branch` in the profile,
  otherwise the target of `origin/HEAD`, `main` or `master`. A `validated` story needs a
  passing acceptance test for every criterion, or a proof by hand
  (`validated-without-acceptance`).
- **The model is a schema** (standard 3, ADR-0034). Kinds, fields, values, statuses and their
  transitions are defined in `model.yaml` inside the checker, model version 1.0. Nothing
  changes for a valid project. New story status `validated`: verified and accepted.
- **Rules with names** (standard 11, ADR-0035). Every finding names its rule by name and
  number: `status-behind-result (error 9): …` instead of `error 9: …`. The numbers stay.
  New command `explain <name or number>`: meaning, reason, typical cause and remedy of a
  rule. Skills refer to rules by name from now on.

## 0.23

- **Acceptance criteria with IDs** (standard 3.3, ADR-0031, replaces ADR-0030). The section
  is now `## Acceptance criteria` (German `## Akzeptanzkriterien`), and every acceptance
  criterion starts with its ID: `- AC-1: … (REQ-0040)`, or `- AC-2: UNKNOWN — open
  question: …`. New error 20: an acceptance criterion without ID, or an ID twice in the
  story. When the content of an acceptance criterion changes, it gets a new ID.
  Acceptance tests name the criterion they test (`US-0012 AC-3: …`, or `"criterion"` in
  `req-results.json`); error 10 reports a criterion the story does not have, so a test of a
  changed criterion stands out. **After the update, call `/docspine-update`:** it renames
  the section and numbers the existing items.
- **`addresses` means "needed to close the risk"** (standard 3.8, ADR-0032). A story that
  only touches, prepares or goes beyond a risk does not name it. The overview of chapter 11
  now shows the status of every story; run `render`. `docspine-update` lists risks whose
  stories should be reviewed.
- **Age of the version hint.** When `version` answers from its cache, it says when it last
  checked. The skills use `--now` when the person asks explicitly for a newer version.

## 0.22

- **Requirements name their decision** (standard 3.4, 3.5, ADR-0027). A requirement that
  follows from an ADR names it in the new field `decisions`; the ADR shows these
  requirements in a generated region. The ADR field `requires` is no longer used and is
  reported as error 1. New error 18: a requirement is `planned` or `implemented` although
  an ADR in its `decisions` is `proposed` or `rejected`. New error 19: an ADR supersedes
  an ADR that is not in force. **After the update, call `/docspine-update`:** it moves
  `requires` into `decisions` and lists requirements that mention an ADR only in their
  text. The context region of requirements now says "follows from" instead of "required
  by"; run `render`.
- **Acceptance as completeness probe** (standard 3.3, ADR-0030). A story may list its
  acceptance under `## Acceptance` (in the project language, e.g. `## Akzeptanz`): one
  observable result per item, in the words of whoever asked for it. Every item names its
  requirement or starts with `UNKNOWN`; new error 17 reports an item with neither, error 3
  a requirement that does not exist. Stories without the section are not affected.
  `docspine-require` writes the acceptance from the user's view before it drafts
  requirements.
- **Acceptance tests** (standard 8.1). A test case that names a story (`US-NNNN`) counts
  only for that story, never for a requirement in the same name, and is not part of the
  gate. `req-results.json` accepts entries with `"story"` instead of `"req"`. Error 10 also
  reports results for stories that do not exist.

## 0.21

- **Risks, security risks and technical debt with IDs** (standard 3.8, ADR-0029). Chapter 11
  can be a folder `docs/11-risks/` with one file per entry: `R-NNNN`, `SEC-NNNN` or
  `TD-NNNN`, status `open`, `accepted`, `closed` or `superseded`, optional `severity`. A
  story names what it works on in the new field `addresses`. `render` shows the stories at
  each risk and writes an overview grouped by kind into `docs/11-risks/README.md`. New
  error 16: a risk is `closed` while a story that addresses it is not done. `renumber`
  keeps the prefix of a risk. A single file `11-risks.md` without IDs still works;
  `docspine-update` offers to migrate numbered risks.
- **Other tools** (such as secspine) write into `docs/` only by these rules (standard 3.8).

## 0.20

- **Skills are named `docspine-*`** instead of `spine-*` (standard 2.2, ADR-0026), so that
  skills of several tools of the spine family (docspine, secspine, …) can live side by
  side in one project. Call `/docspine-init`, `/docspine-require` and so on. After the
  update, call `/docspine-update`: it removes the old folders `.agents/skills/spine-*`.
  Project skills named `docspine-*` must be renamed, because the prefix is now reserved.

## 0.19

- **Building blocks show only requirements in force** (standard 4). The generated
  region `realized` leaves out superseded and rejected requirements; they stay as
  history in their own files. Run `render` once after the update.

## 0.18

- **Hint on newer versions** (standard 11, ADR-0025). The new command
  `python3 .docspine/docspine.pyz version` shows whether a newer version exists, with
  its changelog entries and the installation command. It looks online at most once a
  day, keeps the answer in the user's cache folder (`--now` looks at once), and does
  not fail without a network. `spine-require`, `-impact`, `-decide`, `-build`, `-prove`
  and `-gate` run it when they start and offer to install a newer version.
- **The prefix `spine-` is reserved** for skills from docspine (standard 2.2). Project
  skills use other names, because an update overwrites `.agents/skills/spine-*` and
  removes folders docspine no longer delivers. The test for tool-specific folders now
  also covers the docspine skills: removing them must not lose any rule.
- **Four new skills complete the cycle:** `spine-impact` checks what a requirement means
  for the architecture and gives one verdict; `spine-decide` records a decision as an
  ADR; `spine-build` builds a released requirement, test first, hands back when the
  requirement or the architecture has a gap, and changes the status; `spine-prove`
  explains the check's errors and audits whether tests really prove the requirements.

## 0.17

- **Outdated diagram images are reported** (error 12, standard 9). The new command
  `python3 .docspine/docspine.pyz diagram` renders DOT and PlantUML sources to SVG with
  Graphviz or PlantUML and records a checksum of the source in the SVG; the check
  compares it. Existing SVGs without a checksum are reported until rendered once with
  `diagram`. Graphviz and PlantUML are needed only for this command.
- **`spine-adopt` learnt from its second run:** file extensions change in the move
  commit, so Git keeps the history; links resolve from the old location; relations the
  standard does not allow are listed in the plan; unchecked content of agent files goes
  to `docs/legacy/`.
- **`spine-adopt` learnt from its third run (3dPacMan):** a project may live in a
  subfolder of a repository; a `.gitignore` higher up that hides the installation is
  named; requirements written as prose get an EARS statement as a suggestion while the
  original text stays; an obligation without equivalent (`KANN`, `MAY`) becomes `SHOULD`
  with a note; a story with several epics keeps the first; features built after the
  documentation last changed become contradictions; links into build output become
  plain paths.
- **`spine-gate` without tests:** for a project without automated tests the check runs
  as a step of its own without test results, and requirements are proven by hand.

## 0.16

- **New skill `spine-adopt`** brings an existing project with code and documentation under
  docspine: it takes stock, proposes a target for every part in one plan, and moves the
  documentation on a branch, file moves before content changes so the history is kept.
- **`spine-gate` replaces an existing traceability gate** instead of running beside it, and
  moves requirement references from tags or comments into the test's display name.

## 0.15

- **Maven integration: integration tests.** Failsafe needs the same reporter setting as
  Surefire, otherwise requirements proven by integration tests count as not proven.
- **Narrow diagrams** (standard 9): Markdown readers cannot scale Mermaid diagrams; prefer
  top to bottom, few participants, short labels, details below the diagram.

## 0.14

- **Code spans stay in listed lines:** open questions and contradictions in the overview
  (`01-goals/README.md`) lost text in backticks. They are now listed as written.

## 0.13

- **The checker finds JUnit XML reports itself** anywhere in the repository; the profile
  field `test_reports` becomes optional and only limits the search.
- **The check may run as a separate step right after the build** (integration contract,
  standard 11), run by the continuous integration. The Maven integration uses this for
  multi-module projects instead of an extra module.
- **Maven integration corrected:** the reporter needs `usePhrasedTestCaseClassName`
  as well, otherwise a requirement ID in the display name of a class is lost. Notes on
  parameterized tests (`{displayName}` in the name pattern) and on multi-module projects
  (the check runs in a small last module).

## 0.12

- **Rules moved from the skills into the standard:** how the README is translated (2.4),
  what `AGENTS.md` contains (2.2), the requirement heading (3.4), quality goals become
  requirements (3.1), connecting the build is an ADR (11). `UNKNOWN` keeps its English
  keyword with the question in the project language (principle 6). The skills refer to
  these sections instead of repeating them.
- **`spine-init` names the main branch `main`** (`git init -b main`), independently of
  the machine's Git configuration. The remote instructions in the standard use the
  project's own main branch name.
- **Skills name conflicting instructions.** If an earlier instruction or a remembered
  note conflicts with a step, the skill says so and asks, instead of skipping the step
  silently (found in a trial: an old note suppressed `git init`, first commit and remote).
- **Error 12 is marked as not yet checked** in the standard. It applies only to large
  diagrams in DOT or PlantUML with a committed SVG; Mermaid diagrams cannot go stale.

## 0.11

- **Diagrams in Mermaid,** also on the README: ASCII art slipped out of place in many
  fonts (standard section 9).
- **Open decisions** in `docs/01-goals/README.md`: ADRs on `proposed` are listed, and
  the count of decisions links to the decisions folder.
- **Skills talk less:** compact proposals, short summaries, one approval per run except
  for steps that act outside the repository or are hard to undo, errors in plain words
  instead of numbers, "the check" instead of tool names.
- **`spine-init`** treats every folder as a real project, explains why Git, and that a
  remote is only needed for a team.

## 0.10

- **Small teams** (up to about five people, standard 2.7): every change on its own branch,
  merged only when `check` reports `OK`; IDs become final on the main branch.
- **New command `renumber OLD NEW`:** gives an artifact a new ID when two branches took
  the same number, updates every reference in `docs/`, and lists other files that still
  contain the old ID (such as test names).
- **Skills propose a branch** before writing on the main branch; `spine-init` makes the
  first commit and helps connecting a remote repository the team has created.

## 0.9

- **`spine-gate` also sets up a new build,** connected from the start, when the project
  has none yet; it picks the integration from the tool chain named in the constraints.
  The Maven integration has a tested minimal `pom.xml` for this.
- **`spine-gate` proposes the status change** for requirements whose tests already pass,
  in the same step, because a passing test on a `planned` requirement fails the build
  (error 9).
- **`spine-init`** recommends `spine-gate` before the first build file or test, also in
  `AGENTS.md`.
- **Specifying and building are separate.** `proposed` means described, `planned` means
  released for building; a person decides the release. Specification skills write no
  code; new requirements are always `proposed`; building works only on `planned`
  requirements. `spine-require` suggests the next story by default instead of building.
- **Git is a prerequisite** (standard 2.6), like Python. `spine-init` checks it, offers
  `git init` for a new folder, and offers the first commit at the end.
- **Positioning:** docspine is a way of developing with the documentation as its spine,
  from vision to code and proof. Designed for one person; small teams follow in 0.10.

## 0.8

- **New skill `spine-gate`:** recognises the tool chain, applies the matching integration
  step by step with explanations, and checks the result. The integrations travel with it
  in `.agents/skills/spine-gate/integrations/`.

## 0.7

- **Integration contract** in the standard (section 11): deliver test results, run
  `check` after the tests and fail the build on errors, keep `render` outside the build.
  `render` may run any time before `check`.
- **Integrations per tool chain** in the docspine repository under `integrations/`. First:
  `maven-junit5`, now including `check` in the Maven build (`exec-maven-plugin`).

## 0.6

- **Stricter proof.** An implemented requirement needs a passing test result or a proof
  by hand: `evidence` **and** `verification`. Implementation paths alone no longer count.
  Requirements proven by hand without `verification` now report error 8.
- **`check --without-tests`** checks the documentation without test results.
- **Order:** run the tests, then `render`, then `check`. `spine-init` writes this order
  into `AGENTS.md`, with the project's test command first.

## 0.5

- **Test results from JUnit XML reports.** The checker reads the reports named in the
  new profile field `test_reports`; each test case counts for every `REQ-NNNN` in its
  name or class name. For JUnit 5, put the ID in `@DisplayName`. Example for Maven:
  `examples/maven-junit5/` in the docspine repository. `req-results.json` still works.

## 0.4

- **New skill `spine-require`:** turns a need into a story with requirements (EARS), in
  dialogue, and checks the result.

## 0.3

- **No more `docs/STATUS.md`.** Counts, open questions, contradictions and chapters
  without content now appear in `docs/01-goals/README.md`, below the epics and stories.
  `spine-update` removes the old `docs/STATUS.md`.

## 0.2

- **Configuration moved to `.docspine/`.** `STANDARD.md` and `PROFILE.md` now live in
  `.docspine/`; `docs/` contains only documentation. `spine-update` moves an existing
  `docs/PROFILE.md` and removes `docs/STANDARD.md`.
- **No version in the profile.** The field `docspine:` in `PROFILE.md` is no longer used;
  `spine-update` removes it. Error 14 now compares the README with the installed standard.
- **New skill `spine-update`** to finish an update. `spine-init` only sets up.
- **`spine-init` writes first stories** for each theme.
- **The README** is based on arc42 and mentions the configuration files instead of
  linking them. Its English source is `.docspine/README.en.md`.
- **New:** `.docspine/MANIFEST` (delivered files), `.docspine/CHANGELOG.md` (this file),
  `.docspine/LICENSE` (0BSD).

## 0.1

First delivered version: standard, checker (`check`, `render`), skill `spine-init`.
