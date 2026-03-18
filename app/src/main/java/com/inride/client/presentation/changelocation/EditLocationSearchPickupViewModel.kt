package com.inride.client.presentation.changelocation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.ChangeLocationRepository
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

/**
 * ViewModel for EditLocationSearchPickupPlaceActivityNew (Compose version).
 * Handles debounced search, fare estimation, and drop location change.
 */
@HiltViewModel
class EditLocationSearchPickupViewModel @Inject constructor(
    private val repository: ChangeLocationRepository
) : ViewModel() {

    companion object {
        private const val TAG = "EditLocSearchVM"
        private const val SEARCH_DEBOUNCE_MS = 300L
    }

    // ─── Search State ────────────────────────────────────
    private val _searchResults = MutableStateFlow<List<ChangeLocationSearchAdapter.SearchResultItem>>(emptyList())
    val searchResults: StateFlow<List<ChangeLocationSearchAdapter.SearchResultItem>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // ─── Fare Estimate State ─────────────────────────────
    private val _fareEstimateResult = MutableSharedFlow<FareEstimateResult>()
    val fareEstimateResult = _fareEstimateResult.asSharedFlow()

    // ─── Drop Location State ─────────────────────────────
    private val _dropLocationResult = MutableSharedFlow<DropLocationResult>()
    val dropLocationResult = _dropLocationResult.asSharedFlow()

    // ─── Place Details State ─────────────────────────────
    private val _placeDetailsResult = MutableSharedFlow<PlaceDetailsResult>()
    val placeDetailsResult = _placeDetailsResult.asSharedFlow()

    private var searchJob: Job? = null

    // ─── Search ──────────────────────────────────────────

    /**
     * Trigger debounced search with priority-based provider chain.
     * Matches legacy behavior: only fires when query.length > 3 and length is even.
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

        if (query.length <= 3) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        // Legacy even-length throttle
        if (query.length % 2 != 0) return

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            _isSearching.value = true

            try {
                val results = executeSearch(query, searchSequenceJson, lat, lng, language, googleMapKey)
                _searchResults.value = results
            } catch (e: Exception) {
                Log.e(TAG, "Search error", e)
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun clearResults() {
        searchJob?.cancel()
        _searchResults.value = emptyList()
        _isSearching.value = false
    }

    private suspend fun executeSearch(
        searchKey: String,
        searchSequenceJson: String,
        lat: String,
        lng: String,
        language: String,
        googleMapKey: String
    ): List<ChangeLocationSearchAdapter.SearchResultItem> {
        if (searchSequenceJson.isEmpty()) return emptyList()

        val gson = Gson()
        val type = object : TypeToken<ArrayList<ReverseApiPriority>>() {}.type
        val priorities: ArrayList<ReverseApiPriority> = try {
            gson.fromJson(searchSequenceJson, type)
        } catch (e: Exception) {
            return emptyList()
        }

        if (priorities.isEmpty()) return emptyList()

        // Try each provider in priority order, fallback on failure
        for (priority in priorities) {
            val mapName = priority.mapName ?: continue
            val baseUrl = priority.info?.url ?: continue

            try {
                val results = when {
                    mapName.equals("ONPREMISES", ignoreCase = true) -> {
                        searchOpenPremises(baseUrl + searchKey)
                    }
                    mapName.equals("GOOGLE", ignoreCase = true) -> {
                        val location = "$lat,$lng"
                        val fullUrl = "${baseUrl}input=$searchKey&location=$location&radius=100&language=$language&key=$googleMapKey"
                        searchGoogle(fullUrl)
                    }
                    mapName.equals("SELFSERVER", ignoreCase = true) -> {
                        searchSelfServer(baseUrl + searchKey)
                    }
                    else -> continue
                }

                if (results.isNotEmpty()) return results
            } catch (e: Exception) {
                Log.e(TAG, "Provider $mapName failed, trying next", e)
                continue
            }
        }

        return emptyList()
    }

    private suspend fun searchOpenPremises(url: String): List<ChangeLocationSearchAdapter.SearchResultItem> {
        val result = repository.searchAutoCompleteOpenPremises(url)
        if (result !is BaseResult.Success) return emptyList()

        val jsonArray = JSONArray(result.data.toString())
        val items = mutableListOf<ChangeLocationSearchAdapter.SearchResultItem>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val fullAddress = obj.optString("display_name", "")
            items.add(
                ChangeLocationSearchAdapter.SearchResultItem(
                    name = fullAddress.split(",").firstOrNull() ?: "",
                    fullAddress = fullAddress,
                    latitude = obj.optString("lat", ""),
                    longitude = obj.optString("lon", ""),
                    sourceProvider = "ONPREMISES"
                )
            )
        }
        return items
    }

    private suspend fun searchGoogle(url: String): List<ChangeLocationSearchAdapter.SearchResultItem> {
        val result = repository.searchAutoComplete(url)
        if (result !is BaseResult.Success) return emptyList()

        val mObj = JSONObject(result.data.toString())
        val placesResponse = GsonBuilder().create()
            .fromJson(mObj.toString(), PlacesAutocompleteResponse::class.java)

        return (placesResponse.predictions ?: emptyList()).map { pred ->
            ChangeLocationSearchAdapter.SearchResultItem(
                name = pred.description?.split(",")?.firstOrNull() ?: "",
                fullAddress = pred.description ?: "",
                latitude = pred.lat?.toString() ?: "",
                longitude = pred.lng?.toString() ?: "",
                placeId = pred.placeId ?: "",
                sourceProvider = "GOOGLE"
            )
        }
    }

    private suspend fun searchSelfServer(url: String): List<ChangeLocationSearchAdapter.SearchResultItem> {
        val result = repository.searchAutoComplete(url)
        if (result !is BaseResult.Success) return emptyList()

        val mObj = JSONObject(result.data.toString())
        val jsonArray = mObj.optJSONArray("data") ?: return emptyList()
        val items = mutableListOf<ChangeLocationSearchAdapter.SearchResultItem>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val fullAddress = obj.optString("display_name", "")
            items.add(
                ChangeLocationSearchAdapter.SearchResultItem(
                    name = fullAddress.split(",").firstOrNull() ?: "",
                    fullAddress = fullAddress,
                    latitude = obj.optString("lat", ""),
                    longitude = obj.optString("lon", ""),
                    sourceProvider = "SELFSERVER"
                )
            )
        }
        return items
    }

    // ─── Google Place Details Resolution ─────────────────

    fun resolveGooglePlaceDetails(placeId: String, googleMapKey: String) {
        viewModelScope.launch {
            try {
                val result = repository.getGooglePlaceApi(placeId, googleMapKey)
                if (result is BaseResult.Success) {
                    val json = JSONObject(result.data.toString())
                    val location = json.optJSONObject("result")
                        ?.optJSONObject("geometry")
                        ?.optJSONObject("location")

                    if (location != null) {
                        val lat = location.optDouble("lat", 0.0)
                        val lng = location.optDouble("lng", 0.0)
                        if (lat != 0.0 && lng != 0.0) {
                            _placeDetailsResult.emit(PlaceDetailsResult.Success(lat, lng))
                            return@launch
                        }
                    }
                }
                _placeDetailsResult.emit(PlaceDetailsResult.Error("Unable to resolve place details"))
            } catch (e: Exception) {
                Log.e(TAG, "Place details error", e)
                _placeDetailsResult.emit(PlaceDetailsResult.Error(e.message ?: "Unknown error"))
            }
        }
    }

    // ─── Fare Estimate ───────────────────────────────────

    fun fetchFareEstimate(params: Map<String, String>) {
        viewModelScope.launch {
            try {
                val result = repository.fareEstimateWithNewDrop(params)
                when (result) {
                    is BaseResult.Success -> {
                        val data = result.data
                        if (data.flag == 143) {
                            _fareEstimateResult.emit(
                                FareEstimateResult.Success(
                                    oldFare = data.oldFare?.toString() ?: "0",
                                    newFare = data.newFare?.toString() ?: "0"
                                )
                            )
                        } else {
                            _fareEstimateResult.emit(
                                FareEstimateResult.Error(data.message ?: "Fare estimation failed")
                            )
                        }
                    }
                    is BaseResult.Error -> {
                        _fareEstimateResult.emit(FareEstimateResult.Error(result.message))
                    }
                    is BaseResult.Loading -> { /* no-op */ }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Fare estimate error", e)
                _fareEstimateResult.emit(FareEstimateResult.Error(e.message ?: "Unknown error"))
            }
        }
    }

    // ─── Drop Location ───────────────────────────────────

    fun sendDropLocation(params: Map<String, String>) {
        viewModelScope.launch {
            try {
                val result = repository.addDropLocation(params)
                when (result) {
                    is BaseResult.Success -> {
                        val data = result.data
                        if (data.flag == 143) {
                            _dropLocationResult.emit(DropLocationResult.Success)
                        } else {
                            _dropLocationResult.emit(
                                DropLocationResult.Error(data.message ?: "Drop location update failed")
                            )
                        }
                    }
                    is BaseResult.Error -> {
                        _dropLocationResult.emit(DropLocationResult.Error(result.message))
                    }
                    is BaseResult.Loading -> { /* no-op */ }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Drop location error", e)
                _dropLocationResult.emit(DropLocationResult.Error(e.message ?: "Unknown error"))
            }
        }
    }
}

// ─── Result sealed classes ───────────────────────────────────────

sealed class FareEstimateResult {
    data class Success(val oldFare: String, val newFare: String) : FareEstimateResult()
    data class Error(val message: String) : FareEstimateResult()
}

sealed class DropLocationResult {
    data object Success : DropLocationResult()
    data class Error(val message: String) : DropLocationResult()
}

sealed class PlaceDetailsResult {
    data class Success(val lat: Double, val lng: Double) : PlaceDetailsResult()
    data class Error(val message: String) : PlaceDetailsResult()
}
