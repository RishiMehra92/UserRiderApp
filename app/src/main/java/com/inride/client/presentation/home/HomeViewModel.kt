package com.inride.client.presentation.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.Models.RideResponse.RideStatusResponse
import com.inride.client.Models.fetchaddress.FetchAddress
import com.inride.client.Models.hometab.HomeTabListModel
import com.inride.client.Models.isInRide.IsInRideModel
import com.inride.client.Models.regionfare.RegionFareModel
import com.inride.client.Models.settingModel.SettingResponse
import com.inride.client.NewSchedule.ScheduleNewModel
import com.inride.client.responseModel.driverLook.DriverLookUpModel
import com.inride.client.activity.placepicker.CurrentModel.GetCurrenCityModel
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for HomeActivityNew.
 * Single ViewModel holding LiveData for every API call group in the Home screen.
 * Old HomeActivity remains UNTOUCHED.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository
) : ViewModel() {

    // ─────────────────── Fetch Address ───────────────────
    private val _fetchAddressState = MutableLiveData<BaseResult<FetchAddress>>()
    val fetchAddressState: LiveData<BaseResult<FetchAddress>> = _fetchAddressState

    fun fetchUserAddress(params: Map<String, String>) {
        _fetchAddressState.value = BaseResult.Loading
        viewModelScope.launch {
            _fetchAddressState.value = repository.fetchUserAddress(params)
        }
    }

    // ─────────────────── Home Tab List ───────────────────
    private val _homeTabListState = MutableLiveData<BaseResult<HomeTabListModel>>()
    val homeTabListState: LiveData<BaseResult<HomeTabListModel>> = _homeTabListState

    fun callHomeTabList(params: Map<String, String>) {
        _homeTabListState.value = BaseResult.Loading
        viewModelScope.launch {
            _homeTabListState.value = repository.callHomeTabList(params)
        }
    }

    // ─────────────────── Settings ───────────────────
    private val _settingState = MutableLiveData<BaseResult<SettingResponse>>()
    val settingState: LiveData<BaseResult<SettingResponse>> = _settingState

    fun getSetting(params: Map<String, String>) {
        _settingState.value = BaseResult.Loading
        viewModelScope.launch {
            _settingState.value = repository.getSetting(params)
        }
    }

    // ─────────────────── Schedule Ride ───────────────────
    private val _scheduleRideState = MutableLiveData<BaseResult<ScheduleNewModel>>()
    val scheduleRideState: LiveData<BaseResult<ScheduleNewModel>> = _scheduleRideState

    fun scheduleNewRide(params: Map<String, String>) {
        _scheduleRideState.value = BaseResult.Loading
        viewModelScope.launch {
            _scheduleRideState.value = repository.scheduleNewRide(params)
        }
    }

    // ─────────────────── Region Fare ───────────────────
    private val _regionFareState = MutableLiveData<BaseResult<RegionFareModel>>()
    val regionFareState: LiveData<BaseResult<RegionFareModel>> = _regionFareState

    fun getRegionFare(params: Map<String, String>) {
        _regionFareState.value = BaseResult.Loading
        viewModelScope.launch {
            _regionFareState.value = repository.getRegionFare(params)
        }
    }

    // ─────────────────── Driver Lookup ───────────────────
    private val _driverLookUpState = MutableLiveData<BaseResult<DriverLookUpModel>>()
    val driverLookUpState: LiveData<BaseResult<DriverLookUpModel>> = _driverLookUpState

    fun getDriverLookUp(params: Map<String, String>) {
        _driverLookUpState.value = BaseResult.Loading
        viewModelScope.launch {
            _driverLookUpState.value = repository.getDriverLookUp(params)
        }
    }

    // ─────────────────── Is In Ride ───────────────────
    private val _isInRideState = MutableLiveData<BaseResult<IsInRideModel>>()
    val isInRideState: LiveData<BaseResult<IsInRideModel>> = _isInRideState

    fun isInRide(params: Map<String, String>) {
        _isInRideState.value = BaseResult.Loading
        viewModelScope.launch {
            _isInRideState.value = repository.isInRide(params)
        }
    }

    // ─────────────────── User Current Status ───────────────────
    private val _userCurrentStatusState = MutableLiveData<BaseResult<RideStatusResponse>>()
    val userCurrentStatusState: LiveData<BaseResult<RideStatusResponse>> = _userCurrentStatusState

    fun getUserCurrentStatus(params: Map<String, String>) {
        _userCurrentStatusState.value = BaseResult.Loading
        viewModelScope.launch {
            _userCurrentStatusState.value = repository.getUserCurrentStatus(params)
        }
    }

    // ─────────────────── Enter Promo Code ───────────────────
    private val _enterPromoCodeState = MutableLiveData<BaseResult<JsonObject>>()
    val enterPromoCodeState: LiveData<BaseResult<JsonObject>> = _enterPromoCodeState

    fun enterPromoCodeHome(params: Map<String, String>) {
        _enterPromoCodeState.value = BaseResult.Loading
        viewModelScope.launch {
            _enterPromoCodeState.value = repository.enterPromoCodeHome(params)
        }
    }

    // ─────────────────── Start Bid ───────────────────
    private val _startBidState = MutableLiveData<BaseResult<JsonObject>>()
    val startBidState: LiveData<BaseResult<JsonObject>> = _startBidState

    fun startBid(params: Map<String, String>) {
        _startBidState.value = BaseResult.Loading
        viewModelScope.launch {
            _startBidState.value = repository.startBid(params)
        }
    }

    // ─────────────────── Wallet Balance ───────────────────
    private val _walletBalanceState = MutableLiveData<BaseResult<JsonObject>>()
    val walletBalanceState: LiveData<BaseResult<JsonObject>> = _walletBalanceState

    fun fetchWalletBalance(params: Map<String, String>) {
        _walletBalanceState.value = BaseResult.Loading
        viewModelScope.launch {
            _walletBalanceState.value = repository.fetchWalletBalance(params)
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

    // ─────────────────── OpenStreet GeoCode ───────────────────
    private val _geoCodeOpenStreetState = MutableLiveData<BaseResult<JsonObject>>()
    val geoCodeOpenStreetState: LiveData<BaseResult<JsonObject>> = _geoCodeOpenStreetState

    fun geoCodeOpenStreet(format: String, lat: String, lon: String, locale: String) {
        _geoCodeOpenStreetState.value = BaseResult.Loading
        viewModelScope.launch {
            _geoCodeOpenStreetState.value = repository.geoCodeOpenStreet(format, lat, lon, locale)
        }
    }

    // ─────────────────── Google GeoCode ───────────────────
    private val _geoCodeGoogleState = MutableLiveData<BaseResult<JsonObject>>()
    val geoCodeGoogleState: LiveData<BaseResult<JsonObject>> = _geoCodeGoogleState

    fun geoCodeGoogle(latlng: String, key: String) {
        _geoCodeGoogleState.value = BaseResult.Loading
        viewModelScope.launch {
            _geoCodeGoogleState.value = repository.geoCodeGoogle(latlng, key)
        }
    }

    // ─────────────────── Dynamic URL Direction/GeoCode ───────────────────
    private val _directionState = MutableLiveData<BaseResult<JsonObject>>()
    val directionState: LiveData<BaseResult<JsonObject>> = _directionState

    fun getGoogleDirection(url: String) {
        _directionState.value = BaseResult.Loading
        viewModelScope.launch {
            _directionState.value = repository.getGoogleDirection(url)
        }
    }

    // ─────────────────── Google Autocomplete ───────────────────
    private val _googleAutoCompleteState = MutableLiveData<BaseResult<JsonObject>>()
    val googleAutoCompleteState: LiveData<BaseResult<JsonObject>> = _googleAutoCompleteState

    fun getAutoCompleteApi(
        input: String, location: String, radius: String, language: String, key: String
    ) {
        _googleAutoCompleteState.value = BaseResult.Loading
        viewModelScope.launch {
            _googleAutoCompleteState.value =
                repository.getAutoCompleteApi(input, location, radius, language, key)
        }
    }

    // ─────────────────── Search AutoComplete (Self Server) ───────────────────
    private val _searchAutoCompleteState = MutableLiveData<BaseResult<JsonObject>>()
    val searchAutoCompleteState: LiveData<BaseResult<JsonObject>> = _searchAutoCompleteState

    fun searchAutoComplete(url: String) {
        _searchAutoCompleteState.value = BaseResult.Loading
        viewModelScope.launch {
            _searchAutoCompleteState.value = repository.searchAutoComplete(url)
        }
    }

    // ─────────────────── Search AutoComplete (On Premises) ───────────────────
    private val _searchOpenPremisesState = MutableLiveData<BaseResult<JsonArray>>()
    val searchOpenPremisesState: LiveData<BaseResult<JsonArray>> = _searchOpenPremisesState

    fun searchAutoCompleteOpenPremises(url: String) {
        _searchOpenPremisesState.value = BaseResult.Loading
        viewModelScope.launch {
            _searchOpenPremisesState.value = repository.searchAutoCompleteOpenPremises(url)
        }
    }

    // ─────────────────── Polyline ───────────────────
    private val _polylineState = MutableLiveData<BaseResult<JsonObject>>()
    val polylineState: LiveData<BaseResult<JsonObject>> = _polylineState

    fun createPolyLine(
        srcLng: String, srcLat: String, destLng: String, destLat: String,
        overview: String, geometries: String, steps: String
    ) {
        _polylineState.value = BaseResult.Loading
        viewModelScope.launch {
            _polylineState.value = repository.createPolyLine(
                srcLng, srcLat, destLng, destLat, overview, geometries, steps
            )
        }
    }
}
