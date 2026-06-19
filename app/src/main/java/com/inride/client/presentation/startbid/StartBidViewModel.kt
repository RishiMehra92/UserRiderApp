package com.inride.client.presentation.startbid

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.isInRide.IsInRideModel
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.StartBidRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class   StartBidViewModel @Inject constructor(
    private val repository: StartBidRepository
) : BaseViewModel() {

    // ─────────────────── Start Bid ───────────────────
    private val _startBidState = MutableLiveData<BaseResult<JsonObject>>()
    val startBidState: LiveData<BaseResult<JsonObject>> = _startBidState

    fun startBid(params: Map<String, String>) {
        _startBidState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            val appCtx = com.inride.client.core.util.MyApplication.getInstance()
            android.util.Log.d("REALLOC_TIMER", "new_booking_timer_state_reset")
            android.util.Log.d("REALLOC_TIMER", "new_booking_in_memory_state_reset")
            com.inride.client.core.common.Preferences.save(appCtx, com.inride.client.core.common.Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
            com.inride.client.core.common.Preferences.save(appCtx, com.inride.client.core.common.Preferences.KEY_REALLOCATION_DURATION_SEC, "0")
            
            _startBidState.value = repository.startBid(params)
        }
    }   

    // ─────────────────── Decline Driver ───────────────────
    private val _declineDriverState = MutableLiveData<BaseResult<JsonObject>>()
    val declineDriverState: LiveData<BaseResult<JsonObject>> = _declineDriverState

    fun declineDriver(params: Map<String, String>) {
        _declineDriverState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _declineDriverState.value = repository.declineDriver(params)
        }
    }

    // ─────────────────── Accept Driver ───────────────────
    private val _acceptDriverState = MutableLiveData<BaseResult<JsonObject>>()
    val acceptDriverState: LiveData<BaseResult<JsonObject>> = _acceptDriverState

    fun acceptDriver(params: Map<String, String>) {
        _acceptDriverState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _acceptDriverState.value = repository.acceptDriver(params)
        }
    }

    // ─────────────────── Cancel Bid ───────────────────
    private val _cancelBidState = MutableLiveData<BaseResult<JsonObject>>()
    val cancelBidState: LiveData<BaseResult<JsonObject>> = _cancelBidState

    fun cancelBid(params: Map<String, String>) {
        _cancelBidState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _cancelBidState.value = repository.cancelBid(params)
        }
    }

    // ─────────────────── Cancel Bid (Missed) ───────────────────
    private val _cancelBidMissedState = MutableLiveData<BaseResult<JsonObject>>()
    val cancelBidMissedState: LiveData<BaseResult<JsonObject>> = _cancelBidMissedState

    fun cancelBidMissed(params: Map<String, String>) {
        _cancelBidMissedState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _cancelBidMissedState.value = repository.cancelBid(params)
        }
    }

    // ─────────────────── User Current Status ───────────────────
    private val _userStatusState = MutableLiveData<BaseResult<RideStatusResponse>>()
    val userStatusState: LiveData<BaseResult<RideStatusResponse>> = _userStatusState

    fun getUserCurrentStatus(params: Map<String, String>) {
        _userStatusState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _userStatusState.value = repository.getUserCurrentStatus(params)
        }
    }

    // ─────────────────── Is In Ride ───────────────────
    private val _isInRideState = MutableLiveData<BaseResult<IsInRideModel>>()
    val isInRideState: LiveData<BaseResult<IsInRideModel>> = _isInRideState

    fun isInRide(params: Map<String, String>) {
        _isInRideState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _isInRideState.value = repository.isInRide(params)
        }
    }

    // ─────────────────── Polyline ───────────────────
    private val _polylineState = MutableLiveData<BaseResult<JsonObject>>()
    val polylineState: LiveData<BaseResult<JsonObject>> = _polylineState

    fun createPolyLine(
        srcLng: String, srcLat: String,
        destLng: String, destLat: String,
        overview: String, geometries: String,
        steps: String
    ) {
        _polylineState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _polylineState.value = repository.createPolyLine(
                srcLng, srcLat, destLng, destLat, overview, geometries, steps
            )
        }
    }

    // ─────────────────── Direction (Google / Self-server) ───────────────────
    private val _directionState = MutableLiveData<BaseResult<JsonObject>>()
    val directionState: LiveData<BaseResult<JsonObject>> = _directionState

    fun getDirection(url: String) {
        _directionState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _directionState.value = repository.getDirection(url)
        }
    }
}