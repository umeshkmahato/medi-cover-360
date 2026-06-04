# MediCover360 Application Architecture

## Application Overview

### Business purpose
MediCover360 is a multi-tenant employee insurance management platform that allows companies to manage insurance packages, employees, doctors, and expense claims. It centralizes policy administration, expense approval, and member authentication for corporate insurance sponsors.

### Major use cases
- Register a company and company admin account
- Authenticate employees, doctors, and administrators
- Seed and manage roles, including a SUPER_ADMIN account for platform administration
- Create and manage insurance packages for companies
- Enroll employees into insurance packages
- Submit and process expense claims
- Generate health cards and record claim approvals

### User roles and permissions
- SUPER_ADMIN: platform-wide control, can manage default configuration and perform system-level operations
- COMPANY_ADMIN: company-scoped administrator who can manage company data, packages, employees, and claims
- EMPLOYEE: insured employee who can view coverage details and submit expense claims
- DOCTOR: provider user who can participate in claim workflows and consultation records

## Technical Architecture

### Frontend architecture
- Built with Vite and TypeScript
- Uses React for component-driven UI
- Centralized state management in `frontend/src/store.ts`
- API calls are proxied through a `src/api/client.ts` client layer
- Routes and role-based protected pages are implemented in `frontend/src/pages` and secured via token presence

### Backend architecture
- Spring Boot 3 application in `backend/`
- Clean architecture with domain entities, repositories, services, and REST controllers
- `com.medicover360.web` contains HTTP controllers
- `com.medicover360.service` contains business logic and token management
- `com.medicover360.domain` contains JPA entities and enums
- Security is implemented with JWT-based access and refresh tokens

### Database design overview
- PostgreSQL is the primary production database
- Entities include `companies`, `roles`, `users`, `insurance_packages`, `employees`, `doctors`, `employee_insurance`, `emergency_addresses`, `expense_claims`, `approvals`, and `health_cards`
- A seeded `SUPER_ADMIN` user supports administrative access and developer convenience tooling
- Audit logs are stored in `audit_logs` for accountability and traceability

### Authentication and authorization flow
- `AuthController` exposes login, registration, refresh, and logout endpoints
- Credentials are verified through Spring Security and `AuthenticationManager`
- `JwtService` generates access tokens with role, userId, and tenantId claims
- Refresh tokens are generated separately and exchanged via `/api/auth/refresh`
- Logout blacklists refresh tokens at runtime through the configured token blacklist service
- A local/dev-only `/api/auth/token` endpoint can issue tokens for the seeded SUPER_ADMIN account

### API structure
- `/api/auth/register` registers a company admin
- `/api/auth/login` authenticates users and returns JWT tokens
- `/api/auth/refresh` renews user sessions
- `/api/auth/logout` invalidates active tokens
- `/api/auth/token` is a local/dev endpoint for developer access to the seeded super admin account
- Other API controllers follow the same REST structure for companies, employees, claims, doctors, packages, and health cards

### Deployment architecture
- Backend and frontend are containerized through Docker
- Compose files include `docker-compose.yml`, `docker-compose.dev.yml`, and `docker-compose.prod.yml`
- Kubernetes manifests live in `k8s/` for production deployment
- Redis is used for token blacklist and caching in non-local profiles
- AWS S3 storage is used for health card assets in production

## Deployment Guide

### Environment variables
Required environment variables:
- `DB_URL` - JDBC database URL
- `DB_USERNAME` - database user
- `DB_PASSWORD` - database password
- `JWT_SECRET` - secret key for JWT signing
- `JWT_ACCESS_EXP_MIN` - access token expiration in minutes
- `JWT_REFRESH_EXP_DAYS` - refresh token expiration in days
- `REDIS_HOST`, `REDIS_PORT` - Redis connection values for production
- `AWS_REGION`, `S3_BUCKET` - AWS S3 configuration for file uploads

### Database setup
- Use PostgreSQL as the production database
- Ensure network access and credentials are set for the selected environment
- For local development, database defaults are provided in `application-local.yml`

### Migration execution
- Flyway is enabled in the backend and runs on startup
- Migration scripts are stored in `backend/src/main/resources/db/migration`
- Primary migrations:
  - `V1__init_schema.sql` creates the base schema
  - `V2__seed_roles_and_super_admin.sql` inserts default roles and the SUPER_ADMIN user
- For local development, Flyway runs automatically when the backend starts

### Application startup
- Backend: run the Spring Boot application from `backend/` with Maven or via Docker
  - `mvn -pl backend spring-boot:run`
- Frontend: run the Vite app from `frontend/`
  - `npm install` then `npm run dev`
- In production, use the provided Docker Compose or Kubernetes manifests in `k8s/`
