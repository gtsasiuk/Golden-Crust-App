package com.goldencrust.app.data.network

import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import io.ktor.client.statement.HttpResponse
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException

internal fun HttpResponse.toApiException(): ApiException = ApiException(
    when (status.value) {
        401 -> ApiError.Unauthorized
        404 -> ApiError.NotFound
        in 500..599 -> ApiError.Server
        else -> ApiError.Unknown
    }
)

internal suspend fun <T> apiCall(block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e                                   // не ковтаємо скасування корутини
} catch (e: ApiException) {
    throw e
} catch (e: SerializationException) {
    throw ApiException(ApiError.Unknown, e)   // бекенд віддав не той JSON
} catch (e: Exception) {
    throw ApiException(ApiError.Network, e)   // I/O, таймаут, DNS
}

fun Throwable.toApiError(): ApiError = (this as? ApiException)?.error ?: ApiError.Unknown