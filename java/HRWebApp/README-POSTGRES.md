# HRWebApp Postgres Quickstart

1. Start Postgres:
   - Use the docker-compose.yml in this folder to bring up Postgres 15 with seed data.
2. Configure Tomcat env vars:
   - DB_VENDOR=postgres
   - JDBC_URL=jdbc:postgresql://localhost:55432/hrwebapp
   - DB_USER=hr
   - DB_PASSWORD=hrpw
3. Deploy the WAR and open the UI.

The schema only includes the minimal objects required by the app.
