package com.inride.client.presentation.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.Models.RideResponse.RideStatusResponse
import com.inride.client.Models.regionfare.RegionFareModel
import com.inride.client.NewSchedule.ScheduleNewModel
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.HomeRepository
import com.inride.client.responseModel.driverLook.DriverLookUpModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for ride lifecycle — bidding, promo codes, driver lookup,
 * ride status, region fares, and scheduling.
 */
@HiltViewModel
class RideViewModel @Inject constructor(
    private val repository: HomeRepository
) : BaseViewModel() {

    // ── Start Bid ──
    private val _startBidState = MutableLiveData<BaseResult<JsonObject>>()
    val startBidState: LiveData<BaseResult<JsonObject>> = _startBidState

    fun startBid(params: Map<String, String>) {
        _startBidState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _startBidState.value = repository.startBid(params)
        }
    }

    // ── Promo Code ──
    private val _promoCodeState = MutableLiveData<BaseResult<JsonObject>>()
    val promoCodeState: LiveData<BaseResult<JsonObject>> = _promoCodeState

    fun enterPromoCode(params: Map<String, String>) {
        _promoCodeState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _promoCodeState.value = repository.enterPromoCodeHome(params)
        }
    }

    // ── Driver Lookup ──
    private val _driverLookUpState = MutableLiveData<BaseResult<DriverLookUpModel>>()
    val driverLookUpState: LiveData<BaseResult<DriverLookUpModel>> = _driverLookUpState

    fun getDriverLookUp(params: Map<String, String>) {
        _driverLookUpState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _driverLookUpState.value = repository.getDriverLookUp(params)
        }
    }

    // ── User Current Status (Ride Status) ──
    private val _rideStatusState = MutableLiveData<BaseResult<RideStatusResponse>>()
    val rideStatusState: LiveData<BaseResult<RideStatusResponse>> = _rideStatusState

    fun getUserCurrentStatus(params: Map<String, String>) {
        _rideStatusState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _rideStatusState.value = repository.getUserCurrentStatus(params)
        }
    }

    // ── Region Fare ──
    private val _regionFareState = MutableLiveData<BaseResult<RegionFareModel>>()
    val regionFareState: LiveData<BaseResult<RegionFareModel>> = _regionFareState

    fun getRegionFare(params: Map<String, String>) {
        _regionFareState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _regionFareState.value = repository.getRegionFare(params)
        }
    }

    // ── Schedule New Ride ──
    private val _scheduleState = MutableLiveData<BaseResult<ScheduleNewModel>>()
    val scheduleState: LiveData<BaseResult<ScheduleNewModel>> = _scheduleState

    fun scheduleNewRide(params: Map<String, String>) {
        _scheduleState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _scheduleState.value = repository.scheduleNewRide(params)
        }
    }
}
