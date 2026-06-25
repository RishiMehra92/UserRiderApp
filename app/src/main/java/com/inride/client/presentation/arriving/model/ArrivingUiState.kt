package com.inride.client.presentation.arriving.model

import com.google.android.gms.maps.model.LatLng
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo

/**
 * Represents the current ride status in the arriving/ride-in-progress flow.
 */
enum class RidePhase {
    ACCEPTED,        // Driver accepted, heading to pickup
    ARRIVED,         // Driver at pickup, waiting for customer
    STARTED,         // Ride in progress, heading to destination
    RIDE_ON_RIDE,    // Current ride done, next pickup queued
    WAITING_SESSION, // Session exists, waiting for driver assignment
    REALLOCATING,    // Driver cancelled, finding another driver
    UNKNOWN
}

/**
 * Core UI state for the Arriving Driver screen.
 * Exposed as StateFlow from ViewModel → observed by Activity/Compose.
 */
data class ArrivingUiState(
    // Ride phase
    val ridePhase: RidePhase = RidePhase.UNKNOWN,
    val currentStatus: Int = 0,
    val sessionId: String = "",
    val engagementId: String = "",
    val isRideOnRide: Boolean = false,
    val isRor: Int = 0,
    val activeTargetLocation: LatLng? = null,
    val activeRideStatus: Int = 0,

    // True when the driver is still finishing another ride (ROR active).
    // Drives: "Arriving" label, disabled Chat/Call/Share/EditDest/UpdateLocation.
    val isRideOnRideActive: Boolean = false,

    // Driver info
    val driverInfo: DriverUiInfo = DriverUiInfo(),

    // Locations
    val initialPickupLocation: LatLng? = null,
    val pickupLocation: LatLng? = null,
    val dropLocation: LatLng? = null,
    val driverLocation: LatLng? = null,
    val previousDriverLocation: LatLng? = null,

    // ETA
    val etaMinutes: String = "",
     val etaLabel: String = "",

    // Fare & payment
    val fareAmount: String = "",
    val currency: String = "",
    val paymentDescription: String = "",

    // Addresses
    val pickupAddress: String = "",
    val dropAddress: String = "",

    // Cancellation
    val canCancel: Boolean = true,
    val cancellationCharge: String = "",
    val freeCancellationTimeLeft: String = "",

    // Emergency
    val emergencyState: EmergencyState = EmergencyState.IDLE,
    val emergencyNumber: String = "",

    // Safety toolkit
    val showSafetySheet: Boolean = false,
    val showEmergencySheet: Boolean = false,
    val safetyCallEnabled: Boolean = true,
    val safetyMessage: String = "",

    // Waiting time
    val waitingTimeInfo: WaitingTimeInfo = WaitingTimeInfo(),

    // Company/fleet info
    val companyInfo: CompanyInfo? = null,
    val companyLogoUrl: String = "",

    // Promo/coupon
    val promoName: String = "",
    val hasPromo: Boolean = false,

    // Chat
    val hasUnreadChat: Boolean = false,
    val totalMessages: Int = 0,

    // Customer warning
    val customerWarning: String = "",
    val showCustomerWarning: Boolean = false,

    // Looking-for-driver countdown timer (WAITING_SESSION state).
    // Driven by sessionRequestTime from backend; persisted across app kills.
    val lookingTimerSeconds: Int = 0,       // remaining seconds (counts down to 0)
    val lookingTotalSeconds: Int = 0,       // sessionRequestTime (used for progress fraction)
    val lookingProgress: Float = 0f,        // 0f..1f for LinearProgressIndicator

    // ROR (Ride on Ride) banner
    val showDriverFinishingBanner: Boolean = false,

    // Slot matched — hides update fare
    val isSlotMatched: Boolean = false,

    // Edit destination
    val canEditDestination: Boolean = true,

    // Loading states
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,

    // Engagement data (raw, for passing to helpers)
    val lastEngagementInfo: LastEngagementInfo? = null,

    // Update fare sheet (Offer Fare)
    val showUpdateFareSheet: Boolean = false,
    val currentRideFare: String = "",

    // Share ride
    val shareEncryptedId: String = "",

    // Connection & Retries
    val isSocketEtaActive: Boolean = false,
    val etaSource: String = "API", // "API" or "SOCKET"
    val apiRetryCount: Int = 0,
    val socketRetryCount: Int = 0,
    val showTryAgainDialog: Boolean = false,

    // Callback timer
    val callbackTimerSeconds: Int = 0,

    // Looking-for-driver timeout dialog (flag 131 or natural timer expiry)
    val showLookingTimeoutDialog: Boolean = false,

    // Reallocation state
    val isReallocating: Boolean = false,
    val reallocationProgress: Int = 100,
    val reallocationTimerSeconds: Int = 0,
    val showReallocationTimeoutDialog: Boolean = false,
    val showReallocationCancelConfirmDialog: Boolean = false,

    // Retry Tracking
    val retryGenerationId: Int = 0,
    val reallocationGenerationId: Int = 0,
    val retryInProgress: Boolean = false,

    // Error
    val errorMessage: String? = null
)

data class DriverUiInfo(
    val driverId: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val imageUrl: String = "",
    val rating: String = "",
    val vehiclePlate: String = "",
    val showSimpleVehiclePlate: Boolean = false,
    val vehicleBrand: String = "",
    val vehicleModel: String = "",
    val vehicleColor: String = "",
    val carImageUrl: String = "",
    val markerIcon: String = "",
    /** Structured plate from API — non-null with non-empty lists when plate_structure is present. */
    val plateStructure: com.inride.client.domain.models.LoginOtp.PlateStructure? = null
)

enum class EmergencyState {
    IDLE,
    CALLING,
    ACTIVE,
    DISABLING
}

data class WaitingTimeInfo(
    val showFreeWaiting: Boolean = false,
    val freeWaitingTime: String = "",
    val showPaidWaiting: Boolean = false,
    val paidWaitingTime: String = ""
)

data class CompanyInfo(
    val name: String = "",
    val nameAr: String = "",
    val licenseNumber: String = "",
    val rating: String = "",
    val contactNumber: String = "",
    val logoUrl: String = ""
)

/**
 * One-shot UI events (navigation, toasts, dialogs).
 * Consumed once by the Activity via SharedFlow.
 */
sealed class ArrivingUiEvent {
    data class ShowToast(val message: String) : ArrivingUiEvent()
    data class ShowFareUpdateDialog(val newFare: String, val currency: String) : ArrivingUiEvent()
    data class NavigateToHome(val type: String = "1") : ArrivingUiEvent()
    data class NavigateToRating(val lastRideJson: String) : ArrivingUiEvent()
    data class NavigateToChat(val engagementId: String) : ArrivingUiEvent()
    data class OpenPhoneDialer(val phoneNumber: String) : ArrivingUiEvent()
    /** Launch in-app WebRTC call to the driver (customer = caller, driver = callee). */
    data class LaunchWebRtcCall(
        val engagementId: String,
        val driverId: String,
        val driverName: String,
        val carModel: String = "",
        val carColor: String = "",
        val licensePlate: String = "",
        val driverProfileUrl: String = ""
    ) : ArrivingUiEvent()
    data class ShareRideDetails(val shareText: String) : ArrivingUiEvent()
    object ShowCancellationDialog : ArrivingUiEvent()
    object RefreshLoginSession : ArrivingUiEvent()
    data class ShowError(val message: String) : ArrivingUiEvent()

    /** Emitted after pickup location is confirmed — Activity updates map markers directly. */
    data class PickupLocationConfirmed(
        val lat: Double,
        val lng: Double,
        val address: String
    ) : ArrivingUiEvent()

    /** Emitted after update_locationV8 succeeds — Activity shows the API response message in a popup. */
    data class ShowLocationUpdateSuccessPopup(val message: String) : ArrivingUiEvent()
}

data class PickupUpdateData(
    val lat: Double,
    val lng: Double,
    val address: String,
    val newFare: String,
    val oldFare: String
)
