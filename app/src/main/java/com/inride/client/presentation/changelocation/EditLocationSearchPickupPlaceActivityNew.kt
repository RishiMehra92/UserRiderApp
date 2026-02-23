package com.inride.client.presentation.changelocation

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.ChangeLocation.EstimateFairModel
import com.inride.client.ChangeLocation.LocChangeModel
import com.inride.client.HomeUtil
import com.inride.client.Models.FetchAddressModel
import com.inride.client.Models.LoginOtp.LastEngagementInfo
import com.inride.client.Models.searchSelf.SelfServerSearchModel
import com.inride.client.Models.verifyOTP.ReverseApiPriority
import com.inride.client.NewSchedule.ScheduleConfirmRequestActivity
import com.inride.client.NewSchedule.SchedulePlacePicker
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.ArrvingDriverActivity
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.SessionExpiredActivity
import com.inride.client.adapters.SavedPlaceAdapter
import com.inride.client.common.Preferences
import com.inride.client.common.Utils
import com.inride.client.databinding.ActivityEditLocationSearchPickupBinding
import com.inride.client.home.placepicker.MapType
import com.inride.client.responseModel.RecentSearchModel
import com.inride.client.responseModel.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.responseModel.autocompleteResponse.Prediction
import com.inride.client.responseModel.placeDetail.PlaceDetailsResponse
import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.inride.client.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException
import java.lang.reflect.Type
import java.util.Locale
import java.util.UUID

@AndroidEntryPoint
class EditLocationSearchPickupPlaceActivityNew : BaseActivity() {

    private lateinit var binding: ActivityEditLocationSearchPickupBinding
    private val viewModel: ChangeLocationViewModel by viewModels()

    private var lastEngagementInfo: LastEngagementInfo? = null
    private var refreshingAutoComplete = false
    private lateinit var searchAdapter: ChangeLocationSearchAdapter
    private var currentSearchSourceType: String = "destination"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditLocationSearchPickupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        window.statusBarColor = Color.WHITE

        initializeViews()
        setupListeners()
        setupInitialLocation()
    }

    override fun onResume() {
        super.onResume()
        loadLastEngagementInfo()
        callFetchAddress()
    }

    private fun initializeViews() {
        binding.apply {
            val layoutManager = LinearLayoutManager(applicationContext)
            recyclerAutoCompleteSearch.layoutManager = layoutManager

            val recentLayoutManager = LinearLayoutManager(this@EditLocationSearchPickupPlaceActivityNew, LinearLayoutManager.VERTICAL, false)
            recyclerRecentPlace.layoutManager = recentLayoutManager

            val savedLayoutManager = LinearLayoutManager(this@EditLocationSearchPickupPlaceActivityNew, LinearLayoutManager.VERTICAL, false)
            recyclerSavedPlace.layoutManager = savedLayoutManager

            // Set schedule time from intent
            val scheduleTime = intent.getStringExtra("ScheduleTime")
            if (!scheduleTime.isNullOrEmpty()) {
                toolBar.tvToolbarTitle.text = scheduleTime
            } else {
                toolBar.tvToolbarTitle.text = "Edit Destination"
            }

            // Request focus on destination field initially
            editTextSearchDestConfirm.requestFocus()
            relDestinationConfirm.background = getDrawable(R.drawable.bg_menu_item_color_black)
           Utils.showKeyboard(this@EditLocationSearchPickupPlaceActivityNew, editTextSearchDestConfirm)

            // Initialize tab background
            llRecentAdd.setBackgroundResource(R.drawable.button_tab_bg)
            llSaveAdd.background = null
        }

        // Set up search adapter with callbacks
        searchAdapter = ChangeLocationSearchAdapter(
            onItemClick = { item -> onSearchItemSelected(item) },
            onSaveClick = null,
            showSaveButton = false
        )
        binding.recyclerAutoCompleteSearch.adapter = searchAdapter
    }

    private fun onSearchItemSelected(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val shortName = item.fullAddress.split(",").firstOrNull() ?: item.fullAddress
        if (currentSearchSourceType == "source") {
            binding.editTextSearchConfirm.setText(shortName)
            Preferences.save(this, Preferences.KEY_SOURCE_LAT, item.latitude)
            Preferences.save(this, Preferences.KEY_SOURCE_LONG, item.longitude)
            Preferences.save(this, Preferences.KEY_SOURCE_NAME, item.fullAddress)
            binding.editTextSearchDestConfirm.requestFocus()
        } else {
            binding.editTextSearchDestConfirm.setText(shortName)
             Utils.hideKeyboard(this)

            if (item.placeId.isNotEmpty()) {
                // Google result — resolve place details then estimate fare
                resolveGooglePlaceAndEstimate(item)
            } else {
                // Self/OnPremises — already has lat/lng
                Preferences.save(this, Preferences.KEY_DESTINATION_LAT, item.latitude)
                Preferences.save(this, Preferences.KEY_DESTINATION_LONG, item.longitude)
                Preferences.save(this, Preferences.KEY_DESTINATION_NAME, item.fullAddress)
                callFairEstimateAPI(item.latitude, item.longitude, item.fullAddress)
            }
        }
    }

    private fun resolveGooglePlaceAndEstimate(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val googleKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
        ApiClient.getGoogleMapClient().create(ApiInterface::class.java)
            .getGooglePlaceApi(item.placeId, googleKey)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val placeDetails = GsonBuilder().create().fromJson(
                            response.body().toString(), PlaceDetailsResponse::class.java
                        )
                        if (placeDetails.status == "OK" && placeDetails.result != null) {
                            val lat = placeDetails.result.geometry.location.lat.toString()
                            val lng = placeDetails.result.geometry.location.lng.toString()
                            Preferences.save(this@EditLocationSearchPickupPlaceActivityNew, Preferences.KEY_DESTINATION_LAT, lat)
                            Preferences.save(this@EditLocationSearchPickupPlaceActivityNew, Preferences.KEY_DESTINATION_LONG, lng)
                            Preferences.save(this@EditLocationSearchPickupPlaceActivityNew, Preferences.KEY_DESTINATION_NAME, item.fullAddress)

                            val pred = Prediction().apply {
                                this.lat = placeDetails.result.geometry.location.lat
                                this.lng = placeDetails.result.geometry.location.lng
                                this.description = item.fullAddress
                            }
                            com.inride.client.Utils.Utils.setRecentList(this@EditLocationSearchPickupPlaceActivityNew, pred)
                            callFairEstimateAPI(lat, lng, item.fullAddress)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Toast.makeText(
                        this@EditLocationSearchPickupPlaceActivityNew,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun setupInitialLocation() {
        try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val latitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDoubleOrNull() ?: 0.0
            val longitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDoubleOrNull() ?: 0.0

            if (latitude != 0.0 && longitude != 0.0) {
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                if (addresses != null && addresses.isNotEmpty()) {
                    val address = addresses[0].getAddressLine(0)
                    binding.editTextSearchConfirm.setText(address)
                    Preferences.save(this, Preferences.KEY_SOURCE_LAT, latitude.toString())
                    Preferences.save(this, Preferences.KEY_SOURCE_LONG, longitude.toString())
                    Preferences.save(this, Preferences.KEY_SOURCE_NAME, address)
                }
            }
        } catch (e: IOException) {
            Log.e("EditLocationPickup", "Geocoder error", e)
        }
    }

    private fun setupListeners() {
        binding.apply {
            // Back button
            toolBar.rrBackView.setOnClickListener { finish() }

            // Set on map destination
            imgSetOnMapDestinationConfirm.setOnClickListener { setOnMapDestinationClick() }

            // Set on map source (disabled in original)
            imgSetOnMapSourceConfirm.setOnClickListener {
                // setOnMapSourceClick()
            }

            // Recent addresses tab
            textViewRecentAddresses.setOnClickListener {
                setUpRecentListOnSearch()
                textViewRecentAddresses.setTextColor(resources.getColor(R.color.greennew))
                textViewSavedPlaces.setTextColor(resources.getColor(R.color.mylocationcolor))
                recyclerSavedPlace.visibility = View.GONE
                recyclerRecentPlace.visibility = View.VISIBLE
                llRecentAdd.setBackgroundResource(R.drawable.button_tab_bg)
                llSaveAdd.background = null
                Utils.hideKeyboard(this@EditLocationSearchPickupPlaceActivityNew)
            }

            // Saved places tab
            textViewSavedPlaces.setOnClickListener {
                textViewSavedPlaces.setTextColor(resources.getColor(R.color.greennew))
                textViewRecentAddresses.setTextColor(resources.getColor(R.color.mylocationcolor))
                recyclerSavedPlace.visibility = View.VISIBLE
                recyclerRecentPlace.visibility = View.GONE
                Utils.hideKeyboard(this@EditLocationSearchPickupPlaceActivityNew)
                llSaveAdd.setBackgroundResource(R.drawable.button_tab_bg)
                llRecentAdd.background = null
            }

            // Destination focus listener
            editTextSearchDestConfirm.onFocusChangeListener = View.OnFocusChangeListener { _, _ ->
                Log.e("SHUBh--AfterTex", "onFocusChange editTextSearchDestConfirm")
                relDestinationConfirm.background = getDrawable(R.drawable.bg_menu_item_color_black)
                relSourceConfirm.background = getDrawable(R.drawable.bg_menu_item_color_f7_r)
                llConfirmCurrentLocation.visibility = View.GONE
                llConfirmSetOnMapSource.visibility = View.VISIBLE
                imgConfirmLine2.visibility = View.VISIBLE
                imgConfirmLine.visibility = View.GONE
                llConfirmSearchView.visibility = View.GONE
                llConfirmRecent.visibility = View.VISIBLE
            }

            // Destination text watcher
            editTextSearchDestConfirm.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    recyclerAutoCompleteSearch.visibility = View.VISIBLE
                    if (s != null && s.length > 3) {
                        llConfirmSearchView.visibility = View.VISIBLE
                        llConfirmRecent.visibility = View.GONE
                        if (s.length % 2 == 0) {
                            filterSearchAutocompleteApi(s.toString(), "destination")
                        }
                    } else {
                        Log.e("SHUBh--AfterTex", "sdf")
                        llConfirmSearchView.visibility = View.GONE
                        llConfirmRecent.visibility = View.VISIBLE
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            // Source focus listener
            editTextSearchConfirm.onFocusChangeListener = View.OnFocusChangeListener { _, _ ->
                Log.e("SHUBh--AfterTex", "onFocusChange editTextSearchConfirm")
                relDestinationConfirm.background = getDrawable(R.drawable.bg_menu_item_color_f7_r)
                relSourceConfirm.background = getDrawable(R.drawable.bg_menu_item_color_black)
                llConfirmCurrentLocation.visibility = View.VISIBLE
                llConfirmSetOnMapSource.visibility = View.VISIBLE
                imgConfirmLine.visibility = View.VISIBLE
                imgConfirmLine2.visibility = View.VISIBLE
                llConfirmSearchView.visibility = View.GONE
                llConfirmRecent.visibility = View.VISIBLE
            }

            // Source text watcher
            editTextSearchConfirm.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    recyclerAutoCompleteSearch.visibility = View.VISIBLE
                    if (s != null && s.isNotEmpty() && s.length > 3) {
                        llConfirmSearchView.visibility = View.VISIBLE
                        llConfirmRecent.visibility = View.GONE
                        if (s.length % 2 == 0) {
                            filterSearchAutocompleteApi(s.toString(), "source")
                        }
                    } else {
                        llConfirmSearchView.visibility = View.GONE
                        llConfirmRecent.visibility = View.VISIBLE
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }
    }

    private fun loadLastEngagementInfo() {
        val engagementData = Preferences.get(this, Preferences.LAST_ENGAGEMENT_DATA)
        if (engagementData.isNotEmpty()) {
            val gson = GsonBuilder().create()
            lastEngagementInfo = gson.fromJson(engagementData, LastEngagementInfo::class.java)
        }
    }

    private fun callFetchAddress() {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = mapOf(
                "client_id" to "EEBUOvQq7RRJBxJm",
                "access_token" to Preferences.get(this, Preferences.ACCESS_TOKEN),
                "latitude" to Preferences.get(this, Preferences.KEY_LATITUDE),
                "longitude" to Preferences.get(this, Preferences.KEY_LONGITUDE)
            ).toMutableMap()

            HomeUtil().putDefaultParams(params)
          //  Log.i("FindADriver-Prams", JSONObject(params).toString())

            apiInterface.fetchUserAddress(params).enqueue(object : Callback<FetchAddressModel> {
                override fun onResponse(call: Call<FetchAddressModel>, response: Response<FetchAddressModel>) {
                    try {
                        if (response.body()?.flag == 143) {
                            setupRecentLocationOnHome(response.body()?.addresses as? ArrayList<com.inride.client.Models.Address> ?: ArrayList())
                        }
                    } catch (e: Exception) {
                        Log.e("EditLocationPickup", "Error in fetchUserAddress", e)
                    }
                }

                override fun onFailure(call: Call<FetchAddressModel>, t: Throwable) {
                    Toast.makeText(this@EditLocationSearchPickupPlaceActivityNew, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            Log.e("EditLocationPickup", "Exception in callFetchAddress", e)
        }
    }

    private fun setupRecentLocationOnHome(mSavedAddress: ArrayList<com.inride.client.Models.Address>) {
        if (mSavedAddress.isEmpty()) {
            binding.recyclerSavedPlace.adapter = SavedPlaceAdapter(this, ArrayList())
        }
    }

    private fun setUpRecentListOnSearch() {
        val gson = GsonBuilder().create()
        val recentJson = Preferences.get(this, Preferences.KEY_RECENT_SEARCH)
        if (recentJson.isNotEmpty()) {
            val mRecentArray: ArrayList<RecentSearchModel>? = gson.fromJson(recentJson, object : TypeToken<List<RecentSearchModel>>() {}.type)
            if (mRecentArray != null && mRecentArray.isNotEmpty()) {
                // RecentPlaceAdapter can be set here
            }
        }
    }

    // ─────────────────── Search Autocomplete ───────────────────

    private fun filterSearchAutocompleteApi(searchKey: String, sourceType: String) {
        currentSearchSourceType = sourceType
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(this, Preferences.KEY_SEARCH_SEQUANCE)

        if (geoCodeSequenceData.isEmpty()) return

        try {
            val reversePriorityListType: Type = object : TypeToken<ArrayList<ReverseApiPriority>>() {}.type
            val modify: ArrayList<ReverseApiPriority> = gson.fromJson(geoCodeSequenceData, reversePriorityListType)

            if (modify.isNotEmpty()) {
                val mapName = modify[0].mapName
                val urlToCall = modify[0].info.url

                when {
                    mapName.equals("ONPREMISES", ignoreCase = true) -> {
                        Log.e("filterSearch", "ONPREMISES")
                        callSearchOpenPremises(0, modify, urlToCall + searchKey, sourceType)
                    }
                    mapName.equals("GOOGLE", ignoreCase = true) -> {
                        Log.e("filterSearch", "GoogleAPI")
                        val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                        val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                        val language = Preferences.get(this, Preferences.KEY_LANGUAGE)
                        val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                        val location = "$lat,$longt"
                        val url = "$urlToCall?input=$searchKey&location=$location&radius=100&language=$language&key=$googleMapKey"
                        callGoogleMapAutoComplete(0, modify, url, sourceType)
                    }
                    mapName.equals("SELFSERVER", ignoreCase = true) -> {
                        Log.e("filterSearch", "SELFAPI")
                        callSearchSelfServer(0, modify, urlToCall + searchKey, sourceType)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("filterSearch", "Exception", e)
        }
    }

    private fun callSearchOpenPremises(position: Int, modify: ArrayList<ReverseApiPriority>, urlToCall: String, sourceType: String) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.searchAutoCompleteOpenPremises(urlToCall).enqueue(object : Callback<JsonArray> {
                override fun onResponse(call: Call<JsonArray>, response: Response<JsonArray>) {
                    try {
                        val jsonArray = JSONArray(response.body().toString())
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

                        val items = selfServerSearchList.map { model ->
                            ChangeLocationSearchAdapter.SearchResultItem(
                                name = model.address_name?.split(",")?.firstOrNull() ?: "",
                                fullAddress = model.address_name ?: "",
                                latitude = model.lat ?: "",
                                longitude = model.lon ?: "",
                                sourceProvider = "ONPREMISES"
                            )
                        }
                        searchAdapter.updateList(items)
                    } catch (e: Exception) {
                        Log.e("callSearchOpenPremises", "Error", e)
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                }

                override fun onFailure(call: Call<JsonArray>, t: Throwable) {
                    Toast.makeText(this@EditLocationSearchPickupPlaceActivityNew, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    callSearchAfterFail(position, modify, urlToCall, sourceType)
                }
            })
        } catch (e: Exception) {
            Log.e("callSearchOpenPremises", "Exception", e)
            callSearchAfterFail(position, modify, urlToCall, sourceType)
        }
    }

    private fun callSearchSelfServer(position: Int, modify: ArrayList<ReverseApiPriority>, urlToCall: String, sourceType: String) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.searchAutoComplete(urlToCall).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val mObj = JSONObject(response.body().toString())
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

                        val items = selfServerSearchList.map { model ->
                            ChangeLocationSearchAdapter.SearchResultItem(
                                name = model.address_name?.split(",")?.firstOrNull() ?: "",
                                fullAddress = model.address_name ?: "",
                                latitude = model.lat ?: "",
                                longitude = model.lon ?: "",
                                sourceProvider = "SELFSERVER"
                            )
                        }
                        searchAdapter.updateList(items)
                    } catch (e: Exception) {
                        Log.e("callSearchSelfServer", "Error", e)
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Toast.makeText(this@EditLocationSearchPickupPlaceActivityNew, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    callSearchAfterFail(position, modify, urlToCall, sourceType)
                }
            })
        } catch (e: Exception) {
            Log.e("callSearchSelfServer", "Exception", e)
            callSearchAfterFail(position, modify, urlToCall, sourceType)
        }
    }

    private fun callGoogleMapAutoComplete(linePosition: Int, modify: ArrayList<ReverseApiPriority>, urlToCall: String, sourceType: String) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface::class.java)
            apiInterface.searchAutoComplete(urlToCall).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val mObj = JSONObject(response.body().toString())
                        val placesAutocompleteResponse = GsonBuilder().create().fromJson(mObj.toString(), PlacesAutocompleteResponse::class.java)

                        val items = (placesAutocompleteResponse.predictions ?: emptyList()).map { pred ->
                            ChangeLocationSearchAdapter.SearchResultItem(
                                name = pred.description?.split(",")?.firstOrNull() ?: "",
                                fullAddress = pred.description ?: "",
                                latitude = pred.lat?.toString() ?: "",
                                longitude = pred.lng?.toString() ?: "",
                                placeId = pred.placeId ?: "",
                                sourceProvider = "GOOGLE"
                            )
                        }
                        searchAdapter.updateList(items)
                    } catch (e: Exception) {
                        Log.e("callGoogleMapAutoComplete", "Error", e)
                        callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Log.e("callGoogleMapAutoComplete", "Failure", t)
                    callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                }
            })
        } catch (e: Exception) {
            Log.e("callGoogleMapAutoComplete", "Exception", e)
            callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
        }
    }

    private fun callSearchAfterFail(linePosition: Int, modify: ArrayList<ReverseApiPriority>, urlToCall: String, sourceType: String) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            Log.e("callSearchAfterFail", "Position is greater than the list size.")
            return
        }

        val mapName = modify[updatePosition].mapName
        when {
            mapName.equals("ONPREMISES", ignoreCase = true) -> {
                Log.e("filterSearch", "ONPREMISES")
                callSearchOpenPremises(updatePosition, modify, urlToCall, sourceType)
            }
            mapName.equals("GOOGLE", ignoreCase = true) -> {
                Log.e("filterSearch", "GoogleAPI")
                callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType)
            }
            mapName.equals("SELFSERVER", ignoreCase = true) -> {
                Log.e("filterSearch", "SELFAPI")
                callSearchSelfServer(updatePosition, modify, urlToCall, sourceType)
            }
        }
    }

    // ─────────────────── Set Source/Destination from Adapter ───────────────────

    fun setSourceTextFromAdapter(source: String, sourceType: String) {
        if (sourceType.equals("source", ignoreCase = true)) {
            binding.editTextSearchConfirm.setText(source)
            binding.editTextSearchDestConfirm.requestFocus()
        } else {
            binding.editTextSearchDestConfirm.setText(source)
            Utils.hideKeyboard(this)
        }
    }

    // ─────────────────── Set on Map ───────────────────

    private fun setOnMapSourceClick() {
         Utils.hideKeyboard(this)
        val intent = SchedulePlacePicker.IntentBuilder()
            .setLatLong(
                Preferences.get(this, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0,
                Preferences.get(this, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0
            )
            .showLatLong(true)
            .setIsSoruce(true)
            .setScheduleTime(binding.toolBar.tvToolbarTitle.text.toString())
            .setIsScheduleSoruce(true)
            .setMapType(MapType.NORMAL)
            .build(this)
        startActivityForResult(intent, 2022)
    }

    private fun setOnMapDestinationClick() {
        Utils.hideKeyboard(this)
        val intent = SchedulePlacePicker.IntentBuilder()
            .setLatLong(
                Preferences.get(this, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0,
                Preferences.get(this, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0
            )
            .showLatLong(true)
            .setIsSoruce(false)
            .setScheduleTime(binding.toolBar.tvToolbarTitle.text.toString())
            .setIsScheduleSoruce(true)
            .setMapType(MapType.NORMAL)
            .build(this)
        startActivityForResult(intent, 2022)
    }

    // ─────────────────── Activity Result ───────────────────

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || requestCode != 2022 || data == null) return

        try {
            val isSource = data.getStringExtra("isSource") ?: "false"
            val latitude = data.getDoubleExtra("latitude", 0.0)
            val longitude = data.getDoubleExtra("longitude", 0.0)
            val shortAddress = data.getStringExtra("shortAddress") ?: ""

            if (isSource.equals("true", ignoreCase = true)) {
                binding.editTextSearchConfirm.setText(shortAddress)
                Preferences.save(this, Preferences.KEY_SOURCE_LAT, latitude.toString())
                Preferences.save(this, Preferences.KEY_SOURCE_LONG, longitude.toString())
                Preferences.save(this, Preferences.KEY_SOURCE_NAME, shortAddress)

                if (binding.editTextSearchDestConfirm.text.toString().isNotEmpty()) {
                    val intent = Intent(this, ScheduleConfirmRequestActivity::class.java)
                    intent.putExtra("mScheduleTime", binding.toolBar.tvToolbarTitle.text.toString())
                    startActivity(intent)
                    finish()
                }
            } else {
                binding.editTextSearchDestConfirm.setText(shortAddress)
                Preferences.save(this, Preferences.KEY_DESTINATION_LAT, latitude.toString())
                Preferences.save(this, Preferences.KEY_DESTINATION_LONG, longitude.toString())
                Preferences.save(this, Preferences.KEY_DESTINATION_NAME, shortAddress)

                if (binding.editTextSearchConfirm.text.toString().isNotEmpty()) {
                    val intent = Intent(this, ScheduleConfirmRequestActivity::class.java)
                    intent.putExtra("mScheduleTime", binding.toolBar.tvToolbarTitle.text.toString())
                    startActivity(intent)
                    finish()
                }
            }
        } catch (e: Exception) {
            Log.e("EditLocationPickup", "Error in onActivityResult", e)
        }
    }

    // ─────────────────── Fare Estimate & Drop Location ───────────────────

    fun estimateFire(placeDetailsResponse: PlaceDetailsResponse, description: String) {
        val dropLat = placeDetailsResponse.result.geometry.location.lat.toString()
        val dropLong = placeDetailsResponse.result.geometry.location.lng.toString()
        callFairEstimateAPI(dropLat, dropLong, description)
    }

    private fun callFairEstimateAPI(dropLat: String, dropLang: String, dropAddName: String) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            if (lastEngagementInfo == null) {
                Toast.makeText(this, "Engagement info not loaded", Toast.LENGTH_SHORT).show()
                return
            }

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val engagementID = lastEngagementInfo!!.engagementId.toString()
            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)

            val params = mapOf(
                "access_token" to accessToken,
                Constants.KEY_ENGAGEMENT_ID to engagementID,
                Constants.KEY_LATITUDE to dropLat,
                Constants.KEY_LONGITUDE to dropLang
            ).toMutableMap()

            HomeUtil().putDefaultParams(params)
            //Log.i("FairEstimate-Prams", JSONObject(params).toString())

            apiInterface.fareEstimateWithNewDrop(params).enqueue(object : Callback<EstimateFairModel> {
                override fun onResponse(call: Call<EstimateFairModel>, response: Response<EstimateFairModel>) {
                    try {
                        if (response.body()?.flag == 143) {
                            val oldFare = response.body()?.oldFare.toString()
                            val newFare = response.body()?.newFare.toString()
                            showFareDialog(oldFare, newFare, dropLat, dropLang, dropAddName)
                        } else if (response.body()?.flag == 101) {
                            Toast.makeText(this@EditLocationSearchPickupPlaceActivityNew, response.body()?.message ?: "Error", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("callFairEstimateAPI", "Error", e)
                    }
                }

                override fun onFailure(call: Call<EstimateFairModel>, t: Throwable) {
                    Toast.makeText(this@EditLocationSearchPickupPlaceActivityNew, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            Log.e("callFairEstimateAPI", "Exception", e)
        }
    }

    private fun showFareDialog(oldFare: String, newFare: String, dropLat: String, dropLang: String, dropAddName: String) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_edit_drop)

        val tvPickup = dialog.findViewById<AppCompatTextView>(R.id.tvPickup)
        val tvDrop = dialog.findViewById<AppCompatTextView>(R.id.tvDrop)
        val tvOldFareValue = dialog.findViewById<AppCompatTextView>(R.id.tvOldFareValue)
        val tvNewFareValue = dialog.findViewById<AppCompatTextView>(R.id.tvNewFareValue)
        val btnOk = dialog.findViewById<AppCompatButton>(R.id.btnOk)
        val btnCancel = dialog.findViewById<AppCompatButton>(R.id.btnCancel)

        tvPickup.text = lastEngagementInfo?.dropLocationAddress ?: ""
        tvDrop.text = dropAddName
        tvOldFareValue.text = oldFare
        tvNewFareValue.text = newFare

        btnOk.setOnClickListener {
            sendDropLocationAPI(dropLat, dialog, dropLang, dropAddName)
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun sendDropLocationAPI(dropLat: String, dialog: Dialog, dropLang: String, dropAddName: String) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            if (lastEngagementInfo == null) {
                Toast.makeText(this, "Engagement info not loaded", Toast.LENGTH_SHORT).show()
                return
            }

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
            val engagementID = lastEngagementInfo!!.engagementId.toString()
            val sessionId = lastEngagementInfo!!.sessionId.toString()

            val params = mapOf(
                "access_token" to accessToken,
                "session_id" to sessionId,
                Constants.KEY_OP_DROP_LATITUDE to dropLat,
                Constants.KEY_OP_DROP_LONGITUDE to dropLang,
                "engagement_id" to engagementID,
                "locale" to Preferences.get(this, Preferences.KEY_LANGUAGE)
            ).toMutableMap()

          //  Log.i("DropAPI-Prams", JSONObject(params).toString())

            apiInterface.addDropLocation(params).enqueue(object : Callback<LocChangeModel> {
                override fun onResponse(call: Call<LocChangeModel>, response: Response<LocChangeModel>) {
                    try {
                        if (response.body()?.flag == 143) {
                            dialog.dismiss()
                            val intent = Intent(this@EditLocationSearchPickupPlaceActivityNew, ArrvingDriverActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            startActivity(intent)
                        } else if (response.body()?.flag == 101) {
                            Toast.makeText(this@EditLocationSearchPickupPlaceActivityNew, response.body()?.message ?: "Error", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("sendDropLocationAPI", "Error", e)
                    }
                }

                override fun onFailure(call: Call<LocChangeModel>, t: Throwable) {
                    Toast.makeText(this@EditLocationSearchPickupPlaceActivityNew, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            Log.e("sendDropLocationAPI", "Exception", e)
        }
    }

    // ─────────────────── Logout ───────────────────

    private fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            runOnUiThread {
                val intent = Intent(this, SessionExpiredActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (e: Exception) {
            Log.e("EditLocationPickup", "Logout error", e)
        }
    }

    // ─────────────────── Helper ───────────────────

    private fun getUUID(): String = UUID.randomUUID().toString()
}
