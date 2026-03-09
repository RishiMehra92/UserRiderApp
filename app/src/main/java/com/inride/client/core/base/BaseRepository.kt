package com.inride.client.core.base

import com.inride.client.core.network.ApiResult
import com.inride.client.core.network.safeApiCall
import retrofit2.Response

/**
 * Base repository providing common safe API call pattern.
 * All new repositories should extend this class.
 */
abstract class BaseRepository {

    /**
     * Executes a suspend API call safely and maps ApiResult to BaseResult.
     */
    protected suspend fun <T> execute(apiCall: suspend () -> Response<T>): BaseResult<T> {
        return when (val result = safeApiCall(apiCall)) {
            is ApiResult.Success -> BaseResult.Success(result.data)
            is ApiResult.Error -> BaseResult.Error(result.message, result.code)
        }
    }
}
