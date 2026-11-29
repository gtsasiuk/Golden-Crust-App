package com.goldencrust.app.domain.auth.session

import com.goldencrust.app.domain.auth.AuthRepository

class IsLoggedInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): Boolean = repository.isLoggedIn()
}