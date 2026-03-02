package com.inride.client.presentation.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.activity.placepicker.CurrentModel.GetCurrenCityModel
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for map/location operations — geocoding, directions,
 * polylines, and current city detection.
 */
@HiltViewModel
class MapLocationViewModel @Inject constructor(
    private val repository: HomeRepository
) : BaseViewModel() {

    // ── Google Geocode ──
    private val _geoCodeGoogleState = MutableLiveData<BaseResult<JsonObject>>()
    val geoCodeGoogleState: LiveData<BaseResult<JsonObject>> = _geoCodeGoogleState

    fun geoCodeGoogle(latlng: String, key: String) {
        _geoCodeGoogleState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _geoCodeGoogleState.value = repository.geoCodeGoogle(latlng, key)
        }
    }

    // ── OpenStreet Geocode ──
    private val _geoCodeOpenStreetState = MutableLiveData<BaseResult<JsonObject>>()
    val geoCodeOpenStreetState: LiveData<BaseResult<JsonObject>> = _geoCodeOpenStreetState

    fun geoCodeOpenStreet(format: String, lat: String, lon: String, locale: String) {
        _geoCodeOpenStreetState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _geoCodeOpenStreetState.value = repository.geoCodeOpenStreet(format, lat, lon, locale)
        }
    }

    // ── Google Directions ──
    private val _directionState = MutableLiveData<BaseResult<JsonObject>>()
    val directionState: LiveData<BaseResult<JsonObject>> = _directionState

    fun getGoogleDirection(url: String) {
        _directionState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _directionState.value = repository.getGoogleDirection(url)
        }
    }

    // ── Polyline (OpenStreetMap Routing) ──
    private val _polylineState = MutableLiveData<BaseResult<JsonObject>>()
    val polylineState: LiveData<BaseResult<JsonObject>> = _polylineState

    fun createPolyLine(
        srcLng: String, srcLat: String,
        destLng: String, destLat: String,
        overview: String, geometries: String, steps: String
    ) {
        _polylineState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _polylineState.value = repository.createPolyLine(
                srcLng, srcLat, destLng, destLat, overview, geometries, steps
            )
        }
    }

    // ── Current City ──
    private val _currentCityState = MutableLiveData<BaseResult<GetCurrenCityModel>>()
    val currentCityState: LiveData<BaseResult<GetCurrenCityModel>> = _currentCityState

    fun getCurrentCity(params: Map<String, String>) {
        _currentCityState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _currentCityState.value = repository.getCurrentCity(params)
        }
    }
}
