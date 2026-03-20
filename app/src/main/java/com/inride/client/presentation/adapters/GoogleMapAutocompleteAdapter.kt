package com.inride.client.presentation.adapters

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import org.json.JSONObject
import java.util.HashMap
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.hometab.List as HomeList
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.activity.SaveLocationActivityNew
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Compose-based adapter for Google Maps autocomplete search results.
 * Displays search predictions with options to save locations or select as source/destination.
 */
class GoogleMapAutocompleteAdapter(
    private val context: Context,
    private val sourceType: String?
) {
    private val searchResults: MutableState<kotlin.collections.List<Prediction?>> = mutableStateOf(emptyList())

    init {
        if (context !is Activity) {
            throw IllegalStateException("context passed is not of Activity type")
        }
    }

    fun setList(results: ArrayList<Prediction?>) {
        searchResults.value = results
    }

    @Composable
    fun ComposeAdapter() {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            itemsIndexed(searchResults.value) { _, prediction ->
                if (prediction != null) {
                    GoogleSearchItem(prediction = prediction)
                }
            }
        }
    }

    @Composable
    private fun GoogleSearchItem(prediction: Prediction) {
        val description = prediction.description ?: ""
        val displayName = if (description.contains(",")) {
            description.split(",")[0]
        } else {
            description
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .clickable {
                    handleItemClick(prediction, description)
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search Icon",
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = 12.dp),
                tint = InRideColors.GreyIcon
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                PoppinsText(
                    text = displayName,
                    modifier = Modifier.fillMaxWidth(),
                    color = InRideColors.Black,
                    fontSize = 14.sp
                )
                PoppinsText(
                    text = description,
                    modifier = Modifier.fillMaxWidth(),
                    color = InRideColors.GreyIcon,
                    fontSize = 12.sp
                )
            }

            if (sourceType != "savedLocation") {
                Icon(
                    painter = painterResource(id = R.drawable.new_saved_location),
                    contentDescription = "Save Location",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            navigateToAddPlace(prediction, description)
                        },
                    tint = InRideColors.DarkBlue
                )
            }
        }
    }

    private fun handleItemClick(prediction: Prediction, description: String) {
        Log.e("GoogleCLick", "Click")
        when (sourceType) {
            "source" -> {
                Preferences.save(context, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${prediction.lat}")
                Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${prediction.lng}")

                val displayName = if (description.contains(",")) {
                    description.split(",")[0]
                } else {
                    description
                }
                Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, displayName.length)
                (context as HomeActivityNew).setSourceTextFromAdapter(displayName, sourceType ?: "")
            }
            "destination" -> {
                val displayName = if (description.contains(",")) {
                    description.split(",")[0]
                } else {
                    description
                }
                (context as HomeActivityNew).setSourceTextFromAdapter(displayName, sourceType ?: "")
            }
        }

        if (searchResults.value.isNotEmpty()) {
            callGoogleMapAutoCompleteApi(prediction.placeId ?: "", prediction)
        }
    }

    private fun navigateToAddPlace(prediction: Prediction, description: String) {
        val intent = Intent(context, AddPlaceActivityNew::class.java).apply {
            putExtra("latitude", prediction.lat)
            putExtra("longitude", prediction.lng)
            putExtra("fulladdress", description)
            putExtra("googlePlaceId", prediction.placeId)
        }
        context.startActivity(intent)
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun callGoogleMapAutoCompleteApi(placeApi: String, prediction: Prediction) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val googleMapKey = Preferences.get(context, Preferences.KEY_GOOGLE_MAP_KEY)
            val apiInterface = ApiClient.googleMapClient.create(ApiInterface::class.java)
            val resultCall = apiInterface.getGooglePlaceApi(placeApi, googleMapKey)

            resultCall.enqueue(object : Callback<JsonObject> {
                @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val mObj = JSONObject(response.body().toString())
                        val placeDetailsResponse = GsonBuilder().create()
                            .fromJson(mObj.toString(), PlaceDetailsResponse::class.java)

                        if (placeDetailsResponse.status == "OK" && placeDetailsResponse.result != null) {
                            val location = placeDetailsResponse.result.geometry.location
                            prediction.lat = location.lat
                            prediction.lng = location.lng
                            Utils.setRecentList(context, prediction)

                            when (sourceType) {
                                "savedLocation" -> {
                                    val i = Intent(context, AddPlaceActivityNew::class.java).apply {
                                        putExtra("isSavedLocation", true)
                                        putExtra("latitude", location.lat)
                                        putExtra("longitude", location.lng)
                                        putExtra("fulladdress", prediction.description)
                                        putExtra("address_id", (context as SaveLocationActivityNew).addressID)
                                        putExtra("address_type", (context as SaveLocationActivityNew).addressType)
                                    }
                                    @Suppress("DEPRECATION")
                                    (context as SaveLocationActivityNew).startActivityForResult(i, 102)
                                }
                                "source" -> {
                                    Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${location.lat}")
                                    Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${location.lng}")
                                    Preferences.save(context, Preferences.KEY_SOURCE_NAME, prediction.description ?: "")
                                }
                                else -> {
                                    Log.e("sourceTypeShubham--", sourceType ?: "")
                                    Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "${location.lat}")
                                    Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "${location.lng}")
                                    Preferences.save(context, Preferences.KEY_DESTINATION_NAME, prediction.description ?: "")
                                    (context as HomeActivityNew).openFindADriverScreen("GOOGLEMAPADAPTER")

                                    val params = HashMap<String, String>().apply {
                                        this["instructions"] = prediction.description ?: ""
                                        this["address"] = prediction.description ?: ""
                                        this["latitude"] = "${location.lat}"
                                        this["longitude"] = "${location.lng}"
                                        this["type"] = "RECENT"
                                        this["access_token"] = Preferences.get(context, Preferences.ACCESS_TOKEN) ?: ""
                                        this["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                                        this["google_place_id"] = placeApi
                                    }

                                    HomeUtil().putDefaultParams(params)
                                    @Suppress("UNCHECKED_CAST")
                                    Log.i("callAddAddress-Prams", "" + JSONObject(params as Map<Any?, Any?>))
                                    callAddAddress(params)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Toast.makeText(context, context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callAddAddress(params: HashMap<String, String>) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val resultCall = apiInterface.addSavedLocation(params)

            @Suppress("UNCHECKED_CAST")
            Log.e("SaveAddressApi", "" + JSONObject(params as Map<Any?, Any?>))
            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        if (response.code() == 200) {
                            val mList = HomeList().apply {
                                isFavorite = false
                                latitude = params["latitude"]?.toDouble() ?: 0.0
                                longitude = params["longitude"]?.toDouble() ?: 0.0
                                addressName = params["address"]
                                addressDes = params["instructions"]
                            }
                            Utils.setSavedAddressOnLocalHomeTab(context, mList, "Recent")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(context, context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
