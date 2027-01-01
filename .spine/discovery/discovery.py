#!/usr/bin/env python3
"""What discovery computes from the map, the epics and the stories of a project (US-0023, US-0024).

    python3 .spine/discovery/discovery.py progress    # what is reached and what is missing (JSON)
    python3 .spine/discovery/discovery.py assign      # code by the path patterns of the epics (JSON)
    python3 .spine/discovery/discovery.py close       # what the closing has to carry into docs/ (JSON)

Run from the root of the described project. All commands only read: the map, the files under
docs/01-goals/ and the file list of Git. The front matter is read with the YAML reader of spine
(.spine/spine.pyz), so the tool itself needs nothing but the standard library. The assignment works
on paths, never on the language of the code (docs/02-constraints.md).

A story, epic or building block whose front matter cannot be read does not stop progress or close:
it is listed under `unreadable` with the file and the error, and the rest is counted (US-0037).
"""

from __future__ import annotations

import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path.cwd()
MAP = Path("discovery/map.md")
EPICS = Path("docs/01-goals/epics")
STORIES = Path("docs/01-goals/stories")
OUTLINE = ["occasion", "existing-documentation", "vision", "constraints", "context",
           "building-blocks", "glossary", "quality-requirements"]
EPIC_STATES = ["proposed", "confirmed", "described", "assessed", "drilled"]
STORY_STATES = ["observed", "confirmed", "drilled", "accepted"]
# never code of the described system: the documentation, the map and the files of spine
NOT_CODE = ["docs/", "discovery/", ".spine/", ".agents/", ".claude/"]


def _frontmatter():
    sys.path.insert(0, str(ROOT / ".spine" / "spine.pyz"))
    try:
        from docspine import frontmatter
    except ImportError:
        raise SystemExit("spine is not set up here: .spine/spine.pyz is missing")
    return frontmatter


UNREADABLE: list = []   # files whose front matter could not be read, with the error (US-0037)


def read(path: Path) -> dict:
    data, _ = _frontmatter().parse((ROOT / path).read_text(encoding="utf-8"))
    return data or {}


def read_or_note(path: Path):
    """The front matter of a file, or None after noting the file and its error in UNREADABLE."""
    fm = _frontmatter()
    try:
        return read(path)
    except (fm.FrontMatterError, UnicodeDecodeError) as error:
        if not any(u["file"] == path.as_posix() for u in UNREADABLE):
            UNREADABLE.append({"file": path.as_posix(), "error": str(error).splitlines()[0]})
        return None


def read_all(folder: Path, pattern: str) -> dict:
    """{stem: front matter} of the readable files in a folder; the others go to UNREADABLE."""
    found = {}
    for p in sorted((ROOT / folder).glob(pattern)):
        data = read_or_note(folder / p.name)
        if data is not None:
            found[p.stem] = data
    return found


def read_map() -> dict:
    if not (ROOT / MAP).is_file():
        raise SystemExit(f"no map: {MAP} is missing")
    try:
        return read(MAP)
    except _frontmatter().FrontMatterError as error:
        raise SystemExit(f"the map cannot be read: {MAP}: {str(error).splitlines()[0]}")


def as_list(value) -> list:
    if value is None:
        return []
    return value if isinstance(value, list) else [value]


# --- assignment of code (US-0023) ---------------------------------------------------------------

def pattern_regex(pattern: str) -> re.Pattern:
    """A path pattern relative to the root: `*` within one folder, `**` across folders, `?` one
    character; a pattern ending in `/` or naming a folder means everything below it."""
    pattern = pattern.strip()
    while pattern.startswith("./"):
        pattern = pattern[2:]
    pattern = pattern.lstrip("/")
    out, i = "", 0
    while i < len(pattern):
        if pattern.startswith("**/", i):
            out, i = out + "(?:.*/)?", i + 3
        elif pattern.startswith("**", i):
            out, i = out + ".*", i + 2
        elif pattern[i] == "*":
            out, i = out + "[^/]*", i + 1
        elif pattern[i] == "?":
            out, i = out + "[^/]", i + 1
        else:
            out, i = out + re.escape(pattern[i]), i + 1
    if pattern.endswith("/"):
        return re.compile(out + ".*")
    return re.compile(out + "(?:/.*)?")


def matches(patterns, path: str) -> bool:
    return any(pattern_regex(p).fullmatch(path) for p in patterns)


def code_files(card: dict) -> list:
    """The files in Git, without the documentation, the map, spine and the excluded paths."""
    try:
        listed = subprocess.run(["git", "ls-files", "-z"], cwd=ROOT, capture_output=True,
                                check=True).stdout.decode("utf-8")
    except (OSError, subprocess.CalledProcessError):
        raise SystemExit("not a Git repository: the assignment works on the files in Git")
    excluded = NOT_CODE + [str(p) for p in as_list(card.get("excluded"))]
    return sorted(f for f in listed.split("\0") if f and not matches(excluded, f))


def folder(path: str) -> str:
    """The folder a file is shown under: at most two levels deep, `./` for the root."""
    parts = path.split("/")[:-1][:2]
    return "/".join(parts) + "/" if parts else "./"


def assignment(card: dict) -> dict:
    files = code_files(card)
    epics = [e for e in as_list(card.get("epics")) if isinstance(e, dict)]
    recorded = [u for u in as_list(card.get("unassigned")) if isinstance(u, dict)]
    by_epic, owners = [], {f: [] for f in files}
    for e in epics:
        patterns = [str(p) for p in as_list(e.get("code"))]
        found = [f for f in files if matches(patterns, f)]
        for f in found:
            owners[f].append(e.get("id"))
        by_epic.append({"id": e.get("id"), "patterns": patterns, "files": len(found),
                        "patterns_without_files": [p for p in patterns if not any(
                            pattern_regex(p).fullmatch(f) for f in files)]})
    without_epic = [f for f in files if not owners[f]]
    kept = []
    for u in recorded:
        hit = [f for f in without_epic if matches([str(u.get("path", ""))], f)]
        kept.append({"path": u.get("path"), "reason": u.get("reason"), "files": len(hit)})
    open_files = [f for f in without_epic if not matches([str(u.get("path", "")) for u in recorded], f)]
    groups = {}
    for f in open_files:
        groups[folder(f)] = groups.get(folder(f), 0) + 1
    return {
        "files": len(files),
        "epics": by_epic,
        "epics_without_patterns": [e["id"] for e in by_epic if not e["patterns"]],
        "epics_without_code": [e["id"] for e in by_epic if e["patterns"] and not e["files"]],
        "in_several_epics": sorted(f for f in files if len(owners[f]) > 1),
        "unassigned_recorded": kept,
        "open": [{"folder": k, "files": v} for k, v in sorted(groups.items())],
        "counts": {"assigned": sum(1 for f in files if owners[f]),
                   "unassigned_recorded": len(without_epic) - len(open_files),
                   "open": len(open_files)},
    }


# --- progress (US-0024) -------------------------------------------------------------------------

def progress(card: dict) -> dict:
    entries = [e for e in as_list(card.get("epics")) if isinstance(e, dict)]
    files = read_all(EPICS, "E-*.md")
    stories = list(read_all(STORIES, "US-*.md").values())
    questions = [q for q in as_list(card.get("questions")) if isinstance(q, dict)]
    mismatches = []

    def story_counts(items):
        counts = {s: 0 for s in STORY_STATES}
        for s in items:
            state = s.get("discovery")
            if state in counts:
                counts[state] += 1
            else:
                counts["without_field"] = counts.get("without_field", 0) + 1
        return counts

    epics = []
    for e in entries:
        eid = e.get("id")
        own = [s for s in stories if s.get("epic") == eid]
        counts = story_counts(own)
        epics.append({"id": eid, "title": (files.get(eid) or {}).get("title"), "state": e.get("state"),
                      "group": e.get("group"), "assessment": (files.get(eid) or {}).get("assessment"),
                      "stories": counts,
                      "questions": sum(1 for q in questions if q.get("step") == eid)})
        if eid not in files and not any(u["file"] == (EPICS / f"{eid}.md").as_posix() for u in UNREADABLE):
            mismatches.append({"epic": eid, "issue": "in the map, but no file in docs/01-goals/epics/"})
        if e.get("state") not in EPIC_STATES:
            mismatches.append({"epic": eid, "issue": f"unknown state {e.get('state')!r} in the map"})
        if e.get("state") in ("described", "assessed", "drilled") and not own:
            mismatches.append({"epic": eid, "issue": f"state {e.get('state')} in the map, but no story names it"})
        if e.get("state") == "drilled" and not (counts["drilled"] or counts["accepted"]):
            mismatches.append({"epic": eid, "issue": "state drilled in the map, but no story is drilled or accepted"})
        if e.get("state") in ("proposed", "confirmed") and (counts["drilled"] or counts["accepted"]):
            mismatches.append({"epic": eid, "issue": f"state {e.get('state')} in the map, but a story is drilled"})
    known = {e.get("id") for e in entries}
    for eid in files:
        if eid not in known:
            mismatches.append({"epic": eid, "issue": "file in docs/01-goals/epics/, but not in the map"})
    in_map = [s for s in stories if s.get("epic") in known]
    def assessed(items):
        values = [x.get("assessment") for x in items]
        return {"proven": values.count("proven"), "questioned": values.count("questioned")}

    groups = {}
    for q in questions:
        groups[str(q.get("group"))] = groups.get(str(q.get("group")), 0) + 1
    done = [k for k in OUTLINE if k in as_list(card.get("outline_done"))]
    result = {
        "outline": {"done": len(done), "of": len(OUTLINE), "missing": [k for k in OUTLINE if k not in done]},
        "epics": {"total": len(entries),
                  "by_state": {s: sum(1 for e in entries if e.get("state") == s) for s in EPIC_STATES},
                  "items": epics},
        "stories": {"total": len(in_map), "by_state": story_counts(in_map)},
        "assessments": {"epics": assessed([files[e] for e in files if e in known]), "stories": assessed(in_map)},
        "questions": {"total": len(questions), "by_group": groups},
        "mismatches": mismatches,
        "unreadable": UNREADABLE,
        "last_step": card.get("last_step"),
    }
    if any(e.get("code") for e in entries) or card.get("unassigned"):
        result["code"] = assignment(card)["counts"]
    return result


# --- closing (US-0027, US-0028) -----------------------------------------------------------------

BLOCKS = Path("docs/05-building-blocks")
WITHOUT_EPIC = BLOCKS / "ohne-epic.md"   # REQ-0015
ASSESSMENT = re.compile(r"^\*\*Einschätzung:\*\*\s*(.+)$", re.M)


def blocks() -> list:
    """The building blocks with their paths, without the block for code without epic."""
    found = []
    for path in sorted((ROOT / BLOCKS).glob("*.md")):
        rel = BLOCKS / path.name
        if path.name == "README.md" or rel == WITHOUT_EPIC:
            continue
        data = read_or_note(rel)
        if data is None:
            continue
        found.append({"file": rel.as_posix(), "title": data.get("title"),
                      "path": [str(x) for x in as_list(data.get("path"))]})
    return found


def block_of(path: str, known: list):
    for b in known:
        if matches(b["path"], path):
            return b["file"]
    return None


def unknown_lines() -> dict:
    """Every open question in docs/ (a line or list item starting with UNKNOWN), by file."""
    lines = {}
    for path in sorted((ROOT / "docs").rglob("*.md")):
        rel = path.relative_to(ROOT).as_posix()
        if path.name == "README.md":
            continue
        for line in path.read_text(encoding="utf-8").splitlines():
            if re.match(r"\s*(?:[-*]\s+|\|\s*[^|]*\|\s*)?UNKNOWN", line):
                lines.setdefault(rel, []).append(line.strip())
    return lines


def words(text: str) -> set:
    return {w for w in re.findall(r"\w{4,}", str(text).lower())}


def closing(card: dict) -> dict:
    entries = [e for e in as_list(card.get("epics")) if isinstance(e, dict)]
    stories = {k: (d, (ROOT / STORIES / f"{k}.md").read_text(encoding="utf-8"))
               for k, d in read_all(STORIES, "US-*.md").items()}
    epic_files = {k: (d, (ROOT / EPICS / f"{k}.md").read_text(encoding="utf-8"))
                  for k, d in read_all(EPICS, "E-*.md").items()}
    unexplored = [{"id": e.get("id"), "group": e.get("group"), "state": e.get("state"),
                   "file": (EPICS / f"{e.get('id')}.md").as_posix()}
                  for e in entries if e.get("state") in ("proposed", "confirmed")
                  or not any(s.get("epic") == e.get("id") for s, _ in stories.values())]
    # code without epic: recorded with its reason, open by folder; each with the block that holds it
    known = blocks()
    code = []
    if any(e.get("code") for e in entries) or card.get("unassigned"):
        files = code_files(card)
        owned = set()
        for e in entries:
            owned |= {f for f in files if matches([str(x) for x in as_list(e.get("code"))], f)}
        recorded = [u for u in as_list(card.get("unassigned")) if isinstance(u, dict)]
        rest = [f for f in files if f not in owned]
        for u in recorded:
            hit = [f for f in rest if matches([str(u.get("path", ""))], f)]
            code.append({"path": u.get("path"), "reason": u.get("reason"), "files": len(hit),
                         "block": block_of(hit[0], known) if hit else None})
        for f in rest:
            if any(matches([str(u.get("path", ""))], f) for u in recorded):
                continue
            code.append({"path": f, "reason": None, "files": 1, "block": block_of(f, known)})
    # collected questions: where they stand as open question in docs/, if anywhere
    open_lines = unknown_lines()
    questions = []
    for q in [q for q in as_list(card.get("questions")) if isinstance(q, dict)]:
        key = words(q.get("text"))
        where = [f for f, ls in open_lines.items()
                 if any(len(key & words(l)) >= max(2, len(key) * 2 // 3) for l in ls)]
        questions.append({"text": q.get("text"), "group": q.get("group"), "step": q.get("step"),
                          "in_documents": where})
    questioned = []
    for kind, items in (("epic", epic_files), ("story", stories)):
        for iid, (data, text) in items.items():
            if data.get("assessment") == "questioned":
                m = ASSESSMENT.search(text)
                questioned.append({"kind": kind, "id": iid, "title": data.get("title"),
                                   "reason": m.group(1).strip() if m else None})
    return {
        "unexplored_epics": unexplored,
        "code_without_epic": code,
        "without_block_file": WITHOUT_EPIC.as_posix(),
        "questions": questions,
        "occasion": card.get("occasion"),
        "questioned": questioned,
        "unreadable": UNREADABLE,
    }


def main(argv) -> int:
    if len(argv) != 1 or argv[0] not in ("progress", "assign", "close"):
        print(__doc__.strip().split("\n\n")[1], file=sys.stderr)
        return 2
    card = read_map()
    result = {"progress": progress, "assign": assignment, "close": closing}[argv[0]](card)
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
