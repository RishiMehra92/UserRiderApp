package com.inride.client.data.repository

import com.inride.client.domain.models.PromocodeResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

/**
 * Repository for promo code API calls.
 * Mirrors old EnterPromocodeActivity network logic.
 */
class EnterPromocodeRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /** Applies a promo code via /enter_code */
    suspend fun enterCode(params: Map<String, String>): BaseResult<PromocodeResponse> {
        return execute { apiServiceNew.enterCode(params) }
    }
}
