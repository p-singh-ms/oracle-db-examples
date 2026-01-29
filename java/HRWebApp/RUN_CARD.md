# Postgres Run Card (HRWebApp)

Set these environment variables for Tomcat (or your shell before launching Tomcat):

- DB_VENDOR=postgres
- JDBC_URL=jdbc:postgresql://localhost:5432/hrwebapp
- DB_USER=hr
- DB_PASSWORD=hrpw

Notes:
- The Docker compose file exposes Postgres on port 5432.
- The schema and seed data are auto-applied on first container start.
