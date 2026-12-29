# EMPORIUM — Database Architecture (PostgreSQL + Prisma)

## 1. Design Principles

- **Engine:** PostgreSQL 16+ (managed Cloud SQL recommended for production).
- **ORM & Migrations:** Prisma (`backend/prisma/schema.prisma`) with version-controlled SQL DDL in `backend/prisma/migrations/`.
- **Identifiers:** UUID primary keys across all externally exposed entities.
- **Monetary Precision:** All currency amounts use PostgreSQL `NUMERIC(18,4)` (`@db.Decimal(18,4)`), never `FLOAT` or `DOUBLE PRECISION`. Commission rates use `NUMERIC(5,4)`; FX rates use `NUMERIC(18,6)`.
- **Explicit Currency:** Every order, product, ledger entry, seller balance, and withdrawal stores its explicit ISO currency code.
- **Soft Deletion:** `deletedAt` timestamps protect `users`, `storefronts`, and `products` so historical orders and ledger audit trails remain intact.

## 2. Schema Domains

1. **Identity & RBAC:** `users`, `user_profiles`, `user_sessions`, `roles`, `permissions`, `role_permissions`, `user_roles`.
2. **Sellers & Storefronts:** `seller_profiles` (FK to `users`), `seller_verifications`, `storefronts`, `storefront_settings`.
3. **Catalog & Licensing:** `categories`, `subcategories`, `products`, `product_versions`, `product_assets`, `product_images`, `product_tags` (unique `(productId, tag)`), `product_licenses` (unique `(productId, licenseType)`), `product_reviews` (unique `(productId, userId)`).
4. **Commerce:** `carts`, `cart_items`, `coupons`, `orders`, `order_items`, `payment_attempts`.
5. **Financial Foundation:** `currencies`, `financial_accounts`, `financial_ledger_entries` (unique `immutableHash`), `seller_balances`, `withdrawal_requests`.
6. **Platform:** `notifications`, `audit_logs`, `system_settings`.

## 3. Financial Foundation Rules

Commission tiers (server-authoritative, configurable via `system_settings`):
- `FREE` (Standard Seller): `0.1500` (15%)
- `PRO` (Professional Seller): `0.1000` (10%)
- `PREMIUM` (Premium Seller): `0.0700` (7%)

Double-entry invariant implemented in `src/modules/financial/commission.rules.ts` using exact scaled `BigInt` minor units (`scale = 10^4`):
- `TOTAL DEBITS === TOTAL CREDITS`
- `sellerCut = grossAmount - platformCut`

## 4. Migration Status

- `20261112000000_init_postgresql_schema/migration.sql` generated via `prisma migrate diff`.
- After updating `schema.prisma` in this turn, re-validate and regenerate the SQL migration diff so schema and migration DDL stay strictly aligned.
- Live `prisma migrate deploy` execution against a running PostgreSQL instance is **BLOCKED** in this workspace because neither `psql`/PostgreSQL nor Docker is installed in the build container.
