# High-Level Design — Healthcare Member Portal

## 1. Purpose
A web portal that lets healthcare providers and administrators securely log in,
search members, and retrieve/update medical history in real time, with access
scoped by role.

## 2. Architecture Overview

```
                +-------------------+
                |   Browser (UI)    |
                |  login/admin/     |
                |  provider pages   |
                +---------+---------+
                          | HTTPS (JSON over REST)
                          v
              +-----------------------+
              |   Spring Boot App     |
              |  (single deployable)  |
              |------------------------
              | Controller Layer      |  <- REST endpoints, input validation
              | Security Layer        |  <- JWT filter, RBAC (@PreAuthorize)
              | Service Layer         |  <- business logic, transactions
              | Repository Layer      |  <- Spring Data JPA / Hibernate
              +-----------+-----------+
                          |
                          v
                  +---------------+
                  |    MySQL      |
                  +---------------+
```

The system is a single Spring Boot monolith for this phase (deliberate choice —
matches team size and delivery timeline), but is layered so the persistence
and service layers could be extracted into separate services later without
touching the controller contracts.

## 3. Components

| Component | Responsibility |
|---|---|
| Static frontend (HTML/CSS/JS) | Login form, role-specific dashboards, calls REST API with fetch() |
| AuthController / AuthService | Authenticates credentials, issues JWT |
| JwtAuthFilter | Validates JWT on every request, populates Spring Security context |
| MemberController / MemberService | Member search, onboarding, profile management |
| MedicalHistoryController / MedicalHistoryService | Real-time medical history retrieval and entry |
| AdminController | User/account management (ADMIN only) |
| MySQL | Persistent store for users, members, medical history |

## 4. Authentication Flow

1. User submits username/password to `POST /api/auth/login`.
2. `AuthenticationManager` delegates to `CustomUserDetailsService`, which loads
   the user from MySQL and compares the BCrypt hash.
3. On success, `JwtUtil` issues a signed JWT (HS256) containing the username
   (subject) and role as a claim, with a configurable expiry.
4. The frontend stores the token (browser storage) and sends it as
   `Authorization: Bearer <token>` on every subsequent request.
5. `JwtAuthFilter` runs once per request: validates signature + expiry,
   extracts the username, loads authorities, and populates the
   `SecurityContext` so `@PreAuthorize` checks can run.

## 5. Role-Based Access Control (RBAC)

| Capability | ADMIN | PROVIDER |
|---|---|---|
| Login | ✅ | ✅ |
| Search members | ✅ | ✅ |
| View medical history | ✅ | ✅ |
| Add medical history entry | ✅ | ✅ |
| Onboard / edit / deactivate members | ✅ | ❌ |
| Manage portal users | ✅ | ❌ |

Enforced at two levels for defense in depth:
- **URL-level** in `SecurityConfig` (`authorizeHttpRequests`)
- **Method-level** via `@PreAuthorize` on controller methods

## 6. Data Model (summary — see LLD for full field list)

- **User** (login identity + role)
- **Member** (healthcare member record)
- **MedicalHistory** (many-to-one with Member; one row per visit)

## 7. Non-Functional Considerations

- **Security**: passwords hashed with BCrypt, JWT signed with HS256,
  stateless sessions (no server-side session state), CORS restricted at the
  filter chain.
- **Scalability**: stateless auth means the app can run behind a load
  balancer with multiple replicas without sticky sessions.
- **Auditability**: `MedicalHistory.attendingProvider` and `visitDate`
  preserve a basic audit trail per entry; can be extended with created_by /
  created_at columns.
- **Deployment**: containerized with Docker; `docker-compose.yml` wires the
  app to a MySQL container for local/dev parity.
