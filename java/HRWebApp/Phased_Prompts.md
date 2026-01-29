## Prompt 1 — Repo intake + DB surface area map

**Goal:** Extract _exactly_ what the app needs from the database (tables/columns/queries/DML) so Postgres work is scoped.

**You provide:**

- Best: upload the **HRWebApp repo as a zip** (or paste key files: `pom.xml`, `JdbcBeanImpl.java`, controller(s), DAO(s), `web.xml`).
    

**Copy/paste prompt:**

```text
I’m doing an app-first migration of this JDBC webapp to Postgres.

Task:
1) Inventory all DB touchpoints: where connections are created, every SQL string, every table/view referenced, every column referenced, and which CRUD operations are used.
2) Produce a “Minimum Required Schema” list for Postgres: tables + columns + PK/FK + sequences/identity needed for the app to run.
3) Produce a “Dialect Risk List”: Oracle-isms I’m using (SYSDATE, NVL, sequences, ROWNUM, dual, quoted identifiers, etc.) with file+line references.
4) Output results as:
   - A one-page dependency map
   - A machine-friendly checklist (JSON) of tables/columns/queries

Constraints:
- Don’t change behavior or UI.
- Assume Tomcat 9, Java 11+.
- Current Oracle connection was working; Postgres is the target.
```

**What you should get back:**

- A precise list like: `EMPLOYEES(employee_id, first_name, ...)` + any other tables used
    
- The exact SQL statements and where they live
    
- A short “Oracle-isms” risk punchlist
    

**Gate to proceed:** you can see **all** SQL statements and **all** referenced tables/columns in one place.

---

## Prompt 2 — Generate the Postgres enablement PR (code diff + config toggle)

**Goal:** Make the app run against **either Oracle or Postgres** via config switch (no code edits per environment).

**You provide:**

- The inventory output from Prompt 1 (or I’ll regenerate if I have the repo)
    
- Your preferred switch (environment variable is easiest): `DB_VENDOR=oracle|postgres`
    

**Copy/paste prompt:**

```text
Using the DB inventory you produced, generate a single PR worth of changes to support Postgres while keeping Oracle working.

Deliverables:
1) A unified DB config approach (env vars or properties) so I can switch DB without code changes:
   - DB_VENDOR=oracle|postgres
   - JDBC_URL
   - DB_USER / DB_PASSWORD
2) A refactor that isolates connection creation in one place (ConnectionFactory or DataSource wrapper).
3) pom.xml changes:
   - Add Postgres JDBC driver (runtime scope)
   - Keep Oracle driver, but ensure no Oracle XML jars like xmlparserv2 are included in the WAR
4) SQL portability changes needed to run on Postgres (only where required; keep minimal).
5) Output as a patch/diff (file-by-file changes) + updated files contents.

Constraints:
- Keep the existing servlet/controller structure.
- Don’t introduce heavy frameworks (no Spring rewrite).
- Preserve current behavior and URLs.
- Favor minimal invasive edits.
```

**What you should get back:**

- A **diff** you can apply (or copy into your editor)
    
- New config mechanism (env vars)
    
- `pom.xml` with Postgres driver added
    
- Any required SQL tweaks (likely small)
    

**Gate to proceed:** you can build a WAR and deploy without editing code to switch DBs.

---

## Prompt 3 — Minimal Postgres “stub schema + seed” that makes the app work

**Goal:** App-first means we don’t fully migrate the Oracle schema yet — we create the _minimum_ Postgres schema/data to make the app functional.

**You provide:**

- The “Minimum Required Schema” list from Prompt 1
    
- Whether you want:
    
    - **Seeded demo data** (recommended), or
        
    - Empty tables (app might look “blank”)
        

**Copy/paste prompt:**

```text
Create a minimal Postgres setup that satisfies the app’s DB requirements.

Deliverables:
1) schema.sql: Postgres DDL for ONLY the required objects (tables, PKs, indexes, sequences/identity).
   - Use unquoted identifiers so queries like FROM EMPLOYEES work (case folding).
   - Choose sane types (employee_id int, salary numeric, etc.).
2) seed.sql: insert enough rows for the UI to show meaningful results (a handful of employees).
3) docker-compose.yml to run Postgres locally, auto-running schema.sql and seed.sql on startup.
4) A short run card: exact env vars to run the app against Postgres.

Constraints:
- Don’t attempt a full HR schema; just enough for app flows to work.
- Avoid quoted uppercase identifiers.
- Make it compatible with Postgres 15+.
```

**What you should get back:**

- `docker-compose.yml` + `/docker-entrypoint-initdb.d/schema.sql` + `seed.sql`
    
- A small “run card” showing the exact `JDBC_URL` (with `currentSchema=` if you use a non-public schema)
    

**Gate to proceed:** starting Postgres + deploying the WAR shows Employee List populated.

---

# Deep path: 6 prompts if you want parity + confidence

If you want this to be _migration-ready_ (not just “it runs”), run these after Fast Prompt 3:

## Prompt 4 — Side-by-side verification harness (Oracle vs Postgres)

```text
Build a lightweight verification harness:
1) A set of SQL checks that should match between Oracle and Postgres (counts, key lookups, sample rows, aggregates).
2) A curl-based smoke script that hits each app action (list, view employee, update salary if supported).
3) A results diff format (JSON) so we can compare outputs quickly.

Keep it dead simple: bash + SQL files is fine.
```

## Prompt 5 — “Oracle-isms elimination” backlog (ranked by payoff)

```text
Create a ranked backlog of portability improvements:
- SQL function replacements (NVL->COALESCE, SYSDATE->CURRENT_TIMESTAMP, etc.)
- Pagination patterns
- Date/time edge cases
- Transaction boundaries
- Identifier casing strategy
Include: risk, effort, and which file/SQL is affected.
```

## Prompt 6 — Make Postgres the default + keep Oracle as fallback

```text
Propose the final config strategy so Postgres is default:
- env var defaults
- secrets management for creds
- per-env profiles
- documentation updates (README)
Also add “escape hatches” to flip back to Oracle instantly.
```

---

# One “mega prompt” option (if you want maximum efficiency)

If you’re willing to **upload the repo zip** here, you can use this single prompt to combine 1–3:

```text
I uploaded the HRWebApp repo. I want an app-first migration to Postgres.

In one response, produce:
1) Full DB touchpoint inventory (SQL + tables/columns + CRUD).
2) A PR-style diff to support DB_VENDOR=oracle|postgres with env vars (JDBC_URL, DB_USER, DB_PASSWORD), adding Postgres JDBC dependency while keeping Oracle working and preventing Oracle XML jars from getting packaged.
3) Minimal Postgres schema.sql + seed.sql + docker-compose.yml to run the app successfully.
4) A short run card and a quick smoke test script.

Constraints: keep changes minimal; no framework rewrite; Tomcat 9 compatible; preserve behavior.
```

---
