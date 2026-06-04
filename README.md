# MediCover360

Production-oriented multi-tenant Employee Insurance Management System for **SUPER_ADMIN**, **COMPANY_ADMIN**, **EMPLOYEE**, and **DOCTOR** roles.

## Project Structure

- `backend/` - Java 21 + Spring Boot 3 backend APIs
- `frontend/` - React 18 + TypeScript + MUI UI
- `k8s/` - Kubernetes manifests
- `docker-compose.yml` - local multi-service orchestration
- `.env.example` - environment variable template

## Core Capabilities

- Multi-tenant company data model and APIs
- JWT access/refresh auth with RBAC and method-level security
- Insurance package, employee onboarding, and doctor claim workflow
- Claim approval/rejection with coverage ledger update
- Redis cache for package/balance reads + token blacklist support
- S3-backed health card PDF storage + pre-signed download link
- OpenAPI docs at `/swagger-ui.html`

## Backend Setup

Requirements: Java 21, Maven 3.9+, PostgreSQL, Redis.

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```
Rebuilt successfully with:
```bash
cd backend
mvn -DskipTests package
```


### Backend Profiles

- `local` - default for local development
- `dev` - shared development environment
- `prod` - production runtime settings

Local backend profile behavior:

- uses in-memory token blacklist instead of Redis-backed blacklist keys
- uses in-memory application caches instead of Redis cache manager
- stores generated health cards in local filesystem storage under `LOCAL_STORAGE_DIR`

Profile files:

- `backend/src/main/resources/application.yml`
- `backend/src/main/resources/application-local.yml`
- `backend/src/main/resources/application-dev.yml`
- `backend/src/main/resources/application-prod.yml`

Run backend with explicit profiles:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
mvn spring-boot:run -Dspring-boot.run.profiles=dev
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Important env vars:

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `REDIS_HOST`, `REDIS_PORT`
- `JWT_SECRET`, `JWT_ACCESS_EXP_MIN`, `JWT_REFRESH_EXP_DAYS`
- `AWS_REGION`, `S3_BUCKET`, `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`

### Backend Tests

```bash
cd backend
mvn test
```

## Frontend Setup

Requirements: Node.js 20+

```bash
cd frontend
npm install
npm run dev:local
```

### Frontend Profiles

- `local` - uses `frontend/.env.local-profile`
- `dev` - uses `frontend/.env.dev`
- `prod` - uses `frontend/.env.prod`

Note: Vite reserves `.local` for machine-specific overrides, so the committed local frontend profile is stored in `frontend/.env.local-profile` while the command remains `local`.

Frontend shell behavior:

- automatically shows a profile badge in the top app bar
- automatically shows a non-production banner for `local` and `dev`
- automatically updates the browser tab title from the active profile name

Run frontend with explicit profiles:

```bash
cd frontend
npm run dev:local
npm run dev:dev
npm run dev:prod
```

Build frontend with explicit profiles:

```bash
cd frontend
npm run build:local
npm run build:dev
npm run build:prod
```

Set API URL in env or profile file:

- `VITE_API_URL=http://localhost:8080/api`

## Docker Compose (Local)

```bash
cp .env.example .env
docker compose up --build --detach
```

Switch compose profiles with env values:

```bash
BACKEND_PROFILE=local FRONTEND_PROFILE=local docker compose up --build
BACKEND_PROFILE=dev FRONTEND_PROFILE=dev docker compose up --build
BACKEND_PROFILE=prod FRONTEND_PROFILE=prod docker compose up --build
```

Use the dedicated override files when you want environment-specific Docker settings:

```bash
docker compose -f docker-compose.yml -f docker-compose.dev.yml up --build
docker compose -f docker-compose.yml -f docker-compose.prod.yml up --build
```

Notes:

- `docker-compose.dev.yml` switches the stack to `dev` backend/frontend profiles.
- `docker-compose.prod.yml` switches the stack to `prod` backend/frontend profiles and removes host port bindings for app/data services.

Recommended Docker Compose commands:

```bash
docker compose ps
docker compose logs -f
docker compose restart backend frontend
docker compose down -v
```

Verify backend readiness:

```bash
curl http://localhost:8080/actuator/health
```

Services:

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`

**CORS / Registration (local dev)**

- Root cause: The backend originally did not expose CORS headers for cross-origin preflight (OPTIONS) requests and Spring Security did not have `cors()` enabled in the security chain. Browsers blocked POST requests from the frontend at `http://localhost:3000` because the preflight response lacked Access-Control-Allow-* headers.
- What we changed: the backend now enables CORS and registers an explicit `CorsConfigurationSource` that allows the frontend origin and expected methods/headers. The following backend files were modified:
	- `backend/src/main/java/com/medicover360/config/SecurityConfig.java` — added `cors()` enablement and a `CorsConfigurationSource` bean that allows `http://localhost:3000`, methods `GET,POST,PUT,DELETE,PATCH,OPTIONS`, and headers `Authorization, Content-Type, Accept, Origin, X-Requested-With`. Credentials are enabled.
	- `backend/src/main/java/com/medicover360/exception/GlobalExceptionHandler.java` — added logging for unexpected exceptions to aid debugging.
	- `frontend/package.json` — upgraded `@vitejs/plugin-react` for a compatible build in Docker (unrelated but included in the Docker work).
	- `backend/.dockerignore`, `frontend/.dockerignore` — created to speed builds.

Rebuild & test locally (from project root):

```powershell
cp .env.example .env
docker compose build backend
docker compose up -d backend

# Preflight (should return Access-Control-Allow-* headers)
curl -i -X OPTIONS http://localhost:8080/api/auth/register -H "Origin: http://localhost:3000" -H "Access-Control-Request-Method: POST" -H "Access-Control-Request-Headers: Content-Type, Authorization"

# Sample registration (PowerShell-safe — write JSON to file then post)
cat > tmp_register.json <<'JSON'
{
	"companyName": "TestCo",
	"registrationNumber": "REG-000",
	"companyEmail": "company@testco.local",
	"companyPhone": "+911234567890",
	"companyAddress": "1 Test Street",
	"firstName": "Alice",
	"lastName": "Admin",
	"email": "alice.admin@testco.local",
	"password": "Secret123!",
	"phone": "+911234567891"
}
JSON

curl -i -X POST http://localhost:8080/api/auth/register -H "Origin: http://localhost:3000" -H "Content-Type: application/json" --data-binary "@tmp_register.json"

```

Expected result: the OPTIONS request returns `Access-Control-Allow-Origin: http://localhost:3000` (and related headers), and the POST registration returns HTTP 200 with `accessToken`/`refreshToken`.

If you run the full stack via `docker compose up --build --detach`, the same CORS configuration is applied inside containers (the backend accepts requests from the frontend container and from a browser at `http://localhost:3000`).

## Kubernetes

Apply manifests:

```bash
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/data-services.yaml
kubectl apply -f k8s/backend.yaml
kubectl apply -f k8s/frontend.yaml
kubectl apply -f k8s/ingress.yaml
```

## API Snapshot

- Auth: `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout`
- Companies: `/api/companies`
- Employees: `/api/employees`, `/api/employees/search/{insuranceId}`
- Doctors: `/api/doctors`
- Claims: `/api/claims`, `/api/claims/{id}/approve`, `/api/claims/{id}/reject`
- Packages: `/api/packages`
- Health Cards: `/api/health-cards/{employeeId}`, `/api/health-cards/generate`

## PostgreSQL Schema

A complete SQL schema is included at:

- `backend/src/main/resources/db/schema.sql`

## Seed Data

- Role seeding is automatic via `DataInitializer`
- `backend/src/main/resources/data.sql` reserved for additional seed records

## AWS Readiness Notes

- Configuration is fully environment-driven
- Works with RDS PostgreSQL and ElastiCache Redis by changing connection env vars
- S3 integration supports direct upload and presigned retrieval
- Suitable for deployment on EC2, ECS, EKS, or Kubernetes on EC2




