package com.vangelnum.wishes.features.auth.login.data.repository

import com.vangelnum.wishes.core.auth.AuthApi
import com.vangelnum.wishes.core.auth.LoginRequest
import com.vangelnum.wishes.core.auth.RefreshRequest
import com.vangelnum.wishes.core.auth.TokenManager
import com.vangelnum.wishes.features.auth.core.model.AuthResponse
import com.vangelnum.wishes.features.auth.login.data.api.LoginApi
import com.vangelnum.wishes.features.auth.login.domain.repository.LoginRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class LoginRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val loginApi: LoginApi,
    private val tokenManager: TokenManager
) : LoginRepository {

    override fun login(email: String, password: String): Flow<AuthResponse> = flow {
        val response = authApi.login(LoginRequest(email = email.trim(), password = password.trim()))
        tokenManager.saveTokens(response.accessToken, response.refreshToken)
        emit(response.user)
    }

    override fun refreshUserData(): Flow<AuthResponse> = flow {
        val user = loginApi.getUserInfo()
        emit(user)
    }

    override suspend fun logout() {
        val refresh = tokenManager.refreshToken
        if (refresh != null) {
            runCatching { authApi.logout(RefreshRequest(refresh)) }
        }
        tokenManager.clear()
    }

    override suspend fun logoutAll() {
        runCatching { authApi.logoutAll() }
        tokenManager.clear()
    }

    override suspend fun hasStoredSession(): Boolean = tokenManager.hasRefreshToken()
}
