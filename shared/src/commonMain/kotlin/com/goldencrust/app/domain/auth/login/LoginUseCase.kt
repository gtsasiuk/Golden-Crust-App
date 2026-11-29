package com.goldencrust.app.domain.auth.login

import com.goldencrust.app.domain.auth.AuthRepository
import com.goldencrust.app.domain.auth.AuthUser

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(userNameOrEmail: String, password: String): Result<AuthUser> =
        repository.login(userNameOrEmail.trim(), password)
}