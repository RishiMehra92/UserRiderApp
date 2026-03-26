package com.inride.client.presentation.savedplace

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.data.repository.SavedPlaceSearchRepository
import com.inride.client.data.repository.SavedPlaceSearchRepository.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for AddSavedPlaceActivityNew.
 * Handles debounced address search with priority-based providers.
 */
@HiltViewModel
class AddSavedPlaceViewModel @Inject constructor(
    private val repository: SavedPlaceSearchRepository
) : ViewModel() {

    companion object {
        private const val TAG = "AddSavedPlaceVM"
        private const val DEBOUNCE_MS = 300L
    }

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private var searchJob: Job? = null

    /**
     * Debounced search — cancels previous search if user is still typing.
     * Only triggers when query length > 3 and length is even (matches old behavior).
     */
    fun onSearchQueryChanged(
        query: String,
        searchSequenceJson: String,
        lat: String,
        lng: String,
        language: String,
        googleMapKey: String
    ) {
        searchJob?.cancel()

        if (query.length < 2) {
            _searchResults.value = emptyList()
            return
        }

        searchJob = viewModelScope.launch {
            delay(DEBOUNCE_MS)
            _isSearching.value = true

            try {
                Log.d(TAG, "Searching: query='$query', seqJson.length=${searchSequenceJson.length}")
                val results = repository.searchAddress(
                    searchKey = query,
                    searchSequenceJson = searchSequenceJson,
                    lat = lat,
                    lng = lng,
                    language = language,
                    googleMapKey = googleMapKey
                )
                Log.d(TAG, "Search returned ${results.size} results")
                _searchResults.value = results
            } catch (e: Exception) {
                Log.e(TAG, "Search failed", e)
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun clearResults() {
        searchJob?.cancel()
        _searchResults.value = emptyList()
    }
}
