package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.data.model.*
import com.example.ui.MarketplaceViewModel
import com.example.ui.Screen
import com.example.ui.components.ProductCard
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: MarketplaceViewModel,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val products by viewModel.products.collectAsState()
    val storefronts by viewModel.storefronts.collectAsState()
    val currentCurrency by viewModel.currentCurrency.collectAsState()
    var searchInput by remember { mutableStateOf("") }

    val trendingProducts = remember(products) { products.filter { it.isTrending || it.isFeatured } }
    val specialOffers = remember(products) { products.filter { it.isSpecialOffer } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PaleGreyishAqua)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // A. HERO SECTION
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                DeepDuckBlue,
                                Color(0xFF0F3239)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    // Tagline Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SteelBlue.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = "🌍 INTERNATIONAL DIGITAL COMMERCE",
                            fontFamily = InterFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = LightCeladonBlue,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Main Heading
                    Text(
                        text = "Everything Digital.\nOne Marketplace.",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Subtitle
                    Text(
                        text = "Discover, buy and sell digital products created by talented creators and engineers around the world.",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = IceBlue.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Search Bar Input
                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = {
                            searchInput = it
                            viewModel.searchQuery.value = it
                        },
                        placeholder = {
                            Text(
                                "Search software, AI agents, 3D BIM, design...",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = SteelBlue
                            )
                        },
                        trailingIcon = {
                            if (searchInput.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchInput = ""
                                    viewModel.searchQuery.value = ""
                                }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedBorderColor = LightCeladonBlue,
                            unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // CTAs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onNavigate(Screen.EXPLORE) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LightCeladonBlue,
                                contentColor = DeepDuckBlue
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("explore_marketplace_cta")
                        ) {
                            Text(
                                text = "EXPLORE CATALOG",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { onNavigate(Screen.SELLER_DASHBOARD) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = PureWhite
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = Brush.linearGradient(listOf(LightCeladonBlue, SteelBlue))
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("start_selling_cta")
                        ) {
                            Text(
                                text = "START SELLING",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // B. TOP CATEGORIES
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, start = 16.dp, end = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Browse Categories",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = PrimaryText
                    )
                    TextButton(onClick = { onNavigate(Screen.EXPLORE) }) {
                        Text(
                            text = "View All (11)",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = SteelBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(CategoryData.categories) { cat ->
                        CategoryChip(
                            category = cat,
                            onClick = { viewModel.selectCategory(cat) }
                        )
                    }
                }
            }
        }

        // C. FEATURED CREATORS & STOREFRONTS
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Featured Creators",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = PrimaryText
                        )
                        Text(
                            text = "Verified storefronts across Africa & worldwide",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = SecondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(storefronts) { store ->
                        StorefrontBannerCard(
                            storefront = store,
                            onClick = { viewModel.openStorefront(store) }
                        )
                    }
                }
            }
        }

        // D. TRENDING DIGITAL PRODUCTS
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔥 Trending Products",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = PrimaryText
                    )
                    Text(
                        text = "${trendingProducts.size} items",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = SecondaryText
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    trendingProducts.forEach { product ->
                        ProductCard(
                            product = product,
                            currency = currentCurrency,
                            onProductClick = { viewModel.openProductDetails(it) },
                            onAddToCart = { viewModel.addToCart(it) }
                        )
                    }
                }
            }
        }

        // E. SPECIAL OFFERS / BEST SELLERS
        if (specialOffers.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, start = 16.dp, end = 16.dp)
                ) {
                    Text(
                        text = "⚡ Special Launch Offers",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = PrimaryText
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        specialOffers.forEach { product ->
                            ProductCard(
                                product = product,
                                currency = currentCurrency,
                                onProductClick = { viewModel.openProductDetails(it) },
                                onAddToCart = { viewModel.addToCart(it) }
                            )
                        }
                    }
                }
            }
        }

        // F. TRUST & SECURITY SECTION
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = IceBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Why Buy on EMPORIUM?",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DeepDuckBlue
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TrustPill(
                        icon = Icons.Default.FlashOn,
                        title = "Instant Digital Delivery",
                        desc = "Signed cryptographic download tokens generated immediately after payment confirmation."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TrustPill(
                        icon = Icons.Default.Security,
                        title = "African Mobile Money & International Cards",
                        desc = "Support for MTN MoMo, Orange Money, Wave, Visa, Mastercard, and PayPal."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TrustPill(
                        icon = Icons.Default.VerifiedUser,
                        title = "Verified Creator Licenses",
                        desc = "Formal, legally binding license certificates generated for every single purchase."
                    )
                }
            }
        }

        // G. FOOTER
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepDuckBlue)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "EMPORIUM",
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 2.sp,
                    color = PureWhite
                )
                Text(
                    text = "CREATE. SELL. DISCOVER.",
                    fontFamily = InterFontFamily,
                    fontSize = 9.sp,
                    color = LightCeladonBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "International Multi-Vendor Digital Products Platform\nConnecting creators from Africa & the world.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = IceBlue.copy(alpha = 0.7f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Terms", fontSize = 11.sp, color = LightCeladonBlue, modifier = Modifier.clickable { onNavigate(Screen.SETTINGS) })
                    Text("Privacy", fontSize = 11.sp, color = LightCeladonBlue, modifier = Modifier.clickable { onNavigate(Screen.SETTINGS) })
                    Text("Refunds", fontSize = 11.sp, color = LightCeladonBlue, modifier = Modifier.clickable { onNavigate(Screen.SETTINGS) })
                    Text("Seller Agreement", fontSize = 11.sp, color = LightCeladonBlue, modifier = Modifier.clickable { onNavigate(Screen.SETTINGS) })
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    category: ProductCategory,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = PureWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
        modifier = Modifier
            .clickable { onClick() }
            .testTag("category_chip_${category.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = category.name,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = PrimaryText
            )
            Text(
                text = "${category.productCount} products",
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                color = SecondaryText
            )
        }
    }
}

@Composable
private fun StorefrontBannerCard(
    storefront: Storefront,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() }
            .testTag("storefront_card_${storefront.slug}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SteelBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = storefront.storeName.take(1),
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = storefront.storeName,
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PrimaryText,
                        maxLines = 1
                    )
                    Text(
                        text = "${storefront.country} ${storefront.countryFlag}",
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        color = SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = storefront.headline,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = SecondaryText,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = LightCeladonBlue.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = storefront.badge,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepDuckBlue,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "Visit Store →",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = SteelBlue
                )
            }
        }
    }
}

@Composable
private fun TrustPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(DeepDuckBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LightCeladonBlue,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = PrimaryText
            )
            Text(
                text = desc,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = SecondaryText
            )
        }
    }
}
