package com.goldencrust.app.domain.auth

sealed interface AuthError {
    data object InvalidCredentials : AuthError   // 401 на login
    data object EmailNotConfirmed : AuthError    // 403
    data object AccountLocked : AuthError        // 423 (lockout на 15 хв)
    data object InvalidInput : AuthError         // 400 / 409
    data object SessionExpired : AuthError       // 401 на refresh
    data object Network : AuthError              // немає з'єднання / таймаут
    data object Server : AuthError               // 5xx (в т.ч. gateway 502/503)
    data object Unknown : AuthError
}

class AuthException(
    val error: AuthError,
    cause: Throwable? = null,
) : Exception("Auth error: $error", cause)

fun Throwable.toAuthError(): AuthError = (this as? AuthException)?.error ?: AuthError.Unknown