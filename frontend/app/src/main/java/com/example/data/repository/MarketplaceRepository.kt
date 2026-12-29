package com.example.data.repository

import com.example.data.model.*
import com.example.data.remote.ApiClient
import com.example.data.remote.ApiMappers.toDomain
import com.example.data.remote.LoginRequest
import com.example.data.remote.RefreshRequest
import com.example.data.remote.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ApiConnectionState(val label: String) {
    IDLE("Not checked"),
    CHECKING("Connecting..."),
    CONNECTED("Connected"),
    OFFLINE("Offline (demo data)")
}

class MarketplaceRepository(
    private val apiClient: ApiClient = ApiClient(tokenManager = ApiClient.defaultTokenManager)
) {

    private val api get() = apiClient.service
    val apiBaseUrl: String get() = apiClient.baseUrl

    private val _apiConnectionState = MutableStateFlow(ApiConnectionState.IDLE)
    val apiConnectionState: StateFlow<ApiConnectionState> = _apiConnectionState.asStateFlow()

    private val _apiStatusMessage = MutableStateFlow<String?>(null)
    val apiStatusMessage: StateFlow<String?> = _apiStatusMessage.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _categories = MutableStateFlow(CategoryData.categories)
    val categories: StateFlow<List<ProductCategory>> = _categories.asStateFlow()

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
    private val dateOnlyFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)

    // Current User Profile
    private val _currentUser = MutableStateFlow(
        UserProfile(
            id = "user_alex_01",
            email = "alex.kamga@emporium.io",
            name = "Alexandre Kamga",
            bio = "Full-stack mobile architect & creator of modern African digital commerce tools.",
            country = "Cameroon",
            countryFlag = "🇨🇲",
            role = UserRole.PROFESSIONAL_SELLER,
            isVerified = true,
            preferredLanguage = "EN",
            preferredCurrency = "USD",
            storefrontSlug = "kemet-digital",
            availableBalance = 3450.00,
            pendingBalance = 420.00,
            withdrawnBalance = 12800.00,
            totalPurchases = 8,
            totalSales = 142
        )
    )
    val currentUser: StateFlow<UserProfile> = _currentUser.asStateFlow()

    // Active Currency
    private val _currentCurrency = MutableStateFlow(Currencies.get("USD"))
    val currentCurrency: StateFlow<EmporiumCurrency> = _currentCurrency.asStateFlow()

    // Active Language
    private val _currentLanguage = MutableStateFlow("EN")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    // Catalog Products
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    // Storefronts
    private val _storefronts = MutableStateFlow<List<Storefront>>(emptyList())
    val storefronts: StateFlow<List<Storefront>> = _storefronts.asStateFlow()

    // Shopping Cart
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    // Applied Coupon Code
    private val _appliedCoupon = MutableStateFlow<String?>(null)
    val appliedCoupon: StateFlow<String?> = _appliedCoupon.asStateFlow()

    // Wishlist (Product IDs)
    private val _wishlist = MutableStateFlow<Set<String>>(setOf("prod_saas_01", "prod_ai_01"))
    val wishlist: StateFlow<Set<String>> = _wishlist.asStateFlow()

    // Orders & Purchases
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    // Digital Deliveries (Buyer's Library)
    private val _digitalDeliveries = MutableStateFlow<List<DigitalDeliveryItem>>(emptyList())
    val digitalDeliveries: StateFlow<List<DigitalDeliveryItem>> = _digitalDeliveries.asStateFlow()

    // Financial Ledger Entries (Double-Entry Bookkeeping)
    private val _ledgerEntries = MutableStateFlow<List<LedgerEntry>>(emptyList())
    val ledgerEntries: StateFlow<List<LedgerEntry>> = _ledgerEntries.asStateFlow()

    // Withdrawal Requests
    private val _withdrawalRequests = MutableStateFlow<List<WithdrawalRequest>>(emptyList())
    val withdrawalRequests: StateFlow<List<WithdrawalRequest>> = _withdrawalRequests.asStateFlow()

    // Notifications
    private val _notifications = MutableStateFlow<List<EmporiumNotification>>(emptyList())
    val notifications: StateFlow<List<EmporiumNotification>> = _notifications.asStateFlow()

    init {
        initStorefronts()
        initInitialProducts()
        initInitialLedger()
        initInitialDeliveries()
        initNotifications()
    }

    private fun initStorefronts() {
        _storefronts.value = listOf(
            Storefront(
                id = "store_kemet",
                sellerId = "user_alex_01",
                storeName = "Kemet Digital Studio",
                slug = "kemet-digital",
                headline = "Enterprise SaaS kits, Kotlin Compose & Microservices",
                biography = "Specialized software architecture agency crafting ultra-fast Android & Web ecosystems.",
                country = "Cameroon",
                countryFlag = "🇨🇲",
                rating = 4.96,
                salesCount = 1420,
                productsCount = 12,
                memberSince = "Jan 2025",
                badge = "PRO CREATOR",
                announcement = "🚀 v2.0 update released for all SaaS boilerplates. Free update in your downloads!"
            ),
            Storefront(
                id = "store_nairobi_ai",
                sellerId = "user_amina_02",
                storeName = "Nairobi AI Lab",
                slug = "nairobi-ai",
                headline = "Autonomous Agents, Multimodal Prompts & RAG Blueprints",
                biography = "AI researchers and machine learning engineers developing production agent systems.",
                country = "Kenya",
                countryFlag = "🇰🇪",
                rating = 4.92,
                salesCount = 890,
                productsCount = 8,
                memberSince = "Aug 2025",
                badge = "FEATURED CREATOR",
                announcement = "New Gemini 2.0 Flash agent pipeline added with structured JSON schema outputs."
            ),
            Storefront(
                id = "store_atlas_bim",
                sellerId = "user_omar_03",
                storeName = "Atlas 3D Architecture",
                slug = "atlas-3d",
                headline = "Parametric BIM plans, CAD files & photorealistic Blender assets",
                biography = "International architectural design collective delivering sustainable building BIM files.",
                country = "Morocco",
                countryFlag = "🇲🇦",
                rating = 4.98,
                salesCount = 650,
                productsCount = 15,
                memberSince = "Mar 2025",
                badge = "VERIFIED SELLER",
                announcement = "Commercial BIM villa plans are fully compliant with Eurocode and IBC standards."
            ),
            Storefront(
                id = "store_sankofa",
                sellerId = "user_kofi_04",
                storeName = "Sankofa Soundworks",
                slug = "sankofa-sounds",
                headline = "Grammy-grade Afrobeats stems, Amapiano packs & DAW suites",
                biography = "West African sound engineers & producers offering royalty-free commercial stems.",
                country = "Ghana",
                countryFlag = "🇬🇭",
                rating = 4.94,
                salesCount = 1230,
                productsCount = 19,
                memberSince = "Feb 2025",
                badge = "TOP AUDIO",
                announcement = "Afrobeats Fusion Vol. 4 with full uncompressed 24-bit 48kHz WAV multitracks."
            )
        )
    }

    private fun initInitialProducts() {
        _products.value = listOf(
            Product(
                id = "prod_saas_01",
                title = "OmniCommerce Pro: Full-Stack Multi-Vendor Marketplace SaaS",
                shortDescription = "Production-ready digital marketplace with Kotlin Jetpack Compose Android client, PostgreSQL schema, and Stripe/MoMo payments.",
                fullDescription = "OmniCommerce Pro is an enterprise-grade digital marketplace boilerplate engineered for rapid launch. Includes complete responsive UI, double-entry financial ledger logic, multi-currency engine (XAF, XOF, USD, EUR), automated digital delivery system, and modular payment adapters for MTN Mobile Money, Orange Money, and Stripe.",
                categoryId = "cat_software",
                subcategory = "SaaS Tools",
                creatorId = "user_alex_01",
                creatorName = "Alexandre Kamga",
                creatorCountry = "Cameroon",
                creatorCountryFlag = "🇨🇲",
                storefrontSlug = "kemet-digital",
                basePriceUsd = 129.00,
                discountPriceUsd = 89.00,
                rating = 4.98,
                reviewCount = 54,
                salesCount = 428,
                isFeatured = true,
                isTrending = true,
                isSpecialOffer = true,
                version = "v2.4.1",
                fileFormat = "ZIP (Source Code + Documentation)",
                fileSizeFormatted = "142.8 MB",
                languages = listOf("Kotlin", "TypeScript", "SQL", "English", "Français"),
                tags = listOf("Marketplace", "SaaS", "Jetpack Compose", "PostgreSQL", "Mobile Money"),
                previewGradientStartHex = 0xFF123B43,
                previewGradientEndHex = 0xFF477C89,
                reviews = listOf(
                    Review(
                        id = "rev_1",
                        reviewerName = "Kwame Asante",
                        reviewerCountry = "Ghana 🇬🇭",
                        rating = 5,
                        comment = "Phenomenal architecture. Saved us over 4 months of engineering time on our pan-African digital store.",
                        date = "Nov 04, 2026",
                        helpfulCount = 18
                    ),
                    Review(
                        id = "rev_2",
                        reviewerName = "Claire Dubois",
                        reviewerCountry = "France 🇫🇷",
                        rating = 5,
                        comment = "Clean code, zero regressions, and the documentation for MTN & Orange Money integration is stellar.",
                        date = "Oct 28, 2026",
                        helpfulCount = 12
                    )
                )
            ),
            Product(
                id = "prod_ai_01",
                title = "ApexAgent: Autonomous Multi-Tool AI Agent System",
                shortDescription = "Modular agentic framework with tool calling, memory indexing, Gemini 2.0 Flash routing, and automated webhook triggers.",
                fullDescription = "ApexAgent provides production-grade orchestration for autonomous digital workers. Equipped with memory vectors, retry strategies, structured JSON parsing, real-time streaming, and customizable domain workflows for customer support, lead qualification, and code generation.",
                categoryId = "cat_ai",
                subcategory = "Autonomous AI Agents",
                creatorId = "user_amina_02",
                creatorName = "Amina Ndung'u",
                creatorCountry = "Kenya",
                creatorCountryFlag = "🇰🇪",
                storefrontSlug = "nairobi-ai",
                basePriceUsd = 79.00,
                rating = 4.95,
                reviewCount = 38,
                salesCount = 312,
                isFeatured = true,
                isTrending = true,
                isNewArrival = true,
                version = "v1.5.0",
                fileFormat = "ZIP (Python + TypeScript)",
                fileSizeFormatted = "38.4 MB",
                tags = listOf("AI Agent", "Gemini", "Automation", "LLM", "Tool Calling"),
                previewGradientStartHex = 0xFF0D323A,
                previewGradientEndHex = 0xFF2C6D7C
            ),
            Product(
                id = "prod_arch_01",
                title = "Sahara Eco-Villa: Complete Sustainable BIM & IFC Architectural Suite",
                shortDescription = "Architect-certified Revit BIM model, structural CAD files, passive cooling calculations, and 8K Blender cycles renders.",
                fullDescription = "Comprehensive architectural documentation for a 450 sqm luxury contemporary eco-villa designed for tropical and semi-arid climates. Includes structural calculation reports, MEP layouts, solar orientation simulations, bill of materials, and native IFC files.",
                categoryId = "cat_architecture",
                subcategory = "BIM & IFC Projects",
                creatorId = "user_omar_03",
                creatorName = "Omar Benjelloun",
                creatorCountry = "Morocco",
                creatorCountryFlag = "🇲🇦",
                storefrontSlug = "atlas-3d",
                basePriceUsd = 149.00,
                discountPriceUsd = 119.00,
                rating = 5.0,
                reviewCount = 22,
                salesCount = 175,
                isFeatured = true,
                isSpecialOffer = true,
                version = "v3.1",
                fileFormat = "ZIP (RVT, IFC, DWG, BLEND)",
                fileSizeFormatted = "580.0 MB",
                tags = listOf("BIM", "Architecture", "Blender 3D", "CAD", "Sustainable Design"),
                previewGradientStartHex = 0xFF1B4953,
                previewGradientEndHex = 0xFF588B97
            ),
            Product(
                id = "prod_audio_01",
                title = "Lagos to London: Premium Afrobeats & Amapiano Master Suite",
                shortDescription = "12 complete royalty-free song arrangements with 24-bit multitrack stems, MIDI chord progressions, and Serum presets.",
                fullDescription = "Handcrafted by top West African session musicians and sound engineers. Featuring authentic talking drum grooves, log drums, brass sections, warm analog synth basslines, and vocal chops. Fully cleared for commercial streaming, sync licensing, and broadcast.",
                categoryId = "cat_audio",
                subcategory = "Beats & Instrumentals",
                creatorId = "user_kofi_04",
                creatorName = "Kofi Mensah",
                creatorCountry = "Ghana",
                creatorCountryFlag = "🇬🇭",
                storefrontSlug = "sankofa-sounds",
                basePriceUsd = 49.00,
                rating = 4.96,
                reviewCount = 67,
                salesCount = 890,
                isTrending = true,
                version = "v1.0",
                fileFormat = "ZIP (24-bit WAV + MIDI)",
                fileSizeFormatted = "1.8 GB",
                tags = listOf("Afrobeats", "Amapiano", "WAV Stems", "Music Production", "Royalty Free"),
                previewGradientStartHex = 0xFF14434C,
                previewGradientEndHex = 0xFF3D7481
            ),
            Product(
                id = "prod_design_01",
                title = "Vanguard: Luxury Tech Brand Identity & Design System",
                shortDescription = "150+ component Figma design system, typographic hierarchy, luxury packaging mockups, and vector logo collection.",
                fullDescription = "Engineered for fintechs, luxury marketplaces, and high-growth technology companies. Built with Figma variables, auto-layout 5.0, dark/light token architecture, and export-ready SVG brand assets.",
                categoryId = "cat_graphic_design",
                subcategory = "Brand Identity Kits",
                creatorId = "user_alex_01",
                creatorName = "Alexandre Kamga",
                creatorCountry = "Cameroon",
                creatorCountryFlag = "🇨🇲",
                storefrontSlug = "kemet-digital",
                basePriceUsd = 59.00,
                rating = 4.91,
                reviewCount = 41,
                salesCount = 520,
                version = "v2.0",
                fileFormat = "Figma (.fig) + Vector Assets (SVG, AI)",
                fileSizeFormatted = "95.0 MB",
                tags = listOf("Figma", "Branding", "Design System", "Luxury", "UI Kit"),
                previewGradientStartHex = 0xFF10363D,
                previewGradientEndHex = 0xFF4A808E
            ),
            Product(
                id = "prod_dev_01",
                title = "AetherUI: Jetpack Compose Material 3 Component Library",
                shortDescription = "80+ premium Android composables: animated charts, credit card inputs, bottom sheets, and biometric auth screens.",
                fullDescription = "Production-hardened Jetpack Compose UI library. Zero external dependencies, 100% Kotlin DSL, WCAG AA contrast compliance, edge-to-edge window insets support, and seamless dark mode transitions.",
                categoryId = "cat_development",
                subcategory = "UI kits",
                creatorId = "user_alex_01",
                creatorName = "Alexandre Kamga",
                creatorCountry = "Cameroon",
                creatorCountryFlag = "🇨🇲",
                storefrontSlug = "kemet-digital",
                basePriceUsd = 69.00,
                discountPriceUsd = 49.00,
                rating = 4.97,
                reviewCount = 82,
                salesCount = 670,
                isNewArrival = true,
                isSpecialOffer = true,
                version = "v1.4.2",
                fileFormat = "AAR + Full Source (.kt)",
                fileSizeFormatted = "22.1 MB",
                tags = listOf("Jetpack Compose", "Android", "Kotlin", "Material 3", "UI Kit"),
                previewGradientStartHex = 0xFF184650,
                previewGradientEndHex = 0xFF356975
            ),
            Product(
                id = "prod_biz_01",
                title = "VentureScale: Series A to C Financial Model & Valuation Suite",
                shortDescription = "Audit-ready Excel financial model with 5-year projections, CAC/LTV cohorts, cap table, and scenario sensitivities.",
                fullDescription = "Used by over 300 venture-backed startups to secure seed and Series A funding. Built with dynamic macros, currency toggles, headcount planning, revenue waterfalls, and automatic executive dashboard generation.",
                categoryId = "cat_business",
                subcategory = "Financial Models (Excel)",
                creatorId = "user_amina_02",
                creatorName = "Amina Ndung'u",
                creatorCountry = "Kenya",
                creatorCountryFlag = "🇰🇪",
                storefrontSlug = "nairobi-ai",
                basePriceUsd = 65.00,
                rating = 4.93,
                reviewCount = 33,
                salesCount = 290,
                version = "v4.0",
                fileFormat = "XLSX + Google Sheets",
                fileSizeFormatted = "18.5 MB",
                tags = listOf("Financial Model", "Excel", "Startup", "Valuation", "Cap Table"),
                previewGradientStartHex = 0xFF123B43,
                previewGradientEndHex = 0xFF508593
            ),
            Product(
                id = "prod_edu_01",
                title = "Zero to Distributed Systems Architect: Complete Master Handbook",
                shortDescription = "480-page DRM-free illustrated guide covering Raft consensus, event sourcing, Kafka partitions, and zero-downtime deploys.",
                fullDescription = "From foundational concurrency primitives to multi-region distributed databases. Written by principal software engineers with production case studies from high-throughput fintech and marketplace infrastructure.",
                categoryId = "cat_education",
                subcategory = "Technical E-Books",
                creatorId = "user_alex_01",
                creatorName = "Alexandre Kamga",
                creatorCountry = "Cameroon",
                creatorCountryFlag = "🇨🇲",
                storefrontSlug = "kemet-digital",
                basePriceUsd = 39.00,
                rating = 4.99,
                reviewCount = 114,
                salesCount = 1040,
                isFeatured = true,
                version = "2026 Edition",
                fileFormat = "PDF + EPUB + Interactive Obsidian Vault",
                fileSizeFormatted = "64.0 MB",
                tags = listOf("Distributed Systems", "E-Book", "Architecture", "Engineering", "Guide"),
                previewGradientStartHex = 0xFF0F3840,
                previewGradientEndHex = 0xFF3C727F
            )
        )
    }

    private fun initInitialDeliveries() {
        val cert = PurchasedLicenseCertificate(
            certificateId = "CERT-EMP-89421",
            licenseKey = "EMP-COMM-9281-7412-KMT",
            licenseType = LicenseType.COMMERCIAL,
            buyerName = "Alexandre Kamga",
            buyerEmail = "alex.kamga@emporium.io",
            issueDate = "Nov 02, 2026",
            allowedUses = "Commercial client projects, up to 5 seats, perpetual rights",
            digitalSignature = "SHA256:d8a94bc72e1189ac354bf288e730a"
        )

        _digitalDeliveries.value = listOf(
            DigitalDeliveryItem(
                deliveryId = "del_01",
                orderId = "ORD-2026-9041",
                productId = "prod_arch_01",
                productTitle = "Sahara Eco-Villa: Complete Sustainable BIM & IFC Architectural Suite",
                version = "v3.1",
                fileFormat = "ZIP (RVT, IFC, DWG, BLEND)",
                fileSize = "580.0 MB",
                downloadToken = "tok_sec_9938a71b2",
                downloadCount = 2,
                downloadLimit = 10,
                licenseCertificate = cert,
                downloadUrl = "https://storage.emporium.io/deliveries/secure/sahara-eco-villa-v3.1.zip"
            )
        )
    }

    private fun initInitialLedger() {
        _ledgerEntries.value = listOf(
            LedgerEntry(
                id = "ledg_01",
                transactionTimestamp = "Nov 11, 2026 14:22",
                referenceOrderNumber = "ORD-2026-8812",
                debitAccount = LedgerAccountType.CUSTOMER_CLEARING,
                creditAccount = LedgerAccountType.SELLER_PAYABLE,
                amountUsd = 89.00,
                commissionRateApplied = 0.10, // Pro Seller (10%)
                platformCutUsd = 8.90,
                sellerCutUsd = 80.10,
                immutableHash = "SHA256:0b98a3c5d7914",
                description = "Purchase of OmniCommerce Pro SaaS by user_buyer_77 via MTN MoMo"
            ),
            LedgerEntry(
                id = "ledg_02",
                transactionTimestamp = "Nov 10, 2026 09:15",
                referenceOrderNumber = "ORD-2026-8790",
                debitAccount = LedgerAccountType.CUSTOMER_CLEARING,
                creditAccount = LedgerAccountType.SELLER_PAYABLE,
                amountUsd = 49.00,
                commissionRateApplied = 0.10,
                platformCutUsd = 4.90,
                sellerCutUsd = 44.10,
                immutableHash = "SHA256:e7a1928cbf401",
                description = "Purchase of AetherUI Jetpack Compose Kit via Orange Money"
            ),
            LedgerEntry(
                id = "ledg_03",
                transactionTimestamp = "Nov 08, 2026 18:40",
                referenceOrderNumber = "WITHDRAW-741",
                debitAccount = LedgerAccountType.SELLER_PAYABLE,
                creditAccount = LedgerAccountType.WITHDRAWAL_CLEARING,
                amountUsd = 500.00,
                commissionRateApplied = 0.0,
                platformCutUsd = 0.0,
                sellerCutUsd = 500.00,
                immutableHash = "SHA256:91af88301c22a",
                description = "Settlement of approved seller withdrawal via MTN MoMo (+237 671***)"
            )
        )

        _withdrawalRequests.value = listOf(
            WithdrawalRequest(
                id = "with_01",
                sellerId = "user_alex_01",
                sellerName = "Alexandre Kamga",
                amountUsd = 500.00,
                payoutMethod = "MTN Mobile Money (+237 671 448 920)",
                status = WithdrawalStatus.PAID,
                requestDate = "Nov 08, 2026",
                transactionRef = "MTN-TX-9941829"
            ),
            WithdrawalRequest(
                id = "with_02",
                sellerId = "user_alex_01",
                sellerName = "Alexandre Kamga",
                amountUsd = 350.00,
                payoutMethod = "Orange Money (+237 699 112 334)",
                status = WithdrawalStatus.APPROVED,
                requestDate = "Nov 11, 2026",
                transactionRef = "OM-TX-4401928"
            )
        )
    }

    private fun initNotifications() {
        _notifications.value = listOf(
            EmporiumNotification(
                id = "notif_1",
                title = "Order Delivery Ready",
                message = "Your download token and commercial certificate for 'Sahara Eco-Villa' are active.",
                timestamp = "2 hours ago",
                type = NotificationType.DIGITAL_DELIVERY_READY
            ),
            EmporiumNotification(
                id = "notif_2",
                title = "Seller Earnings Credited",
                message = "You earned $80.10 net from sale of OmniCommerce Pro (Commission: 10% Pro rate).",
                timestamp = "1 day ago",
                type = NotificationType.SELLER_EARNINGS_CREDITED
            ),
            EmporiumNotification(
                id = "notif_3",
                title = "Withdrawal Approved",
                message = "Your payout request of $350.00 via Orange Money has been approved by Finance.",
                timestamp = "2 days ago",
                type = NotificationType.WITHDRAWAL_UPDATE
            )
        )
    }

    // Currency Switcher
    fun setCurrency(currencyCode: String) {
        val curr = Currencies.get(currencyCode)
        _currentCurrency.value = curr
        _currentUser.update { it.copy(preferredCurrency = currencyCode) }
    }

    // Language Switcher
    fun setLanguage(language: String) {
        _currentLanguage.value = language
        _currentUser.update { it.copy(preferredLanguage = language) }
    }

    // Switch Role for testing Visitor, Buyer, Seller, Moderator, Finance, Admin
    fun switchUserRole(role: UserRole) {
        _currentUser.update { it.copy(role = role) }
    }

    // Shopping Cart Operations
    fun addToCart(product: Product, licenseType: LicenseType = LicenseType.PERSONAL) {
        _cartItems.update { current ->
            val existingIndex = current.indexOfFirst {
                it.product.id == product.id && it.selectedLicense == licenseType
            }
            if (existingIndex >= 0) {
                current.mapIndexed { idx, item ->
                    if (idx == existingIndex) item.copy(quantity = item.quantity + 1) else item
                }
            } else {
                current + CartItem(product = product, selectedLicense = licenseType, quantity = 1)
            }
        }
    }

    fun updateCartQuantity(itemId: String, delta: Int) {
        _cartItems.update { current ->
            current.mapNotNull { item ->
                if (item.id == itemId) {
                    val newQty = item.quantity + delta
                    if (newQty > 0) item.copy(quantity = newQty) else null
                } else item
            }
        }
    }

    fun removeCartItem(itemId: String) {
        _cartItems.update { current -> current.filterNot { it.id == itemId } }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _appliedCoupon.value = null
    }

    fun applyCoupon(code: String): Boolean {
        val trimmed = code.trim().uppercase()
        return if (trimmed == "EMPORIUM20" || trimmed == "WELCOME10" || trimmed == "AFRICA50") {
            _appliedCoupon.value = trimmed
            true
        } else {
            false
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun toggleWishlist(productId: String) {
        _wishlist.update { current ->
            if (current.contains(productId)) current - productId else current + productId
        }
    }

    // Checkout & Order Creation
    fun processCheckout(paymentProvider: PaymentProvider, accountReference: String): Result<Order> {
        val items = _cartItems.value
        if (items.isEmpty()) return Result.failure(IllegalStateException("Cart is empty"))

        val subtotal = items.sumOf { it.totalPriceUsd }
        val discountRate = when (_appliedCoupon.value) {
            "EMPORIUM20" -> 0.20
            "WELCOME10" -> 0.10
            "AFRICA50" -> 0.50
            else -> 0.0
        }
        val discount = subtotal * discountRate
        val total = (subtotal - discount).coerceAtLeast(0.0)

        val orderNum = "ORD-2026-${(1000..9999).random()}"
        val nowFormatted = dateFormat.format(Date())
        val dateOnly = dateOnlyFormat.format(Date())

        // Digital Deliveries & Certificates generated for each item
        val deliveries = items.map { item ->
            val certId = "CERT-EMP-${(10000..99999).random()}"
            val licenseKey = "EMP-${item.selectedLicense.name.take(4)}-${(1000..9999).random()}-${(1000..9999).random()}"
            val cert = PurchasedLicenseCertificate(
                certificateId = certId,
                licenseKey = licenseKey,
                licenseType = item.selectedLicense,
                buyerName = _currentUser.value.name,
                buyerEmail = _currentUser.value.email,
                issueDate = dateOnly,
                allowedUses = "${item.selectedLicense.title}: ${item.selectedLicense.description}",
                digitalSignature = "SHA256:${UUID.randomUUID().toString().replace("-", "").take(24)}"
            )

            DigitalDeliveryItem(
                deliveryId = "del_${UUID.randomUUID().toString().take(8)}",
                orderId = orderNum,
                productId = item.product.id,
                productTitle = item.product.title,
                version = item.product.version,
                fileFormat = item.product.fileFormat,
                fileSize = item.product.fileSizeFormatted,
                downloadToken = "tok_${UUID.randomUUID().toString().take(12)}",
                downloadCount = 0,
                downloadLimit = 10,
                licenseCertificate = cert,
                downloadUrl = "https://storage.emporium.io/deliveries/secure/${item.product.id}.zip"
            )
        }

        val order = Order(
            id = UUID.randomUUID().toString(),
            orderNumber = orderNum,
            buyerId = _currentUser.value.id,
            buyerName = _currentUser.value.name,
            items = items,
            subtotalUsd = subtotal,
            discountUsd = discount,
            taxUsd = 0.0,
            totalUsd = total,
            paymentProvider = paymentProvider,
            paymentReference = if (accountReference.isNotBlank()) accountReference else "TX-REF-${UUID.randomUUID().toString().take(8).uppercase()}",
            status = "COMPLETED",
            purchaseDate = nowFormatted,
            digitalDeliveries = deliveries
        )

        // Calculate platform commission and seller revenue
        // Pro rate is 10%, Standard 15%, Premium 7%
        val commissionRate = when (_currentUser.value.role) {
            UserRole.PREMIUM_SELLER -> 0.07
            UserRole.PROFESSIONAL_SELLER -> 0.10
            else -> 0.15
        }
        val platformCut = total * commissionRate
        val sellerCut = total - platformCut

        // Generate Double-Entry Financial Ledger Entry
        val ledgerEntry = LedgerEntry(
            id = "ledg_${UUID.randomUUID().toString().take(8)}",
            transactionTimestamp = nowFormatted,
            referenceOrderNumber = orderNum,
            debitAccount = LedgerAccountType.CUSTOMER_CLEARING,
            creditAccount = LedgerAccountType.SELLER_PAYABLE,
            amountUsd = total,
            commissionRateApplied = commissionRate,
            platformCutUsd = platformCut,
            sellerCutUsd = sellerCut,
            immutableHash = "SHA256:${UUID.randomUUID().toString().replace("-", "")}",
            description = "Order $orderNum verified via ${paymentProvider.title} (${paymentProvider.region})"
        )

        // Update state
        _orders.update { listOf(order) + it }
        _digitalDeliveries.update { deliveries + it }
        _ledgerEntries.update { listOf(ledgerEntry) + it }
        _currentUser.update {
            it.copy(
                totalPurchases = it.totalPurchases + items.size,
                availableBalance = it.availableBalance + sellerCut
            )
        }

        // Notification
        _notifications.update { current ->
            listOf(
                EmporiumNotification(
                    id = UUID.randomUUID().toString(),
                    title = "Payment Successful ($orderNum)",
                    message = "Your purchase of ${items.size} digital items via ${paymentProvider.title} is confirmed. Download files ready.",
                    timestamp = "Just now",
                    type = NotificationType.ORDER_SUCCESS
                )
            ) + current
        }

        // Clear cart
        clearCart()

        return Result.success(order)
    }

    // Product Publishing (Seller Feature)
    fun publishProduct(
        title: String,
        shortDescription: String,
        fullDescription: String,
        categoryId: String,
        subcategory: String,
        priceUsd: Double,
        fileFormat: String,
        tags: List<String>
    ): Product {
        val user = _currentUser.value
        val isFlagged = title.contains("hack", ignoreCase = true) || title.contains("crack", ignoreCase = true)
        val status = if (isFlagged) ModerationStatus.FLAGGED else ModerationStatus.APPROVED

        val newProduct = Product(
            id = "prod_${UUID.randomUUID().toString().take(8)}",
            title = title,
            shortDescription = shortDescription,
            fullDescription = fullDescription,
            categoryId = categoryId,
            subcategory = subcategory,
            creatorId = user.id,
            creatorName = user.name,
            creatorCountry = user.country,
            creatorCountryFlag = user.countryFlag,
            storefrontSlug = user.storefrontSlug ?: "creator-store",
            basePriceUsd = priceUsd,
            rating = 5.0,
            reviewCount = 0,
            salesCount = 0,
            isNewArrival = true,
            version = "v1.0.0",
            fileFormat = fileFormat,
            fileSizeFormatted = "24.5 MB",
            tags = tags,
            previewGradientStartHex = 0xFF123B43,
            previewGradientEndHex = 0xFF477C89,
            moderationStatus = status
        )

        _products.update { listOf(newProduct) + it }
        _currentUser.update { it.copy(totalSales = it.totalSales + 1) }

        _notifications.update { current ->
            listOf(
                EmporiumNotification(
                    id = UUID.randomUUID().toString(),
                    title = if (status == ModerationStatus.APPROVED) "Product Published" else "Product In Moderation",
                    message = if (status == ModerationStatus.APPROVED)
                        "'$title' passed automated security checks and is live on the global marketplace."
                    else
                        "'$title' has been flagged for human moderator verification.",
                    timestamp = "Just now",
                    type = NotificationType.PRODUCT_MODERATED
                )
            ) + current
        }

        return newProduct
    }

    // Seller Withdrawal
    fun requestWithdrawal(amountUsd: Double, payoutMethod: String): Boolean {
        val user = _currentUser.value
        if (amountUsd <= 0 || amountUsd > user.availableBalance) return false

        val reqId = "with_${UUID.randomUUID().toString().take(8)}"
        val newReq = WithdrawalRequest(
            id = reqId,
            sellerId = user.id,
            sellerName = user.name,
            amountUsd = amountUsd,
            payoutMethod = payoutMethod,
            status = WithdrawalStatus.REQUESTED,
            requestDate = dateOnlyFormat.format(Date()),
            transactionRef = "REF-${UUID.randomUUID().toString().take(8).uppercase()}"
        )

        _currentUser.update {
            it.copy(
                availableBalance = it.availableBalance - amountUsd,
                pendingBalance = it.pendingBalance + amountUsd
            )
        }
        _withdrawalRequests.update { listOf(newReq) + it }

        _notifications.update { current ->
            listOf(
                EmporiumNotification(
                    id = UUID.randomUUID().toString(),
                    title = "Withdrawal Submitted",
                    message = "Payout request of $$amountUsd via $payoutMethod is under review by finance.",
                    timestamp = "Just now",
                    type = NotificationType.WITHDRAWAL_UPDATE
                )
            ) + current
        }

        return true
    }

    // Moderation & Finance Admin Actions
    fun updateWithdrawalStatus(withdrawalId: String, newStatus: WithdrawalStatus) {
        _withdrawalRequests.update { list ->
            list.map { req ->
                if (req.id == withdrawalId) {
                    if (newStatus == WithdrawalStatus.PAID) {
                        _currentUser.update { user ->
                            user.copy(
                                pendingBalance = (user.pendingBalance - req.amountUsd).coerceAtLeast(0.0),
                                withdrawnBalance = user.withdrawnBalance + req.amountUsd
                            )
                        }
                    }
                    req.copy(status = newStatus)
                } else req
            }
        }
    }

    fun updateProductModeration(productId: String, status: ModerationStatus) {
        _products.update { list ->
            list.map { if (it.id == productId) it.copy(moderationStatus = status) else it }
        }
    }

    fun addProductReview(productId: String, rating: Int, comment: String) {
        val user = _currentUser.value
        val review = Review(
            id = UUID.randomUUID().toString(),
            reviewerName = user.name,
            reviewerCountry = "${user.country} ${user.countryFlag}",
            rating = rating,
            comment = comment,
            date = dateOnlyFormat.format(Date()),
            isVerifiedPurchase = true,
            helpfulCount = 0
        )
        _products.update { list ->
            list.map { prod ->
                if (prod.id == productId) {
                    val updatedReviews = listOf(review) + prod.reviews
                    val newAvg = updatedReviews.map { it.rating }.average()
                    prod.copy(
                        reviews = updatedReviews,
                        reviewCount = updatedReviews.size,
                        rating = String.format(Locale.US, "%.2f", newAvg).toDouble()
                    )
                } else prod
            }
        }
    }

    // Backend API synchronization & authentication

    suspend fun syncFromBackend(): Result<Unit> {
        _apiConnectionState.value = ApiConnectionState.CHECKING
        _apiStatusMessage.value = null
        return try {
            val readiness = api.checkReadiness()
            if (!readiness.isSuccessful) {
                val health = api.checkHealth()
                if (!health.isSuccessful) {
                    _apiConnectionState.value = ApiConnectionState.OFFLINE
                    _apiStatusMessage.value = "API unreachable (HTTP ${readiness.code()})"
                    return Result.failure(IllegalStateException("API unreachable"))
                }
                _apiConnectionState.value = ApiConnectionState.OFFLINE
                _apiStatusMessage.value = "API reachable, PostgreSQL disconnected"
                return Result.failure(IllegalStateException("Database disconnected"))
            }

            val remoteCategories = api.getCategories()
            if (remoteCategories.isNotEmpty()) {
                _categories.value = remoteCategories.map { it.toDomain() }
            }

            val remoteProducts = api.listProducts(page = 1, limit = 50)
            if (remoteProducts.data.isNotEmpty()) {
                _products.value = remoteProducts.data.map { it.toDomain() }
            }

            _apiConnectionState.value = ApiConnectionState.CONNECTED
            var statusNote = "Synced ${remoteProducts.data.size} products, ${remoteCategories.size} categories"

            // Restore persisted session using Keystore-stored refresh token
            val storedRefresh = apiClient.tokenManager.refreshToken
            if (apiClient.tokenManager.accessToken.isNullOrBlank() && !storedRefresh.isNullOrBlank()) {
                try {
                    val refreshed = api.refresh(RefreshRequest(refreshToken = storedRefresh))
                    apiClient.tokenManager.updateTokens(refreshed.accessToken, refreshed.refreshToken)
                    _isAuthenticated.value = true
                    refreshCurrentUser().getOrNull()?.let { user ->
                        statusNote = "$statusNote • Session restored (${user.email})"
                    }
                } catch (_: Exception) {
                    apiClient.tokenManager.clear()
                    _isAuthenticated.value = false
                }
            }

            _apiStatusMessage.value = statusNote
            Result.success(Unit)
        } catch (e: Exception) {
            _apiConnectionState.value = ApiConnectionState.OFFLINE
            _apiStatusMessage.value = e.localizedMessage ?: "Connection failed"
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserProfile> {
        return try {
            val response = api.login(LoginRequest(email = email.trim(), password = password))
            apiClient.tokenManager.updateTokens(response.accessToken, response.refreshToken)
            _isAuthenticated.value = true
            _apiConnectionState.value = ApiConnectionState.CONNECTED
            val baseUser = response.user.toDomain(_currentUser.value)
            _currentUser.value = baseUser
            val enriched = refreshCurrentUser().getOrDefault(baseUser)
            _apiStatusMessage.value = "Signed in as ${enriched.email}"
            Result.success(enriched)
        } catch (e: Exception) {
            _apiStatusMessage.value = e.localizedMessage ?: "Sign in failed"
            Result.failure(e)
        }
    }

    suspend fun register(
        email: String,
        password: String,
        fullName: String,
        accountType: String = "BUYER"
    ): Result<UserProfile> {
        return try {
            val response = api.register(
                RegisterRequest(
                    email = email.trim(),
                    password = password,
                    fullName = fullName.trim(),
                    accountType = accountType
                )
            )
            apiClient.tokenManager.updateTokens(response.accessToken, response.refreshToken)
            _isAuthenticated.value = true
            _apiConnectionState.value = ApiConnectionState.CONNECTED
            val baseUser = response.user.toDomain(_currentUser.value)
            _currentUser.value = baseUser
            val enriched = refreshCurrentUser().getOrDefault(baseUser)
            _apiStatusMessage.value = "Account created for ${enriched.email}"
            Result.success(enriched)
        } catch (e: Exception) {
            _apiStatusMessage.value = e.localizedMessage ?: "Registration failed"
            Result.failure(e)
        }
    }

    suspend fun refreshCurrentUser(): Result<UserProfile> {
        return try {
            val me = api.getMe()
            var updated = me.toDomain(_currentUser.value)
            me.sellerProfile?.let {
                runCatching { api.getSellerProfile() }.getOrNull()?.let { seller ->
                    seller.balance?.let { bal ->
                        updated = updated.copy(
                            availableBalance = bal.availableBalance.toDoubleOrNull() ?: updated.availableBalance,
                            pendingBalance = bal.pendingBalance.toDoubleOrNull() ?: updated.pendingBalance,
                            withdrawnBalance = bal.withdrawnBalance.toDoubleOrNull() ?: updated.withdrawnBalance
                        )
                    }
                    seller.storefront?.let { sf ->
                        updated = updated.copy(storefrontSlug = sf.slug)
                    }
                }
            }
            _currentUser.value = updated
            _currentCurrency.value = Currencies.get(updated.preferredCurrency)
            _currentLanguage.value = updated.preferredLanguage
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        runCatching { api.logout() }
        apiClient.tokenManager.clear()
        _isAuthenticated.value = false
        _apiStatusMessage.value = "Signed out"
    }
}
