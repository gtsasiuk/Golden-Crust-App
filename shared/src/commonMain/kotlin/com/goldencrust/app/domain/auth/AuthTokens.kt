package com.goldencrust.app.domain.auth

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val refreshExpiresAtMillis: Long,
)