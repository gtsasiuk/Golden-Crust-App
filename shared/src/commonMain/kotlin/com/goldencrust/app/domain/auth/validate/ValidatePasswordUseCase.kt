package com.goldencrust.app.domain.auth.validate

enum class PasswordError { Empty }

class ValidatePasswordUseCase {
    operator fun invoke(password: String): PasswordError? =
        if (password.isEmpty()) PasswordError.Empty else null
}