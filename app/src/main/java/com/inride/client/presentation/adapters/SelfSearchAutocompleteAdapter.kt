package com.inride.client.presentation.adapters

import android.Manifest
import android.annotation.SuppressLint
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
        val i = Intent(context, AddPlaceActivityNew::class.java)
        i.putExtra("latitude", item.lat)
        i.putExtra("longitude", item.lon)
        i.putExtra("fulladdress", item.address_name)
        i.putExtra("googlePlaceId", "")
        context.startActivity(i)
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun callGoogleMapAutoCompleteApi(prediction: SelfServerSearchModel) {
        try {
            Utils.setRecentListFromSelfServer(context, prediction)

            when (sourceType) {
                "savedLocation" -> {
                    val i = Intent(context, AddPlaceActivityNew::class.java)
                    i.putExtra("isSavedLocation", true)
                    i.putExtra("latitude", prediction.lat)
                    i.putExtra("longitude", prediction.lon)
                    i.putExtra("fulladdress", prediction.address_name)
                    i.putExtra("address_id", (context as SaveLocationActivityNew).addressID)
                    i.putExtra("address_type", (context as SaveLocationActivityNew).addressType)
                    @Suppress("DEPRECATION")
                    (context as SaveLocationActivityNew).startActivityForResult(i, 102)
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
                    callAddAddress(params)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callAddAddress(params: HashMap<String, String>) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val resultCall = apiInterface.addSavedLocation(params)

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
                    Toast.makeText(
                        context,
                        context.getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
