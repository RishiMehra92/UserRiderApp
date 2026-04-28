package com.inride.client.data.repository

import android.content.Context
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.presentation.changelocation.EstimateFairModel
import com.inride.client.presentation.changelocation.LocChangeModel
import com.inride.client.domain.models.fetchaddress.FetchAddress
import com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.GoogleMapsApiService
import com.inride.client.data.remote.OpenStreetApiService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Repository for ChangeLocation screens — handles location updates,
 * fare estimation, geocoding, and search autocomplete.
 * Old API calls remain UNTOUCHED.
 */
class ChangeLocationRepository @Inject constructor(
    @Suppress("UNUSED_PARAMETER")
    @ApplicationContext private val appContext: Context,
    private val apiServiceNew: ApiInterface,
    private val googleMapsApiService: GoogleMapsApiService,
    private val openStreetApiService: OpenStreetApiService
) : BaseRepository() {

    // ─────────────────────────────────────────────────────────────
    // Main API (ApiInterface)
    // ─────────────────────────────────────────────────────────────

    suspend fun updateLocation(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.updateLocation(params) }

    suspend fun fareEstimateWithNewDrop(params: Map<String, String>): BaseResult<EstimateFairModel> =
        execute { apiServiceNew.fareEstimateWithNewDrop(params) }

    suspend fun addDropLocation(params: Map<String, String>): BaseResult<LocChangeModel> =
        execute { apiServiceNew.addDropLocation(params) }

    suspend fun addSavedLocation(params: Map<String, String>): BaseResult<JsonObject> =
        execute { apiServiceNew.addSavedLocation(params) }

    suspend fun fetchUserAddress(params: Map<String, String>): BaseResult<FetchAddress> =
        execute { apiServiceNew.fetchUserAddress(params) }

    suspend fun getCurrentCity(params: Map<String, String>): BaseResult<GetCurrenCityModel> =
        execute { apiServiceNew.getCurrentCity(params) }

    // ─────────────────────────────────────────────────────────────
    // Google Maps Platform (GoogleMapsApiService)
    // ─────────────────────────────────────────────────────────────

    suspend fun getAutoCompleteApi(
        input: String, location: String, radius: String, language: String, key: String
    ): BaseResult<JsonObject> =
        execute { googleMapsApiService.getAutoCompleteApi(input, location, radius, language, key) }

    suspend fun geoCodeGoogle(latlng: String, key: String): BaseResult<JsonObject> =
        execute { googleMapsApiService.geoCodeApi(latlng, key) }

    suspend fun getGooglePlaceApi(placeId: String, key: String): BaseResult<JsonObject> =
        execute { googleMapsApiService.getGooglePlaceApi(placeId, key) }

    // ─────────────────────────────────────────────────────────────
    // OpenStreetMap Nominatim (OpenStreetApiService)
    // ─────────────────────────────────────────────────────────────

    suspend fun geoCodeOpenStreet(
        format: String, lat: String, lon: String, locale: String
    ): BaseResult<JsonObject> =
        execute { openStreetApiService.geoCodeNew(format, lat, lon, locale) }

    suspend fun getGoogleDirection(url: String): BaseResult<JsonObject> =
        execute { openStreetApiService.getGoogleDirection(url) }

    suspend fun searchAutoComplete(url: String): BaseResult<JsonObject> =
        execute { openStreetApiService.searchAutoComplete(url) }

    suspend fun searchAutoCompleteOpenPremises(url: String): BaseResult<JsonArray> =
        execute { openStreetApiService.searchAutoCompleteOpenPremises(url) }
}
