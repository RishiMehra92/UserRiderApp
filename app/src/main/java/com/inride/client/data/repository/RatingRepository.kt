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

    companion object {
        private var cachedReasons: ReasonListModel? = null
        private var cachedLocale: String? = null
    }

    suspend fun getRideReason(request: RequestRideReasoneModel): BaseResult<ReasonListModel> {
        val locale = request.locale
        if (cachedReasons != null && cachedLocale == locale) {
            return BaseResult.Success(cachedReasons!!)
        }

        val result = execute { apiServiceNew.getRideReason(request) }
        if (result is BaseResult.Success) {
            cachedReasons = result.data
            cachedLocale = locale
        }
        return result
    }

    suspend fun rateTheDriver(params: Map<String, String>): BaseResult<FeedCommonResponse> {
        return execute { apiServiceNew.rateTheDriver(params) }
    }

    suspend fun updatePolyLine(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.updatePolyLine(params) }
    }
}
