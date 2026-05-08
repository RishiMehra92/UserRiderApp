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
import org.json.JSONArray
import org.json.JSONObject
import com.inride.client.core.network.socket.SocketConstant
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.Constants
import javax.inject.Inject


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

    private val _regionFareState = MutableSharedFlow<BaseResult<RegionFareModel>>()
    val regionFareState: SharedFlow<BaseResult<RegionFareModel>> = _regionFareState.asSharedFlow()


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

    // Startup optimized: settings + wallet only (region fare comes from callApiWhereToNearMe path).
    fun prefetchSettingsAndWallet(
        settingsParams: Map<String, String>,
        walletParams: Map<String, String>
    ) {
        viewModelScope.launch {
            val settingsDeferred = async { homeRepository.getSetting(settingsParams) }
            val walletDeferred = async { homeRepository.fetchWalletBalance(walletParams) }
            _settingsState.emit(settingsDeferred.await())
            _walletState.emit(walletDeferred.await())
        }
    }

    fun fetchWalletOnly(walletParams: Map<String, String>) {
        viewModelScope.launch {
            val walletResult = homeRepository.fetchWalletBalance(walletParams)
            _walletState.emit(walletResult)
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

    // ─────────────────────────────────────────────────────────────
    // Driver Lookup Polling
    // ─────────────────────────────────────────────────────────────

    private val _driverLookupState = MutableSharedFlow<BaseResult<DriverLookUpModel>>()
    val driverLookupState: SharedFlow<BaseResult<DriverLookUpModel>> = _driverLookupState.asSharedFlow()

    private var driverLookupJob: kotlinx.coroutines.Job? = null

    fun processSocketDriverLookupResponse(response: JSONObject) {
        try {
            val gson = GsonBuilder().create()
            val normalizedResponse = normalizeDriverLookupAck(response)
            Log.i(TAG, "driver_lookup SOCKET immediate normalized: $normalizedResponse")
            val data = gson.fromJson(normalizedResponse.toString(), DriverLookUpModel::class.java)
            val sentTime = System.currentTimeMillis()
            viewModelScope.launch {
                _driverLookupState.emit(BaseResult.Success(data, sentTime))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Socket driver_lookup immediate parse error", e)
            viewModelScope.launch {
                _driverLookupState.emit(BaseResult.Error("Socket response parse error"))
            }
        }
    }

    fun startDriverLookupPolling(params: Map<String, String>, intervalMs: Long = 10000) {
        // Stop any existing polling job before starting a new one
        stopDriverLookupPolling()

        driverLookupJob = viewModelScope.launch {
            while (true) {
                Log.d(TAG, "driverLookupJob: Loop iteration running")
                val socketManager = MyApplication.getInstance().getSocketRequestManager()
                
                if (socketManager != null && socketManager.isSocketConnected()) {
                    // ─────────────────────────────────────────────────────────────
                    // Option A: Socket Emitter (Port 5013)
                    // ─────────────────────────────────────────────────────────────
                    val jsonParams = JSONObject()
                    // Copy existing API params
                    params.forEach { (k, v) -> jsonParams.put(k, v) }
                    
                    // Add mandatory params for socket (matching iOS pattern)
                    val context = MyApplication.getInstance()
                    jsonParams.put(Constants.KEY_DEVICE_TYPE, "1")
                    jsonParams.put(Constants.KEY_APP_VERSION, context.appVersionName())
                    jsonParams.put(Constants.KEY_OPERATOR_TOKEN, context.getString(com.inride.client.R.string.operator_token))
                    jsonParams.put(Constants.KEY_LOCALE, Preferences.get(context, Preferences.KEY_LANGUAGE))
                    jsonParams.put(Constants.KEY_LOGIN_TYPE, "0")
                    jsonParams.put("user_id", Preferences.get(context, Preferences.KEY_USER_ID))
                    
                    // Ensure client_id is present
                    if (!jsonParams.has(Constants.KEY_CLIENT_ID)) {
                        jsonParams.put(Constants.KEY_CLIENT_ID, Preferences.get(context, Constants.KEY_CLIENT_ID))
                    }

                    Log.i(TAG, "driver_lookup SOCKET request: ${jsonParams}")
                    socketManager.emitWithAck(SocketConstant.CHANNEL_DRIVER_LOOKUP, jsonParams) { response ->
                        Log.i(TAG, "driver_lookup SOCKET raw response: ${response}")
                        try {
                            val gson = GsonBuilder().create()
                            val normalizedResponse = normalizeDriverLookupAck(response)
                            Log.i(TAG, "driver_lookup SOCKET normalized response: $normalizedResponse")
                            val data = gson.fromJson(normalizedResponse.toString(), DriverLookUpModel::class.java)
                            val responseTime = System.currentTimeMillis()
                            viewModelScope.launch {
                                _driverLookupState.emit(BaseResult.Success(data, responseTime))
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Socket driver_lookup parse error", e)
                            viewModelScope.launch {
                                _driverLookupState.emit(BaseResult.Error("Socket response parse error"))
                            }
                        }
                    }
                } else {
                    // ─────────────────────────────────────────────────────────────
                    // Option B: API Polling (Existing Fallback)
                    // ─────────────────────────────────────────────────────────────
                    _driverLookupState.emit(BaseResult.Loading)
                    val result = homeRepository.getDriverLookUp(params)
                    if (result is BaseResult.Success) {
                        Log.i(TAG, "driver_lookup response received from API")
                    }
                    _driverLookupState.emit(result)
                }

                kotlinx.coroutines.delay(intervalMs)
            }
        }
    }

    fun stopDriverLookupPolling() {
        driverLookupJob?.cancel()
        driverLookupJob = null
    }

    private fun normalizeDriverLookupAck(response: JSONObject): JSONObject {
        val flag = when {
            response.has("flag") -> response.optInt("flag", 200)
            else -> 200
        }
        val message = response.optString("message", "")
        val payload = when (val dataNode = response.opt("data")) {
            is JSONObject -> dataNode
            is JSONArray -> JSONObject().put("driver_list", dataNode)
            else -> response
        }

        val normalizedData = JSONObject().apply {
            put("drivers", normalizeDriverArray(payload.optJSONArray("drivers") ?: payload.optJSONArray("driver_list")))
            put(
                "active_regions",
                normalizeActiveRegionArray(
                    payload.optJSONArray("active_regions")
                        ?: payload.optJSONArray("active_region_list")
                        ?: payload.optJSONArray("regions")
                )
            )
        }

        return JSONObject().apply {
            put("flag", flag)
            put("message", message)
            put("data", normalizedData)
        }
    }

    private fun normalizeDriverArray(drivers: JSONArray?): JSONArray {
        return drivers ?: JSONArray()
    }

    private fun normalizeActiveRegionArray(activeRegions: JSONArray?): JSONArray {
        val normalized = JSONArray()
        if (activeRegions == null) return normalized

        for (index in 0 until activeRegions.length()) {
            val item = activeRegions.optJSONObject(index) ?: continue
            normalized.put(
                JSONObject().apply {
                    put("region_id", item.opt("region_id") ?: item.opt("regionId"))
                    put("nearestDriverEta", item.opt("nearestDriverEta") ?: item.opt("nearest_driver_eta") ?: 0)
                    put(
                        "nearestDriverDistance",
                        item.opt("nearestDriverDistance") ?: item.opt("nearest_driver_distance") ?: "0"
                    )
                }
            )
        }

        return normalized
    }

    private val _promoCodeState = MutableSharedFlow<BaseResult<JsonObject>>()
    val promoCodeState: SharedFlow<BaseResult<JsonObject>> = _promoCodeState.asSharedFlow()

    fun enterPromoCode(params: Map<String, String>) {
        viewModelScope.launch {
            _promoCodeState.emit(BaseResult.Loading)
            val result = homeRepository.enterPromoCodeHome(params)
            _promoCodeState.emit(result)
        }
    }

    private val _rideStatusState = MutableSharedFlow<BaseResult<RideStatusResponse>>()
    val rideStatusState: SharedFlow<BaseResult<RideStatusResponse>> = _rideStatusState.asSharedFlow()

    fun refreshRideStatus(params: Map<String, String>) {
        viewModelScope.launch {
            // Non-blocking fetch for status refresh
            val result = homeRepository.getUserCurrentStatus(params)
            _rideStatusState.emit(result)
        }
    }
}
