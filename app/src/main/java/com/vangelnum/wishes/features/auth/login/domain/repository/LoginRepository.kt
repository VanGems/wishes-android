package com.vangelnum.wishes.features.auth.login.domain.repository

import com.vangelnum.wishes.features.auth.core.model.AuthResponse
import kotlinx.coroutines.flow.Flow

interface LoginRepository {
    fun login(email: String, password: String): Flow<AuthResponse>
    fun refreshUserData(): Flow<AuthResponse>
    suspend fun logout()
    suspend fun logoutAll()
    suspend fun hasStoredSession(): Boolean
}
