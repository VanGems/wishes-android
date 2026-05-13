package com.vangelnum.wishes.core.auth

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("/api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): TokenResponse

    @POST("/api/v1/auth/refresh")
    fun refresh(@Body request: RefreshRequest): Call<TokenResponse>

    @POST("/api/v1/auth/logout")
    suspend fun logout(@Body request: RefreshRequest)

    @POST("/api/v1/auth/logout-all")
    suspend fun logoutAll()
}
