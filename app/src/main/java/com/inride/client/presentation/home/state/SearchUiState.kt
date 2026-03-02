package com.inride.client.presentation.home.state

/**
 * Immutable UI state for search/autocomplete data.
 */
data class SearchUiState(
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String = ""
)
