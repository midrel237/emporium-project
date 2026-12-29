# EMPORIUM

International multi-vendor digital products marketplace (monorepo).

## Structure

```text
emporium-project/
├── backend/          # NestJS + Prisma + PostgreSQL REST API
├── frontend/         # Android app (Kotlin + Jetpack Compose)
├── infrastructure/   # Docker Compose setup (PostgreSQL + API)
└── documentation/    # API contract, DB architecture, security & deployment guides
```

## Quick Start

### 1. Backend & PostgreSQL (Docker Compose)

```bash
export POSTGRES_PASSWORD="choose-a-local-dev-password"
export JWT_ACCESS_SECRET="$(openssl rand -hex 32)"
docker compose -f infrastructure/docker-compose.yml up --build
```

Seed roles, permissions, currencies, ledger accounts, and system settings:

```bash
docker compose -f infrastructure/docker-compose.yml exec api npx ts-node prisma/seed.ts
```

API base URL: `http://localhost:4000/api/v1`  
Swagger UI (non-production): `http://localhost:4000/api/docs`

### 2. Backend (Local Node.js)

```bash
cd backend
cp .env.example .env
npm ci
npm run prisma:generate
npm run start:dev
```

### 3. Frontend (Android / Jetpack Compose)

Open the `frontend/` directory in Android Studio.

- In `debug` builds, `API_BASE_URL` defaults to `http://10.0.2.2:4000/api/v1/` (Android emulator alias for host `localhost:4000`).
- You can override it via Gradle property `-PAPI_BASE_URL=https://your-api.example/api/v1/` or `API_BASE_URL` in `frontend/.env`.
- If the backend is unreachable, the app falls back to local demo data and lets you retry the connection from **Settings**.

## Documentation

- [API Contract](documentation/API_CONTRACT.md)
- [Database Architecture](documentation/DATABASE_ARCHITECTURE.md)
- [Deployment Guide](documentation/DEPLOYMENT_GUIDE.md)
- [Security Report](documentation/SECURITY_REPORT.md)
