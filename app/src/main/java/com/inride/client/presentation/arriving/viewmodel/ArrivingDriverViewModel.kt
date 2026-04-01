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

        // Build initial ETA label from engagement data (same as old Java code)
        val initialEta = engagement.eta?.let { kotlin.math.ceil(it).toInt() } ?: 0
        val initialEtaLabel = if (initialEta > 0) {
            when (phase) {
                RidePhase.ACCEPTED -> "Arriving in $initialEta min"
                RidePhase.STARTED -> "Reaching in $initialEta min"
                RidePhase.RIDE_ON_RIDE -> "Arriving in $initialEta min"
                RidePhase.ARRIVED -> "Arrived at pickup"
                else -> ""
            }
        } else {
            when (phase) {
                RidePhase.ARRIVED -> "Arrived at pickup"
                else -> ""
            }
        }

        _uiState.update { state ->
            state.copy(
                ridePhase = phase,
                currentStatus = status,
                engagementId = engagement.engagementId?.toString() ?: "",
                isRideOnRide = status == 20,
                lastEngagementInfo = engagement,

                // Set initial ETA from engagement data
                etaMinutes = if (initialEta > 0) initialEta.toString() else "",
                etaLabel = initialEtaLabel,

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
                pickupAddress = resolveAddress(
                    engagement.pickupLocationAddress,
                    Preferences.KEY_SOURCE_NAME
                ),
                dropAddress = resolveAddress(
                    engagement.dropLocationAddress,
                    null
                ),
                shareEncryptedId = engagement.encrypted ?: "",

                canCancel = status == 1 || status == 14 || status == 20,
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

        // If pickup or drop address is still empty, reverse geocode from coordinates
        val currentState = _uiState.value
        if (currentState.pickupAddress.isBlank() && currentState.pickupLocation != null) {
            reverseGeocodeAndUpdate(
                currentState.pickupLocation,
                isPickup = true
            )
        }
        if (currentState.dropAddress.isBlank() && currentState.dropLocation != null) {
            reverseGeocodeAndUpdate(
                currentState.dropLocation,
                isPickup = false
            )
        }

        // Start ETA polling when driver is en route
        if (phase == RidePhase.ACCEPTED || phase == RidePhase.STARTED || phase == RidePhase.RIDE_ON_RIDE) {
            startEtaPolling()
        }
    }

    /**
     * Resolves an address from API data, falling back to SharedPreferences.
     * Filters out exact server placeholder strings like "No_PICKUP_ADDRESS".
     */
    private fun resolveAddress(apiAddress: String?, prefsKey: String?): String {
        // 1. Use API address if non-blank and not a server placeholder
        if (!apiAddress.isNullOrBlank() && apiAddress != "null" && !isServerPlaceholder(apiAddress)) {
            return apiAddress
        }

        // 2. Fallback to SharedPreferences
        if (prefsKey != null) {
            val fromPrefs = repository.getPreference(prefsKey)
            if (fromPrefs.isNotBlank() && fromPrefs != "null" && !isServerPlaceholder(fromPrefs)) {
                return fromPrefs
            }
        }

        // 3. Return empty — caller will trigger reverse geocode if coordinates exist
        return ""
    }

    /**
     * Checks for exact server placeholder strings only.
     * These are specific patterns the backend sends when no address is set.
     * Intentionally narrow to avoid rejecting real addresses.
     */
    private fun isServerPlaceholder(address: String): Boolean {
        val upper = address.trim().uppercase()
        return upper == "NO_PICKUP_ADDRESS" ||
                upper == "NO_DROP_ADDRESS" ||
                upper == "NO_DESTINATION_ADDRESS" ||
                upper == "NOT_AVAILABLE" ||
                upper == "N/A"
    }

    /**
     * Reverse geocodes a LatLng and updates the pickup or drop address in UI state.
     */
    private fun reverseGeocodeAndUpdate(location: LatLng, isPickup: Boolean) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val address = com.inride.client.core.util.AddressUtil.fetchAddressSync(
                    location.latitude, location.longitude
                )
                if (address.isNotBlank()) {
                    _uiState.update { state ->
                        if (isPickup) state.copy(pickupAddress = address)
                        else state.copy(dropAddress = address)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "reverseGeocodeAndUpdate failed", e)
            }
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
            val driverLat = json.get("start_latitude")?.asDouble
            val driverLng = json.get("start_longitude")?.asDouble
            val status = json.get("status")?.asInt

            // Parse ride_time as Double and ceil, same as old Java code
            val rideTimeRaw = json.get("ride_time")?.asDouble ?: 0.0
            val rideTimeMinutes = kotlin.math.ceil(rideTimeRaw).toInt()

            val newDriverLocation = if (driverLat != null && driverLng != null) {
                LatLng(driverLat, driverLng)
            } else null

            _uiState.update { state ->
                // Only update ETA label if we got a valid time (> 0)
                val updatedEtaMinutes = if (rideTimeMinutes > 0) rideTimeMinutes.toString() else state.etaMinutes
                val updatedEtaLabel = if (rideTimeMinutes > 0) {
                    when (state.ridePhase) {
                        RidePhase.ACCEPTED -> "Arriving in $rideTimeMinutes min"
                        RidePhase.STARTED -> "Reaching in $rideTimeMinutes min"
                        RidePhase.RIDE_ON_RIDE -> "Arriving in $rideTimeMinutes min"
                        else -> rideTimeMinutes.toString()
                    }
                } else {
                    state.etaLabel // Keep existing label
                }

                state.copy(
                    etaMinutes = updatedEtaMinutes,
                    etaLabel = updatedEtaLabel,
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

    // ─── Pickup Location Update ────────────────────────────────────────

    /**
     * Checks if moving the pickup location results in a fare change.
     * Calls UpdateLocationAPI with is_confirm = false.
     */
    fun checkFareForPickupUpdate(lat: Double, lng: Double, address: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val params = HashMap<String, String>().apply {
                put("access_token", repository.getPreference(Preferences.ACCESS_TOKEN))
                put("latitude", repository.getPreference(Preferences.KEY_LATITUDE))
                put("longitude", repository.getPreference(Preferences.KEY_LONGITUDE))
                put("new_location_latitude", lat.toString())
                put("new_location_longitude", lng.toString())
                put("update_location_name", address)
                put("engagement_id", _uiState.value.engagementId)
            }

            repository.updateLocationAPI(params)
                .onSuccess { json ->
                    _uiState.update { it.copy(isLoading = false) }
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        val data = json.getAsJsonObject("data")
                        val newFare = data?.get("newFare")?.asString ?: ""
                        val oldFare = data?.get("old_fare")?.asString ?: ""
                        
                        // Signal Activity to show the fare update dialog
                        _uiEvents.emit(ArrivingUiEvent.ShowPickupFareUpdateDialog(
                            lat, lng, address, newFare, oldFare
                        ))
                    } else {
                        val msg = json.get("message")?.asString ?: "Update failed"
                        _uiEvents.emit(ArrivingUiEvent.ShowError(msg))
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Update failed: ${e.message}"))
                }
        }
    }

    /**
     * Confirms the pickup location update after user approval.
     * Calls UpdateLocationAPI with is_confirm = true.
     */
    fun confirmPickupUpdate(lat: Double, lng: Double, address: String, newFare: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val params = HashMap<String, String>().apply {
                put("access_token", repository.getPreference(Preferences.ACCESS_TOKEN))
                put("latitude", repository.getPreference(Preferences.KEY_LATITUDE))
                put("longitude", repository.getPreference(Preferences.KEY_LONGITUDE))
                put("new_location_latitude", lat.toString())
                put("new_location_longitude", lng.toString())
                put("update_location_name", address)
                put("engagement_id", _uiState.value.engagementId)
                put("is_confirm", "true")
                put("new_fare", newFare)
            }

            repository.updateLocationAPI(params)
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        // Persist new location locally so it survives app restarts and session refreshes
                        repository.savePreference(Preferences.KEY_SOURCE_NAME, address)
                        repository.savePreference(Preferences.KEY_LATITUDE, lat.toString())
                        repository.savePreference(Preferences.KEY_LONGITUDE, lng.toString())

                        // Update local StateFlow immediately for responsive UI
                        _uiState.update { it.copy(
                            pickupAddress = address,
                            pickupLocation = LatLng(lat, lng),
                            fareAmount = newFare
                        )}

                        // Success -> Refresh the entire ride state to reflect changes from server
                        refreshSession()
                        _uiEvents.emit(ArrivingUiEvent.ShowToast("Pickup location updated"))
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                        val msg = json.get("message")?.asString ?: "Confirmation failed"
                        _uiEvents.emit(ArrivingUiEvent.ShowError(msg))
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Confirmation failed: ${e.message}"))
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
        1 -> RidePhase.ACCEPTED      // Driver accepted, heading to pickup
        14 -> RidePhase.ARRIVED      // Driver at pickup, waiting for customer
        2 -> RidePhase.STARTED       // Ride in progress
        20 -> RidePhase.RIDE_ON_RIDE // Current ride done, next pickup queued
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

    // ─── Address updates from Activity results ──────────────────────────

    fun updatePickupAddress(address: String) {
        _uiState.update { it.copy(pickupAddress = address) }
    }

    fun updateDropAddress(address: String) {
        _uiState.update { it.copy(dropAddress = address) }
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

