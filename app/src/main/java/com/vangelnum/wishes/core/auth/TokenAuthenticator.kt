package com.vangelnum.wishes.core.auth

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApiProvider: Provider<AuthApi>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseAttemptCount(response) >= MAX_RETRIES) return null
        if (isRefreshEndpoint(response.request)) return null

        val refresh = tokenManager.refreshToken ?: return null

        val newTokens = synchronized(this) {
            val current = tokenManager.accessToken
            val requestAccess = response.request.header("Authorization")?.removePrefix("Bearer ")
            if (current != null && requestAccess != null && current != requestAccess) {
                return@synchronized current to tokenManager.refreshToken
            }
            try {
                val refreshResponse = authApiProvider.get().refresh(RefreshRequest(refresh)).execute()
                val body = refreshResponse.body()
                if (refreshResponse.isSuccessful && body != null) {
                    tokenManager.saveTokensBlocking(body.accessToken, body.refreshToken)
                    body.accessToken to body.refreshToken
                } else {
                    runCatching { tokenManager.clearBlocking() }
                    null
                }
            } catch (e: Exception) {
                null
            }
        } ?: return null

        val (newAccess, _) = newTokens
        if (newAccess.isBlank()) return null

        return response.request.newBuilder()
            .header("Authorization", "Bearer $newAccess")
            .build()
    }

    private fun responseAttemptCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private fun isRefreshEndpoint(request: Request): Boolean =
        request.url.encodedPath.endsWith("/api/v1/auth/refresh") ||
            request.url.encodedPath.endsWith("/api/v1/auth/login")

    companion object {
        private const val MAX_RETRIES = 2
    }
}
