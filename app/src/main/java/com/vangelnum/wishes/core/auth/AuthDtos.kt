package com.vangelnum.wishes.core.auth

import com.vangelnum.wishes.features.auth.core.model.AuthResponse

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long,
    val user: AuthResponse
)
