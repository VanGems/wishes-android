package com.vangelnum.wishes.core.di

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

@Singleton
class RetryInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!shouldRetry(request.method)) {
            return chain.proceed(request)
        }
        var lastError: IOException? = null
        var response: Response? = null
        for (attempt in 0 until MAX_ATTEMPTS) {
            response?.close()
            try {
                response = chain.proceed(request)
                if (response.code !in RETRYABLE_STATUS) {
                    return response
                }
            } catch (e: IOException) {
                lastError = e
            }
            if (attempt < MAX_ATTEMPTS - 1) {
                Thread.sleep(backoffMs(attempt))
            }
        }
        return response ?: throw (lastError ?: IOException("Network error"))
    }

    private fun shouldRetry(method: String): Boolean = method.equals("GET", ignoreCase = true)

    private fun backoffMs(attempt: Int): Long {
        val base = 250.0 * 2.0.pow(attempt)
        val jitter = (Math.random() * 250.0).toLong()
        return base.toLong() + jitter
    }

    companion object {
        private const val MAX_ATTEMPTS = 3
        private val RETRYABLE_STATUS = setOf(502, 503, 504)
    }
}
