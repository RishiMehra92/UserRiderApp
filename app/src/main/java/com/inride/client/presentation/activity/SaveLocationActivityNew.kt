package com.inride.client.presentation.activity

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.core.util.LocaleHelper
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.activity.TopBar
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.common.Preferences
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of AddSavedPlaceActivity (SaveLocationActivity)
 */
@AndroidEntryPoint
class SaveLocationActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(SaveLocationUiState())
    private var mReceiver: BroadcastReceiver? = null

    var addressID: Int = 0
    var addressType: String = ""
    private var predictions = mutableListOf<Prediction>()

    companion object {
        private const val TAG = "SaveLocationNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        // Read intent extras
        val address = intent.getStringExtra("address") ?: ""
        addressID = intent.getIntExtra("address_id", 0)
        addressType = intent.getStringExtra("address_type") ?: ""

        uiState = uiState.copy(
            address = address,
            showClearButton = address.isNotEmpty()
        )

        setContent {
            InRideTheme {
                SaveLocationScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onAddressChange = { handleAddressChange(it) },
                    onClearClick = { clearAddress() },
                    onPredictionSelect = { prediction -> selectPrediction(prediction) },
                    onMapClick = { openMapPicker() }
                )
            }
        }

        // Request focus and show keyboard
        Handler(Looper.getMainLooper()).postDelayed({
            Utils.showKeyboard(this, null)
        }, 500)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    private fun handleAddressChange(text: String) {
        uiState = uiState.copy(
            address = text,
            showClearButton = text.isNotEmpty()
        )

        if (text.length > 3 && text.length % 2 == 0) {
            filterSearchAutocompleteApi(text, "savedLocation")
        }
    }

    private fun clearAddress() {
        uiState = uiState.copy(
            address = "",
            showClearButton = false,
            predictions = emptyList()
        )
    }

    private fun selectPrediction(prediction: Prediction) {
        uiState = uiState.copy(
            address = prediction.description ?: "",
            showClearButton = true,
            predictions = emptyList()
        )
    }

    private fun openMapPicker() {
        Toast.makeText(this, "Map picker not implemented", Toast.LENGTH_SHORT).show()
    }

    private fun filterSearchAutocompleteApi(searchKey: String, sourceType: String) {
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(this, Preferences.KEY_SEARCH_SEQUANCE)

        if (geoCodeSequenceData.isNullOrEmpty()) return

        try {
            val reversePriorityListType: Type =
                object : TypeToken<ArrayList<ReverseApiPriority>>() {}.type
            val modify = gson.fromJson(
                geoCodeSequenceData,
                reversePriorityListType
            ) as ArrayList<ReverseApiPriority>

            if (modify.isNotEmpty()) {
                val mapName = modify[0].mapName
                val urlToCall = modify[0].info?.url

                when {
                    mapName.equals("ONPREMISES", ignoreCase = true) -> {
                        callSearchOpenPremises(0, modify, urlToCall + searchKey, sourceType)
                    }
                    mapName.equals("GOOGLE", ignoreCase = true) -> {
                        val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                        val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                        val language = Preferences.get(this, Preferences.KEY_LANGUAGE)
                        val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                        val location = "$lat,$longt"
                        val url =
                            "$urlToCall" + "input=$searchKey&location=$location&radius=100&language=$language&key=$googleMapKey"
                        callGoogleMapAutoComplete(0, modify, url, sourceType)
                    }
                    mapName.equals("SELFSERVER", ignoreCase = true) -> {
                        callSearchSelfServer(0, modify, urlToCall + searchKey, sourceType)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callSearchOpenPremises(
        position: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String,
        sourceType: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            apiInterface.searchAutoCompleteOpenPremises(urlToCall)
                .enqueue(object : Callback<JsonArray> {
                    override fun onResponse(_call: Call<JsonArray>, response: Response<JsonArray>) {
                        try {
                            val jsonArray = JSONArray(response.body().toString())
                            val selfServerSearchList = ArrayList<SelfServerSearchModel>()

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val model = SelfServerSearchModel()
                                model.address_name =
                                    jsonObject.getString("display_name")
                                model.lat = jsonObject.getString("lat")
                                model.lon = jsonObject.getString("lon")
                                selfServerSearchList.add(model)
                            }

                            updatePredictions(selfServerSearchList)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callSearchAfterFail(position, modify, urlToCall, sourceType)
                        }
                    }

                    override fun onFailure(_call: Call<JsonArray>, _t: Throwable) {
                        Toast.makeText(
                            this@SaveLocationActivityNew,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                })
        } catch (e: Exception) {
            e.printStackTrace()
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

        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            apiInterface.searchAutoComplete(urlToCall)
                .enqueue(object : Callback<JsonObject> {
                    override fun onResponse(_call: Call<JsonObject>, response: Response<JsonObject>) {
                        try {
                            val selfServerSearchList = ArrayList<SelfServerSearchModel>()
                            val mObj = JSONObject(response.body().toString())
                            val jsonArray = mObj.getJSONArray("data")

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val model = SelfServerSearchModel()
                                model.address_name =
                                    jsonObject.getString("display_name")
                                model.lat = jsonObject.getString("lat")
                                model.lon = jsonObject.getString("lon")
                                selfServerSearchList.add(model)
                            }

                            updatePredictions(selfServerSearchList)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callSearchAfterFail(position, modify, urlToCall, sourceType)
                        }
                    }

                    override fun onFailure(_call: Call<JsonObject>, _t: Throwable) {
                        Toast.makeText(
                            this@SaveLocationActivityNew,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                })
        } catch (e: Exception) {
            e.printStackTrace()
            callSearchAfterFail(position, modify, urlToCall, sourceType)
        }
    }

    private fun callGoogleMapAutoComplete(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority>,
        urlToCall: String,
        sourceType: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.googleMapClient.create(ApiInterface::class.java)
            apiInterface.searchAutoComplete(urlToCall)
                .enqueue(object : Callback<JsonObject> {
                    override fun onResponse(_call: Call<JsonObject>, response: Response<JsonObject>) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val placesAutocompleteResponse: PlacesAutocompleteResponse =
                                GsonBuilder().create().fromJson(
                                    mObj.toString(),
                                    PlacesAutocompleteResponse::class.java
                                )
                            updatePredictions(placesAutocompleteResponse.predictions.orEmpty())
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                        }
                    }

                    override fun onFailure(_call: Call<JsonObject>, _t: Throwable) {
                        callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                    }
                })
        } catch (e: Exception) {
            e.printStackTrace()
            callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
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

    private fun updatePredictions(items: List<Any>) {
        val predictionsList = mutableListOf<Prediction>()
        items.forEach { item ->
            when (item) {
                is Prediction -> predictionsList.add(item)
                is SelfServerSearchModel -> {
                    val pred = Prediction()
                    pred.description = item.address_name
                    predictionsList.add(pred)
                }
            }
        }
        uiState = uiState.copy(predictions = predictionsList)
    }

    private fun performBackPressed() {
        Utils.hideKeyboard(this)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        performBackPressed()
    }

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}

// ─────────────────────────────────────────────────────────────
// UI STATE & COMPOSABLES
// ─────────────────────────────────────────────────────────────

data class SaveLocationUiState(
    val address: String = "",
    val showClearButton: Boolean = false,
    val predictions: List<Prediction> = emptyList()
)

@Composable
fun SaveLocationScreen(
    uiState: SaveLocationUiState,
    onBackClick: () -> Unit,
    onAddressChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onPredictionSelect: (Prediction) -> Unit,
    onMapClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
    ) {
        // TopBar
        TopBar(
            title = "Add Location",
            onBackClick = onBackClick
        )

        // Address Input Field
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            // Search Input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .border(1.5.dp, InRideColors.GreyLight, RoundedCornerShape(8.dp))
                    .background(InRideColors.White, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_destination_front),
                    contentDescription = "Search Icon",
                    modifier = Modifier.padding(end = 8.dp),
                    tint = InRideColors.Black
                )

                OutlinedTextField(
                    value = uiState.address,
                    onValueChange = onAddressChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    placeholder = {
                        PoppinsText(
                            text = "Search places...",
                            fontSize = 14.sp,
                            color = InRideColors.GreyText
                        )
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = InRideColors.Black
                    )
                )

                if (uiState.showClearButton) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_cross_internal),
                        contentDescription = "Clear",
                        modifier = Modifier
                            .clickable { onClearClick() }
                            .padding(8.dp),
                        tint = InRideColors.Black
                    )
                }

                Icon(
                    painter = painterResource(id = R.drawable.ic_destination_front),
                    contentDescription = "Map",
                    modifier = Modifier
                        .clickable { onMapClick() }
                        .padding(8.dp),
                    tint = InRideColors.Black
                )
            }

            // Predictions List
            if (uiState.predictions.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    items(uiState.predictions) { prediction ->
                        PredictionItem(
                            prediction = prediction,
                            onSelect = { onPredictionSelect(prediction) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PredictionItem(
    prediction: Prediction,
    onSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .padding(12.dp)
            .background(InRideColors.GreyLight2, RoundedCornerShape(4.dp))
            .padding(12.dp)
    ) {
        PoppinsText(
            text = prediction.description ?: "",
            fontSize = 14.sp,
            color = InRideColors.Black,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
