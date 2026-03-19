package com.inride.client.presentation.schedule

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken

import org.json.JSONArray
import org.json.JSONObject

import java.io.IOException
import java.util.HashMap
import java.util.Locale
import java.util.UUID

import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.FetchAddressModel
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.presentation.adapters.GoogleMapAutocompleteAdapter
import com.inride.client.presentation.adapters.SavedPlaceAdapter
import com.inride.client.presentation.adapters.SelfSearchAutocompleteAdapter
import com.inride.client.core.common.Preferences
import com.inride.client.data.remote.response.RecentSearchModel
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.Utils
import com.inride.client.presentation.placepicker.legacy.MapType
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ScheduleSearchPickupPlaceActivity : BaseActivity() {

    private val mContext: Context = this
    private var refreshingAutoComplete = false
    private lateinit var appCompatActivity: AppCompatActivity

    private lateinit var recyclerRecentPlace: RecyclerView
    private lateinit var recyclerSavedPlace: RecyclerView
    private lateinit var recyclerAutoCompleteSearch: RecyclerView
    private lateinit var tvConfirmSavedPlace: TextView
    private lateinit var tvConfirmRecentAddresses: TextView
    private lateinit var textScheduleTimeDate: TextView
    private lateinit var imgBack: RelativeLayout
    private lateinit var editTextSearchDestConfirm: EditText
    private lateinit var editTextSearchConfirm: EditText
    private lateinit var llConfirmCurrentLocation: LinearLayout
    private lateinit var relDestinationConfirm: RelativeLayout
    private lateinit var relSourceConfirm: RelativeLayout
    private lateinit var llConfirmSetOnMapSource: LinearLayout
    private lateinit var llConfirmSearchView: LinearLayout
    private lateinit var imgConfirmLine2: ImageView
    private lateinit var imgConfirmLine: ImageView
    private lateinit var llConfirmRecent: LinearLayout
    private lateinit var imgSetOnMapSourceConfirm: LinearLayout
    private lateinit var imgSetOnMapDestinationConfirm: LinearLayout
    private lateinit var ll_recentAdd: LinearLayout
    private lateinit var ll_saveAdd: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_search_pickup)

        imgSetOnMapSourceConfirm = findViewById(R.id.imgSetOnMapSourceConfirm)
        imgSetOnMapDestinationConfirm = findViewById(R.id.imgSetOnMapDestinationConfirm)
        ll_recentAdd = findViewById(R.id.ll_recentAdd)
        ll_saveAdd = findViewById(R.id.ll_saveAdd)
        tvConfirmSavedPlace = findViewById(R.id.textViewSavedPlaces)
        textScheduleTimeDate = findViewById(R.id.textScheduleTimeDate)
        tvConfirmRecentAddresses = findViewById(R.id.textViewRecentAddresses)
        imgBack = findViewById(R.id.imgBack)
        appCompatActivity = this

        val scheduleTime = intent.getStringExtra("ScheduleTime")
        textScheduleTimeDate.text = scheduleTime

        imgBack.setOnClickListener { finish() }
        imgSetOnMapDestinationConfirm.setOnClickListener { setOnMapDestinationClick() }
        imgSetOnMapSourceConfirm.setOnClickListener { setOnMapSourceClick() }

        relSourceConfirm = findViewById(R.id.relSourceConfirm)
        llConfirmRecent = findViewById(R.id.llConfirmRecent)
        imgConfirmLine = findViewById(R.id.imgConfirmLine)
        imgConfirmLine2 = findViewById(R.id.imgConfirmLine2)
        llConfirmSearchView = findViewById(R.id.llConfirmSearchView)
        llConfirmSetOnMapSource = findViewById(R.id.llConfirmSetOnMapSource)
        relDestinationConfirm = findViewById(R.id.relDestinationConfirm)
        llConfirmCurrentLocation = findViewById(R.id.llConfirmCurrentLocation)
        editTextSearchConfirm = findViewById(R.id.editTextSearchConfirm)
        editTextSearchDestConfirm = findViewById(R.id.editTextSearchDestConfirm)
        editTextSearchDestConfirm.requestFocus()
        Utils.showKeyboard(this, editTextSearchDestConfirm)

        recyclerAutoCompleteSearch = findViewById(R.id.recyclerAutoCompleteSearch)
        recyclerAutoCompleteSearch.layoutManager = LinearLayoutManager(applicationContext)

        recyclerSavedPlace = findViewById(R.id.recyclerSavedPlace)
        recyclerSavedPlace.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        recyclerRecentPlace = findViewById(R.id.recyclerRecentPlace)
        recyclerRecentPlace.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val geocoder = Geocoder(this, Locale.getDefault())
        val latitude = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT).toDouble()
        val longitude = Preferences.get(mContext, Preferences.KEY_SOURCE_LONG).toDouble()
        try {
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            val add = addresses?.get(0)?.getAddressLine(0) ?: ""
            editTextSearchConfirm.setText(add)
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, "$latitude")
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, "$longitude")
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, add)
        } catch (e: IOException) {
            e.printStackTrace()
        }

        ll_recentAdd.setOnClickListener {
            setUpRecentListOnSearch()
            val faceBold = Typeface.createFromAsset(assets, "fonts/poppins_bold.ttf")
            val faceMedium = Typeface.createFromAsset(assets, "fonts/poppins_medium.ttf")
            tvConfirmRecentAddresses.typeface = faceBold
            tvConfirmSavedPlace.typeface = faceMedium
            recyclerSavedPlace.visibility = View.GONE
            recyclerRecentPlace.visibility = View.VISIBLE
            ll_recentAdd.setBackgroundResource(R.drawable.bg_white_corner)
            ll_saveAdd.setBackgroundResource(R.drawable.bg_grey_corner)
            Utils.hideKeyboard(this@ScheduleSearchPickupPlaceActivity)
        }

        ll_saveAdd.setOnClickListener {
            val faceBold = Typeface.createFromAsset(assets, "fonts/poppins_bold.ttf")
            val faceMedium = Typeface.createFromAsset(assets, "fonts/poppins_medium.ttf")
            tvConfirmRecentAddresses.typeface = faceMedium
            tvConfirmSavedPlace.typeface = faceBold
            recyclerSavedPlace.visibility = View.VISIBLE
            recyclerRecentPlace.visibility = View.GONE
            Utils.hideKeyboard(this@ScheduleSearchPickupPlaceActivity)
            ll_recentAdd.setBackgroundResource(R.drawable.bg_grey_corner)
            ll_saveAdd.setBackgroundResource(R.drawable.bg_white_corner)
        }

        editTextSearchDestConfirm.setOnFocusChangeListener { _, _ ->
            relSourceConfirm.background = getDrawable(R.drawable.bg_white_corner)
            relDestinationConfirm.background = getDrawable(R.drawable.bg_menu_item_color_black)
            llConfirmCurrentLocation.visibility = View.GONE
            llConfirmSetOnMapSource.visibility = View.VISIBLE
            imgConfirmLine2.visibility = View.VISIBLE
            imgConfirmLine.visibility = View.GONE
            llConfirmSearchView.visibility = View.GONE
            llConfirmRecent.visibility = View.VISIBLE
        }

        editTextSearchDestConfirm.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable) {
                recyclerAutoCompleteSearch.visibility = View.VISIBLE
                if (s.length > 3) {
                    llConfirmSearchView.visibility = View.VISIBLE
                    llConfirmRecent.visibility = View.GONE
                    if (s.length % 2 == 0) filterSearchAutocompleteApi(s.toString(), "destination")
                } else {
                    llConfirmSearchView.visibility = View.GONE
                    llConfirmRecent.visibility = View.VISIBLE
                }
            }
        })

        editTextSearchConfirm.setOnFocusChangeListener { _, _ ->
            relDestinationConfirm.background = getDrawable(R.drawable.bg_white_corner)
            relSourceConfirm.background = getDrawable(R.drawable.bg_menu_item_color_black)
            llConfirmCurrentLocation.visibility = View.VISIBLE
            llConfirmSetOnMapSource.visibility = View.VISIBLE
            imgConfirmLine.visibility = View.VISIBLE
            imgConfirmLine2.visibility = View.VISIBLE
            llConfirmSearchView.visibility = View.GONE
            llConfirmRecent.visibility = View.VISIBLE
        }

        editTextSearchConfirm.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable) {
                recyclerAutoCompleteSearch.visibility = View.VISIBLE
                if (s.isNotEmpty() && s.length > 3) {
                    llConfirmSearchView.visibility = View.VISIBLE
                    llConfirmRecent.visibility = View.GONE
                    if (s.length % 2 == 0) filterSearchAutocompleteApi(s.toString(), "source")
                } else {
                    llConfirmSearchView.visibility = View.GONE
                    llConfirmRecent.visibility = View.VISIBLE
                }
            }
        })

        setUpRecentListOnSearch()
    }

    private fun getUUID(): String = UUID.randomUUID().toString()

    fun setUpRecentListOnSearch() {
        val gson = GsonBuilder().create()
        val mRecentArray: ArrayList<RecentSearchModel>? = gson.fromJson(
            Preferences.get(mContext, Preferences.KEY_RECENT_SEARCH),
            object : TypeToken<List<RecentSearchModel>>() {}.type
        )
        // adapter setup commented-out in original code, preserved
    }

    override fun onResume() {
        super.onResume()
        callFetchAddress()
    }

    private fun callFetchAddress() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
            }
            HomeUtil().putDefaultParams(params)

            val resultCall = apiInterface.fetchUserAddress(params)
            resultCall.enqueue(object : Callback<FetchAddressModel> {
                override fun onResponse(call: Call<FetchAddressModel>, response: Response<FetchAddressModel>) {
                    try {
                        if (response.body()?.flag == 143) {
                            setupRecentLocationOnHome(response.body()!!.addresses as ArrayList<com.inride.client.domain.models.Address>)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<FetchAddressModel>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setupRecentLocationOnHome(mSavedAddress: ArrayList<com.inride.client.domain.models.Address>) {
        if (mSavedAddress.isEmpty()) {
            val savedPlaceAdapter = SavedPlaceAdapter(mContext)
            replaceRecyclerWithComposeSavedPlace(recyclerSavedPlace, savedPlaceAdapter, emptyList())
        }
    }

    fun setSourceTextFromAdapter(source: String, sourceType: String) {
        if (sourceType == "source") {
            editTextSearchConfirm.setText(source)
            editTextSearchDestConfirm.requestFocus()
        } else {
            editTextSearchDestConfirm.setText(source)
            Utils.hideKeyboard(this@ScheduleSearchPickupPlaceActivity)
        }
    }

    fun setOnMapSourceClick() {
        Utils.hideKeyboard(this@ScheduleSearchPickupPlaceActivity)
        val intent = SchedulePlacePicker.IntentBuilder()
            .setLatLong(
                Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble(),
                Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            )
            .showLatLong(true)
            .setIsSoruce(true)
            .setScheduleTime(textScheduleTimeDate.text.toString())
            .setIsScheduleSoruce(true)
            .setMapType(MapType.NORMAL)
            .build(this@ScheduleSearchPickupPlaceActivity)
        startActivityForResult(intent, 2022)
    }

    fun setOnMapDestinationClick() {
        Utils.hideKeyboard(this@ScheduleSearchPickupPlaceActivity)
        val intent = SchedulePlacePicker.IntentBuilder()
            .setLatLong(
                Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble(),
                Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            )
            .showLatLong(true)
            .setIsSoruce(false)
            .setScheduleTime(textScheduleTimeDate.text.toString())
            .setIsScheduleSoruce(true)
            .setMapType(MapType.NORMAL)
            .build(this@ScheduleSearchPickupPlaceActivity)
        startActivityForResult(intent, 2022)
    }

    fun estimateFire(placeDetailsResponse: PlaceDetailsResponse) {
        if (editTextSearchConfirm.isFocused) {
            if (editTextSearchDestConfirm.text.toString().isNotBlank()) {
                val intent = Intent(this, ScheduleConfirmRequestActivity::class.java)
                intent.putExtra("mScheduleTime", textScheduleTimeDate.text.toString())
                startActivity(intent)
                finish()
            }
        } else if (editTextSearchDestConfirm.isFocused) {
            if (editTextSearchConfirm.text.toString().isNotBlank()) {
                val intent = Intent(this, ScheduleConfirmRequestActivity::class.java)
                intent.putExtra("mScheduleTime", textScheduleTimeDate.text.toString())
                startActivity(intent)
                finish()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        try {
            if (resultCode == RESULT_OK && requestCode == 2022 && data != null) {
                val isSource = data.getStringExtra("isSource")
                val latitude = data.getDoubleExtra("latitude", 0.0)
                val longitude = data.getDoubleExtra("longitude", 0.0)
                val shortAddress = data.getStringExtra("shortAddress") ?: ""

                if (isSource.equals("true", ignoreCase = true)) {
                    editTextSearchConfirm.setText(shortAddress)
                    Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, "$latitude")
                    Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, "$longitude")
                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, shortAddress)
                    if (editTextSearchDestConfirm.text.isNotEmpty()) {
                        startActivity(Intent(this, ScheduleConfirmRequestActivity::class.java).apply {
                            putExtra("mScheduleTime", textScheduleTimeDate.text.toString())
                        })
                        finish()
                    }
                } else {
                    editTextSearchDestConfirm.setText(shortAddress)
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, "$latitude")
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, "$longitude")
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, shortAddress)
                    if (editTextSearchConfirm.text.isNotEmpty()) {
                        startActivity(Intent(this, ScheduleConfirmRequestActivity::class.java).apply {
                            putExtra("mScheduleTime", textScheduleTimeDate.text.toString())
                        })
                        finish()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("MainActivity", e.message ?: "")
        }
    }

    fun logoutUser() {
        try {
            Preferences.clearPreference(mContext)
            runOnUiThread {
                val intent = Intent(mContext, SessionExpiredActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                mContext.startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun filterSearchAutocompleteApi(searchKey: String, sourceType: String) {
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(mContext, Preferences.KEY_SEARCH_SEQUANCE)
        if (geoCodeSequenceData.isBlank()) return

        val modify: ArrayList<ReverseApiPriority> = gson.fromJson(
            geoCodeSequenceData,
            object : TypeToken<ArrayList<ReverseApiPriority>>() {}.type
        )

        if (modify.isEmpty()) return
        val mapName = modify[0].mapName ?: ""
        var urlToCall = modify[0].info?.url ?: ""

        when {
            mapName.equals("ONPREMISES", ignoreCase = true) -> {
                urlToCall += searchKey
                callSearchOpenPremises(0, modify, urlToCall, sourceType)
            }
            mapName.equals("GOOGLE", ignoreCase = true) -> {
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
                val longt = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
                val language = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: ""
                val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY) ?: ""
                urlToCall += "input=$searchKey&location=$lat,$longt&radius=100&language=$language&key=$googleMapKey"
                callGoogleMapAutoComplete(0, modify, urlToCall, sourceType)
            }
            mapName.equals("SELFSERVER", ignoreCase = true) -> {
                urlToCall += searchKey
                callSearchSelfServer(0, modify, urlToCall, sourceType)
            }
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
                        val selfServerSearchList = arrayListOf<SelfServerSearchModel>()
                        for (i in 0 until jsonArray.length()) {
                            val obj = jsonArray.getJSONObject(i)
                            selfServerSearchList.add(SelfServerSearchModel().apply {
                                address_name = obj.getString("display_name")
                                lat = obj.getString("lat")
                                lon = obj.getString("lon")
                            })
                        }
                        val adapter = SelfSearchAutocompleteAdapter(mContext, sourceType)
                        replaceRecyclerWithComposeSelf(recyclerAutoCompleteSearch, adapter, ArrayList(selfServerSearchList.filterIsInstance<SelfServerSearchModel>()))
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                }

                override fun onFailure(call: Call<JsonArray>, t: Throwable) {
                    Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    callSearchAfterFail(position, modify, urlToCall, sourceType)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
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
                        val selfServerSearchList = arrayListOf<SelfServerSearchModel>()
                        val mObj = JSONObject(response.body().toString())
                        val jsonArray = mObj.getJSONArray("data")
                        for (i in 0 until jsonArray.length()) {
                            val obj = jsonArray.getJSONObject(i)
                            selfServerSearchList.add(SelfServerSearchModel().apply {
                                address_name = obj.getString("display_name")
                                lat = obj.getString("lat")
                                lon = obj.getString("lon")
                            })
                        }
                        val adapter = SelfSearchAutocompleteAdapter(mContext, sourceType)
                        replaceRecyclerWithComposeSelf(recyclerAutoCompleteSearch, adapter, ArrayList(selfServerSearchList.filterIsInstance<SelfServerSearchModel>()))
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    callSearchAfterFail(position, modify, urlToCall, sourceType)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            callSearchAfterFail(position, modify, urlToCall, sourceType)
        }
    }

    private fun callSearchAfterFail(linePosition: Int, modify: ArrayList<ReverseApiPriority>, urlToCall: String, sourceType: String) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) return
        val mapName = modify[updatePosition].mapName
        when {
            mapName.equals("ONPREMISES", ignoreCase = true) -> callSearchOpenPremises(updatePosition, modify, urlToCall, sourceType)
            mapName.equals("GOOGLE", ignoreCase = true) -> callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType)
            mapName.equals("SELFSERVER", ignoreCase = true) -> callSearchSelfServer(updatePosition, modify, urlToCall, sourceType)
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
                        val placesAutocompleteResponse = GsonBuilder().create()
                            .fromJson(mObj.toString(), PlacesAutocompleteResponse::class.java)
                        val adapter = GoogleMapAutocompleteAdapter(mContext, sourceType)
                        adapter.setList(ArrayList(placesAutocompleteResponse.predictions?.filterIsInstance<Prediction>() ?: emptyList()))
                        replaceRecyclerWithComposeGoogle(recyclerAutoCompleteSearch, adapter)
                    } catch (e: Exception) {
                        callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                }
            })
        } catch (e: Exception) {
            callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
            e.printStackTrace()
        }
    }

    private fun replaceRecyclerWithComposeSelf(
        recyclerView: RecyclerView,
        adapter: SelfSearchAutocompleteAdapter,
        searchResults: ArrayList<SelfServerSearchModel>
    ) {
        val parent = recyclerView.parent as ViewGroup
        val index = parent.indexOfChild(recyclerView)
        val layoutParams = recyclerView.layoutParams

        parent.removeView(recyclerView)

        val composeView = ComposeView(mContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                adapter.SearchAutocompleteListScreen(searchResults)
            }
        }
        parent.addView(composeView, index, layoutParams)
    }

    private fun replaceRecyclerWithComposeGoogle(
        recyclerView: RecyclerView,
        adapter: GoogleMapAutocompleteAdapter
    ) {
        val parent = recyclerView.parent as ViewGroup
        val index = parent.indexOfChild(recyclerView)
        val layoutParams = recyclerView.layoutParams

        parent.removeView(recyclerView)

        val composeView = ComposeView(mContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                adapter.ComposeAdapter()
            }
        }
        parent.addView(composeView, index, layoutParams)
    }

    private fun replaceRecyclerWithComposeSavedPlace(
        recyclerView: RecyclerView,
        adapter: SavedPlaceAdapter,
        searchResults: List<com.inride.client.domain.models.fetchaddress.SavedAddress>
    ) {
        val parent = recyclerView.parent as ViewGroup
        val index = parent.indexOfChild(recyclerView)
        val layoutParams = recyclerView.layoutParams

        parent.removeView(recyclerView)

        val composeView = ComposeView(mContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                adapter.SavedPlaceListScreen(searchResults)
            }
        }
        parent.addView(composeView, index, layoutParams)
    }
}
