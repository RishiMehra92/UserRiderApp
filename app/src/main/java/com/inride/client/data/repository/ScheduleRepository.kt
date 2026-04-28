package com.inride.client.data.repository

import android.content.Context
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.domain.models.FetchAddressModel
import com.inride.client.presentation.schedule.ScheduleNewModel
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.GoogleMapsApiService
import com.inride.client.data.remote.OpenStreetApiService
import com.inride.client.data.remote.PolylineApiService
import com.inride.client.data.remote.response.finddriver.FindADriverResponse
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Repository for Schedule screens (ScheduleSearchPickupPlace + ScheduleConfirmRequest).
 * Old API calls in Java schedule activities remain UNTOUCHED.
 */
class ScheduleRepository @Inject constructor(
    @Suppress("UNUSED_PARAMETER")
    @ApplicationContext private val appContext: Context,
    private val apiServiceNew: ApiInterface,
    private val openStreetApiService: OpenStreetApiService,
    private val googleMapsApiService: GoogleMapsApiService,
    private val polylineApiService: PolylineApiService
) : BaseRepository() {

    // ─────────────────────────────────────────────────────────────
    // Search / Address
    // ─────────────────────────────────────────────────────────────

    suspend fun fetchUserAddress(params: Map<String, String>): BaseResult<FetchAddressModel> =
        execute { apiServiceNew.fetchUserAddressSchedule(params) }

    /**
     * Google Maps autocomplete.
     */
    suspend fun getAutoCompleteApi(
        input: String, location: String, radius: String, language: String, key: String
    ): BaseResult<JsonObject> =
        execute { googleMapsApiService.getAutoCompleteApi(input, location, radius, language, key) }

    /**
     * Google place details (for lat/lng from place_id).
     */
    suspend fun getGooglePlaceDetails(
        placeId: String, key: String
    ): BaseResult<JsonObject> =
        execute { googleMapsApiService.getGooglePlaceApi(placeId, key) }

    /**
     * On-premises search autocomplete (returns JsonArray directly).
     */
    suspend fun searchAutoCompleteOpenPremises(url: String): BaseResult<JsonArray> =
        execute { openStreetApiService.searchAutoCompleteOpenPremises(url) }

    /**
     * Self-server search autocomplete (returns JsonObject with "data" array).
     */
    suspend fun searchAutoComplete(url: String): BaseResult<JsonObject> =
        execute { openStreetApiService.searchAutoComplete(url) }

    // ─────────────────────────────────────────────────────────────
    // Confirm / Find Driver
    // ─────────────────────────────────────────────────────────────

    /**
     * Create polyline between source and destination.
     */
    suspend fun createPolyLine(
        srcLng: String, srcLat: String, destLng: String, destLat: String,
        overview: String, geometries: String, steps: String
    ): BaseResult<JsonObject> {
        val baseUrl = Constants.ensureTrailingSlash(
            Constants.POLYLINE_URL.takeIf { it.isNotBlank() }
                ?: Constants.OPEN_STREET_POLYLINE_URL
        )
        val fullUrl = "${baseUrl}${srcLng},${srcLat};${destLng},${destLat}" +
            "?overview=$overview&geometries=$geometries&steps=$steps"
        return execute { polylineApiService.createPolyLineDynamic(fullUrl) }
    }

    /**
     * Find available drivers & regions for fare calculation.
     */
    suspend fun getFindADriver(params: Map<String, String>): BaseResult<FindADriverResponse> =
        execute { apiServiceNew.getFindADriver(params) }

    /**
     * Schedule a ride.
     */
    suspend fun scheduleRide(params: Map<String, String>): BaseResult<ScheduleNewModel> =
        execute { apiServiceNew.scheduleNewRide(params) }
}
