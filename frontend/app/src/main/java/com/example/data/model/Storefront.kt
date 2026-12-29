package com.example.data.model

data class Storefront(
    val id: String,
    val sellerId: String,
    val storeName: String,
    val slug: String,
    val headline: String,
    val biography: String,
    val country: String,
    val countryFlag: String,
    val rating: Double,
    val salesCount: Int,
    val productsCount: Int,
    val memberSince: String,
    val badge: String,
    val announcement: String,
    val socialTwitter: String = "@creator",
    val socialGithub: String = "github.com/creator",
    val website: String = "creator.io"
)

data class EmporiumNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val type: NotificationType,
    val isRead: Boolean = false
)

enum class NotificationType {
    ORDER_SUCCESS,
    DIGITAL_DELIVERY_READY,
    SELLER_EARNINGS_CREDITED,
    WITHDRAWAL_UPDATE,
    PRODUCT_MODERATED,
    SECURITY_ALERT
}
