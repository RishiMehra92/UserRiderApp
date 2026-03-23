package com.inride.client.presentation.arriving.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.core.common.Preferences
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.presentation.arriving.model.*
import com.inride.client.presentation.arriving.repository.ArrivingDriverRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Arriving Driver screen.
 * Manages ride state, ETA polling, API calls, and UI events.
 *
 * The Activity observes [uiState] for reactive UI updates
 * and [uiEvents] for one-shot navigation/dialog events.
 */
@HiltViewModel
class ArrivingDriverViewModel @Inject constructor(
    private val repository: ArrivingDriverRepository
) : ViewModel() {

    private val TAG = "ArrivingDriverVM"
    private val gson = Gson()

    // ─── State ──────────────────────────────────────────────────────────

    private val _uiState = MutableStateFlow(ArrivingUiState())
    val uiState: StateFlow<ArrivingUiState> = _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<ArrivingUiEvent>(extraBufferCapacity = 10)
    val uiEvents = _uiEvents.asSharedFlow()

    // ─── ETA Polling ────────────────────────────────────────────────────

    private var etaPollingJob: Job? = null
    private val ETA_POLL_INTERVAL = 10_000L // 10 seconds

    // ─── Initialization ─────────────────────────────────────────────────

    /**
     * Called from Activity.onCreate / onResume to load ride state
     * from persisted engagement data or session data.
     */
    fun loadRideState() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val engagementJson = repository.getLastEngagementJson()
            val sessionJson = repository.getSessionData()

            when {
                engagementJson.isNotBlank() -> {
                    try {
                        val engagement = gson.fromJson(engagementJson, LastEngagementInfo::class.java)
                        if (engagement != null) {
                            applyEngagementData(engagement)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to parse engagement data", e)
                    }
                }
                sessionJson.isNotBlank() -> {
                    // Waiting for driver assignment (session state)
                    _uiState.update {
                        it.copy(
                            ridePhase = RidePhase.WAITING_SESSION,
                            isLoading = false
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    /**
     * Parses a LastEngagementInfo object and updates the full UI state.
     */
    fun applyEngagementData(engagement: LastEngagementInfo) {
        val status = engagement.status ?: 0
        val phase = mapStatusToPhase(status)

        _uiState.update { state ->
            state.copy(
                ridePhase = phase,
                currentStatus = status,
                engagementId = engagement.engagementId?.toString() ?: "",
                isRideOnRide = status == 20,
                lastEngagementInfo = engagement,

                driverInfo = DriverUiInfo(
                    driverId = engagement.driverId?.toString() ?: "",
                    name = engagement.userName ?: "",
                    phoneNumber = engagement.phoneNo ?: "",
                    imageUrl = engagement.driverImage ?: "",
                    rating = engagement.rating?.toString() ?: "",
                    vehiclePlate = engagement.driverCarNo ?: "",
                    vehicleBrand = engagement.vehicle_brand ?: "",
                    vehicleModel = engagement.vehicle_model ?: "",
                    vehicleColor = engagement.vehicle_color ?: ""
                ),

                pickupLocation = parseLatLng(
                    engagement.pickupLatitude, engagement.pickupLongitude
                ),
                dropLocation = parseLatLng(
                    engagement.opDropLatitude, engagement.opDropLongitude
                ),
                driverLocation = parseLatLng(
                    engagement.currentLocationLatitude, engagement.currentLocationLongitude
                ),

                fareAmount = engagement.final_settled_fare ?: "",
                currency = engagement.currency ?: "",
                paymentDescription = engagement.payment_description ?: "",
                pickupAddress = engagement.pickupLocationAddress ?: "",
                dropAddress = engagement.dropLocationAddress ?: "",
                shareEncryptedId = engagement.encrypted ?: "",

                canCancel = status == 1 || status == 20,
                isLoading = false,

                companyInfo = if (engagement.driverFleet != null &&
                    !engagement.driverFleet?.fleet_name.isNullOrBlank()
                ) {
                    CompanyInfo(
                        name = engagement.driverFleet?.fleet_name ?: "",
                        licenseNumber = engagement.driverFleet?.commercial_reg_no ?: "",
                        rating = engagement.driverFleet?.company_rating ?: ""
                    )
                } else null,

                promoName = engagement.promotion ?: engagement.coupon ?: "",
                hasPromo = !engagement.promotion.isNullOrBlank() || !engagement.coupon.isNullOrBlank(),

                // Additional fields for Compose UI
                customerWarning = engagement.customer_ride_warning ?: "",
                showCustomerWarning = !engagement.customer_ride_warning.isNullOrBlank(),
                totalMessages = engagement.total_messages ?: 0,
                isSlotMatched = (engagement.slot_matched ?: 0) != 0,
                canEditDestination = status == 1,
                showDriverFinishingBanner = status == 20,
                emergencyNumber = repository.getPreference(Preferences.KEY_EMERGENCY)
            )
        }

        // Start ETA polling when driver is en route
        if (phase == RidePhase.ACCEPTED || phase == RidePhase.STARTED || phase == RidePhase.RIDE_ON_RIDE) {
            startEtaPolling()
        }
    }

    // ─── ETA Polling ────────────────────────────────────────────────────

    fun startEtaPolling() {
        stopEtaPolling()
        etaPollingJob = viewModelScope.launch {
            while (isActive) {
                fetchDriverETA()
                delay(ETA_POLL_INTERVAL)
            }
        }
    }

    fun stopEtaPolling() {
        etaPollingJob?.cancel()
        etaPollingJob = null
    }

    private suspend fun fetchDriverETA() {
        val state = _uiState.value
        if (state.engagementId.isBlank()) return

        val locale = repository.getPreference(Preferences.KEY_LANGUAGE)
        val lat = repository.getPreference(Preferences.KEY_LATITUDE)
        val lng = repository.getPreference(Preferences.KEY_LONGITUDE)

        repository.getDriverETA(state.engagementId, lat, lng, locale)
            .onSuccess { json ->
                parseEtaResponse(json)
            }
            .onFailure { e ->
                Log.e(TAG, "ETA fetch failed: ${e.message}")
            }
    }

    private fun parseEtaResponse(json: JsonObject) {
        try {
            val rideTime = json.get("ride_time")?.asString ?: ""
            val driverLat = json.get("start_latitude")?.asDouble
            val driverLng = json.get("start_longitude")?.asDouble
            val status = json.get("status")?.asInt

            val newDriverLocation = if (driverLat != null && driverLng != null) {
                LatLng(driverLat, driverLng)
            } else null

            _uiState.update { state ->
                state.copy(
                    etaMinutes = rideTime,
                    etaLabel = when (state.ridePhase) {
                        RidePhase.ACCEPTED -> "Arriving in $rideTime min"
                        RidePhase.STARTED -> "Reaching in $rideTime min"
                        RidePhase.RIDE_ON_RIDE -> "Arriving in $rideTime min"
                        else -> rideTime
                    },
                    previousDriverLocation = state.driverLocation,
                    driverLocation = newDriverLocation ?: state.driverLocation
                )
            }

            // Detect status mismatch → trigger refresh
            if (status != null && status != _uiState.value.currentStatus) {
                Log.d(TAG, "Status changed from ${_uiState.value.currentStatus} to $status")
                refreshSession()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse ETA response", e)
        }
    }

    // ─── Fare Management ────────────────────────────────────────────────

    fun acceptFareUpdate(fare: String) {
        viewModelScope.launch {
            repository.acceptUpdatedFare(_uiState.value.engagementId, fare)
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        _uiState.update { it.copy(fareAmount = fare) }
                        _uiEvents.emit(ArrivingUiEvent.ShowToast("Fare updated"))
                    }
                }
                .onFailure { e ->
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Failed to accept fare: ${e.message}"))
                }
        }
    }

    fun declineFareUpdate(fare: String) {
        viewModelScope.launch {
            repository.declineUpdatedFare(_uiState.value.engagementId, fare)
                .onSuccess { /* Dialog dismissed by Activity */ }
                .onFailure { e ->
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Failed to decline fare: ${e.message}"))
                }
        }
    }

    fun submitCustomFare(fare: String) {
        viewModelScope.launch {
            repository.updateMyFare(_uiState.value.engagementId, fare)
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        _uiEvents.emit(ArrivingUiEvent.ShowToast("Fare offer submitted"))
                    }
                }
                .onFailure { e ->
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Failed to submit fare: ${e.message}"))
                }
        }
    }

    // ─── Emergency ──────────────────────────────────────────────────────

    fun sendEmergencyAlert() {
        viewModelScope.launch {
            _uiState.update { it.copy(emergencyState = EmergencyState.CALLING) }

            repository.sendEmergencyAlert(_uiState.value.engagementId)
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        repository.savePreference(Preferences.KEY_EMERGENCY, "1")
                        _uiState.update { it.copy(emergencyState = EmergencyState.ACTIVE) }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(emergencyState = EmergencyState.IDLE) }
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Emergency alert failed"))
                }
        }
    }

    fun disableEmergencyAlert() {
        viewModelScope.launch {
            _uiState.update { it.copy(emergencyState = EmergencyState.DISABLING) }

            repository.disableEmergencyAlert(_uiState.value.engagementId)
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        repository.savePreference(Preferences.KEY_EMERGENCY, "0")
                        _uiState.update { it.copy(emergencyState = EmergencyState.IDLE) }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(emergencyState = EmergencyState.ACTIVE) }
                }
        }
    }

    // ─── Cancellation ───────────────────────────────────────────────────

    fun requestCancelRide() {
        _uiEvents.tryEmit(ArrivingUiEvent.ShowCancellationDialog)
    }

    fun confirmCancelRide(reason: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value

            val result = if (state.sessionId.isNotBlank()) {
                repository.cancelRideBid(state.sessionId, reason)
            } else {
                repository.cancelRide(state.engagementId, reason)
            }

            result
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        stopEtaPolling()
                        clearRideData()
                        _uiEvents.emit(ArrivingUiEvent.NavigateToHome())
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                        _uiEvents.emit(ArrivingUiEvent.ShowError("Cancellation failed"))
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Cancellation failed: ${e.message}"))
                }
        }
    }

    // ─── Session Refresh ────────────────────────────────────────────────

    fun refreshSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            _uiEvents.emit(ArrivingUiEvent.RefreshLoginSession)
        }
    }

    /**
     * Called from Activity after loginWithAccessToken succeeds.
     * Processes the response to update ride state.
     */
    fun handleLoginResponse(response: VerifyOTPResponse) {
        viewModelScope.launch {
            try {
                val data = response.data ?: return@launch
                val userStatus = data.userCurrentStatus

                when {
                    userStatus != null && userStatus.flag == 132 -> {
                        // Active engagement — convert verifyOTP model to LoginOtp model via JSON
                        val verifyEngagement = userStatus.lastEngagementInfo?.firstOrNull()
                        if (verifyEngagement != null) {
                            val engagementJson = gson.toJson(verifyEngagement)
                            repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, engagementJson)
                            val engagement = gson.fromJson(engagementJson, LastEngagementInfo::class.java)
                            applyEngagementData(engagement)
                        }
                    }
                    userStatus != null && (userStatus.flag == 402 || userStatus.flag == 105) -> {
                        // Session state (waiting for driver)
                        _uiState.update {
                            it.copy(
                                ridePhase = RidePhase.WAITING_SESSION,
                                sessionId = userStatus.sessionId?.toString() ?: "",
                                isRefreshing = false
                            )
                        }
                    }
                    userStatus != null && userStatus.flag == 134 -> {
                        // Ride complete → rating
                        val lastRideJson = gson.toJson(userStatus.lastRide)
                        repository.savePreference(Preferences.LAST_RIDE_DATA, lastRideJson)
                        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
                        stopEtaPolling()
                        _uiEvents.emit(ArrivingUiEvent.NavigateToRating(lastRideJson))
                    }
                    else -> {
                        // No active ride → go home
                        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
                        stopEtaPolling()
                        _uiEvents.emit(ArrivingUiEvent.NavigateToHome())
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to handle login response", e)
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    // ─── Socket Events ──────────────────────────────────────────────────

    /**
     * Process push notification event from EventBus.
     * Called from Activity's @Subscribe method.
     */
    fun handlePushEvent(flag: Int, data: Map<*, *>?) {
        viewModelScope.launch {
            when (flag) {
                304 -> {
                    // Fare update request
                    val newFare = data?.get("new_fare")?.toString() ?: ""
                    val currency = data?.get("currency")?.toString() ?: ""
                    _uiEvents.emit(ArrivingUiEvent.ShowFareUpdateDialog(newFare, currency))
                }
                600 -> {
                    // New chat message
                    _uiState.update { it.copy(hasUnreadChat = true) }
                }
                308 -> {
                    // Fare updated by driver
                    val updatedFare = data?.get("fare")?.toString() ?: ""
                    _uiState.update { it.copy(fareAmount = updatedFare) }
                }
                317, 319, 321 -> {
                    // Session expired or error → refresh
                    refreshSession()
                }
                2 -> {
                    // Driver rejected → refresh and go home
                    refreshSession()
                }
            }
        }
    }

    /**
     * Process real-time driver location update from socket.
     */
    fun handleDriverLocationUpdate(lat: Double, lng: Double, etaTime: String?) {
        _uiState.update { state ->
            state.copy(
                previousDriverLocation = state.driverLocation,
                driverLocation = LatLng(lat, lng),
                etaMinutes = etaTime ?: state.etaMinutes
            )
        }
    }

    // ─── Navigation Actions ─────────────────────────────────────────────

    fun onCallDriverClicked() {
        val phone = _uiState.value.driverInfo.phoneNumber
        if (phone.isNotBlank()) {
            _uiEvents.tryEmit(ArrivingUiEvent.OpenPhoneDialer(phone))
        }
    }

    fun onChatClicked() {
        _uiState.update { it.copy(hasUnreadChat = false) }
        _uiEvents.tryEmit(
            ArrivingUiEvent.NavigateToChat(_uiState.value.engagementId)
        )
    }

    fun onShareRideClicked() {
        val state = _uiState.value
        val shareText = buildShareText(state)
        _uiEvents.tryEmit(ArrivingUiEvent.ShareRideDetails(shareText))
    }

    fun clearChatNotification() {
        _uiState.update { it.copy(hasUnreadChat = false) }
    }

    // ─── Safety & Emergency Sheets ──────────────────────────────────────

    fun showSafetySheet() {
        _uiState.update { it.copy(showSafetySheet = true) }
    }

    fun dismissSafetySheet() {
        _uiState.update { it.copy(showSafetySheet = false) }
    }

    fun showEmergencySheet() {
        _uiState.update { it.copy(showEmergencySheet = true, showSafetySheet = false) }
    }

    fun dismissEmergencySheet() {
        _uiState.update { it.copy(showEmergencySheet = false) }
    }

    // ─── Internal Helpers ───────────────────────────────────────────────

    private fun mapStatusToPhase(status: Int): RidePhase = when (status) {
        1 -> RidePhase.ACCEPTED
        2 -> RidePhase.STARTED
        20 -> RidePhase.RIDE_ON_RIDE
        else -> RidePhase.UNKNOWN
    }

    private fun parseLatLng(lat: Any?, lng: Any?): LatLng? {
        val latitude = when (lat) {
            is Double -> lat
            is String -> lat.toDoubleOrNull()
            is Number -> lat.toDouble()
            else -> null
        }
        val longitude = when (lng) {
            is Double -> lng
            is String -> lng.toDoubleOrNull()
            is Number -> lng.toDouble()
            else -> null
        }
        return if (latitude != null && longitude != null) LatLng(latitude, longitude) else null
    }

    private fun clearRideData() {
        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
        repository.savePreference(Preferences.LAST_SESSION_DATA, "")
        repository.savePreference(Preferences.KEY_EMERGENCY, "0")
        _uiState.update { ArrivingUiState() }
    }

    private fun buildShareText(state: ArrivingUiState): String {
        return buildString {
            append("I'm on a ride with InRide\n")
            append("Driver: ${state.driverInfo.name}\n")
            append("Vehicle: ${state.driverInfo.vehiclePlate}\n")
            append("From: ${state.pickupAddress}\n")
            append("To: ${state.dropAddress}\n")
            if (state.shareEncryptedId.isNotBlank()) {
                append("Track: https://inride.com/track/${state.shareEncryptedId}")
            }
        }
    }

    // ─── Lifecycle ──────────────────────────────────────────────────────

    override fun onCleared() {
        super.onCleared()
        stopEtaPolling()
    }
}
