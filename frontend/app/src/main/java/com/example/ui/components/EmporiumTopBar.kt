package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.model.Currencies
import com.example.data.model.EmporiumCurrency
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.Screen
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmporiumTopBar(
    currentUser: UserProfile,
    currentCurrency: EmporiumCurrency,
    currentLanguage: String,
    cartItemCount: Int,
    notificationCount: Int,
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onRoleChange: (UserRole) -> Unit
) {
    var showCurrencyMenu by remember { mutableStateOf(false) }
    var showRoleMenu by remember { mutableStateOf(false) }

    Surface(
        color = DeepDuckBlue,
        contentColor = PureWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Logo & Name
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onNavigate(Screen.HOME) }
                        .testTag("brand_logo_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(LightCeladonBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "E",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = DeepDuckBlue
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "EMPORIUM",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            letterSpacing = 1.5.sp,
                            color = PureWhite
                        )
                        Text(
                            text = "CREATE. SELL. DISCOVER.",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                            color = LightCeladonBlue
                        )
                    }
                }

                // Action Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Currency Selector Pill
                    Box {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SteelBlue.copy(alpha = 0.4f),
                            modifier = Modifier
                                .clickable { showCurrencyMenu = true }
                                .testTag("currency_selector_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentCurrency.code,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = LightCeladonBlue
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Currency",
                                    tint = LightCeladonBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showCurrencyMenu,
                            onDismissRequest = { showCurrencyMenu = false }
                        ) {
                            Currencies.supported.forEach { curr ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${curr.code} (${curr.symbol})", fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(curr.name, fontSize = 12.sp, color = SecondaryText)
                                        }
                                    },
                                    onClick = {
                                        onCurrencyChange(curr.code)
                                        showCurrencyMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // User Role Switcher Pill
                    Box {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(currentUser.role.badgeColorHex).copy(alpha = 0.35f),
                            modifier = Modifier
                                .clickable { showRoleMenu = true }
                                .testTag("role_switcher_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentUser.role.label,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = LightCeladonBlue
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showRoleMenu,
                            onDismissRequest = { showRoleMenu = false }
                        ) {
                            UserRole.values().forEach { role ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(role.badgeColorHex))
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(role.label, fontSize = 13.sp)
                                        }
                                    },
                                    onClick = {
                                        onRoleChange(role)
                                        showRoleMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Notifications Button
                    IconButton(
                        onClick = { onNavigate(Screen.NOTIFICATIONS) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (notificationCount > 0) {
                                    Badge(containerColor = WarningGold) {
                                        Text("$notificationCount", fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Cart Button
                    IconButton(
                        onClick = { onNavigate(Screen.CART_CHECKOUT) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("cart_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (cartItemCount > 0) {
                                    Badge(containerColor = LightCeladonBlue, contentColor = DeepDuckBlue) {
                                        Text("$cartItemCount", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Shopping Cart",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
