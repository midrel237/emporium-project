package com.example.data.remote

// Health

data class HealthResponse(
    val status: String,
    val service: String? = null,
    val version: String? = null,
    val database: String? = null,
    val message: String? = null,
    val timestamp: String? = null
)

// Auth

data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String,
    val country: String? = null,
    val countryFlag: String? = null,
    val accountType: String = "BUYER"
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class AuthUserDto(
    val id: String,
    val email: String,
    val fullName: String? = null,
    val country: String? = null,
    val countryFlag: String? = null,
    val roles: List<String> = emptyList()
)

data class AuthResponse(
    val message: String? = null,
    val user: AuthUserDto,
    val accessToken: String,
    val refreshToken: String
)

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String
)

data class MessageResponse(
    val message: String
)

// Users

data class UserProfileDto(
    val id: String? = null,
    val userId: String? = null,
    val fullName: String? = null,
    val bio: String? = null,
    val country: String? = null,
    val countryFlag: String? = null,
    val preferredLanguage: String? = null,
    val preferredCurrency: String? = null,
    val avatarUrl: String? = null
)

data class SellerStorefrontSummaryDto(
    val id: String,
    val storeName: String,
    val slug: String,
    val isPublished: Boolean = true
)

data class SellerSummaryDto(
    val id: String,
    val tier: String? = null,
    val commissionRate: String? = null,
    val isKycVerified: Boolean = false,
    val totalSalesCount: Int = 0,
    val storefront: SellerStorefrontSummaryDto? = null
)

data class UserMeResponse(
    val id: String,
    val email: String,
    val status: String? = null,
    val profile: UserProfileDto? = null,
    val roles: List<String> = emptyList(),
    val permissions: List<String> = emptyList(),
    val sellerProfile: SellerSummaryDto? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class UpdateUserProfileRequest(
    val fullName: String? = null,
    val bio: String? = null,
    val country: String? = null,
    val countryFlag: String? = null,
    val preferredLanguage: String? = null,
    val preferredCurrency: String? = null,
    val avatarUrl: String? = null
)

// Categories

data class SubcategoryDto(
    val id: String,
    val name: String,
    val slug: String,
    val description: String? = null
)

data class CategoryCountDto(
    val products: Int = 0
)

data class CategoryDto(
    val id: String,
    val name: String,
    val slug: String,
    val description: String? = null,
    val iconName: String? = null,
    val displayOrder: Int = 0,
    val subcategories: List<SubcategoryDto> = emptyList(),
    val _count: CategoryCountDto? = null
)

// Products

data class PaginationMeta(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val totalPages: Int = 1
)

data class PaginatedResponse<T>(
    val data: List<T> = emptyList(),
    val meta: PaginationMeta = PaginationMeta()
)

data class ProductCategoryRefDto(
    val id: String,
    val name: String,
    val slug: String
)

data class ProductStorefrontRefDto(
    val storeName: String,
    val slug: String,
    val country: String? = null,
    val countryFlag: String? = null
)

data class ProductSellerRefDto(
    val id: String,
    val userId: String? = null,
    val tier: String? = null,
    val isKycVerified: Boolean = false,
    val storefront: ProductStorefrontRefDto? = null
)

data class ProductLicenseDto(
    val id: String? = null,
    val licenseType: String,
    val price: String
)

data class ProductTagDto(
    val id: String? = null,
    val tag: String
)

data class ProductImageDto(
    val id: String? = null,
    val url: String,
    val displayOrder: Int = 0
)

data class ReviewUserProfileRefDto(
    val fullName: String? = null,
    val country: String? = null,
    val countryFlag: String? = null
)

data class ReviewUserRefDto(
    val profile: ReviewUserProfileRefDto? = null
)

data class ProductReviewDto(
    val id: String,
    val rating: Int,
    val comment: String? = null,
    val isVerifiedPurchase: Boolean = true,
    val helpfulCount: Int = 0,
    val createdAt: String? = null,
    val user: ReviewUserRefDto? = null
)

data class ProductDto(
    val id: String,
    val title: String,
    val slug: String? = null,
    val shortDescription: String = "",
    val fullDescription: String = "",
    val categoryId: String = "",
    val subcategoryId: String? = null,
    val basePrice: String = "0",
    val discountPrice: String? = null,
    val currency: String = "USD",
    val status: String = "APPROVED",
    val rating: String? = null,
    val reviewCount: Int? = null,
    val salesCount: Int? = null,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isNewArrival: Boolean = false,
    val version: String = "v1.0.0",
    val fileFormat: String = "ZIP",
    val changelog: String? = null,
    val category: ProductCategoryRefDto? = null,
    val subcategory: ProductCategoryRefDto? = null,
    val sellerProfile: ProductSellerRefDto? = null,
    val licenses: List<ProductLicenseDto> = emptyList(),
    val tags: List<ProductTagDto> = emptyList(),
    val images: List<ProductImageDto> = emptyList(),
    val reviews: List<ProductReviewDto> = emptyList()
)

data class CreateProductRequest(
    val title: String,
    val shortDescription: String,
    val fullDescription: String,
    val categoryId: String,
    val subcategoryId: String,
    val basePrice: String,
    val discountPrice: String? = null,
    val currency: String = "USD",
    val fileFormat: String,
    val version: String? = null,
    val initialStatus: String = "PENDING_REVIEW",
    val tags: List<String>? = null
)

data class UpdateProductRequest(
    val title: String? = null,
    val shortDescription: String? = null,
    val fullDescription: String? = null,
    val basePrice: String? = null,
    val discountPrice: String? = null,
    val version: String? = null,
    val fileFormat: String? = null,
    val changelog: String? = null,
    val status: String? = null
)

// Storefronts

data class StorefrontSettingsDto(
    val primaryColor: String? = null,
    val supportEmail: String? = null,
    val allowDirectMessages: Boolean = true
)

data class StorefrontSellerRefDto(
    val id: String,
    val tier: String? = null,
    val isKycVerified: Boolean = false,
    val totalSalesCount: Int = 0,
    val products: List<ProductDto> = emptyList()
)

data class StorefrontDto(
    val id: String,
    val sellerProfileId: String? = null,
    val storeName: String,
    val slug: String,
    val headline: String = "",
    val bio: String = "",
    val country: String = "",
    val countryFlag: String = "",
    val rating: String? = null,
    val announcement: String? = null,
    val isPublished: Boolean = true,
    val createdAt: String? = null,
    val settings: StorefrontSettingsDto? = null,
    val sellerProfile: StorefrontSellerRefDto? = null
)

// Seller profile

data class SellerBalanceDto(
    val availableBalance: String = "0",
    val pendingBalance: String = "0",
    val withdrawnBalance: String = "0"
)

data class SellerProfileCountDto(
    val products: Int = 0,
    val withdrawals: Int = 0
)

data class SellerProfileDto(
    val id: String,
    val userId: String? = null,
    val tier: String? = null,
    val commissionRate: String? = null,
    val isKycVerified: Boolean = false,
    val totalSalesCount: Int = 0,
    val storefront: StorefrontDto? = null,
    val balance: SellerBalanceDto? = null,
    val _count: SellerProfileCountDto? = null
)
