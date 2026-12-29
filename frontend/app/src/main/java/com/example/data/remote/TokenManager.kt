package com.example.data.remote

/**
 * Keeps accessToken strictly in memory and persists refreshToken via a pluggable [TokenStore]
 * (defaults to in-memory; attach [AndroidKeystoreTokenStore] at app startup for encrypted storage).
 */
class TokenManager(
    @Volatile
    private var store: TokenStore = InMemoryTokenStore()
) {
    @Volatile
    var accessToken: String? = null
        private set

    @Volatile
    var refreshToken: String? = null
        private set

    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank() || !refreshToken.isNullOrBlank()

    fun attachStore(tokenStore: TokenStore) {
        store = tokenStore
        if (refreshToken.isNullOrBlank()) {
            refreshToken = store.loadRefreshToken()
        }
    }

    fun updateTokens(access: String, refresh: String) {
        accessToken = access
        refreshToken = refresh
        store.saveRefreshToken(refresh)
    }

    fun clear() {
        accessToken = null
        refreshToken = null
        store.clear()
    }
}
