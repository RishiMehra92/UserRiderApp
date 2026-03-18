package com.inride.client.presentation.placepicker

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.domain.models.RequestRideModel
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.PlacePickerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for ConfirmPickupPickerActivityNew.
 * Manages geocode + requestARide API states.
 */
@HiltViewModel
class ConfirmPickupViewModel @Inject constructor(
    private val repository: PlacePickerRepository
) : ViewModel() {

    // ─── Geocode state ─────────────────────────────────────────
    private val _geoCodeState = MutableLiveData<BaseResult<JsonObject>>()
    val geoCodeState: LiveData<BaseResult<JsonObject>> = _geoCodeState

    // ─── Request ride state ────────────────────────────────────
    private val _rideState = MutableLiveData<BaseResult<RequestRideModel>>()
    val rideState: LiveData<BaseResult<RequestRideModel>> = _rideState

    fun geoCode(lat: String, lon: String, locale: String) {
        _geoCodeState.value = BaseResult.Loading
        viewModelScope.launch {
            _geoCodeState.value = repository.geoCode("json", lat, lon, locale)
        }
    }

    fun requestARide(params: Map<String, String>) {
        _rideState.value = BaseResult.Loading
        viewModelScope.launch {
            _rideState.value = repository.requestARide(params)
        }
    }
}
