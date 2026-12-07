# SmartCampus

SmartCampus contains the administration application and a separate Spring
Boot student application. Both use the shared Supabase `public.utilisateur`
and reservation tables.

The two applications are currently maintained in separate working copies and
branches of the same Git remote. Publishing one branch does not publish
changes from the other working copy.

## Prerequisites

- JDK 21 or later
- Docker Desktop with Docker Compose
- Access to the shared Supabase project and its PostgreSQL connection settings
- A local checkout of the student application to test the complete SSO flow

Never commit database credentials or share them in source code. The admin
Compose stack reads `.env` from this repository's root; Maven does not load
`.env` automatically.

## Start both applications on Windows

1. Create a local, untracked `.env` file in the SmartCampus root and fill in
   the connection values from the shared Supabase project:

   ```dotenv
   DB_URL=jdbc:postgresql://<pooler-host>:5432/postgres
   DB_USERNAME=postgres.<project-ref>
   DB_PASSWORD=<database-password>
   ```

2. Start the admin portal from the SmartCampus root:

   ```powershell
   docker compose up --build
   ```

   Open `http://localhost:8083`. The backend uses port 8082 inside Docker and
   is not exposed directly on the host.

3. In a second PowerShell terminal, set the same database values and start the
   student application:

   ```powershell
   Set-Location 'C:\path\to\Smart_Campus_Etudiant'
   $env:DB_URL = 'jdbc:postgresql://<pooler-host>:5432/postgres'
   $env:DB_USERNAME = 'postgres.<project-ref>'
   $env:DB_PASSWORD = '<database-password>'
   $env:SMARTCAMPUS_SSO_TRUSTED_ORIGIN = 'http://localhost:8083'
   $env:SMARTCAMPUS_LOGIN_URL = 'http://localhost:8083/'
   .\mvnw.cmd spring-boot:run
   ```

   Replace the example path and connection placeholders with local values.
   Open `http://localhost:8084` to access the student portal directly. In the
   normal flow, students sign in at `http://localhost:8083` and are redirected
   to port 8084 by SSO. These environment variables apply only to that
   PowerShell terminal.

## Shared Supabase database and SSO

Back up the database before applying migrations. If not already applied, run
`auth-admin/database/02_migrate_to_shared_public.sql` in the Supabase SQL
Editor using a PostgreSQL role with the privileges required by the script.
This migration changes the reservation reference to `utilisateur_id` and
keeps the legacy `etudiant` table intact.

For SSO, run `auth-admin/database/03_create_student_sso_tickets.sql` once in
the Supabase SQL Editor. The admin login issues a short-lived, single-use
ticket for student accounts; the ticket is posted to the student application
and is never placed in the URL.

## Tests

```powershell
Set-Location auth-admin
.\mvnw.cmd -B test
```

In the student project, run `.\mvnw.cmd -B test`. The admin frontend is built
inside Docker when using `docker compose up --build`.
