package com.inride.client.presentation.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.Models.fetchaddress.FetchAddress
import com.inride.client.Models.hometab.HomeTabListModel
import com.inride.client.Models.isInRide.IsInRideModel
import com.inride.client.Models.settingModel.SettingResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for core HomeActivity state — user profile, settings,
 * wallet balance, home tabs, and ride-in-progress check.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository
) : BaseViewModel() {

    // ── User Address ──
    private val _userAddressState = MutableLiveData<BaseResult<FetchAddress>>()
    val userAddressState: LiveData<BaseResult<FetchAddress>> = _userAddressState

    fun fetchUserAddress(params: Map<String, String>) {
        _userAddressState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _userAddressState.value = repository.fetchUserAddress(params)
        }
    }

    // ── Home Tab List ──
    private val _homeTabState = MutableLiveData<BaseResult<HomeTabListModel>>()
    val homeTabState: LiveData<BaseResult<HomeTabListModel>> = _homeTabState

    fun callHomeTabList(params: Map<String, String>) {
        _homeTabState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _homeTabState.value = repository.callHomeTabList(params)
        }
    }

    // ── App Settings ──
    private val _settingState = MutableLiveData<BaseResult<SettingResponse>>()
    val settingState: LiveData<BaseResult<SettingResponse>> = _settingState

    fun getSetting(params: Map<String, String>) {
        _settingState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _settingState.value = repository.getSetting(params)
        }
    }

    // ── Wallet Balance ──
    private val _walletBalanceState = MutableLiveData<BaseResult<JsonObject>>()
    val walletBalanceState: LiveData<BaseResult<JsonObject>> = _walletBalanceState

    fun fetchWalletBalance(params: Map<String, String>) {
        _walletBalanceState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _walletBalanceState.value = repository.fetchWalletBalance(params)
        }
    }

    // ── Is In Ride Check ──
    private val _isInRideState = MutableLiveData<BaseResult<IsInRideModel>>()
    val isInRideState: LiveData<BaseResult<IsInRideModel>> = _isInRideState

    fun isInRide(params: Map<String, String>) {
        _isInRideState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _isInRideState.value = repository.isInRide(params)
        }
    }
}
