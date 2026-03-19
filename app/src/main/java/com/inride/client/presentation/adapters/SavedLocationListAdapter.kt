package com.inride.client.presentation.adapters

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.inride.client.domain.models.fetchaddress.SavedAddress
import com.inride.client.presentation.savedlocation.SavedLocationActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.PoppinsButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SavedLocationListAdapter(
    private val context: Context
) {
    init {
        if (context !is ComponentActivity) {
            throw IllegalStateException("context passed is not of Activity type")
        }
    }

    @Composable
    fun SavedLocationListScreen(
        searchResults: List<SavedAddress>,
        onRefreshData: () -> Unit
    ) {
        val showDeleteDialog = remember { mutableStateOf(false) }
        val selectedPosition = remember { mutableStateOf(-1) }
        val items = remember { mutableStateOf(searchResults) }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            itemsIndexed(items.value) { index, address ->
                SavedLocationItem(
                    address = address,
                    onDeleteClick = {
                        selectedPosition.value = index
                        showDeleteDialog.value = true
                    }
                )
            }
        }

        if (showDeleteDialog.value && selectedPosition.value >= 0) {
            DeleteConfirmationDialog(
                onConfirm = {
                    try {
                        callDeleteAddress(
                            items.value[selectedPosition.value],
                            onRefreshData
                        )
                    } catch (e: Exception) {
                        Log.i("exception logout", e.toString())
                    }
                    showDeleteDialog.value = false
                },
                onDismiss = {
                    showDeleteDialog.value = false
                }
            )
        }
    }

    @Composable
    private fun SavedLocationItem(
        address: SavedAddress,
        onDeleteClick: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .background(InRideColors.GreyLight)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 48.dp)
            ) {
                PoppinsText(
                    text = if (!address.addr.isNullOrEmpty()) address.addr!! else (address.instr ?: ""),
                    color = InRideColors.Black,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                PoppinsText(
                    text = address.instr ?: "",
                    color = InRideColors.GreyText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = InRideColors.Red
                )
            }
        }
    }

    @Composable
    private fun DeleteConfirmationDialog(
        onConfirm: () -> Unit,
        onDismiss: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                PoppinsText(text = context.getString(R.string.delete))
            },
            text = {
                PoppinsText(text = context.getString(R.string.address_delete_confirm_message))
            },
            confirmButton = {
                PoppinsButton(
                    onClick = onConfirm,
                    text = context.getString(R.string.ok)
                )
            },
            dismissButton = {
                PoppinsButton(
                    onClick = onDismiss,
                    text = context.getString(R.string.cancel)
                )
            }
        )
    }

    private fun callDeleteAddress(
        mRecentSearchModel: SavedAddress,
        onSuccess: () -> Unit
    ) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val currentLatitude = Preferences.get(context, Preferences.KEY_LATITUDE)
            val currentLongitude = Preferences.get(context, Preferences.KEY_LONGITUDE)
            val local = LocaleHelper.getLanguage(MyApplication.getInstance())

            val requestDeleteAddress = RequestDeleteAddress().apply {
                access_token = Preferences.get(context, Preferences.ACCESS_TOKEN)
                address_id = "${mRecentSearchModel.id}"
                operator_token = MyApplication.getInstance().getString(R.string.operator_token)
                client_id = "EEBUOvQq7RRJBxJm"
                locale = local
                app_version = "${MyApplication.getInstance().appVersion()}"
                login_type = "0"
                device_type = "0"
                latitude = currentLatitude
                longitude = currentLongitude
            }

            Log.i("callAddAddress-Prams", "" + requestDeleteAddress.toString())
            val gson = Gson()
            val successResponsesa = gson.toJson(requestDeleteAddress)

            val resultCall = apiInterface.deleteAddress(requestDeleteAddress)
            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val gson = Gson()
                        val successResponse = gson.toJson(response.body())

                        when {
                            response.code() == 200 -> {
                                Utils.deleteSavedAddres(context, mRecentSearchModel.id ?: 0, "Saved")
                                (context as SavedLocationActivityNew).callFetchAddress()
                                onSuccess()
                            }
                            response.code() == 401 || response.code() == 101 -> {
                                (context as SavedLocationActivityNew).logoutUser()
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
