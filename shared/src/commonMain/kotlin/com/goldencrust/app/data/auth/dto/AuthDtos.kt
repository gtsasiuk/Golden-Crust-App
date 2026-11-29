package com.goldencrust.app.data.auth.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val userNameOrEmail: String,
    val password: String,
)

@Serializable
data class UserInfoDto(
    val id: String,
    val userName: String,
    val email: String,
    val roles: List<String> = emptyList(),
)

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val expiresAtUtc: String? = null,
    val user: UserInfoDto,
)

@Serializable
data class ProblemDetailsDto(
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
)