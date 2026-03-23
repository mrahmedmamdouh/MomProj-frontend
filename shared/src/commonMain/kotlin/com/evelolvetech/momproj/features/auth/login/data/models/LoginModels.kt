package com.evelolvetech.momproj.features.auth.login.data.models

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val refreshToken: String,
    val userId: String,
    val userType: String,
    val expiresIn: Long,
    val refreshExpiresIn: Long
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val refreshToken: String,
    val userId: String,
    val userType: String,
    val expiresIn: Long,
    val refreshExpiresIn: Long
)
