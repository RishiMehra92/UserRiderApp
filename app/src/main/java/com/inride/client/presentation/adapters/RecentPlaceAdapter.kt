package com.inride.client.presentation.adapters

import android.app.AlertDialog
import android.content.Context
import com.inride.client.presentation.schedule.ScheduleSearchPickupPlaceActivity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.gson.JsonObject
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.LocaleHelper
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.domain.models.fetchaddress.Recent
import com.inride.client.domain.models.settingModel.DefaultCity
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivity
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun RecentPlaceList(
    recentPlaces: ArrayList<Recent>,
    defaultCities: List<DefaultCity>,
    context: Context = LocalContext.current
) {
    val placesList = remember { mutableStateOf(recentPlaces) }

    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        itemsIndexed(placesList.value) { _, place ->
            RecentPlaceItem(
                place = place,
                defaultCity = defaultCities.firstOrNull(),
                context = context,
                onPlaceUpdated = { placesList.value = ArrayList(placesList.value) }
            )
        }
    }
}

@Composable
private fun RecentPlaceItem(
    place: Recent,
    defaultCity: DefaultCity?,
    context: Context,
    onPlaceUpdated: () -> Unit
) {
    val isFavorite = remember { mutableStateOf(place.isFavorite) }
    val placeName = if (!place.addr.isNullOrEmpty()) {
        place.addr
    } else {
        val instr = place.instr
        if (!instr.isNullOrEmpty() && instr.contains(",")) instr.split(",")[0] else instr ?: ""
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable {
                when (context) {
                    is HomeActivity -> Utils.hideKeyboard(context)
                    is ScheduleSearchPickupPlaceActivity -> Utils.hideKeyboard(context)
                    is EditLocationSearchPickupPlaceActivity -> Utils.hideKeyboard(context)
                }
                Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${Preferences.get(context, Preferences.KEY_LATITUDE)}")
                Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${Preferences.get(context, Preferences.KEY_LONGITUDE)}")
                Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "${place.lat}")
                Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "${place.lng}")
                Preferences.save(context, Preferences.KEY_DESTINATION_NAME, place.addr ?: "")
                if (context is HomeActivity) context.openFindADriverScreen("RECENTADAPTER")
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (place.type) {
                "default" -> {
                    if (defaultCity != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(defaultCity.aNDROIDIcon).crossfade(true).build(),
                            contentDescription = "Default City Icon",
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                "SAVED" -> Icon(painter = painterResource(R.drawable.ic_saved_home), contentDescription = "Saved", modifier = Modifier.size(40.dp), tint = InRideColors.DarkBlue)
                else -> Icon(painter = painterResource(R.drawable.ic_recent_home), contentDescription = "Recent", modifier = Modifier.size(40.dp), tint = InRideColors.GreyIcon)
            }

            Spacer(modifier = Modifier.width(12.dp))

            val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
            Column(modifier = Modifier.weight(1f).padding(top = if (isRtl) 3.dp else 0.dp)) {
                PoppinsText(text = placeName ?: "", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InRideColors.Black)
                Spacer(modifier = Modifier.height(4.dp))
                PoppinsText(text = place.addr ?: "", fontSize = 12.sp, color = InRideColors.GreyText)
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (isFavorite.value) {
                        deletePlace(place, context, onPlaceUpdated)
                    } else {
                        // Not saved — save immediately instead of opening AddPlaceActivity
                        val params = HashMap<String, String>().apply {
                            put("google_place_id", "google_place_id")
                            put("address", place.addr ?: "")
                            put("instructions", place.instr ?: "")
                            put("latitude", place.lat.toString())
                            put("longitude", place.lng.toString())
                            put("type", "SAVED")
                            put("access_token", com.inride.client.core.common.Preferences.get(context, com.inride.client.core.common.Preferences.ACCESS_TOKEN) ?: "")
                            com.inride.client.core.util.HomeUtil().putDefaultParams(this)
                        }
                        Utils.saveAddress(context, params) {
                            onPlaceUpdated()
                        }
                    }
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = if (isFavorite.value) painterResource(R.drawable.new_saved_selected_location) else painterResource(R.drawable.new_saved_location),
                    contentDescription = "Save Location",
                    tint = InRideColors.DarkBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}


private fun deletePlace(place: Recent, context: Context, onPlaceUpdated: () -> Unit) {

    try {
        @Suppress("DEPRECATION")
        AlertDialog.Builder(context, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT)
            .setMessage(context.getString(R.string.address_delete_confirm_message))
            .setTitle(context.getString(R.string.delete))
            .setCancelable(false)
            .setPositiveButton(context.getString(R.string.ok)) { _, _ ->
                try { callDeleteAddress(place, context, onPlaceUpdated) } catch (e: Exception) { Log.i("exception delete", e.toString()) }
            }
            .setNegativeButton(context.getString(R.string.cancel)) { d, _ -> d.dismiss() }
            .create().show()
    } catch (e: Exception) { e.printStackTrace() }
}

private fun callDeleteAddress(place: Recent, context: Context, onPlaceUpdated: () -> Unit) {
    if (!MyApplication.getInstance().isOnline()) return
    try {
        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        val request = RequestDeleteAddress().apply {
            access_token = Preferences.get(context, Preferences.ACCESS_TOKEN)
            address_id = "${place.id}"
            operator_token = MyApplication.getInstance().getString(R.string.operator_token)
            client_id = "EEBUOvQq7RRJBxJm"
            locale = LocaleHelper.getLanguage(MyApplication.getInstance())
        }
        apiInterface.deleteAddress(request).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                try {
                    when {
                        response.code() == 200 -> {
                            when (context) {
                                is HomeActivity -> context.callFetchAddress("7")
                                is ScheduleSearchPickupPlaceActivity -> {}
                                is EditLocationSearchPickupPlaceActivity -> {}
                            }
                            onPlaceUpdated()
                        }
                        response.code() == 401 || response.code() == 101 -> {
                            when (context) {
                                is HomeActivity -> context.logoutUser()
                                is ScheduleSearchPickupPlaceActivity -> context.logoutUser()
                                is EditLocationSearchPickupPlaceActivity -> context.logoutUser()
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
    } catch (e: Exception) { e.printStackTrace() }
}
