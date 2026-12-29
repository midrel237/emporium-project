package com.example

import com.example.data.model.*
import com.example.data.repository.MarketplaceRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class MarketplaceBusinessLogicTest {

    private lateinit var repository: MarketplaceRepository

    @Before
    fun setup() {
        repository = MarketplaceRepository()
    }

    @Test
    fun testInitialCatalogAndCategoriesLoaded() {
        val products = repository.products.value
        val categories = CategoryData.categories

        assertTrue("Initial catalog should contain digital products", products.isNotEmpty())
        assertEquals("Initial categories count should match the 11 defined categories", 11, categories.size)
        assertTrue(categories.any { it.name == "Software & Apps" })
        assertTrue(categories.any { it.name == "AI & Machine Learning" })
        assertTrue(categories.any { it.name == "Architecture & 3D" })
        assertTrue(categories.any { it.name == "Audio & Music" })
    }

    @Test
    fun testCurrencyFormatting() {
        val usd = Currencies.get("USD")
        val xaf = Currencies.get("XAF")
        val eur = Currencies.get("EUR")

        assertEquals("$100.00", usd.formatAmount(100.0))
        assertEquals("60,500 FCFA", xaf.formatAmount(100.0))
        assertEquals("92.00 €", eur.formatAmount(100.0))
    }

    @Test
    fun testCartOperationsAndCouponDiscount() {
        val product = repository.products.value.first()
        repository.addToCart(product, LicenseType.COMMERCIAL)

        val cart = repository.cartItems.value
        assertEquals(1, cart.size)
        assertEquals(LicenseType.COMMERCIAL, cart.first().selectedLicense)

        // Apply 20% coupon
        val applied = repository.applyCoupon("EMPORIUM20")
        assertTrue("EMPORIUM20 should be a valid coupon", applied)
        assertEquals("EMPORIUM20", repository.appliedCoupon.value)

        // Clear cart
        repository.clearCart()
        assertTrue(repository.cartItems.value.isEmpty())
        assertNull(repository.appliedCoupon.value)
    }

    @Test
    fun testCheckoutGeneratesOrderCertificatesAndLedgerEntry() {
        val product = repository.products.value.first()
        repository.addToCart(product, LicenseType.PERSONAL)

        val initialBalance = repository.currentUser.value.availableBalance
        val initialLedgerCount = repository.ledgerEntries.value.size
        val initialDeliveriesCount = repository.digitalDeliveries.value.size

        val result = repository.processCheckout(
            paymentProvider = PaymentProvider.MTN_MOMO,
            accountReference = "+237 671 000 111"
        )

        assertTrue("Checkout should succeed", result.isSuccess)
        val order = result.getOrNull()!!

        // 1. Order details
        assertEquals("COMPLETED", order.status)
        assertEquals(PaymentProvider.MTN_MOMO, order.paymentProvider)
        assertEquals("+237 671 000 111", order.paymentReference)

        // 2. Deliveries and License Certificate
        val deliveries = repository.digitalDeliveries.value
        assertEquals(initialDeliveriesCount + 1, deliveries.size)
        val latestDelivery = deliveries.first()
        assertNotNull(latestDelivery.downloadToken)
        assertEquals(LicenseType.PERSONAL, latestDelivery.licenseCertificate.licenseType)
        assertTrue(latestDelivery.licenseCertificate.digitalSignature.startsWith("SHA256:"))

        // 3. Double-Entry Ledger Entry
        val ledgerEntries = repository.ledgerEntries.value
        assertEquals(initialLedgerCount + 1, ledgerEntries.size)
        val latestEntry = ledgerEntries.first()
        assertEquals(LedgerAccountType.CUSTOMER_CLEARING, latestEntry.debitAccount)
        assertEquals(LedgerAccountType.SELLER_PAYABLE, latestEntry.creditAccount)
        assertEquals(0.10, latestEntry.commissionRateApplied, 0.001) // Pro rate 10%

        // 4. Balance updated
        val updatedUser = repository.currentUser.value
        assertTrue("Available balance should increase with net seller earnings", updatedUser.availableBalance > initialBalance)
    }

    @Test
    fun testProductPublishingAndAutomatedModeration() {
        val initialCount = repository.products.value.size

        // Publish clean product
        val cleanProduct = repository.publishProduct(
            title = "Aether Audio: Studio Drum Stems",
            shortDescription = "Lossless 24-bit Afrobeats stems",
            fullDescription = "Full multitrack stems recorded in Douala.",
            categoryId = "cat_audio",
            subcategory = "Beats & Instrumentals",
            priceUsd = 39.00,
            fileFormat = "ZIP (WAV)",
            tags = listOf("Afrobeats", "Audio")
        )
        assertEquals(ModerationStatus.APPROVED, cleanProduct.moderationStatus)
        assertEquals(initialCount + 1, repository.products.value.size)

        // Publish flagged product (contains prohibited keyword)
        val flaggedProduct = repository.publishProduct(
            title = "Cracked Software Pro",
            shortDescription = "Illegal tool",
            fullDescription = "Prohibited content",
            categoryId = "cat_software",
            subcategory = "Desktop Software",
            priceUsd = 10.00,
            fileFormat = "EXE",
            tags = listOf("Crack")
        )
        assertEquals(ModerationStatus.FLAGGED, flaggedProduct.moderationStatus)
    }

    @Test
    fun testSellerWithdrawalRequestFlow() {
        val user = repository.currentUser.value
        val initialAvailable = user.availableBalance
        val initialPending = user.pendingBalance

        val requestedAmt = 200.00
        val success = repository.requestWithdrawal(
            amountUsd = requestedAmt,
            payoutMethod = "Orange Money (+237 699 000 222)"
        )

        assertTrue(success)
        val updatedUser = repository.currentUser.value
        assertEquals(initialAvailable - requestedAmt, updatedUser.availableBalance, 0.01)
        assertEquals(initialPending + requestedAmt, updatedUser.pendingBalance, 0.01)

        val latestWithdrawal = repository.withdrawalRequests.value.first()
        assertEquals(requestedAmt, latestWithdrawal.amountUsd, 0.01)
        assertEquals(WithdrawalStatus.REQUESTED, latestWithdrawal.status)
    }
}
