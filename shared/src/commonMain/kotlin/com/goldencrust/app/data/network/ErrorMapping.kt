package com.goldencrust.app.data.network

import co.touchlab.kermit.Logger
import com.goldencrust.app.data.auth.dto.ProblemDetailsDto
import com.goldencrust.app.domain.auth.AuthError
import com.goldencrust.app.domain.auth.AuthException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlin.coroutines.cancellation.CancellationException

private val log = Logger.withTag("HttpError")


internal suspend fun HttpResponse.toAuthException(on401: AuthError): AuthException {
    val problem = try {
        appJson.decodeFromString(ProblemDetailsDto.serializer(), bodyAsText())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
    log.w { "HTTP ${status.value}: ${problem?.title} / ${problem?.detail}" }

    val error = when (status.value) {
        401 -> on401
        403 -> AuthError.EmailNotConfirmed
        423 -> AuthError.AccountLocked
        400, 409, 422 -> AuthError.InvalidInput
        in 500..599 -> AuthError.Server
        else -> AuthError.Unknown
    }
    return AuthException(error)
}