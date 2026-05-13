package com.vangelnum.wishes.core.di

import com.vangelnum.wishes.core.auth.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header("Authorization") != null || isUnauthenticatedEndpoint(request.url.encodedPath)) {
            return chain.proceed(request)
        }
        val token = tokenManager.accessToken ?: return chain.proceed(request)
        val authorized = request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authorized)
    }

    private fun isUnauthenticatedEndpoint(path: String): Boolean =
        path.endsWith("/api/v1/auth/login") ||
            path.endsWith("/api/v1/auth/refresh") ||
            path.endsWith("/api/v1/user/register") ||
            path.endsWith("/api/v1/user/verify-email") ||
            path.endsWith("/api/v1/user/resend-verification-code")
}
