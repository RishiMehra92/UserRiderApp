package com.inride.client.data.repository

import com.google.gson.JsonObject
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.isInRide.IsInRideModel
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.OpenStreetApiService
import com.inride.client.data.remote.PolylineApiService
import com.inride.client.core.network.retrofit.Constants
import javax.inject.Inject

/**
 * Repository for StartBidActivity.
 * Wraps API calls for bid operations, driver actions, polyline, and status checks.
 * Old ApiInterface/ApiClient remain UNTOUCHED.
 */
class StartBidRepository @Inject constructor(
    private val apiServiceNew: ApiInterface,
    private val openStreetApiService: OpenStreetApiService,
    private val polylineApiService: PolylineApiService
) : BaseRepository() {

    suspend fun startBid(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.startBid(params) }

    suspend fun declineDriver(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.declineDriver(params) }

    suspend fun acceptDriver(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.acceptDriver(params) }

    suspend fun cancelBid(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.cancelBid(params) }

    suspend fun getUserCurrentStatus(params: Map<String, String>): BaseResult<RideStatusResponse> =
        execute { apiServiceNew.getUserCurrentStatus(params) }

    suspend fun isInRide(params: Map<String, String>): BaseResult<IsInRideModel> =
        execute { apiServiceNew.isInRide(params) }

    suspend fun createPolyLine(
        srcLng: String, srcLat: String,
        destLng: String, destLat: String,
        overview: String, geometries: String,
        steps: String
    ): BaseResult<JsonObject> {
        val baseUrl = Constants.ensureTrailingSlash(
            Constants.POLYLINE_URL.takeIf { it.isNotBlank() }
                ?: Constants.OPEN_STREET_POLYLINE_URL
        )
        val fullUrl = "${baseUrl}${srcLng},${srcLat};${destLng},${destLat}" +
            "?overview=$overview&geometries=$geometries&steps=$steps"
        return execute { polylineApiService.createPolyLineDynamic(fullUrl) }
    }

    suspend fun getDirection(url: String): BaseResult<JsonObject> {
        val resolvedUrl = Constants.resolveBaseUrl(url)
        return execute { openStreetApiService.getGoogleDirection(resolvedUrl) }
    }
}
