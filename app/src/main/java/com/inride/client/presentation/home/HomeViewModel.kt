package com.inride.client.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.inride.client.domain.models.fetchaddress.FetchAddress
import com.inride.client.domain.models.hometab.HomeTabListModel
import com.inride.client.domain.models.isInRide.IsInRideModel
import com.inride.client.domain.models.regionfare.RegionFareModel
import com.inride.client.domain.models.settingModel.SettingResponse
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.HomeRepository
import com.inride.client.data.remote.response.driverLook.DriverLookUpModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for HomeActivityNew — MVVM migration of legacy ApiHelper callbacks.
 *
 * Phases:
 * 1. Parallel API calls (fetch_user_address + city_address)
 * 2. Background init (get_settings, get_wallet_info)
 * 3. Coroutine-based region fare, driver lookup, status checks
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    companion object {
        private const val TAG = "HomeViewModel"
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 1A: Fetch Address
    // ─────────────────────────────────────────────────────────────

    private val _fetchAddressState = MutableSharedFlow<BaseResult<FetchAddress>>()
    val fetchAddressState: SharedFlow<BaseResult<FetchAddress>> = _fetchAddressState.asSharedFlow()

    fun fetchUserAddress(params: Map<String, String>) {
        viewModelScope.launch {
            _fetchAddressState.emit(BaseResult.Loading)
            val result = homeRepository.fetchUserAddress(params)
            _fetchAddressState.emit(result)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 1A: Home Tab List (city_address)
    // ─────────────────────────────────────────────────────────────

    private val _homeTabListState = MutableSharedFlow<BaseResult<HomeTabListModel>>()
    val homeTabListState: SharedFlow<BaseResult<HomeTabListModel>> = _homeTabListState.asSharedFlow()

    fun callHomeTabList(params: Map<String, String>) {
        viewModelScope.launch {
            _homeTabListState.emit(BaseResult.Loading)
            val result = homeRepository.callHomeTabList(params)
            _homeTabListState.emit(result)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 1A: PARALLEL fetch — fetch_user_address + city_address
    // Both fire simultaneously; UI handles each result independently.
    // ─────────────────────────────────────────────────────────────

    fun fetchAddressAndTabsParallel(
        addressParams: Map<String, String>,
        tabListParams: Map<String, String>
    ) {
        viewModelScope.launch {
            _fetchAddressState.emit(BaseResult.Loading)
            _homeTabListState.emit(BaseResult.Loading)

            val addressDeferred = async { homeRepository.fetchUserAddress(addressParams) }
            val tabListDeferred = async { homeRepository.callHomeTabList(tabListParams) }

            val addressResult = addressDeferred.await()
            val tabListResult = tabListDeferred.await()

            _fetchAddressState.emit(addressResult)
            _homeTabListState.emit(tabListResult)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 1B: Settings (background, non-blocking)
    // ─────────────────────────────────────────────────────────────

    private val _settingsState = MutableSharedFlow<BaseResult<SettingResponse>>()
    val settingsState: SharedFlow<BaseResult<SettingResponse>> = _settingsState.asSharedFlow()

    fun fetchSettings(params: Map<String, String>) {
        viewModelScope.launch {
            _settingsState.emit(BaseResult.Loading)
            val result = homeRepository.getSetting(params)
            _settingsState.emit(result)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 1B: Wallet Balance (background, non-blocking)
    // ─────────────────────────────────────────────────────────────

    private val _walletState = MutableSharedFlow<BaseResult<JsonObject>>()
    val walletState: SharedFlow<BaseResult<JsonObject>> = _walletState.asSharedFlow()

    fun fetchWalletBalance(params: Map<String, String>) {
        viewModelScope.launch {
            _walletState.emit(BaseResult.Loading)
            val result = homeRepository.fetchWalletBalance(params)
            _walletState.emit(result)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 3: Region Fare (coroutine)
    // ─────────────────────────────────────────────────────────────

    private val _regionFareState = MutableSharedFlow<BaseResult<RegionFareModel>>()
    val regionFareState: SharedFlow<BaseResult<RegionFareModel>> = _regionFareState.asSharedFlow()

    fun getRegionFare(params: Map<String, String>) {
        viewModelScope.launch {
            _regionFareState.emit(BaseResult.Loading)
            val result = homeRepository.getRegionFare(params)
            _regionFareState.emit(result)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 3: Driver Lookup (coroutine)
    // ─────────────────────────────────────────────────────────────

    private val _driverLookUpState = MutableSharedFlow<BaseResult<DriverLookUpModel>>()
    val driverLookUpState: SharedFlow<BaseResult<DriverLookUpModel>> = _driverLookUpState.asSharedFlow()

    fun getDriverLookUp(params: Map<String, String>) {
        viewModelScope.launch {
            _driverLookUpState.emit(BaseResult.Loading)
            val result = homeRepository.getDriverLookUp(params)
            _driverLookUpState.emit(result)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 3: isIn_ride status check (coroutine)
    // ─────────────────────────────────────────────────────────────

    private val _isInRideState = MutableSharedFlow<BaseResult<IsInRideModel>>()
    val isInRideState: SharedFlow<BaseResult<IsInRideModel>> = _isInRideState.asSharedFlow()

    fun checkIsInRide(params: Map<String, String>) {
        viewModelScope.launch {
            _isInRideState.emit(BaseResult.Loading)
            val result = homeRepository.isInRide(params)
            _isInRideState.emit(result)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 3: get_current_user_status (coroutine)
    // ─────────────────────────────────────────────────────────────

    private val _userStatusState = MutableSharedFlow<BaseResult<RideStatusResponse>>()
    val userStatusState: SharedFlow<BaseResult<RideStatusResponse>> = _userStatusState.asSharedFlow()

    fun getUserCurrentStatus(params: Map<String, String>) {
        viewModelScope.launch {
            _userStatusState.emit(BaseResult.Loading)
            val result = homeRepository.getUserCurrentStatus(params)
            _userStatusState.emit(result)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 4: Background prefetch — settings + wallet + region in parallel
    // Called from onMapReady for non-blocking background initialization.
    // ─────────────────────────────────────────────────────────────

    fun prefetchBackgroundData(
        settingsParams: Map<String, String>,
        walletParams: Map<String, String>,
        regionFareParams: Map<String, String>
    ) {
        viewModelScope.launch {
            val settingsDeferred = async { homeRepository.getSetting(settingsParams) }
            val walletDeferred = async { homeRepository.fetchWalletBalance(walletParams) }
            val regionDeferred = async { homeRepository.getRegionFare(regionFareParams) }

            _settingsState.emit(settingsDeferred.await())
            _walletState.emit(walletDeferred.await())
            _regionFareState.emit(regionDeferred.await())
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Phase 2B: Wallet + Region only (when settings are already cached)
    // ─────────────────────────────────────────────────────────────

    fun fetchWalletAndRegion(
        walletParams: Map<String, String>,
        regionFareParams: Map<String, String>
    ) {
        viewModelScope.launch {
            val walletDeferred = async { homeRepository.fetchWalletBalance(walletParams) }
            val regionDeferred = async { homeRepository.getRegionFare(regionFareParams) }
            _walletState.emit(walletDeferred.await())
            _regionFareState.emit(regionDeferred.await())
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Promo code
    // ─────────────────────────────────────────────────────────────

    private val _promoCodeState = MutableSharedFlow<BaseResult<JsonObject>>()
    val promoCodeState: SharedFlow<BaseResult<JsonObject>> = _promoCodeState.asSharedFlow()

    fun enterPromoCode(params: Map<String, String>) {
        viewModelScope.launch {
            _promoCodeState.emit(BaseResult.Loading)
            val result = homeRepository.enterPromoCodeHome(params)
            _promoCodeState.emit(result)
        }
    }
}
