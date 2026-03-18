package com.inride.client.presentation.ridehistory

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.inride.client.domain.models.rideHistory.RideHistoryModel
import com.inride.client.domain.models.ridedetails.RideHistoryDetails
import com.inride.client.presentation.ridehistory.UpcomingRideResponse
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.RideHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for ride history screens.
 * Handles recent rides, upcoming rides, ride details, and schedule cancellation.
 */
@HiltViewModel
class RideHistoryViewModel @Inject constructor(
    private val repository: RideHistoryRepository
) : BaseViewModel() {

    // Recent rides
    private val _recentRidesState = MutableLiveData<BaseResult<RideHistoryModel>>()
    val recentRidesState: LiveData<BaseResult<RideHistoryModel>> = _recentRidesState

    // Upcoming / scheduled rides
    private val _upcomingRidesState = MutableLiveData<BaseResult<UpcomingRideResponse>>()
    val upcomingRidesState: LiveData<BaseResult<UpcomingRideResponse>> = _upcomingRidesState

    // Ride details (full summary)
    private val _rideDetailsState = MutableLiveData<BaseResult<RideHistoryDetails>>()
    val rideDetailsState: LiveData<BaseResult<RideHistoryDetails>> = _rideDetailsState

    // Ride details (lightweight – for ticket status refresh)
    private val _rideDetailsRefreshState = MutableLiveData<BaseResult<RideHistoryDetails>>()
    val rideDetailsRefreshState: LiveData<BaseResult<RideHistoryDetails>> = _rideDetailsRefreshState

    // Delete schedule ride
    private val _deleteScheduleState = MutableLiveData<BaseResult<UpcomingRideResponse>>()
    val deleteScheduleState: LiveData<BaseResult<UpcomingRideResponse>> = _deleteScheduleState

    fun getRecentRides(params: RequestTransactionHistoryModel) {
        _recentRidesState.value = BaseResult.Loading
        viewModelScope.launch {
            _recentRidesState.value = repository.getRecentRides(params)
        }
    }

    fun getUpcomingRides(params: RequestTransactionHistoryModel) {
        _upcomingRidesState.value = BaseResult.Loading
        viewModelScope.launch {
            _upcomingRidesState.value = repository.getUpcomingRides(params)
        }
    }

    fun getRideDetails(params: RequestTransactionHistoryModel) {
        _rideDetailsState.value = BaseResult.Loading
        viewModelScope.launch {
            _rideDetailsState.value = repository.getRideDetails(params)
        }
    }

    fun refreshRideDetails(params: RequestTransactionHistoryModel) {
        viewModelScope.launch {
            _rideDetailsRefreshState.value = repository.getRideDetails(params)
        }
    }

    fun deleteScheduleRide(params: Map<String, String>) {
        _deleteScheduleState.value = BaseResult.Loading
        viewModelScope.launch {
            _deleteScheduleState.value = repository.deleteScheduleRide(params)
        }
    }
}
