package com.goldencrust.app.domain.auth

interface AuthRepository {
    suspend fun login(userNameOrEmail: String, password: String): Result<AuthUser>

    suspend fun logout()

    suspend fun isLoggedIn(): Boolean
}