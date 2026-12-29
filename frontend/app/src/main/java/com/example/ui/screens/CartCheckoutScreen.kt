package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.data.model.CartItem
import com.example.data.model.Order
import com.example.data.model.PaymentProvider
import com.example.ui.MarketplaceViewModel
import com.example.ui.Screen
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    onOrderCompleteNavigateToLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val cartItems by viewModel.cartItems.collectAsState()
    val currentCurrency by viewModel.currentCurrency.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val subtotalUsd by viewModel.cartSubtotalUsd.collectAsState()
    val discountUsd by viewModel.cartDiscountUsd.collectAsState()
    val totalUsd by viewModel.cartTotalUsd.collectAsState()

    var couponInput by remember { mutableStateOf("") }
    var couponErrorMessage by remember { mutableStateOf<String?>(null) }
    var selectedPaymentProvider by remember { mutableStateOf(PaymentProvider.MTN_MOMO) }
    var paymentAccountRef by remember { mutableStateOf("+237 671 889 021") }

    var isProcessingPayment by remember { mutableStateOf(false) }
    var completedOrder by remember { mutableStateOf<Order?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Shopping Cart & Checkout",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("cart_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (cartItems.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearCart() }) {
                            Text("Clear", color = ErrorRed, fontSize = 12.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureWhite,
                    titleContentColor = PrimaryText
                )
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    color = PureWhite,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Payable Amount",
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    color = SecondaryText
                                )
                                Text(
                                    text = currentCurrency.formatAmount(totalUsd),
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = DeepDuckBlue
                                )
                            }

                            Button(
                                onClick = {
                                    isProcessingPayment = true
                                    coroutineScope.launch {
                                        delay(1200) // Realistic verification latency
                                        val result = viewModel.processCheckout(selectedPaymentProvider, paymentAccountRef)
                                        isProcessingPayment = false
                                        result.onSuccess { order ->
                                            completedOrder = order
                                        }
                                    }
                                },
                                enabled = !isProcessingPayment,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepDuckBlue,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .height(46.dp)
                                    .testTag("complete_checkout_button")
                            ) {
                                if (isProcessingPayment) {
                                    CircularProgressIndicator(
                                        color = PureWhite,
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Verifying...")
                                } else {
                                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pay & Download", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(PaleGreyishAqua)
                    .padding(paddingValues)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = SteelBlue.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your cart is currently empty",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = PrimaryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Browse our catalog of software, AI models, 3D BIM, and design assets to add products.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = SecondaryText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue)
                    ) {
                        Text("Browse Marketplace")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(PaleGreyishAqua)
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cart Items List
                items(cartItems) { item ->
                    CartItemRow(
                        item = item,
                        currentCurrency = currentCurrency,
                        onQuantityChange = { delta -> viewModel.updateCartQuantity(item.id, delta) },
                        onRemove = { viewModel.removeCartItem(item.id) }
                    )
                }

                // Coupon Code Box
                item {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Promo & Coupon Code",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = {
                                        couponInput = it
                                        couponErrorMessage = null
                                    },
                                    placeholder = { Text("e.g. EMPORIUM20, AFRICA50", fontSize = 11.sp) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("coupon_input")
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        val applied = viewModel.applyCoupon(couponInput)
                                        if (!applied) {
                                            couponErrorMessage = "Invalid code. Try EMPORIUM20 or AFRICA50"
                                        } else {
                                            couponInput = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SteelBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(50.dp).testTag("apply_coupon_button")
                                ) {
                                    Text("Apply", fontSize = 12.sp)
                                }
                            }

                            if (appliedCoupon != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "✓ Coupon '$appliedCoupon' active!",
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    TextButton(onClick = { viewModel.removeCoupon() }) {
                                        Text("Remove", color = ErrorRed, fontSize = 11.sp)
                                    }
                                }
                            }

                            if (couponErrorMessage != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(couponErrorMessage!!, color = ErrorRed, fontSize = 11.sp)
                            }
                        }
                    }
                }

                // Payment Method Selector
                item {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Select Payment Method",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PrimaryText
                            )
                            Text(
                                text = "African Mobile Money & International Cards",
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp,
                                color = SecondaryText
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            PaymentProvider.values().forEach { provider ->
                                val isSelected = selectedPaymentProvider == provider
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) IceBlue else PureWhite,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) DeepDuckBlue else BorderColor
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable {
                                            selectedPaymentProvider = provider
                                            paymentAccountRef = when (provider) {
                                                PaymentProvider.MTN_MOMO -> "+237 671 889 021 (Cameroon MoMo)"
                                                PaymentProvider.ORANGE_MONEY -> "+221 77 123 4567 (Senegal OM)"
                                                PaymentProvider.WAVE -> "+225 07 88 99 00 (Wave CI)"
                                                PaymentProvider.CARD -> "Visa •••• 4242 (3D Secure)"
                                                PaymentProvider.PAYPAL -> "alex.kamga@emporium.io"
                                                PaymentProvider.STRIPE -> "Apple Pay / Google Pay"
                                                PaymentProvider.WALLET -> "Emporium Available Balance"
                                            }
                                        }
                                        .testTag("payment_provider_${provider.name}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedPaymentProvider = provider },
                                            colors = RadioButtonDefaults.colors(selectedColor = DeepDuckBlue)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = provider.title,
                                                    fontFamily = ManropeFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = PrimaryText
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(3.dp),
                                                    color = LightCeladonBlue.copy(alpha = 0.5f)
                                                ) {
                                                    Text(
                                                        text = provider.region,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = DeepDuckBlue,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = provider.subtitle,
                                                fontFamily = InterFontFamily,
                                                fontSize = 10.sp,
                                                color = SecondaryText
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Payment Account Reference / Phone Field
                            OutlinedTextField(
                                value = paymentAccountRef,
                                onValueChange = { paymentAccountRef = it },
                                label = { Text("Account Reference / Mobile Number", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_account_input")
                            )
                        }
                    }
                }

                // Financial Summary Card
                item {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Order Summary",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PrimaryText
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            SummaryRow("Subtotal", currentCurrency.formatAmount(subtotalUsd))
                            if (discountUsd > 0) {
                                SummaryRow("Discount (${appliedCoupon})", "- ${currentCurrency.formatAmount(discountUsd)}", isGreen = true)
                            }
                            SummaryRow("Digital VAT / Taxes", "0.00 (Reverse Charge)")
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = BorderColor)
                            Spacer(modifier = Modifier.height(6.dp))
                            SummaryRow(
                                "Total Due",
                                currentCurrency.formatAmount(totalUsd),
                                isBold = true,
                                isPrimary = true
                            )
                        }
                    }
                }
            }
        }
    }

    // Order Success Dialog
    if (completedOrder != null) {
        val order = completedOrder!!
        AlertDialog(
            onDismissRequest = { /* Require user to click button */ },
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SuccessGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(28.dp))
                }
            },
            title = {
                Text(
                    text = "Payment Verified & Confirmed!",
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PrimaryText
                )
            },
            text = {
                Column {
                    Text(
                        text = "Order ${order.orderNumber} successfully processed through ${order.paymentProvider.title}.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = PrimaryText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Your digital files are immediately available with signed download tokens and official commercial license certificates.",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = IceBlue,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Transaction Ref: ${order.paymentReference}", fontSize = 10.sp, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold)
                            Text("Purchased Items: ${order.items.size}", fontSize = 10.sp, color = SecondaryText)
                            Text("Total Paid: ${currentCurrency.formatAmount(order.totalUsd)}", fontSize = 10.sp, color = DeepDuckBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        completedOrder = null
                        onOrderCompleteNavigateToLibrary()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                    modifier = Modifier.testTag("view_purchases_button")
                ) {
                    Text("Go to My Library & Downloads")
                }
            }
        )
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    currentCurrency: com.example.data.model.EmporiumCurrency,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        modifier = Modifier.fillMaxWidth().testTag("cart_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = LightCeladonBlue.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = item.selectedLicense.title,
                        fontFamily = InterFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepDuckBlue,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.product.title,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PrimaryText,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${currentCurrency.formatAmount(item.unitPriceUsd)} each",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = SecondaryText
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = ErrorRed, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentCurrency.formatAmount(item.totalPriceUsd),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DeepDuckBlue
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    isGreen: Boolean = false,
    isBold: Boolean = false,
    isPrimary: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (isBold) 14.sp else 12.sp,
            color = if (isPrimary) DeepDuckBlue else SecondaryText
        )
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (isBold) 15.sp else 12.sp,
            color = when {
                isGreen -> SuccessGreen
                isPrimary -> DeepDuckBlue
                else -> PrimaryText
            }
        )
    }
}
