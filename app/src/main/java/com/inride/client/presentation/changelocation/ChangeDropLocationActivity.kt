package com.inride.client.presentation.changelocation

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.Utils
import com.inride.client.presentation.composables.ChangeDropLocationScreen
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import kotlin.jvm.java

 
@AndroidEntryPoint
class ChangeDropLocationActivity : BaseActivity() {

    private val viewModel: ChangeLocationViewModel by viewModels()

    private var lastEngagementInfo: LastEngagementInfo? = null
    private var lastUpdateParams: MutableMap<String, String>? = null

    private lateinit var searchAdapter: ChangeLocationSearchAdapter

    // Compose state variables
    private var destinationQuery by mutableStateOf("")
    private var isSearching by mutableStateOf(false)
    private var noRegionFound by mutableStateOf(false)
    private var pickupAddress by mutableStateOf("")
    private var dropAddress by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Transparent status bar for bottom sheet overlay
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        window.statusBarColor = Color.TRANSPARENT

        initViews()
        setupListeners()
        observeViewModel()

        // Set up ComposeView
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                ChangeDropLocationScreen(
                    destinationQuery = destinationQuery,
                    onDestinationChange = { newQuery ->
                        destinationQuery = newQuery.trimEnd()
                        handleDestinationQueryChange(newQuery)
                    },
                    isSearching = isSearching,
                    noRegionFound = noRegionFound,
                    pickupAddress = pickupAddress,
                    onBackClick = {
                        Utils.hideKeyboard(this@ChangeDropLocationActivity)
                        finish()
                    },
                    onSetOnMapClick = {
                        openDropPlacePicker()
                    },
                    searchResultContent = {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { context ->
                                androidx.recyclerview.widget.RecyclerView(context).apply {
                                    layoutManager = LinearLayoutManager(context)
                                    adapter = searchAdapter
                                }
                            }
                        )
                    }
                )
            }
        }
        setContentView(composeView)
    }

    override fun onResume() {
        super.onResume()
        loadLastEngagementInfo()
    }

    // ─────────────────── Initialization ───────────────────

    private fun initViews() {
        searchAdapter = ChangeLocationSearchAdapter(
            onItemClick = { item -> onSearchItemSelected(item) },
            onSaveClick = { item ->
                val params = HashMap<String, String>().apply {
                    put("google_place_id", item.placeId.ifEmpty { "google_place_id" })
                    put("address", item.name)
                    put("instructions", item.fullAddress)
                    put("latitude", item.latitude.ifEmpty { "0.0" })
                    put("longitude", item.longitude.ifEmpty { "0.0" })
                    put("type", "SAVED")
                    put("access_token", Preferences.get(this@ChangeDropLocationActivity, Preferences.ACCESS_TOKEN) ?: "")
                    HomeUtil().putDefaultParams(this)
                }
                Utils.saveAddress(this@ChangeDropLocationActivity, params)
            }

        )

        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY)
    }

    private fun loadLastEngagementInfo() {
        val data = Preferences.get(this, Preferences.LAST_ENGAGEMENT_DATA)
        if (data.isNotEmpty()) {
            lastEngagementInfo = GsonBuilder().create()
                .fromJson(data, LastEngagementInfo::class.java)
        }

        // Pickup address: prefer intent extra, then engagement data, then Preferences
        val intentPickup = intent.getStringExtra("pickup_address") ?: ""
        pickupAddress = intentPickup.takeIf { it.isNotBlank() }
            ?: lastEngagementInfo?.pickupLocationAddress?.takeIf { it.isNotBlank() }
            ?: Preferences.get(this, Preferences.KEY_SOURCE_NAME) ?: ""

        // Drop address: prefer intent extra, then engagement data
        val intentDrop = intent.getStringExtra("drop_address") ?: ""
        val currentDrop = intentDrop.takeIf { it.isNotBlank() }
            ?: lastEngagementInfo?.dropLocationAddress ?: ""
        if (currentDrop.isNotBlank() && destinationQuery.isBlank()) {
            destinationQuery = if (currentDrop.length > 28)
                currentDrop.take(28) + "…" else currentDrop
        }
    }

    private fun handleDestinationQueryChange(query: String) {
        if (query.length > 3) {
            if (query.length % 2 == 0) {
                filterSearchAutocompleteApi(query, "destination")
            }
        }
    }

    // ─────────────────── Listeners ───────────────────

    private fun setupListeners() {
        // Listeners handled through Compose callbacks in onCreate
    }

    // ─────────────────── ViewModel Observers ───────────────────

    private fun observeViewModel() {
        viewModel.updateLocationState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> isSearching = true
                is BaseResult.Success -> {
                    isSearching = false
                    handleUpdateLocationResponse(result.data)
                }
                is BaseResult.Error -> {
                    isSearching = false
                    somethingWentWrongDialog()
                }
            }
        }
    }

    private fun handleUpdateLocationResponse(response: JsonObject) {
        try {
            val jObj = JSONObject(Gson().toJson(response))
            val flag = jObj.getInt("flag")

            when {
                flag == 200 -> {
                    val isConfirm = lastUpdateParams?.get("is_confirm") == "true"
                    if (isConfirm) {
                        val intent = Intent().apply {
                            putExtra("loc", lastUpdateParams?.get("update_location_name"))
                            putExtra("drop_lat", lastUpdateParams?.get("new_location_latitude"))
                            putExtra("drop_long", lastUpdateParams?.get("new_location_longitude"))
                        }
                        setResult(101, intent)
                        finish()
                    } else {
                        val data = jObj.getJSONObject("data")
                        val newFare = data.getString("newFare")
                        val oldFare = data.getString("old_fare")
                        val dropLat = lastUpdateParams?.get("new_location_latitude") ?: ""
                        val dropLong = lastUpdateParams?.get("new_location_longitude") ?: ""
                        val description = lastUpdateParams?.get("update_location_name") ?: ""

                        // Always show the confirmation dialog, as requested
                        fareUpdatedDialog(dropLat, dropLong, description, newFare, oldFare)
                    }
                }
                flag == 408 -> {
                    Toast.makeText(this, jObj.getString("message"), Toast.LENGTH_SHORT).show()
                }
                flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    com.inride.client.core.util.Utils.logoutUser(this, this)
                }
                flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    somethingWentWrongDialog()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            somethingWentWrongDialog()
        }
    }

    // ─────────────────── Update Location API ───────────────────

    private fun updateLocAPI(
        dropLat: String, dropLong: String, description: String,
        isConfirm: Boolean, newFare: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return

        val params = hashMapOf(
            "access_token" to Preferences.get(this, Preferences.ACCESS_TOKEN),
            "latitude" to Preferences.get(this, Preferences.KEY_LATITUDE),
            "longitude" to Preferences.get(this, Preferences.KEY_LONGITUDE),
            "new_location_latitude" to dropLat,
            "new_location_longitude" to dropLong,
            "update_location_name" to description,
            "engagement_id" to (lastEngagementInfo?.engagementId?.toString() ?: "")
        )
        if (isConfirm) {
            params["is_confirm"] = "true"
            params["new_fare"] = newFare
        }
        HomeUtil().putDefaultParams(params)
        lastUpdateParams = params
        Log.i("UpdateLocation-Params", JSONObject(params as Map<*, *>).toString())
        viewModel.updateLocation(params)
    }

    // ─────────────────── Set on Map ───────────────────

    private fun openDropPlacePicker() {
        Utils.hideKeyboard(this)
        val dropLat = lastEngagementInfo?.opDropLatitude ?: 0.0
        val dropLng = lastEngagementInfo?.opDropLongitude ?: 0.0

        val intent = com.inride.client.presentation.placepicker.PlacePickerNew.IntentBuilder()
            .setLatLong(dropLat, dropLng)
            .setTitle("Drop Location")
            .setMapZoom(17f)
            .setMapRawResourceStyle(R.raw.map_style)
            .setMapType(com.inride.client.presentation.placepicker.legacy.MapType.NORMAL)
            .setIsSource(0)
            .setIsEditDestination(true)
            .build(this)

        @Suppress("DEPRECATION")
        startActivityForResult(intent, 106)
    }

    // ─────────────────── Activity Result ───────────────────

    @Deprecated("Use ActivityResultLauncher")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 106 && resultCode == RESULT_OK && data != null) {
            val fullAddress = data.getStringExtra("fullAddress") ?: ""
            val dropLat = data.getDoubleExtra("sourceLatitude", 0.0)
            val dropLng = data.getDoubleExtra("sourceLongitude", 0.0)

            if (fullAddress.isNotEmpty() && dropLat != 0.0 && dropLng != 0.0) {
                val shortName = fullAddress.split(",").firstOrNull() ?: fullAddress
                destinationQuery = if (shortName.length > 28)
                    shortName.take(28) + "…" else shortName
                updateLocAPI(dropLat.toString(), dropLng.toString(), fullAddress, false, "")
            }
        }
    }

    // ─────────────────── Search Item Selection ───────────────────

    private fun onSearchItemSelected(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val shortName = item.fullAddress.split(",").firstOrNull() ?: item.fullAddress
        destinationQuery = shortName
        Utils.hideKeyboard(this)

        if (item.placeId.isNotEmpty()) {
            resolveGooglePlaceAndUpdate(item)
        } else {
            updateLocAPI(
                item.latitude.ifEmpty { "0.0" },
                item.longitude.ifEmpty { "0.0" },
                item.fullAddress,
                false,
                ""
            )
        }
    }

    private fun resolveGooglePlaceAndUpdate(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val googleKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
        ApiClient.googleMapClient.create(ApiInterface::class.java)
            .getGooglePlaceApi(item.placeId, googleKey)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val placeDetails = GsonBuilder().create().fromJson(
                            response.body().toString(),
                            com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse::class.java
                        )
                        if (placeDetails.status == "OK" && placeDetails.result != null) {
                            val lat = placeDetails.result.geometry.location.lat
                            val lng = placeDetails.result.geometry.location.lng
                            Preferences.save(this@ChangeDropLocationActivity, Preferences.KEY_DESTINATION_LAT, lat.toString())
                            Preferences.save(this@ChangeDropLocationActivity, Preferences.KEY_DESTINATION_LONG, lng.toString())
                            Preferences.save(this@ChangeDropLocationActivity, Preferences.KEY_DESTINATION_NAME, item.fullAddress)

                            val pred = Prediction().apply {
                                this.lat = lat
                                this.lng = lng
                                this.description = item.fullAddress
                            }
                            com.inride.client.core.util.Utils.setRecentList(this@ChangeDropLocationActivity, pred)

                            updateLocAPI(lat.toString(), lng.toString(), item.fullAddress, false, "")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Toast.makeText(
                        this@ChangeDropLocationActivity,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    // ─────────────────── Fare Updated Dialog ───────────────────

    private fun fareUpdatedDialog(
        dropLat: String, dropLong: String, description: String,
        newFare: String, oldFare: String
    ) {
        val dialog = Dialog(this).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCancelable(false)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        val composeView = androidx.compose.ui.platform.ComposeView(this).apply {
            setViewCompositionStrategy(androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                com.inride.client.presentation.composables.ChangeLocationDialogContent(
                    pickupAddress = pickupAddress.ifBlank { lastEngagementInfo?.pickupLocationAddress ?: "" },
                    dropAddress = description,
                    oldFare = "${lastEngagementInfo?.currency}$oldFare",
                    newFare = "${lastEngagementInfo?.currency}$newFare",
                    onCancelClick = {
                        dialog.dismiss()
                        finish()
                    },
                    onConfirmClick = {
                        dialog.dismiss()
                        updateLocAPI(dropLat, dropLong, description, true, newFare)
                    }
                )
            }
        }
        dialog.setContentView(composeView)

        // Fix: A plain Dialog doesn't have ViewTreeLifecycleOwner set,
        // which causes ComposeView to crash. Set the activity as the owner.
        dialog.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this@ChangeDropLocationActivity)
            decorView.setViewTreeSavedStateRegistryOwner(this@ChangeDropLocationActivity)
        }

        dialog.show()
        // Match scrim to Compose overlays (50% black)
        dialog.window?.setDimAmount(0.5f)
    }

    // ─────────────────── Search Autocomplete ───────────────────

    private fun filterSearchAutocompleteApi(searchKey: String, sourceType: String) {
        val seqData = Preferences.get(this, Preferences.KEY_SEARCH_SEQUANCE)
        if (seqData.isEmpty()) return

        try {
            val type: Type = object : TypeToken<ArrayList<ReverseApiPriority>>() {}.type
            val priorities = Gson().fromJson<ArrayList<ReverseApiPriority>>(seqData, type)
            if (priorities.isNullOrEmpty()) return

            val mapName = priorities[0].mapName ?: ""
            val baseUrl = priorities[0].info?.url ?: ""

            when {
                mapName.equals("ONPREMISES", true) ->
                    callSearchOpenPremises(0, priorities, baseUrl + searchKey, sourceType)
                mapName.equals("GOOGLE", true) -> {
                    val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                    val lng = Preferences.get(this, Preferences.KEY_LONGITUDE)
                    val lang = Preferences.get(this, Preferences.KEY_LANGUAGE)
                    val key = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                    callGoogleMapAutoComplete(
                        0, priorities,
                        "${baseUrl}input=$searchKey&location=$lat,$lng&radius=100&language=$lang&key=$key",
                        sourceType
                    )
                }
                mapName.equals("SELFSERVER", true) ->
                    callSearchSelfServer(0, priorities, baseUrl + searchKey, sourceType)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callSearchOpenPremises(
        pos: Int, priorities: ArrayList<ReverseApiPriority>, url: String, sourceType: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            ApiClient.client.create(ApiInterface::class.java)
                .searchAutoCompleteOpenPremisesCallback(url)
                .enqueue(object : Callback<JsonArray> {
                    override fun onResponse(call: Call<JsonArray>, response: Response<JsonArray>) {
                        try {
                            val arr = JSONArray(response.body().toString())
                            val items = (0 until arr.length()).map { i ->
                                val obj = arr.getJSONObject(i)
                                ChangeLocationSearchAdapter.SearchResultItem(
                                    name = obj.getString("display_name").split(",").firstOrNull() ?: "",
                                    fullAddress = obj.getString("display_name"),
                                    latitude = obj.getString("lat"),
                                    longitude = obj.getString("lon"),
                                    sourceProvider = "ONPREMISES"
                                )
                            }
                            searchAdapter.updateList(items)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callSearchAfterFail(pos, priorities, url, sourceType)
                        }
                    }

                    override fun onFailure(call: Call<JsonArray>, t: Throwable) {
                        callSearchAfterFail(pos, priorities, url, sourceType)
                    }
                })
        } catch (e: Exception) {
            callSearchAfterFail(pos, priorities, url, sourceType)
        }
    }

    private fun callSearchSelfServer(
        pos: Int, priorities: ArrayList<ReverseApiPriority>, url: String, sourceType: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            ApiClient.client.create(ApiInterface::class.java)
                .searchAutoCompleteCallback(url)
                .enqueue(object : Callback<JsonObject> {
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val arr = mObj.getJSONArray("data")
                            val items = (0 until arr.length()).map { i ->
                                val obj = arr.getJSONObject(i)
                                ChangeLocationSearchAdapter.SearchResultItem(
                                    name = obj.getString("display_name").split(",").firstOrNull() ?: "",
                                    fullAddress = obj.getString("display_name"),
                                    latitude = obj.getString("lat"),
                                    longitude = obj.getString("lon"),
                                    sourceProvider = "SELFSERVER"
                                )
                            }
                            searchAdapter.updateList(items)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callSearchAfterFail(pos, priorities, url, sourceType)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        callSearchAfterFail(pos, priorities, url, sourceType)
                    }
                })
        } catch (e: Exception) {
            callSearchAfterFail(pos, priorities, url, sourceType)
        }
    }

    private fun callGoogleMapAutoComplete(
        pos: Int, priorities: ArrayList<ReverseApiPriority>, url: String, sourceType: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            ApiClient.googleMapClient.create(ApiInterface::class.java)
                .searchAutoCompleteCallback(url)
                .enqueue(object : Callback<JsonObject> {
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        try {
                            val placesResponse = GsonBuilder().create().fromJson(
                                response.body().toString(), PlacesAutocompleteResponse::class.java
                            )
                            val items = placesResponse.predictions?.map { pred ->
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
                            e.printStackTrace()
                            callSearchAfterFail(pos, priorities, url, sourceType)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        callSearchAfterFail(pos, priorities, url, sourceType)
                    }
                })
        } catch (e: Exception) {
            callSearchAfterFail(pos, priorities, url, sourceType)
        }
    }

    private fun callSearchAfterFail(
        pos: Int, priorities: ArrayList<ReverseApiPriority>, url: String, sourceType: String
    ) {
        val next = pos + 1
        if (next >= priorities.size) return
        val mapName = priorities[next].mapName
        when {
            mapName.equals("ONPREMISES", true) -> callSearchOpenPremises(next, priorities, url, sourceType)
            mapName.equals("GOOGLE", true) -> callGoogleMapAutoComplete(next, priorities, url, sourceType)
            mapName.equals("SELFSERVER", true) -> callSearchSelfServer(next, priorities, url, sourceType)
        }
    }

    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, R.anim.slide_down)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        super.onBackPressed()
        Utils.hideKeyboard(this)
    }

    override fun somethingWentWrongDialog() {
        Toast.makeText(this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
    }

    // ─────────────────── Legacy Adapter Callbacks ───────────────────

    fun setSourceTextFromAdapter(address: String, sourceType: String) {
        // Legacy adapter callback - update the source/destination location text
        if (sourceType == "source") {
            pickupAddress = address
        } else {
            destinationQuery = address
        }
    }

    fun estimateFire(lat: String, lng: String, address: String) {
        // Legacy adapter callback - trigger estimate with coordinates
        val dropLat = lat.takeIf { it.isNotEmpty() } ?: "0.0"
        val dropLng = lng.takeIf { it.isNotEmpty() } ?: "0.0"
        updateLocAPI(dropLat, dropLng, address, false, "")
    }
}
