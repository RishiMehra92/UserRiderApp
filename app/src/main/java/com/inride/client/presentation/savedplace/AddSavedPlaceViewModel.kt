package com.inride.client.presentation.savedplace

import com.inride.client.core.util.AppLogger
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
 * ViewModel for AddSavedPlaceActivity.
 * Handles debounced address search with priority-based providers.
 */
@HiltViewModel
class AddSavedPlaceViewModel @Inject constructor(
    private val repository: SavedPlaceSearchRepository,
    private val addPlaceRepository: com.inride.client.data.repository.AddPlaceRepository
) : ViewModel() {

    private val _saveState = kotlinx.coroutines.flow.MutableStateFlow<com.inride.client.core.base.BaseResult<com.google.gson.JsonObject>>(com.inride.client.core.base.BaseResult.Loading) // Default to loading or some Idle state? Actually let's use a dedicated state or just null.
    // Let's use a nullable state for save result.
    private val _saveResult = kotlinx.coroutines.flow.MutableStateFlow<com.inride.client.core.base.BaseResult<com.google.gson.JsonObject>?>(null)
    val saveResult = _saveResult.asStateFlow()

    fun saveAddress(params: Map<String, String>) {
        _saveResult.value = com.inride.client.core.base.BaseResult.Loading
        viewModelScope.launch {
            _saveResult.value = addPlaceRepository.addSavedLocation(params)
        }
    }

    fun resetSaveState() {
        _saveResult.value = null
    }

    private val logger = AppLogger.create<AddSavedPlaceViewModel>()

    companion object {
        private const val DEBOUNCE_MS = 300L
    }

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private var searchJob: Job? = null

    /**
     * Debounced search — cancels previous search if user is still typing.
     * Triggers when query length >= 2 with 300ms debounce.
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
                logger.d("Searching: query='$query', seqJson.length=${searchSequenceJson.length}")
                val results = repository.searchAddress(
                    searchKey = query,
                    searchSequenceJson = searchSequenceJson,
                    lat = lat,
                    lng = lng,
                    language = language,
                    googleMapKey = googleMapKey
                )
                logger.d("Search returned ${results.size} results")
                _searchResults.value = results
            } catch (e: Exception) {
                logger.e("Search failed", e)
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
