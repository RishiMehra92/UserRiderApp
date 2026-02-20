package com.inride.client.core.network

/**
 * Generic wrapper for raw API responses.
 * Used by SafeApiCall to encapsulate network results.
 */
sealed class ApiResult<out T> {

    data class Success<out T>(val data: T) : ApiResult<T>()

    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}
