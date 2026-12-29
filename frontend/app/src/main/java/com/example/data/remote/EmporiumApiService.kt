package com.example.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface EmporiumApiService {

    @GET("health")
    suspend fun checkHealth(): Response<HealthResponse>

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
        @Query("subcategoryId") subcategoryId: String? = null,
        @Query("sort") sort: String = "popular"
    ): PaginatedResponse<ProductDto>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: String): ProductDto

    @POST("products")
    suspend fun createProduct(@Body body: CreateProductRequest): ProductDto

    @PATCH("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: String,
        @Body body: UpdateProductRequest
    ): ProductDto

    @DELETE("products/{id}")
    suspend fun archiveProduct(@Path("id") id: String): MessageResponse

    @GET("stores/{slug}")
    suspend fun getStorefront(@Path("slug") slug: String): StorefrontDto

    @GET("seller/profile")
    suspend fun getSellerProfile(): SellerProfileDto
}
