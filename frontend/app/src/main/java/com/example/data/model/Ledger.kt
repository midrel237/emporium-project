package com.example.data.model

enum class LedgerAccountType(val accountName: String) {
    CUSTOMER_CLEARING("Customer Payment Clearing"),
    PLATFORM_REVENUE("Platform Commission Revenue"),
    SELLER_PAYABLE("Seller Payable Balance"),
    WITHDRAWAL_CLEARING("Withdrawal Settlement Clearing"),
    PROVIDER_FEES("Payment Gateway Processing Fees")
}

data class LedgerEntry(
    val id: String,
    val transactionTimestamp: String,
    val referenceOrderNumber: String,
    val debitAccount: LedgerAccountType,
    val creditAccount: LedgerAccountType,
    val amountUsd: Double,
    val commissionRateApplied: Double, // e.g. 0.15 for 15%
    val platformCutUsd: Double,
    val sellerCutUsd: Double,
    val immutableHash: String,
    val description: String
)

enum class WithdrawalStatus(val label: String, val badgeColorHex: Long) {
    REQUESTED("Requested", 0xFFC58A32),
    UNDER_REVIEW("Under Review", 0xFF477C89),
    APPROVED("Approved", 0xFF16845B),
    PROCESSING("Processing", 0xFF5856D6),
    PAID("Paid", 0xFF123B43),
    REJECTED("Rejected", 0xFFD64545)
}

data class WithdrawalRequest(
    val id: String,
    val sellerId: String,
    val sellerName: String,
    val amountUsd: Double,
    val payoutMethod: String, // e.g. "MTN Mobile Money +237 671...", "Orange Money +221...", "Bank Wire (IBAN)"
    val status: WithdrawalStatus,
    val requestDate: String,
    val transactionRef: String
)

enum class SellerPlanTier(
    val planName: String,
    val commissionPercent: Int,
    val monthlyPriceUsd: Double,
    val productLimit: String,
    val badge: String
) {
    FREE("Standard Seller", 15, 0.0, "Up to 10 Products", "Standard"),
    PRO("Professional Seller", 10, 29.0, "Up to 50 Products", "PRO"),
    PREMIUM("Premium Seller", 7, 79.0, "Unlimited Products", "PREMIUM")
}
