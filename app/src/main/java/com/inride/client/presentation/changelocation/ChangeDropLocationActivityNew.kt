package com.inride.client.presentation.changelocation

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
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
import com.inride.client.databinding.ActivityChangeDropLocationBinding
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.Utils
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import kotlin.jvm.java

/**
 * MVVM + Hilt conversion of ChangeDropLocationActivity.
 * Allows the rider to change their drop-off location during an active ride.
 * Uses ViewModel for updateLocation API; old Retrofit callbacks for search.
 * Old ChangeDropLocationActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class ChangeDropLocationActivityNew : BaseActivity() {

    private lateinit var binding: ActivityChangeDropLocationBinding
    private val viewModel: ChangeLocationViewModel by viewModels()

    private var lastEngagementInfo: LastEngagementInfo? = null
    private var lastUpdateParams: MutableMap<String, String>? = null

    private lateinit var searchAdapter: ChangeLocationSearchAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeDropLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        window.statusBarColor = Color.WHITE

        initViews()
        setupListeners()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        loadLastEngagementInfo()
    }

    // ─────────────────── Initialization ───────────────────

    private fun initViews() {
        binding.apply {
            recyclerAutoCompleteSearch.layoutManager = LinearLayoutManager(applicationContext)
            toolBar.tvToolbarTitle.text = getString(R.string.edit_destination)
            relDestinationConfirm.background = getDrawable(R.drawable.bg_menu_item_color_black)
            editTextSearchDestConfirm.requestFocus()
        }

        searchAdapter = ChangeLocationSearchAdapter(
            onItemClick = { item -> onSearchItemSelected(item) },
            onSaveClick = { item ->
                val intent = Intent(this, com.inride.client.presentation.addplace.AddPlaceActivityNew::class.java).apply {
                    putExtra("latitude", item.latitude)
                    putExtra("longitude", item.longitude)
                    putExtra("fulladdress", item.fullAddress)
                }
                startActivity(intent)
            }
        )
        binding.recyclerAutoCompleteSearch.adapter = searchAdapter

        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY)
    }

    private fun loadLastEngagementInfo() {
        val data = Preferences.get(this, Preferences.LAST_ENGAGEMENT_DATA)
        if (data.isNotEmpty()) {
            lastEngagementInfo = GsonBuilder().create()
                .fromJson(data, LastEngagementInfo::class.java)
            binding.editTextSearchConfirm.text = lastEngagementInfo?.pickupLocationAddress ?: ""
        }
    }

    // ─────────────────── Listeners ───────────────────

    private fun setupListeners() {
        binding.apply {
            toolBar.rrBackView.setOnClickListener {
           Utils.hideKeyboard(this@ChangeDropLocationActivityNew)
                finish()
            }

            editTextSearchConfirm.setOnClickListener {
                if (llNoRegionFound.visibility != View.VISIBLE) {
                    llNoRegionFound.visibility = View.VISIBLE
                    llNoRegionFound.postDelayed({ llNoRegionFound.visibility = View.GONE }, 3000)
                }
            }

            editTextSearchDestConfirm.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    recyclerAutoCompleteSearch.visibility = View.VISIBLE
                    val text = s?.toString() ?: ""
                    if (text.length > 3) {
                        llConfirmSearchView.visibility = View.VISIBLE
                        if (text.length % 2 == 0) {
                            filterSearchAutocompleteApi(text, "destination")
                        }
                    } else {
                        llConfirmSearchView.visibility = View.GONE
                    }
                }
            })

            imgSetOnMapDestinationConfirm.setOnClickListener {
                val intent = Intent(this@ChangeDropLocationActivityNew, PickupDropAddSelectActivityNew::class.java)
                    .apply { putExtra("isPickUp", false) }
                startActivityForResult(intent, 106)
            }
        }
    }

    // ─────────────────── ViewModel Observers ───────────────────

    private fun observeViewModel() {
        viewModel.updateLocationState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> binding.pdLoading.visibility = View.VISIBLE
                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    handleUpdateLocationResponse(result.data)
                }
                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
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

                        if (lastEngagementInfo?.slot_matched != null && lastEngagementInfo?.slot_matched != 0) {
                            updateLocAPI(dropLat, dropLong, description, true, newFare)
                        } else {
                            fareUpdatedDialog(dropLat, dropLong, description, newFare, oldFare)
                        }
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

    // ─────────────────── Activity Result ───────────────────

    @Deprecated("Use ActivityResultLauncher")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 106 && data != null) {
            val newLocation = data.getStringExtra("loc") ?: ""
            val dropLat = data.getStringExtra("drop_lat") ?: "0.0"
            val dropLong = data.getStringExtra("drop_long") ?: "0.0"
            binding.editTextSearchDestConfirm.setText(newLocation)
            updateLocAPI(dropLat, dropLong, newLocation, false, "")
        }
    }

    // ─────────────────── Search Item Selection ───────────────────

    private fun onSearchItemSelected(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val shortName = item.fullAddress.split(",").firstOrNull() ?: item.fullAddress
        binding.editTextSearchDestConfirm.setText(shortName)
        Utils.hideKeyboard(this)

        if (item.placeId.isNotEmpty()) {
            resolveGooglePlaceAndUpdate(item)
        } else {
            updateLocAPI(item.latitude, item.longitude, item.fullAddress, false, "")
        }
    }

    private fun resolveGooglePlaceAndUpdate(item: ChangeLocationSearchAdapter.SearchResultItem) {
        val googleKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
        ApiClient.getGoogleMapClient().create(ApiInterface::class.java)
            .getGooglePlaceApi(item.placeId, googleKey)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val placeDetails = GsonBuilder().create().fromJson(
                            response.body().toString(),
                            com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse::class.java
                        )
                        if (placeDetails.status == "OK" && placeDetails.result != null) {
                            val lat = placeDetails.result.geometry.location.lat.toString()
                            val lng = placeDetails.result.geometry.location.lng.toString()
                            Preferences.save(this@ChangeDropLocationActivityNew, Preferences.KEY_DESTINATION_LAT, lat)
                            Preferences.save(this@ChangeDropLocationActivityNew, Preferences.KEY_DESTINATION_LONG, lng)
                            Preferences.save(this@ChangeDropLocationActivityNew, Preferences.KEY_DESTINATION_NAME, item.fullAddress)

                            val pred = Prediction().apply {
                                this.lat = placeDetails.result.geometry.location.lat
                                this.lng = placeDetails.result.geometry.location.lng
                                this.description = item.fullAddress
                            }
                            com.inride.client.core.util.Utils.setRecentList(this@ChangeDropLocationActivityNew, pred)
                            updateLocAPI(lat, lng, item.fullAddress, false, "")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Toast.makeText(
                        this@ChangeDropLocationActivityNew,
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
                    pickupAddress = lastEngagementInfo?.dropLocationAddress ?: "",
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
        dialog.show()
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
            ApiClient.getClient().create(ApiInterface::class.java)
                .searchAutoCompleteOpenPremises(url)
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
            ApiClient.getClient().create(ApiInterface::class.java)
                .searchAutoComplete(url)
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
            ApiClient.getGoogleMapClient().create(ApiInterface::class.java)
                .searchAutoComplete(url)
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
            binding.editTextSearchConfirm.setText(address)
        } else {
            binding.editTextSearchDestConfirm.setText(address)
        }
    }

    fun estimateFire(lat: String, lng: String, address: String) {
        // Legacy adapter callback - trigger estimate with coordinates
        val dropLat = lat.takeIf { it.isNotEmpty() } ?: "0.0"
        val dropLng = lng.takeIf { it.isNotEmpty() } ?: "0.0"
        updateLocAPI(dropLat, dropLng, address, false, "")
    }
}
