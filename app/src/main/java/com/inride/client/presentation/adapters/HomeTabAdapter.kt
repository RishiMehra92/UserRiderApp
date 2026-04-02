package com.inride.client.presentation.adapters

import android.Manifest
import android.app.Activity
import com.inride.client.presentation.schedule.ScheduleSearchPickupPlaceActivityNew
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.google.gson.JsonObject
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.hometab.List as HomeTabList
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.Utils
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeTabAdapter(
    private val context: Context,
    private val tabName: String,
    private val listType: String,
    private val typeId: Int
) {
    private val searchResults: MutableState<ArrayList<HomeTabList>> = mutableStateOf(arrayListOf())
    private var selectedCursor = "DESTINATION"

    init {
        require(context is Activity) { "context passed is not of Activity type" }
    }

    fun setList(results: ArrayList<HomeTabList>) {
        searchResults.value = results
    }

    fun setSelectedCursor(cursorAt: String) {
        selectedCursor = cursorAt
    }

    @Composable
    fun ComposeAdapter() {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            itemsIndexed(searchResults.value) { _, item ->
                if (item.latitude != 0.0) {
                    PlaceItem(item = item)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(1.dp)
                            .background(InRideColors.GreyLight)
                    )
                }
            }
        }
    }

    @Composable
    private fun PlaceItem(item: HomeTabList) {
        val addressName = item.addressName ?: ""
        val shouldShow = when {
            addressName == "Current Location" && listType == "1" -> false
            addressName == "Set On Map" && listType == "1" -> false
            !(context as HomeActivityNew).currentEditFocus && addressName == "Current Location" -> false
            else -> true
        }

        if (!shouldShow) return

        val (showDeleteButton, showSaveButton, showCurrentIcon, showMapIcon, showRecentIcon, showSavedIcon, iconDrawable, textColor) = determineItemType(item, addressName)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .clickable { handleItemClick(item, addressName) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                showCurrentIcon -> {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_current_location),
                        contentDescription = "Current Location",
                        modifier = Modifier.size(24.dp),
                        tint = InRideColors.DarkBlue
                    )
                }
                showMapIcon -> {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search_place),
                        contentDescription = "Map",
                        modifier = Modifier.size(24.dp),
                        tint = InRideColors.DarkBlue
                    )
                }
                showRecentIcon -> {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_recent_home),
                        contentDescription = "Recent",
                        modifier = Modifier.size(24.dp),
                        tint = InRideColors.GreyIcon
                    )
                }
                showSavedIcon -> {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_saved_home),
                        contentDescription = "Saved",
                        modifier = Modifier.size(24.dp),
                        tint = InRideColors.DarkBlue
                    )
                }
                iconDrawable != null -> {
                    Icon(
                        painter = painterResource(id = iconDrawable),
                        contentDescription = "Place Type",
                        modifier = Modifier.size(24.dp),
                        tint = textColor
                    )
                }
                else -> {
                    Spacer(modifier = Modifier.size(24.dp))
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                PoppinsText(
                    text = addressName,
                    modifier = Modifier.fillMaxWidth(),
                    color = InRideColors.Black,
                    fontSize = 14.sp
                )
                PoppinsText(
                    text = item.addressDes ?: "",
                    modifier = Modifier.fillMaxWidth(),
                    color = textColor,
                    fontSize = 12.sp
                )

                // Show distance for metro stations
                if (typeId == 13 || typeId == 22) {
                    PoppinsText(
                        text = "${item.distanceBetween}${context.getString(R.string.km)}",
                        modifier = Modifier.fillMaxWidth(),
                        color = InRideColors.GreyIcon,
                        fontSize = 11.sp
                    )
                }
            }

            if (showSaveButton) {
                Icon(
                    painter = painterResource(
                        id = if (item.isFavorite) R.drawable.new_saved_selected_location
                        else R.drawable.new_saved_location
                    ),
                    contentDescription = "Save",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { handleSaveClick(item) },
                    tint = InRideColors.DarkBlue
                )
            }

            if (showDeleteButton) {
                Icon(
                    painter = painterResource(id = R.drawable.remove_icon),
                    contentDescription = "Delete",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { handleDeleteClick(item) },
                    tint = InRideColors.Red
                )
            }
        }
    }

    private fun determineItemType(
        item: HomeTabList,
        addressName: String
    ): Tuple8<Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Int?, Color> {
        val showDeleteButton = addressName !in listOf("Current Location", "Set On Map")
        val showSaveButton = addressName !in listOf("Current Location", "Set On Map")
        val showCurrentIcon = addressName == "Current Location"
        val showMapIcon = addressName == "Set On Map"
        val showRecentIcon = tabName == "Recent"
        val showSavedIcon = tabName == "Saved"

        val metroGreen = Color(0xFF00A651)
        val metroYellow = Color(0xFFFFD700)
        val metroOrange = Color(0xFFFF6600)
        val metroRed = Color(0xFFE60026)
        val metroBlue = Color(0xFF0072BC)
        val metroPurple = Color(0xFF800080)

        val (textColor, iconDrawable) = when {
            tabName == "Recent" || tabName == "Saved" -> InRideColors.GreyIcon to null
            typeId == 13 || typeId == 22 -> {
                val color = when (item.bg_color) {
                    1 -> metroGreen
                    2 -> metroYellow
                    3 -> metroOrange
                    4 -> metroRed
                    5 -> metroBlue
                    6 -> metroPurple
                    else -> InRideColors.GreyIcon
                }
                color to getMetroDrawable(item.bg_color)
            }
            else -> InRideColors.GreyIcon to R.drawable.ic_search_place
        }

        return Tuple8(showDeleteButton, showSaveButton, showCurrentIcon, showMapIcon, showRecentIcon, showSavedIcon, iconDrawable, textColor)
    }

    private fun getMetroDrawable(bgColor: Int): Int? = when (bgColor) {
        1 -> R.drawable.metro_green
        2 -> R.drawable.metro_yellow
        3 -> R.drawable.metro_orange
        4 -> R.drawable.metro_red
        5 -> R.drawable.metro_blue
        6 -> R.drawable.metro_purple
        else -> null
    }

    private fun handleItemClick(item: HomeTabList, addressName: String) {
        when {
            addressName == "Current Location" -> {
                (context as HomeActivityNew).showLocation(true)
            }
            addressName == "Set On Map" -> {
                (context as HomeActivityNew).setOnMapDestinationClick()
            }
            else -> {
                when (context) {
                    is HomeActivityNew -> Utils.hideKeyboard(context)
                    is ScheduleSearchPickupPlaceActivityNew -> Utils.hideKeyboard(context)
                    is EditLocationSearchPickupPlaceActivityNew -> Utils.hideKeyboard(context)
                }

                if (selectedCursor == "DESTINATION") {
                    Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "${item.latitude}")
                    Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "${item.longitude}")
                    // Use actual address (addressDes) for the API, fall back to addressName
                    val actualAddress = if (!item.addressDes.isNullOrBlank()) item.addressDes!! else item.addressName ?: ""
                    Preferences.save(context, Preferences.KEY_DESTINATION_NAME, actualAddress)
                    Preferences.save(context, Preferences.KEY_DESTINATION_NAME_DISPLAY, actualAddress)
                    (context as HomeActivityNew).openFindADriverScreen("HOMEADAPTER")
                } else {
                    val sourceAddress = if (!item.addressDes.isNullOrBlank()) item.addressDes!! else item.addressName ?: ""
                    Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${item.latitude}")
                    Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${item.longitude}")
                    Preferences.save(context, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                    Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, sourceAddress.length)
                    (context as HomeActivityNew).setSourceTextFromAdapter(sourceAddress, "source")
                }
            }
        }
    }

    private fun handleSaveClick(item: HomeTabList) {
        if (item.isFavorite) {
            deletePlace(item)
        } else {
            // Not saved — save immediately instead of opening AddPlaceActivityNew
            val params = HashMap<String, String>().apply {
                put("google_place_id", "google_place_id")
                put("address", item.addressName ?: "")
                put("instructions", item.addressDes ?: "")
                put("latitude", item.latitude.toString())
                put("longitude", item.longitude.toString())
                put("type", "SAVED")
                put("access_token", com.inride.client.core.common.Preferences.get(context, com.inride.client.core.common.Preferences.ACCESS_TOKEN) ?: "")
                com.inride.client.core.util.HomeUtil().putDefaultParams(this)
            }
            Utils.saveAddress(context, params)
        }
    }



    private fun handleDeleteClick(item: HomeTabList) {
        deletePlace(item)
    }

    private fun deletePlace(item: HomeTabList) {
        android.app.AlertDialog.Builder(context)
            .setTitle(context.getString(R.string.delete))
            .setMessage(context.getString(R.string.address_delete_confirm_message))
            .setCancelable(false)
            .setNegativeButton(context.getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton(context.getString(R.string.ok)) { dialog, _ ->
                dialog.dismiss()
                try {
                    callDeleteAddress(item)
                } catch (e: Exception) {
                    Log.i("excption logout", e.toString())
                }
            }
            .create()
            .show()
    }

    private fun callDeleteAddress(item: HomeTabList) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val request = RequestDeleteAddress().apply {
                access_token = Preferences.get(context, Preferences.ACCESS_TOKEN)
                operator_token = MyApplication.getInstance().getString(R.string.operator_token)
                client_id = "EEBUOvQq7RRJBxJm"
                address_id = "${item.addressID}"
                locale = LocaleHelper.getLanguage(MyApplication.getInstance())
            }

            apiInterface.deleteAddress(request).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        when {
                            response.code() == 200 -> {
                                Utils.deleteSavedAddres(context, item.addressID, "Saved")
                                when (context) {
                                    is HomeActivityNew -> (context as HomeActivityNew).updateTabAddress()
                                }
                            }
                            response.code() == 401 || response.code() == 101 -> {
                                when (context) {
                                    is HomeActivityNew -> context.logoutUser()
                                    is ScheduleSearchPickupPlaceActivityNew -> context.logoutUser()
                                    is EditLocationSearchPickupPlaceActivityNew -> context.logoutUser()
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(context, context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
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

    // Helper tuple class for type safety
    private data class Tuple8<A, B, C, D, E, F, G, H>(
        val a: A, val b: B, val c: C, val d: D,
        val e: E, val f: F, val g: G, val h: H
    )
}
