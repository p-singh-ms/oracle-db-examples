# HRWebApp Migration Report

Date: 2026-01-29
Scope: Oracle JDBC webapp migration to Postgres with dual-run support

## Summary
- Added vendor-aware DB configuration (env-driven) and centralized connection handling.
- Added Postgres driver dependency (runtime) while keeping Oracle driver exclusions.
- Implemented Postgres-compatible salary increment logic (SQL path) with Oracle stored-proc fallback.
- Created minimal Postgres schema + seed data and a local Docker setup.
- Built a verification harness (SQL checks + curl-based smoke tests + diff JSON).
- Documented runtime configuration and local run steps.

## Key Code Changes
- Connection/config refactor:
  - [src/main/java/com/oracle/jdbc/samples/config/DatabaseConfig.java](src/main/java/com/oracle/jdbc/samples/config/DatabaseConfig.java)
  - [src/main/java/com/oracle/jdbc/samples/config/ConnectionFactory.java](src/main/java/com/oracle/jdbc/samples/config/ConnectionFactory.java)
- Vendor-aware data access + Postgres salary increment logic:
  - [src/main/java/com/oracle/jdbc/samples/bean/JdbcBeanImpl.java](src/main/java/com/oracle/jdbc/samples/bean/JdbcBeanImpl.java)
- Dependency update:
  - [pom.xml](pom.xml)

## Postgres Assets
- DDL: [schema.sql](schema.sql)
- Seed data: [seed.sql](seed.sql)
- Local DB: [docker-compose.yml](docker-compose.yml)
- Run card: [RUN_CARD.md](RUN_CARD.md)
- Quickstart: [README-POSTGRES.md](README-POSTGRES.md)

## Verification Harness
- SQL checks:
  - [verify/checks.sql](verify/checks.sql)
  - [verify/postgres_checks.sql](verify/postgres_checks.sql)
  - [verify/oracle_checks.sql](verify/oracle_checks.sql)
- Smoke tests:
  - [verify/smoke.sh](verify/smoke.sh)
- All-in-one runner:
  - [verify/run_all.sh](verify/run_all.sh)
- Outputs:
  - [verify/results/checks_diff.json](verify/results/checks_diff.json)
  - [verify/results/smoke_results.json](verify/results/smoke_results.json)

## Runtime Configuration (Postgres default)
- DB_VENDOR=postgres
- JDBC_URL=jdbc:postgresql://localhost:55432/hrwebapp
- DB_USER=hr
- DB_PASSWORD=<set via secret/env>

Oracle escape hatch:
- DB_VENDOR=oracle
- JDBC_URL=jdbc:oracle:thin:@//<host>:1521/<service>
- DB_USER=<oracle user>
- DB_PASSWORD=<oracle password>

## Portability Backlog (Top)
1. Remove Oracle REF CURSOR stored-proc dependency (high risk).
2. Remove Oracle JDBC cursor types (high risk).
3. Externalize hard-coded Oracle defaults (high risk).

## Notes
- Postgres host port set to 55432 to avoid conflicts with local Postgres on 5432.
- Tomcat env vars persisted via /opt/homebrew/opt/tomcat@9/libexec/bin/setenv.sh.
- Oracle checks require `sqlplus` or `sql` (SQLcl).
