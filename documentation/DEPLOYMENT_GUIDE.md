# EMPORIUM — Deployment Preparation Guide (Google Cloud Run)

**Deployment Status:** Prepared only — **not yet deployed** to Google Cloud Run. No production URL exists yet.

## 1. Local Development with Docker Compose

From repository root:

```bash
export POSTGRES_PASSWORD="choose-a-local-dev-password"
export JWT_ACCESS_SECRET="$(openssl rand -hex 32)"
docker compose -f infrastructure/docker-compose.yml up --build
```

Then seed RBAC roles, permissions, currencies, ledger accounts, and commission settings:

```bash
docker compose -f infrastructure/docker-compose.yml exec api npx ts-node prisma/seed.ts
```

Verify readiness:

```bash
curl -i http://localhost:4000/api/v1/health
curl -i http://localhost:4000/api/v1/health/ready
```

## 2. Google Cloud Run Deployment Procedure (Manual)

1. Provision Cloud SQL for PostgreSQL 16 (private IP or Cloud SQL Auth Proxy).
2. Store secrets in Google Secret Manager:
   - `DATABASE_URL`
   - `JWT_ACCESS_SECRET` (>= 32 random bytes)
3. Build and push the container image from `backend/Dockerfile`:
   ```bash
   gcloud builds submit backend --tag REGION-docker.pkg.dev/PROJECT_ID/emporium/api:1.0.0
   ```
4. Deploy to Cloud Run with secret references and non-wildcard `CORS_ORIGINS`:
   ```bash
   gcloud run deploy emporium-api \
     --image REGION-docker.pkg.dev/PROJECT_ID/emporium/api:1.0.0 \
     --region REGION \
     --port 4000 \
     --set-env-vars NODE_ENV=production,CORS_ORIGINS=https://YOUR_DOMAIN \
     --set-secrets DATABASE_URL=DATABASE_URL:latest,JWT_ACCESS_SECRET=JWT_ACCESS_SECRET:latest
   ```
5. The container startup runs `npx prisma migrate deploy` before `node dist/main.js`. Configure startup/liveness probes against `/api/v1/health` and readiness checks against `/api/v1/health/ready`.
6. Execute `prisma/seed.ts` once after initial deployment to populate roles, permissions, currencies, financial accounts, and system settings.
