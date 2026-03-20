package com.inride.client.presentation.lookingfordriver.ui

/**
 * UI State for LookingForDriverActivityNew.
 *
 * Represents the state while the system is searching for an available driver.
 */
data class LookingForDriverUiState(
    /** Drop/destination address to display */
    val dropAddress: String = "",
    /** Source latitude */
    val sourceLatitude: Double = 0.0,
    /** Source longitude */
    val sourceLongitude: Double = 0.0,
    /** Destination latitude */
    val destinationLatitude: Double = 0.0,
    /** Destination longitude */
    val destinationLongitude: Double = 0.0,
    /** Whether polyline is being loaded */
    val isPolylineLoading: Boolean = true,
    /** Whether cancel ride API call is in progress */
    val isCancelLoading: Boolean = false,
    /** Whether to show the cancel confirmation dialog */
    val showCancelDialog: Boolean = false,
)

sealed class LookingForDriverEvent {
    /** Navigate to HomeActivityNew after successful cancel */
    data object NavigateToHome : LookingForDriverEvent()
    /** Session expired, navigate to login */
    data object SessionExpired : LookingForDriverEvent()
    /** Show generic error dialog */
    data object ShowSomethingWentWrong : LookingForDriverEvent()
    /** Show toast message */
    data class ShowToast(val message: String) : LookingForDriverEvent()
}
