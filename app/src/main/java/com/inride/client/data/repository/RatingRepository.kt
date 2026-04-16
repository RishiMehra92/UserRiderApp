package com.inride.client.data.repository

import com.google.gson.JsonObject
import com.inride.client.domain.models.FeedCommonResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.request.RequestRideReasoneModel
import com.inride.client.data.remote.response.reasonModel.ReasonListModel
import javax.inject.Inject

/**
 * Repository for RatingScreen — fetches ride reasons, submits rating,
 * and updates polyline after ride completion.
 */
class RatingRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    suspend fun getRideReason(request: RequestRideReasoneModel): BaseResult<ReasonListModel> {
        return execute { apiServiceNew.getRideReason(request) }
    }

    suspend fun rateTheDriver(params: Map<String, String>): BaseResult<FeedCommonResponse> {
        return execute { apiServiceNew.rateTheDriver(params) }
    }

    suspend fun updatePolyLine(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.updatePolyLine(params) }
    }
}
