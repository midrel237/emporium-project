package com.example.data.model

import java.util.UUID

data class EmporiumCurrency(
    val code: String,
    val symbol: String,
    val name: String,
    val rateToUsd: Double, // 1 USD = rate * Currency
    val isAfricanMobileMoneyCompatible: Boolean = false
) {
    fun formatAmount(amountUsd: Double): String {
        val converted = amountUsd * rateToUsd
        return when (code) {
            "XAF", "XOF" -> String.format("%,.0f %s", converted, symbol)
            "EUR" -> String.format("%.2f €", converted)
            "GBP" -> String.format("£%.2f", converted)
            "CAD" -> String.format("CA$%.2f", converted)
            else -> String.format("$%.2f", converted)
        }
    }
}

object Currencies {
    val supported = listOf(
        EmporiumCurrency("USD", "$", "US Dollar", 1.0, false),
        EmporiumCurrency("EUR", "€", "Euro", 0.92, false),
        EmporiumCurrency("XAF", "FCFA", "Central African CFA", 605.0, true),
        EmporiumCurrency("XOF", "CFA", "West African CFA", 605.0, true),
        EmporiumCurrency("GBP", "£", "British Pound", 0.79, false),
        EmporiumCurrency("CAD", "CA$", "Canadian Dollar", 1.36, false)
    )

    fun get(code: String): EmporiumCurrency {
        return supported.find { it.code == code } ?: supported.first()
    }
}

enum class PaymentProvider(
    val title: String,
    val subtitle: String,
    val region: String,
    val iconName: String,
    val isInstantDelivery: Boolean = true
) {
    MTN_MOMO("MTN Mobile Money", "Instant MoMo checkout across Africa", "Africa", "Smartphone"),
    ORANGE_MONEY("Orange Money", "Secure OM checkout (Cameroon, Senegal, CI)", "Africa", "Payment"),
    WAVE("Wave Mobile Money", "Zero fee digital money checkout", "Africa", "FlashOn"),
    CARD("Visa / Mastercard", "Global 3D Secure card processing", "International", "CreditCard"),
    STRIPE("Stripe Checkout", "Apple Pay, Google Pay & International cards", "International", "AccountBalance"),
    PAYPAL("PayPal Express", "Buyer protection enabled digital checkout", "International", "Language"),
    WALLET("Emporium Wallet", "Deduct directly from seller / buyer balance", "Global", "AccountBalanceWallet")
}

data class CartItem(
    val id: String = UUID.randomUUID().toString(),
    val product: Product,
    val selectedLicense: LicenseType = LicenseType.PERSONAL,
    val quantity: Int = 1
) {
    val unitPriceUsd: Double
        get() = product.priceForLicense(selectedLicense)

    val totalPriceUsd: Double
        get() = unitPriceUsd * quantity
}

data class PurchasedLicenseCertificate(
    val certificateId: String,
    val licenseKey: String,
    val licenseType: LicenseType,
    val buyerName: String,
    val buyerEmail: String,
    val issueDate: String,
    val allowedUses: String,
    val digitalSignature: String
)

data class DigitalDeliveryItem(
    val deliveryId: String,
    val orderId: String,
    val productId: String,
    val productTitle: String,
    val version: String,
    val fileFormat: String,
    val fileSize: String,
    val downloadToken: String,
    val downloadCount: Int = 0,
    val downloadLimit: Int = 10,
    val expirationDate: String = "Perpetual License",
    val licenseCertificate: PurchasedLicenseCertificate,
    val downloadUrl: String
)

data class Order(
    val id: String,
    val orderNumber: String,
    val buyerId: String,
    val buyerName: String,
    val items: List<CartItem>,
    val subtotalUsd: Double,
    val discountUsd: Double = 0.0,
    val taxUsd: Double = 0.0,
    val totalUsd: Double,
    val paymentProvider: PaymentProvider,
    val paymentReference: String,
    val status: String = "COMPLETED",
    val purchaseDate: String,
    val digitalDeliveries: List<DigitalDeliveryItem>
)
