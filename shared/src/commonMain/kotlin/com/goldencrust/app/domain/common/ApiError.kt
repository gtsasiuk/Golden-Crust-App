package com.goldencrust.app.domain.common

sealed interface ApiError {
    data object Unauthorized : ApiError   // 401, коли refresh уже не допоміг
    data object NotFound : ApiError       // 404
    data object Network : ApiError        // немає з'єднання / таймаут
    data object Server : ApiError         // 5xx
    data object Unknown : ApiError
}

class ApiException(
    val error: ApiError,
    cause: Throwable? = null,
) : Exception("Api error: $error", cause)

fun Throwable.toApiError(): ApiError = (this as? ApiException)?.error ?: ApiError.Unknown