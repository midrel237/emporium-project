package com.example.data.remote

import android.content.Context
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(
    val baseUrl: String = BuildConfig.API_BASE_URL,
    val tokenManager: TokenManager = TokenManager()
) {
    private val normalizedBaseUrl: String =
        if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // BASIC avoids leaking credentials or bearer tokens in logs.
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val authClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    private val refreshService: EmporiumApiService by lazy {
        Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(authClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(EmporiumApiService::class.java)
    }

    private val refreshLock = Any()

    private val authHeaderInterceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicAuthRoute = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")

        val token = tokenManager.accessToken
        val request = if (!token.isNullOrBlank() && !isPublicAuthRoute) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        chain.proceed(request)
    }

    private val tokenAuthenticator = Authenticator { _: Route?, response: Response ->
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return@Authenticator null
        }

        if (responseCount(response) >= 2) {
            return@Authenticator null
        }

        synchronized(refreshLock) {
            val currentAccess = tokenManager.accessToken
            val requestAuth = response.request.header("Authorization")

            // If another thread already refreshed the token, retry immediately with it.
            if (!currentAccess.isNullOrBlank() && requestAuth != "Bearer $currentAccess") {
                return@Authenticator response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccess")
                    .build()
            }

            val currentRefresh = tokenManager.refreshToken ?: return@Authenticator null
            return@Authenticator try {
                val refreshed = runBlocking {
                    refreshService.refresh(RefreshRequest(refreshToken = currentRefresh))
                }
                tokenManager.updateTokens(refreshed.accessToken, refreshed.refreshToken)
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${refreshed.accessToken}")
                    .build()
            } catch (_: Exception) {
                tokenManager.clear()
                null
            }
        }
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(authHeaderInterceptor)
        .addInterceptor(loggingInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    val service: EmporiumApiService by lazy {
        Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(EmporiumApiService::class.java)
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    companion object {
        val defaultTokenManager: TokenManager = TokenManager()

        fun initSecureStorage(context: Context) {
            defaultTokenManager.attachStore(AndroidKeystoreTokenStore(context))
        }
    }
}
