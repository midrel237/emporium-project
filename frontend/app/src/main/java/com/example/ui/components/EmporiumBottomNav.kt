package com.example.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.Screen
import com.example.ui.theme.*

@Composable
fun EmporiumBottomNav(
    currentScreen: Screen,
    currentUser: UserProfile,
    onNavigate: (Screen) -> Unit
) {
    val isAdminOrStaff = currentUser.role == UserRole.SUPER_ADMIN ||
        currentUser.role == UserRole.FINANCE_MANAGER ||
        currentUser.role == UserRole.MODERATOR

    NavigationBar(
        containerColor = DeepDuckBlue,
        contentColor = PureWhite,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("emporium_bottom_nav")
    ) {
        // 1. Discover / Home
        NavigationBarItem(
            selected = currentScreen == Screen.HOME,
            onClick = { onNavigate(Screen.HOME) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == Screen.HOME) Icons.Filled.Explore else Icons.Outlined.Explore,
                    contentDescription = "Discover",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = "Discover",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = if (currentScreen == Screen.HOME) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepDuckBlue,
                selectedTextColor = LightCeladonBlue,
                indicatorColor = LightCeladonBlue,
                unselectedIconColor = LightCeladonBlue.copy(alpha = 0.6f),
                unselectedTextColor = LightCeladonBlue.copy(alpha = 0.6f)
            ),
            modifier = Modifier.testTag("nav_item_discover")
        )

        // 2. Browse / Search
        NavigationBarItem(
            selected = currentScreen == Screen.EXPLORE,
            onClick = { onNavigate(Screen.EXPLORE) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == Screen.EXPLORE) Icons.Filled.Search else Icons.Outlined.Search,
                    contentDescription = "Explore",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = "Explore",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = if (currentScreen == Screen.EXPLORE) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepDuckBlue,
                selectedTextColor = LightCeladonBlue,
                indicatorColor = LightCeladonBlue,
                unselectedIconColor = LightCeladonBlue.copy(alpha = 0.6f),
                unselectedTextColor = LightCeladonBlue.copy(alpha = 0.6f)
            ),
            modifier = Modifier.testTag("nav_item_explore")
        )

        // 3. My Library
        NavigationBarItem(
            selected = currentScreen == Screen.BUYER_LIBRARY,
            onClick = { onNavigate(Screen.BUYER_LIBRARY) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == Screen.BUYER_LIBRARY) Icons.Filled.DownloadDone else Icons.Outlined.FileDownload,
                    contentDescription = "My Library",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = "Library",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = if (currentScreen == Screen.BUYER_LIBRARY) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepDuckBlue,
                selectedTextColor = LightCeladonBlue,
                indicatorColor = LightCeladonBlue,
                unselectedIconColor = LightCeladonBlue.copy(alpha = 0.6f),
                unselectedTextColor = LightCeladonBlue.copy(alpha = 0.6f)
            ),
            modifier = Modifier.testTag("nav_item_library")
        )

        // 4. Seller Hub
        NavigationBarItem(
            selected = currentScreen == Screen.SELLER_DASHBOARD,
            onClick = { onNavigate(Screen.SELLER_DASHBOARD) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == Screen.SELLER_DASHBOARD) Icons.Filled.Storefront else Icons.Outlined.Storefront,
                    contentDescription = "Seller Hub",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = "Seller Hub",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = if (currentScreen == Screen.SELLER_DASHBOARD) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepDuckBlue,
                selectedTextColor = LightCeladonBlue,
                indicatorColor = LightCeladonBlue,
                unselectedIconColor = LightCeladonBlue.copy(alpha = 0.6f),
                unselectedTextColor = LightCeladonBlue.copy(alpha = 0.6f)
            ),
            modifier = Modifier.testTag("nav_item_seller")
        )

        // 5. Admin / Operations or Settings
        val adminTabScreen = if (isAdminOrStaff) Screen.ADMIN_PANEL else Screen.SETTINGS
        val adminTabLabel = if (isAdminOrStaff) "Admin" else "Settings"
        val adminTabIcon = if (isAdminOrStaff) Icons.Filled.AdminPanelSettings else Icons.Filled.Settings

        NavigationBarItem(
            selected = currentScreen == Screen.ADMIN_PANEL || currentScreen == Screen.SETTINGS,
            onClick = { onNavigate(adminTabScreen) },
            icon = {
                Icon(
                    imageVector = adminTabIcon,
                    contentDescription = adminTabLabel,
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = adminTabLabel,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = if (currentScreen == Screen.ADMIN_PANEL || currentScreen == Screen.SETTINGS) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepDuckBlue,
                selectedTextColor = LightCeladonBlue,
                indicatorColor = LightCeladonBlue,
                unselectedIconColor = LightCeladonBlue.copy(alpha = 0.6f),
                unselectedTextColor = LightCeladonBlue.copy(alpha = 0.6f)
            ),
            modifier = Modifier.testTag("nav_item_admin_settings")
        )
    }
}
