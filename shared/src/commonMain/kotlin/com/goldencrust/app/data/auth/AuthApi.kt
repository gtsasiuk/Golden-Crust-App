package com.goldencrust.app.data.auth

import co.touchlab.kermit.Logger
import com.goldencrust.app.data.auth.dto.AuthResponseDto
import com.goldencrust.app.data.auth.dto.LoginRequestDto
import com.goldencrust.app.data.auth.dto.UserInfoDto
import com.goldencrust.app.data.network.toAuthException
import com.goldencrust.app.domain.auth.AuthError
import com.goldencrust.app.domain.auth.AuthException
import com.goldencrust.app.domain.auth.AuthTokens
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.Cookie
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.http.parseServerSetCookieHeader
import io.ktor.http.renderCookieHeader
import io.ktor.util.date.GMTDate
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException

private val log = Logger.withTag("AuthApi")

data class AuthApiResult(
    val tokens: AuthTokens,
    val user: UserInfoDto,
)

class AuthApi(private val client: HttpClient) {
    suspend fun login(userNameOrEmail: String, password: String): AuthApiResult = authCall {
        val response = client.post("/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequestDto(userNameOrEmail, password))
        }
        if (!response.status.isSuccess()) {
            throw response.toAuthException(on401 = AuthError.InvalidCredentials)
        }
        response.toApiResult()
    }

    suspend fun refresh(refreshToken: String): AuthApiResult = authCall {
        val response = client.post("/api/auth/refresh-token") {
            header(HttpHeaders.Cookie, renderCookieHeader(Cookie(REFRESH_COOKIE, refreshToken)))
        }
        if (!response.status.isSuccess()) {
            throw response.toAuthException(on401 = AuthError.SessionExpired)
        }
        response.toApiResult()
    }

    suspend fun logout(accessToken: String, refreshToken: String) = authCall {
        val response = client.post("/api/auth/logout") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
            header(HttpHeaders.Cookie, renderCookieHeader(Cookie(REFRESH_COOKIE, refreshToken)))
        }
        if (!response.status.isSuccess()) {
            throw response.toAuthException(on401 = AuthError.SessionExpired)
        }
    }

    private suspend fun HttpResponse.toApiResult(): AuthApiResult {
        val body = body<AuthResponseDto>()

        val cookie = headers.getAll(HttpHeaders.SetCookie).orEmpty()
            .map { parseServerSetCookieHeader(it) }
            .firstOrNull { it.name == REFRESH_COOKIE }
            ?: run {
                log.e { "Set-Cookie '$REFRESH_COOKIE' missing in response" }
                throw AuthException(AuthError.Unknown)
            }

        val expiresAt = cookie.expires?.timestamp ?: (GMTDate().timestamp + DEFAULT_REFRESH_TTL_MS)

        return AuthApiResult(
            tokens = AuthTokens(
                accessToken = body.accessToken,
                refreshToken = cookie.value,
                refreshExpiresAtMillis = expiresAt,
            ),
            user = body.user,
        )
    }

    private suspend fun <T> authCall(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: AuthException) {
        throw e
    } catch (e: SerializationException) {
        log.e(e) { "Unexpected response shape" }
        throw AuthException(AuthError.Unknown, e)
    } catch (e: Exception) {
        log.w(e) { "Network failure" }
        throw AuthException(AuthError.Network, e)
    }

    private companion object {
        const val REFRESH_COOKIE = "refreshToken"
        const val DEFAULT_REFRESH_TTL_MS = 7L * 24 * 60 * 60 * 1000
    }
}