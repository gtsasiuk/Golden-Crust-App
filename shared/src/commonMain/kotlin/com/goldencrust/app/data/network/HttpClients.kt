package com.goldencrust.app.data.network

import co.touchlab.kermit.Logger
import com.goldencrust.app.config.ApiConfig
import com.goldencrust.app.data.auth.AuthApi
import com.goldencrust.app.domain.auth.AuthError
import com.goldencrust.app.domain.auth.AuthException
import com.goldencrust.app.domain.auth.SessionEvents
import com.goldencrust.app.domain.auth.TokenStorage
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.qualifier.named

val AUTH_CLIENT = named("auth_http_client")
val API_CLIENT = named("api_http_client")

internal val appJson = Json { ignoreUnknownKeys = true }

private val httpLog = Logger.withTag("Http")

private fun HttpClientConfig<*>.installCommon() {
    install(ContentNegotiation) { json(appJson) }

    install(HttpTimeout) {
        requestTimeoutMillis = 15_000
        connectTimeoutMillis = 10_000
        socketTimeoutMillis = 15_000
    }

    install(Logging) {
        logger = object : io.ktor.client.plugins.logging.Logger {
            override fun log(message: String) {
                httpLog.d { message }
            }
        }
        level = LogLevel.INFO
        sanitizeHeader { header ->
            header.equals(HttpHeaders.Authorization, ignoreCase = true) ||
                    header.equals(HttpHeaders.Cookie, ignoreCase = true) ||
                    header.equals(HttpHeaders.SetCookie, ignoreCase = true)
        }
    }

    defaultRequest { url(ApiConfig.baseUrl) }
}

fun createAuthHttpClient(): HttpClient = HttpClient {
    installCommon()
}

fun createApiHttpClient(
    storage: TokenStorage,
    authApi: AuthApi,
    sessionEvents: SessionEvents,
): HttpClient = HttpClient {
    installCommon()

    install(Auth) {
        bearer {
            loadTokens {
                storage.load()?.let { BearerTokens(it.accessToken, it.refreshToken) }
            }

            refreshTokens {
                val stored = storage.load() ?: return@refreshTokens null

                val old = oldTokens
                if (old != null && stored.refreshToken != old.refreshToken) {
                    return@refreshTokens BearerTokens(stored.accessToken, stored.refreshToken)
                }

                try {
                    val fresh = authApi.refresh(stored.refreshToken).tokens
                    storage.save(fresh)
                    BearerTokens(fresh.accessToken, fresh.refreshToken)
                } catch (e: AuthException) {
                    if (e.error == AuthError.SessionExpired) {
                        storage.clear()
                        sessionEvents.notifyExpired()
                        null
                    } else {
                        throw e
                    }
                }
            }

            sendWithoutRequest { true }
        }
    }
}

fun HttpClient.invalidateBearerTokens() {
    authProvider<BearerAuthProvider>()?.clearToken()
}