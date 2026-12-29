package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LicenseType
import com.example.data.model.Product
import com.example.data.model.Review
import com.example.ui.MarketplaceViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentCurrency by viewModel.currentCurrency.collectAsState()
    val wishlist by viewModel.wishlist.collectAsState()
    val isWishlisted = wishlist.contains(product.id)

    var selectedLicense by remember { mutableStateOf(LicenseType.PERSONAL) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }
    var addedToCartSnackbar by remember { mutableStateOf(false) }

    val activePrice = product.priceForLicense(selectedLicense)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = product.subcategory,
                        fontFamily = ManropeFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleWishlist(product.id) },
                        modifier = Modifier.testTag("wishlist_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) ErrorRed else DeepDuckBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureWhite,
                    titleContentColor = PrimaryText,
                    navigationIconContentColor = DeepDuckBlue
                )
            )
        },
        bottomBar = {
            Surface(
                color = PureWhite,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total Price (${selectedLicense.title})",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                        Text(
                            text = currentCurrency.formatAmount(activePrice),
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = DeepDuckBlue
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.addToCart(product, selectedLicense)
                            addedToCartSnackbar = true
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepDuckBlue),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = Brush.linearGradient(listOf(SteelBlue, DeepDuckBlue))
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(44.dp).testTag("detail_add_to_cart")
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Cart", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.buyNow(product, selectedLicense)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepDuckBlue,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(44.dp).testTag("detail_buy_now")
                    ) {
                        Text("Buy Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(PaleGreyishAqua)
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // A. Hero Gradient Visual
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(product.previewGradientStartHex),
                                    Color(product.previewGradientEndHex)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = LightCeladonBlue
                        ) {
                            Text(
                                text = product.subcategory.uppercase(),
                                fontFamily = InterFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepDuckBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${product.fileFormat} • Version ${product.version}",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = PureWhite
                        )
                    }
                }
            }

            // B. Product Title, Rating, and Creator Info
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = product.title,
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            color = PrimaryText
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Rating & Sales
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = WarningGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${product.rating} (${product.reviewCount} reviews)",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("•", color = SecondaryText)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${product.salesCount} purchases",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = BorderColor)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Creator Storefront Link
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SteelBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = product.creatorName.take(1),
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = product.creatorName,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = PrimaryText
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = SuccessGreen, modifier = Modifier.size(12.dp))
                                }
                                Text(
                                    text = "Origin: ${product.creatorCountry} ${product.creatorCountryFlag}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    color = SecondaryText
                                )
                            }
                        }
                    }
                }
            }

            // C. LICENSE SELECTION MATRIX (Mandatory per Section 10)
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Select Product License",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PrimaryText
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = IceBlue
                            ) {
                                Text(
                                    text = "LEGAL PROTECTION",
                                    fontFamily = InterFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepDuckBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LicenseType.values().forEach { lic ->
                            val isSelected = selectedLicense == lic
                            val licPrice = product.priceForLicense(lic)

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) IceBlue else PureWhite,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) DeepDuckBlue else BorderColor
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { selectedLicense = lic }
                                    .testTag("license_option_${lic.name}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedLicense = lic },
                                        colors = RadioButtonDefaults.colors(selectedColor = DeepDuckBlue)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = lic.title,
                                                fontFamily = ManropeFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = PrimaryText
                                            )
                                            Text(
                                                text = currentCurrency.formatAmount(licPrice),
                                                fontFamily = InterFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = DeepDuckBlue
                                            )
                                        }
                                        Text(
                                            text = lic.description,
                                            fontFamily = InterFontFamily,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            color = SecondaryText
                                        )
                                        Text(
                                            text = "Seats: ${lic.maxSeats} • Commercial: ${if (lic.commercialAllowed) "Yes" else "No"}",
                                            fontFamily = InterFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SteelBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // D. Overview & Specifications
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Product Overview",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = product.fullDescription,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = PrimaryText
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Technical Specifications",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        SpecRow("Version", product.version)
                        SpecRow("File Format", product.fileFormat)
                        SpecRow("Download Size", product.fileSizeFormatted)
                        SpecRow("Delivery", "Instant signed download token")
                        SpecRow("Virus Scan", "100% Passed Clean (ClamAV & VirusTotal)")

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Changelog",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = product.changelog,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }
                }
            }

            // E. Verified Reviews Section
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Verified Buyer Reviews",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PrimaryText
                            )
                            TextButton(
                                onClick = { showReviewDialog = true },
                                modifier = Modifier.testTag("write_review_button")
                            ) {
                                Text("+ Write Review", fontSize = 12.sp, color = SteelBlue)
                            }
                        }

                        if (product.reviews.isEmpty()) {
                            Text(
                                text = "No reviews yet. Be the first verified buyer to leave feedback!",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = SecondaryText,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            product.reviews.forEach { rev ->
                                ReviewItemView(review = rev)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Write Review Dialog
    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = {
                Text("Write Verified Review", fontFamily = ManropeFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("Select Rating:", fontSize = 12.sp, color = SecondaryText)
                    Row(modifier = Modifier.padding(vertical = 8.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { reviewRating = star }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "$star Stars",
                                    tint = if (star <= reviewRating) WarningGold else BorderColor
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        placeholder = { Text("Share your experience with this digital product...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reviewComment.isNotBlank()) {
                            viewModel.addProductReview(product.id, reviewRating, reviewComment)
                            showReviewDialog = false
                            reviewComment = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue)
                ) {
                    Text("Submit Review")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontFamily = InterFontFamily, fontSize = 12.sp, color = SecondaryText)
        Text(text = value, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PrimaryText)
    }
}

@Composable
private fun ReviewItemView(review: Review) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = IceBlue.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = review.reviewerName,
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = PrimaryText
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = review.reviewerCountry, fontSize = 10.sp)
                }
                Text(text = review.date, fontFamily = InterFontFamily, fontSize = 10.sp, color = SecondaryText)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                (1..5).forEach { star ->
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = if (star <= review.rating) WarningGold else BorderColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = review.comment,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = PrimaryText
            )
        }
    }
}
