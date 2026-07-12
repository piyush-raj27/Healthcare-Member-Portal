# Low-Level Design — Healthcare Member Portal

## 1. Package Structure

```
com.healthcare.portal
├── config/           SecurityConfig, DataSeeder
├── controller/       AuthController, MemberController, MedicalHistoryController, AdminController
├── dto/              LoginRequest, LoginResponse, MemberDTO, MedicalHistoryDTO
├── entity/           User, Member, MedicalHistory, Role (enum)
├── exception/        ResourceNotFoundException, InvalidCredentialsException, GlobalExceptionHandler
├── repository/       UserRepository, MemberRepository, MedicalHistoryRepository
├── security/         JwtUtil, JwtAuthFilter, CustomUserDetailsService
└── service/          AuthService, MemberService, MedicalHistoryService
```

## 2. Data Model (class-level)

**User**
| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| username | String | unique |
| password | String | BCrypt hash |
| fullName | String | |
| role | enum(ADMIN, PROVIDER) | |
| enabled | boolean | |

**Member**
| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| memberId | String | unique, external-facing (e.g. MBR-100234) |
| firstName / lastName | String | indexed on lastName for search |
| dateOfBirth | LocalDate | |
| phone / email | String | |
| planType | String | Gold / Silver / Bronze |
| active | boolean | soft-delete flag |
| medicalHistory | List\<MedicalHistory\> | one-to-many, cascade ALL |

**MedicalHistory**
| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| member | Member | many-to-one, FK |
| visitDate | LocalDate | |
| diagnosis | String | |
| diagnosisCode | String | ICD-10 style code |
| treatment | String | |
| attendingProvider | String | |
| notes | String | |

## 3. REST API Contract

### Auth
| Method | Path | Access | Body | Response |
|---|---|---|---|---|
| POST | `/api/auth/login` | public | `{username, password}` | `{token, username, fullName, role, expiresInMillis}` |

### Members
| Method | Path | Access | Notes |
|---|---|---|---|
| GET | `/api/members?q=&page=&size=` | ADMIN, PROVIDER | paginated search by name/memberId |
| GET | `/api/members/{id}` | ADMIN, PROVIDER | single member |
| POST | `/api/members` | ADMIN | create member |
| PUT | `/api/members/{id}` | ADMIN | update member |
| DELETE | `/api/members/{id}` | ADMIN | soft-deactivate |

### Medical History
| Method | Path | Access | Notes |
|---|---|---|---|
| GET | `/api/medical-history/member/{memberId}` | ADMIN, PROVIDER | history sorted by visitDate desc |
| POST | `/api/medical-history` | ADMIN, PROVIDER | add a visit entry |

### Admin
| Method | Path | Access | Notes |
|---|---|---|---|
| GET | `/api/admin/users` | ADMIN | list portal users |
| POST | `/api/admin/users` | ADMIN | create a portal user (admin or provider) |

## 4. JWT Design

- Algorithm: HS256, symmetric key from `jwt.secret` (env-configurable).
- Claims: `sub` = username, `role` = ADMIN/PROVIDER, `iat`, `exp`.
- Expiry: configurable via `jwt.expiration-ms` (default 1 hour).
- Validation path: `JwtAuthFilter.doFilterInternal()` → `JwtUtil.extractUsername()`
  → load `UserDetails` → `JwtUtil.isTokenValid()` → populate
  `SecurityContextHolder`.

## 5. Request Flow — "Provider retrieves medical history"

1. Browser: `GET /api/medical-history/member/42` with `Authorization: Bearer <jwt>`
2. `JwtAuthFilter` validates token, sets authenticated principal with
   `ROLE_PROVIDER` authority.
3. `SecurityConfig` URL rule + `@PreAuthorize("hasAnyRole('ADMIN','PROVIDER')")`
   on `MedicalHistoryController.getForMember` both pass.
4. `MedicalHistoryService.getHistoryForMember(42)` checks the member exists,
   then calls `medicalHistoryRepository.findByMemberIdOrderByVisitDateDesc(42)`.
5. Entities mapped to `MedicalHistoryDTO` (never expose entity graph directly
   — avoids Hibernate lazy-loading/serialization issues and controls exactly
   what the client sees).
6. Controller returns `200 OK` with the DTO list.

## 6. Error Handling

`GlobalExceptionHandler` (`@RestControllerAdvice`) centralizes:
- `ResourceNotFoundException` → 404
- `InvalidCredentialsException` → 401
- `AccessDeniedException` (RBAC failure) → 403
- `MethodArgumentNotValidException` (bean validation) → 400 with field errors
- Anything else → 500 with a generic message (no stack traces leaked to client)

## 7. Frontend Structure

Plain HTML/CSS/JS (no build step, intentionally — keeps the deliverable
lightweight and framework-agnostic):
- `login.html` — auth form, stores JWT + role in `localStorage`
- `admin-dashboard.html` — member onboarding + user management
- `provider-dashboard.html` — member search + medical history view/add
- `js/app.js` — single shared API client (`Api.*`) and `Auth` helper that
  attaches the JWT to every request and redirects to login on 401/403
