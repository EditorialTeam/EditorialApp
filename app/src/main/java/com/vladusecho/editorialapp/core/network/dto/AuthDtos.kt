package com.vladusecho.editorialapp.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterAccountRequest(
    val username: String,
    val email: String,
    val password: String,
    val displayName: String? = null
)

@Serializable
data class VerifyCodeRequest(
    val email: String,
    val emailCode: String
)

@Serializable
data class ResendRequest(
    val email: String
)

@Serializable
data class SendPasswordVerificationCodeRequest(
    val email: String
)

@Serializable
data class VerifyPasswordRequest(
    val email: String,
    val emailCode: String,
    val password: String
)

@Serializable
data class AccountRegisterResponse(
    val username: String,
    val email: String,
    val createdAt: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val refreshToken: String,
    val accessToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long = 900
)

@Serializable
data class RefreshRequest(
    val refreshToken: String
)

@Serializable
data class RefreshResponse(
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class LogoutRequest(
    val refreshToken: String
)

@Serializable
data class AuthMeResponse(
    val role: String,
    val status: String
)
