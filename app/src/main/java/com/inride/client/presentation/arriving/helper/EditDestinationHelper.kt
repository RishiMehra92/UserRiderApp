package com.inride.client.presentation.arriving.helper

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.ViewGroup
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.inride.client.core.util.CurrencyUtils.formatCurrencyAmount
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.MyApplication
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
import com.inride.client.presentation.arriving.ui.EditDestinationSheetContent
import com.inride.client.presentation.changelocation.ChangeLocationSearchAdapter
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.home.ui.SmartStoryIconComponent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type


class EditDestinationHelper(
    private val activity: Activity,
    private val onDestinationUpdated: (loc: String, lat: String, lng: String, newFare: String) -> Unit
) {
    // ─── Compose state ───────────────────────────────────────────
    var sheetState by mutableStateOf(EditDestinationSheetState())
        private set

    private var overlay: ComposeView? = null
    private var lastEngagementInfo: LastEngagementInfo? = null
    private var lastUpdateParams: MutableMap<String, String>? = null
    private var currentEngagementId: String = ""
    // Reference to the floating story icon in activity layout
    var storyIconView: android.view.View? = null

    lateinit var searchAdapter: ChangeLocationSearchAdapter

    // ─── Public API ──────────────────────────────────────────────

    fun show(pickupAddress: String, dropAddress: String, engagementId: String, dropLat: Double = 0.0, dropLng: Double = 0.0) {
        currentEngagementId = engagementId
        loadEngagementInfo()

        val shortDrop = if (dropAddress.length > 28) dropAddress.take(28) + "…" else dropAddress

        sheetState = EditDestinationSheetState(
            isVisible = true,
            pickupAddress = pickupAddress,
            destinationQuery = shortDrop,
            currentDropLat = dropLat,
            currentDropLng = dropLng
        )
        ensureOverlay()
        
        val density = activity.resources.displayMetrics.density
        storyIconView?.animate()?.translationY(45f * density)?.setDuration(300)?.start()
        
        showKeyboard()
    }

    fun dismiss() {
        hideKeyboard()
        
        val density = activity.resources.displayMetrics.density
        storyIconView?.animate()?.translationY(0f)?.setDuration(300)?.start()
        
        sheetState = EditDestinationSheetState(isVisible = false)
    }

    // ─── Overlay Setup ───────────────────────────────────────────

    private fun ensureOverlay() {
        if (overlay != null) return

        searchAdapter = ChangeLocationSearchAdapter(
            showSaveButton = false,
            onItemClick = { item -> onSearchItemSelected(item) },
            onSaveClick = { item ->
                val params = HashMap<String, String>().apply {
                    put("google_place_id", item.placeId.ifEmpty { "google_place_id" })
                    put("address", item.name)
                    put("instructions", item.fullAddress)
                    put("latitude", item.latitude.ifEmpty { "0.0" })
                    put("longitude", item.longitude.ifEmpty { "0.0" })
                    put("type", "SAVED")
                    put("access_token", Preferences.get(activity, Preferences.ACCESS_TOKEN) ?: "")
                    HomeUtil().putDefaultParams(this)
                }
                com.inride.client.core.util.Utils.saveAddress(activity, params)
            }
        )

        overlay = ComposeView(activity).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            if (activity is androidx.lifecycle.LifecycleOwner) {
                setViewTreeLifecycleOwner(activity as androidx.lifecycle.LifecycleOwner)
            }
            if (activity is androidx.savedstate.SavedStateRegistryOwner) {
                setViewTreeSavedStateRegistryOwner(activity as androidx.savedstate.SavedStateRegistryOwner)
            }
        }

        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        root?.addView(overlay!!)

        overlay!!.setContent {
            InRideTheme {
                EditDestinationSheetContent(
                    state = sheetState,
                    searchAdapter = searchAdapter,
                    onDestinationChange = { query ->
                        sheetState = sheetState.copy(destinationQuery = query.trimEnd())
                        handleQueryChange(query)
                    },
                    onSetOnMapClick = { openDropPlacePicker() },
                    onDismiss = { dismiss() }
                )
            }
        }
    }

    // ─── Search Logic ─────────────────────────────────────────────

    private fun handleQueryChange(query: String) {
        sheetState = sheetState.copy(searchResults = emptyList())
        if (query.length > 3 && query.length % 2 == 0) {
            filterSearchAutocompleteApi(query)
        }
    }

    private fun filterSearchAutocompleteApi(searchKey: String) {
        val seqData = Preferences.get(activity, Preferences.KEY_SEARCH_SEQUANCE)
        if (seqData.isEmpty()) return

        try {
            val type: Type = object : TypeToken<ArrayList<ReverseApiPriority>>() {}.type
            val priorities = Gson().fromJson<ArrayList<ReverseApiPriority>>(seqData, type)
            if (priorities.isNullOrEmpty()) return

            val mapName = priorities[0].mapName ?: ""
            val baseUrl = priorities[0].info?.url ?: ""

            sheetState = sheetState.copy(isSearching = true)

            when {
                mapName.equals("ONPREMISES", true) ->
                    callSearchOpenPremises(0, priorities, baseUrl + searchKey)
                mapName.equals("GOOGLE", true) -> {
                    val lat = Preferences.get(activity, Preferences.KEY_LATITUDE)
                    val lng = Preferences.get(activity, Preferences.KEY_LONGITUDE)
                    val lang = Preferences.get(activity, Preferences.KEY_LANGUAGE)
                    val key = Preferences.get(activity, Preferences.KEY_GOOGLE_MAP_KEY)
                    callGoogleMapAutoComplete(
                        0, priorities,
                        "${baseUrl}input=$searchKey&location=$lat,$lng&radius=100&language=$lang&key=$key"
                    )
                }
                mapName.equals("SELFSERVER", true) ->
                    callSearchSelfServer(0, priorities, baseUrl + searchKey)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callSearchOpenPremises(pos: Int, priorities: ArrayList<ReverseApiPriority>, url: String) {
        if (!MyApplication.getInstance().isOnline()) return
        ApiClient.client.create(ApiInterface::class.java)
            .searchAutoCompleteOpenPremisesCallback(url)
            .enqueue(object : Callback<JsonArray> {
                override fun onResponse(call: Call<JsonArray>, response: Response<JsonArray>) {
                    try {
                        val arr = org.json.JSONArray(response.body().toString())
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
                        activity.runOnUiThread {
                            sheetState = sheetState.copy(isSearching = false, searchResults = items)
                            searchAdapter.updateList(items)
                        }
                    } catch (e: Exception) {
                        callSearchAfterFail(pos, priorities, url)
                    }
                }
                override fun onFailure(call: Call<JsonArray>, t: Throwable) {
                    callSearchAfterFail(pos, priorities, url)
                }
            })
    }

    private fun callSearchSelfServer(pos: Int, priorities: ArrayList<ReverseApiPriority>, url: String) {
        if (!MyApplication.getInstance().isOnline()) return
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
                        activity.runOnUiThread {
                            sheetState = sheetState.copy(isSearching = false, searchResults = items)
                            searchAdapter.updateList(items)
                        }
                    } catch (e: Exception) {
                        callSearchAfterFail(pos, priorities, url)
                    }
                }
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    callSearchAfterFail(pos, priorities, url)
                }
            })
    }

    private fun callGoogleMapAutoComplete(pos: Int, priorities: ArrayList<ReverseApiPriority>, url: String) {
        if (!MyApplication.getInstance().isOnline()) return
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
                        } ?: emptyList()
                        activity.runOnUiThread {
                            sheetState = sheetState.copy(isSearching = false, searchResults = items)
                            searchAdapter.updateList(items)
                        }
                    } catch (e: Exception) {
                        callSearchAfterFail(pos, priorities, url)
                    }
                }
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    callSearchAfterFail(pos, priorities, url)
                }
            })
    }

    private fun callSearchAfterFail(pos: Int, priorities: ArrayList<ReverseApiPriority>, url: String) {
        val next = pos + 1
        if (next >= priorities.size) {
            activity.runOnUiThread { sheetState = sheetState.copy(isSearching = false) }
            return
        }
        when {
            priorities[next].mapName.equals("ONPREMISES", true) -> callSearchOpenPremises(next, priorities, url)
            priorities[next].mapName.equals("GOOGLE", true) -> callGoogleMapAutoComplete(next, priorities, url)
            priorities[next].mapName.equals("SELFSERVER", true) -> callSearchSelfServer(next, priorities, url)
        }
    }

    // ─── Search Item Selection ────────────────────────────────────

    private fun onSearchItemSelected(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val shortName = item.fullAddress.split(",").firstOrNull() ?: item.fullAddress
        sheetState = sheetState.copy(destinationQuery = shortName)
        hideKeyboard()

        if (item.placeId.isNotEmpty()) {
            resolveGooglePlaceAndUpdate(item)
        } else {
            updateLocAPI(
                item.latitude.ifEmpty { "0.0" },
                item.longitude.ifEmpty { "0.0" },
                item.fullAddress,
                isConfirm = false,
                newFare = ""
            )
        }
    }

    private fun resolveGooglePlaceAndUpdate(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val googleKey = Preferences.get(activity, Preferences.KEY_GOOGLE_MAP_KEY)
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
                            Preferences.save(activity, Preferences.KEY_DESTINATION_LAT, lat.toString())
                            Preferences.save(activity, Preferences.KEY_DESTINATION_LONG, lng.toString())
                            Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, item.fullAddress)
                            val pred = Prediction().apply {
                                this.lat = lat; this.lng = lng; this.description = item.fullAddress
                            }
                            com.inride.client.core.util.Utils.setRecentList(activity, pred)
                            updateLocAPI(lat.toString(), lng.toString(), item.fullAddress, false, "")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Toast.makeText(
                        activity,
                        activity.getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    // ─── Update Location API ──────────────────────────────────────
    // Uses ApiInterface (Callback-based) with the same endpoint as ChangeDropLocationActivity's
    // ChangeLocationViewModel → ChangeLocationRepository → ApiInterface.updateLocation()

    fun updateLocAPI(dropLat: String, dropLong: String, description: String, isConfirm: Boolean, newFare: String) {
        if (!MyApplication.getInstance().isOnline()) return

        sheetState = sheetState.copy(isLoading = true, errorMessage = "")

        val params = hashMapOf(
            "access_token" to (Preferences.get(activity, Preferences.ACCESS_TOKEN) ?: ""),
            "latitude" to Preferences.get(activity, Preferences.KEY_LATITUDE),
            "longitude" to Preferences.get(activity, Preferences.KEY_LONGITUDE),
            "new_location_latitude" to dropLat,
            "new_location_longitude" to dropLong,
            "update_location_name" to description,
            "engagement_id" to (lastEngagementInfo?.engagementId?.toString() ?: currentEngagementId),
            "update_location_type" to "DESTINATION"
        )
        if (isConfirm) {
            params["is_confirm"] = "true"
            params["new_fare"] = newFare
        }
        HomeUtil().putDefaultParams(params)
        lastUpdateParams = params
        Log.i("EditDestination-Params", JSONObject(params as Map<*, *>).toString())

        // Use ApiInterface (the legacy callback client — same base URL as ApiInterface)
        ApiClient.client.create(ApiInterface::class.java)
            .UpdateLocationAPI(params)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    activity.runOnUiThread {
                        sheetState = sheetState.copy(isLoading = false)
                        handleUpdateLocationResponse(response.body(), dropLat, dropLong, description, newFare)
                    }
                }
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    activity.runOnUiThread {
                        sheetState = sheetState.copy(
                            isLoading = false,
                            errorMessage = activity.getString(R.string.something_went_wrong)
                        )
                    }
                }
            })
    }

    private fun handleUpdateLocationResponse(
        body: JsonObject?, dropLat: String, dropLong: String, description: String, newFare: String
    ) {
        try {
            val jObj = JSONObject(Gson().toJson(body))
            val flag = jObj.getInt("flag")

            when {
                flag == 200 -> {
                    val isConfirm = lastUpdateParams?.get("is_confirm") == "true"
                    if (isConfirm) {
                        val loc = lastUpdateParams?.get("update_location_name") ?: ""
                        val lat = lastUpdateParams?.get("new_location_latitude") ?: ""
                        val lng = lastUpdateParams?.get("new_location_longitude") ?: ""
                        
                        val newFareFromApi = try {
                            jObj.optJSONObject("data")?.optString("newFare")?.takeIf { it.isNotBlank() && it != "null" }
                        } catch (e: Exception) { null }
                        val newFareParam = lastUpdateParams?.get("new_fare")?.takeIf { it.isNotBlank() && it != "null" }
                        val newFareToApply = newFareFromApi ?: newFareParam ?: ""
                        
                        android.util.Log.d("UPDATE_DESTINATION_API_SUCCESS", "responseFare=$newFareToApply, responseDestination=$loc")
                        
                        dismiss()
                        onDestinationUpdated(loc, lat, lng, newFareToApply)
                    } else {
                        val data = jObj.getJSONObject("data")
                        val resolvedNewFare = data.getString("newFare")
                        val oldFare = data.getString("old_fare")
                        showFareConfirmationDialog(dropLat, dropLong, description, resolvedNewFare, oldFare)
                    }
                }
                flag == 408 -> {
                    Toast.makeText(activity, jObj.getString("message"), Toast.LENGTH_SHORT).show()
                }
                flag == 152 -> {
                    val msg = jObj.optString("message", "Distance is too long!")
                    com.inride.client.presentation.dialog.DialogPopup.alertPopup(activity, "Oops!", msg)
                }
                flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    dismiss()
                    com.inride.client.core.util.Utils.logoutUser(activity, activity)
                }
                else -> {
                    sheetState = sheetState.copy(
                        errorMessage = activity.getString(R.string.something_went_wrong)
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            sheetState = sheetState.copy(errorMessage = activity.getString(R.string.something_went_wrong))
        }
    }

    // ─── Fare Confirmation — Dialog (same as ChangeDropLocationActivity) ──────

    private fun showFareConfirmationDialog(
        dropLat: String, dropLong: String, description: String, newFare: String, oldFare: String
    ) {
        val pickupAddr = lastEngagementInfo?.pickupLocationAddress ?: sheetState.pickupAddress
        val currency = lastEngagementInfo?.currency ?: ""

        val dialog = Dialog(activity).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCancelable(false)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }

        val composeView = ComposeView(activity).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                com.inride.client.presentation.composables.ChangeLocationDialogContent(
                    pickupAddress = pickupAddr,
                    dropAddress = description,
                    oldFare = formatCurrencyAmount(context, oldFare, currency),
                    newFare = formatCurrencyAmount(context, newFare, currency),
                    onCancelClick = {
                        dialog.dismiss()
                        dismiss()
                    },
                    onConfirmClick = {
                        dialog.dismiss()
                        updateLocAPI(dropLat, dropLong, description, true, newFare)
                    }
                )
            }
        }
        dialog.setContentView(composeView)

        // Set lifecycle owner so ComposeView works inside Dialog
        dialog.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(activity as? androidx.lifecycle.LifecycleOwner)
            decorView.setViewTreeSavedStateRegistryOwner(activity as? androidx.savedstate.SavedStateRegistryOwner)
        }

        dialog.show()
        dialog.window?.setDimAmount(0.5f)
    }

    // ─── Place Picker ─────────────────────────────────────────────

    private fun openDropPlacePicker() {
        hideKeyboard()
        val dropLat = if (sheetState.currentDropLat != 0.0) sheetState.currentDropLat else lastEngagementInfo?.opDropLatitude ?: 0.0
        val dropLng = if (sheetState.currentDropLng != 0.0) sheetState.currentDropLng else lastEngagementInfo?.opDropLongitude ?: 0.0

        val intent = com.inride.client.presentation.placepicker.PlacePickerNew.IntentBuilder()
            .setLatLong(dropLat, dropLng)
            .setTitle(activity.getString(R.string.drop_location))
            .setMapZoom(17f)
            .setMapRawResourceStyle(R.raw.map_style)
            .setMapType(com.inride.client.presentation.placepicker.legacy.MapType.NORMAL)
            .setIsSource(0)
            .build(activity)

        @Suppress("DEPRECATION")
        activity.startActivityForResult(intent, PLACE_PICKER_REQUEST_CODE)
    }

    fun handlePlacePickerResult(fullAddress: String, dropLat: Double, dropLng: Double) {
        if (fullAddress.isNotEmpty() && dropLat != 0.0 && dropLng != 0.0) {
            val shortName = fullAddress.split(",").firstOrNull() ?: fullAddress
            sheetState = sheetState.copy(
                destinationQuery = if (shortName.length > 28) shortName.take(28) + "…" else shortName
            )
            updateLocAPI(dropLat.toString(), dropLng.toString(), fullAddress, false, "")
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private fun loadEngagementInfo() {
        val data = Preferences.get(activity, Preferences.LAST_ENGAGEMENT_DATA)
        if (data.isNotEmpty()) {
            lastEngagementInfo = GsonBuilder().create().fromJson(data, LastEngagementInfo::class.java)
        }
    }

    private fun showKeyboard() {
        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY)
    }

    private fun hideKeyboard() {
        com.inride.client.core.util.Utils.hideKeyboard(activity)
    }

    companion object {
        const val PLACE_PICKER_REQUEST_CODE = 106
    }
}

// ─── State ───────────────────────────────────────────────────────

data class EditDestinationSheetState(
    val isVisible: Boolean = false,
    val pickupAddress: String = "",
    val destinationQuery: String = "",
    val isSearching: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val searchResults: List<ChangeLocationSearchAdapter.SearchResultItem> = emptyList(),
    val currentDropLat: Double = 0.0,
    val currentDropLng: Double = 0.0
)
