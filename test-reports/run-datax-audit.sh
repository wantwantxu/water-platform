#!/bin/bash
set -euo pipefail
ROOT=/tmp/water-datax-audit
SCRIPT=/d/Work/Code/my/water-platform/water-business/src/main/resources/scripts/shell/datax_incremental_sync.sh
trap 'rm -rf "$ROOT"' EXIT
rm -rf "$ROOT"
mkdir -p "$ROOT/home/bin" "$ROOT/artifacts"
PYTHON_BIN='/c/Users/11530/AppData/Roaming/uv/python/cpython-3.12.16-windows-x86_64-none/python.exe'
printf '#!/bin/bash\nexec "%s" "$@"\n' "$PYTHON_BIN" > "$ROOT/home/bin/python"
chmod +x "$ROOT/home/bin/python"
export PATH="$ROOT/home/bin:$PATH"
export DATAX_HOME="$ROOT/home"
export SQLSERVER_JDBC_URL='jdbc:sqlserver://audit;encrypt=true'
export SQLSERVER_USERNAME='audit-user'
export SQLSERVER_PASSWORD='p"ass\word$secret'
export POSTGRESQL_JDBC_URL='jdbc:postgresql://audit/postgres'
export POSTGRESQL_USERNAME='audit-writer'
export POSTGRESQL_PASSWORD='pg"ass\word$secret'
mkdir -p "$DATAX_HOME/bin"
cat > "$DATAX_HOME/bin/datax.py" <<'PY'
import json
import os
from pathlib import Path
import shutil
import sys

with open(sys.argv[1], encoding="utf-8") as stream:
    job = json.load(stream)
reader = job["job"]["content"][0]["reader"]["parameter"]
writer = job["job"]["content"][0]["writer"]["parameter"]
assert reader["password"] == os.environ["SQLSERVER_PASSWORD"]
assert writer["password"] == os.environ["POSTGRESQL_PASSWORD"]
table = reader["connection"][0]["table"][0].split(".")[-1]
shutil.copyfile(sys.argv[1], str(Path(os.environ["ARTIFACT_DIR"]) / (table + ".json")))
if table == "ST_RIVER_R" and os.environ.get("FAIL_RIVER") == "1":
    sys.exit(2)
PY
export ARTIFACT_DIR="$ROOT/artifacts"

if env -i PATH="$PATH" DATAX_HOME="$ROOT/home" bash "$SCRIPT" >/dev/null 2>&1; then
    echo 'missing environment variables unexpectedly succeeded' >&2
    exit 1
fi
echo 'PASS missing environment variables fail closed'

DEFAULT_START_TIME='2025-01-01 00:00:00' bash "$SCRIPT" || {
    python - "$DATAX_HOME/logs" <<'PY'
from pathlib import Path
import sys
for path in Path(sys.argv[1]).glob("*"):
    print(path.read_text(encoding="utf-8", errors="replace"))
PY
    exit 1
}
[ "$(find "$ARTIFACT_DIR" -name '*.json' | wc -l)" -eq 3 ]
[ "$(cat "$DATAX_HOME/state/last_sync_time.txt")" != '2025-01-01 00:00:00' ]
python - "$ARTIFACT_DIR" <<'PY'
import json
from pathlib import Path
import sys
for path in Path(sys.argv[1]).glob("*.json"):
    with path.open(encoding="utf-8") as stream:
        json.load(stream)
PY
echo 'PASS success generates three valid jobs, preserves special-character passwords, advances state'

printf '%s\n' '2026-11-27 10:00:00' > "$DATAX_HOME/state/last_sync_time.txt"
rm -f "$ARTIFACT_DIR"/*.json
set +e
FAIL_RIVER=1 bash "$SCRIPT"
status=$?
set -e
[ "$status" -eq 1 ]
[ "$(cat "$DATAX_HOME/state/last_sync_time.txt")" = '2026-11-27 10:00:00' ]
echo 'PASS failed job returns nonzero and does not advance state'
echo 'All DataX script simulations passed'
