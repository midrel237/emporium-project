package com.example.data.remote

/**
 * Holds session tokens in memory by default.
 * For production persistence, back refreshToken storage with Android Keystore / Encrypted storage.
 */
class TokenManager {
    @Volatile
    var accessToken: String? = null
        private set

    @Volatile
    var refreshToken: String? = null
        private set

    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank()

    fun updateTokens(access: String, refresh: String) {
        accessToken = access
        refreshToken = refresh
    }

    fun clear() {
        accessToken = null
        refreshToken = null
    }
}
