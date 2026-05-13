package com.vangelnum.wishes.features.auth.core.model

data class AuthResponse(
    val id: Int,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val role: String,
    val coins: Int,
    val isEmailVerified: Boolean,
    val wishesCreatedCount: Int = 0,
    val dailyLoginBonusStreak: Int = 0
)
