package com.example.data.model

enum class UserRole(val label: String, val badgeColorHex: Long) {
    VISITOR("Visitor", 0xFF64777C),
    BUYER("Buyer", 0xFF477C89),
    SELLER("Standard Seller", 0xFF16845B),
    PROFESSIONAL_SELLER("Pro Seller", 0xFF123B43),
    PREMIUM_SELLER("Premium Seller", 0xFFC58A32),
    MODERATOR("Moderator", 0xFF5856D6),
    SUPPORT_AGENT("Support Agent", 0xFF007AFF),
    FINANCE_MANAGER("Finance Manager", 0xFF16845B),
    SUPER_ADMIN("Super Admin", 0xFFD64545)
}

data class UserProfile(
    val id: String,
    val email: String,
    val name: String,
    val bio: String,
    val country: String,
    val countryFlag: String,
    val role: UserRole,
    val isVerified: Boolean = true,
    val preferredLanguage: String = "EN",
    val preferredCurrency: String = "USD",
    val storefrontSlug: String? = null,
    val availableBalance: Double = 0.0,
    val pendingBalance: Double = 0.0,
    val withdrawnBalance: Double = 0.0,
    val totalPurchases: Int = 0,
    val totalSales: Int = 0,
    val joinedDate: String = "November 2026"
)
