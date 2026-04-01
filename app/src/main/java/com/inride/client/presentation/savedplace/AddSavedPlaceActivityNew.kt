package com.inride.client.presentation.savedplace

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.data.repository.SavedPlaceSearchRepository
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.core.receiver.MyReceiver
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import com.inride.client.presentation.savedplace.ui.AddSavedPlaceScreen
import com.inride.client.presentation.savedplace.ui.AddSavedPlaceUiState
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class AddSavedPlaceActivityNew : BaseComposeActivity() {

    private val viewModel: AddSavedPlaceViewModel by viewModels()

    @Inject
    lateinit var searchRepository: SavedPlaceSearchRepository

    private var mReceiver: BroadcastReceiver? = null

    // Intent extras
    private var addressId: Int = 0
    private var addressType: String = ""
    private var initialAddress: String = ""

    // Compose state
    private var uiState by mutableStateOf(AddSavedPlaceUiState())

    companion object {
        private const val TAG = "AddSavedPlaceNew"
        private const val REQUEST_PLACE_PICKER = 2022
        private const val REQUEST_SAVE_LOCATION = 2023
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        changeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        parseIntentExtras()
        observeViewModel()

        setThemedContent {
            AddSavedPlaceScreen(
                uiState = uiState,
                onBackClick = {
                    Utils.hideKeyboard(this@AddSavedPlaceActivityNew)
                    finish()
                },
                onSearchQueryChanged = { query ->
                    uiState = uiState.copy(searchQuery = query)
                    triggerSearch(query)
                },
                onClearSearch = {
                    uiState = uiState.copy(searchQuery = "", searchResults = emptyList())
                    viewModel.clearResults()
                },
                onLocationIconClick = {
                    Utils.hideKeyboard(this@AddSavedPlaceActivityNew)
                    openPlacePicker()
                },
                onGoogleResultClick = { prediction ->
                    handleGoogleResultClick(prediction)
                },
                onSelfServerResultClick = { model ->
                    handleSelfServerResultClick(model)
                }
            )
        }
    }

    private fun parseIntentExtras() {
        addressId = intent.getIntExtra("address_id", 0)
        addressType = intent.getStringExtra("address_type") ?: ""
        initialAddress = intent.getStringExtra("address") ?: ""

        Log.d(TAG, "parseIntentExtras: addressId=$addressId, addressType=$addressType, initialAddress=$initialAddress")

        if (initialAddress.isNotEmpty()) {
            uiState = uiState.copy(searchQuery = initialAddress)
            triggerSearch(initialAddress)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.searchResults.collect { results ->
                uiState = uiState.copy(searchResults = results)
            }
        }
        lifecycleScope.launch {
            viewModel.isSearching.collect { searching ->
                uiState = uiState.copy(isSearching = searching)
            }
        }
    }

    private fun triggerSearch(query: String) {
        if (query.isEmpty()) {
            viewModel.clearResults()
            return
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

    /**
     * Google result: resolve lat/lng if needed, then open AddPlaceScreen.
     */
    private fun handleGoogleResultClick(prediction: com.inride.client.data.remote.response.autocompleteResponse.Prediction) {
        val lat = prediction.lat
        val lng = prediction.lng

        Log.d(TAG, "handleGoogleResultClick: desc=${prediction.description}, lat=$lat, lng=$lng, placeId=${prediction.placeId}")

        if (lat != null && lat != 0.0 && lng != null && lng != 0.0) {
            openAddPlaceScreen(lat, lng, prediction.description ?: "")
            return
        }

        val placeId = prediction.placeId
        if (placeId.isNullOrEmpty()) {
            Toast.makeText(this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
            return
        }

        uiState = uiState.copy(isSearching = true)
        val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY) ?: ""

        lifecycleScope.launch {
            val coords = withContext(Dispatchers.IO) {
                searchRepository.resolveGooglePlaceDetails(placeId, googleMapKey)
            }

            uiState = uiState.copy(isSearching = false)

            if (coords != null) {
                prediction.lat = coords.first
                prediction.lng = coords.second
                Utils.setRecentList(this@AddSavedPlaceActivityNew, prediction)
                openAddPlaceScreen(coords.first, coords.second, prediction.description ?: "")
            } else {
                Toast.makeText(
                    this@AddSavedPlaceActivityNew,
                    getString(R.string.we_are_unable_to_process_your_request),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Self-server result: lat/lon already available, open AddPlaceScreen.
     */
    private fun handleSelfServerResultClick(model: com.inride.client.domain.models.searchSelf.SelfServerSearchModel) {
        val lat = model.lat?.toDoubleOrNull() ?: 0.0
        val lng = model.lon?.toDoubleOrNull() ?: 0.0
        val address = model.address_name ?: ""

        if (lat != 0.0 && lng != 0.0) {
            openAddPlaceScreen(lat, lng, address)
        } else {
            Toast.makeText(this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Opens AddPlaceActivityNew (Save Location screen) with selected address details.
     */
    private fun openAddPlaceScreen(latitude: Double, longitude: Double, fullAddress: String) {
        Utils.hideKeyboard(this)
        val saveIntent = Intent(this, AddPlaceActivityNew::class.java).apply {
            putExtra("latitude", latitude)
            putExtra("longitude", longitude)
            putExtra("fulladdress", fullAddress)
            putExtra("address_id", addressId)
            putExtra("address_type", addressType)
            putExtra("isSavedLocation", true)
        }
        @Suppress("DEPRECATION")
        startActivityForResult(saveIntent, REQUEST_SAVE_LOCATION)
    }

    // ─────────────────────────────────────────────────────────────
    // PLACE PICKER (launches PlacePickerActivityNew with callFromAddPlace)
    // ─────────────────────────────────────────────────────────────

    private fun openPlacePicker() {
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0

        val intent = com.inride.client.presentation.placepicker.PlacePickerNew.IntentBuilder()
            .setLatLong(lat, lng)
            .setMapZoom(14f)
            .setMapRawResourceStyle(R.raw.map_style)
            .setMapType(com.inride.client.presentation.placepicker.legacy.MapType.NORMAL)
            .setIsSavedLocation(true)
            .setAddressId(addressId)
            .setAddressType(addressType)
            .setIsSource(0)
            .build(this)

        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_PLACE_PICKER)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return

        when (requestCode) {
            REQUEST_PLACE_PICKER, REQUEST_SAVE_LOCATION -> {
                // PlacePicker or AddPlace flow completed → close this screen
                setResult(RESULT_OK)
                finish()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        Utils.hideKeyboard(this)
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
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
}
