package com.inride.client.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * Safely executes a suspend Retrofit call and wraps result in ApiResult.
 * Handles HTTP errors and exceptions without crashing.
 */
suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): ApiResult<T> {
    return withContext(Dispatchers.IO) {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Empty response body", response.code())
                }
            } else {
                ApiResult.Error(
                    message = response.message().ifEmpty { "HTTP error ${response.code()}" },
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(
                message = e.localizedMessage ?: "Unknown network error"
            )
        }
    }
}
