# EMPORIUM — P1 Security Implementation Report

## Verified Safeguards in `backend`

1. **Privilege Escalation Prevention:** Self-registration (`POST /api/v1/auth/register`) accepts only `BUYER` or `SELLER` via `accountType`. Privileged roles (`SUPER_ADMIN`, `FINANCE_MANAGER`, `MODERATOR`, `SUPPORT_AGENT`, etc.) cannot be assigned by clients. Attempts are logged to `audit_logs`.
2. **Server-Side RBAC & Fresh Authority:** `JwtStrategy` reloads user status, `deletedAt`, roles, and permissions from PostgreSQL on every request rather than trusting token claims alone. `RolesGuard` enforces both `@Roles` and `@Permissions`.
3. **Secret Management:** Removed hardcoded JWT signing secrets. `jwt.config.ts` requires `JWT_ACCESS_SECRET` (>= 32 chars) in production and generates a single in-memory `crypto.randomBytes(32)` key in non-production environments. `.env.example` contains variable names only.
4. **Password Hashing & Token Storage:** Passwords are hashed with `bcryptjs` (cost 12). Refresh tokens are high-entropy 40-byte random hex strings stored solely as SHA-256 hashes in `user_sessions`. Raw refresh tokens are never persisted or logged.
5. **Atomic Refresh Token Rotation:** `AuthService.refresh()` rotates sessions inside `prisma.$transaction()` with a conditional `updateMany({ where: { id, isRevoked: false } })` check to prevent concurrent replay attacks.
6. **Input Validation & Mass Assignment Defense:** Global `ValidationPipe` runs with `whitelist: true`, `forbidNonWhitelisted: true`, and `transform: true`. Editable DTOs exclude `role`, `status`, `commissionRate`, `tier`, `isKycVerified`, and financial balance fields.
7. **HTTP Hardening & CORS:** Helmet security headers enabled; CORS uses an explicit origin allowlist (`CORS_ORIGINS`, wildcard rejected). Internal 500 error messages are masked in production.
8. **Rate Limiting:** Global `RateLimitGuard` with tighter limits on authentication endpoints (`10/min` register, `15/min` login, `30/min` refresh) and `Retry-After` headers.
9. **Audit Logging:** `AuditService` records sanitized auth, profile, seller, storefront, and product events while redacting keys matching password, token, secret, or authorization.
10. **Product Visibility & Ownership:** Buyers and visitors can only read `APPROVED`, non-deleted products. Sellers can only mutate owned products and cannot self-approve, reject, or suspend listings.

## Known P1 Security Limitations

- **Password hashing algorithm:** `bcryptjs` (cost 12) is implemented because native Argon2id binaries require native build tooling; upgrading to Argon2id is tracked for container image build verification.
- **Rate limit store:** Current `RateLimitGuard` is single-instance in-memory; multi-instance Cloud Run scaling should back it with Redis / Cloud Armor in P2.
- **Live DB verification:** Not yet executed against a running PostgreSQL instance in this container.
