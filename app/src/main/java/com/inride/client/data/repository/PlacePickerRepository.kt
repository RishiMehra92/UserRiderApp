package com.inride.client.data.repository

import com.google.gson.JsonObject
import com.inride.client.domain.models.RequestRideModel
import com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.OpenStreetApiService
import javax.inject.Inject

/**
 * Repository for place-picker related API calls.
 * Combines OpenStreetMap geocoding + main-API city validation + ride request.
 * Old PlacePickerActivity / ConfirmPickupPickerActivity remain UNTOUCHED.
 */
class PlacePickerRepository @Inject constructor(
    private val apiServiceNew: ApiInterface,
    private val openStreetApiService: OpenStreetApiService
) : BaseRepository() {

    /** Reverse geocode via OpenStreetMap Nominatim /reverse */
    suspend fun geoCode(
        format: String,
        lat: String,
        lon: String,
        locale: String
    ): BaseResult<JsonObject> {
        return execute { openStreetApiService.geoCodeNew(format, lat, lon, locale) }
    }

    /** Validate city/region via /get_current_city */
    suspend fun getCurrentCity(params: Map<String, String>): BaseResult<GetCurrenCityModel> {
        return execute { apiServiceNew.getCurrentCity(params) }
    }

    /** Request a ride via /request_ride */
    suspend fun requestARide(params: Map<String, String>): BaseResult<RequestRideModel> {
        return execute { apiServiceNew.requestARide(params) }
    }
}
