package com.inride.client.presentation.schedule

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.domain.models.FetchAddressModel
import com.inride.client.presentation.schedule.ScheduleNewModel
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.ScheduleRepository
import com.inride.client.data.remote.response.finddriver.FindADriverResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Schedule flow screens.
 * Covers ScheduleSearchPickupPlaceActivityNew and ScheduleConfirmRequestActivityNew.
 * Old Java schedule activities remain UNTOUCHED.
 */
@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val repository: ScheduleRepository
) : BaseViewModel() {

    // ─────────────────────────────────────────────────────────────
    // Search / Address
    // ─────────────────────────────────────────────────────────────

    private val _fetchAddressState = MutableLiveData<BaseResult<FetchAddressModel>>()
    val fetchAddressState: LiveData<BaseResult<FetchAddressModel>> = _fetchAddressState

    private val _autoCompleteState = MutableLiveData<BaseResult<JsonObject>>()
    val autoCompleteState: LiveData<BaseResult<JsonObject>> = _autoCompleteState

    private val _openPremisesSearchState = MutableLiveData<BaseResult<JsonArray>>()
    val openPremisesSearchState: LiveData<BaseResult<JsonArray>> = _openPremisesSearchState

    private val _selfServerSearchState = MutableLiveData<BaseResult<JsonObject>>()
    val selfServerSearchState: LiveData<BaseResult<JsonObject>> = _selfServerSearchState

    private val _placeDetailsState = MutableLiveData<BaseResult<JsonObject>>()
    val placeDetailsState: LiveData<BaseResult<JsonObject>> = _placeDetailsState

    // ─────────────────────────────────────────────────────────────
    // Confirm / Find Driver
    // ─────────────────────────────────────────────────────────────

    private val _polylineState = MutableLiveData<BaseResult<JsonObject>>()
    val polylineState: LiveData<BaseResult<JsonObject>> = _polylineState

    private val _findDriverState = MutableLiveData<BaseResult<FindADriverResponse>>()
    val findDriverState: LiveData<BaseResult<FindADriverResponse>> = _findDriverState

    private val _scheduleRideState = MutableLiveData<BaseResult<ScheduleNewModel>>()
    val scheduleRideState: LiveData<BaseResult<ScheduleNewModel>> = _scheduleRideState

    // ─────────────────────────────────────────────────────────────
    // Search / Address API calls
    // ─────────────────────────────────────────────────────────────

    fun fetchUserAddress(params: Map<String, String>) {
        _fetchAddressState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _fetchAddressState.value = repository.fetchUserAddress(params)
        }
    }

    fun getAutoComplete(
        input: String, location: String, radius: String, language: String, key: String
    ) {
        viewModelScope.launch(exceptionHandler) {
            _autoCompleteState.value = repository.getAutoCompleteApi(input, location, radius, language, key)
        }
    }

    fun searchOpenPremises(url: String) {
        viewModelScope.launch(exceptionHandler) {
            _openPremisesSearchState.value = repository.searchAutoCompleteOpenPremises(url)
        }
    }

    fun searchSelfServer(url: String) {
        viewModelScope.launch(exceptionHandler) {
            _selfServerSearchState.value = repository.searchAutoComplete(url)
        }
    }

    fun getGooglePlaceDetails(placeId: String, key: String) {
        viewModelScope.launch(exceptionHandler) {
            _placeDetailsState.value = repository.getGooglePlaceDetails(placeId, key)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Confirm / Find Driver API calls
    // ─────────────────────────────────────────────────────────────

    fun createPolyLine(
        srcLng: String, srcLat: String, destLng: String, destLat: String
    ) {
        _polylineState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _polylineState.value = repository.createPolyLine(
                srcLng, srcLat, destLng, destLat,
                "false", "polyline", "true"
            )
        }
    }

    fun getFindADriver(params: Map<String, String>) {
        _findDriverState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _findDriverState.value = repository.getFindADriver(params)
        }
    }

    fun scheduleRide(params: Map<String, String>) {
        _scheduleRideState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _scheduleRideState.value = repository.scheduleRide(params)
        }
    }
}
