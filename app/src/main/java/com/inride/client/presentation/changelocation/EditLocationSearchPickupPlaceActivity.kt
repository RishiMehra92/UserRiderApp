package com.inride.client.presentation.changelocation

import android.content.Intent
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.presentation.schedule.ScheduleConfirmRequestActivity
import com.inride.client.presentation.schedule.SchedulePlacePicker
import com.inride.client.R
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseComposeActivity

import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.placepicker.legacy.MapType
import com.inride.client.data.remote.response.RecentSearchModel
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.core.network.retrofit.Constants


import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Locale
import com.inride.client.presentation.components.EditLocationSearchPickupScreen
import com.inride.client.presentation.components.EditLocationSearchUiState
import com.inride.client.presentation.components.SelectedTab
import com.inride.client.presentation.components.FareDialogData
import com.inride.client.presentation.components.RecentPlaceItem
import com.inride.client.presentation.components.SavedPlaceItem

/**
 * Compose replacement for EditLocationSearchPickupPlaceActivity.
 * MVVM + Hilt + Compose with coroutine-based search.
 */
@AndroidEntryPoint
class EditLocationSearchPickupPlaceActivity : BaseComposeActivity() {

    private val viewModel: EditLocationSearchPickupViewModel by viewModels()

    private var lastEngagementInfo: LastEngagementInfo? = null
    private var currentSearchSourceType: String = "destination"

    // Compose state
    private var uiState by mutableStateOf(EditLocationSearchUiState())

    // Pending fare data for dialog confirm
    private var pendingDropLat: String = ""
    private var pendingDropLng: String = ""
    private var pendingDropAddress: String = ""

    companion object {
        private const val REQUEST_MAP_PICKER = 2022
    }

    override val logger = AppLogger.create<EditLocationSearchPickupPlaceActivity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        changeLang()

        parseIntentExtras()
        setupInitialLocation()
        observeViewModel()

        setThemedContent {
                EditLocationSearchPickupScreen(
                    uiState = uiState,
                    onBackClick = {
                        Utils.hideKeyboard(this@EditLocationSearchPickupPlaceActivity)
                        finish()
                    },
                    onSourceQueryChanged = { query ->
                        uiState = uiState.copy(sourceQuery = query)
                        handleSearchQuery(query, "source")
                    },
                    onDestinationQueryChanged = { query ->
                        uiState = uiState.copy(destinationQuery = query)
                        handleSearchQuery(query, "destination")
                    },
                    onSourceFocused = {
                        logger.d("FocusDebug — Activity: onSourceFocused() called")
                        currentSearchSourceType = "source"
                        uiState = uiState.copy(
                            isSourceFocused = true,
                            isDestinationFocused = false,
                            showSearchResults = false
                        )
                    },
                    onDestinationFocused = {
                        logger.d("FocusDebug — Activity: onDestinationFocused() called")
                        currentSearchSourceType = "destination"
                        uiState = uiState.copy(
                            isSourceFocused = false,
                            isDestinationFocused = true,
                            showSearchResults = false
                        )
                    },
                    onSearchResultClick = { item -> onSearchItemSelected(item) },
                    onSetOnMapDestination = { setOnMapDestinationClick() },
                    onTabSelected = { tab ->
                        uiState = uiState.copy(selectedTab = tab)
                        Utils.hideKeyboard(this@EditLocationSearchPickupPlaceActivity)
                        if (tab == SelectedTab.RECENT) {
                            loadRecentPlaces()
                        }
                    },
                    onRecentPlaceClick = { place ->
                        handleRecentPlaceClick(place)
                    },
                    onSavedPlaceClick = { place ->
                        handleSavedPlaceClick(place)
                    },
                    onFareDialogConfirm = { onFareDialogConfirm() },
                    onFareDialogDismiss = {
                        uiState = uiState.copy(showFareDialog = false, fareDialogData = null)
                    }
                )
            }
    }

    override fun onResume() {
        super.onResume()
        loadLastEngagementInfo()
        loadRecentPlaces()
    }

    // ─── Intent Parsing ──────────────────────────────────

    private fun parseIntentExtras() {
        val scheduleTime = intent.getStringExtra("ScheduleTime")
        if (!scheduleTime.isNullOrEmpty()) {
            uiState = uiState.copy(toolbarTitle = scheduleTime)
        }
    }

    // ─── Initial Location Setup ──────────────────────────

    private fun setupInitialLocation() {
        try {
            val latitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDoubleOrNull() ?: 0.0
            val longitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDoubleOrNull() ?: 0.0

            if (latitude == 0.0 && longitude == 0.0) return

            val local = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
            
            // 1. Try primary REVERSE_GEOCODE_URL
            performInitialGeocode(
                baseUrl = Constants.REVERSE_GEOCODE_URL,
                lat = latitude.toString(),
                lon = longitude.toString(),
                local = local,
                onFailure = {
                    // 2. Fallback to public Nominatim
                    logger.w("EditLocSearchPickup: Primary geocode failed, attempting fallback to public Nominatim")
                    performInitialGeocode(
                        baseUrl = "https://nominatim.openstreetmap.org/reverse",
                        lat = latitude.toString(),
                        lon = longitude.toString(),
                        local = local,
                        onFailure = {
                            logger.e("EditLocSearchPickup: All geocode attempts failed")
                        }
                    )
                }
            )
        } catch (e: Exception) {
            logger.e("EditLocSearchPickup: ReverseGeocode error", e)
        }
    }

    private fun performInitialGeocode(
        baseUrl: String,
        lat: String,
        lon: String,
        local: String,
        onFailure: () -> Unit
    ) {
        try {
            val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)
            val separator = if (baseUrl.contains("?")) "&" else "?"
            val finalUrl = "${baseUrl}${separator}lat=$lat&lon=$lon&zoom=18&format=jsonv2&accept-language=$local"

            logger.d("EditLocSearchPickup: Requesting URL: $finalUrl")

            val resultCall = apiInterface.getGoogleDirection(finalUrl)
            resultCall.enqueue(object : retrofit2.Callback<com.google.gson.JsonObject?> {
                override fun onResponse(
                    call: retrofit2.Call<com.google.gson.JsonObject?>,
                    response: retrofit2.Response<com.google.gson.JsonObject?>
                ) {
                    try {
                        val body = response.body()
                        if (!response.isSuccessful || body == null) {
                            onFailure()
                            return
                        }

                        val mObj = org.json.JSONObject(body.toString())
                        if (mObj.has("error")) {
                            logger.e("EditLocSearchPickup: Server returned error: ${mObj.optString("error")}")
                            onFailure()
                            return
                        }

                        val address = mObj.getString("display_name")
                        uiState = uiState.copy(sourceQuery = address)
                        Preferences.save(this@EditLocationSearchPickupPlaceActivity, Preferences.KEY_SOURCE_LAT, lat)
                        Preferences.save(this@EditLocationSearchPickupPlaceActivity, Preferences.KEY_SOURCE_LONG, lon)
                        Preferences.save(this@EditLocationSearchPickupPlaceActivity, Preferences.KEY_SOURCE_NAME, address)

                    } catch (e: Exception) {
                        logger.e("EditLocSearchPickup: ReverseGeocode parse error", e)
                        onFailure()
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.google.gson.JsonObject?>, t: Throwable) {
                    logger.e("EditLocSearchPickup: ReverseGeocode network failed", t)
                    onFailure()
                }
            })
        } catch (e: Exception) {
            logger.e("EditLocSearchPickup: Exception in performInitialGeocode", e)
            onFailure()
        }
    }

    // ─── ViewModel Observers ─────────────────────────────

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.searchResults.collect { results ->
                uiState = uiState.copy(
                    searchResults = results,
                    showSearchResults = results.isNotEmpty()
                )
            }
        }

        lifecycleScope.launch {
            viewModel.isSearching.collect { searching ->
                uiState = uiState.copy(isSearching = searching)
            }
        }

        lifecycleScope.launch {
            viewModel.fareEstimateResult.collect { result ->
                when (result) {
                    is FareEstimateResult.Success -> {
                        val pickupAddress = lastEngagementInfo?.dropLocationAddress ?: ""
                        uiState = uiState.copy(
                            isSearching = false,
                            showFareDialog = true,
                            fareDialogData = FareDialogData(
                                pickupAddress = pickupAddress,
                                dropAddress = pendingDropAddress,
                                oldFare = result.oldFare,
                                newFare = result.newFare,
                                dropLat = pendingDropLat,
                                dropLng = pendingDropLng
                            )
                        )
                    }
                    is FareEstimateResult.Error -> {
                        uiState = uiState.copy(isSearching = false)
                        Toast.makeText(
                            this@EditLocationSearchPickupPlaceActivity,
                            result.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.dropLocationResult.collect { result ->
                uiState = uiState.copy(isSubmitting = false)
                when (result) {
                    is DropLocationResult.Success -> {
                        uiState = uiState.copy(showFareDialog = false, fareDialogData = null)
                        val intent = Intent(
                            this@EditLocationSearchPickupPlaceActivity,
                            HomeActivity::class.java
                        )
                        intent.putExtra("RestoreActiveRide", true)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        startActivity(intent)
                    }
                    is DropLocationResult.Error -> {
                        Toast.makeText(
                            this@EditLocationSearchPickupPlaceActivity,
                            result.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.placeDetailsResult.collect { result ->
                uiState = uiState.copy(isSearching = false)
                when (result) {
                    is PlaceDetailsResult.Success -> {
                        val lat = result.lat.toString()
                        val lng = result.lng.toString()

                        if (currentSearchSourceType == "source") {
                            Preferences.save(this@EditLocationSearchPickupPlaceActivity, Preferences.KEY_SOURCE_LAT, lat)
                            Preferences.save(this@EditLocationSearchPickupPlaceActivity, Preferences.KEY_SOURCE_LONG, lng)
                        } else {
                            Preferences.save(this@EditLocationSearchPickupPlaceActivity, Preferences.KEY_DESTINATION_LAT, lat)
                            Preferences.save(this@EditLocationSearchPickupPlaceActivity, Preferences.KEY_DESTINATION_LONG, lng)

                            // Save to recent
                            val pred = Prediction().apply {
                                this.lat = result.lat
                                this.lng = result.lng
                                this.description = pendingDropAddress
                            }
                           Utils.setRecentList(this@EditLocationSearchPickupPlaceActivity, pred)

                            callFareEstimate(lat, lng, pendingDropAddress)
                        }
                    }
                    is PlaceDetailsResult.Error -> {
                        Toast.makeText(
                            this@EditLocationSearchPickupPlaceActivity,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    // ─── Search Handling ─────────────────────────────────

    private fun handleSearchQuery(query: String, sourceType: String) {
        currentSearchSourceType = sourceType

        if (query.length <= 3) {
            viewModel.clearResults()
            uiState = uiState.copy(showSearchResults = false)
            return
        }

        // Guard: never fire autocomplete when the source field contains the
        // "Current Location" placeholder (or its resolved GPS address).
        // The user may add whitespace or make tiny edits to that string —
        // we must not interpret that as a genuine search query.
        if (sourceType == "source") {
            val trimmed = query.trim()
            val currentLocStr = getString(R.string.current_location)
            val resolvedAddr = Preferences.get(this, Preferences.KEY_CURRENT_LOCATION)?.trim() ?: ""
            if (trimmed.equals(currentLocStr, ignoreCase = true) ||
                (resolvedAddr.isNotBlank() && trimmed.equals(resolvedAddr, ignoreCase = true))) {
                viewModel.clearResults()
                uiState = uiState.copy(showSearchResults = false)
                return
            }
        }

        val searchSequence = Preferences.get(this, Preferences.KEY_SEARCH_SEQUANCE) ?: ""
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        val language = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: ""
        val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY) ?: ""

        viewModel.onSearchQueryChanged(
            query = query,
            searchSequenceJson = searchSequence,
            lat = lat,
            lng = lng,
            language = language,
            googleMapKey = googleMapKey
        )
    }

    // ─── Search Item Selection ───────────────────────────

    private fun onSearchItemSelected(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val shortName = item.fullAddress.split(",").firstOrNull() ?: item.fullAddress

        if (currentSearchSourceType == "source") {
            uiState = uiState.copy(sourceQuery = shortName, showSearchResults = false)
            Preferences.save(this, Preferences.KEY_SOURCE_LAT, item.latitude)
            Preferences.save(this, Preferences.KEY_SOURCE_LONG, item.longitude)
            Preferences.save(this, Preferences.KEY_SOURCE_NAME, item.fullAddress)
            // Focus destination
            uiState = uiState.copy(isSourceFocused = false, isDestinationFocused = true)
        } else {
            uiState = uiState.copy(destinationQuery = shortName, showSearchResults = false)
            Utils.hideKeyboard(this)

            if (item.placeId.isNotEmpty()) {
                // Google result — resolve place details then estimate fare
                pendingDropAddress = item.fullAddress
                uiState = uiState.copy(isSearching = true)
                val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                viewModel.resolveGooglePlaceDetails(item.placeId, googleMapKey)
            } else {
                // Self/OnPremises — already has lat/lng
                Preferences.save(this, Preferences.KEY_DESTINATION_LAT, item.latitude)
                Preferences.save(this, Preferences.KEY_DESTINATION_LONG, item.longitude)
                Preferences.save(this, Preferences.KEY_DESTINATION_NAME, item.fullAddress)
                callFareEstimate(item.latitude, item.longitude, item.fullAddress)
            }
        }
    }

    // ─── Fare Estimate ───────────────────────────────────

    private fun callFareEstimate(dropLat: String, dropLng: String, dropAddress: String) {
        if (lastEngagementInfo == null) {
            Toast.makeText(this, getString(R.string.engagement_info_not_loaded), Toast.LENGTH_SHORT).show()
            return
        }

        pendingDropLat = dropLat
        pendingDropLng = dropLng
        pendingDropAddress = dropAddress

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val engagementId = lastEngagementInfo!!.engagementId.toString()

        val params = mutableMapOf(
            "access_token" to accessToken,
            Constants.KEY_ENGAGEMENT_ID to engagementId,
            Constants.KEY_LATITUDE to dropLat,
            Constants.KEY_LONGITUDE to dropLng
        )
        HomeUtil().putDefaultParams(params)

        viewModel.fetchFareEstimate(params)
    }

    // ─── Fare Dialog Confirm → Send Drop Location ────────

    private fun onFareDialogConfirm() {
        if (lastEngagementInfo == null) return

        uiState = uiState.copy(isSubmitting = true)

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
        val engagementId = lastEngagementInfo!!.engagementId.toString()
        val sessionId = lastEngagementInfo!!.sessionId.toString()

        val params = mutableMapOf(
            "access_token" to accessToken,
            "session_id" to sessionId,
            Constants.KEY_OP_DROP_LATITUDE to pendingDropLat,
            Constants.KEY_OP_DROP_LONGITUDE to pendingDropLng,
            "engagement_id" to engagementId,
            "locale" to Preferences.get(this, Preferences.KEY_LANGUAGE)
        )

        viewModel.sendDropLocation(params)
    }

    // ─── Recent / Saved Places ───────────────────────────

    private fun loadRecentPlaces() {
        val gson = GsonBuilder().create()
        val recentJson = Preferences.get(this, Preferences.KEY_RECENT_SEARCH) ?: ""
        if (recentJson.isNotEmpty()) {
            try {
                val recentList: ArrayList<RecentSearchModel>? = gson.fromJson(
                    recentJson,
                    object : TypeToken<List<RecentSearchModel>>() {}.type
                )
                val items = recentList?.map { model ->
                    RecentPlaceItem(
                        name = model.name ?: model.address?.split(",")?.firstOrNull() ?: "",
                        address = model.address ?: "",
                        latitude = model.latitude?.toString() ?: "",
                        longitude = model.longitude?.toString() ?: ""
                    )
                } ?: emptyList()
                uiState = uiState.copy(recentPlaces = items)
            } catch (e: Exception) {
                logger.e("EditLocSearchPickup: Error loading recent places", e)
            }
        }
    }

    private fun handleRecentPlaceClick(place: RecentPlaceItem) {
        if (currentSearchSourceType == "source") {
            uiState = uiState.copy(sourceQuery = place.name)
            Preferences.save(this, Preferences.KEY_SOURCE_LAT, place.latitude)
            Preferences.save(this, Preferences.KEY_SOURCE_LONG, place.longitude)
            Preferences.save(this, Preferences.KEY_SOURCE_NAME, place.address)
            uiState = uiState.copy(isSourceFocused = false, isDestinationFocused = true)
        } else {
            uiState = uiState.copy(destinationQuery = place.name)
            Utils.hideKeyboard(this)
            Preferences.save(this, Preferences.KEY_DESTINATION_LAT, place.latitude)
            Preferences.save(this, Preferences.KEY_DESTINATION_LONG, place.longitude)
            Preferences.save(this, Preferences.KEY_DESTINATION_NAME, place.address)
            callFareEstimate(place.latitude, place.longitude, place.address)
        }
    }

    private fun handleSavedPlaceClick(place: SavedPlaceItem) {
        if (currentSearchSourceType == "source") {
            uiState = uiState.copy(sourceQuery = place.name)
            Preferences.save(this, Preferences.KEY_SOURCE_LAT, place.latitude)
            Preferences.save(this, Preferences.KEY_SOURCE_LONG, place.longitude)
            Preferences.save(this, Preferences.KEY_SOURCE_NAME, place.address)
            uiState = uiState.copy(isSourceFocused = false, isDestinationFocused = true)
        } else {
            uiState = uiState.copy(destinationQuery = place.name)
            Utils.hideKeyboard(this)
            Preferences.save(this, Preferences.KEY_DESTINATION_LAT, place.latitude)
            Preferences.save(this, Preferences.KEY_DESTINATION_LONG, place.longitude)
            Preferences.save(this, Preferences.KEY_DESTINATION_NAME, place.address)
            callFareEstimate(place.latitude, place.longitude, place.address)
        }
    }

    // ─── Map Picker ──────────────────────────────────────

    private fun setOnMapDestinationClick() {
        Utils.hideKeyboard(this)
        val intent = SchedulePlacePicker.IntentBuilder()
            .setLatLong(
                Preferences.get(this, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0,
                Preferences.get(this, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0
            )
            .showLatLong(true)
            .setIsSoruce(false)
            .setScheduleTime(uiState.toolbarTitle)
            .setIsScheduleSoruce(true)
            .setMapType(MapType.NORMAL)
            .build(this)
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_MAP_PICKER)
    }

    // ─── Activity Result ─────────────────────────────────

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || requestCode != REQUEST_MAP_PICKER || data == null) return

        try {
            val isSource = data.getStringExtra("isSource") ?: "false"
            val latitude = data.getDoubleExtra("latitude", 0.0)
            val longitude = data.getDoubleExtra("longitude", 0.0)
            val shortAddress = data.getStringExtra("shortAddress") ?: ""

            if (isSource.equals("true", ignoreCase = true)) {
                uiState = uiState.copy(sourceQuery = shortAddress)
                Preferences.save(this, Preferences.KEY_SOURCE_LAT, latitude.toString())
                Preferences.save(this, Preferences.KEY_SOURCE_LONG, longitude.toString())
                Preferences.save(this, Preferences.KEY_SOURCE_NAME, shortAddress)

                if (uiState.destinationQuery.isNotEmpty()) {
                    val navIntent = Intent(this, ScheduleConfirmRequestActivity::class.java)
                    navIntent.putExtra("mScheduleTime", uiState.toolbarTitle)
                    startActivity(navIntent)
                    finish()
                }
            } else {
                uiState = uiState.copy(destinationQuery = shortAddress)
                Preferences.save(this, Preferences.KEY_DESTINATION_LAT, latitude.toString())
                Preferences.save(this, Preferences.KEY_DESTINATION_LONG, longitude.toString())
                Preferences.save(this, Preferences.KEY_DESTINATION_NAME, shortAddress)

                if (uiState.sourceQuery.isNotEmpty()) {
                    val navIntent = Intent(this, ScheduleConfirmRequestActivity::class.java)
                    navIntent.putExtra("mScheduleTime", uiState.toolbarTitle)
                    startActivity(navIntent)
                    finish()
                }
            }
        } catch (e: Exception) {
            logger.e("EditLocSearchPickup: Error in onActivityResult", e)
        }
    }

    // ─── Helpers ─────────────────────────────────────────

    private fun loadLastEngagementInfo() {
        val engagementData = Preferences.get(this, Preferences.LAST_ENGAGEMENT_DATA) ?: ""
        if (engagementData.isNotEmpty()) {
            lastEngagementInfo = GsonBuilder().create()
                .fromJson(engagementData, LastEngagementInfo::class.java)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        Utils.hideKeyboard(this)
        @Suppress("DEPRECATION")
        super.onBackPressed()
    }

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: return
        val locale = Locale(languageToLoad)
        Locale.setDefault(locale)
        val config = android.content.res.Configuration()
        config.locale = locale
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    fun logoutUser() {
        com.inride.client.core.util.Utils.logoutUser(this, this)
    }

    // ─────────────────── Legacy Adapter Callbacks ───────────────────

    fun setSourceTextFromAdapter(address: String, sourceType: String) {
        // Legacy adapter callback - update the source/destination location text
        if (sourceType == "source") {
            uiState = uiState.copy(sourceQuery = address)
            Preferences.save(this, Preferences.KEY_SOURCE_NAME, address)
        } else {
            uiState = uiState.copy(destinationQuery = address)
            Preferences.save(this, Preferences.KEY_DESTINATION_NAME, address)
        }
    }

    fun estimateFire(placeDetailsResponse: com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse, description: String) {
        // Legacy adapter callback - trigger fare estimate with place details
        try {
            if (placeDetailsResponse.status == "OK" && placeDetailsResponse.result != null) {
                val lat = placeDetailsResponse.result.geometry.location.lat.toString()
                val lng = placeDetailsResponse.result.geometry.location.lng.toString()

                Preferences.save(this, Preferences.KEY_DESTINATION_LAT, lat)
                Preferences.save(this, Preferences.KEY_DESTINATION_LONG, lng)
                Preferences.save(this, Preferences.KEY_DESTINATION_NAME, description)

                callFareEstimate(lat, lng, description)
            }
        } catch (e: Exception) {
            logger.e("EditLocSearchPickup: Error in estimateFire", e)
        }
    }
}
