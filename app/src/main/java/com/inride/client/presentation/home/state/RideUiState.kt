package com.inride.client.presentation.home.state

import com.inride.client.Models.regionfare.RegionFareModel

/**
 * Immutable UI state for ride lifecycle data.
 */
data class RideUiState(
    val rideStatus: String = "",
    val regionFare: RegionFareModel? = null,
    val promoApplied: Boolean = false,
    val promoDiscount: String = "",
    val isDriverSearching: Boolean = false,
    val isScheduled: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String = ""
)
