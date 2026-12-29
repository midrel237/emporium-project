package com.example

import com.example.data.model.LicenseType
import com.example.data.model.ModerationStatus
import com.example.data.model.UserRole
import com.example.data.remote.ApiMappers
import com.example.data.remote.ApiMappers.toDomain
import com.example.data.remote.InMemoryTokenStore
import com.example.data.remote.ProductCategoryRefDto
import com.example.data.remote.ProductDto
import com.example.data.remote.ProductLicenseDto
import com.example.data.remote.ProductSellerRefDto
import com.example.data.remote.ProductStorefrontRefDto
import com.example.data.remote.ProductTagDto
import com.example.data.remote.TokenManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiMappersAndTokenTest {

    @Test
    fun tokenManager_persistsOnlyRefreshTokenAndRestoresOnAttach() {
        val store = InMemoryTokenStore()
        val manager = TokenManager(store)

        manager.updateTokens("access-123", "refresh-456")
        assertTrue(manager.isAuthenticated)
        assertEquals("access-123", manager.accessToken)
        assertEquals("refresh-456", store.loadRefreshToken())

        // Simulate fresh app restart with same persistent store
        val restarted = TokenManager()
        restarted.attachStore(store)
        assertNull(restarted.accessToken)
        assertEquals("refresh-456", restarted.refreshToken)
        assertTrue(restarted.isAuthenticated)

        restarted.clear()
        assertFalse(restarted.isAuthenticated)
        assertNull(store.loadRefreshToken())
    }

    @Test
    fun mapRole_prioritizesHighestRole() {
        assertEquals(UserRole.SUPER_ADMIN, ApiMappers.mapRole(listOf("BUYER", "SUPER_ADMIN")))
        assertEquals(UserRole.SELLER, ApiMappers.mapRole(listOf("BUYER", "SELLER")))
        assertEquals(UserRole.BUYER, ApiMappers.mapRole(listOf("buyer")))
        assertEquals(UserRole.VISITOR, ApiMappers.mapRole(emptyList()))
    }

    @Test
    fun productDto_toDomain_mapsDecimalPricesLicensesAndTags() {
        val dto = ProductDto(
            id = "p-1",
            title = "OmniCommerce Kit",
            shortDescription = "Short",
            fullDescription = "Full",
            categoryId = "cat-1",
            basePrice = "89.5000",
            discountPrice = "69.0000",
            status = "APPROVED",
            rating = "4.85",
            salesCount = 42,
            subcategory = ProductCategoryRefDto("sub-1", "SaaS Tools", "saas-tools"),
            sellerProfile = ProductSellerRefDto(
                id = "sel-1",
                storefront = ProductStorefrontRefDto("Kemet", "kemet-digital", "Cameroon", "CM")
            ),
            licenses = listOf(ProductLicenseDto(licenseType = "COMMERCIAL", price = "120.0000")),
            tags = listOf(ProductTagDto(tag = "kotlin"))
        )

        val product = dto.toDomain()
        assertEquals(89.5, product.basePriceUsd, 0.001)
        assertEquals(69.0, product.discountPriceUsd!!, 0.001)
        assertTrue(product.isSpecialOffer)
        assertEquals(ModerationStatus.APPROVED, product.moderationStatus)
        assertEquals("Kemet", product.creatorName)
        assertEquals(listOf("kotlin"), product.tags)
        assertEquals(LicenseType.COMMERCIAL, product.licenseOptions.single().licenseType)
        assertEquals(120.0, product.licenseOptions.single().priceUsd, 0.001)
    }
}
