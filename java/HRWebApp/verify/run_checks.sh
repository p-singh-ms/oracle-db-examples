#!/usr/bin/env bash
set -euo pipefail

OUT_DIR="${OUT_DIR:-verify/results}"
mkdir -p "$OUT_DIR"

# Postgres checks
if command -v psql >/dev/null 2>&1; then
  PGHOST="${PGHOST:-localhost}"
  PGPORT="${PGPORT:-55432}"
  PGDATABASE="${PGDATABASE:-hrwebapp}"
  PGUSER="${PGUSER:-hr}"
  PGPASSWORD="${PGPASSWORD:-hrpw}"
  export PGHOST PGPORT PGDATABASE PGUSER PGPASSWORD

  psql -f verify/postgres_checks.sql > "$OUT_DIR/postgres_checks.out"
fi

# Oracle checks (sqlplus or sqlcl)
if command -v sqlplus >/dev/null 2>&1; then
    ORACLE_CONNECT="${ORACLE_CONNECT:-hr/welcome@//localhost:1521/orcl}"
    sqlplus -s "$ORACLE_CONNECT" @verify/oracle_checks.sql > "$OUT_DIR/oracle_checks.out"
elif command -v sql >/dev/null 2>&1; then
    ORACLE_CONNECT="${ORACLE_CONNECT:-hr/welcome@//localhost:1521/orcl}"
    sql -S /nolog <<EOF > "$OUT_DIR/oracle_checks.out"
connect $ORACLE_CONNECT
@verify/oracle_checks.sql
exit
EOF
fi

# JSON diff format
python - <<'PY'
import json
from pathlib import Path

out_dir = Path("verify/results")

def parse_checks(path):
    if not path.exists():
        return {}
    data = {}
    for line in path.read_text().splitlines():
        line = line.strip()
        if not line:
            continue
        if line.lower().startswith('field separator is'):
            continue
        # Expect format: name|value
        if '|' not in line:
            continue
        name, value = line.split('|', 1)
        data[name.strip()] = value.strip()
    return data

pg = parse_checks(out_dir / "postgres_checks.out")
ora = parse_checks(out_dir / "oracle_checks.out")

result = {
    "postgres": pg,
    "oracle": ora,
    "diff": {k: {"postgres": pg.get(k), "oracle": ora.get(k)} for k in sorted(set(pg) | set(ora))}
}

(out_dir / "checks_diff.json").write_text(json.dumps(result, indent=2))
print(f"Wrote {out_dir / 'checks_diff.json'}")
PY
