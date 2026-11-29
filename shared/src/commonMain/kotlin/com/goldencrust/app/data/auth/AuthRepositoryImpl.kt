package com.goldencrust.app.data.auth

import co.touchlab.kermit.Logger
import com.goldencrust.app.data.auth.dto.UserInfoDto
import com.goldencrust.app.data.network.invalidateBearerTokens
import com.goldencrust.app.domain.auth.AuthError
import com.goldencrust.app.domain.auth.AuthException
import com.goldencrust.app.domain.auth.AuthRepository
import com.goldencrust.app.domain.auth.AuthUser
import com.goldencrust.app.domain.auth.TokenStorage
import io.ktor.client.HttpClient
import io.ktor.util.date.GMTDate
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

private val log = Logger.withTag("AuthRepo")

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
    private val apiClient: HttpClient,
    private val nowMillis: () -> Long = { GMTDate().timestamp },
) : AuthRepository {

    override suspend fun login(userNameOrEmail: String, password: String): Result<AuthUser> = try {
        val result = authApi.login(userNameOrEmail, password)
        tokenStorage.save(result.tokens)
        apiClient.invalidateBearerTokens()
        log.i { "Login ok: ${result.user.userName}" }
        Result.success(result.user.toDomain())
    } catch (e: CancellationException) {
        throw e
    } catch (e: AuthException) {
        Result.failure(e)
    } catch (e: Exception) {
        log.e(e) { "Login failed unexpectedly" }
        Result.failure(AuthException(AuthError.Unknown, e))
    }

    override suspend fun logout() {
        try {
            val tokens = tokenStorage.load()
            if (tokens != null) {
                try {
                    authApi.logout(tokens.accessToken, tokens.refreshToken)
                } catch (e: AuthException) {
                    log.w { "Server-side logout failed (${e.error}), clearing local session anyway" }
                }
            }
        } finally {
            withContext(NonCancellable) {
                tokenStorage.clear()
                apiClient.invalidateBearerTokens()
            }
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        val tokens = tokenStorage.load() ?: return false
        if (tokens.refreshExpiresAtMillis <= nowMillis()) {
            log.i { "Stored session expired, clearing" }
            tokenStorage.clear()
            apiClient.invalidateBearerTokens()
            return false
        }
        return true
    }

    private fun UserInfoDto.toDomain() = AuthUser(id = id, userName = userName, email = email, roles = roles)
}