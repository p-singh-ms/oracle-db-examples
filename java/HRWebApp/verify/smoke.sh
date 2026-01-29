#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080/JdbcWebSamples}"
USER_NAME="${APP_USER:-hrstaff}"
USER_PASS="${APP_PASSWORD:-hrstaff}"

OUT_DIR="${OUT_DIR:-verify/results}"
mkdir -p "$OUT_DIR"
COOKIE_JAR="$OUT_DIR/cookies.txt"

# Login (form auth)
curl -sS -c "$COOKIE_JAR" "$BASE_URL/login.html" > /dev/null
curl -sS -i -b "$COOKIE_JAR" -c "$COOKIE_JAR" \
  -d "j_username=${USER_NAME}&j_password=${USER_PASS}" \
  "$BASE_URL/j_security_check" > /dev/null

# 1) list employees
curl -sS -b "$COOKIE_JAR" "$BASE_URL/WebController" > "$OUT_DIR/list.json"

# 2) view employee by id
curl -sS -b "$COOKIE_JAR" "$BASE_URL/WebController?id=100" > "$OUT_DIR/employee_100.json"

# 3) search by first name prefix
curl -sS -b "$COOKIE_JAR" "$BASE_URL/WebController?firstName=Ste" > "$OUT_DIR/employee_by_name.json"

# 4) increment salary (POST)
curl -sS -b "$COOKIE_JAR" -X POST \
  -d "incrementPct=5" \
  "$BASE_URL/WebController" > "$OUT_DIR/increment_salary.json"

# Compose a lightweight JSON result summary
cat > "$OUT_DIR/smoke_results.json" <<EOF
{
  "base_url": "${BASE_URL}",
  "login_user": "${USER_NAME}",
  "artifacts": {
    "list": "list.json",
    "employee_100": "employee_100.json",
    "employee_by_name": "employee_by_name.json",
    "increment_salary": "increment_salary.json"
  }
}
EOF

echo "Smoke artifacts written to: $OUT_DIR"
