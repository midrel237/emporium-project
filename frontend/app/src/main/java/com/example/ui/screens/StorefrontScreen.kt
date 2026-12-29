package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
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
import com.example.data.model.Storefront
import com.example.ui.MarketplaceViewModel
import com.example.ui.components.ProductCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorefrontScreen(
    storefront: Storefront,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products by viewModel.products.collectAsState()
    val currentCurrency by viewModel.currentCurrency.collectAsState()

    val creatorProducts = remember(products, storefront) {
        products.filter { it.creatorId == storefront.sellerId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = storefront.storeName,
                        fontFamily = ManropeFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureWhite,
                    titleContentColor = PrimaryText
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(PaleGreyishAqua)
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Header Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    DeepDuckBlue,
                                    SteelBlue
                                )
                            )
                        )
                )
            }

            // Creator Profile Info Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-30).dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(DeepDuckBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = storefront.storeName.take(1),
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = LightCeladonBlue
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = storefront.storeName,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = PrimaryText
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Verified Creator",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "emporium.io/store/${storefront.slug}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    color = SteelBlue
                                )
                                Text(
                                    text = "${storefront.country} ${storefront.countryFlag} • Member since ${storefront.memberSince}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    color = SecondaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = storefront.biography,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = PrimaryText
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stats Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(IceBlue.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "${storefront.rating} ★", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepDuckBlue)
                                Text(text = "Rating", fontSize = 10.sp, color = SecondaryText)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "${storefront.salesCount}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepDuckBlue)
                                Text(text = "Sales", fontSize = 10.sp, color = SecondaryText)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "${creatorProducts.size}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepDuckBlue)
                                Text(text = "Products", fontSize = 10.sp, color = SecondaryText)
                            }
                        }
                    }
                }
            }

            // Store Announcement Banner
            if (storefront.announcement.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = LightCeladonBlue.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SteelBlue.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-15).dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = DeepDuckBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = storefront.announcement,
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp,
                                color = DeepDuckBlue,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            // Store Products Catalog
            item {
                Text(
                    text = "Catalog (${creatorProducts.size} Products)",
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PrimaryText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            items(creatorProducts) { product ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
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
