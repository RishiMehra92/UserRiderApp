package com.inride.client.presentation.home.helper

import android.content.Intent
import android.view.View
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.addplace.AddPlaceActivity
import com.inride.client.presentation.home.ui.SearchResultItem
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.Utils

class SearchHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<SearchHelper>()

    // Cached values for current-location check — read once, updated when GPS changes.
    // Avoids a Preferences.get() disk read on every keystroke in the search field.
    private var cachedCurrentLocationStr: String = ""
    private var cachedResolvedAddress: String = ""

    /**
     * Call this whenever the GPS address changes (e.g. after reverse geocode).
     * Refreshes the in-memory cache used by isCurrentLocationText().
     */
    fun refreshCurrentLocationCache() {
        cachedCurrentLocationStr = activity.mContext.getString(com.inride.client.R.string.current_location)
        cachedResolvedAddress = com.inride.client.core.common.Preferences.get(
            activity.mContext,
            com.inride.client.core.common.Preferences.KEY_CURRENT_LOCATION
        )?.trim() ?: ""
        logger.v("SearchHelper: refreshed location cache — resolved='$cachedResolvedAddress'")
    }

    fun setupSearchListeners() {
        logger.d("setupSearchListeners: Initializing search callbacks")
        // Pre-warm the cache so the first keystroke doesn't hit disk.
        refreshCurrentLocationCache()
    }

    fun resetState() {
        logger.d("resetState: Clearing search state")
        activity.setSkipNextSearchTrigger(true)
        // resetState is used before programmatic text updates (sheet open/collapse).
        // Ensure the guard is lifted on the next UI tick so real user typing
        // still triggers autocomplete.
        activity.binding?.root?.post {
            activity.setSkipNextSearchTrigger(false)
            logger.v("resetState: skipNextSearchTrigger auto-reset to false")
        }
    }

    fun handleSourceTextChanged(text: String) {
        if (activity.getSkipNextSearchTrigger()) {
            logger.v("handleSourceTextChanged: Skipped trigger for '$text'")
            return
        }
        logger.v("handleSourceTextChanged: '$text'")
        val hasMinChars = text.trim().length >= 3
        // Only show loading/searching state when autocomplete will actually fire.
        // Typing "Current Location" (or its resolved address) should NOT trigger loading
        // — no API is called, so keeping isLoading=true would leave tabs in shimmer state
        // when the search sheet is dismissed.
        val willSearch = hasMinChars && !isCurrentLocationText(text)
        activity.whereToState = activity.whereToState.copy(
            sourceText = text,
            requestDestinationFocus = false,
            sourceHasTyped = text.isNotEmpty(),
            isSourceFocused = true,
            isDestinationFocused = false,
            isStartSearchActive = willSearch,
            isStartSearchInProgress = willSearch,
            isDestinationSearchActive = false,
            isDestinationSearchInProgress = false,
            isSearching = willSearch,
            isLoading = willSearch,
            sourceSearchResults = if (willSearch) activity.whereToState.sourceSearchResults else emptyList(),
            destinationSearchResults = emptyList()
        )
        if (willSearch) {
            activity.filterSearchAutocompleteApi(text, "source")
        }
    }

    fun handleDestinationTextChanged(text: String) {
        if (activity.getSkipNextSearchTrigger()) {
            logger.v("handleDestinationTextChanged: Skipped trigger for '$text'")
            return
        }
        logger.v("handleDestinationTextChanged: '$text'")
        val hasMinChars = text.trim().length >= 3
        // Same guard as handleSourceTextChanged: only set isLoading when autocomplete fires.
        val willSearch = hasMinChars && !isCurrentLocationText(text)
        activity.whereToState = activity.whereToState.copy(
            destinationText = text,
            destinationHasTyped = text.isNotEmpty(),
            isSourceFocused = false,
            isDestinationFocused = true,
            isDestinationSearchActive = willSearch,
            isDestinationSearchInProgress = willSearch,
            isStartSearchActive = false,
            isStartSearchInProgress = false,
            isSearching = willSearch,
            isLoading = willSearch,
            destinationSearchResults = if (willSearch) activity.whereToState.destinationSearchResults else emptyList(),
            sourceSearchResults = emptyList()
        )
        if (willSearch) {
            activity.filterSearchAutocompleteApi(text, "destination")
        }
    }

    /**
     * Returns true if [text] is the current-location placeholder.
     * Uses in-memory cache (refreshed by [refreshCurrentLocationCache]) instead
     * of reading SharedPreferences on every keystroke.
     */
    private fun isCurrentLocationText(text: String): Boolean {
        val trimmed = text.trim()
        if (cachedCurrentLocationStr.isEmpty()) refreshCurrentLocationCache()
        if (trimmed.equals(cachedCurrentLocationStr, ignoreCase = true)) return true
        if (cachedResolvedAddress.isNotBlank() && trimmed.equals(cachedResolvedAddress, ignoreCase = true)) return true
        return false
    }

    fun handleSearchResultSaveClick(searchResult: SearchResultItem) {
        logger.d("handleSearchResultSaveClick: ${searchResult.primaryText}")
        if (searchResult.lat == 0.0 && searchResult.lng == 0.0 && searchResult.placeId.isNotEmpty()) {
            activity.apiHelper.callGooglePlaceDetailForSave(searchResult.placeId, searchResult.primaryText) { lat, lng ->
                openAddPlaceActivityNew(lat, lng, searchResult.primaryText)
            }
        } else {
            openAddPlaceActivityNew(searchResult.lat, searchResult.lng, searchResult.primaryText)
        }
    }

    fun openAddPlaceActivityNew(lat: Double, lng: Double, fullAddress: String) {
        logger.d("openAddPlaceActivityNew: lat=$lat, lng=$lng, fullAddress=$fullAddress")
        val intent = Intent(activity, AddPlaceActivity::class.java)
        intent.putExtra("latitude", lat)
        intent.putExtra("longitude", lng)
        intent.putExtra("fulladdress", fullAddress)
        intent.putExtra("isSavedLocation", true)
        intent.putExtra("isSavedLocation", true)
        activity.startActivity(intent)
    }
}
