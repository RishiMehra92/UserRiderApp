package com.inride.client.presentation.savedplace

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.inride.client.core.util.LocaleHelper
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
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.hometab.List as HomeList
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

    // Success tracking for immediate save
    private var lastClickedAddress: String = ""
    private var lastClickedLat: Double = 0.0
    private var lastClickedLng: Double = 0.0


    companion object {
        private const val TAG = "AddSavedPlaceNew"
        private const val REQUEST_ADD_PLACE = 102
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
            // Trigger search for initial address (like old TextWatcher behavior)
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
        lifecycleScope.launch {
            viewModel.saveResult.collect { result ->
                when (result) {
                    is com.inride.client.core.base.BaseResult.Loading -> {
                        uiState = uiState.copy(isSearching = true)
                    }
                    is com.inride.client.core.base.BaseResult.Success -> {
                        uiState = uiState.copy(isSearching = false)
                        handleSaveSuccess(result.data, lastClickedAddress, lastClickedLat, lastClickedLng)
                    }
                    is com.inride.client.core.base.BaseResult.Error -> {
                        uiState = uiState.copy(isSearching = false)
                        Toast.makeText(this@AddSavedPlaceActivityNew, result.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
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

        Log.d(TAG, "triggerSearch: query='$query', searchSeq.empty=${searchSequence.isEmpty()}, lat=$lat, lng=$lng")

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
     * Google result: if lat/lng present, save directly.
     * Otherwise resolve placeId via Google Place Details API.
     */
    private fun handleGoogleResultClick(prediction: com.inride.client.data.remote.response.autocompleteResponse.Prediction) {
        val lat = prediction.lat
        val lng = prediction.lng

        Log.d(TAG, "handleGoogleResultClick: desc=${prediction.description}, lat=$lat, lng=$lng, placeId=${prediction.placeId}")

        if (lat != null && lat != 0.0 && lng != null && lng != 0.0) {
            saveLocationImmediately(lat, lng, prediction.description ?: "")
            return
        }

        // Need to resolve placeId
        val placeId = prediction.placeId
        if (placeId.isNullOrEmpty()) {
            Log.e(TAG, "handleGoogleResultClick: placeId is null or empty!")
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
                // Save to recent places
                prediction.lat = coords.first
                prediction.lng = coords.second
                com.inride.client.core.util.Utils.setRecentList(this@AddSavedPlaceActivityNew, prediction)

                saveLocationImmediately(coords.first, coords.second, prediction.description ?: "")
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
     * Self-server result: lat/lon already available, save directly.
     */
    private fun handleSelfServerResultClick(model: com.inride.client.domain.models.searchSelf.SelfServerSearchModel) {
        val lat = model.lat?.toDoubleOrNull() ?: 0.0
        val lng = model.lon?.toDoubleOrNull() ?: 0.0
        val address = model.address_name ?: ""

        Log.d(TAG, "handleSelfServerResultClick: address=$address, lat=$lat, lng=$lng")

        if (lat != 0.0 && lng != 0.0) {
            saveLocationImmediately(lat, lng, address)
        } else {
            Log.e(TAG, "handleSelfServerResultClick: invalid coordinates")
            Toast.makeText(this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveLocationImmediately(latitude: Double, longitude: Double, fullAddress: String) {
        lastClickedAddress = fullAddress
        lastClickedLat = latitude
        lastClickedLng = longitude

        val label = if (addressType.isNotEmpty()) addressType else {
            if (fullAddress.contains(",")) fullAddress.split(",")[0] else fullAddress
        }

        val params = HashMap<String, String>().apply {
            if (addressId != 0) {
                put("address_id", addressId.toString())
            }
            put("google_place_id", "google_place_id")
            put("address", label)
            put("instructions", fullAddress)
            put("latitude", latitude.toString())
            put("longitude", longitude.toString())
            put("type", "SAVED")
            put("access_token", Preferences.get(this@AddSavedPlaceActivityNew, Preferences.ACCESS_TOKEN) ?: "")
            HomeUtil().putDefaultParams(this)
        }

        com.inride.client.core.util.Utils.saveAddress(this, params) {
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun handleSaveSuccess(response: com.google.gson.JsonObject?, fullAddress: String, latitude: Double, longitude: Double) {
        try {
            if (response == null) return
            val insertedId = response?.getAsJsonObject("data")?.get("insertedId")?.asInt ?: 0
            
            // Update local home-tab cache
            val mList = HomeList().apply {
                isFavorite = true
                this.latitude = latitude
                this.longitude = longitude
                this.addressName = if (fullAddress.contains(",")) fullAddress.split(",")[0] else fullAddress
                this.addressDes = fullAddress
                this.addressID = insertedId
            }
            Utils.setSavedAddressOnLocalHomeTab(this, mList, "Saved")
            
            setResult(RESULT_OK)
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to update local cache", Toast.LENGTH_SHORT).show()
            finish()
        }
    }


    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Log.d(TAG, "onActivityResult: requestCode=$requestCode, resultCode=$resultCode")
        if (requestCode == 2022 && resultCode == RESULT_OK) {
            // From place picker (if ever re-enabled)
            val lat = data?.getDoubleExtra(
                "sourceLatitude",
                Preferences.get(this, Preferences.KEY_LATITUDE).toDouble()
            ) ?: return
            val lng = data.getDoubleExtra(
                "sourceLongitude",
                Preferences.get(this, Preferences.KEY_LONGITUDE).toDouble()
            )
            val fullAddress = data.getStringExtra("fullAddress") ?: ""

            saveLocationImmediately(lat, lng, fullAddress)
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
