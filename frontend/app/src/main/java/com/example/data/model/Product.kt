package com.example.data.model

enum class LicenseType(
    val title: String,
    val multiplier: Double,
    val maxSeats: String,
    val commercialAllowed: Boolean,
    val redistributionAllowed: Boolean,
    val description: String
) {
    PERSONAL(
        title = "Personal License",
        multiplier = 1.0,
        maxSeats = "1 User",
        commercialAllowed = false,
        redistributionAllowed = false,
        description = "For personal, non-commercial projects and individual learning."
    ),
    COMMERCIAL(
        title = "Commercial License",
        multiplier = 1.6,
        maxSeats = "Up to 5 Users",
        commercialAllowed = true,
        redistributionAllowed = false,
        description = "For commercial use in a single client project or business application."
    ),
    EXTENDED_COMMERCIAL(
        title = "Extended Commercial",
        multiplier = 2.8,
        maxSeats = "Unlimited Team",
        commercialAllowed = true,
        redistributionAllowed = false,
        description = "Use in unlimited commercial end products and web applications for paying customers."
    ),
    ENTERPRISE(
        title = "Enterprise License",
        multiplier = 5.0,
        maxSeats = "Enterprise Wide",
        commercialAllowed = true,
        redistributionAllowed = true,
        description = "Full organization-wide rights including internal distribution and SLA support."
    )
}

data class ProductLicenseOption(
    val licenseType: LicenseType,
    val priceUsd: Double
)

data class Review(
    val id: String,
    val reviewerName: String,
    val reviewerCountry: String,
    val rating: Int,
    val comment: String,
    val date: String,
    val isVerifiedPurchase: Boolean = true,
    val helpfulCount: Int = 0
)

enum class ModerationStatus(val label: String, val badgeColorHex: Long) {
    APPROVED("Approved", 0xFF16845B),
    PENDING_REVIEW("In Queue", 0xFFC58A32),
    FLAGGED("Flagged", 0xFFD64545),
    SUSPENDED("Suspended", 0xFF64777C)
}

data class Product(
    val id: String,
    val title: String,
    val shortDescription: String,
    val fullDescription: String,
    val categoryId: String,
    val subcategory: String,
    val creatorId: String,
    val creatorName: String,
    val creatorCountry: String,
    val creatorCountryFlag: String,
    val storefrontSlug: String,
    val basePriceUsd: Double,
    val discountPriceUsd: Double? = null,
    val rating: Double = 4.9,
    val reviewCount: Int = 0,
    val salesCount: Int = 0,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isNewArrival: Boolean = false,
    val isSpecialOffer: Boolean = false,
    val version: String = "v1.2.0",
    val fileFormat: String = "ZIP",
    val fileSizeFormatted: String = "48.2 MB",
    val languages: List<String> = listOf("English", "Français"),
    val tags: List<String> = emptyList(),
    val licenseOptions: List<ProductLicenseOption> = emptyList(),
    val previewGradientStartHex: Long = 0xFF123B43,
    val previewGradientEndHex: Long = 0xFF477C89,
    val moderationStatus: ModerationStatus = ModerationStatus.APPROVED,
    val changelog: String = "Initial production release with enhanced documentation and assets.",
    val reviews: List<Review> = emptyList()
) {
    val activePriceUsd: Double
        get() = discountPriceUsd ?: basePriceUsd

    fun priceForLicense(licenseType: LicenseType): Double {
        return licenseOptions.find { it.licenseType == licenseType }?.priceUsd
            ?: (activePriceUsd * licenseType.multiplier)
    }
}
