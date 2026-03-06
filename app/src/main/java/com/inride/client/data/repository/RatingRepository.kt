package com.inride.client.data.repository

import com.google.gson.JsonObject
import com.inride.client.Models.FeedCommonResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.data.remote.ApiServiceNew
import com.inride.client.requestModel.RequestRideReasoneModel
import com.inride.client.responseModel.reasonModel.ReasonListModel
import javax.inject.Inject

/**
 * Repository for RatingScreen — fetches ride reasons, submits rating,
 * and updates polyline after ride completion.
 */
class RatingRepository @Inject constructor(
    private val apiServiceNew: ApiServiceNew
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
