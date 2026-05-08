package com.inride.client.core.base

/**
 * Generic sealed class for API state management.
 * All new API calls must return BaseResult<T>.
 */
sealed class BaseResult<out T> {

    object Loading : BaseResult<Nothing>()

    data class Success<out T>(val data: T, val timestamp: Long = System.currentTimeMillis()) : BaseResult<T>()

    data class Error(val message: String, val code: Int? = null) : BaseResult<Nothing>()
}
