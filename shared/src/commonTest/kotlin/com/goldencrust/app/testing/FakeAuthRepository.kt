package com.goldencrust.app.testing

import com.goldencrust.app.domain.auth.AuthRepository
import com.goldencrust.app.domain.auth.AuthUser
import kotlinx.coroutines.CompletableDeferred

val testUser = AuthUser(id = "1", userName = "eugene", email = "eugene@test.com", roles = listOf("Customer"))

class FakeAuthRepository : AuthRepository {
    var loginResult: Result<AuthUser> = Result.success(testUser)
    var loggedIn: Boolean = false
    var isLoggedInError: Throwable? = null
    var logoutError: Throwable? = null

    var loginGate: CompletableDeferred<Unit>? = null
    var logoutGate: CompletableDeferred<Unit>? = null

    // --- що перевіряють тести ---
    val loginCalls = mutableListOf<Pair<String, String>>()
    var logoutCalls = 0
        private set

    override suspend fun login(userNameOrEmail: String, password: String): Result<AuthUser> {
        loginCalls += userNameOrEmail to password
        loginGate?.await()
        return loginResult
    }

    override suspend fun logout() {
        logoutCalls++
        logoutGate?.await()
        logoutError?.let { throw it }
    }

    override suspend fun isLoggedIn(): Boolean {
        isLoggedInError?.let { throw it }
        return loggedIn
    }
}