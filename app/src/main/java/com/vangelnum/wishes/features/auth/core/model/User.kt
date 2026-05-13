package com.vangelnum.wishes.features.auth.core.model

/**
 * Author summary for a Wish. Fields not exposed by the public wish endpoints
 * (e.g. email, coins) are nullable so deserialization stays robust.
 */
data class User(
    val id: Int = 0,
    val name: String = "",
    val avatarUrl: String? = null,
    val email: String? = null,
    val role: String? = null,
    val coins: Int? = null,
    val isEmailVerified: Boolean? = null
)
