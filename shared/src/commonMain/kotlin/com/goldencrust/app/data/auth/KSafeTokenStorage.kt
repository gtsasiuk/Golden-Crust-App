package com.goldencrust.app.data.auth

import com.goldencrust.app.domain.auth.AuthTokens
import com.goldencrust.app.domain.auth.TokenStorage
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.serialization.Serializable

@Serializable
internal data class StoredTokens(
    val accessToken: String = "",
    val refreshToken: String = "",
    val refreshExpiresAtMillis: Long = 0L,
)

class KSafeTokenStorage(private val ksafe: KSafe) : TokenStorage {

    override suspend fun load(): AuthTokens? {
        val stored = ksafe.get(KEY, StoredTokens())
        if (stored.refreshToken.isBlank()) return null
        return AuthTokens(
            accessToken = stored.accessToken,
            refreshToken = stored.refreshToken,
            refreshExpiresAtMillis = stored.refreshExpiresAtMillis,
        )
    }

    override suspend fun save(tokens: AuthTokens) {
        ksafe.put(
            KEY,
            StoredTokens(tokens.accessToken, tokens.refreshToken, tokens.refreshExpiresAtMillis),
        )
    }

    override suspend fun clear() {
        ksafe.delete(KEY)
    }

    private companion object {
        const val KEY = "auth_tokens"
    }
}