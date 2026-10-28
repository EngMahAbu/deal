package com.korashigroup.deal.core.data.session

import kotlinx.serialization.Serializable

// Mirror the Swagger schemas `Aqar.Application.Identity.*` (doc 05, "Auth").

@Serializable
data class LoginRequestDto(val phone: String, val password: String)

@Serializable
data class RefreshRequestDto(val refreshToken: String)

@Serializable
data class AuthResponseDto(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAt: String? = null,
    val user: UserDto? = null,
    val isNewUser: Boolean = false
)

@Serializable
data class UserDto(
    val id: String = "",
    val fullName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val role: Int = 0,
    val isPhoneVerified: Boolean = false,
    val avatarUrl: String? = null,
    val createdAt: String? = null
)

@Serializable
data class RegisterStartRequestDto(val fullName: String, val phone: String, val password: String)

@Serializable
data class RegisterRequestDto(
    val fullName: String,
    val phone: String,
    val password: String,
    val code: String
)
