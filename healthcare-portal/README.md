# Healthcare Member Portal

Secure login, role-based dashboards, member search, and real-time medical
history retrieval — built with Spring Boot, Hibernate, MySQL, and a plain
HTML/CSS/JS frontend.

See `docs/HLD.md` and `docs/LLD.md` for architecture and API design details.

## Tech Stack
- Java 17, Spring Boot 3.2 (Web, Security, Data JPA, Validation)
- Hibernate / MySQL
- JWT (jjwt) for stateless auth, BCrypt for password hashing
- Plain HTML/CSS/JavaScript frontend (no build tooling needed)
- Docker + docker-compose for containerized local/dev deployment

## Option A — Run with Docker Compose (recommended, no local Java/MySQL needed)

```bash
docker compose up --build
```

This starts MySQL and the app together. Once it's up:
- Portal: http://localhost:8080/login.html
- Demo admin: `admin / Admin@123`
- Demo provider: `dr.rao / Provider@123`

Stop with `docker compose down` (add `-v` to also wipe the MySQL volume).

## Option B — Run locally with Maven

Prerequisites: JDK 17, Maven 3.9+, a running MySQL 8 instance.

1. Create a database (or let the app create it — `createDatabaseIfNotExist=true`
   is already set):
   ```sql
   CREATE DATABASE member_portal;
   ```
2. Set environment variables (or edit `src/main/resources/application.properties`
   directly for local testing):
   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD=yourpassword
   export JWT_SECRET=some-long-random-string-at-least-32-chars
   ```
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Open http://localhost:8080/login.html

On first run, `DataSeeder` creates the demo admin/provider accounts and two
sample members automatically (only if the tables are empty).

## Project Structure

```
healthcare-portal/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── docs/
│   ├── HLD.md
│   └── LLD.md
└── src/main/
    ├── java/com/healthcare/portal/
    │   ├── config/        SecurityConfig, DataSeeder
    │   ├── controller/    Auth, Member, MedicalHistory, Admin
    │   ├── dto/
    │   ├── entity/        User, Member, MedicalHistory, Role
    │   ├── exception/
    │   ├── repository/
    │   ├── security/      JwtUtil, JwtAuthFilter, CustomUserDetailsService
    │   └── service/
    └── resources/
        ├── application.properties
        └── static/        login.html, admin-dashboard.html, provider-dashboard.html, css/, js/
```

## API Quick Reference

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/login` | public |
| GET | `/api/members?q=` | ADMIN, PROVIDER |
| POST/PUT/DELETE | `/api/members/**` | ADMIN |
| GET | `/api/medical-history/member/{id}` | ADMIN, PROVIDER |
| POST | `/api/medical-history` | ADMIN, PROVIDER |
| GET/POST | `/api/admin/users` | ADMIN |

Full contract in `docs/LLD.md`.

## Notes on Production Hardening (not included, but worth knowing for interviews)

- Rotate `jwt.secret` via a secrets manager (AWS Secrets Manager / Vault),
  never commit real secrets.
- Add refresh tokens if you need sessions longer than the access-token TTL.
- Add rate limiting on `/api/auth/login` to slow down brute-force attempts.
- Add audit columns (`created_by`, `created_at`, `updated_at`) for compliance
  in a real healthcare system (HIPAA-adjacent auditability).
- Move CORS `allowedOriginPatterns` from `*` to explicit frontend origin(s).
