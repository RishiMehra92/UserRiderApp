package com.inride.client.presentation.schedule

import android.content.Intent
import android.graphics.Typeface
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
// Using GoogleMapScheduleAutocompleteAdapterNew (Kotlin) instead of old Java adapter
import com.inride.client.presentation.schedule.SchedulePlacePicker
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.activity.SessionExpiredActivityNew
import com.inride.client.presentation.adapters.SavedPlaceAdapter
// Using SelfSearchScheduleAdapterNew instead of old SelfSearchAutocompleteAdapter (casts to HomeActivity)
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.util.Utils
import com.inride.client.databinding.ActivityScheduleSearchPickupBinding
import com.inride.client.presentation.placepicker.legacy.MapType
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * NEW Kotlin version of ScheduleSearchPickupPlaceActivity (MVVM + Hilt).
 * Old ScheduleSearchPickupPlaceActivity.java is NOT modified or deleted.
 *
 * Uses ViewBinding, ViewModel, and ActivityResultLauncher.
 */
@AndroidEntryPoint
class ScheduleSearchPickupPlaceActivityNew : BaseActivity() {

    companion object {
        private const val TAG = "ScheduleSearchNew"
    }

    private lateinit var binding: ActivityScheduleSearchPickupBinding
    private val viewModel: ScheduleViewModel by viewModels()

    private var currentSourceType = "destination"
    private var scheduleTime = ""

    // Map picker launcher (replaces deprecated startActivityForResult)
    private val mapPickerLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            handleMapPickerResult(result.resultCode, result.data)
        }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScheduleSearchPickupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        scheduleTime = intent.getStringExtra("ScheduleTime") ?: ""
        binding.textScheduleTimeDate.text = scheduleTime

        setupViews()
        setupListeners()
        setupSearch()
        setupRecyclerViews()
        observeViewModel()
        setupRecentList()
        setupInitialSourceAddress()
    }

    override fun onResume() {
        super.onResume()
        callFetchAddress()
    }

    // ─────────────────────────────────────────────────────────────
    // SETUP
    // ─────────────────────────────────────────────────────────────

    private fun setupViews() {
        binding.editTextSearchDestConfirm.requestFocus()
        Utils.showKeyboard(this, binding.editTextSearchDestConfirm)
    }

    private fun setupRecyclerViews() {
        binding.recyclerAutoCompleteSearch.layoutManager = LinearLayoutManager(this)
        binding.recyclerSavedPlace.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.recyclerRecentPlace.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
    }

    private fun setupListeners() {
        binding.imgBack.setOnClickListener { finish() }

        binding.imgSetOnMapDestinationConfirm.setOnClickListener {
            launchMapPicker(isSource = false)
        }

        binding.imgSetOnMapSourceConfirm.setOnClickListener {
            launchMapPicker(isSource = true)
        }

        // Recent / Saved tabs
        binding.llRecentAdd.setOnClickListener {
            setupRecentList()
            val faceBold = Typeface.createFromAsset(assets, "fonts/poppins_bold.ttf")
            val faceMedium = Typeface.createFromAsset(assets, "fonts/poppins_medium.ttf")
            binding.textViewRecentAddresses.typeface = faceBold
            binding.textViewSavedPlaces.typeface = faceMedium
            binding.recyclerSavedPlace.visibility = View.GONE
            binding.recyclerRecentPlace.visibility = View.VISIBLE
            binding.llRecentAdd.setBackgroundResource(R.drawable.bg_white_corner)
            binding.llSaveAdd.setBackgroundResource(R.drawable.bg_grey_corner)
            Utils.hideKeyboard(this)
        }

        binding.llSaveAdd.setOnClickListener {
            val faceBold = Typeface.createFromAsset(assets, "fonts/poppins_bold.ttf")
            val faceMedium = Typeface.createFromAsset(assets, "fonts/poppins_medium.ttf")
            binding.textViewRecentAddresses.typeface = faceMedium
            binding.textViewSavedPlaces.typeface = faceBold
            binding.recyclerSavedPlace.visibility = View.VISIBLE
            binding.recyclerRecentPlace.visibility = View.GONE
            Utils.hideKeyboard(this)
            binding.llRecentAdd.setBackgroundResource(R.drawable.bg_grey_corner)
            binding.llSaveAdd.setBackgroundResource(R.drawable.bg_white_corner)
        }
    }

    private fun setupSearch() {
        // Destination field focus
        binding.editTextSearchDestConfirm.setOnFocusChangeListener { _, _ ->
            binding.relSourceConfirm.background = getDrawable(R.drawable.bg_white_corner)
            binding.relDestinationConfirm.background = getDrawable(R.drawable.bg_menu_item_color_black)
            binding.llConfirmCurrentLocation.visibility = View.GONE
            binding.llConfirmSetOnMapSource.visibility = View.VISIBLE
            binding.imgConfirmLine2.visibility = View.VISIBLE
            binding.imgConfirmLine.visibility = View.GONE
            binding.llConfirmSearchView.visibility = View.GONE
            binding.llConfirmRecent.visibility = View.VISIBLE
        }

        // Destination text changed
        binding.editTextSearchDestConfirm.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                binding.recyclerAutoCompleteSearch.visibility = View.VISIBLE
                val text = s?.toString() ?: ""
                if (text.length > 3) {
                    binding.llConfirmSearchView.visibility = View.VISIBLE
                    binding.llConfirmRecent.visibility = View.GONE
                    if (text.length % 2 == 0) {
                        filterSearchAutocompleteApi(text, "destination")
                    }
                } else {
                    binding.llConfirmSearchView.visibility = View.GONE
                    binding.llConfirmRecent.visibility = View.VISIBLE
                }
            }
        })

        // Source field focus
        binding.editTextSearchConfirm.setOnFocusChangeListener { _, _ ->
            binding.relDestinationConfirm.background = getDrawable(R.drawable.bg_white_corner)
            binding.relSourceConfirm.background = getDrawable(R.drawable.bg_menu_item_color_black)
            binding.llConfirmCurrentLocation.visibility = View.VISIBLE
            binding.llConfirmSetOnMapSource.visibility = View.VISIBLE
            binding.imgConfirmLine.visibility = View.VISIBLE
            binding.imgConfirmLine2.visibility = View.VISIBLE
            binding.llConfirmSearchView.visibility = View.GONE
            binding.llConfirmRecent.visibility = View.VISIBLE
        }

        // Source text changed
        binding.editTextSearchConfirm.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                binding.recyclerAutoCompleteSearch.visibility = View.VISIBLE
                val text = s?.toString() ?: ""
                if (text.isNotEmpty() && text.length > 3) {
                    binding.llConfirmSearchView.visibility = View.VISIBLE
                    binding.llConfirmRecent.visibility = View.GONE
                    if (text.length % 2 == 0) {
                        filterSearchAutocompleteApi(text, "source")
                    }
                } else {
                    binding.llConfirmSearchView.visibility = View.GONE
                    binding.llConfirmRecent.visibility = View.VISIBLE
                }
            }
        })
    }

    private fun setupInitialSourceAddress() {
        try {
            val latitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDouble()
            val longitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDouble()
            val geocoder = Geocoder(this, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val add = addresses[0].getAddressLine(0)
                binding.editTextSearchConfirm.setText(add)
                Preferences.save(this, Preferences.KEY_SOURCE_LAT, latitude.toString())
                Preferences.save(this, Preferences.KEY_SOURCE_LONG, longitude.toString())
                Preferences.save(this, Preferences.KEY_SOURCE_NAME, add)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Geocoder error: ${e.message}")
        }
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVE VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.fetchAddressState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    val body = result.data
                    if (body?.flag == 143) {
                        setupSavedAddresses(body.addresses as? ArrayList<com.inride.client.domain.models.Address>
                            ?: arrayListOf())
                    }
                }
                is BaseResult.Error -> {
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
                is BaseResult.Loading -> { /* no-op */ }
            }
        }

        viewModel.placeDetailsState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> handlePlaceDetailsResponse(result.data)
                is BaseResult.Error -> Log.e(TAG, "Place details error: ${result.message}")
                is BaseResult.Loading -> { /* no-op */ }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FETCH ADDRESS (saved addresses)
    // ─────────────────────────────────────────────────────────────

    private fun callFetchAddress() {
        if (!MyApplication.getInstance().isOnline()) return
        val params = hashMapOf(
            "client_id" to "EEBUOvQq7RRJBxJm",
            "access_token" to Preferences.get(this, Preferences.ACCESS_TOKEN)
        )
        com.inride.client.core.util.HomeUtil().putDefaultParams(params)
        viewModel.fetchUserAddress(params)
    }

    private fun setupSavedAddresses(addresses: ArrayList<com.inride.client.domain.models.Address>) {
        if (addresses.isEmpty()) {
            val adapter = SavedPlaceAdapter(this)
            replaceRecyclerWithComposeSavedPlace(binding.recyclerSavedPlace, adapter, emptyList())
        }
    }

    private fun setupRecentList() {
        try {
            val gson = GsonBuilder().create()
            val recentJson = Preferences.get(this, Preferences.KEY_RECENT_SEARCH)
            val recentList: ArrayList<com.inride.client.data.remote.response.RecentSearchModel>? =
                gson.fromJson(recentJson, object : TypeToken<List<com.inride.client.data.remote.response.RecentSearchModel>>() {}.type)
            // RecentPlaceAdapter setup if list is non-empty (matches old behavior — currently no-op)
        } catch (e: Exception) {
            Log.e(TAG, "Recent list error: ${e.message}")
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SEARCH AUTOCOMPLETE (3-API fallback)
    // ─────────────────────────────────────────────────────────────

    private fun filterSearchAutocompleteApi(searchKey: String, sourceType: String) {
        currentSourceType = sourceType
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(this, Preferences.KEY_SEARCH_SEQUANCE)
        if (geoCodeSequenceData.isNullOrEmpty()) return

        val reversePriorityListType = object : TypeToken<ArrayList<ReverseApiPriority>>() {}.type
        val modify: ArrayList<ReverseApiPriority> = gson.fromJson(geoCodeSequenceData, reversePriorityListType)

        if (modify.isEmpty()) return

        val mapName = modify[0].mapName ?: ""
        val urlToCall = modify[0].info?.url ?: ""

        when {
            mapName.equals("ONPREMISES", ignoreCase = true) -> {
                callSearchOpenPremises(0, modify, "$urlToCall$searchKey", sourceType)
            }
            mapName.equals("GOOGLE", ignoreCase = true) -> {
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                val lng = Preferences.get(this, Preferences.KEY_LONGITUDE)
                val language = Preferences.get(this, Preferences.KEY_LANGUAGE)
                val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                val location = "$lat,$lng"
                val fullUrl = "${urlToCall}input=$searchKey&location=$location&radius=100&language=$language&key=$googleMapKey"
                callGoogleMapAutoComplete(0, modify, fullUrl, sourceType)
            }
            mapName.equals("SELFSERVER", ignoreCase = true) -> {
                callSearchSelfServer(0, modify, "$urlToCall$searchKey", sourceType)
            }
        }
    }

    private fun callSearchOpenPremises(
        position: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String,
        sourceType: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        viewModel.searchOpenPremises(urlToCall)
        // Observe once for this call
        viewModel.openPremisesSearchState.observe(this) { result ->
            viewModel.openPremisesSearchState.removeObservers(this)
            when (result) {
                is BaseResult.Success -> {
                    handleOpenPremisesResult(result.data, sourceType, position, modify, urlToCall)
                }
                is BaseResult.Error -> {
                    callSearchAfterFail(position, modify, urlToCall, sourceType)
                }
                is BaseResult.Loading -> { /* no-op */ }
            }
        }
    }

    private fun handleOpenPremisesResult(
        data: JsonArray?,
        sourceType: String,
        position: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String
    ) {
        try {
            val jsonArray = JSONArray(data.toString())
            val selfServerSearchList = ArrayList<SelfServerSearchModel>()
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val model = SelfServerSearchModel().apply {
                    address_name = jsonObject.getString("display_name")
                    lat = jsonObject.getString("lat")
                    lon = jsonObject.getString("lon")
                }
                selfServerSearchList.add(model)
            }
            val adapter = SelfSearchScheduleAdapterNew(
                searchResults = selfServerSearchList,
                sourceType = sourceType,
                onItemSelected = { model, displayName, srcType ->
                    handleSelfSearchItemClick(model, displayName, srcType)
                }
            )
            binding.recyclerAutoCompleteSearch.adapter = adapter
        } catch (e: Exception) {
            Log.e(TAG, "OpenPremises parse error: ${e.message}")
            callSearchAfterFail(position, modify, urlToCall, sourceType)
        }
    }

    private fun callSearchSelfServer(
        position: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String,
        sourceType: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        viewModel.searchSelfServer(urlToCall)
        viewModel.selfServerSearchState.observe(this) { result ->
            viewModel.selfServerSearchState.removeObservers(this)
            when (result) {
                is BaseResult.Success -> {
                    handleSelfServerResult(result.data, sourceType, position, modify, urlToCall)
                }
                is BaseResult.Error -> {
                    callSearchAfterFail(position, modify, urlToCall, sourceType)
                }
                is BaseResult.Loading -> { /* no-op */ }
            }
        }
    }

    private fun handleSelfServerResult(
        data: JsonObject?,
        sourceType: String,
        position: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String
    ) {
        try {
            val mObj = JSONObject(data.toString())
            val jsonArray = mObj.getJSONArray("data")
            val selfServerSearchList = ArrayList<SelfServerSearchModel>()
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val model = SelfServerSearchModel().apply {
                    address_name = jsonObject.getString("display_name")
                    lat = jsonObject.getString("lat")
                    lon = jsonObject.getString("lon")
                }
                selfServerSearchList.add(model)
            }
            val adapter = SelfSearchScheduleAdapterNew(
                searchResults = selfServerSearchList,
                sourceType = sourceType,
                onItemSelected = { model, displayName, srcType ->
                    handleSelfSearchItemClick(model, displayName, srcType)
                }
            )
            binding.recyclerAutoCompleteSearch.adapter = adapter
        } catch (e: Exception) {
            Log.e(TAG, "SelfServer parse error: ${e.message}")
            callSearchAfterFail(position, modify, urlToCall, sourceType)
        }
    }

    private fun callGoogleMapAutoComplete(
        position: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String,
        sourceType: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        viewModel.autoCompleteState.observe(this) { result ->
            viewModel.autoCompleteState.removeObservers(this)
            when (result) {
                is BaseResult.Success -> {
                    handleGoogleAutoCompleteResult(result.data, sourceType, position, modify, urlToCall)
                }
                is BaseResult.Error -> {
                    callSearchAfterFail(position, modify, urlToCall, sourceType)
                }
                is BaseResult.Loading -> { /* no-op */ }
            }
        }
        // Use direct Google Maps call via ViewModel
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE)
        val language = Preferences.get(this, Preferences.KEY_LANGUAGE)
        val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
        val location = "$lat,$lng"
        // Extract search key from URL for direct call
        val searchKey = urlToCall.substringAfter("input=").substringBefore("&")
        viewModel.getAutoComplete(searchKey, location, "100", language, googleMapKey)
    }

    private fun handleGoogleAutoCompleteResult(
        data: JsonObject?,
        sourceType: String,
        position: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String
    ) {
        try {
            val mObj = JSONObject(data.toString())
            val placesResponse = GsonBuilder().create()
                .fromJson(mObj.toString(), PlacesAutocompleteResponse::class.java)

            val adapter = GoogleMapScheduleAutocompleteAdapterNew(
                context = this,
                searchResults = placesResponse.predictions as ArrayList<Prediction>,
                sourceType = currentSourceType,
                onItemSelected = { prediction, displayName, srcType ->
                    handleAutocompleteItemClick(prediction, displayName, srcType)
                }
            )
            binding.recyclerAutoCompleteSearch.adapter = adapter
        } catch (e: Exception) {
            Log.e(TAG, "Google autocomplete parse error: ${e.message}")
            callSearchAfterFail(position, modify, urlToCall, sourceType)
        }
    }

    /**
     * Handles item click from the new autocomplete adapter.
     * Replaces the old pattern of casting context to activity.
     */
    private fun handleAutocompleteItemClick(
        prediction: Prediction,
        displayName: String,
        sourceType: String
    ) {
        setSourceTextFromAdapter(displayName, sourceType)
        // Resolve place details via Google API to get lat/lng
        val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
        if (!prediction.placeId.isNullOrEmpty()) {
            currentSourceType = sourceType
            viewModel.getGooglePlaceDetails(prediction.placeId!!, googleMapKey)
        }
    }

    private fun callSearchAfterFail(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String,
        sourceType: String
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) return

        val mapName = modify[updatePosition].mapName
        when {
            mapName.equals("ONPREMISES", ignoreCase = true) -> {
                callSearchOpenPremises(updatePosition, modify, urlToCall, sourceType)
            }
            mapName.equals("GOOGLE", ignoreCase = true) -> {
                callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType)
            }
            mapName.equals("SELFSERVER", ignoreCase = true) -> {
                callSearchSelfServer(updatePosition, modify, urlToCall, sourceType)
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ADAPTER CALLBACKS
    // ─────────────────────────────────────────────────────────────

    /**
     * Handles item click from SelfSearch / OnPremises adapters.
     * These results already have lat/lng, so save directly and navigate.
     */
    private fun handleSelfSearchItemClick(
        model: SelfServerSearchModel,
        displayName: String,
        sourceType: String
    ) {
        setSourceTextFromAdapter(displayName, sourceType)
        if (sourceType == "source") {
            Preferences.save(this, Preferences.KEY_SOURCE_LAT, model.lat ?: "")
            Preferences.save(this, Preferences.KEY_SOURCE_LONG, model.lon ?: "")
            Preferences.save(this, Preferences.KEY_SOURCE_NAME, model.address_name ?: "")
        } else {
            Preferences.save(this, Preferences.KEY_DESTINATION_LAT, model.lat ?: "")
            Preferences.save(this, Preferences.KEY_DESTINATION_LONG, model.lon ?: "")
            Preferences.save(this, Preferences.KEY_DESTINATION_NAME, model.address_name ?: "")
        }
        // Check if both source and destination are set, then navigate
        if (binding.editTextSearchConfirm.text.toString().isNotEmpty() &&
            binding.editTextSearchDestConfirm.text.toString().isNotEmpty()
        ) {
            navigateToConfirm()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // PUBLIC METHODS
    // ─────────────────────────────────────────────────────────────

    /**
     * Called by GoogleMapScheduleAutocompleteAdapter when user selects a place.
     * This method is accessed via casting context.
     */
    fun setSourceTextFromAdapter(source: String, sourceType: String) {
        if (sourceType == "source") {
            binding.editTextSearchConfirm.setText(source)
            binding.editTextSearchDestConfirm.requestFocus()
        } else {
            binding.editTextSearchDestConfirm.setText(source)
            Utils.hideKeyboard(this)
        }
    }

    /**
     * Called by GoogleMapScheduleAutocompleteAdapter after place details are resolved.
     */
    fun estimateFire(placeDetailsResponse: PlaceDetailsResponse?) {
        if (placeDetailsResponse == null) return

        if (binding.editTextSearchConfirm.isFocused) {
            if (binding.editTextSearchDestConfirm.text.toString().isNotEmpty()) {
                navigateToConfirm()
            }
        } else if (binding.editTextSearchDestConfirm.isFocused) {
            if (binding.editTextSearchConfirm.text.toString().isNotEmpty()) {
                navigateToConfirm()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // PLACE DETAILS (ViewModel-driven)
    // ─────────────────────────────────────────────────────────────

    private fun handlePlaceDetailsResponse(data: JsonObject?) {
        if (data == null) return
        try {
            val mObj = JSONObject(data.toString())
            val placeDetails = GsonBuilder().create()
                .fromJson(mObj.toString(), PlaceDetailsResponse::class.java)

            if (placeDetails.status == "OK" && placeDetails.result != null) {
                val lat = placeDetails.result.geometry.location.lat.toString()
                val lng = placeDetails.result.geometry.location.lng.toString()

                if (currentSourceType == "source") {
                    Preferences.save(this, Preferences.KEY_SOURCE_LAT, lat)
                    Preferences.save(this, Preferences.KEY_SOURCE_LONG, lng)
                } else {
                    Preferences.save(this, Preferences.KEY_DESTINATION_LAT, lat)
                    Preferences.save(this, Preferences.KEY_DESTINATION_LONG, lng)
                }
                estimateFire(placeDetails)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Place details parse error: ${e.message}")
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MAP PICKER
    // ─────────────────────────────────────────────────────────────

    private fun launchMapPicker(isSource: Boolean) {
        Utils.hideKeyboard(this)
        val intent = SchedulePlacePicker.IntentBuilder()
            .setLatLong(
                Preferences.get(this, Preferences.KEY_LATITUDE).toDouble(),
                Preferences.get(this, Preferences.KEY_LONGITUDE).toDouble()
            )
            .showLatLong(true)
            .setIsSoruce(isSource)
            .setScheduleTime(binding.textScheduleTimeDate.text.toString())
            .setIsScheduleSoruce(true)
            .setMapType(MapType.NORMAL)
            .build(this)
        mapPickerLauncher.launch(intent)
    }

    private fun handleMapPickerResult(resultCode: Int, data: Intent?) {
        if (resultCode != RESULT_OK || data == null) return

        try {
            val isSource = data.getStringExtra("isSource")
            val latitude = data.getDoubleExtra("latitude", 0.0)
            val longitude = data.getDoubleExtra("longitude", 0.0)
            val shortAddress = data.getStringExtra("shortAddress") ?: ""

            if (isSource.equals("true", ignoreCase = true)) {
                binding.editTextSearchConfirm.setText(shortAddress)
                Preferences.save(this, Preferences.KEY_SOURCE_LAT, "$latitude")
                Preferences.save(this, Preferences.KEY_SOURCE_LONG, "$longitude")
                Preferences.save(this, Preferences.KEY_SOURCE_NAME, shortAddress)

                if (binding.editTextSearchDestConfirm.text.toString().isNotEmpty()) {
                    navigateToConfirm()
                }
            } else {
                binding.editTextSearchDestConfirm.setText(shortAddress)
                Preferences.save(this, Preferences.KEY_DESTINATION_LAT, "$latitude")
                Preferences.save(this, Preferences.KEY_DESTINATION_LONG, "$longitude")
                Preferences.save(this, Preferences.KEY_DESTINATION_NAME, shortAddress)

                if (binding.editTextSearchConfirm.text.toString().isNotEmpty()) {
                    navigateToConfirm()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Map picker result error: ${e.message}")
        }
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────

    private fun navigateToConfirm() {
        val intent = Intent(this, ScheduleConfirmRequestActivityNew::class.java)
        intent.putExtra("mScheduleTime", binding.textScheduleTimeDate.text.toString())
        startActivity(intent)
        finish()
    }

    fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            runOnUiThread {
                val intent = Intent(this, SessionExpiredActivityNew::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Logout error: ${e.message}")
        }
    }

    private fun replaceRecyclerWithComposeSavedPlace(
        recyclerView: androidx.recyclerview.widget.RecyclerView,
        adapter: SavedPlaceAdapter,
        searchResults: List<com.inride.client.domain.models.fetchaddress.SavedAddress>
    ) {
        val parent = recyclerView.parent as ViewGroup
        val index = parent.indexOfChild(recyclerView)
        val layoutParams = recyclerView.layoutParams

        parent.removeView(recyclerView)

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                adapter.SavedPlaceListScreen(searchResults)
            }
        }
        parent.addView(composeView, index, layoutParams)
    }
}
