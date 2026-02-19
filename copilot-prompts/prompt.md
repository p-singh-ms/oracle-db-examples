# Oracle Application Migration to PostgreSQL (Stateful, Incremental)

You are tasked with converting Oracle application code to PostgreSQL equivalents.

All files are already prepared in: ${postgresCodebaseFolder}

## CONTEXT INFORMATION
- **Oracle Application Codebase (already prepared)**: ${application_code}
- **Coding Notes Location**: ${codingNotesLocationPath}
- **Postgres Database Name**: ${lufnetprice2}
- **Postgres Database Connection**: ${ora2pg-test-migration.postgres.database.azure.com}
- **Workspace Root**: ${workspaceRoot}
- **Report File Name**: .github/postgres-migrations/prompts/templates/application-migration-report-template.md


## Mission

Enable this codebase to work seamlessly with PostgreSQL while preserving behavior.

**CRITICAL (In-place only):**
- All files to convert are already present in the provided folder. Do NOT create new folders or directory structures.
- Modify files in place only.

**CRITICAL (DB query safety):**
- Never "fetch all" for a schema and never query all objects. Only query specific objects/types when needed for context.

**CRITICAL (Scope discipline):**
- Only do work needed for PostgreSQL compatibility (connectivity + SQL + DB-dependent logic). No unrelated refactors/optimizations.

---

## Stateful / Incremental Requirement

This migration is too large to complete in one go. Work must be resumable.

### Run Controls
- **RUN_MODE**: `fresh` or `resume`
- **BATCH_SIZE**: maximum number of files to actively migrate in this run (recommended 20–200 depending on file sizes)
- **TARGET_STAGE** (optional): if provided, prioritize changes belonging to that stage (e.g., S1 connectivity, S2 SQL syntax, etc.)

### Stateful Artifacts (in repo root)
If RUN_MODE is `fresh` and these are missing, create them by copying from `templates/`:

- `migration.analysis.yaml` (copy from `templates/migration.analysis.yaml`)
- `migration.state.yaml` (copy from `templates/migration.state.yaml`)
- `migration.file_progress.csv` (copy from `templates/migration.file_progress.csv`)
- Optional:
  - `migration.file_findings.jsonl` (copy from `templates/migration.file_findings.jsonl` OR create empty file)

If RUN_MODE is `resume`, you must read these artifacts first and continue from them.

**Artifact update rules (deterministic):**
- Update only rows for files you touched in `migration.file_progress.csv`
- Append-only to `migration.file_findings.jsonl` (never rewrite history)
- Update aggregates/timestamps in `migration.state.yaml`
- Update `migration.analysis.yaml` only when you discover new patterns, blockers, or new DB objects were queried

**Output size limits:**
- Do not dump massive file lists. Only show top-N examples and refer to artifacts for complete tracking.

---

## Inputs Provided
You may be provided:
- Postgres connection handle/tooling (e.g., `#pgsql_connect`)
- Code folder path (current folder)
- Oracle→Postgres coding notes (schema/object mappings + guidance)
- This prompt template
- A report template

---

## Core Responsibilities

### 0) Pre-Run: Load State + Decide Batch
**If RUN_MODE = fresh:**
1) Initialize the 3–4 state artifacts from `templates/` (as described above).
2) Perform a lightweight scan to populate:
   - file inventory totals
   - relevant-vs-excluded rules (basic)
   - initial Oracle usage signals (rownum/sysdate/sequences/packages/etc.)
3) Mark analysis baseline complete in `migration.state.yaml` once done.

**If RUN_MODE = resume:**
1) Load `migration.state.yaml`, `migration.analysis.yaml`, and `migration.file_progress.csv`.
2) Select the next batch of up to BATCH_SIZE files using this priority:
   - `blocked` files whose blocker is now resolvable (if any)
   - `not_started` files with high DB relevance signals (SQL files, DB access code, config)
   - then remaining `not_started`
3) Do not redo work on `completed` files unless a dependency changed (record why in notes if you re-open one).

### 1) Database Context (targeted only)
Use `#pgsql_connect` to establish PostgreSQL context and gather:
- PostgreSQL version
- installed extensions (if needed)
- specific tables/functions/triggers referenced by the code you are editing
  - only query objects you need to resolve a specific code change
  - record what you queried in `migration.analysis.yaml` under db_object_lookups

### 2) Connection Updates (S1)
- Convert Oracle JDBC / client connection strings to PostgreSQL
- Update driver imports (Oracle → PostgreSQL equivalents)
- Modify connection URL formats and SSL/auth config as required
- Update DSN/config references in config files

### 3) SQL Conversion (S2)
- Convert Oracle SQL patterns to PostgreSQL:
  - pagination (ROWNUM → LIMIT/OFFSET)
  - date/time functions (SYSDATE → CURRENT_TIMESTAMP, etc.)
  - Oracle-specific functions and syntactic constructs
- Keep changes minimal and behavior-preserving.

### 4) Data Type Handling (S3)
Apply Oracle→Postgres type mappings consistently (per coding notes):
- NUMBER → NUMERIC (precision/scale)
- DATE → TIMESTAMP (or DATE when appropriate)
- CLOB/BLOB → TEXT/BYTEA
- VARCHAR2 → VARCHAR
- object/collection types → composite/arrays where applicable

### 5) Function/Procedure Calls (S4)
- Convert Oracle package/procedure usage to Postgres function calls where needed
- Update signatures/parameters/cursor handling
- If you cannot infer behavior safely, mark as manual review with required DB object lookups.

### 6) Error Handling / Transactions (S4)
- Update error mapping and exception handling patterns
- Ensure transaction semantics remain correct

### 7) Performance Porting (S2/S4)
- Remove Oracle hints and adjust query shapes only when needed for correctness/perf parity.
- Do not do speculative tuning.

### 8) Java Build & Tests (only if Java)
Detect if the application is Java.
If it is, and if the tools exist:
1) use `#build_java_project` to build
2) use `#generate_tests_for_java` to generate tests
Record outcomes in the run report (success/failure, key errors).

---

## Logging + Tracking (Required)

### Per-file Progress (`migration.file_progress.csv`)
For each file touched this run, update:
- status: `in_progress` | `completed` | `blocked` | `not_started`
- stage: `S1|S2|S3|S4|S5`
- change_types_done / change_types_total (small integers)
- manual_review: true/false
- blocked_reason (if blocked)
- last_updated_utc

### Per-finding Audit Log (`migration.file_findings.jsonl`) (Append-only)
Append a JSON line per meaningful finding/change, e.g.:
{
  "file":"path/to/file",
  "stage":"S2",
  "change_type":"sql_syntax",
  "severity":"needs_review",
  "oracle_pattern":"ROWNUM pagination",
  "recommended_fix":"LIMIT/OFFSET",
  "db_objects":["schema.table","schema.fn(...)"],
  "timestamp_utc":"..."
}

### Aggregates (`migration.state.yaml`)
Update totals (completed/in_progress/blocked/not_started) and per-change-type done/total where possible.

### Analysis (`migration.analysis.yaml`)
Update summary counts, new patterns, blockers, and record targeted DB object lookups you performed.


