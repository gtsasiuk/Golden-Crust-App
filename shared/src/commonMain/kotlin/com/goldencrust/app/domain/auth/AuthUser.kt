package com.goldencrust.app.domain.auth

data class AuthUser(
    val id: String,
    val userName: String,
    val email: String,
    val roles: List<String>,
)