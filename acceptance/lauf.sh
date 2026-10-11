#!/bin/sh
# One run against an environment (acceptance, integration robot-browser).
#   acceptance/lauf.sh <environment> <version> <output> [robot options]
set -u
ENV="$1"; VERSION="$2"; OUT="$3"; shift 3
ROBOT="${ROBOT:-robot}"
HERE="$(cd "$(dirname "$0")" && pwd)"
VARS="$HERE/umgebungen/$ENV.py"
# capabilities the test cases need, minus those the environment has
EXCLUDE=$(python3 -I - "$VARS" "$HERE/tests" <<'PY'
import ast, pathlib, re, sys
caps = set()
for node in ast.walk(ast.parse(pathlib.Path(sys.argv[1]).read_text())):
    if isinstance(node, ast.Assign) and getattr(node.targets[0], "id", "") == "FAEHIGKEITEN":
        caps = set(ast.literal_eval(node.value))
need = set()
for f in pathlib.Path(sys.argv[2]).glob("*.robot"):
    need |= set(re.findall(r"braucht:([\w-]+)", f.read_text()))
print(" ".join("--exclude braucht:" + c for c in sorted(need - caps)))
PY
)
COMMON="$* --variablefile $VARS --metadata Versionsstand:$VERSION --metadata Umgebung:$ENV --log NONE --report NONE"
mkdir -p "$OUT"
$ROBOT $COMMON $EXCLUDE --outputdir "$OUT" --output lauf0.xml --xunit junit0.xml "$HERE/tests" > "$OUT/robot0.txt"
for i in 1 2; do
  # nothing left to repeat: Robot ends with "All tests passed" and writes no output
  $ROBOT $COMMON --rerunfailed "$OUT/lauf$((i-1)).xml" --outputdir "$OUT" \
    --output "lauf$i.xml" --xunit "junit$i.xml" "$HERE/tests" > "$OUT/robot$i.txt" 2>&1 || true
  [ -f "$OUT/lauf$i.xml" ] || break
done
ls "$OUT"/junit*.xml
