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
import com.example.ui.Screen
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboardScreen(
    viewModel: MarketplaceViewModel,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val currentCurrency by viewModel.currentCurrency.collectAsState()
    val products by viewModel.products.collectAsState()
    val withdrawalRequests by viewModel.withdrawalRequests.collectAsState()

    val sellerProducts = remember(products, currentUser) {
        products.filter { it.creatorId == currentUser.id }
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Overview, 1: Products, 2: Wallet & Withdrawals, 3: Subscriptions
    var showCreateProductDialog by remember { mutableStateOf(false) }
    var showWithdrawalDialog by remember { mutableStateOf(false) }

    // Create Product Form States
    var newTitle by remember { mutableStateOf("") }
    var newShortDesc by remember { mutableStateOf("") }
    var newFullDesc by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf(CategoryData.categories.first()) }
    var newPriceText by remember { mutableStateOf("49.00") }
    var newFileFormat by remember { mutableStateOf("ZIP (Source + Docs)") }
    var newTagsText by remember { mutableStateOf("Kotlin, Compose, Mobile Money") }

    // Withdrawal Form States
    var withdrawAmountText by remember { mutableStateOf("250.00") }
    var withdrawMethod by remember { mutableStateOf("MTN Mobile Money (+237 671 448 920)") }
    var withdrawalFeedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaleGreyishAqua)
            .testTag("seller_dashboard_screen")
    ) {
        // Dashboard Header
        Surface(
            color = DeepDuckBlue,
            contentColor = PureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Seller Hub: ${currentUser.name}",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = LightCeladonBlue
                            ) {
                                Text(
                                    text = currentUser.role.label.uppercase(),
                                    fontFamily = InterFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepDuckBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Commission Rate: 10% (Pro Tier) • Storefront: emporium.io/store/${currentUser.storefrontSlug}",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = LightCeladonBlue.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Sub-Navigation Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = PureWhite,
            contentColor = DeepDuckBlue,
            edgePadding = 12.dp
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Overview & Analytics", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("My Products (${sellerProducts.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Wallet & Payouts", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("Subscriptions & Tier", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            )
        }

        // Content
        when (selectedTab) {
            0 -> {
                // OVERVIEW & METRICS
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Balance Highlights
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Financial Balances",
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Available for Payout", fontSize = 11.sp, color = SecondaryText)
                                        Text(
                                            text = currentCurrency.formatAmount(currentUser.availableBalance),
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = SuccessGreen
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Pending Clearance", fontSize = 11.sp, color = SecondaryText)
                                        Text(
                                            text = currentCurrency.formatAmount(currentUser.pendingBalance),
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = WarningGold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = BorderColor)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total Withdrawn to Date: ${currentCurrency.formatAmount(currentUser.withdrawnBalance)}",
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.sp,
                                        color = SecondaryText
                                    )
                                    Button(
                                        onClick = { showWithdrawalDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("request_payout_button")
                                    ) {
                                        Text("Request Payout", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Key Performance Metrics Grid
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricBox(
                                label = "Total Sales",
                                value = "${currentUser.totalSales}",
                                subtext = "Orders completed",
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Conversion Rate",
                                value = "3.8%",
                                subtext = "+0.4% this month",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Monthly Revenue Visual Chart
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Monthly Revenue Trend (2026)",
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                // Simulated stylized chart bars
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    ChartBar("Jun", 0.45f)
                                    ChartBar("Jul", 0.60f)
                                    ChartBar("Aug", 0.75f)
                                    ChartBar("Sep", 0.50f)
                                    ChartBar("Oct", 0.85f)
                                    ChartBar("Nov", 1.0f, isCurrent = true)
                                }
                            }
                        }
                    }

                    // Quick Actions
                    item {
                        Button(
                            onClick = { showCreateProductDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SteelBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("publish_new_product_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publish New Digital Product", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            1 -> {
                // PRODUCTS MANAGEMENT
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your Published Products",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PrimaryText
                            )
                            Button(
                                onClick = { showCreateProductDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("+ New Product", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    items(sellerProducts) { product ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(3.dp),
                                            color = Color(product.moderationStatus.badgeColorHex).copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = product.moderationStatus.label,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(product.moderationStatus.badgeColorHex),
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(product.subcategory, fontSize = 10.sp, color = SecondaryText)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = product.title,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = PrimaryText,
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${currentCurrency.formatAmount(product.activePriceUsd)} • ${product.salesCount} sold • Rating ${product.rating}★",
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

            2 -> {
                // WALLET & WITHDRAWALS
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
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Payout Wallet Management",
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Supported settlement methods: MTN Mobile Money, Orange Money, Wave, Wire Transfer (SWIFT), and PayPal.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    color = SecondaryText
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { showWithdrawalDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Request Payout ($${currentUser.availableBalance} Available)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Withdrawal Requests History",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText,
                            modifier = Modifier.padding(top = 8.dp)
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
                                    Text(
                                        text = currentCurrency.formatAmount(req.amountUsd),
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = DeepDuckBlue
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(req.status.badgeColorHex).copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = req.status.label,
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = Color(req.status.badgeColorHex),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Destination: ${req.payoutMethod}", fontSize = 11.sp, color = PrimaryText)
                                Text("Ref: ${req.transactionRef} • ${req.requestDate}", fontSize = 10.sp, color = SecondaryText)
                            }
                        }
                    }
                }
            }

            3 -> {
                // SUBSCRIPTIONS & COMMISSION TIERS
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Seller Commission & Growth Tiers",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryText
                        )
                        Text(
                            text = "Keep more of your revenue as your digital product catalog expands.",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }

                    SellerPlanTier.values().forEach { tier ->
                        val isCurrent = (tier == SellerPlanTier.PRO && currentUser.role == UserRole.PROFESSIONAL_SELLER) ||
                            (tier == SellerPlanTier.PREMIUM && currentUser.role == UserRole.PREMIUM_SELLER) ||
                            (tier == SellerPlanTier.FREE && currentUser.role == UserRole.SELLER)

                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = if (isCurrent) IceBlue else PureWhite),
                                border = if (isCurrent) androidx.compose.foundation.BorderStroke(1.5.dp, DeepDuckBlue) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = tier.planName,
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = DeepDuckBlue
                                        )
                                        if (isCurrent) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = SuccessGreen
                                            ) {
                                                Text(
                                                    text = "ACTIVE PLAN",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PureWhite,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${tier.commissionPercent}% Platform Commission",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = SteelBlue
                                    )
                                    Text(
                                        text = if (tier.monthlyPriceUsd == 0.0) "Free Forever" else "$${tier.monthlyPriceUsd} / month",
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.sp,
                                        color = SecondaryText
                                    )
                                    Text(
                                        text = "Publishing Limit: ${tier.productLimit}",
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.sp,
                                        color = PrimaryText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Create Product Dialog
    if (showCreateProductDialog) {
        AlertDialog(
            onDismissRequest = { showCreateProductDialog = false },
            title = {
                Text(
                    text = "Publish New Digital Product",
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    item {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Product Title", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("new_product_title")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newShortDesc,
                            onValueChange = { newShortDesc = it },
                            label = { Text("Short Summary", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newFullDesc,
                            onValueChange = { newFullDesc = it },
                            label = { Text("Full Description", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth().height(80.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newPriceText,
                            onValueChange = { newPriceText = it },
                            label = { Text("Base Price (USD)", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newFileFormat,
                            onValueChange = { newFileFormat = it },
                            label = { Text("File Format (ZIP, BLEND, PDF, etc.)", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = newPriceText.toDoubleOrNull() ?: 29.0
                        if (newTitle.isNotBlank()) {
                            viewModel.publishProduct(
                                title = newTitle,
                                shortDesc = if (newShortDesc.isNotBlank()) newShortDesc else newTitle,
                                fullDesc = if (newFullDesc.isNotBlank()) newFullDesc else newTitle,
                                categoryId = newCategory.id,
                                subcategory = newCategory.subcategories.firstOrNull()?.name ?: "Digital Asset",
                                priceUsd = price,
                                fileFormat = newFileFormat,
                                tags = newTagsText.split(",").map { it.trim() }
                            )
                            showCreateProductDialog = false
                            newTitle = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                    modifier = Modifier.testTag("submit_publish_product")
                ) {
                    Text("Publish Product")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateProductDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Request Withdrawal Dialog
    if (showWithdrawalDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawalDialog = false },
            title = {
                Text("Request Payout / Withdrawal", fontFamily = ManropeFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column {
                    Text(
                        text = "Available Balance: ${currentCurrency.formatAmount(currentUser.availableBalance)}",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = withdrawAmountText,
                        onValueChange = { withdrawAmountText = it },
                        label = { Text("Payout Amount (USD)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = withdrawMethod,
                        onValueChange = { withdrawMethod = it },
                        label = { Text("Destination (e.g. MTN MoMo, Orange Money, SWIFT)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = withdrawAmountText.toDoubleOrNull() ?: 0.0
                        val success = viewModel.requestWithdrawal(amt, withdrawMethod)
                        if (success) {
                            showWithdrawalDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                    modifier = Modifier.testTag("submit_withdrawal_button")
                ) {
                    Text("Submit Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawalDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    subtext: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 11.sp, color = SecondaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontFamily = ManropeFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryText)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtext, fontSize = 10.sp, color = SteelBlue)
        }
    }
}

@Composable
private fun ChartBar(
    month: String,
    fraction: Float,
    isCurrent: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.fillMaxHeight()
    ) {
        Box(
            modifier = Modifier
                .width(22.dp)
                .fillMaxHeight(fraction)
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                .background(if (isCurrent) DeepDuckBlue else SteelBlue.copy(alpha = 0.5f))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = month,
            fontSize = 9.sp,
            fontFamily = InterFontFamily,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
            color = if (isCurrent) DeepDuckBlue else SecondaryText
        )
    }
}
