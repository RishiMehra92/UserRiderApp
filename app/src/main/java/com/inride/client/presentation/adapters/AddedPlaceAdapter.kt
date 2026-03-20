package com.inride.client.presentation.adapters

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.LocaleHelper
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.domain.models.hometab.List as HomeList
import com.inride.client.presentation.account.AccountActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun AddedPlaceList(
    places: MutableList<HomeList>,
    context: Context,
    onRefresh: () -> Unit
) {
    val displayCount = if (places.size > 2) 2 else places.size
    val itemsToShow = places.take(displayCount)

    LazyColumn(
        modifier = Modifier.fillMaxWidth()
    ) {
        items(
            items = itemsToShow,
            key = { it.addressID }
        ) { place ->
            AddedPlaceItem(
                place = place,
                places = places,
                context = context,
                onRefresh = onRefresh,
                showSeparator = shouldShowSeparator(places, itemsToShow.indexOf(place))
            )
        }
    }
}

@Composable
fun AddedPlaceItem(
    place: HomeList,
    places: MutableList<HomeList>,
    context: Context,
    onRefresh: () -> Unit,
    showSeparator: Boolean
) {
    val showDeleteDialog = remember { mutableStateOf(false) }

    if (showDeleteDialog.value) {
        AddedPlaceDeleteDialog(
            onConfirm = {
                showDeleteDialog.value = false
                callDeleteAddress(context, place, onRefresh)
            },
            onCancel = {
                showDeleteDialog.value = false
            }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(
                id = when {
                    place.addressName?.contains("Home", ignoreCase = true) == true -> R.drawable.ic_home
                    place.addressName?.contains("Work", ignoreCase = true) == true -> R.drawable.ic_home
                    else -> R.drawable.ic_saved_home
                }
            ),
            contentDescription = null,
            tint = InRideColors.DarkBlue,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            PoppinsText(
                text = if (!place.addressName.isNullOrEmpty()) place.addressName!! else place.addressDes ?: "",
                fontSize = 14.sp,
                color = InRideColors.Black
            )
            PoppinsText(
                text = place.addressDes ?: "",
                fontSize = 12.sp,
                color = InRideColors.GreyText
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        IconButton(
            onClick = { showDeleteDialog.value = true },
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = InRideColors.Red,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showSeparator) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
        )
    }
}

@Composable
private fun AddedPlaceDeleteDialog(
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = {
            PoppinsText(
                text = "Delete Address",
                fontSize = 18.sp,
                color = InRideColors.Black
            )
        },
        text = {
            PoppinsText(
                text = "Are you sure you want to delete this address?",
                fontSize = 14.sp,
                color = InRideColors.GreyText
            )
        },
        confirmButton = {
            PoppinsButton(
                text = "Yes",
                onClick = onConfirm,
                backgroundColor = InRideColors.Red,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            PoppinsButton(
                text = "No",
                onClick = onCancel,
                backgroundColor = InRideColors.GreyLight,
                textColor = InRideColors.Black,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

private fun shouldShowSeparator(places: MutableList<HomeList>, position: Int): Boolean {
    return when {
        places.size == 1 -> false
        places.size == 2 -> position == 0
        else -> true
    }
}

private fun callDeleteAddress(context: Context, place: HomeList, onRefresh: () -> Unit) {
    if (!MyApplication.getInstance().isOnline()) {
        return
    }

    try {
        val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        val local = LocaleHelper.getLanguage(MyApplication.getInstance())
        val currentLatitude = Preferences.get(context, Preferences.KEY_LATITUDE)
        val currentLongitude = Preferences.get(context, Preferences.KEY_LONGITUDE)

        val requestDeleteAddress = RequestDeleteAddress().apply {
            setAccess_token(Preferences.get(context, Preferences.ACCESS_TOKEN))
            setAddress_id(place.addressID.toString())
            setOperator_token(MyApplication.getInstance().getString(R.string.operator_token))
            setClient_id("EEBUOvQq7RRJBxJm")
            setLocale(local)
            setApp_version(MyApplication.getInstance().appVersion().toString())
            setLogin_type("0")
            setDevice_type("0")
            setLatitude(currentLatitude)
            setLongitude(currentLongitude)
        }

        Log.i("callDeleteAddress-Params", requestDeleteAddress.toString())

        val resultCall = apiInterface.deleteAddress(requestDeleteAddress)
        resultCall.enqueue(object : Callback<JsonObject?> {
            override fun onResponse(
                call: Call<JsonObject?>,
                response: Response<JsonObject?>
            ) {
                try {
                    if (response.code() == 200) {
                        Utils.deleteSavedAddres(context, place.addressID, "Saved")
                        if (context is AccountActivityNew) {
                            context.setLocalList()
                        }
                        onRefresh()
                    } else if (response.code() == 401 || response.code() == 101) {
                        if (context is AccountActivityNew) {
                            context.logoutUser()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(
                        context,
                        context.getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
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
        Toast.makeText(
            context,
            context.getString(R.string.we_are_unable_to_process_your_request),
            Toast.LENGTH_SHORT
        ).show()
    }
}
