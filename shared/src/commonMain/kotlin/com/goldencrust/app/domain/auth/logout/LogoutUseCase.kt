package com.goldencrust.app.domain.auth.logout

import com.goldencrust.app.domain.auth.AuthRepository

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}