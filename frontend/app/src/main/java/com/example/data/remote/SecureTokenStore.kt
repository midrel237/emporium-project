package com.example.data.remote

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface TokenStore {
    fun saveRefreshToken(token: String?)
    fun loadRefreshToken(): String?
    fun clear()
}

class InMemoryTokenStore : TokenStore {
    @Volatile
    private var stored: String? = null

    override fun saveRefreshToken(token: String?) {
        stored = token
    }

    override fun loadRefreshToken(): String? = stored

    override fun clear() {
        stored = null
    }
}

/**
 * Encrypts the refresh token with a hardware/Android Keystore-backed AES-256-GCM key
 * and stores only the ciphertext + IV in MODE_PRIVATE SharedPreferences.
 * Access tokens remain strictly in memory.
 */
class AndroidKeystoreTokenStore(context: Context) : TokenStore {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun saveRefreshToken(token: String?) {
        if (token.isNullOrBlank()) {
            clear()
            return
        }
        val key = getOrCreateKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val ciphertext = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        val ivEncoded = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val ctEncoded = Base64.encodeToString(ciphertext, Base64.NO_WRAP)

        prefs.edit()
            .putString(KEY_IV, ivEncoded)
            .putString(KEY_CIPHERTEXT, ctEncoded)
            .apply()
    }

    override fun loadRefreshToken(): String? {
        val ivEncoded = prefs.getString(KEY_IV, null) ?: return null
        val ctEncoded = prefs.getString(KEY_CIPHERTEXT, null) ?: return null
        return try {
            val iv = Base64.decode(ivEncoded, Base64.NO_WRAP)
            val ciphertext = Base64.decode(ctEncoded, Base64.NO_WRAP)
            val key = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            clear()
            null
        }
    }

    override fun clear() {
        prefs.edit()
            .remove(KEY_IV)
            .remove(KEY_CIPHERTEXT)
            .apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "emporium_refresh_token_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        const val PREFS_NAME = "emporium_secure_session"
        private const val KEY_IV = "rt_iv"
        private const val KEY_CIPHERTEXT = "rt_ct"
    }
}
