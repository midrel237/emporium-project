package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.remote.ApiClient
import com.example.ui.MarketplaceViewModel
import com.example.ui.Screen
import com.example.ui.components.EmporiumBottomNav
import com.example.ui.components.EmporiumTopBar
import com.example.ui.screens.*
import com.example.ui.theme.EmporiumTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.initSecureStorage(applicationContext)
        enableEdgeToEdge()
        setContent {
            EmporiumTheme {
                val viewModel: MarketplaceViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val currentUser by viewModel.currentUser.collectAsState()
                val currentCurrency by viewModel.currentCurrency.collectAsState()
                val currentLanguage by viewModel.currentLanguage.collectAsState()
                val cartItems by viewModel.cartItems.collectAsState()
                val notifications by viewModel.notifications.collectAsState()
                val selectedProduct by viewModel.selectedProduct.collectAsState()
                val selectedStorefront by viewModel.selectedStorefront.collectAsState()

                // Hardware / gesture back handling for sub-screens
                BackHandler(enabled = currentScreen != Screen.HOME) {
                    val handled = viewModel.navigateBack()
                    if (!handled) {
                        viewModel.navigateTo(Screen.HOME)
                    }
                }

                Scaffold(
                    topBar = {
                        EmporiumTopBar(
                            currentUser = currentUser,
                            currentCurrency = currentCurrency,
                            currentLanguage = currentLanguage,
                            cartItemCount = cartItems.sumOf { it.quantity },
                            notificationCount = notifications.count { !it.isRead },
                            currentScreen = currentScreen,
                            onNavigate = { viewModel.navigateTo(it) },
                            onCurrencyChange = { viewModel.setCurrency(it) },
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onRoleChange = { viewModel.switchUserRole(it) }
                        )
                    },
                    bottomBar = {
                        EmporiumBottomNav(
                            currentScreen = currentScreen,
                            currentUser = currentUser,
                            onNavigate = { viewModel.navigateTo(it) }
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            Screen.HOME -> HomeScreen(
                                viewModel = viewModel,
                                onNavigate = { viewModel.navigateTo(it) }
                            )

                            Screen.EXPLORE -> ExploreScreen(
                                viewModel = viewModel
                            )

                            Screen.PRODUCT_DETAIL -> {
                                selectedProduct?.let { prod ->
                                    ProductDetailScreen(
                                        product = prod,
                                        viewModel = viewModel,
                                        onBack = { viewModel.navigateBack() }
                                    )
                                } ?: ExploreScreen(viewModel = viewModel)
                            }

                            Screen.STOREFRONT -> {
                                selectedStorefront?.let { store ->
                                    StorefrontScreen(
                                        storefront = store,
                                        viewModel = viewModel,
                                        onBack = { viewModel.navigateBack() }
                                    )
                                } ?: HomeScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTo(it) })
                            }

                            Screen.CART_CHECKOUT -> CartCheckoutScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateBack() },
                                onOrderCompleteNavigateToLibrary = { viewModel.navigateTo(Screen.BUYER_LIBRARY) }
                            )

                            Screen.BUYER_LIBRARY -> BuyerLibraryScreen(
                                viewModel = viewModel
                            )

                            Screen.SELLER_DASHBOARD -> SellerDashboardScreen(
                                viewModel = viewModel,
                                onNavigate = { viewModel.navigateTo(it) }
                            )

                            Screen.ADMIN_PANEL -> AdminPanelScreen(
                                viewModel = viewModel
                            )

                            Screen.NOTIFICATIONS -> NotificationsScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateBack() }
                            )

                            Screen.SETTINGS -> SettingsScreen(
                                viewModel = viewModel,
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
