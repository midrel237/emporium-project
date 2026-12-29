package com.example.data.remote

import com.example.data.model.LicenseType
import com.example.data.model.ModerationStatus
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.ProductLicenseOption
import com.example.data.model.Review
import com.example.data.model.Storefront
import com.example.data.model.Subcategory
import com.example.data.model.UserProfile
import com.example.data.model.UserRole

object ApiMappers {

    fun mapRole(roles: List<String>): UserRole {
        val normalized = roles.map { it.uppercase() }.toSet()
        return when {
            "SUPER_ADMIN" in normalized -> UserRole.SUPER_ADMIN
            "FINANCE_MANAGER" in normalized -> UserRole.FINANCE_MANAGER
            "MODERATOR" in normalized -> UserRole.MODERATOR
            "SUPPORT_AGENT" in normalized -> UserRole.SUPPORT_AGENT
            "PREMIUM_SELLER" in normalized -> UserRole.PREMIUM_SELLER
            "PROFESSIONAL_SELLER" in normalized -> UserRole.PROFESSIONAL_SELLER
            "SELLER" in normalized -> UserRole.SELLER
            "BUYER" in normalized -> UserRole.BUYER
            else -> UserRole.VISITOR
        }
    }

    fun mapModerationStatus(status: String): ModerationStatus {
        return when (status.uppercase()) {
            "APPROVED" -> ModerationStatus.APPROVED
            "PENDING_REVIEW", "DRAFT" -> ModerationStatus.PENDING_REVIEW
            "REJECTED" -> ModerationStatus.FLAGGED
            "SUSPENDED", "ARCHIVED" -> ModerationStatus.SUSPENDED
            else -> ModerationStatus.PENDING_REVIEW
        }
    }

    fun mapLicenseType(type: String): LicenseType? {
        return runCatching { LicenseType.valueOf(type.uppercase()) }.getOrNull()
    }

    fun CategoryDto.toDomain(): ProductCategory {
        return ProductCategory(
            id = id,
            name = name,
            description = description.orEmpty(),
            iconName = iconName ?: "Category",
            subcategories = subcategories.map {
                Subcategory(
                    id = it.id,
                    name = it.name,
                    description = it.description.orEmpty()
                )
            },
            productCount = _count?.products ?: 0
        )
    }

    fun ProductDto.toDomain(): Product {
        val base = basePrice.toDoubleOrNull() ?: 0.0
        val discount = discountPrice?.toDoubleOrNull()
        val mappedLicenses = licenses.mapNotNull { opt ->
            val lType = mapLicenseType(opt.licenseType) ?: return@mapNotNull null
            val price = opt.price.toDoubleOrNull() ?: return@mapNotNull null
            ProductLicenseOption(licenseType = lType, priceUsd = price)
        }
        val mappedReviews = reviews.map { rev ->
            val profile = rev.user?.profile
            val countryText = listOfNotNull(profile?.country, profile?.countryFlag)
                .joinToString(" ")
                .ifBlank { "Global" }
            Review(
                id = rev.id,
                reviewerName = profile?.fullName ?: "EMPORIUM Buyer",
                reviewerCountry = countryText,
                rating = rev.rating,
                comment = rev.comment.orEmpty(),
                date = rev.createdAt?.take(10) ?: "",
                isVerifiedPurchase = rev.isVerifiedPurchase,
                helpfulCount = rev.helpfulCount
            )
        }

        return Product(
            id = id,
            title = title,
            shortDescription = shortDescription,
            fullDescription = fullDescription,
            categoryId = categoryId,
            subcategory = subcategory?.name.orEmpty(),
            creatorId = sellerProfile?.id.orEmpty(),
            creatorName = sellerProfile?.storefront?.storeName ?: "EMPORIUM Creator",
            creatorCountry = sellerProfile?.storefront?.country ?: "",
            creatorCountryFlag = sellerProfile?.storefront?.countryFlag ?: "",
            storefrontSlug = sellerProfile?.storefront?.slug.orEmpty(),
            basePriceUsd = base,
            discountPriceUsd = discount,
            rating = rating?.toDoubleOrNull() ?: 0.0,
            reviewCount = reviewCount ?: mappedReviews.size,
            salesCount = salesCount ?: 0,
            isFeatured = isFeatured,
            isTrending = isTrending,
            isNewArrival = isNewArrival,
            isSpecialOffer = discount != null && discount < base,
            version = version,
            fileFormat = fileFormat,
            tags = tags.map { it.tag },
            licenseOptions = mappedLicenses,
            moderationStatus = mapModerationStatus(status),
            changelog = changelog ?: "Initial production release.",
            reviews = mappedReviews
        )
    }

    fun StorefrontDto.toDomain(): Storefront {
        return Storefront(
            id = id,
            sellerId = sellerProfileId ?: sellerProfile?.id.orEmpty(),
            storeName = storeName,
            slug = slug,
            headline = headline,
            biography = bio,
            country = country,
            countryFlag = countryFlag,
            rating = rating?.toDoubleOrNull() ?: 0.0,
            salesCount = sellerProfile?.totalSalesCount ?: 0,
            productsCount = sellerProfile?.products?.size ?: 0,
            memberSince = createdAt?.take(10) ?: "",
            badge = sellerProfile?.tier?.let { "$it CREATOR" } ?: "CREATOR",
            announcement = announcement.orEmpty()
        )
    }

    fun UserMeResponse.toDomain(existing: UserProfile? = null): UserProfile {
        return UserProfile(
            id = id,
            email = email,
            name = profile?.fullName ?: existing?.name ?: email.substringBefore("@"),
            bio = profile?.bio ?: existing?.bio.orEmpty(),
            country = profile?.country ?: existing?.country ?: "Cameroon",
            countryFlag = profile?.countryFlag ?: existing?.countryFlag ?: "",
            role = mapRole(roles),
            isVerified = sellerProfile?.isKycVerified ?: existing?.isVerified ?: false,
            preferredLanguage = profile?.preferredLanguage ?: existing?.preferredLanguage ?: "EN",
            preferredCurrency = profile?.preferredCurrency ?: existing?.preferredCurrency ?: "USD",
            storefrontSlug = sellerProfile?.storefront?.slug ?: existing?.storefrontSlug,
            availableBalance = existing?.availableBalance ?: 0.0,
            pendingBalance = existing?.pendingBalance ?: 0.0,
            withdrawnBalance = existing?.withdrawnBalance ?: 0.0,
            totalPurchases = existing?.totalPurchases ?: 0,
            totalSales = sellerProfile?.totalSalesCount ?: existing?.totalSales ?: 0,
            joinedDate = createdAt?.take(10) ?: existing?.joinedDate.orEmpty()
        )
    }

    fun AuthUserDto.toDomain(existing: UserProfile? = null): UserProfile {
        return UserProfile(
            id = id,
            email = email,
            name = fullName ?: existing?.name ?: email.substringBefore("@"),
            bio = existing?.bio.orEmpty(),
            country = country ?: existing?.country ?: "Cameroon",
            countryFlag = countryFlag ?: existing?.countryFlag ?: "",
            role = mapRole(roles),
            isVerified = existing?.isVerified ?: false,
            preferredLanguage = existing?.preferredLanguage ?: "EN",
            preferredCurrency = existing?.preferredCurrency ?: "USD",
            storefrontSlug = existing?.storefrontSlug,
            joinedDate = existing?.joinedDate.orEmpty()
        )
    }
}
