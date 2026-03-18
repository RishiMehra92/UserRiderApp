package com.inride.client.presentation.changelocation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.presentation.changelocation.EstimateFairModel
import com.inride.client.presentation.changelocation.LocChangeModel
import com.inride.client.domain.models.fetchaddress.FetchAddress
import com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.ChangeLocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Shared ViewModel for all ChangeLocation screens:
 * - ChangeDropLocationActivityNew
 * - EditLocationSearchPickupPlaceActivityNew
 * - PickupDropAddSelectActivityNew
 *
 * Old activities remain UNTOUCHED.
 */
@HiltViewModel
class ChangeLocationViewModel @Inject constructor(
    private val repository: ChangeLocationRepository
) : ViewModel() {

    // ─────────────────── Update Location ───────────────────
    private val _updateLocationState = MutableLiveData<BaseResult<JsonObject>>()
    val updateLocationState: LiveData<BaseResult<JsonObject>> = _updateLocationState

    fun updateLocation(params: Map<String, String>) {
        _updateLocationState.value = BaseResult.Loading
        viewModelScope.launch {
            _updateLocationState.value = repository.updateLocation(params)
        }
    }

    // ─────────────────── Fare Estimate ───────────────────
    private val _fareEstimateState = MutableLiveData<BaseResult<EstimateFairModel>>()
    val fareEstimateState: LiveData<BaseResult<EstimateFairModel>> = _fareEstimateState

    fun fareEstimateWithNewDrop(params: Map<String, String>) {
        _fareEstimateState.value = BaseResult.Loading
        viewModelScope.launch {
            _fareEstimateState.value = repository.fareEstimateWithNewDrop(params)
        }
    }

    // ─────────────────── Add Drop Location ───────────────────
    private val _addDropLocationState = MutableLiveData<BaseResult<LocChangeModel>>()
    val addDropLocationState: LiveData<BaseResult<LocChangeModel>> = _addDropLocationState

    fun addDropLocation(params: Map<String, String>) {
        _addDropLocationState.value = BaseResult.Loading
        viewModelScope.launch {
            _addDropLocationState.value = repository.addDropLocation(params)
        }
    }

    // ─────────────────── Fetch User Address ───────────────────
    private val _fetchAddressState = MutableLiveData<BaseResult<FetchAddress>>()
    val fetchAddressState: LiveData<BaseResult<FetchAddress>> = _fetchAddressState

    fun fetchUserAddress(params: Map<String, String>) {
        _fetchAddressState.value = BaseResult.Loading
        viewModelScope.launch {
            _fetchAddressState.value = repository.fetchUserAddress(params)
        }
    }

    // ─────────────────── Get Current City ───────────────────
    private val _currentCityState = MutableLiveData<BaseResult<GetCurrenCityModel>>()
    val currentCityState: LiveData<BaseResult<GetCurrenCityModel>> = _currentCityState

    fun getCurrentCity(params: Map<String, String>) {
        _currentCityState.value = BaseResult.Loading
        viewModelScope.launch {
            _currentCityState.value = repository.getCurrentCity(params)
        }
    }

    // ─────────────────── Add Saved Location ───────────────────
    private val _addSavedLocationState = MutableLiveData<BaseResult<JsonObject>>()
    val addSavedLocationState: LiveData<BaseResult<JsonObject>> = _addSavedLocationState

    fun addSavedLocation(params: Map<String, String>) {
        _addSavedLocationState.value = BaseResult.Loading
        viewModelScope.launch {
            _addSavedLocationState.value = repository.addSavedLocation(params)
        }
    }

    // ─────────────────── Google Autocomplete ───────────────────
    private val _autoCompleteState = MutableLiveData<BaseResult<JsonObject>>()
    val autoCompleteState: LiveData<BaseResult<JsonObject>> = _autoCompleteState

    fun getAutoCompleteApi(
        input: String, location: String, radius: String, language: String, key: String
    ) {
        viewModelScope.launch {
            _autoCompleteState.value = repository.getAutoCompleteApi(input, location, radius, language, key)
        }
    }

    // ─────────────────── Google Place Details ───────────────────
    private val _placeDetailsState = MutableLiveData<BaseResult<JsonObject>>()
    val placeDetailsState: LiveData<BaseResult<JsonObject>> = _placeDetailsState

    fun getGooglePlaceApi(placeId: String, key: String) {
        viewModelScope.launch {
            _placeDetailsState.value = repository.getGooglePlaceApi(placeId, key)
        }
    }

    // ─────────────────── Google Geocode ───────────────────
    private val _geoCodeGoogleState = MutableLiveData<BaseResult<JsonObject>>()
    val geoCodeGoogleState: LiveData<BaseResult<JsonObject>> = _geoCodeGoogleState

    fun geoCodeGoogle(latlng: String, key: String) {
        viewModelScope.launch {
            _geoCodeGoogleState.value = repository.geoCodeGoogle(latlng, key)
        }
    }

    // ─────────────────── OpenStreet Geocode ───────────────────
    private val _geoCodeOpenStreetState = MutableLiveData<BaseResult<JsonObject>>()
    val geoCodeOpenStreetState: LiveData<BaseResult<JsonObject>> = _geoCodeOpenStreetState

    fun geoCodeOpenStreet(format: String, lat: String, lon: String, locale: String) {
        viewModelScope.launch {
            _geoCodeOpenStreetState.value = repository.geoCodeOpenStreet(format, lat, lon, locale)
        }
    }

    // ─────────────────── Self-Server Direction/Geocode ───────────────────
    private val _selfServerGeoCodeState = MutableLiveData<BaseResult<JsonObject>>()
    val selfServerGeoCodeState: LiveData<BaseResult<JsonObject>> = _selfServerGeoCodeState

    fun getSelfServerGeoCode(url: String) {
        viewModelScope.launch {
            _selfServerGeoCodeState.value = repository.getGoogleDirection(url)
        }
    }

    // ─────────────────── Search Autocomplete (Self-Server) ───────────────────
    private val _searchSelfServerState = MutableLiveData<BaseResult<JsonObject>>()
    val searchSelfServerState: LiveData<BaseResult<JsonObject>> = _searchSelfServerState

    fun searchAutoComplete(url: String) {
        viewModelScope.launch {
            _searchSelfServerState.value = repository.searchAutoComplete(url)
        }
    }

    // ─────────────────── Search Autocomplete (OnPremises) ───────────────────
    private val _searchOnPremisesState = MutableLiveData<BaseResult<JsonArray>>()
    val searchOnPremisesState: LiveData<BaseResult<JsonArray>> = _searchOnPremisesState

    fun searchAutoCompleteOpenPremises(url: String) {
        viewModelScope.launch {
            _searchOnPremisesState.value = repository.searchAutoCompleteOpenPremises(url)
        }
    }
}
