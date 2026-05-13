package com.vangelnum.wishes.core.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.ErrorResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.HttpException
import timber.log.Timber
import javax.inject.Inject

class ErrorParser @Inject constructor(
    private val gson: Gson,
    @ApplicationContext private val context: Context
) {
    fun parseError(e: Exception): String {
        if (e is HttpException) {
            when (e.code()) {
                401 -> return context.getString(R.string.error_unauthorized)
                429 -> return context.getString(R.string.error_too_many_requests)
                502, 503 -> return context.getString(R.string.error_service_unavailable)
            }
            val errorBody = e.response()?.errorBody()?.string()
            if (errorBody.isNullOrBlank()) return e.message()
            return try {
                val problem = gson.fromJson(errorBody, ProblemDetails::class.java)
                problem.detail ?: problem.title ?: legacy(errorBody, e)
            } catch (jsonException: JsonSyntaxException) {
                Timber.w(jsonException, "Failed to parse error body")
                legacy(errorBody, e)
            } catch (jsonException: Exception) {
                Timber.w(jsonException, "Unexpected error while parsing error body")
                e.message()
            }
        }
        return e.localizedMessage ?: context.getString(R.string.error_unknown)
    }

    private fun legacy(errorBody: String, e: HttpException): String =
        try {
            val errorResponse = gson.fromJson(errorBody, ErrorResponse::class.java)
            errorResponse.message ?: e.message()
        } catch (jsonException: Exception) {
            Timber.w(jsonException, "Failed to parse legacy error body")
            e.message()
        }
}

private data class ProblemDetails(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val instance: String? = null
)
