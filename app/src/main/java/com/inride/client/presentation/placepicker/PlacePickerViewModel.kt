package com.inride.client.presentation.placepicker

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.PlacePickerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for PlacePickerActivityNew.
 * Manages geocode + getCurrentCity API states.
 */
@HiltViewModel
class PlacePickerViewModel @Inject constructor(
    private val repository: PlacePickerRepository
) : ViewModel() {

    // ─── Geocode state ─────────────────────────────────────────
    private val _geoCodeState = MutableLiveData<BaseResult<JsonObject>>()
    val geoCodeState: LiveData<BaseResult<JsonObject>> = _geoCodeState

    // ─── Get current city state ────────────────────────────────
    private val _cityState = MutableLiveData<BaseResult<GetCurrenCityModel>>()
    val cityState: LiveData<BaseResult<GetCurrenCityModel>> = _cityState

    fun geoCode(lat: String, lon: String, locale: String) {
        _geoCodeState.value = BaseResult.Loading
        viewModelScope.launch {
            _geoCodeState.value = repository.geoCode("json", lat, lon, locale)
        }
    }

    fun getCurrentCity(params: Map<String, String>) {
        _cityState.value = BaseResult.Loading
        viewModelScope.launch {
            _cityState.value = repository.getCurrentCity(params)
        }
    }
}
