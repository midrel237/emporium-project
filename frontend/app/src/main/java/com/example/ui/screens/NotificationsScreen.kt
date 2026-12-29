package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EmporiumNotification
import com.example.data.model.NotificationType
import com.example.ui.MarketplaceViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notifications by viewModel.notifications.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Notifications",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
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
        if (notifications.isEmpty()) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(PaleGreyishAqua)
                    .padding(paddingValues)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No notifications yet",
                    fontFamily = ManropeFontFamily,
                    fontSize = 14.sp,
                    color = SecondaryText
                )
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(PaleGreyishAqua)
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications) { notif ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().testTag("notif_item_${notif.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            val icon = when (notif.type) {
                                NotificationType.ORDER_SUCCESS -> Icons.Default.CheckCircle
                                NotificationType.DIGITAL_DELIVERY_READY -> Icons.Default.CloudDone
                                NotificationType.SELLER_EARNINGS_CREDITED -> Icons.Default.MonetizationOn
                                NotificationType.WITHDRAWAL_UPDATE -> Icons.Default.AccountBalance
                                NotificationType.PRODUCT_MODERATED -> Icons.Default.Verified
                                NotificationType.SECURITY_ALERT -> Icons.Default.Security
                            }
                            val iconTint = when (notif.type) {
                                NotificationType.ORDER_SUCCESS, NotificationType.DIGITAL_DELIVERY_READY, NotificationType.SELLER_EARNINGS_CREDITED -> SuccessGreen
                                NotificationType.WITHDRAWAL_UPDATE -> SteelBlue
                                NotificationType.PRODUCT_MODERATED -> DeepDuckBlue
                                NotificationType.SECURITY_ALERT -> WarningGold
                            }

                            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = notif.title,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = notif.timestamp,
                                        fontFamily = InterFontFamily,
                                        fontSize = 10.sp,
                                        color = SecondaryText
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = notif.message,
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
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
