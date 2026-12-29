# EMPORIUM — API Contract (P1 Foundation)

**Base Path:** `/api/v1`  
**Local Dev Base URL:** `http://localhost:4000/api/v1`  
**OpenAPI / Swagger UI (non-production):** `http://localhost:4000/api/docs`  
**Status:** P1 backend implemented; **not yet deployed to Cloud Run** (no production URL exists yet).

## 1. Authentication Strategy

- **Access Token:** Short-lived JWT (`Authorization: Bearer <accessToken>`), default expiry `900s` (15 minutes).
- **Refresh Token:** High-entropy opaque token stored only as a SHA-256 hash in `user_sessions`, default expiry `7d`. Rotated atomically on every `POST /auth/refresh`.
- **Android Clients:** Omit `X-Client-Platform: web`. Store `accessToken` in memory and `refreshToken` in Android Keystore-backed encrypted storage (`EncryptedSharedPreferences` / Keystore). Send `Authorization: Bearer <accessToken>`.
- **Web Clients:** Send header `X-Client-Platform: web` so the API also emits an `HttpOnly; Secure; SameSite=None; Partitioned` refresh cookie scoped to `/api/v1/auth`.
- **Self-Registration Restriction:** `accountType` accepts only `BUYER` or `SELLER`. Client-supplied privileged roles are rejected (`400`/`403`).

## 2. Standard Error Format

```json
{
  "statusCode": 403,
  "timestamp": "2026-12-20T00:00:00.000Z",
  "path": "/api/v1/admin/users",
  "method": "GET",
  "correlationId": "uuid",
  "message": "Access denied: Action requires one of roles [SUPER_ADMIN]."
}
```

Internal stack traces and raw 500 error details are masked when `NODE_ENV=production`.

## 3. Pagination Format

List endpoints (`GET /products`, `GET /admin/users`, `GET /admin/audit-logs`) accept `page` (min `1`) and `limit` (min `1`, max `100`):

```json
{
  "data": [],
  "meta": {
    "page": 1,
    "limit": 20,
    "total": 0,
    "totalPages": 1
  }
}
```

## 4. Endpoints

| Method | Endpoint | Auth / Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Public | Process liveness probe |
| `GET` | `/health/ready` | Public | Verifies live PostgreSQL connectivity (`200` / `503`) |
| `POST` | `/auth/register` | Public (10/min) | Register `BUYER` or `SELLER` |
| `POST` | `/auth/login` | Public (15/min) | Authenticate and issue tokens |
| `POST` | `/auth/refresh` | Public (30/min) | Atomic refresh token rotation |
| `POST` | `/auth/logout` | Bearer | Revoke all active user sessions |
| `GET` | `/auth/me` | Bearer | Current user, roles, permissions, seller profile |
| `GET` | `/users/me` | Bearer | Authenticated user profile |
| `PATCH` | `/users/me` | Bearer | Update allowlisted profile fields |
| `GET` | `/categories` | Public | List 11 categories and subcategories |
| `GET` | `/products` | Public | Paginated approved products (`q`, `categoryId`, `subcategoryId`, `sort`) |
| `GET` | `/products/:id` | Public / Owner | Product detail (unpublished hidden from buyers/visitors) |
| `POST` | `/products` | Seller / Admin | Create `DRAFT` or `PENDING_REVIEW` product |
| `PATCH` | `/products/:id` | Owner / Mod / Admin | Update product (moderation statuses restricted) |
| `DELETE` | `/products/:id` | Owner / Admin | Soft-delete (`ARCHIVED`) preserving order history |
| `GET` | `/stores/:slug` | Public | Published storefront & approved products |
| `POST` | `/stores` | Seller / Admin | Create unique storefront |
| `PATCH` | `/stores/:id` | Owner / Admin | Update owned storefront |
| `GET` | `/seller/profile` | Seller / Admin | Seller tier, commission rate, balance, storefront |
| `PATCH` | `/seller/profile` | Seller / Admin | Update storefront/support settings only |
| `GET` | `/admin/users` | `SUPER_ADMIN` (`users.manage`) | Paginated users (no password hashes) |
| `GET` | `/admin/audit-logs` | `SUPER_ADMIN`, `FINANCE_MANAGER` (`financial.audit`) | Paginated security/mutation audit logs |

## 5. Retrofit-Compatible Android Definitions (P2+ Reference)

```kotlin
interface EmporiumApiService {
    @GET("health/ready")
    suspend fun checkReadiness(): Response<HealthResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): TokenResponse

    @POST("auth/logout")
    suspend fun logout(): MessageResponse

    @GET("auth/me")
    suspend fun getMe(): UserMeResponse

    @GET("users/me")
    suspend fun getUserProfile(): UserMeResponse

    @PATCH("users/me")
    suspend fun updateUserProfile(@Body body: UpdateUserProfileRequest): UserProfileDto

    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("products")
    suspend fun listProducts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("q") query: String? = null,
        @Query("categoryId") categoryId: String? = null,
        @Query("sort") sort: String = "popular"
    ): PaginatedResponse<ProductDto>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: String): ProductDto

    @POST("products")
    suspend fun createProduct(@Body body: CreateProductRequest): ProductDto

    @PATCH("products/{id}")
    suspend fun updateProduct(@Path("id") id: String, @Body body: UpdateProductRequest): ProductDto

    @DELETE("products/{id}")
    suspend fun archiveProduct(@Path("id") id: String): MessageResponse

    @GET("stores/{slug}")
    suspend fun getStorefront(@Path("slug") slug: String): StorefrontDto

    @GET("seller/profile")
    suspend fun getSellerProfile(): SellerProfileDto
}
```
