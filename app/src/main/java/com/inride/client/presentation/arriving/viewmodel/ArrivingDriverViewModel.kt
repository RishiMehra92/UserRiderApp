package com.inride.client.presentation.arriving.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.PushFlags
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.LoginOtp.LastRide
import com.inride.client.domain.models.LoginOtp.DriverInfo
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.presentation.arriving.model.*
import com.inride.client.presentation.arriving.util.PlateMapper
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
    private val logger = AppLogger.create<ArrivingDriverViewModel>()
    private val gson = Gson()

    // ─── State ──────────────────────────────────────────────────────────

    private val _uiState = MutableStateFlow(ArrivingUiState())
    val uiState: StateFlow<ArrivingUiState> = _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<ArrivingUiEvent>(extraBufferCapacity = 10)
    val uiEvents = _uiEvents.asSharedFlow()

    // ─── ETA Polling ────────────────────────────────────────────────────

    private var etaPollingJob: Job? = null
    private val ETA_POLL_INTERVAL = 10_000L // 10 seconds for REST fallback
    private val LIVE_LOCATION_FRESH_WINDOW_MS = 30_000L
    // If driver moved more than this since last known position, treat it as a background-resume jump.
    // Snap the marker immediately instead of slowly animating across the map.
    private val LARGE_JUMP_THRESHOLD_METERS = 150.0
    private var latestUserLocation: LatLng? = null
    private var latestUserLocationAtMs: Long = 0L
    private var latestUserLocationSource: String = "none"

    // ─── Waiting Timer ─────────────────────────────────────────────────

    private var waitingTimerJob: Job? = null

    // ─── Looking-for-Driver Timer (WAITING_SESSION) ────────────────────
    // Wall-clock anchored countdown driven by sessionRequestTime.
    // Persists across app kills via KEY_LOOKING_EXPIRY_MS / KEY_LOOKING_DURATION_SEC.

    private var lookingTimerJob: Job? = null

    /**
     * True once the client-side looking timer has ticked down to 0.
     * While this is true the timer shows 0:00 / full progress bar but the
     * "unfortunately" dialog is suppressed until the server explicitly
     * returns flag 131 (no driver found).  Cleared in stopLookingTimer().
     */
    private var lookingTimerExpiredLocally = false

    /** Polls get_current_user_status every SESSION_POLL_INTERVAL_MS while in WAITING_SESSION. */
    private var sessionPollingJob: Job? = null
    private val SESSION_POLL_INTERVAL_MS = 6_000L

    /** Polls get_current_user_status every REALLOCATION_POLL_INTERVAL_MS while isReallocating. */
    private var reallocationPollingJob: Job? = null
    private val REALLOCATION_POLL_INTERVAL_MS = 3_000L

    /**
     * Set to true when loadRideState() restores a session after app kill.
     * Cleared after the first handleLoginResponse() call.
     * Used to decide: restore-path unknown flag → go home; live-polling unknown flag → show dialog.
     */
    private var isRestoringFromKill = false

    // ─── Failover & Retry Logic ──────────────────────────────────────────
    private var lastSocketUpdateTime: Long = 0
    private var failoverWatchdogJob: Job? = null
    private val SOCKET_WATCHDOG_TIMEOUT = 15_000L // 15 seconds

    private var callbackTimerJob: Job? = null
    private var currentTrackingId: String? = null

    // ─── Destination Update Fare State ───
    private var lastConfirmedFare: String? = null
    private var lastConfirmedDestinationTimeMs: Long = 0L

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
                    val reallocExpiryCheck = repository.getPreference(Preferences.KEY_REALLOCATION_EXPIRY_MS).toLongOrNull() ?: 0L
                    val reallocDurCheck = repository.getPreference(Preferences.KEY_REALLOCATION_DURATION_SEC).toIntOrNull() ?: 0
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
                    // Waiting for driver assignment (session state).
                    // Try to restore sessionRequestTime from the persisted session JSON so
                    // we can resume the wall-clock countdown after an app kill.
                    val reallocExpiryCheck = repository.getPreference(Preferences.KEY_REALLOCATION_EXPIRY_MS).toLongOrNull() ?: 0L
                    val reallocDurCheck = repository.getPreference(Preferences.KEY_REALLOCATION_DURATION_SEC).toIntOrNull() ?: 0
                    isRestoringFromKill = true   // first API response after restore → go home if session gone
                    var restoredDuration = 0
                    try {
                        val sessionStatus = gson.fromJson(sessionJson, com.inride.client.domain.models.RideResponse.RideStatusResponse::class.java)
                        restoredDuration = sessionStatus?.sessionRequestTime ?: sessionStatus?.sessionTimer ?: 0
                        Log.i(TAG, "LOOKING_TIMER: loadRideState — sessionJson present, sessionRequestTime=$restoredDuration")
                    } catch (e: Exception) {
                        Log.e(TAG, "LOOKING_TIMER: loadRideState — failed to parse sessionJson", e)
                    }
                    _uiState.update {
                        it.copy(
                            ridePhase = RidePhase.WAITING_SESSION,
                            lookingTotalSeconds = restoredDuration,
                            isLoading = false
                        )
                    }
                    // Restore the countdown from wall-clock expiry persisted before the kill
                    restoreLookingTimerIfActive()
                    // Poll immediately so we pick up any flag changes that happened while the app was killed
                    startSessionPolling()
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }

            // Restore callback timer if active
            val callbackExpiry = repository.getPreference(Preferences.KEY_CALLBACK_REQUEST_TIME).toLongOrNull() ?: 0L
            if (callbackExpiry > System.currentTimeMillis()) {
                startCallbackTimer(callbackExpiry)
            }
        }
    }

    /**
     * Parses a LastEngagementInfo object and updates the full UI state.
     */
    fun applyEngagementData(engagement: LastEngagementInfo) {
        val status = engagement.status ?: 0
        val phase = mapStatusToPhase(status)

        // RIDE STATE GUARD: Ensure active rides have highest priority
        val isArrivingOrActive = phase == RidePhase.ACCEPTED || phase == RidePhase.STARTED || phase == RidePhase.RIDE_ON_RIDE || phase == RidePhase.ARRIVED
        if (isArrivingOrActive) {
            Log.i("RIDE_STATE_GUARD", "ui_state_change_requested: from_state=${_uiState.value.ridePhase} to_state=$phase requested_by=applyEngagementData")
            if (_uiState.value.retryInProgress) {
                Log.i("ARRIVING_FLOW", "arriving_state_requested")
                _uiState.update { it.copy(retryInProgress = false, isReallocating = false) }
                reallocationTimerJob?.cancel()
                stopReallocationPolling()
                Log.i("ARRIVING_FLOW", "arriving_state_applied: clearing retry and reallocation")
                Log.i("ARRIVING_FLOW", "arriving_blocks_reallocation")
                Log.i("ARRIVING_FLOW", "active_engagement_confirmed: ${engagement.engagementId}")
                Log.i("ARRIVING_FLOW", "active_driver_confirmed: ${engagement.driverId}")
            }
        }

        // Build initial ETA label from engagement data
        val rawEta = engagement.eta?.let { kotlin.math.ceil(it).toInt() } ?: 0
        val initialEta = if (rawEta <= 0) 1 else rawEta
        val initialEtaLabel = getLocalizedEtaLabel(phase, initialEta)
        
        val wasReallocating = _uiState.value.isReallocating

        _uiState.update { state ->
            val currentDriverInfo = state.driverInfo
            val currentLang = repository.getPreference(Preferences.KEY_LANGUAGE) ?: "en"
            val isArabic = currentLang == "ar"

            // ─── Restore missing local variables for calculations ───
            val hasExistingEta = state.etaMinutes.isNotBlank()
                    && state.etaMinutes != "0" && state.etaMinutes != "1"
            val engagementEtaIsStale = rawEta <= 0
            val keepExistingEta = hasExistingEta && engagementEtaIsStale

            val currentDriverLocation = state.driverLocation
            val rawDriverLocation = parseLatLng(
                engagement.currentLocationLatitude,
                engagement.currentLocationLongitude
            )
            val resolvedDriverLocation = if (rawDriverLocation != null && currentDriverLocation != null) {
                val threshold = getMovementThreshold()
                if (isTinyMovement(currentDriverLocation, rawDriverLocation, threshold)) {
                    currentDriverLocation
                } else {
                    rawDriverLocation
                }
            } else {
                rawDriverLocation ?: currentDriverLocation
            }
            val driverLocationChanged = rawDriverLocation != null &&
                currentDriverLocation != null &&
                resolvedDriverLocation != currentDriverLocation
            // ────────────────────────────────────────────────────────

            // HYDRATION_LOG: Detect if we are about to overwrite valid data with nulls (common in partial socket payloads)
            val isHydrateRequired = engagement.vehicleNo.isNullOrBlank() && currentDriverInfo.vehiclePlate.isNotBlank()
            if (isHydrateRequired) {
                logger.w("ACTIVE_RIDE_HYDRATE_REQUIRED: Socket/Refresh payload for engagement ${engagement.engagementId} is partial. Merging existing driver/vehicle details.")
            }

            // 1. Merge Driver & Vehicle Details
            val mergedDriverInfo = currentDriverInfo.copy(
                driverId = engagement.driverId?.toString() ?: currentDriverInfo.driverId,
                name = engagement.driverName?.takeIf { it.isNotBlank() && it != "null" } 
                    ?: engagement.userName?.takeIf { it.isNotBlank() && it != "null" } 
                    ?: currentDriverInfo.name,
                phoneNumber = engagement.phoneNo?.takeIf { it.isNotBlank() && it != "null" } ?: currentDriverInfo.phoneNumber,
                // Fallback: userImage (driver photo) -> driverImage -> current state
                imageUrl = (engagement.userImage?.takeIf { it.isNotBlank() && it != "null" }
                    ?: engagement.driverImage?.takeIf { it.isNotBlank() && it != "null" })
                    ?: currentDriverInfo.imageUrl,
                rating = engagement.rating?.toString()?.takeIf { it.isNotBlank() && it != "null" } ?: currentDriverInfo.rating,
                
                // Plate & Vehicle
                vehiclePlate = PlateMapper.getPlainPlateString(
                    ps = engagement.plateStructure,
                    fallback = engagement.vehicleNo ?: engagement.driverCarNo ?: "",
                    isArabic = isArabic
                ).takeIf { it.isNotBlank() && it != "null" } ?: currentDriverInfo.vehiclePlate,
                
                showSimpleVehiclePlate = if (engagement.plateNumberIds != null) true else currentDriverInfo.showSimpleVehiclePlate,
                vehicleBrand = engagement.vehicle_brand?.takeIf { it.isNotBlank() && it != "null" } ?: currentDriverInfo.vehicleBrand,
                vehicleModel = engagement.vehicle_model?.takeIf { it.isNotBlank() && it != "null" } ?: currentDriverInfo.vehicleModel,
                vehicleColor = engagement.vehicle_color?.takeIf { it.isNotBlank() && it != "null" } ?: currentDriverInfo.vehicleColor,
                carImageUrl = engagement.driverCarImage?.takeIf { it.isNotBlank() && it != "null" } ?: currentDriverInfo.carImageUrl,
                markerIcon = engagement.markerIcon?.takeIf { it.isNotBlank() && it != "null" } ?: currentDriverInfo.markerIcon,
                plateStructure = engagement.plateStructure?.takeIf { 
                    PlateMapper.shouldShowStructuredPlate(it) 
                } ?: currentDriverInfo.plateStructure
            )

            // 2. Merge Addresses
            val overrideEngagementId = repository.getPreference("UPDATED_PICKUP_ENGAGEMENT_ID")
            val engagementStr = engagement.engagementId?.toString()
            val useOverride = overrideEngagementId != null && overrideEngagementId == engagementStr

            val resolvedPickup = if (useOverride) {
                repository.getPreference(Preferences.KEY_SOURCE_NAME)?.takeIf { it.isNotBlank() } 
                    ?: engagement.pickupLocationAddress ?: ""
            } else {
                resolveAddress(engagement.pickupLocationAddress, Preferences.KEY_SOURCE_NAME)
            }
            
            val resolvedDrop = resolveAddress(
                engagement.dropLocationAddress,
                Preferences.KEY_DESTINATION_NAME
            )

            val finalPickupLat = if (useOverride) {
                repository.getPreference("UPDATED_PICKUP_LAT")?.toDoubleOrNull() ?: engagement.pickupLatitude
            } else {
                engagement.pickupLatitude
            }

            val finalPickupLng = if (useOverride) {
                repository.getPreference("UPDATED_PICKUP_LNG")?.toDoubleOrNull() ?: engagement.pickupLongitude
            } else {
                engagement.pickupLongitude
            }
            val newPickup = parseLatLng(finalPickupLat, finalPickupLng)

            state.copy(
                ridePhase = phase,
                currentStatus = status,
                engagementId = engagementStr?.takeIf { it.isNotBlank() && it != "null" } ?: state.engagementId,
                isRideOnRide = status == 20,
                isRor = engagement.isRor ?: 0,
                activeTargetLocation = parseLatLng(engagement.activeTargetLatitude, engagement.activeTargetLongitude),
                activeRideStatus = engagement.activeRideStatus ?: 0,
                // Only treat this as an active ROR when the server actually sent valid
                // active-target coordinates. If the coordinates are missing it means the
                // driver has already finished the previous ride and the ROR phase is over.
                // However, if status is explicitly 20 (ROR_ACCEPTED), we are definitely in ROR mode.
                isRideOnRideActive = status == 20 || ((engagement.isRor ?: 0) == 1
                    && engagement.activeTargetLatitude != null
                    && engagement.activeTargetLatitude != 0.0
                    && engagement.activeTargetLongitude != null
                    && engagement.activeTargetLongitude != 0.0),
                lastEngagementInfo = engagement,

                // Only update ETA from engagement if it's a real value,
                // otherwise keep the fresh ETA from polling/socket
                etaMinutes = if (keepExistingEta) state.etaMinutes else initialEta.toString(),
                etaLabel = if (keepExistingEta) state.etaLabel else initialEtaLabel,

                driverInfo = mergedDriverInfo,

                pickupLocation = newPickup ?: state.pickupLocation ?: parseLatLng(
                    repository.getPreference(Preferences.KEY_SOURCE_LAT).toDoubleOrNull(),
                    repository.getPreference(Preferences.KEY_SOURCE_LONG).toDoubleOrNull()
                ),
                initialPickupLocation = state.initialPickupLocation ?: newPickup ?: parseLatLng(
                    repository.getPreference(Preferences.KEY_SOURCE_LAT).toDoubleOrNull(),
                    repository.getPreference(Preferences.KEY_SOURCE_LONG).toDoubleOrNull()
                ),
                dropLocation = parseLatLng(
                    engagement.opDropLatitude, engagement.opDropLongitude
                ) ?: state.dropLocation ?: parseLatLng(
                    repository.getPreference(Preferences.KEY_DESTINATION_LAT).toDoubleOrNull(),
                    repository.getPreference(Preferences.KEY_DESTINATION_LONG).toDoubleOrNull()
                ),
                
                previousDriverLocation = if (driverLocationChanged) currentDriverLocation else state.previousDriverLocation,
                driverLocation = resolvedDriverLocation,
                
                // HYDRATION_LOG: Prevent overwriting locally confirmed new fare with stale API responses
                // right after a destination update. Ignore API fare if it differs within 30s of confirmation.
                fareAmount = run {
                    val engagementFare = engagement.final_settled_fare?.takeIf { it.isNotBlank() && it != "null" }
                    val timeSinceConfirm = System.currentTimeMillis() - lastConfirmedDestinationTimeMs
                    if (lastConfirmedFare != null && timeSinceConfirm < 30_000 && engagementFare != lastConfirmedFare) {
                        logger.w("ACTIVE_RIDE_FARE_STALE: Keeping confirmed fare $lastConfirmedFare over stale API fare $engagementFare")
                        lastConfirmedFare ?: state.fareAmount
                    } else {
                        engagementFare ?: state.fareAmount
                    }
                },
                currency = engagement.currency?.takeIf { it.isNotBlank() && it != "null" } ?: state.currency,
                paymentDescription = engagement.payment_description?.takeIf { it.isNotBlank() && it != "null" } ?: state.paymentDescription,
                pickupAddress = resolvedPickup.ifBlank { state.pickupAddress },
                dropAddress = resolvedDrop.ifBlank { state.dropAddress },
                shareEncryptedId = engagement.encrypted?.takeIf { it.isNotBlank() && it != "null" } ?: state.shareEncryptedId,

                canCancel = status == 1 || status == 14 || status == 20 || phase == RidePhase.REALLOCATING || state.isReallocating,
                isLoading = false,

                companyInfo = if (engagement.driverFleet != null &&
                    !engagement.driverFleet?.fleet_name.isNullOrBlank()
                ) {
                    CompanyInfo(
                        name = engagement.driverFleet?.fleet_name ?: "",
                        licenseNumber = engagement.driverFleet?.commercial_reg_no ?: "",
                        rating = engagement.driverFleet?.company_rating ?: ""
                    )
                } else state.companyInfo,

                promoName = (engagement.promotion ?: engagement.coupon ?: "").takeIf { it.isNotBlank() } ?: state.promoName,
                hasPromo = !engagement.promotion.isNullOrBlank() || !engagement.coupon.isNullOrBlank() || state.hasPromo,

                customerWarning = engagement.customer_ride_warning?.takeIf { it.isNotBlank() } ?: state.customerWarning,
                showCustomerWarning = (engagement.customer_ride_warning?.isNotBlank() ?: false) || state.showCustomerWarning,
                totalMessages = engagement.total_messages ?: state.totalMessages,
                isSlotMatched = if (engagement.slot_matched != null) (engagement.slot_matched ?: 0) != 0 else state.isSlotMatched,
                canEditDestination = status == 1 || status == 14 || status == 2,
                // Banner only shows when ROR is truly active (coordinates present)
                showDriverFinishingBanner = status == 20 || ((engagement.isRor ?: 0) == 1
                    && engagement.activeTargetLatitude != null
                    && engagement.activeTargetLatitude != 0.0
                    && engagement.activeTargetLongitude != null
                    && engagement.activeTargetLongitude != 0.0),
                emergencyState = if (repository.getPreference(Preferences.KEY_EMERGENCY) == "1") EmergencyState.ACTIVE else state.emergencyState,
                emergencyNumber = repository.getPreference(Preferences.CusetomerSupportNumber).takeIf { it.isNotBlank() } ?: state.emergencyNumber
            )
        }

        // ── Sync vehicle info cache for call screens ────────────────────────────
        // After the state update, push the merged driver info into MyApplication so
        // that CallSocketManager and GCMIntentService can show the correct vehicle
        // info on incoming call screens without needing to re-parse LAST_ENGAGEMENT_DATA.
        val updatedInfo = _uiState.value.driverInfo
        val brandModel = buildString {
            if (updatedInfo.vehicleBrand.isNotBlank()) append(updatedInfo.vehicleBrand)
            if (updatedInfo.vehicleModel.isNotBlank()) {
                if (isNotBlank()) append(" ")
                append(updatedInfo.vehicleModel)
            }
        }.trim().takeIf { it.isNotBlank() } ?: updatedInfo.vehicleModel
        com.inride.client.core.util.MyApplication.currentRideCarModel = brandModel
        com.inride.client.core.util.MyApplication.currentRideCarColor = updatedInfo.vehicleColor
        com.inride.client.core.util.MyApplication.currentRideLicensePlate = updatedInfo.vehiclePlate
        com.inride.client.core.util.MyApplication.currentRideDriverName = updatedInfo.name
        com.inride.client.core.util.MyApplication.currentRideDriverImage = updatedInfo.imageUrl
        Log.d("VehicleCallLog", "[ArrivingDriverViewModel] Cache updated \u2192 model='$brandModel' color='${updatedInfo.vehicleColor}' plate='${updatedInfo.vehiclePlate}' brand='${updatedInfo.vehicleBrand}' rawModel='${updatedInfo.vehicleModel}'")

        val newEngagementId = engagement.engagementId?.toString()
        val isNewEngagement = newEngagementId != null && newEngagementId != reallocationOldEngagementId && newEngagementId.isNotBlank() && newEngagementId != "null"
        val driverAvailable = engagement.driverId != null && engagement.driverId != 0

        // Only end reallocation when BOTH a new engagement AND a driver are confirmed.
        // Using || was causing stale old-driver data (same engagement, driverAvailable=true) to
        // cancel the timer — the server still returns the cancelled driver's engagement for several
        // seconds after cancellation, which would falsely trigger this block.
        if (wasReallocating && isNewEngagement && driverAvailable) {
                        _uiState.update { it.copy(isReallocating = false) }
            reallocationTimerJob?.cancel()
            stopReallocationPolling()
            repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
            repository.savePreference(Preferences.KEY_REALLOCATION_DURATION_SEC, "0")

            // Reconnect sockets immediately
            val context = MyApplication.getInstance()
            MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.connectSocket(context)
            MyApplication.REF_SMART_APPLICATION?.getSocketManager()?.connectSocket(context)
            
            // Resume ETA polling and restore normal arriving flow
            startEtaPolling()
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

        // Start ETA polling when driver is en route or at pickup
        if (phase == RidePhase.ACCEPTED || phase == RidePhase.STARTED || phase == RidePhase.RIDE_ON_RIDE || phase == RidePhase.ARRIVED) {
            // Driver assigned — stop the looking-for-driver countdown
            Log.d(TAG, "LOOKING_TIMER: driver assigned (phase=$phase) → stopping looking timer and clearing dialogs")
            stopLookingTimer()
            _uiState.update { it.copy(
                showLookingTimeoutDialog = false,
                showReallocationTimeoutDialog = false
            ) }
            startDriverTrackingForRide(
                engagementId = engagement.engagementId?.toString() ?: "",
                driverId = engagement.driverId?.toString() ?: "",
                rideStatus = status,
                source = "apply_engagement_data"
            )
        }

        // Start waiting timer when driver has arrived at pickup
        if (phase == RidePhase.ARRIVED) {
            startWaitingTimer(engagement)
        } else {
            stopWaitingTimer()
            repository.savePreference(Preferences.RIDE_ARRIVED_TIME, "") // Clear local arrival time
            _uiState.update { it.copy(waitingTimeInfo = WaitingTimeInfo()) }
        }
    }

    /**
     * Resolves an address from API data, falling back to SharedPreferences.
     * Filters out exact server placeholder strings like "No_PICKUP_ADDRESS".
     */
    private fun resolveAddress(apiAddress: String?, prefsKey: String?): String {
        // 1. Use API address if non-blank and not a server placeholder
        if (!apiAddress.isNullOrBlank() && apiAddress != "null" && !AddressUtil.isServerPlaceholder(apiAddress)) {
            return apiAddress
        }

        // 2. Fallback to SharedPreferences
        if (prefsKey != null) {
            val fromPrefs = repository.getPreference(prefsKey)
            if (fromPrefs.isNotBlank() && fromPrefs != "null" && !AddressUtil.isServerPlaceholder(fromPrefs)) {
                return fromPrefs
            }
        }

        // 3. Return empty — caller will trigger reverse geocode if coordinates exist
        return ""
    }

    /**
     * Reverse geocodes a LatLng and updates the pickup or drop address in UI state.
     */
    private fun reverseGeocodeAndUpdate(location: LatLng, isPickup: Boolean) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val address = com.inride.client.core.util.AddressUtil.fetchAddressAsync(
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

    // ─── Waiting Timer ───────────────────────────────────────────────────

    /**
     * Starts the free/paid waiting timer when driver has ARRIVED at pickup.
     *
     * Uses [arrived_at] timestamp from engagement + [cancelThresholdTime]
     * (in minutes) to calculate free waiting countdown. Once free time expires,
     * switches to paid waiting count-up.
     */
    private fun startWaitingTimer(engagement: LastEngagementInfo) {
        waitingTimerJob?.cancel()

        val arrivedAtStr = engagement.arrived_at
        // 1. Determine free waiting duration from backend
        // (Use driverWaitTimeAfterArrival as priority, fallback to cancelThresholdTime)
        val fareDetails = engagement.fareDetails
        val freeMinutes = fareDetails?.driverWaitTimeAfterArrival 
            ?: fareDetails?.cancelThresholdTime 
            ?: 3
        val freeMillis = freeMinutes * 60 * 1000L

        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ENGLISH)
        val now = System.currentTimeMillis()

        Log.d(TAG, "startWaitingTimer: server arrivedAtStr=$arrivedAtStr")

        // 2. Determine arrival timestamp (Local Persisted vs Server vs Current)
        var arrivedAtMillis: Long = 0L

        // Priority 1: Use locally persisted "first seen" arrival time (most reliable for local countdown)
        val savedArrivedAt = repository.getPreference(Preferences.RIDE_ARRIVED_TIME)
        if (savedArrivedAt.isNotBlank()) {
            try {
                arrivedAtMillis = sdf.parse(savedArrivedAt)?.time ?: 0L
                if (arrivedAtMillis > 0) {
                    Log.d(TAG, "startWaitingTimer: Using locally saved arrival time: $savedArrivedAt")
                }
            } catch (e: Exception) {
                Log.e(TAG, "startWaitingTimer: Failed to parse saved arrival time=$savedArrivedAt", e)
            }
        }

        if (arrivedAtMillis <= 0L && !arrivedAtStr.isNullOrBlank() && arrivedAtStr != "0000-00-00 00:00:00") {
            // Priority 2: Use server provided timestamp if no local time exists
            try {
                arrivedAtMillis = sdf.parse(arrivedAtStr)?.time ?: 0L
                if (arrivedAtMillis > 0) {
                    Log.d(TAG, "startWaitingTimer: Using server provided arrival time: $arrivedAtStr")
                    // Save it to keep persistence
                    repository.savePreference(Preferences.RIDE_ARRIVED_TIME, arrivedAtStr)
                }
            } catch (e: Exception) {
                Log.e(TAG, "startWaitingTimer: Failed to parse arrived_at=$arrivedAtStr", e)
            }
        }

        if (arrivedAtMillis <= 0L) {
            // Priority 3: First time seeing 'ARRIVED' status — save current time
            arrivedAtMillis = now
            val nowStr = sdf.format(java.util.Date(now))
            repository.savePreference(Preferences.RIDE_ARRIVED_TIME, nowStr)
            Log.i(TAG, "startWaitingTimer: Missing server timestamp. Marking arrival locally at $nowStr")
        }

        waitingTimerJob = viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val elapsed = maxOf(0L, now - arrivedAtMillis)
                val freeRemaining = freeMillis - elapsed

                if (freeRemaining > 0) {
                    // Free waiting — countdown
                    val secs = (freeRemaining / 1000).toInt()
                    val hrs = secs / 3600
                    val mins = (secs % 3600) / 60
                    val sec = secs % 60
                  //  val formatted = String.format("%02d:%02d:%02d", hrs, mins, sec)
                    val formatted = String.format("%02d:%02d", mins, sec)

                    _uiState.update {
                        it.copy(
                            waitingTimeInfo = WaitingTimeInfo(
                                showFreeWaiting = true,
                                freeWaitingTime = formatted,
                                showPaidWaiting = false,
                                paidWaitingTime = ""
                            )
                        )
                    }
                } else {
                    // Paid waiting — count up from when free time ended
                    val paidElapsed = elapsed - freeMillis
                    val secs = (paidElapsed / 1000).toInt()
                  //  val hrs = secs / 3600
                    val mins = (secs % 3600) / 60
                    val sec = secs % 60
                  //  val formatted = String.format("%02d:%02d:%02d", hrs, mins, sec)
                    val formatted = String.format("%02d:%02d",    mins, sec)

                    _uiState.update {
                        it.copy(
                            waitingTimeInfo = WaitingTimeInfo(
                                showFreeWaiting = false,
                                freeWaitingTime = "",
                                showPaidWaiting = true,
                                paidWaitingTime = formatted
                            )
                        )
                    }
                }

                delay(1000L) // Update every second
            }
        }
    }

    fun stopWaitingTimer() {
        waitingTimerJob?.cancel()
        waitingTimerJob = null
    }

    // ─── Looking-for-Driver Timer ──────────────────────────────────────────────

    /**
     * Starts the wall-clock-anchored countdown for the WAITING_SESSION (looking for driver) state.
     *
     * @param durationSec  Total timer length = sessionRequestTime from backend.
     * @param sessionStarted  Seconds already elapsed (from backend sessionStarted field).
     *
     * On first call: persists (now + remaining) as KEY_LOOKING_EXPIRY_MS so that if the app
     * is killed and restored, the timer continues from the correct position.
     * On restore: reads KEY_LOOKING_EXPIRY_MS and derives remaining from wall clock.
     */
    fun startLookingTimer(durationSec: Int, sessionStarted: Int = 0) {
        // ── Idempotency guard ───────────────────────────────────────────────────────────────
        // get_current_user_status polls every 6 s and returns 105/402 while searching.
        // Each poll calls updateWaitingSession → startLookingTimer. Without this guard,
        // the running coroutine would be cancelled and restarted every 6 s — disrupting
        // the countdown tick. If the timer job is already active AND the wall-clock expiry
        // is still in the future, the existing ticker is correct: do nothing.
        val existingExpiry = repository.getPreference(Preferences.KEY_LOOKING_EXPIRY_MS).toLongOrNull() ?: 0L
        if (lookingTimerJob?.isActive == true && existingExpiry > System.currentTimeMillis()) {
            Log.d(TAG, "LOOKING_TIMER: already running (expiry=$existingExpiry, job active) — skipping restart from repeated 105/402 poll")
            return
        }
        // Guard: client-side timer has already reached 0:00. The dialog is suppressed until
        // the server sends flag 131. Repeated 105/402 responses must not restart the ticker.
        if (lookingTimerExpiredLocally) {
            Log.d(TAG, "LOOKING_TIMER: timer expired locally — waiting for server flag 131, ignoring 105/402 restart")
            return
        }
        // ───────────────────────────────────────────────────────────────────────────────────

        lookingTimerJob?.cancel()

        val remaining = (durationSec - sessionStarted).coerceAtLeast(0)

        // Persist wall-clock expiry (only if not already running from a prior session)
        val expiryMs: Long
        if (existingExpiry > System.currentTimeMillis()) {
            // Valid expiry exists but job was not active (e.g. restored after kill with valid expiry).
            expiryMs = existingExpiry
            Log.d(TAG, "LOOKING_TIMER: keeping existing expiry=$existingExpiry (valid, job was inactive)")
        } else {
            expiryMs = System.currentTimeMillis() + remaining * 1000L
            repository.savePreference(Preferences.KEY_LOOKING_EXPIRY_MS, expiryMs.toString())
            repository.savePreference(Preferences.KEY_LOOKING_DURATION_SEC, durationSec.toString())
            Log.d(TAG, "LOOKING_TIMER: persisted new expiry=$expiryMs (duration=$durationSec, sessionStarted=$sessionStarted, remaining=$remaining)")
        }

        val savedDuration = repository.getPreference(Preferences.KEY_LOOKING_DURATION_SEC).toIntOrNull() ?: durationSec

        Log.d(TAG, "LOOKING_TIMER: ▶ startLookingTimer duration=$savedDuration sec, expiry=$expiryMs")

        lookingTimerJob = viewModelScope.launch {
            while (isActive) {
                val remainingSec = ((expiryMs - System.currentTimeMillis()) / 1000L)
                    .toInt().coerceAtLeast(0)
                val progress = if (savedDuration > 0)
                    1f - (remainingSec.toFloat() / savedDuration.toFloat())
                else 1f

                Log.d(TAG, "LOOKING_TIMER: ⏱ tick remaining=${remainingSec}s progress=${"%.2f".format(progress)}")

                _uiState.update { it.copy(
                    lookingTimerSeconds = remainingSec,
                    lookingTotalSeconds = savedDuration,
                    lookingProgress = progress.coerceIn(0f, 1f)
                ) }

                if (remainingSec <= 0) {
                    Log.w(TAG, "LOOKING_TIMER: ⏰ expired (duration=$savedDuration) — timer at 0:00, waiting for server flag 131")
                    repository.savePreference(Preferences.KEY_LOOKING_EXPIRY_MS, "0")
                    // Mark as expired locally so startLookingTimer() is idempotent on future
                    // 105/402 poll responses (the guard above will return immediately).
                    // Do NOT show the dialog here — it appears only when the server sends flag 131.
                    // Do NOT stop session polling — keep polling so flag 131 is detected.
                    lookingTimerExpiredLocally = true
                    _uiState.update { it.copy(lookingTimerSeconds = 0, lookingProgress = 1f) }
                    break
                }
                delay(1000L)
            }
        }
    }

    /**
     * Restores the looking timer after an app kill/restore.
     * Reads the persisted wall-clock expiry and starts the coroutine from the correct position.
     * Call this from loadRideState() when sessionJson is not blank.
     */
    private fun restoreLookingTimerIfActive() {
        val expiryMs = repository.getPreference(Preferences.KEY_LOOKING_EXPIRY_MS).toLongOrNull() ?: 0L
        val durationSec = repository.getPreference(Preferences.KEY_LOOKING_DURATION_SEC).toIntOrNull() ?: 0

        if (expiryMs == 0L || durationSec <= 0) {
            // No timer data persisted — the timer was never started before the app was killed
            // (e.g. the session was saved but the first flag-105 API response hadn't arrived yet).
            // Do NOT show the timeout dialog; let handleLoginResponse start the timer normally.
            Log.d(TAG, "LOOKING_TIMER: restore — no timer data (expiryMs=$expiryMs, duration=$durationSec). Skipping restore; timer will start on first 105 response.")
            return
        }

        if (expiryMs <= System.currentTimeMillis()) {
            // Timer WAS actively running but expired while the app was dead.
            // Show the bar at 0:00 / full blue but do NOT show the dialog —
            // wait for the server's next response (flag 131 = show dialog, 105 = still searching).
            Log.w(TAG, "LOOKING_TIMER: restore — timer expired during kill (expiryMs=$expiryMs, duration=$durationSec). Waiting for server flag 131.")
            repository.savePreference(Preferences.KEY_LOOKING_EXPIRY_MS, "0")
            lookingTimerExpiredLocally = true
            _uiState.update {
                it.copy(
                    lookingProgress = 1f,
                    lookingTimerSeconds = 0,
                    lookingTotalSeconds = durationSec
                )
            }
            return
        }

        val remainingSec = ((expiryMs - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
        Log.i(TAG, "LOOKING_TIMER: 🔄 restoring after app kill — remaining=${remainingSec}s / ${durationSec}s, expiryMs=$expiryMs")

        // Re-launch the countdown from the persisted expiry (no re-persisting needed)
        lookingTimerJob?.cancel()
        lookingTimerJob = viewModelScope.launch {
            while (isActive) {
                val rem = ((expiryMs - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
                val progress = if (durationSec > 0) 1f - (rem.toFloat() / durationSec.toFloat()) else 1f

                Log.d(TAG, "LOOKING_TIMER: ⏱ (restored) tick remaining=${rem}s progress=${"%.2f".format(progress)}")

                _uiState.update { it.copy(
                    lookingTimerSeconds = rem,
                    lookingTotalSeconds = durationSec,
                    lookingProgress = progress.coerceIn(0f, 1f)
                ) }

                if (rem <= 0) {
                    Log.w(TAG, "LOOKING_TIMER: ⏰ (restored) expired — timer at 0:00, waiting for server flag 131")
                    repository.savePreference(Preferences.KEY_LOOKING_EXPIRY_MS, "0")
                    lookingTimerExpiredLocally = true
                    _uiState.update { it.copy(lookingTimerSeconds = 0, lookingProgress = 1f) }
                    break
                }
                delay(1000L)
            }
        }
    }

    fun stopLookingTimer() {
        lookingTimerJob?.cancel()
        lookingTimerJob = null
        lookingTimerExpiredLocally = false
        stopSessionPolling()
        repository.savePreference(Preferences.KEY_LOOKING_EXPIRY_MS, "0")
        Log.d(TAG, "LOOKING_TIMER: ⏹ stopped and expiry cleared")
    }

    /**
     * Starts a polling loop that calls refreshSession() every SESSION_POLL_INTERVAL_MS
     * while ridePhase is WAITING_SESSION. Idempotent — won't start a second loop if one
     * is already running.
     */
    fun startSessionPolling() {
        if (sessionPollingJob?.isActive == true) {
            Log.d(TAG, "SESSION_POLL: already running, skipping")
            return
        }
        Log.d(TAG, "SESSION_POLL: ▶ starting (interval=${SESSION_POLL_INTERVAL_MS}ms)")
        sessionPollingJob = viewModelScope.launch {
            while (isActive) {
                delay(SESSION_POLL_INTERVAL_MS)
                if (_uiState.value.ridePhase != RidePhase.WAITING_SESSION) {
                    Log.d(TAG, "SESSION_POLL: phase changed, stopping loop")
                    break
                }
                Log.d(TAG, "SESSION_POLL: ⏱ triggering get_current_user_status poll")
                refreshSession()
            }
        }
    }

    fun stopSessionPolling() {
        if (sessionPollingJob?.isActive == true) {
            Log.d(TAG, "SESSION_POLL: ⏹ stopping")
        }
        sessionPollingJob?.cancel()
        sessionPollingJob = null
    }

    /**
     * Polls get_current_user_status every REALLOCATION_POLL_INTERVAL_MS while isReallocating.
     * Idempotent — won't start a second loop if one is already running.
     */
    fun startReallocationPolling() {
        if (reallocationPollingJob?.isActive == true) {
            Log.d(TAG, "REALLOC_POLL: already running, skipping")
            return
        }
        Log.d(TAG, "REALLOC_POLL: ▶ starting (interval=${REALLOCATION_POLL_INTERVAL_MS}ms)")
        reallocationPollingJob = viewModelScope.launch {
            while (isActive) {
                delay(REALLOCATION_POLL_INTERVAL_MS)
                if (!_uiState.value.isReallocating) {
                    Log.d(TAG, "REALLOC_POLL: isReallocating=false, stopping poll loop")
                    break
                }
                Log.d(TAG, "REALLOC_POLL: ⏱ triggering get_current_user_status poll")
                refreshSession()
            }
        }
    }

    fun stopReallocationPolling() {
        if (reallocationPollingJob?.isActive == true) {
            Log.d(TAG, "REALLOC_POLL: ⏹ stopping")
        }
        reallocationPollingJob?.cancel()
        reallocationPollingJob = null
    }

    /**
     * Called directly from ApiHelper / RideStatusHelper when get_current_user_status
     * returns flag 105 or 402 (non-reallocation WAITING_SESSION).
     * Updates state and starts/resumes the countdown.
     */
    fun updateWaitingSession(sessionId: String, duration: Int, elapsed: Int) {
        // Guard A: dialog already showing → search is definitively over, stop polling.
        if (_uiState.value.showLookingTimeoutDialog) {
            Log.w(TAG, "LOOKING_TIMER: updateWaitingSession — timeout dialog visible, stopping poll")
            stopSessionPolling()
            return
        }
        // Guard B: client timer reached 0:00 but server still returning 105/402.
        // Don't restart the timer; keep polling so we catch flag 131 when it arrives.
        if (lookingTimerExpiredLocally) {
            Log.d(TAG, "LOOKING_TIMER: updateWaitingSession — timer expired locally (server still 105/402), skipping timer restart")
            return
        }

        Log.i(TAG, "LOOKING_TIMER: updateWaitingSession — sessionId=$sessionId duration=$duration elapsed=$elapsed")
        _uiState.update {
            it.copy(
                ridePhase = RidePhase.WAITING_SESSION,
                sessionId = sessionId,
                lookingTotalSeconds = duration,
                showLookingTimeoutDialog = false,
                isRefreshing = false
            )
        }
        if (duration > 0) {
            startLookingTimer(durationSec = duration, sessionStarted = elapsed)
        } else {
            Log.w(TAG, "LOOKING_TIMER: updateWaitingSession — duration=0, skipping timer")
        }
        // Keep polling so subsequent flag changes (131, 132, etc.) are detected
        startSessionPolling()
    }

    /**
     * Called directly from ApiHelper / RideStatusHelper when get_current_user_status
     * returns flag 131 (no driver found on server side).
     */
    fun onLookingTimedOut() {
        Log.w(TAG, "LOOKING_TIMER: onLookingTimedOut — stopping timer, showing dialog")
        stopLookingTimer()
        // Always force lookingProgress to 1f so the horizontal bar shows fully blue
        // when the timeout dialog appears. stopLookingTimer() only cancels the coroutine
        // job — it does NOT update lookingProgress, so without this the bar stays at
        // whatever fraction the timer was at when the server sent flag 131.
        _uiState.update {
            it.copy(
                lookingProgress = 1f,
                lookingTimerSeconds = 0,
                showLookingTimeoutDialog = true,
                isRefreshing = false
            )
        }
    }

    /**
     * Unified entry point for starting driver tracking (Socket + REST fallback).
     * Idempotent: If tracking is already running for the same engagementId, it does nothing.
     */
    fun startDriverTrackingForRide(engagementId: String, driverId: String, rideStatus: Int, source: String) {
        val normalizedId = engagementId.trim()
        if (normalizedId.isEmpty()) {
                        return
        }

        // 1. Idempotency Check
        if (normalizedId == currentTrackingId && etaPollingJob?.isActive == true) {
                        return
        }

        // 2. Cleanup if ID changed
        if (normalizedId != currentTrackingId && currentTrackingId != null) {
                        stopEtaPolling()
        }

        currentTrackingId = normalizedId
        
        // 3. Update State
        _uiState.update { it.copy(
            engagementId = normalizedId,
            driverInfo = it.driverInfo.copy(driverId = driverId),
            currentStatus = rideStatus
        ) }

        // 4. Initialize Sockets (Attaches listeners then joins room)
        val engagementIdInt = normalizedId.toIntOrNull()
        if (engagementIdInt != null) {
            android.util.Log.d("SOCKET_TRACE", "📡 SOCKET_TRACE: initializing_socket for $engagementIdInt")
            MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.setupDriverEtaSocket(engagementIdInt)
        }

        // 5. Start REST Polling immediately as primary/fallback
        android.util.Log.d("ETA_API", "🌐 ETA_API: polling_started_immediately for $normalizedId source=$source")
        startRestPolling()

        // 6. Start Watchdog
        startSocketWatchdog()
    }

    // ─── ETA Polling ───────────────────────────────────────────────────

    fun startEtaPolling() {
                stopEtaPolling()
        
        // 1. Start REST API polling as initial primary source
        startRestPolling()

        // 2. Initialize Sockets and join engagement room
        val engagementIdInt = _uiState.value.engagementId.toIntOrNull()
        if (engagementIdInt != null) {
                        logger.d("startEtaPolling: Initializing Sockets for engagement $engagementIdInt")
            MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.setupDriverEtaSocket(engagementIdInt)
        }

        // 3. Start watchdog to monitor socket activity
        startSocketWatchdog()
    }

    private fun startSocketWatchdog() {
        failoverWatchdogJob?.cancel()
        failoverWatchdogJob = viewModelScope.launch {
            while (isActive) {
                delay(SOCKET_WATCHDOG_TIMEOUT)
                val lastUpdate = lastSocketUpdateTime
                val now = System.currentTimeMillis()
                
                // If socket is supposed to be active but hasn't sent updates for 15s,
                // or if it never started and we're still waiting, ensure REST is running.
                if (now - lastUpdate > SOCKET_WATCHDOG_TIMEOUT) {
                    if (_uiState.value.isSocketEtaActive) {
                                                logger.w("SOCKET_WATCHDOG: Socket timed out. Falling back to REST API.")
                        _uiState.update { it.copy(isSocketEtaActive = false, etaSource = "API") }
                    }
                    
                    if (etaPollingJob == null || etaPollingJob?.isActive == false) {
                        logger.i("SOCKET_WATCHDOG: Restarting REST polling.")
                        startRestPolling()
                    }
                }
            }
        }
    }



    fun refreshEtaNow(reason: String) {
        viewModelScope.launch {
            logger.d("refreshEtaNow: reason=$reason, engagementId=${_uiState.value.engagementId}")
            fetchDriverETA()
        }
    }

    private fun startRestPolling() {
        if (etaPollingJob?.isActive == true) return
        
                logger.i("startRestPolling: Initiating REST API polling fallback")
        etaPollingJob = viewModelScope.launch {
            while (isActive) {
                fetchDriverETA()
                delay(ETA_POLL_INTERVAL)
            }
        }
    }

    fun onCurrentLocationUpdate(lat: Double, lng: Double, source: String) {
        if (lat == 0.0 && lng == 0.0) return
        latestUserLocation = LatLng(lat, lng)
        latestUserLocationAtMs = System.currentTimeMillis()
        latestUserLocationSource = source
        repository.savePreference(Preferences.KEY_LATITUDE, lat.toString())
        repository.savePreference(Preferences.KEY_LONGITUDE, lng.toString())
        logger.d(
            "onCurrentLocationUpdate: lat=$lat, lng=$lng, source=$source, engagement_id=${_uiState.value.engagementId}"
        )
    }

    fun stopEtaPolling() {
                        etaPollingJob?.cancel()
        etaPollingJob = null
        
        failoverWatchdogJob?.cancel()
        failoverWatchdogJob = null
        
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.removeEtaListener()
    }

    private suspend fun fetchDriverETA() {
        val engagementId = _uiState.value.engagementId
        android.util.Log.d("ETA_API", "📡 ETA_API: fetching_driver_eta for engagement $engagementId")
        if (engagementId.isBlank()) {
            logger.w("fetchDriverETA: engagementId is blank, skipping API call.")
            return
        }

        val locale = repository.getPreference(Preferences.KEY_LANGUAGE)
        val resolvedLocation = resolveEtaRequestLocation()
        val lat = resolvedLocation.first
        val lng = resolvedLocation.second
        val locationSource = resolvedLocation.third

        android.util.Log.d("ETA_API", "📡 Calling get-driver-eta API")
        logger.i(
            "ETA_API_REQUEST: engagement_id=$engagementId, latestLocationLat=$lat, latestLocationLng=$lng, source=$locationSource"
        )

        repository.getDriverETA(engagementId, lat, lng, locale)
            .onSuccess { json ->
                android.util.Log.d("ETA_API", "✅ API Response: $json")
                val flag = json.get("flag")?.asInt ?: 0
                if (flag == 20 || flag == 328 || flag == 402) {
                    android.util.Log.d("ETA_API", "🛑 flag=$flag (Reallocation/Cancel). Stopping ETA API polling.")
                    stopEtaPolling()
                    return@onSuccess
                }

                try {
                    val data = json.getAsJsonObject("data") ?: json
                    val dLat = data.get("start_latitude")?.asDouble
                    val dLng = data.get("start_longitude")?.asDouble
                    android.util.Log.d("ETA_API", "📍 Driver Location (API): lat=$dLat lng=$dLng")
                } catch (e: Exception) {}
                // On any successful API response, reset retry counters for that path
                _uiState.update { it.copy(apiRetryCount = 0) }
                parseEtaResponse(json)
            }
            .onFailure { e ->
                android.util.Log.d("ETA_API", "❌ API Error: ${e.message}")
                Log.e(TAG, "ETA fetch failed: ${e.message}")
                incrementFailures("api_failure")
            }
    }

    private fun resolveEtaRequestLocation(): Triple<String, String, String> {
        val now = System.currentTimeMillis()
        val liveLoc = latestUserLocation
        val liveIsFresh = liveLoc != null && (now - latestUserLocationAtMs) <= LIVE_LOCATION_FRESH_WINDOW_MS
        if (liveIsFresh) {
            return Triple(
                liveLoc!!.latitude.toString(),
                liveLoc.longitude.toString(),
                "live_fused:$latestUserLocationSource"
            )
        }

        val prefLat = repository.getPreference(Preferences.KEY_LATITUDE).ifBlank { "0.0" }
        val prefLng = repository.getPreference(Preferences.KEY_LONGITUDE).ifBlank { "0.0" }
        return Triple(prefLat, prefLng, "prefs_fallback")
    }

    private fun incrementFailures(reason: String) {
        _uiState.update { state ->
            val newSocketFail = if (reason == "socket_timeout") state.socketRetryCount + 1 else state.socketRetryCount
            val newApiFail = if (reason == "api_failure") state.apiRetryCount + 1 else state.apiRetryCount
            
            val totalFails = newSocketFail + newApiFail
            logger.w("incrementFailures: reason=$reason, socketCount=$newSocketFail, apiCount=$newApiFail, total=$totalFails")
            
            if (totalFails >= 5) {
                logger.e("Failure threshold (5) reached. Triggering Try Again dialog.")
                stopEtaPolling()
                state.copy(
                    socketRetryCount = newSocketFail,
                    apiRetryCount = newApiFail,
                    showTryAgainDialog = true,
                    isLoading = false
                )
            } else {
                state.copy(
                    socketRetryCount = newSocketFail,
                    apiRetryCount = newApiFail
                )
            }
        }
    }

    fun resetRetryCounters() {
        logger.i("resetRetryCounters: User clicked Try Again. Restarting tracking.")
        _uiState.update { it.copy(
            apiRetryCount = 0,
            socketRetryCount = 0,
            showTryAgainDialog = false,
            isLoading = true
        )}
        startEtaPolling()
    }

    fun parseEtaResponse(json: JsonObject, isFromSocket: Boolean = false) {
        if (isFromSocket) {
            android.util.Log.d("SOCKET_TRACE", "📥 SOCKET_TRACE: parsing_socket_payload")
            lastSocketUpdateTime = System.currentTimeMillis()
            if (!_uiState.value.isSocketEtaActive) {
                                logger.i("SOCKET_FALLBACK: Received first socket ETA. Stopping REST polling.")
                _uiState.update { it.copy(isSocketEtaActive = true, etaSource = "SOCKET") }
                etaPollingJob?.cancel()
                etaPollingJob = null
            }
        }

        try {
            // Check for nested "data" object (as seen in arriving.java)
            val data = json.getAsJsonObject("data") ?: json

            // "start_latitude"/"start_longitude" is the driver's real-time position.
            // "latitude"/"longitude" is the customer's location echoed back by the API.
            val driverLat = data.getNullableDouble("start_latitude")
            val driverLng = data.getNullableDouble("start_longitude")
            
            // Prioritize session_request_time (API standard) over session_timer (legacy), default to 60s
            val sessionTimer = data.getNullableInt("session_request_time") ?: data.getNullableInt("session_timer") ?: 60
            val uRealloc = data.getNullableInt("user_reallocation") ?: 0

            android.util.Log.d("ETA_API", "Parsed DRIVER lat=$driverLat lng=$driverLng (from start_lat/start_lng)")
            android.util.Log.d("ETA_API", "Customer loc lat=${data.getNullableDouble("latitude")} lng=${data.getNullableDouble("longitude")}")
            val status = data.getNullableInt("status")
            val isRorVal = data.getNullableInt("is_ror") ?: 0
            val sessionReqTimeRaw = data.getNullableInt("session_request_time")
            
            if (isRorVal == 1 || _uiState.value.isReallocating) {
                android.util.Log.d("ROR_TIMER_DEBUG", "Backend payload: session_request_time=$sessionReqTimeRaw, session_timer=${data.getNullableInt("session_timer")}, is_ror=$isRorVal")
                viewModelScope.launch {
                    _uiEvents.emit(ArrivingUiEvent.ShowToast("Backend: session_request_time=$sessionReqTimeRaw, session_timer=${data.getNullableInt("session_timer")}"))
                }
            }
            
            if (_uiState.value.isReallocating) {
                // The ETA payload is for driver location, not session state. 
                // We should only exit reallocation here if a driver is explicitly assigned.
                // Timeouts are handled authoritatively by get_current_user_status (flag 131).
                if (status != null && status != 0 && status != 20) { // Assuming 0 is finding, 20 is ROR
                    val driverAssigned = true
                    logger.d("parseEtaResponse: New driver assigned (status=$status). Stopping reallocation timer.")
                    
                    _uiState.update { state -> 
                        state.copy(
                            isReallocating = false,
                            showReallocationTimeoutDialog = false,
                            isLoading = false
                        ) 
                    }
                    reallocationTimerJob?.cancel()
                    // Clear persisted expiry — reallocation is over
                    repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                } else if (sessionTimer > 0) {
                    // Update the dynamic timer duration from the backend
                    reallocationTimerDuration = sessionTimer
                }
            }

            // Parse ride_time as Double and ceil, same as old Java code
            val rideTimeRaw = data.getNullableDouble("ride_time") ?: 0.0
            val rawMinutes = kotlin.math.ceil(rideTimeRaw).toInt()
            // Minimum 1 min — never show 0
            val rideTimeMinutes = if (rawMinutes <= 0) 1 else rawMinutes

            val newDriverLocation = if (driverLat != null && driverLng != null) {
                LatLng(driverLat, driverLng)
            } else null

            // Jitter filter: Centralized threshold logic
            val currentLoc = _uiState.value.driverLocation
            val threshold = getMovementThreshold()
            val movementIsTiny = newDriverLocation != null && currentLoc != null && isTinyMovement(currentLoc, newDriverLocation, threshold)

            // Large-jump detection: if the driver moved > 150m since the last known location,
            // the app was likely in the background. In this case we set previousDriverLocation
            // = newDriverLocation so the bearing on the next update is computed correctly
            // from the new position forward, not from the stale pre-background position.
            val isLargeJump = newDriverLocation != null && currentLoc != null &&
                !isTinyMovement(currentLoc, newDriverLocation, LARGE_JUMP_THRESHOLD_METERS)
            if (isLargeJump) {
                android.util.Log.d(TAG, "parseEtaResponse: LARGE JUMP detected — resetting previousDriverLocation to snap bearing")
            }

            Log.d(TAG, "parseEtaResponse: newLocation=$newDriverLocation, status=$status, rideTime=$rideTimeMinutes (tiny=$movementIsTiny, largeJump=$isLargeJump)")

            // Fix Issue 2 & 3: Always update ETA even when movement is tiny.
            // Only suppress the location coordinate update when movement is below threshold.
            // This ensures bottom sheet ETA and marker ETA are always in sync and never stale.
            val updatedEtaMinutes = rideTimeMinutes.toString()
            val updatedEtaLabel = getLocalizedEtaLabel(_uiState.value.ridePhase, rideTimeMinutes)

            // isRorVal already declared earlier for the log
            val activeTargetLat = data.getNullableDouble("active_target_latitude")
            val activeTargetLng = data.getNullableDouble("active_target_longitude")
            val activeRideStatusVal = data.getNullableInt("active_ride_status") ?: 0

            _uiState.update { state ->
                val activeTargetLoc = if (activeTargetLat != null && activeTargetLng != null) LatLng(activeTargetLat, activeTargetLng) else null
                val baseCopied = if (!movementIsTiny) {
                    val prevLocation = if (isLargeJump) newDriverLocation else state.driverLocation
                    state.copy(
                        etaMinutes = updatedEtaMinutes,
                        etaLabel = updatedEtaLabel,
                        etaSource = if (isFromSocket) "SOCKET" else "API",
                        previousDriverLocation = prevLocation,
                        driverLocation = newDriverLocation ?: state.driverLocation
                    )
                } else {
                    state.copy(
                        etaMinutes = updatedEtaMinutes,
                        etaLabel = updatedEtaLabel,
                        etaSource = if (isFromSocket) "SOCKET" else "API"
                    )
                }
                val newStatus = status ?: baseCopied.currentStatus
                // Coordinates present = driver is still finishing prev ride (ROR active).
                // Coordinates absent  = prev ride done, revert to normal single-polyline mode.
                // However, if newStatus is explicitly 20 (ROR_ACCEPTED), we are definitely in ROR mode.
                val hasActiveTarget = activeTargetLat != null && activeTargetLat != 0.0 && activeTargetLng != null && activeTargetLng != 0.0
                
                // Logging state transitions for ROR
                if (baseCopied.isRideOnRideActive && !hasActiveTarget && newStatus != 20) {
                    android.util.Log.d("ArrivingDriverViewModel", "ROR_STATE: active_previous_ride_completed")
                    android.util.Log.d("ArrivingDriverViewModel", "ROR_STATE: ror_waiting_false")
                    android.util.Log.d("ArrivingDriverViewModel", "ROR_STATE: ror_banner_hidden")
                    android.util.Log.d("ArrivingDriverViewModel", "ROR_STATE: arriving_actions_enabled")
                    android.util.Log.d("ArrivingDriverViewModel", "ROR_STATE: normal_arriving_mode_applied")
                    android.util.Log.d("ArrivingDriverViewModel", "ROR_STATE: active_target_route_cleared")
                }
                
                val isRorActive = (newStatus == 20 || (hasActiveTarget && isRorVal == 1)) && !baseCopied.isReallocating && baseCopied.ridePhase != RidePhase.WAITING_SESSION && baseCopied.ridePhase != RidePhase.REALLOCATING
                baseCopied.copy(
                    isRor = isRorVal,
                    activeTargetLocation = activeTargetLoc,
                    activeRideStatus = activeRideStatusVal,
                    isRideOnRideActive = isRorActive,
                    showDriverFinishingBanner = isRorActive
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

    private fun getLocalizedEtaLabel(phase: RidePhase, eta: Int): String {
        val context = MyApplication.getInstance()
        return try {
            val arrivingIn = context.getString(R.string.arriving_in_time).trim()
            val minLabel = context.getString(R.string.min).trim()
            when (phase) {
                RidePhase.ACCEPTED -> arrivingIn + " " + eta + " " + minLabel
                // ROR: driver is finishing another ride and coming to this customer — show "Arriving"
                RidePhase.RIDE_ON_RIDE -> arrivingIn + " " + eta + " " + minLabel
                RidePhase.STARTED -> context.getString(R.string.driving_to_destination)
                RidePhase.ARRIVED -> context.getString(R.string.arrived_for_pickup)
                else -> arrivingIn + " " + eta + " " + minLabel
            }
        } catch (e: Exception) {
            // Fallback for safety
            context.getString(R.string.arriving_in_fallback, eta)
        }
    }

    private fun JsonObject.getNullableDouble(key: String): Double? {
        val element = get(key) ?: return null
        if (element.isJsonNull) return null
        return parseNullableDouble(element)
    }

    private fun JsonObject.getNullableInt(key: String): Int? {
        val element = get(key) ?: return null
        if (element.isJsonNull) return null
        return runCatching {
            val primitive = element.asJsonPrimitive
            when {
                primitive.isNumber -> primitive.asInt
                primitive.isString -> primitive.asString.trim().takeIf { it.isNotEmpty() }?.toInt()
                else -> null
            }
        }.getOrNull()
    }

    private fun parseNullableDouble(element: JsonElement): Double? {
        return runCatching {
            val primitive = element.asJsonPrimitive
            when {
                primitive.isNumber -> primitive.asDouble
                primitive.isString -> primitive.asString.trim().takeIf { it.isNotEmpty() }?.toDouble()
                else -> null
            }
        }.getOrNull()
    }

    fun triggerFareUpdateDialog(newFare: String) {
        viewModelScope.launch {
            _uiEvents.emit(ArrivingUiEvent.ShowFareUpdateDialog(
                newFare = newFare,
                currency = _uiState.value.currency.ifBlank { "₹" }
            ))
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
                        _uiEvents.emit(ArrivingUiEvent.ShowToast(MyApplication.getInstance().getString(R.string.fare_updated)))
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
                        _uiEvents.emit(ArrivingUiEvent.ShowToast(MyApplication.getInstance().getString(R.string.fare_offer_submitted)))
                    }
                }
                .onFailure { e ->
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Failed to submit fare: ${e.message}"))
                }
        }
    }

    // ─── Pickup Location Update ────────────────────────────────────────

    /**
     * Updates the pickup location directly.
     * Calls UpdateLocationAPI to change the location without a fare confirmation step.
     */
    fun updatePickupLocation(lat: Double, lng: Double, address: String) {
        val engagementId = _uiState.value.engagementId
        android.util.Log.d("UPDATE_LOCATION", "updatePickupLocation: called lat=$lat lng=$lng address='$address' engagementId=$engagementId")

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val params = HashMap<String, String>().apply {
                put("access_token", repository.getPreference(Preferences.ACCESS_TOKEN))
                put("latitude", repository.getPreference(Preferences.KEY_LATITUDE))
                put("longitude", repository.getPreference(Preferences.KEY_LONGITUDE))
                put("new_location_latitude", lat.toString())
                put("new_location_longitude", lng.toString())
                put("update_location_name", address)
                put("engagement_id", engagementId)
            }

            android.util.Log.d("UPDATE_LOCATION", "updatePickupLocation: firing API update_locationV8 with engagementId=$engagementId")

            repository.updateLocationAPI(params)
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    val msg = json.get("message")?.asString ?: ""
                    android.util.Log.d("UPDATE_LOCATION", "updatePickupLocation: API success flag=$flag message='$msg'")
                    if (flag == 143 || flag == 200) {
                        // Persist new pickup location locally
                        repository.savePreference(Preferences.KEY_SOURCE_NAME, address)
                        repository.savePreference(Preferences.KEY_LATITUDE, lat.toString())
                        repository.savePreference(Preferences.KEY_LONGITUDE, lng.toString())
                        
                        repository.savePreference(Preferences.KEY_SOURCE_LAT, lat.toString())
                        repository.savePreference(Preferences.KEY_SOURCE_LONG, lng.toString())
                        
                        repository.savePreference("UPDATED_PICKUP_ENGAGEMENT_ID", engagementId)
                        repository.savePreference("UPDATED_PICKUP_LAT", lat.toString())
                        repository.savePreference("UPDATED_PICKUP_LNG", lng.toString())

                        // Update local StateFlow immediately for responsive UI
                        _uiState.update { it.copy(
                            pickupAddress = address,
                            pickupLocation = LatLng(lat, lng),
                            isLoading = false
                        )}

                        // Notify Activity to update map markers with new pickup coords.
                        _uiEvents.emit(ArrivingUiEvent.PickupLocationConfirmed(lat, lng, address))

                        // Show API response message in a popup on the Arriving screen.
                        val apiMessage = msg.takeIf { it.isNotBlank() } ?: MyApplication.getInstance().getString(R.string.pickup_location_updated_successfully)
                        android.util.Log.d("UPDATE_LOCATION", "updatePickupLocation: emitting ShowLocationUpdateSuccessPopup message='$apiMessage'")
                        _uiEvents.emit(ArrivingUiEvent.ShowLocationUpdateSuccessPopup(apiMessage))
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                        val errMsg = msg.ifBlank { "Update failed (flag=$flag)" }
                        android.util.Log.w("UPDATE_LOCATION", "updatePickupLocation: API returned non-success flag=$flag msg=$errMsg")
                        _uiEvents.emit(ArrivingUiEvent.ShowError(errMsg))
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    android.util.Log.e("UPDATE_LOCATION", "updatePickupLocation: network failure ${e.message}", e)
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Update failed: ${e.message}"))
                }
        }
    }

    // ─── Emergency ──────────────────────────────────────────────────────

    fun sendEmergencyAlert() {
        viewModelScope.launch {
            _uiState.update { it.copy(
                emergencyState = EmergencyState.CALLING,
                showSafetySheet = false
            ) }

            repository.sendEmergencyAlert(_uiState.value.engagementId)
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        repository.savePreference(Preferences.KEY_EMERGENCY, "1")
                        _uiState.update { it.copy(emergencyState = EmergencyState.ACTIVE) }
                    } else {
                        _uiState.update { it.copy(emergencyState = EmergencyState.IDLE) }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(emergencyState = EmergencyState.IDLE) }
                    _uiEvents.emit(ArrivingUiEvent.ShowError(MyApplication.getInstance().getString(R.string.emergency_alert_failed)))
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
        if (_uiState.value.isReallocating) {
            _uiState.update { it.copy(showReallocationCancelConfirmDialog = true) }
        } else {
            _uiEvents.tryEmit(ArrivingUiEvent.ShowCancellationDialog)
        }
    }

    fun dismissReallocationCancelConfirm() {
        _uiState.update { it.copy(showReallocationCancelConfirmDialog = false) }
    }

    fun confirmReallocationCancel() {
        _uiState.update { it.copy(showReallocationCancelConfirmDialog = false) }
        val state = _uiState.value
        val idToCancel = if (state.sessionId.isNotBlank()) state.sessionId else state.engagementId
        if (idToCancel.isNotBlank()) {
            cancelMyBidForReallocation(idToCancel)
        }
    }

    fun confirmCancelRide(reason: String) {
        viewModelScope.launch {
            android.util.Log.d("CRITICAL_FLOW", "ArrivingDriverViewModel.confirmCancelRide: Cancellation Triggered, reason=$reason")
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
                    // 200 = standard success; 118 = "cancelled by InRide" — both mean ride is over.
                    if (flag == 200 || flag == 118) {
                        stopEtaPolling()
                        clearRideData()
                        _uiEvents.emit(ArrivingUiEvent.NavigateToHome())
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                        _uiEvents.emit(ArrivingUiEvent.ShowError(MyApplication.getInstance().getString(R.string.cancellation_failed)))
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvents.emit(ArrivingUiEvent.ShowError(MyApplication.getInstance().getString(R.string.cancellation_failed) + ": ${e.message}"))
                }
        }
    }

    // ─── Session Refresh ────────────────────────────────────────────────

    fun refreshSession() {
        val state = _uiState.value
        // Allow the call when we are actively in WAITING_SESSION or REALLOCATING even if IDs are blank
        // (the API identifies the user by access_token, not sessionId).
        val hasContext = state.engagementId.isNotBlank()
                || state.sessionId.isNotBlank()
                || state.ridePhase == RidePhase.WAITING_SESSION
                || state.isReallocating
        if (!hasContext) {
            logger.w("refreshSession: No active engagement/session and not in WAITING_SESSION/REALLOCATING, skipping.")
            return
        }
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
                        isRestoringFromKill = false
                        // Active engagement — convert verifyOTP model to LoginOtp model via JSON
                        val verifyEngagement = userStatus.lastEngagementInfo?.firstOrNull()
                        if (verifyEngagement != null) {
                            val engagementJson = gson.toJson(verifyEngagement)
                            val engagement = gson.fromJson(engagementJson, LastEngagementInfo::class.java)

                            if (engagement.status == EngagementStatus.ENDED.getOrdinal()) {
                                Log.i(TAG, "Ride is ENDED (status 3) under Flag 132. Checking for rating data.")
                                if (userStatus.lastRide != null) {
                                    Log.i(TAG, "Rating data found for status 3. Navigating to Rating Screen.")
                                    val lastRideJson = gson.toJson(userStatus.lastRide)
                                    repository.savePreference(Preferences.LAST_RIDE_DATA, lastRideJson)
                                    repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
                                    repository.savePreference(Preferences.LAST_SESSION_DATA, "")
                                    stopEtaPolling()
                                    stopCallbackTimer()
                                    _uiEvents.emit(ArrivingUiEvent.NavigateToRating(lastRideJson))
                                } else {
                                    Log.i(TAG, "Rating data (lastRide) missing for status 3. Falling back to Home or wait for next manual refresh.")
                                }
                            } else {
                                val engId = engagement.engagementId?.toString()
                                if (_uiState.value.isReallocating && engId == reallocationOldEngagementId) {
                                    // The server is still returning the OLD cancelled driver's engagement
                                    // (flag=132 can persist for several seconds after cancellation).
                                    // Ignore stale data — keep the reallocation timer running.
                                } else {
                                    repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, engagementJson)
                                    applyEngagementData(engagement)
                                }
                            }
                        }
                    }
                    userStatus != null && ((userStatus.rebooked_after_cancel ?: 0) == 1 || (userStatus.userReallocation ?: 0) == 1) && (userStatus.flag == 105 || userStatus.flag == 402) -> {
                        isRestoringFromKill = false
                        logger.d("handleLoginResponse: Reallocation active (flag=${userStatus.flag}, sessionStarted=${userStatus.sessionStarted}, rebooked_after_cancel=1 or user_reallocation=1). Starting reallocation.")
                        logger.d("ROR_TIMER_DEBUG: sessionRequestTime=${userStatus.sessionRequestTime}, sessionTimer=${userStatus.sessionTimer} from backend.")
                        val timerDuration = userStatus.sessionRequestTime ?: userStatus.sessionTimer ?: 60

                        // ── Wall-clock restoration ─────────────────────────────────────────
                        // If we stored an expiry timestamp when the original cancellation happened
                        // (startReallocation with rebookedAfterCancel=true), use it to compute the
                        // true remaining time instead of trusting the backend's sessionStarted which
                        // may be stale or missing after an app kill.
                        val storedExpiryMs = repository.getPreference(Preferences.KEY_REALLOCATION_EXPIRY_MS)
                            .toLongOrNull()?.takeIf { it > 0L }
                        val storedDurationSec = repository.getPreference(Preferences.KEY_REALLOCATION_DURATION_SEC)
                            .toIntOrNull()?.takeIf { it > 0 }

                        val (effectiveDuration, effectiveSessionStarted, showTimeoutNow) = when {
                            storedExpiryMs != null -> {
                                val remainingSec = ((storedExpiryMs - System.currentTimeMillis()) / 1000L).toInt()
                                // Always prefer the API-provided timerDuration as the authoritative duration.
                                // storedDurationSec may have been written from a push that used a default (e.g. 30s)
                                // before the real sessionRequestTime (e.g. 60s) was known — using the stale stored
                                // value would make the bar fill over 30s instead of 60s.
                                val dur = timerDuration
                                logger.d("handleLoginResponse: wall-clock restore — storedExpiry=$storedExpiryMs remaining=$remainingSec dur=$dur (storedDur=$storedDurationSec)")
                                if (remainingSec <= 0) {
                                    // Timer already expired while app was killed/backgrounded
                                    logger.w("handleLoginResponse: timer expired while app was dead (remaining=$remainingSec). Showing timeout immediately.")
                                    Triple(dur, dur, true)       // showTimeoutNow = true
                                } else {
                                    val elapsedSec = (dur - remainingSec).coerceAtLeast(0)
                                    Triple(dur, elapsedSec, false)
                                }
                            }
                            else -> {
                                // No stored expiry — first restoration after cancel (expiry not yet persisted)
                                // Use backend's sessionStarted as the elapsed value.
                                Triple(timerDuration, userStatus.sessionStarted ?: 0, false)
                            }
                        }

                        startReallocation(
                            engagementId = userStatus.lastEngagementInfo?.firstOrNull()?.engagementId?.toString() ?: userStatus.sessionId?.toString() ?: "",
                            pickupAddress = userStatus.pickupLocationAddress,
                            dropAddress = userStatus.dropLocationAddress,
                            pickupLat = userStatus.pickupLatitude,
                            pickupLng = userStatus.pickupLongitude,
                            dropLat = userStatus.opDropLatitude,
                            dropLng = userStatus.opDropLongitude,
                            fare = userStatus.finalSettledFare,
                            currency = userStatus.currency,
                            paymentDesc = userStatus.payment_description,
                            warning = userStatus.customer_ride_warning,
                            timerDuration = effectiveDuration,
                            sessionId = userStatus.sessionId?.toString(),
                            showTimeoutImmediately = showTimeoutNow,
                            sessionStarted = effectiveSessionStarted,
                            rebookedAfterCancel = true
                        )
                    }
                    userStatus != null && (userStatus.flag == 402 || userStatus.flag == 105) -> {
                        isRestoringFromKill = false

                        // Guard A: dialog already showing → definitively over, stop polling.
                        if (_uiState.value.showLookingTimeoutDialog) {
                            Log.w(TAG, "LOOKING_TIMER: flag=${userStatus.flag} — dialog showing, stopping poll")
                            stopSessionPolling()
                            return@launch
                        }
                        // Guard B: client timer at 0:00, server still returning 105/402.
                        // Don't restart the timer; keep polling (return without stopping).
                        if (lookingTimerExpiredLocally) {
                            Log.d(TAG, "LOOKING_TIMER: flag=${userStatus.flag} — timer expired locally, server still searching, skipping restart")
                            return@launch
                        }

                        // Non-reallocation WAITING_SESSION: driver search in progress.
                        val duration = userStatus.sessionRequestTime ?: userStatus.sessionTimer ?: 0
                        val elapsed = userStatus.sessionStarted ?: 0
                        Log.i(TAG, "LOOKING_TIMER: flag=${userStatus.flag} → WAITING_SESSION. sessionRequestTime=$duration, sessionStarted=$elapsed")
                        _uiState.update {
                            it.copy(
                                ridePhase = RidePhase.WAITING_SESSION,
                                sessionId = userStatus.sessionId?.toString() ?: "",
                                lookingTotalSeconds = duration,
                                isRefreshing = false
                            )
                        }
                        if (duration > 0) {
                            startLookingTimer(durationSec = duration, sessionStarted = elapsed)
                        } else {
                            Log.w(TAG, "LOOKING_TIMER: sessionRequestTime=0 — skipping timer start")
                        }
                    }
                    userStatus != null && userStatus.flag == 134 -> {
                        isRestoringFromKill = false
                        // Ride complete → navigate to rating
                        Log.i(TAG, "Ride complete detected (Flag 134). Navigating to Rating Screen.")
                        val lastRideJson = gson.toJson(userStatus.lastRide)
                        repository.savePreference(Preferences.LAST_RIDE_DATA, lastRideJson)
                        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
                        repository.savePreference(Preferences.LAST_SESSION_DATA, "")
                        stopEtaPolling()
                        stopCallbackTimer()
                        _uiEvents.emit(ArrivingUiEvent.NavigateToRating(lastRideJson))
                    }
                    userStatus != null && userStatus.flag == 131 -> {
                        isRestoringFromKill = false
                        Log.w(TAG, "LOOKING_TIMER: flag=131 — no driver found. Stopping timer, showing timeout dialog.")
                        if (_uiState.value.isReallocating) {
                            // During reallocation: flag=131 means server timed out looking for a new driver.
                            reallocationTimerJob?.cancel()
                            repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                            repository.savePreference(Preferences.LAST_SESSION_DATA, "")
                            _uiState.update { it.copy(
                                isReallocating = false,
                                showReallocationTimeoutDialog = true,
                                isRefreshing = false
                            ) }
                        } else {
                            // WAITING_SESSION phase: normal driver search timed out.
                            stopLookingTimer()
                            repository.savePreference(Preferences.LAST_SESSION_DATA, "")
                            // Force lookingProgress = 1f so the progress bar shows fully blue
                            // when the dialog appears. stopLookingTimer() only cancels the job
                            // and does not update the progress fraction.
                            _uiState.update { it.copy(
                                lookingProgress = 1f,
                                lookingTimerSeconds = 0,
                                showLookingTimeoutDialog = true,
                                isRefreshing = false
                            ) }
                        }
                    }
                    else -> {
                        val wasRestoring = isRestoringFromKill
                        isRestoringFromKill = false

                        val flag = userStatus?.flag
                        Log.w(TAG, "handleLoginResponse: unexpected flag=$flag, wasRestoring=$wasRestoring isReallocating=${_uiState.value.isReallocating}")

                        if (_uiState.value.isReallocating) {
                            // During reallocation, any unexpected flag = reallocation ended/failed.
                            // Show the reallocation try-again dialog.
                            reallocationTimerJob?.cancel()
                            repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                            repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
                            repository.savePreference(Preferences.LAST_SESSION_DATA, "")
                            stopEtaPolling()
                            _uiState.update { it.copy(
                                isReallocating = false,
                                showReallocationTimeoutDialog = true,
                                isRefreshing = false
                            ) }
                        } else {
                            repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
                            repository.savePreference(Preferences.LAST_SESSION_DATA, "")
                            stopEtaPolling()
                            stopCallbackTimer()
                            stopLookingTimer()

                            if (wasRestoring) {
                                // Session already expired while app was dead — go home silently
                                Log.w(TAG, "handleLoginResponse: restore-path with flag=$flag — navigating home directly")
                                _uiEvents.emit(ArrivingUiEvent.NavigateToHome())
                            } else {
                                // Live polling returned an unexpected flag — show try-again dialog
                                Log.w(TAG, "handleLoginResponse: live-poll with flag=$flag — showing timeout dialog")
                                _uiState.update { it.copy(showLookingTimeoutDialog = true, isRefreshing = false) }
                            }
                        }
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
                    // Fare update request - use 'fare' key from server payload
                    val newFare = data?.get("fare")?.toString() ?: ""
                    val currency = data?.get("currency")?.toString() ?: "SAR"
                    if (newFare.isNotEmpty()) {
                        repository.savePreference("PENDING_FARE_UPDATE_AMOUNT", newFare)
                        repository.savePreference("PENDING_FARE_UPDATE_CURRENCY", currency)
                    }
                    _uiEvents.emit(ArrivingUiEvent.ShowFareUpdateDialog(newFare, currency))
                }
                21, 600 -> {
                    // New chat message (21 is global chat, 600 is specific chat msg flag)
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
                PushFlags.RIDE_ENDED.getOrdinal() -> {
                    Log.i(TAG, "RIDE_ENDED received via socket/push. Navigating to Rating Screen.")
                    val lastRide = parseLastRideFromSocketMap(data)
                    if (lastRide != null) {
                        val json = gson.toJson(lastRide)
                        repository.savePreference(Preferences.LAST_RIDE_DATA, json)
                        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
                        repository.savePreference(Preferences.LAST_SESSION_DATA, "")
                        stopEtaPolling()
                        _uiEvents.emit(ArrivingUiEvent.NavigateToRating(json))
                    } else {
                        // Fallback to session refresh if parsing fails
                        Log.w(TAG, "Failed to parse LastRide from socket map. Falling back to refreshSession.")
                        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
                        repository.savePreference(Preferences.LAST_SESSION_DATA, "")
                        refreshSession()
                    }
                }
                PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() -> {
                    // Driver rejected/Cancelled ride → clear local state and go home with "Yes" extra
                    Log.i(TAG, "RIDE_REJECTED_BY_DRIVER received. Going home.")
                    clearRideData()
                    _uiEvents.emit(ArrivingUiEvent.NavigateToHome("Yes"))
                }
                PushFlags.RIDE_STARTED.getOrdinal(),
                PushFlags.DRIVER_ARRIVED.getOrdinal(),
                PushFlags.RIDE_ACCEPTED.getOrdinal() -> {
                    val flagName = when(flag) {
                        PushFlags.RIDE_STARTED.getOrdinal() -> "RIDE_STARTED"
                        PushFlags.DRIVER_ARRIVED.getOrdinal() -> "DRIVER_ARRIVED"
                        PushFlags.RIDE_ACCEPTED.getOrdinal() -> "RIDE_ACCEPTED"
                        else -> "UNKNOWN"
                    }
                    Log.i(TAG, "${flagName}_SOCKET_RECEIVED: flag=$flag")
                    
                    val stateBefore = _uiState.value
                    Log.d(TAG, "${flagName}_STATE_BEFORE: phase=${stateBefore.ridePhase}, vehicle=${stateBefore.driverInfo.vehiclePlate}")

                    // 1. Partial update from socket to keep UI responsive without wiping data
                    _uiState.update { state ->
                        val newPhase = when (flag) {
                            PushFlags.RIDE_STARTED.getOrdinal() -> RidePhase.STARTED
                            PushFlags.DRIVER_ARRIVED.getOrdinal() -> RidePhase.ARRIVED
                            PushFlags.RIDE_ACCEPTED.getOrdinal() -> RidePhase.ACCEPTED
                            else -> state.ridePhase
                        }
                        
                        val newStatus = when (flag) {
                            PushFlags.RIDE_STARTED.getOrdinal() -> EngagementStatus.STARTED.getOrdinal()
                            PushFlags.DRIVER_ARRIVED.getOrdinal() -> EngagementStatus.ARRIVED.getOrdinal()
                            PushFlags.RIDE_ACCEPTED.getOrdinal() -> EngagementStatus.ACCEPTED.getOrdinal()
                            else -> state.currentStatus
                        }

                        state.copy(
                            ridePhase = newPhase,
                            currentStatus = newStatus,
                            // PRESERVE: We do NOT create a new DriverUiInfo here. 
                            // This ensures vehicle details remain visible during the phase transition.
                            isLoading = false,
                            isRefreshing = true
                        )
                    }

                    val stateAfter = _uiState.value
                    Log.d(TAG, "${flagName}_STATE_AFTER: phase=${stateAfter.ridePhase}, vehicle=${stateAfter.driverInfo.vehiclePlate}")

                    // 2. Full refresh to hydrate any missing data from REST via HomeActivity
                    refreshSession()
                }
            }
        }
    }


    fun handleDriverLocationUpdate(lat: Double, lng: Double, etaTime: String?) {
        val newLoc = LatLng(lat, lng)
        val currentState = _uiState.value
        val currentLoc = currentState.driverLocation
        
        // Jitter filter: Centralized threshold logic
        val threshold = getMovementThreshold()
        if (currentLoc != null && isTinyMovement(currentLoc, newLoc, threshold)) {
            Log.d(TAG, "handleDriverLocationUpdate: Skipping tiny movement (<${threshold}m) in phase ${currentState.ridePhase}")
            return
        }

        // Update watchdog timestamp on any incoming socket location update
        lastSocketUpdateTime = System.currentTimeMillis()
        _uiState.update { it.copy(socketRetryCount = 0) }

        Log.d(TAG, "handleDriverLocationUpdate (Socket): lat=$lat, lng=$lng, eta=$etaTime")
        _uiState.update { state ->
            val etaTimeInt = etaTime?.toIntOrNull()
            val newEtaInt = etaTimeInt ?: state.etaMinutes.toIntOrNull() ?: 0
            val updatedLabel = if (etaTimeInt != null) {
                getLocalizedEtaLabel(state.ridePhase, newEtaInt)
            } else state.etaLabel

            state.copy(
                previousDriverLocation = state.driverLocation,
                driverLocation = newLoc,
                etaMinutes = newEtaInt.toString(),
                etaLabel = updatedLabel
            )
        }
    }

    private fun getMovementThreshold(): Double {
        val state = _uiState.value
        return if (state.ridePhase == RidePhase.ARRIVED || 
            state.waitingTimeInfo.showFreeWaiting || 
            state.waitingTimeInfo.showPaidWaiting) {
            20.0 // Lock car with high threshold while waiting
        } else {
            0.5 // More sensitive tracking to prevent 'stuck' behavior
        }
    }

    private fun isTinyMovement(old: LatLng, new: LatLng, threshold: Double = 1.5): Boolean {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            old.latitude, old.longitude,
            new.latitude, new.longitude,
            results
        )
        return results[0] < threshold
    }

    // ─── Navigation Actions ─────────────────────────────────────────────

    fun onCallDriverClicked() {
        val state = _uiState.value
        val engagementId = state.engagementId
        val driverId = state.driverInfo.driverId
        val driverName = state.driverInfo.name.ifBlank { "Driver" }

        if (engagementId.isNotBlank() && driverId.isNotBlank()) {
            // Launch in-app WebRTC call instead of the phone dialer
            _uiEvents.tryEmit(
                ArrivingUiEvent.LaunchWebRtcCall(
                    engagementId = engagementId,
                    driverId = driverId,
                    driverName = driverName,
                    carModel = state.driverInfo.vehicleModel,
                    carColor = state.driverInfo.vehicleColor,
                    licensePlate = state.driverInfo.vehiclePlate,
                    driverProfileUrl = state.driverInfo.imageUrl
                )
            )
        } else {
            // Fallback: phone dialer if we somehow have no engagement/driver info
            val phone = state.driverInfo.phoneNumber
            if (phone.isNotBlank()) {
                _uiEvents.tryEmit(ArrivingUiEvent.OpenPhoneDialer(phone))
            }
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


    fun showUpdateFareSheet() {
        val currentFare = _uiState.value.fareAmount
        _uiState.update { it.copy(showUpdateFareSheet = true, currentRideFare = currentFare) }
    }

    fun dismissUpdateFareSheet() {
        _uiState.update { it.copy(showUpdateFareSheet = false) }
    }

    fun updateFinalFare(newFare: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = repository.updateMyFare(_uiState.value.engagementId, newFare)
            
            result
                .onSuccess { json ->
                    val flag = json.get("flag")?.asInt ?: 0
                    if (flag == 200) {
                        _uiEvents.emit(ArrivingUiEvent.ShowToast(MyApplication.getInstance().getString(R.string.fare_updated_successfully)))
                        // After successful update, we might want to refresh the full engagement data
                        // to get the new settled fare from the server.
                        refreshSession()
                    } else {
                        val msg = json.get("message")?.asString ?: "Failed to update fare"
                        _uiEvents.emit(ArrivingUiEvent.ShowError(msg))
                    }
                }
                .onFailure { e ->
                    _uiEvents.emit(ArrivingUiEvent.ShowError("Error updating fare: ${e.message}"))
                }
            
            _uiState.update { it.copy(isLoading = false, showUpdateFareSheet = false) }
        }
    }

    // ─── Internal Helpers ───────────────────────────────────────────────

    private fun mapStatusToPhase(status: Int): RidePhase = when (status) {
        EngagementStatus.ACCEPTED.getOrdinal() -> RidePhase.ACCEPTED      // 1: Driver heading to pickup
        EngagementStatus.ARRIVED.getOrdinal() -> RidePhase.ARRIVED       // 14: Driver at pickup
        EngagementStatus.STARTED.getOrdinal() -> RidePhase.STARTED       // 2: Ride in progress
        EngagementStatus.RIDE_ON_RIDE.getOrdinal() -> RidePhase.RIDE_ON_RIDE // 20: Next pickup queued
        EngagementStatus.ENDED.getOrdinal() -> RidePhase.UNKNOWN          // 3: Ended, status change will trigger refresh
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
        Log.i(TAG, "clearRideData: Stopping all polling and clearing ride state.")
        stopEtaPolling()
        stopCallbackTimer()
        stopReallocationPolling()
        android.util.Log.d("REALLOC_TIMER", "customer_cancel_clicked_from_reallocation")
        android.util.Log.d("REALLOC_TIMER", "timer_job_cancel_requested")
        reallocationTimerJob?.cancel()
        reallocationTimerJob = null
        android.util.Log.d("REALLOC_TIMER", "timer_job_cancelled_success")
        repository.savePreference(Preferences.RIDE_ARRIVED_TIME, "")
        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
        repository.savePreference(Preferences.LAST_SESSION_DATA, "")
        repository.savePreference(Preferences.KEY_EMERGENCY, "0")
        // Clear persisted reallocation expiry so a stale value can't restore a dead timer
        android.util.Log.d("REALLOC_TIMER", "preferences_timer_state_cleared")
        repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
        repository.savePreference(Preferences.KEY_REALLOCATION_DURATION_SEC, "0")
        
        val nextGeneration = _uiState.value.reallocationGenerationId + 1
        android.util.Log.d("REALLOC_TIMER", "in_memory_timer_state_cleared")
        android.util.Log.d("REALLOC_TIMER", "reallocation_generation_incremented")
        _uiState.update { ArrivingUiState(reallocationGenerationId = nextGeneration) }
    }

    /**
     * Public accessor so HomeActivity can synchronously clear ride state
     * when driver cancels the ride (foreground flow).
     */
    fun clearRideDataPublic() = clearRideData()


    // ─── Address updates from Activity results ──────────────────────────

    fun updatePickupAddress(address: String) {
        _uiState.update { it.copy(pickupAddress = address) }
    }

    fun updateDropAddress(address: String) {
        _uiState.update { it.copy(dropAddress = address) }
    }

    /**
     * Updates the destination coordinates and address in the UI state.
     * Optionally accepts a new fare which takes priority.
     */
    fun updateDestination(lat: Double, lng: Double, address: String, newFare: String = "") {
        val fareToApply = newFare.takeIf { it.isNotBlank() && it != "null" }
        if (fareToApply != null) {
            lastConfirmedFare = fareToApply
            lastConfirmedDestinationTimeMs = System.currentTimeMillis()
        }
        
        _uiState.update { it.copy(
            dropAddress = address,
            dropLocation = LatLng(lat, lng),
            fareAmount = fareToApply ?: it.fareAmount
        ) }
        
        val currentState = _uiState.value
        Log.d("ACTIVE_RIDE_FARE_STATE_AFTER_UPDATE", "uiFare=${currentState.fareAmount}, destinationName=${currentState.dropAddress}")
        
        // Immediate ETA fetch for the new destination via Socket (API Polling deprecated)
        /*
        viewModelScope.launch {
            fetchDriverETA()
        }
        */
    }

    private fun buildShareText(state: ArrivingUiState): String {
        val context = MyApplication.getInstance()
        return buildString {
            append(context.getString(R.string.share_ride_on_inride) + "\n")
            append(context.getString(R.string.share_driver_label) + state.driverInfo.name + "\n")
            append(context.getString(R.string.share_vehicle_label) + state.driverInfo.vehiclePlate + "\n")
            append(context.getString(R.string.share_from_label) + state.pickupAddress + "\n")
            append(context.getString(R.string.share_to_label) + state.dropAddress + "\n")
            if (state.shareEncryptedId.isNotBlank()) {
                append(context.getString(R.string.share_track_label) + "https://inride-admin.com/sharing-ecs/" + state.shareEncryptedId)
            }
        }
    }

    // ─── Callback Request ───

    fun requestCallback() {
        val currentTime = System.currentTimeMillis()
        val expiryTime = currentTime + 5 * 60 * 1000 // 5 minutes
        repository.savePreference(Preferences.KEY_CALLBACK_REQUEST_TIME, expiryTime.toString())
        startCallbackTimer(expiryTime)
        _uiState.update { it.copy(showSafetySheet = false) }
    }

    private fun startCallbackTimer(expiryTime: Long) {
        callbackTimerJob?.cancel()
        callbackTimerJob = viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val remainingSeconds = ((expiryTime - now) / 1000).toInt()
                if (remainingSeconds <= 0) {
                    _uiState.update { it.copy(callbackTimerSeconds = 0, emergencyState = EmergencyState.IDLE) }
                    repository.savePreference(Preferences.KEY_CALLBACK_REQUEST_TIME, "0")
                    break
                }
                _uiState.update { it.copy(callbackTimerSeconds = remainingSeconds) }
                delay(1000L)
            }
        }
    }

    fun stopCallbackTimer() {
        callbackTimerJob?.cancel()
        callbackTimerJob = null
        repository.savePreference(Preferences.KEY_CALLBACK_REQUEST_TIME, "0")
        _uiState.update { it.copy(callbackTimerSeconds = 0, emergencyState = EmergencyState.IDLE) }
    }

    // ─── Reallocation Logic ─────────────────────────────────────────────
    private var reallocationTimerJob: Job? = null
    var reallocationTimerDuration = 60
    private var reallocationOldEngagementId: String? = null

    fun startReallocation(
        engagementId: String,
        pickupAddress: String? = null,
        dropAddress: String? = null,
        pickupLat: Double? = null,
        pickupLng: Double? = null,
        dropLat: Double? = null,
        dropLng: Double? = null,
        fare: Double? = null,
        currency: String? = null,
        paymentDesc: String? = null,
        warning: String? = null,
        timerDuration: Int? = null,
        sessionId: String? = null,
        showTimeoutImmediately: Boolean = false,
        sessionStarted: Int? = null,
        rebookedAfterCancel: Boolean = false
    ) {
        if (_uiState.value.showReallocationTimeoutDialog && !showTimeoutImmediately) {
            logger.w("startReallocation: Ignoring call because timeout dialog is already showing.")
            return
        }

        logger.d("startReallocation: engagementId=$engagementId, showTimeoutImmediately=$showTimeoutImmediately, sessionStarted=$sessionStarted, rebookedAfterCancel=$rebookedAfterCancel")
        reallocationOldEngagementId = engagementId
        stopCallbackTimer()

        // Clear the old engagement data so that if the app is killed and restarted,
        // it doesn't incorrectly flash the old driver's "Arriving" state.
        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
        repository.savePreference(Preferences.LAST_SESSION_DATA, "")

        val parsedPickupLoc = if (pickupLat != null && pickupLng != null) LatLng(pickupLat, pickupLng) else null
        val parsedDropLoc = if (dropLat != null && dropLng != null) LatLng(dropLat, dropLng) else null

        val timerSec = timerDuration ?: 60
        reallocationTimerDuration = timerSec

        val isRebookedFlow = rebookedAfterCancel || (sessionStarted != null)
        val startVal = sessionStarted ?: 0

        // If resuming a rebooked flow, trust the saved duration over the default 30s.
        val effectiveTimerSec = if (isRebookedFlow) {
            val savedDuration = repository.getPreference(Preferences.KEY_REALLOCATION_DURATION_SEC).toIntOrNull()
            if (savedDuration != null && savedDuration > 0 && timerDuration == null) savedDuration else timerSec
        } else {
            timerSec
        }

        // For rebooked flow: prefer wall-clock remaining over stale sessionStarted from API.
        // If KEY_REALLOCATION_EXPIRY_MS is already stored and still valid, compute
        // initialProgress / initialTimerSeconds from it so the bar shows the correct
        // position immediately on kill+restore (no flicker from stale sessionStarted).
        val storedExpiryForInit = if (isRebookedFlow)
            repository.getPreference(Preferences.KEY_REALLOCATION_EXPIRY_MS).toLongOrNull()?.takeIf { it > System.currentTimeMillis() }
        else null
        val storedDurForInit = if (storedExpiryForInit != null)
            repository.getPreference(Preferences.KEY_REALLOCATION_DURATION_SEC).toIntOrNull()?.takeIf { it > 0 }
        else null

        val initialProgress = when {
            storedExpiryForInit != null && storedDurForInit != null -> {
                val rem = ((storedExpiryForInit - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
                val elapsed = (storedDurForInit - rem).coerceAtLeast(0)
                (elapsed.toFloat() / storedDurForInit.toFloat() * 100f).toInt().coerceIn(0, 100)
            }
            isRebookedFlow -> ((startVal.toFloat() / effectiveTimerSec.toFloat()) * 100).toInt().coerceIn(0, 100)
            else -> 0  // Non-rebooked: start empty, fills up as time passes
        }
        val initialTimerSeconds = when {
            storedExpiryForInit != null -> {
                ((storedExpiryForInit - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
            }
            isRebookedFlow -> (effectiveTimerSec - startVal).coerceAtLeast(0)
            else -> effectiveTimerSec
        }
        val parsedPickup = parsedPickupLoc ?: _uiState.value.pickupLocation

        _uiState.update { state ->
            state.copy(
                isReallocating = true,
                ridePhase = RidePhase.REALLOCATING,
                engagementId = engagementId,
                sessionId = sessionId ?: state.sessionId,
                pickupAddress = pickupAddress ?: state.pickupAddress,
                dropAddress = dropAddress ?: state.dropAddress,
                pickupLocation = parsedPickup,
                initialPickupLocation = state.initialPickupLocation ?: parsedPickup,
                dropLocation = parsedDropLoc ?: state.dropLocation,
                fareAmount = fare?.toString() ?: state.fareAmount,
                currency = currency ?: state.currency,
                paymentDescription = paymentDesc ?: state.paymentDescription,
                customerWarning = warning ?: state.customerWarning,
                showCustomerWarning = !warning.isNullOrBlank(),
                reallocationTimerSeconds = initialTimerSeconds,
                reallocationProgress = initialProgress
            )
        }

        // Ensure ETA polling is STOPPED during reallocation to prevent unnecessary API calls
        stopEtaPolling()

        val timeoutImmediatelyReason = when {
            showTimeoutImmediately -> "showTimeoutImmediately=true"
            isRebookedFlow && sessionStarted != null && sessionStarted >= effectiveTimerSec -> "sessionStarted=$sessionStarted >= effectiveTimerSec=$effectiveTimerSec"
            else -> null
        }
        if (timeoutImmediatelyReason != null) {
            reallocationTimerJob?.cancel()
            // Wipe stored expiry — no active timer
            repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
            _uiState.update { it.copy(
                showReallocationTimeoutDialog = true,
                isLoading = false,
                reallocationTimerSeconds = 0,
                reallocationProgress = 100
            ) }
            return
        }

        // For rebooked flow: if sessionStarted is null (e.g. from a fresh socket cancel event),
        // default to 0 so we can start the timer immediately rather than leaving it stuck.
        // The subsequent API call will sync the real value and restart the timer if needed.
        val effectiveSessionStarted = sessionStarted ?: 0

        // ── Persist wall-clock expiry so the timer survives app kill / background ──────────
        // expiryMs = now + remaining seconds = now + (duration - already-elapsed)
        // We write this BEFORE starting the in-process timer so that on any subsequent
        // process death the stored value is already available for restoration.
        if (isRebookedFlow) {
            val existingExpiryMs = repository.getPreference(Preferences.KEY_REALLOCATION_EXPIRY_MS).toLongOrNull() ?: 0L
            val existingDurationSec = repository.getPreference(Preferences.KEY_REALLOCATION_DURATION_SEC).toIntOrNull() ?: 0
            val durationChanged = existingDurationSec > 0 && existingDurationSec != timerSec
            
            // Do not reuse old expiry if it's from a previous cycle. 
            // We ensure this by checking if the session matches or if the customer already cleared it.
            // But if we're here and there's a valid existing expiry, it might be the same cycle. 
            // Wait, if driver cancels NEW booking, the existingExpiryMs will be 0 because we cleared it on new booking creation!
            // However, just to be safe, if we decide to NOT reuse:
            if (existingExpiryMs > System.currentTimeMillis() && !durationChanged) {
                logger.d("startReallocation: keeping existing expiry=$existingExpiryMs instead of resetting.")
            } else {
                if (durationChanged) {
                    logger.d("startReallocation: duration changed from $existingDurationSec to $timerSec, cancelling old timer job")
                    reallocationTimerJob?.cancel()
                }
                
                if (existingExpiryMs > System.currentTimeMillis()) {
                     android.util.Log.d("REALLOC_TIMER", "reused_old_expiry_blocked")
                     android.util.Log.d("REALLOC_TIMER", "existing_expiry_rejected_reason: duration_changed_or_cleared")
                } else if (existingExpiryMs > 0) {
                     android.util.Log.d("REALLOC_TIMER", "existing_expiry_rejected_reason: already_expired")
                } else {
                     android.util.Log.d("REALLOC_TIMER", "existing_expiry_rejected_reason: no_existing_expiry_or_cleared")
                }
                
                android.util.Log.d("REALLOC_TIMER", "driver_cancel_new_expiry_created")
                android.util.Log.d("REALLOC_TIMER", "fresh_expiry_created")
                val expiryMs = System.currentTimeMillis() + (timerSec.toLong() - effectiveSessionStarted.toLong()) * 1000L
                repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, expiryMs.toString())
                repository.savePreference(Preferences.KEY_REALLOCATION_DURATION_SEC, timerSec.toString())
                logger.d("startReallocation: persisted new expiry=$expiryMs (duration=$timerSec, elapsed=$effectiveSessionStarted, durationChanged=$durationChanged)")
            }
        } else {
        }

        // Start countdown timer
        startReallocationTimer(timerSec, effectiveSessionStarted, isRebookedFlow)
        // Start polling get_current_user_status every 3s to detect new driver or timeout
        startReallocationPolling()
    }

    private fun startReallocationTimer(duration: Int, sessionStarted: Int? = null, isRebookedFlow: Boolean = false) {
        // ── Idempotency guard: don't cancel a healthy wall-clock timer ─────────────────────────
        // Two triggers (push/socket + API response) may call startReallocation() within ms of each
        // other. Without this guard, the second call would cancel the first timer before it ticks.
        // IMPORTANT: skip the guard if the stored duration doesn't match the new duration — this
        // means the API has corrected a default value (e.g. push used 30s, API says 60s) and the
        // timer MUST restart on the correct duration.
        if (isRebookedFlow && reallocationTimerJob?.isActive == true) {
            val storedExpiry = repository.getPreference(Preferences.KEY_REALLOCATION_EXPIRY_MS).toLongOrNull() ?: 0L
            val storedDur = repository.getPreference(Preferences.KEY_REALLOCATION_DURATION_SEC).toIntOrNull() ?: 0
            val durationMatches = storedDur == 0 || storedDur == duration
            if (storedExpiry > System.currentTimeMillis() && durationMatches) {
                return
            }
        }
        reallocationTimerJob?.cancel()
        
        val currentGeneration = _uiState.value.reallocationGenerationId
        val currentSessionId = _uiState.value.sessionId
        val currentEngagementId = _uiState.value.engagementId
        android.util.Log.d("REALLOC_TIMER", "start_timer_session_id: $currentSessionId")
        android.util.Log.d("REALLOC_TIMER", "start_timer_engagement_id: $currentEngagementId")
        android.util.Log.d("REALLOC_TIMER", "start_timer_generation_id: $currentGeneration")
        
        reallocationTimerJob = viewModelScope.launch {
            // ── Coroutine lifecycle hook — fires on completion/cancellation/exception ──────
            coroutineContext[kotlinx.coroutines.Job]!!.invokeOnCompletion { cause ->
            }
            // ── Scope health check ────────────────────────────────────────────────────────
            val intervalMs = 1000L

            if (isRebookedFlow) {
                // ── Wall-clock anchored countdown ──────────────────────────────────────────
                // Read the absolute expiry time we persisted in startReallocation().
                // This means even if the app is killed and relaunched mid-countdown the timer
                // continues from the correct remaining value instead of restarting.
                val rawExpiry = repository.getPreference(Preferences.KEY_REALLOCATION_EXPIRY_MS)
                val expiryMs = rawExpiry.toLongOrNull()?.takeIf { it > 0L }

                val savedDuration = repository.getPreference(Preferences.KEY_REALLOCATION_DURATION_SEC).toIntOrNull()
                val effectiveDuration = if (savedDuration != null && savedDuration > 0) savedDuration else duration


                if (expiryMs != null) {
                    val initialRemaining = ((expiryMs - System.currentTimeMillis()) / 1000L).toInt()
                    logger.d("startReallocationTimer: wall-clock mode, expiryMs=$expiryMs duration=$effectiveDuration")
                    // ── PRE-WHILE diagnostic ─────────────────────────────────────────────────
                    try {
                        while (isActive) {
                            if (_uiState.value.reallocationGenerationId != currentGeneration) {
                                android.util.Log.d("REALLOC_TIMER", "old_timer_tick_blocked_generation_mismatch")
                                break
                            }
                            
                            val remaining = ((expiryMs - System.currentTimeMillis()) / 1000L)
                                .toInt().coerceAtLeast(0)
                            
                            android.util.Log.d("REALLOC_TIMER", "timer_tick: $remaining")
                            
                            _uiState.update { state ->
                                state.copy(
                                    reallocationTimerSeconds = remaining,
                                    reallocationProgress = (((effectiveDuration - remaining).toFloat() / effectiveDuration.toFloat()) * 100f)
                                        .toInt().coerceIn(0, 100)
                                )
                            }
                            if (remaining <= 0) break
                            delay(intervalMs)
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        // Timer was cancelled externally (e.g. new driver assigned, clearRideData).
                        // Log it for diagnosis then rethrow — CancellationException must propagate.
                        throw e
                    } catch (e: Exception) {
                    }

                    if (isActive) {
                        logger.w("startReallocationTimer: wall-clock timer expired (duration=$effectiveDuration)")
                        if (_uiState.value.isReallocating) {
                            // Wipe stored expiry — timer has run to completion
                            repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                            stopReallocationPolling()
                            _uiState.update { state ->
                                state.copy(
                                    reallocationTimerSeconds = 0,
                                    reallocationProgress = 100,
                                    showReallocationTimeoutDialog = true,
                                    isLoading = false
                                )
                            }
                        }
                    }
                    return@launch
                }

                // ── Fallback: no persisted expiry (should not occur in normal flow) ────────
                logger.w("startReallocationTimer: no stored expiry, falling back to in-memory counter")
                var elapsed = sessionStarted ?: 0
                while (isActive && elapsed < duration) {
                    _uiState.update { state ->
                        state.copy(
                            reallocationTimerSeconds = (duration - elapsed).coerceAtLeast(0),
                            reallocationProgress = ((elapsed.toFloat() / duration.toFloat()) * 100).toInt().coerceIn(0, 100)
                        )
                    }
                    delay(intervalMs)
                    elapsed++
                }
                if (isActive && elapsed >= duration) {
                    logger.w("startReallocationTimer: fallback timer expired (elapsed=$elapsed >= duration=$duration)")
                    if (_uiState.value.isReallocating) {
                        _uiState.update { state ->
                            state.copy(
                                reallocationTimerSeconds = 0,
                                reallocationProgress = 100,
                                showReallocationTimeoutDialog = true,
                                isLoading = false
                            )
                        }
                    }
                }
            } else {
                // ── Non-rebooked flow: simple in-memory countdown ──────────────────────────
                // Progress fills 0→100 as time elapses (elapsed/total), consistent with rebooked path.
                var timeLeft = duration
                while (isActive && timeLeft > 0) {
                    val elapsed = duration - timeLeft
                    _uiState.update { state ->
                        state.copy(
                            reallocationTimerSeconds = timeLeft,
                            reallocationProgress = ((elapsed.toFloat() / duration.toFloat()) * 100).toInt().coerceIn(0, 100)
                        )
                    }
                    delay(intervalMs)
                    timeLeft--
                }
                if (isActive && timeLeft <= 0) {
                    logger.w("startReallocationTimer: Timer expired, calling cancelMyBidForReallocation")
                    if (_uiState.value.isReallocating) {
                        val state = _uiState.value
                        val idToCancel = state.engagementId.ifEmpty { state.sessionId }
                        cancelMyBidForReallocation(idToCancel)
                    }
                }
            }
        }
    }

    fun retryReallocation() {
        if (!_uiState.value.showReallocationTimeoutDialog) return
        
        Log.i("RETRY_FLOW", "retry_clicked")
        
        cancelCancelRideNotification()
        
        // Stop old polling/timers before modifying state
        stopSessionPolling()
        reallocationTimerJob?.cancel()
        repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
        Log.i("RETRY_FLOW", "old_reallocation_timer_cancelled")

        val state = _uiState.value
        val nextGenerationId = state.retryGenerationId + 1
        Log.i("RETRY_FLOW", "new_retry_generation_created: $nextGenerationId")

        // Update UI state early: clear dialogs, set retryInProgress, bump generation
        _uiState.update { it.copy(
            showReallocationTimeoutDialog = false,
            retryInProgress = true,
            retryGenerationId = nextGenerationId,
            sessionId = "",
            engagementId = ""
        ) }
        Log.i("RETRY_FLOW", "old_reallocation_state_cleared")
        Log.i("RETRY_FLOW", "retry_in_progress_true")

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val savedJson = repository.getPreference("LAST_START_BID_PARAMS")
            val params = try {
                if (savedJson.isNotEmpty()) {
                    gson.fromJson(savedJson, Map::class.java) as? MutableMap<String, String>
                } else null
            } catch (e: Exception) {
                null
            }?.let { HashMap(it) } ?: HashMap<String, String>()

            params["client_id"] = "EEBUOvQq7RRJBxJm"
            params["access_token"] = repository.getPreference(Preferences.ACCESS_TOKEN)
            params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
            
            state.pickupLocation?.let {
                params["latitude"] = it.latitude.toString()
                params["longitude"] = it.longitude.toString()
            }
            state.dropLocation?.let {
                params["op_drop_latitude"] = it.latitude.toString()
                params["op_drop_longitude"] = it.longitude.toString()
            }
            if (!state.pickupAddress.isNullOrBlank()) {
                params["pickup_location_address"] = state.pickupAddress
            }
            if (!state.dropAddress.isNullOrBlank()) {
                params["drop_location_address"] = state.dropAddress
            }
            
            val shortPickup = repository.getPreference(Preferences.KEY_SOURCE_NAME_SHORT)
            params["short_picup_address"] = shortPickup.ifEmpty { params["pickup_location_address"] ?: "" }
            
            val shortDrop = repository.getPreference(Preferences.KEY_DESTINATION_NAME_SHORT)
            params["short_drop_address"] = shortDrop.ifEmpty { params["drop_location_address"] ?: "" }
            
            if (!state.fareAmount.isNullOrBlank()) {
                val roundedFare = kotlin.math.round(state.fareAmount.toDoubleOrNull() ?: 0.0).toLong().toString()
                params["fare"] = roundedFare
            }
            
            // Note: we use 'state.sessionId' here which is the old session captured before clearing
            if (!state.sessionId.isNullOrBlank()) {
                params["session_id"] = state.sessionId
            }
            
            params["rebooked_after_cancel"] = "1"
            params["is_missed"] = "false"
            
            HomeUtil().putDefaultParams(params)
            
            logger.d("RIDE_REALLOCATION_LOG retryReallocation params: $params")
            Log.i("RETRY_FLOW", "retry_start_api_called")
            
            val result = repository.startBid(params)
            result.onSuccess { responseObj ->
                logger.d("RIDE_REALLOCATION_LOG retryReallocation success: $responseObj")
                Log.i("RETRY_FLOW", "retry_start_api_success")
                
                val dataObj = responseObj.getAsJsonObject("data")
                val newSessionId = dataObj?.get("session_id")?.asString ?: ""
                val newEngagementId = dataObj?.get("engagement_id")?.asString ?: ""
                
                if (newSessionId.isNotBlank()) Log.i("RETRY_FLOW", "retry_new_session_id: $newSessionId")
                if (newEngagementId.isNotBlank()) Log.i("RETRY_FLOW", "retry_new_engagement_id: $newEngagementId")
                
                _uiState.update { it.copy(
                    isLoading = false,
                    isReallocating = true,
                    ridePhase = RidePhase.REALLOCATING,
                    sessionId = newSessionId,
                    engagementId = newEngagementId
                ) }
                
                val timerPref = repository.getPreference(Preferences.SESSION_TIMER)
                val timerSec = timerPref.toIntOrNull() ?: reallocationTimerDuration

                // Persist a fresh wall-clock expiry for the retry session
                val retryExpiryMs = System.currentTimeMillis() + timerSec.toLong() * 1000L
                repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, retryExpiryMs.toString())
                repository.savePreference(Preferences.KEY_REALLOCATION_DURATION_SEC, timerSec.toString())
                logger.d("retryReallocation: persisted fresh expiry=$retryExpiryMs duration=$timerSec")

                startReallocationTimer(timerSec, sessionStarted = 0, isRebookedFlow = true)
                
            }.onFailure { e ->
                logger.e("retryReallocation startBid failed: ${e.message}")
                _uiState.update { it.copy(
                    isLoading = false,
                    retryInProgress = false
                ) }
                Log.i("RETRY_FLOW", "retry_in_progress_false")
            }
        }
    }


    private fun cancelMyBidForReallocation(engagementId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.cancelRideBid(engagementId, "Taking too long to accept")
            result.onSuccess {
                logger.d("cancelMyBidForReallocation success")
                repository.savePreference(Preferences.LAST_RIDE_DATA, "")
                clearRideData()
                
                // Return to Find Driver screen (RIDE_CANCEL_SILENT)
                _uiEvents.emit(ArrivingUiEvent.NavigateToHome("RIDE_CANCEL_SILENT"))
            }.onFailure { e ->
                logger.e("cancelMyBidForReallocation failed: ${e.message}")
                repository.savePreference(Preferences.LAST_RIDE_DATA, "")
                clearRideData()
                
                _uiEvents.emit(ArrivingUiEvent.NavigateToHome("RIDE_CANCEL_SILENT"))
            }
        }
    }

    fun dismissReallocationTimeoutDialog() {
        if (!_uiState.value.showReallocationTimeoutDialog) return

        cancelCancelRideNotification()

        val state = _uiState.value
        val idToCancel = state.engagementId.ifEmpty { state.sessionId }
        
        if (idToCancel.isNotEmpty()) {
            logger.d("dismissReallocationTimeoutDialog: Calling cancel API for engagement $idToCancel")
            cancelMyBidForReallocation(idToCancel)
        } else {
            // Fallback if we somehow have no ID to cancel
            stopReallocationPolling()
            reallocationTimerJob?.cancel()
            reallocationTimerJob = null
            repository.savePreference(Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
            repository.savePreference(Preferences.KEY_REALLOCATION_DURATION_SEC, "0")

            repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
            repository.savePreference(Preferences.LAST_SESSION_DATA, "")
            repository.savePreference(Preferences.LAST_RIDE_DATA, "")

            _uiState.update { it.copy(
                showReallocationTimeoutDialog = false,
                isReallocating = false
            ) }

            viewModelScope.launch {
                _uiEvents.emit(ArrivingUiEvent.NavigateToHome("RIDE_CANCEL_SILENT"))
            }
        }
    }

    /** User tapped OK on the "no driver found" dialog — go home. */
    fun dismissLookingTimeoutDialog() {
        Log.d(TAG, "LOOKING_TIMER: dismissLookingTimeoutDialog → NavigateToHome")

        // Stop session polling and looking timer so stale ticks cannot re-show the dialog
        // on the next ride after the user taps OK.
        stopSessionPolling()
        stopLookingTimer()

        // Clear session data so it is not restored on cold start
        repository.savePreference(Preferences.LAST_ENGAGEMENT_DATA, "")
        repository.savePreference(Preferences.LAST_SESSION_DATA, "")
        repository.savePreference(Preferences.LAST_RIDE_DATA, "")

        _uiState.update { it.copy(showLookingTimeoutDialog = false) }
        viewModelScope.launch {
            _uiEvents.emit(ArrivingUiEvent.NavigateToHome())
        }
    }

    private fun cancelCancelRideNotification() {
        try {
            val context = com.inride.client.core.util.MyApplication.getInstance()
            val nm = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            nm.cancel(com.inride.client.core.fcm.NotificationConstant.DRIVER_CANCEL_NOTIFICATION_ID)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /** User tapped Retry on the "no driver found" dialog — re-trigger a session search. */
    fun retryLooking() {
        Log.d(TAG, "LOOKING_TIMER: retryLooking → refreshing session")
        _uiState.update { it.copy(showLookingTimeoutDialog = false) }
        refreshSession()
    }

    // ─── Lifecycle ──────────────────────────────────────────────────────

    override fun onCleared() {
        super.onCleared()
        stopEtaPolling()
    }

    private fun parseLastRideFromSocketMap(data: Map<*, *>?): LastRide? {
        if (data == null) return null
        try {
            val driverInfoObj = data["driver_info"]
            val dInfo = when (driverInfoObj) {
                is org.json.JSONObject -> {
                    DriverInfo(
                        id = driverInfoObj.optInt("user_id", -1).takeIf { it != -1 },
                        name = driverInfoObj.optString("driver_name").takeIf { it.isNotBlank() } ?: driverInfoObj.optString("user_name", ""),
                        userImage = driverInfoObj.optString("user_image", ""),
                        phoneNo = driverInfoObj.optString("phone_no", ""),
                        driverCarNo = driverInfoObj.optString("vehicle_no", "")
                    )
                }
                is Map<*, *> -> {
                    DriverInfo(
                        id = driverInfoObj["user_id"]?.toString()?.toIntOrNull(),
                        name = driverInfoObj["driver_name"]?.toString()?.takeIf { it.isNotBlank() } ?: driverInfoObj["user_name"]?.toString(),
                        userImage = driverInfoObj["user_image"]?.toString(),
                        phoneNo = driverInfoObj["phone_no"]?.toString(),
                        driverCarNo = driverInfoObj["vehicle_no"]?.toString()
                    )
                }
                else -> null
            }

            val lastRide = LastRide(
                engagementId = data["engagement_id"]?.toString()?.toIntOrNull(),
                fare = data["total_fare"]?.toString()?.toDoubleOrNull(),
                toPay = data["to_pay"]?.toString()?.toIntOrNull(),
                currency = data["currency"]?.toString(),
                paymentPreference = data["payment_preference"]?.toString()?.toIntOrNull(),
                paidUsingWallet = data["paid_using_wallet"]?.toString()?.toDoubleOrNull(),
                driverInfo = dInfo
            )
            
            return if (lastRide.engagementId != null) lastRide else null
        } catch (e: Exception) {
            Log.e(TAG, "parseLastRideFromSocketMap failed", e)
            return null
        }
    }
}
