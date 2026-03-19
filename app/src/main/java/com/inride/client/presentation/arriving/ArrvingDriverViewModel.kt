package com.inride.client.presentation.arriving

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.core.common.PushFlags
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseViewModel
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class ArrvingDriverViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ArrivingDriverRepository
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(ArrvingDriverUiState())
    val uiState: StateFlow<ArrvingDriverUiState> = _uiState.asStateFlow()

    private val _events = Channel<ArrvingDriverEvent>(Channel.BUFFERED)
    val events: Flow<ArrvingDriverEvent> = _events.receiveAsFlow()

    private var etaTimerJob: kotlinx.coroutines.Job? = null
    private var waitingTimeTimerJob: kotlinx.coroutines.Job? = null
    private var hourlyTimerJob: kotlinx.coroutines.Job? = null
    private var lookingDriverTimerJob: kotlinx.coroutines.Job? = null

    private val TAG = "ArrvingDriverViewModel"

    init {
        Log.d(TAG, "ViewModel initialized")
    }

    /**
     * Load engagement data from preferences
     * Called from Activity's onResume
     */
    fun loadEngagementData() {
        try {
            val engagementJson = Preferences.get(context, Preferences.LAST_ENGAGEMENT_DATA)
            if (engagementJson.isNotEmpty()) {
                val lastEngagement = Gson().fromJson(engagementJson, LastEngagementInfo::class.java)
                updateStateFromEngagement(lastEngagement)
                Log.d(TAG, "Engagement data loaded: ${lastEngagement.engagementId}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading engagement data", e)
            emitEvent(ArrvingDriverEvent.ShowError("Failed to load engagement data"))
        }
    }

    /**
     * Update state based on engagement status and data
     */
    private fun updateStateFromEngagement(engagement: LastEngagementInfo) {
        val status = engagement.status ?: 0
        val slotMatched = engagement.slot_matched != null && engagement.slot_matched != 0
        val isRoR = status == EngagementStatus.RIDE_ON_RIDE.ordinal
        val lang = Preferences.get(context, Preferences.KEY_LANGUAGE) ?: ""

        // Company info
        val hasFleet = engagement.driverFleet?.fleet_name != null
        val companyName = if (hasFleet) {
            if (lang.equals("en", ignoreCase = true))
                engagement.driverFleet?.fleet_name ?: ""
            else
                engagement.driverFleet?.fleet_name_ar ?: ""
        } else ""

        // Compute status-based visibility
        val showCancelRide = status != EngagementStatus.STARTED.ordinal
        val showUpdateFare = status == EngagementStatus.STARTED.ordinal && !slotMatched
        val showDriverFinishAnother = isRoR
        val showCurrentPolylineBtn = !isRoR
        val showCallDriver = status == EngagementStatus.ACCEPTED.ordinal
        val showAudioCall = status != EngagementStatus.ACCEPTED.ordinal
        val showDropLocation = status == EngagementStatus.ACCEPTED.ordinal

        // Chat badge
        val showChatBadge = engagement.total_messages != null && engagement.total_messages != 0

        // Promotion & warnings
        val hasPromotion = !engagement.promotion.isNullOrEmpty()
        val hasWarning = !engagement.customer_ride_warning.isNullOrEmpty()

        // ETA
        val eta = engagement.eta?.let { kotlin.math.ceil(it.toDouble()).toInt() } ?: 0

        _uiState.value = _uiState.value.copy(
            engagementId = engagement.engagementId?.toString() ?: "",
            sessionId = engagement.sessionId?.toString() ?: "",
            currentStatus = status,
            driverName = engagement.userName ?: "",
            driverNumber = engagement.phoneNo ?: "",
            driverId = engagement.driverId?.toString() ?: "",
            driverImage = engagement.userImage ?: "",
            driverCarPlate = engagement.driverCarNo ?: "",
            driverEta = eta,
            timeToReach = "$eta",
            fareAmount = engagement.final_settled_fare ?: "",
            currency = engagement.currency ?: "",
            pickupAddress = engagement.pickupLocationAddress ?: "",
            dropAddress = engagement.dropLocationAddress ?: "",
            sourceLatitude = engagement.pickupLatitude ?: 0.0,
            sourceLongitude = engagement.pickupLongitude ?: 0.0,
            destinationLatitude = engagement.opDropLatitude ?: 0.0,
            destinationLongitude = engagement.opDropLongitude ?: 0.0,
            driverLatitude = engagement.currentLocationLatitude ?: 0.0,
            driverLongitude = engagement.currentLocationLongitude ?: 0.0,
            vehicleBrand = engagement.vehicle_brand ?: "",
            vehicleModel = engagement.vehicle_model ?: "",
            vehicleColor = engagement.vehicle_color ?: "",
            markerIconUrl = engagement.markerIcon ?: "",
            paymentDescription = engagement.payment_description ?: "",
            shareEncryptedId = engagement.encrypted ?: "",
            rorLatitude = engagement.ror_latitude ?: 0.0,
            rorLongitude = engagement.ror_longitude ?: 0.0,
            isRoR = isRoR,
            showCancelRide = showCancelRide,
            showUpdateFare = showUpdateFare,
            showDriverFinishAnother = showDriverFinishAnother,
            showCurrentPolylineBtn = showCurrentPolylineBtn,
            showCallDriver = showCallDriver,
            showAudioCall = showAudioCall,
            showDropLocation = showDropLocation,
            showChatBadge = showChatBadge,
            showPromotion = hasPromotion,
            promotionText = engagement.promotion ?: "",
            showCustomerWarning = hasWarning,
            customerWarning = engagement.customer_ride_warning ?: "",
            showCompanyInfo = hasFleet,
            taxiCompanyName = companyName,
            licenseNo = engagement.driverFleet?.commercial_reg_no ?: "",
            companyRating = engagement.driverFleet?.company_rating ?: "",
            slotMatched = slotMatched,
            slotHour = engagement.slot_hour ?: 0.0
        )
    }

    /**
     * Process login API response
     */
    fun processLoginResponse(response: VerifyOTPResponse, type: String = "") {
        try {
            val flagValue = response.flag ?: return

            when (flagValue) {
                ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> {
                    handleLoginSuccess(response)
                }
                ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() -> {
                    handleSessionExpired()
                }
                ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    handleSessionExpired()
                }
                ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    handleAuthFailure()
                }
                132 -> {
                    // Pending engagement
                    handlePendingEngagement(response)
                }
                402 -> {
                    // Home navigation
                    emitEvent(ArrvingDriverEvent.NavigateToHome())
                }
                105 -> {
                    // Rating screen
                    handleRatingNavigation(response)
                }
                134 -> {
                    // Login failure
                    handleAuthFailure()
                }
                else -> {
                    Log.w(TAG, "Unknown flag in login response: $flagValue")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing login response", e)
            emitEvent(ArrvingDriverEvent.ShowError("Login failed"))
        }
    }

    private fun handleLoginSuccess(response: VerifyOTPResponse) {
        try {
            response.data?.let { data ->
                Preferences.save(context, Preferences.ACCESS_TOKEN, data.accessToken ?: "")
                emitEvent(ArrvingDriverEvent.RefreshLoginData)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling login success", e)
            emitEvent(ArrvingDriverEvent.ShowError("Error saving login data"))
        }
    }

    private fun handlePendingEngagement(response: VerifyOTPResponse) {
        // Activity handles engagement data directly via changeScreenAsPerRideStatus
        emitEvent(ArrvingDriverEvent.RefreshLoginData)
    }

    private fun handleRatingNavigation(response: VerifyOTPResponse) {
        emitEvent(ArrvingDriverEvent.NavigateToRating)
    }

    private fun handleSessionExpired() {
        Log.w(TAG, "Session expired")
        Preferences.save(context, Preferences.ACCESS_TOKEN, "")
        emitEvent(ArrvingDriverEvent.SessionExpired)
    }

    private fun handleAuthFailure() {
        Log.w(TAG, "Authentication failed")
        emitEvent(ArrvingDriverEvent.NavigateToLogin)
    }

    /**
     * Call login using access token
     */
    fun callLoginAccessToken(type: String = "") {
        viewModelScope.launch(exceptionHandler) {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val params = HashMap<String, String>().apply {
                    put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
                    put("device_name", android.os.Build.MODEL)
                    put("os_version", android.os.Build.VERSION.SDK_INT.toString())
                    put("country", Preferences.get(context, Preferences.COUNTRY_CODE))
                    put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
                    put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
                    put("login_type", "0")
                    put("device_token", Preferences.get(context, Preferences.KEY_DEVICE_TOKEN))
                }
                val result = repository.loginUsingAccessToken(params)

                when (result) {
                    is ApiResult.Success -> {
                        processLoginResponse(result.data, type)
                    }
                    is ApiResult.SessionExpired -> {
                        handleSessionExpired()
                    }
                    is ApiResult.Error -> {
                        emitEvent(ArrvingDriverEvent.ShowError(result.message))
                    }
                    is ApiResult.NetworkError -> {
                        emitEvent(ArrvingDriverEvent.ShowError("Network error"))
                    }
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Start periodic ETA updates every 10 seconds
     */
    fun startEtaUpdates() {
        if (etaTimerJob?.isActive == true) {
            return
        }

        etaTimerJob = viewModelScope.launch(exceptionHandler) {
            while (isActive) {
                try {
                    delay(10000) // 10 seconds

                    val engagementId = _uiState.value.engagementId
                    if (engagementId.isNotEmpty()) {
                        val result = repository.getDriverETA(engagementId)

                        when (result) {
                            is ApiResult.Success -> {
                                val jObj = result.data
                                val flag = jObj.optInt("flag", -1)
                                if (flag == com.inride.client.core.network.retrofit.ApiResponseFlags.ACTION_RIDE.getOrdinal()) {
                                    val dataObj = jObj.optJSONObject("data")
                                    if (dataObj != null) {
                                        val rideTime = kotlin.math.ceil(dataObj.optDouble("ride_time", 0.0)).toInt()
                                        val startLat = dataObj.optDouble("start_latitude", 0.0)
                                        val startLng = dataObj.optDouble("start_longitude", 0.0)
                                        val status = dataObj.optInt("status", 0)
                                        _uiState.value = _uiState.value.copy(
                                            driverLatitude = startLat,
                                            driverLongitude = startLng,
                                            driverEta =rideTime,
                                            currentStatus = status
                                        )
                                    }
                                }
                            }
                            is ApiResult.SessionExpired -> {
                                handleSessionExpired()
                                return@launch
                            }
                            is ApiResult.Error -> {
                                Log.w(TAG, "Error fetching ETA: ${result.message}")
                            }
                            is ApiResult.NetworkError -> {
                                Log.w(TAG, "Network error fetching ETA")
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error in ETA update loop", e)
                }
            }
        }
    }

    /**
     * Stop ETA updates
     */
    fun stopEtaUpdates() {
        etaTimerJob?.cancel()
        etaTimerJob = null
    }

    /**
     * Start waiting time timer (updates every second)
     */
    fun startWaitingTimeTimer(arrivedTime: String, waitMinutes: Int) {
        if (waitingTimeTimerJob?.isActive == true) {
            return
        }

        waitingTimeTimerJob = viewModelScope.launch(exceptionHandler) {
            while (isActive) {
                try {
                    updateWaitingTime(arrivedTime, waitMinutes)
                    delay(1000) // 1 second
                } catch (e: Exception) {
                    Log.e(TAG, "Error in waiting time timer", e)
                }
            }
        }
    }

    private fun updateWaitingTime(arrivedTime: String, waitMinutes: Int) {
        try {
            val currentTime = Utils.getCurrentTime()
            val timeDiffMillis = Utils.getTimeDifferenceInMillis(arrivedTime, currentTime)
            val timeDiffMinutes = (timeDiffMillis / 1000 / 60).toInt()

            val freeWaitingMinutes = waitMinutes
            val paidWaitingMinutes = if (timeDiffMinutes > freeWaitingMinutes) {
                timeDiffMinutes - freeWaitingMinutes
            } else {
                0
            }

            // Waiting time UI managed by Activity directly via initiateCancelTimer
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating waiting time", e)
        }
    }

    /**
     * Stop waiting time timer
     */
    fun stopWaitingTimeTimer() {
        waitingTimeTimerJob?.cancel()
        waitingTimeTimerJob = null
    }

    /**
     * Start hourly booking timer
     */
    fun startHourlyTimer(rideStartTime: String, slotHour: Double) {
        if (hourlyTimerJob?.isActive == true) {
            return
        }

        hourlyTimerJob = viewModelScope.launch(exceptionHandler) {
            while (isActive) {
                try {
                    updateHourlyTime(rideStartTime, slotHour)
                    delay(1000) // 1 second
                } catch (e: Exception) {
                    Log.e(TAG, "Error in hourly timer", e)
                }
            }
        }
    }

    private fun updateHourlyTime(rideStartTime: String, slotHour: Double) {
        try {
            val currentTime = Utils.getCurrentTime()
            val timeDiffMillis = Utils.getTimeDifferenceInMillis(rideStartTime, currentTime)
            val elapsedHours = timeDiffMillis / 1000 / 3600.0

            val remainingHours = slotHour - elapsedHours
            val remainingMinutes = if (remainingHours > 0) {
                ((remainingHours % 1.0) * 60).toInt()
            } else {
                0
            }

            // Hourly timer UI managed by Activity directly via initiateHourlyTimer
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating hourly time", e)
        }
    }

    /**
     * Stop hourly timer
     */
    fun stopHourlyTimer() {
        hourlyTimerJob?.cancel()
        hourlyTimerJob = null
    }

    /**
     * Trigger emergency alert
     */
    fun emergencyAlert() {
        viewModelScope.launch(exceptionHandler) {
            try {
                val engagementId = _uiState.value.engagementId
                if (engagementId.isEmpty()) {
                    emitEvent(ArrvingDriverEvent.ShowError("No active engagement"))
                    return@launch
                }

                _uiState.value = _uiState.value.copy(isLoading = true)
                val result = repository.emergencyAlert(engagementId)

                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(isEmergencyActive = true)
                        emitEvent(ArrvingDriverEvent.ShowToast("Emergency alert activated"))
                    }
                    is ApiResult.SessionExpired -> {
                        handleSessionExpired()
                    }
                    is ApiResult.Error -> {
                        emitEvent(ArrvingDriverEvent.ShowError(result.message))
                    }
                    is ApiResult.NetworkError -> {
                        emitEvent(ArrvingDriverEvent.ShowError("Network error"))
                    }
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Disable emergency alert
     */
    fun disableEmergencyAlert() {
        viewModelScope.launch(exceptionHandler) {
            try {
                val engagementId = _uiState.value.engagementId
                if (engagementId.isEmpty()) {
                    emitEvent(ArrvingDriverEvent.ShowError("No active engagement"))
                    return@launch
                }

                _uiState.value = _uiState.value.copy(isLoading = true)
                val result = repository.emergencyAlertDisable(engagementId)

                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(isEmergencyActive = false)
                        emitEvent(ArrvingDriverEvent.ShowToast("Emergency alert disabled"))
                    }
                    is ApiResult.SessionExpired -> {
                        handleSessionExpired()
                    }
                    is ApiResult.Error -> {
                        emitEvent(ArrvingDriverEvent.ShowError(result.message))
                    }
                    is ApiResult.NetworkError -> {
                        emitEvent(ArrvingDriverEvent.ShowError("Network error"))
                    }
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Accept updated fare
     */
    fun acceptUpdatedFare(rideId: Int, fare: String) {
        viewModelScope.launch(exceptionHandler) {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val result = repository.acceptUpdatedFare(rideId.toLong(), fare)

                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(fareAmount = fare)
                        emitEvent(ArrvingDriverEvent.ShowToast("Fare accepted"))
                    }
                    is ApiResult.SessionExpired -> {
                        handleSessionExpired()
                    }
                    is ApiResult.Error -> {
                        emitEvent(ArrvingDriverEvent.ShowError(result.message))
                    }
                    is ApiResult.NetworkError -> {
                        emitEvent(ArrvingDriverEvent.ShowError("Network error"))
                    }
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Decline updated fare
     */
    fun declineUpdatedFare(rideId: Int, fare: String) {
        viewModelScope.launch(exceptionHandler) {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val result = repository.declinedUpdatedFare(rideId.toLong(), fare)

                when (result) {
                    is ApiResult.Success -> {
                        emitEvent(ArrvingDriverEvent.ShowToast("Fare declined"))
                    }
                    is ApiResult.SessionExpired -> {
                        handleSessionExpired()
                    }
                    is ApiResult.Error -> {
                        emitEvent(ArrvingDriverEvent.ShowError(result.message))
                    }
                    is ApiResult.NetworkError -> {
                        emitEvent(ArrvingDriverEvent.ShowError("Network error"))
                    }
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Update driver's custom fare
     */
    fun updateMyFare(fare: String) {
        viewModelScope.launch(exceptionHandler) {
            try {
                val engagementId = _uiState.value.engagementId
                if (engagementId.isEmpty()) {
                    emitEvent(ArrvingDriverEvent.ShowError("No active engagement"))
                    return@launch
                }

                _uiState.value = _uiState.value.copy(isLoading = true)
                val result = repository.updatedMyFare(engagementId, fare)

                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(fareAmount = fare)
                        emitEvent(ArrvingDriverEvent.ShowToast("Fare updated"))
                    }
                    is ApiResult.SessionExpired -> {
                        handleSessionExpired()
                    }
                    is ApiResult.Error -> {
                        emitEvent(ArrvingDriverEvent.ShowError(result.message))
                    }
                    is ApiResult.NetworkError -> {
                        emitEvent(ArrvingDriverEvent.ShowError("Network error"))
                    }
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Cancel ride request
     */
    fun cancelRequest(type: String = "") {
        viewModelScope.launch(exceptionHandler) {
            try {
                val sessionId = _uiState.value.sessionId
                if (sessionId.isEmpty()) {
                    emitEvent(ArrvingDriverEvent.ShowError("No active session"))
                    return@launch
                }

                _uiState.value = _uiState.value.copy(isLoading = true)
                val result = repository.cancelRequest(sessionId)

                when (result) {
                    is ApiResult.Success -> {
                        Preferences.save(context, Preferences.LAST_SESSION_DATA, "")
                        if (type == "BUTTON_CLICK") {
                            emitEvent(ArrvingDriverEvent.NavigateToHome())
                        }
                        emitEvent(ArrvingDriverEvent.ShowToast("Ride cancelled"))
                    }
                    is ApiResult.SessionExpired -> {
                        handleSessionExpired()
                    }
                    is ApiResult.Error -> {
                        emitEvent(ArrvingDriverEvent.ShowError(result.message))
                    }
                    is ApiResult.NetworkError -> {
                        emitEvent(ArrvingDriverEvent.ShowError("Network error"))
                    }
                }
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Update polyline on server
     */
    fun updatePolyLine(encodedPath: String) {
        viewModelScope.launch(exceptionHandler) {
            try {
                val engagementId = _uiState.value.engagementId
                if (engagementId.isEmpty()) {
                    return@launch
                }

                val result = repository.updatePolyLine(engagementId, encodedPath)

                when (result) {
                    is ApiResult.Success -> {
                        Log.d(TAG, "Polyline updated")
                    }
                    is ApiResult.SessionExpired -> {
                        handleSessionExpired()
                    }
                    is ApiResult.Error -> {
                        Log.w(TAG, "Error updating polyline: ${result.message}")
                    }
                    is ApiResult.NetworkError -> {
                        Log.w(TAG, "Network error updating polyline")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error updating polyline", e)
            }
        }
    }

    /**
     * Handle push notification events
     */
    fun handlePushEvent(flagValue: Int, messageJson: JSONObject) {
        try {
            when (flagValue) {
                PushFlags.UPDATE_FARE_REQUEST.ordinal -> {
                    // Fare update request from driver
                    val fare = messageJson.optString("fare", "")
                    if (fare.isNotEmpty()) {
                        _uiState.value = _uiState.value.copy(fareAmount = fare)
                        emitEvent(ArrvingDriverEvent.ShowToast("Fare updated"))
                    }
                }
                PushFlags.ACCEPTED_RIDE_OF_RIDE.ordinal -> {
                    // Ring-on-Ride accepted
                    emitEvent(ArrvingDriverEvent.RefreshLoginData)
                }
                PushFlags.CHAT_MSG.ordinal -> {
                    // Chat message received
                    _uiState.value = _uiState.value.copy(showChatBadge = true)
                }
                PushFlags.RIDE_REJECTED_BY_DRIVER.ordinal -> {
                    emitEvent(ArrvingDriverEvent.NavigateToHome())
                }
                PushFlags.DRIVER_ARRIVED.ordinal -> {
                    _uiState.value = _uiState.value.copy(currentStatus = EngagementStatus.ARRIVED.ordinal)
                    emitEvent(ArrvingDriverEvent.RefreshLoginData)
                }
                PushFlags.RIDE_STARTED.ordinal -> {
                    _uiState.value = _uiState.value.copy(currentStatus = EngagementStatus.STARTED.ordinal)
                    emitEvent(ArrvingDriverEvent.RefreshLoginData)
                }
                PushFlags.RIDE_ENDED.ordinal -> {
                    emitEvent(ArrvingDriverEvent.NavigateToRating)
                }
                else -> {
                    Log.d(TAG, "Unhandled push flag: $flagValue")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling push event", e)
        }
    }

    /**
     * Handle socket events
     */
    fun handleSocketEvent(flagValue: Int, messageJson: JSONObject) {
        try {
            when (flagValue) {
                304, 308 -> {
                    // ETA update from socket
                    try {
                        val eta = messageJson.optString("eta", "")
                        val latitude = messageJson.optDouble("latitude", 0.0)
                        val longitude = messageJson.optDouble("longitude", 0.0)

                        if (latitude != 0.0 && longitude != 0.0) {
                            _uiState.value = _uiState.value.copy(
                                driverLatitude = latitude,
                                driverLongitude = longitude,
                                driverEta = eta.toIntOrNull() ?: 0
                            )
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Error parsing ETA from socket", e)
                    }
                }
                else -> {
                    // Delegate to push handler for other events
                    handlePushEvent(flagValue, messageJson)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling socket event", e)
        }
    }

    /**
     * Update drop location
     */
    fun onDropLocationChanged(address: String, lat: Double, lng: Double) {
        _uiState.value = _uiState.value.copy(
            dropAddress = address,
            destinationLatitude = lat,
            destinationLongitude = lng
        )
    }

    /**
     * Start countdown timer for looking for driver
     */
    fun startLookingDriverTimer(sessionTimer: Int) {
        if (lookingDriverTimerJob?.isActive == true) {
            return
        }

        lookingDriverTimerJob = viewModelScope.launch(exceptionHandler) {
            var remainingSeconds = sessionTimer
            while (isActive && remainingSeconds > 0) {
                try {
                    // Timer countdown managed by Activity directly
                    delay(1000)
                    remainingSeconds--
                } catch (e: Exception) {
                    Log.e(TAG, "Error in looking driver timer", e)
                }
            }

            if (remainingSeconds <= 0) {
                emitEvent(ArrvingDriverEvent.NavigateToHome())
            }
        }
    }

    /**
     * Stop looking driver timer
     */
    fun stopLookingDriverTimer() {
        lookingDriverTimerJob?.cancel()
        lookingDriverTimerJob = null
    }

    /**
     * Emit UI event (non-suspend, uses trySend on buffered channel)
     */
    private fun emitEvent(event: ArrvingDriverEvent) {
        _events.trySend(event)
    }

    /**
     * Cleanup on ViewModel destruction
     */
    override fun onCleared() {
        stopEtaUpdates()
        stopWaitingTimeTimer()
        stopHourlyTimer()
        stopLookingDriverTimer()
        super.onCleared()
        Log.d(TAG, "ViewModel cleared")
    }
}
