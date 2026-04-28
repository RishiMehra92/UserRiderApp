package com.inride.client.data.repository

import android.content.Context
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.fetchaddress.FetchAddress
import com.inride.client.domain.models.hometab.HomeTabListModel
import com.inride.client.domain.models.isInRide.IsInRideModel
import com.inride.client.domain.models.regionfare.RegionFareModel
import com.inride.client.domain.models.settingModel.SettingResponse
import com.inride.client.presentation.schedule.ScheduleNewModel
import com.inride.client.data.remote.response.driverLook.DriverLookUpModel
import com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.GoogleMapsApiService
import com.inride.client.data.remote.OpenStreetApiService
import com.inride.client.data.remote.PolylineApiService
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Repository for HomeActivity — combines all four API services.
 * Old API calls in HomeActivity remain UNTOUCHED.
 */
class HomeRepository @Inject constructor(
    @Suppress("UNUSED_PARAMETER")
    @ApplicationContext private val appContext: Context,
    private val apiServiceNew: ApiInterface,
    private val openStreetApiService: OpenStreetApiService,
    private val googleMapsApiService: GoogleMapsApiService,
    private val polylineApiService: PolylineApiService
) : BaseRepository() {

    // ─────────────────────────────────────────────────────────────
    // Main API (ApiServiceNew — dynamic base URL)
    // ─────────────────────────────────────────────────────────────

    suspend fun fetchUserAddress(params: Map<String, String>): BaseResult<FetchAddress> =
        execute { apiServiceNew.fetchUserAddress(params) }

    suspend fun callHomeTabList(params: Map<String, String>): BaseResult<HomeTabListModel> =
        execute { apiServiceNew.callHomeTabList(params) }

    suspend fun getSetting(params: Map<String, String>): BaseResult<SettingResponse> =
        execute { apiServiceNew.getSetting(params) }

    suspend fun scheduleNewRide(params: Map<String, String>): BaseResult<ScheduleNewModel> =
        execute { apiServiceNew.scheduleNewRide(params) }

    suspend fun getRegionFare(params: Map<String, String>): BaseResult<RegionFareModel> =
        execute { apiServiceNew.getRegionFare(params) }

    suspend fun getDriverLookUp(params: Map<String, String>): BaseResult<DriverLookUpModel> =
        execute { apiServiceNew.getDriverLookUp(params) }

    suspend fun isInRide(params: Map<String, String>): BaseResult<IsInRideModel> =
        execute { apiServiceNew.isInRide(params) }

    suspend fun getUserCurrentStatus(params: Map<String, String>): BaseResult<RideStatusResponse> =
        execute { apiServiceNew.getUserCurrentStatus(params) }

    suspend fun enterPromoCodeHome(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.enterPromoCodeHome(params) }

    suspend fun startBid(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.startBid(params) }

    suspend fun fetchWalletBalance(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.fetchWalletBalance(params) }

    suspend fun getCurrentCity(params: Map<String, String>): BaseResult<GetCurrenCityModel> =
        execute { apiServiceNew.getCurrentCity(params) }

    // ─────────────────────────────────────────────────────────────
    // OpenStreetMap Nominatim (OpenStreetApiService)
    // ─────────────────────────────────────────────────────────────

    suspend fun geoCodeOpenStreet(
        format: String, lat: String, lon: String, locale: String
    ): BaseResult<JsonObject> =
        execute { openStreetApiService.geoCodeNew(format, lat, lon, locale) }

    /**
     * Dynamic-URL geocode / direction / polyline call.
     * @Url bypasses the OpenStreet base URL.
     */
    suspend fun getGoogleDirection(url: String): BaseResult<JsonObject> =
        execute { openStreetApiService.getGoogleDirection(url) }

    /**
     * Self-server search autocomplete (returns JsonObject with "data" array).
     */
    suspend fun searchAutoComplete(url: String): BaseResult<JsonObject> =
        execute { openStreetApiService.searchAutoComplete(url) }

    /**
     * On-premises search autocomplete (returns JsonArray directly).
     */
    suspend fun searchAutoCompleteOpenPremises(url: String): BaseResult<JsonArray> =
        execute { openStreetApiService.searchAutoCompleteOpenPremises(url) }

    // ─────────────────────────────────────────────────────────────
    // Google Maps Platform (GoogleMapsApiService)
    // ─────────────────────────────────────────────────────────────

    suspend fun getAutoCompleteApi(
        input: String, location: String, radius: String, language: String, key: String
    ): BaseResult<JsonObject> =
        execute { googleMapsApiService.getAutoCompleteApi(input, location, radius, language, key) }

    suspend fun geoCodeGoogle(latlng: String, key: String): BaseResult<JsonObject> =
        execute { googleMapsApiService.geoCodeApi(latlng, key) }

    // ─────────────────────────────────────────────────────────────
    // OpenStreetMap Polyline / Routing (PolylineApiService)
    // ─────────────────────────────────────────────────────────────

    suspend fun createPolyLine(
        srcLng: String, srcLat: String, destLng: String, destLat: String,
        overview: String, geometries: String, steps: String
    ): BaseResult<JsonObject> {
        // Build full URL from dynamic POLYLINE_URL so the path is correct
        val baseUrl = Constants.ensureTrailingSlash(
            Constants.POLYLINE_URL.takeIf { it.isNotBlank() }
                ?: Constants.OPEN_STREET_POLYLINE_URL
        )
        val fullUrl = "${baseUrl}${srcLng},${srcLat};${destLng},${destLat}" +
            "?overview=$overview&geometries=$geometries&steps=$steps"
        return execute {
            polylineApiService.createPolyLineDynamic(fullUrl)
        }
    }
}
