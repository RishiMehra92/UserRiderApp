package com.inride.client.presentation.arriving

/**
 * UI State for the ArrvingDriverActivityNew
 *
 * This data class represents the complete state of the driver arriving/in-ride screen.
 * It manages:
 * - Ride information (status, driver details, engagement/session IDs)
 * - Vehicle information (brand, model, color)
 * - Location data (source, destination, driver position, ring-on-ride position)
 * - Fare information (amount, currency, payment description)
 * - Address information (pickup and drop locations)
 * - UI visibility states for various UI elements
 * - Promotion and warning messages
 * - Company information for taxi rides
 * - Safety and emergency states
 * - Timer states (free waiting time, paid waiting time, hourly booking)
 * - Loading states for async operations
 * - Hourly booking slot information
 *
 * The status field correlates with [com.inride.client.domain.models.EngagementStatus]:
 * - ACCEPTED (ordinal 1) - driver accepted, on the way
 * - ARRIVED (ordinal 3) - driver arrived at pickup
 * - STARTED (ordinal 2) - ride started
 * - RIDE_ON_RIDE (ordinal 20) - driver finishing another ride
 */
data class ArrvingDriverUiState(
    // ==================== Ride Information ====================
    /** Current engagement status (EngagementStatus ordinal) */
    val currentStatus: Int = 0,
    /** Unique engagement/booking identifier */
    val engagementId: String = "",
    /** Session identifier */
    val sessionId: String = "",
    /** Driver's display name */
    val driverName: String = "",
    /** Driver's phone number */
    val driverNumber: String = "",
    /** Driver's unique identifier */
    val driverId: String = "",
    /** Vehicle registration/license plate number */
    val driverCarPlate: String = "",
    /** ETA in seconds */
    val driverEta: Int = 0,
    /** ETA display string (e.g., "5 mins") */
    val timeToReach: String = "0",
    /** Driver profile image URL */
    val driverImage: String = "",
    /** Encrypted share identifier for ride tracking */
    val shareEncryptedId: String = "",

    // ==================== Vehicle Information ====================
    /** Vehicle brand (e.g., "Toyota") */
    val vehicleBrand: String = "",
    /** Vehicle model (e.g., "Fortuner") */
    val vehicleModel: String = "",
    /** Vehicle color */
    val vehicleColor: String = "",

    // ==================== Location Information ====================
    /** Pickup location latitude */
    val sourceLatitude: Double = 0.0,
    /** Pickup location longitude */
    val sourceLongitude: Double = 0.0,
    /** Drop location latitude */
    val destinationLatitude: Double = 0.0,
    /** Drop location longitude */
    val destinationLongitude: Double = 0.0,
    /** Driver's current latitude */
    val driverLatitude: Double = 0.0,
    /** Driver's current longitude */
    val driverLongitude: Double = 0.0,
    /** Ring-on-Ride (previous ride) location latitude */
    val rorLatitude: Double = 0.0,
    /** Ring-on-Ride (previous ride) location longitude */
    val rorLongitude: Double = 0.0,

    // ==================== Fare Information ====================
    /** Fare amount as string */
    val fareAmount: String = "",
    /** Currency code (e.g., "INR", "USD") */
    val currency: String = "",
    /** Payment method description */
    val paymentDescription: String = "",

    // ==================== Address Information ====================
    /** Formatted pickup/source address */
    val pickupAddress: String = "",
    /** Formatted drop/destination address */
    val dropAddress: String = "",

    // ==================== Visibility States ====================
    /** Whether driver is finishing a Ring-on-Ride (previous booking) */
    val isRoR: Boolean = false,
    /** Show cancel ride button */
    val showCancelRide: Boolean = true,
    /** Show update fare dialog trigger */
    val showUpdateFare: Boolean = false,
    /** Show button to focus on current polyline */
    val showCurrentPolylineBtn: Boolean = true,
    /** Show banner that driver is finishing another ride */
    val showDriverFinishAnother: Boolean = false,
    /** Show call driver button */
    val showCallDriver: Boolean = true,
    /** Show audio call option (voice call) */
    val showAudioCall: Boolean = false,
    /** Show drop location marker on map */
    val showDropLocation: Boolean = true,
    /** Show "looking for driver" state in rebook scenario */
    val showRebookLooking: Boolean = false,
    /** Show unread chat badge */
    val showChatBadge: Boolean = false,

    // ==================== Promotion & Warnings ====================
    /** Promotional text to display */
    val promotionText: String = "",
    /** Show promotion banner */
    val showPromotion: Boolean = false,
    /** Customer warning message (e.g., traffic warnings) */
    val customerWarning: String = "",
    /** Show customer warning banner */
    val showCustomerWarning: Boolean = false,

    // ==================== Company Information ====================
    /** Show taxi company details (for taxi/rental rides) */
    val showCompanyInfo: Boolean = false,
    /** Taxi company name */
    val taxiCompanyName: String = "",
    /** Taxi license/permit number */
    val licenseNo: String = "",
    /** Company rating (e.g., "4.5") */
    val companyRating: String = "",

    // ==================== Safety & Emergency ====================
    /** Emergency/SOS is currently active */
    val isEmergencyActive: Boolean = false,

    // ==================== Timer States ====================
    /** Show free waiting time counter */
    val showFreeWaitingTime: Boolean = false,
    /** Show paid waiting time counter */
    val showPaidWaitingTime: Boolean = false,
    /** Free waiting time display (e.g., "05:30") */
    val freeWaitingTimeText: String = "00:00",
    /** Paid waiting time display (e.g., "02:15") */
    val paidWaitingTimeText: String = "00:00",
    /** Show hourly booking timer */
    val showHourlyTimer: Boolean = false,

    // ==================== Loading States ====================
    /** Show general loading indicator */
    val isLoading: Boolean = false,
    /** Show safety-related loading indicator */
    val isSafetyLoading: Boolean = false,

    // ==================== UI Assets ====================
    /** Driver marker icon URL for map */
    val markerIconUrl: String = "",

    // ==================== Display Strings ====================
    /** ETA display text for bottom sheet */
    val etaDisplayText: String = "",
    /** Text for cancel button (may vary based on status) */
    val cancelButtonText: String = "",

    // ==================== Bottom Sheet Control ====================
    /** Whether bottom sheet is draggable */
    val isBottomSheetDraggable: Boolean = true,

    // ==================== Hourly Booking ====================
    /** Hourly slot matched with driver */
    val slotMatched: Boolean = false,
    /** Booked hour duration */
    val slotHour: Double = 0.0
)

/**
 * One-time events emitted by the ViewModel to trigger navigation or UI actions in the Activity.
 *
 * Unlike [ArrvingDriverUiState] which represents continuous state, these events are consumed
 * once and typically trigger side effects like navigation, showing dialogs, or displaying toasts.
 */
sealed class ArrvingDriverEvent {
    /** Display a toast message */
    data class ShowToast(val message: String) : ArrvingDriverEvent()

    /** Navigate back to home screen */
    data class NavigateToHome(val rideCancel: Boolean = false) : ArrvingDriverEvent()

    /** Navigate to ride rating screen after completion */
    data object NavigateToRating : ArrvingDriverEvent()

    /** Navigate to login screen (session expired or unauthorized) */
    data object NavigateToLogin : ArrvingDriverEvent()

    /** User session has expired, show appropriate message */
    data object SessionExpired : ArrvingDriverEvent()

    /** Open chat with customer */
    data class OpenChat(
        val engagementId: String,
        val customerId: String,
        val driverId: String,
        val customerName: String,
        val vehicleDetail: String,
        val userImage: String
    ) : ArrvingDriverEvent()

    /** Show dialog to update ride fare */
    data class OpenUpdateFareDialog(
        val message: String,
        val rideId: Int,
        val fare: String
    ) : ArrvingDriverEvent()

    /** Fare update was accepted by customer */
    data class UpdateFareAccepted(
        val fare: String,
        val currency: String,
        val paymentDescription: String
    ) : ArrvingDriverEvent()

    /** Generic error occurred, show error dialog */
    data object ShowSomethingWentWrong : ArrvingDriverEvent()

    /** Show error with message */
    data class ShowError(val message: String) : ArrvingDriverEvent()

    /** Start driver timer for looking state in rebook scenarios */
    data class StartLookingDriverTimer(val sessionTimer: Int) : ArrvingDriverEvent()

    /** Refresh login session data from server */
    data object RefreshLoginData : ArrvingDriverEvent()
}
