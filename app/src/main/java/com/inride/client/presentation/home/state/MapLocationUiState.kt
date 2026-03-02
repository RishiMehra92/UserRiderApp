package com.inride.client.presentation.home.state

/**
 * Immutable UI state for map and location data.
 */
data class MapLocationUiState(
    val currentAddress: String = "",
    val currentCity: String = "",
    val hasDirections: Boolean = false,
    val hasPolyline: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String = ""
)
