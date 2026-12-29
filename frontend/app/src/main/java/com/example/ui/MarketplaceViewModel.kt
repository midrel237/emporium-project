package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    EXPLORE,
    PRODUCT_DETAIL,
    STOREFRONT,
    CART_CHECKOUT,
    BUYER_LIBRARY,
    SELLER_DASHBOARD,
    ADMIN_PANEL,
    NOTIFICATIONS,
    SETTINGS
}

enum class ProductSortOption(val label: String) {
    POPULARITY("Most Popular"),
    NEWEST("New Arrivals"),
    RATING("Highest Rated"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

class MarketplaceViewModel(
    private val repository: MarketplaceRepository = MarketplaceRepository()
) : ViewModel() {

    // Navigation Stack
    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val screenStack = mutableListOf<Screen>(Screen.HOME)

    // Selected Product for Details
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    // Selected Storefront
    private val _selectedStorefront = MutableStateFlow<Storefront?>(null)
    val selectedStorefront: StateFlow<Storefront?> = _selectedStorefront.asStateFlow()

    // Active Category Filter
    private val _selectedCategory = MutableStateFlow<ProductCategory?>(null)
    val selectedCategory: StateFlow<ProductCategory?> = _selectedCategory.asStateFlow()

    // Search & Exploration Filters
    val searchQuery = MutableStateFlow("")
    val sortOption = MutableStateFlow(ProductSortOption.POPULARITY)
    val priceFilterMax = MutableStateFlow<Double?>(null)
    val licenseFilter = MutableStateFlow<LicenseType?>(null)

    // Repository Flows
    val currentUser = repository.currentUser
    val currentCurrency = repository.currentCurrency
    val currentLanguage = repository.currentLanguage
    val categories = repository.categories
    val products = repository.products
    val storefronts = repository.storefronts
    val cartItems = repository.cartItems
    val appliedCoupon = repository.appliedCoupon
    val wishlist = repository.wishlist
    val orders = repository.orders
    val digitalDeliveries = repository.digitalDeliveries
    val ledgerEntries = repository.ledgerEntries
    val withdrawalRequests = repository.withdrawalRequests
    val notifications = repository.notifications

    // Backend API State
    val apiConnectionState = repository.apiConnectionState
    val apiStatusMessage = repository.apiStatusMessage
    val isAuthenticated = repository.isAuthenticated
    val apiBaseUrl: String get() = repository.apiBaseUrl

    init {
        syncFromBackend()
    }

    // Filtered Products
    val filteredProducts: StateFlow<List<Product>> = combine(
        products,
        searchQuery,
        _selectedCategory,
        sortOption
    ) { prods, query, cat, sort ->
        prods.filter { prod ->
            val matchesQuery = query.isBlank() ||
                prod.title.contains(query, ignoreCase = true) ||
                prod.shortDescription.contains(query, ignoreCase = true) ||
                prod.tags.any { it.contains(query, ignoreCase = true) } ||
                prod.creatorName.contains(query, ignoreCase = true)

            val matchesCategory = cat == null || prod.categoryId == cat.id

            matchesQuery && matchesCategory && prod.moderationStatus == ModerationStatus.APPROVED
        }.let { list ->
            when (sort) {
                ProductSortOption.POPULARITY -> list.sortedByDescending { it.salesCount }
                ProductSortOption.NEWEST -> list.sortedByDescending { it.isNewArrival }
                ProductSortOption.RATING -> list.sortedByDescending { it.rating }
                ProductSortOption.PRICE_LOW_HIGH -> list.sortedBy { it.activePriceUsd }
                ProductSortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.activePriceUsd }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart calculations
    val cartSubtotalUsd = cartItems.map { items ->
        items.sumOf { it.totalPriceUsd }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartDiscountUsd = combine(cartSubtotalUsd, appliedCoupon) { subtotal, coupon ->
        when (coupon) {
            "EMPORIUM20" -> subtotal * 0.20
            "WELCOME10" -> subtotal * 0.10
            "AFRICA50" -> subtotal * 0.50
            else -> 0.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTotalUsd = combine(cartSubtotalUsd, cartDiscountUsd) { subtotal, discount ->
        (subtotal - discount).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Navigation
    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            screenStack.add(screen)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (screenStack.size > 1) {
            screenStack.removeAt(screenStack.lastIndex)
            _currentScreen.value = screenStack.last()
            return true
        }
        return false
    }

    fun openProductDetails(product: Product) {
        _selectedProduct.value = product
        navigateTo(Screen.PRODUCT_DETAIL)
    }

    fun openStorefront(storefront: Storefront) {
        _selectedStorefront.value = storefront
        navigateTo(Screen.STOREFRONT)
    }

    fun selectCategory(category: ProductCategory?) {
        _selectedCategory.value = category
        navigateTo(Screen.EXPLORE)
    }

    // Cart Actions
    fun addToCart(product: Product, licenseType: LicenseType = LicenseType.PERSONAL) {
        repository.addToCart(product, licenseType)
    }

    fun buyNow(product: Product, licenseType: LicenseType = LicenseType.PERSONAL) {
        repository.addToCart(product, licenseType)
        navigateTo(Screen.CART_CHECKOUT)
    }

    fun updateCartQuantity(itemId: String, delta: Int) {
        repository.updateCartQuantity(itemId, delta)
    }

    fun removeCartItem(itemId: String) {
        repository.removeCartItem(itemId)
    }

    fun clearCart() {
        repository.clearCart()
    }

    fun applyCoupon(code: String): Boolean {
        return repository.applyCoupon(code)
    }

    fun removeCoupon() {
        repository.removeCoupon()
    }

    fun processCheckout(paymentProvider: PaymentProvider, accountRef: String): Result<Order> {
        return repository.processCheckout(paymentProvider, accountRef)
    }

    fun toggleWishlist(productId: String) {
        repository.toggleWishlist(productId)
    }

    fun setCurrency(code: String) {
        repository.setCurrency(code)
    }

    fun setLanguage(lang: String) {
        repository.setLanguage(lang)
    }

    fun switchUserRole(role: UserRole) {
        repository.switchUserRole(role)
    }

    fun publishProduct(
        title: String,
        shortDesc: String,
        fullDesc: String,
        categoryId: String,
        subcategory: String,
        priceUsd: Double,
        fileFormat: String,
        tags: List<String>
    ): Product {
        return repository.publishProduct(
            title = title,
            shortDescription = shortDesc,
            fullDescription = fullDesc,
            categoryId = categoryId,
            subcategory = subcategory,
            priceUsd = priceUsd,
            fileFormat = fileFormat,
            tags = tags
        )
    }

    fun requestWithdrawal(amountUsd: Double, method: String): Boolean {
        return repository.requestWithdrawal(amountUsd, method)
    }

    fun updateWithdrawalStatus(withdrawalId: String, newStatus: WithdrawalStatus) {
        repository.updateWithdrawalStatus(withdrawalId, newStatus)
    }

    fun updateProductModeration(productId: String, status: ModerationStatus) {
        repository.updateProductModeration(productId, status)
    }

    fun addProductReview(productId: String, rating: Int, comment: String) {
        repository.addProductReview(productId, rating, comment)
    }

    // Backend API Actions
    fun syncFromBackend() {
        viewModelScope.launch {
            repository.syncFromBackend()
        }
    }

    fun loginToBackend(email: String, password: String, onResult: (Result<UserProfile>) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.login(email, password)
            onResult(result)
        }
    }

    fun registerOnBackend(
        email: String,
        password: String,
        fullName: String,
        accountType: String = "BUYER",
        onResult: (Result<UserProfile>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.register(email, password, fullName, accountType)
            onResult(result)
        }
    }

    fun logoutFromBackend() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}
