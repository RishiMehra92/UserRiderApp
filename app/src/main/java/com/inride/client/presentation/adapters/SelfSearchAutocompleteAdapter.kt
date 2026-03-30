package com.inride.client.presentation.adapters

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.gson.JsonObject
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.domain.models.hometab.List as HomeList
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.presentation.activity.SaveLocationActivityNew
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SelfSearchAutocompleteAdapter(
    private val context: Context,
    private val sourceType: String?
) {
    init {
        if (context !is ComponentActivity) {
            throw IllegalStateException("context passed is not of Activity type")
        }
    }

    @Composable
    fun SearchAutocompleteListScreen(
        searchResults: List<SelfServerSearchModel?>
    ) {
        val items = remember { mutableStateOf(searchResults) }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            itemsIndexed(items.value) { _index, item ->
                item?.let {
                    SearchAutocompleteItem(
                        item = it,
                        onItemClick = {
                            handleItemClick(it)
                        },
                        onSaveClick = {
                            handleSaveClick(it)
                        },
                        showSaveButton = sourceType != "savedLocation"
                    )
                }
            }
        }
    }

    @Composable
    private fun SearchAutocompleteItem(
        item: SelfServerSearchModel,
        onItemClick: () -> Unit,
        onSaveClick: () -> Unit,
        showSaveButton: Boolean
    ) {
        val addressName = item.address_name

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .background(InRideColors.GreyLight)
                .clickable { onItemClick() }
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = if (showSaveButton) 48.dp else 0.dp)
            ) {
                val displayName = if (addressName.contains(",")) {
                    addressName.split(",")[0]
                } else {
                    addressName
                }

                PoppinsText(
                    text = displayName,
                    color = InRideColors.Black,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                PoppinsText(
                    text = addressName,
                    color = InRideColors.GreyText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            if (showSaveButton) {
                IconButton(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Save Location",
                        tint = InRideColors.DarkBlue
                    )
                }
            }
        }
    }

    private fun handleItemClick(item: SelfServerSearchModel) {
        val addressName = item.address_name

        Log.e("GoogleCLick", "Click")
        when (sourceType) {
            "source" -> {
                Preferences.save(context, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${item.lat}")
                Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${item.lon}")

                if (addressName.contains(",")) {
                    val splitAddress = addressName.split(",")
                    Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, splitAddress[0].length)
                    (context as HomeActivityNew).setSourceTextFromAdapter(splitAddress[0], sourceType ?: "")
                } else {
                    Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, addressName.length)
                    (context as HomeActivityNew).setSourceTextFromAdapter(addressName, sourceType ?: "")
                }
            }
            "destination" -> {
                if (addressName.contains(",")) {
                    val splitAddress = addressName.split(",")
                    (context as HomeActivityNew).setSourceTextFromAdapter(splitAddress[0], sourceType ?: "")
                } else {
                    (context as HomeActivityNew).setSourceTextFromAdapter(addressName, sourceType ?: "")
                }
            }
        }

        callGoogleMapAutoCompleteApi(item)
    }

    private fun handleSaveClick(item: SelfServerSearchModel) {
        val params = HashMap<String, String>().apply {
            put("google_place_id", "")
            put("address", if (item.address_name.contains(",")) item.address_name.split(",")[0] else item.address_name)
            put("instructions", item.address_name)
            put("latitude", item.lat.toString())
            put("longitude", item.lon.toString())
            put("type", "SAVED")
            put("access_token", com.inride.client.core.common.Preferences.get(context, com.inride.client.core.common.Preferences.ACCESS_TOKEN) ?: "")
            com.inride.client.core.util.HomeUtil().putDefaultParams(this)
        }
        Utils.saveAddress(context, params)
    }


    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun callGoogleMapAutoCompleteApi(prediction: SelfServerSearchModel) {
        try {
            Utils.setRecentListFromSelfServer(context, prediction)
            when (sourceType) {
                "savedLocation" -> {
                    val params = HashMap<String, String>().apply {
                        put("google_place_id", "")
                        val displayName = if (prediction.address_name.contains(",")) prediction.address_name.split(",")[0] else prediction.address_name
                        put("address", displayName)
                        put("instructions", prediction.address_name)
                        put("latitude", prediction.lat.toString())
                        put("longitude", prediction.lon.toString())
                        put("type", "SAVED")
                        put("address_id", (context as? SaveLocationActivityNew)?.addressID?.toString() ?: "")
                        put("access_token", com.inride.client.core.common.Preferences.get(context, com.inride.client.core.common.Preferences.ACCESS_TOKEN) ?: "")
                        com.inride.client.core.util.HomeUtil().putDefaultParams(this)
                    }
                    Utils.saveAddress(context, params) {
                        (context as? SaveLocationActivityNew)?.setResult(Activity.RESULT_OK)
                        (context as? SaveLocationActivityNew)?.finish()
                    }
                }
                "source" -> {

                    Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${prediction.lat}")
                    Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${prediction.lon}")
                    Preferences.save(context, Preferences.KEY_SOURCE_NAME, prediction.address_name ?: "")
                }
                else -> {
                    Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "${prediction.lat}")
                    Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "${prediction.lon}")
                    Preferences.save(context, Preferences.KEY_DESTINATION_NAME, prediction.address_name ?: "")
                    (context as HomeActivityNew).openFindADriverScreen("SELFSEARCH")

                    val params = HashMap<String, String>()
                    params["instructions"] = prediction.address_name ?: ""
                    params["address"] = prediction.address_name ?: ""
                    params["latitude"] = "${prediction.lat}"
                    params["longitude"] = "${prediction.lon}"
                    params["type"] = "RECENT"
                    params["access_token"] = Preferences.get(context, Preferences.ACCESS_TOKEN) ?: ""
                    params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                    params["google_place_id"] = ""

                    HomeUtil().putDefaultParams(params)
                    @Suppress("UNCHECKED_CAST")
                    Log.i("callAddAddress-Prams", "" + JSONObject(params as Map<Any?, Any?>))
                    Utils.saveAddress(context, params)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}
