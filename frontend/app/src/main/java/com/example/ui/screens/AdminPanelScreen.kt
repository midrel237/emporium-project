package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.MarketplaceViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val ledgerEntries by viewModel.ledgerEntries.collectAsState()
    val withdrawalRequests by viewModel.withdrawalRequests.collectAsState()
    val products by viewModel.products.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val currentCurrency by viewModel.currentCurrency.collectAsState()

    var selectedAdminTab by remember { mutableIntStateOf(0) } // 0: Financial Ledger, 1: Product Moderation, 2: Withdrawal Queue, 3: RBAC Roles

    val gmvTotal = remember(ledgerEntries) {
        ledgerEntries.filter { it.debitAccount == LedgerAccountType.CUSTOMER_CLEARING }.sumOf { it.amountUsd }
    }
    val platformRevenueTotal = remember(ledgerEntries) {
        ledgerEntries.sumOf { it.platformCutUsd }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaleGreyishAqua)
            .testTag("admin_panel_screen")
    ) {
        // Admin Header
        Surface(
            color = DeepDuckBlue,
            contentColor = PureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "EMPORIUM Operations Control",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = ErrorRed
                            ) {
                                Text(
                                    text = "AUDIT MODE",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Authenticated as ${currentUser.name} (${currentUser.role.label})",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = LightCeladonBlue
                        )
                    }
                }
            }
        }

        // Admin Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedAdminTab,
            containerColor = PureWhite,
            contentColor = DeepDuckBlue,
            edgePadding = 12.dp
        ) {
            Tab(
                selected = selectedAdminTab == 0,
                onClick = { selectedAdminTab = 0 },
                text = { Text("Financial Ledger (${ledgerEntries.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedAdminTab == 1,
                onClick = { selectedAdminTab = 1 },
                text = { Text("Product Moderation", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedAdminTab == 2,
                onClick = { selectedAdminTab = 2 },
                text = { Text("Withdrawals Queue (${withdrawalRequests.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedAdminTab == 3,
                onClick = { selectedAdminTab = 3 },
                text = { Text("RBAC User Roles", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
            )
        }

        when (selectedAdminTab) {
            0 -> {
                // FINANCIAL LEDGER (Double-Entry Bookkeeping)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Platform Financial Overview",
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Gross Merchandise Value", fontSize = 10.sp, color = SecondaryText)
                                        Text(
                                            text = currentCurrency.formatAmount(gmvTotal),
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = DeepDuckBlue
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Platform Commission Cut", fontSize = 10.sp, color = SecondaryText)
                                        Text(
                                            text = currentCurrency.formatAmount(platformRevenueTotal),
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = SuccessGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Immutable Double-Entry Ledger Transactions",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = PrimaryText
                        )
                    }

                    items(ledgerEntries) { entry ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            modifier = Modifier.fillMaxWidth().testTag("ledger_entry_${entry.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = entry.referenceOrderNumber,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = DeepDuckBlue
                                    )
                                    Text(
                                        text = currentCurrency.formatAmount(entry.amountUsd),
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = PrimaryText
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = entry.description,
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = IceBlue.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("Debit: ${entry.debitAccount.accountName}", fontSize = 10.sp, color = SecondaryText)
                                        Text("Credit: ${entry.creditAccount.accountName}", fontSize = 10.sp, color = SecondaryText)
                                        if (entry.platformCutUsd > 0) {
                                            Text(
                                                "Split: Seller gets ${currentCurrency.formatAmount(entry.sellerCutUsd)} | Platform gets ${currentCurrency.formatAmount(entry.platformCutUsd)} (${(entry.commissionRateApplied * 100).toInt()}%)",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SteelBlue
                                            )
                                        }
                                        Text("Hash: ${entry.immutableHash.take(24)}...", fontSize = 9.sp, color = SecondaryText, fontFamily = InterFontFamily)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // PRODUCT MODERATION
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Catalog Verification & Security Screening",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText
                        )
                        Text(
                            text = "Automated malware indicator check + human review approval queue.",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }

                    items(products) { prod ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = prod.title,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = PrimaryText,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(prod.moderationStatus.badgeColorHex).copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = prod.moderationStatus.label,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(prod.moderationStatus.badgeColorHex),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Creator: ${prod.creatorName} (${prod.creatorCountry}) • Category: ${prod.subcategory}", fontSize = 11.sp, color = SecondaryText)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.updateProductModeration(prod.id, ModerationStatus.APPROVED) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.weight(1f).height(34.dp)
                                    ) {
                                        Text("Approve", fontSize = 11.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.updateProductModeration(prod.id, ModerationStatus.FLAGGED) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningGold),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.weight(1f).height(34.dp)
                                    ) {
                                        Text("Flag", fontSize = 11.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.updateProductModeration(prod.id, ModerationStatus.SUSPENDED) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.weight(1f).height(34.dp)
                                    ) {
                                        Text("Suspend", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // WITHDRAWALS QUEUE (Finance Manager Action)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Pending Seller Withdrawal Requests",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText
                        )
                        Text(
                            text = "Finance verification for African Mobile Money & International wires.",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }

                    items(withdrawalRequests) { req ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = req.sellerName,
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = PrimaryText
                                        )
                                        Text("Ref: ${req.transactionRef}", fontSize = 10.sp, color = SecondaryText)
                                    }
                                    Text(
                                        text = currentCurrency.formatAmount(req.amountUsd),
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = DeepDuckBlue
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Destination: ${req.payoutMethod}", fontSize = 11.sp, color = PrimaryText)
                                Text("Status: ${req.status.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(req.status.badgeColorHex))

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (req.status != WithdrawalStatus.PAID) {
                                        Button(
                                            onClick = { viewModel.updateWithdrawalStatus(req.id, WithdrawalStatus.APPROVED) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SteelBlue),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f).height(34.dp)
                                        ) {
                                            Text("Approve", fontSize = 11.sp)
                                        }

                                        Button(
                                            onClick = { viewModel.updateWithdrawalStatus(req.id, WithdrawalStatus.PAID) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f).height(34.dp)
                                        ) {
                                            Text("Settle / Pay", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // RBAC ROLES SIMULATION
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "RBAC Role Testing & Permissions",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText
                        )
                        Text(
                            text = "Select any of the 9 roles defined in Section 5 to test granular authorization.",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }

                    items(UserRole.values()) { role ->
                        val isSelected = currentUser.role == role
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) IceBlue else PureWhite,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) DeepDuckBlue else BorderColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.switchUserRole(role) }
                                .testTag("select_role_${role.name}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.switchUserRole(role) },
                                    colors = RadioButtonDefaults.colors(selectedColor = DeepDuckBlue)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = role.label,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = when (role) {
                                            UserRole.VISITOR -> "Unauthenticated guest browsing catalog"
                                            UserRole.BUYER -> "Customer purchasing products and downloading licenses"
                                            UserRole.SELLER -> "Creator selling products at 15% standard commission"
                                            UserRole.PROFESSIONAL_SELLER -> "Verified pro creator at 10% commission"
                                            UserRole.PREMIUM_SELLER -> "Premium volume creator at 7% commission"
                                            UserRole.MODERATOR -> "Audit & moderate digital product submissions"
                                            UserRole.SUPPORT_AGENT -> "Assist buyers and handle dispute inquiries"
                                            UserRole.FINANCE_MANAGER -> "Approve seller payouts and verify ledger books"
                                            UserRole.SUPER_ADMIN -> "Full platform controls and configurations"
                                        },
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.sp,
                                        color = SecondaryText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
