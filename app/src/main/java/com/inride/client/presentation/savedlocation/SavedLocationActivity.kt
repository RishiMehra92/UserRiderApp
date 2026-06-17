package com.inride.client.presentation.savedlocation

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.domain.models.fetchaddress.SavedAddress
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import com.inride.client.presentation.savedlocation.ui.SavedLocationScreen
import com.inride.client.presentation.savedlocation.ui.SavedLocationUiState
import com.inride.client.presentation.savedlocation.ui.SavedLocationListItem
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of SavedLocationActivity (MVVM + Hilt + Compose).
 * Old SavedLocationActivity.java remains UNTOUCHED.
 * Old SavedLocationListAdapter.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class SavedLocationActivity : BaseComposeActivity() {

    private val viewModel: SavedLocationViewModel by viewModels()
    private var mReceiver: BroadcastReceiver? = null

    private var uiState by mutableStateOf(SavedLocationUiState())

    /** Keeps the raw SavedAddress list from API for delete operations */
    private var rawAddresses: ArrayList<SavedAddress> = arrayListOf()

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        observeViewModel()

        setThemedContent {
                SavedLocationScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onDeleteClick = { index ->
                        uiState = uiState.copy(
                            showDeleteDialog = true,
                            deleteTargetIndex = index
                        )
                    },
                    onDeleteConfirm = {
                        val idx = uiState.deleteTargetIndex
                        uiState = uiState.copy(showDeleteDialog = false, deleteTargetIndex = -1)
                        if (idx in rawAddresses.indices) {
                            callDeleteAddress(rawAddresses[idx])
                        }
                    },
                    onDeleteDismiss = {
                        uiState = uiState.copy(showDeleteDialog = false, deleteTargetIndex = -1)
                    }
                )
            }
    }

    override fun onResume() {
        super.onResume()
        fetchAddress()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.addressState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    // Shimmer already visible from default state
                }
                is BaseResult.Success -> {
                    stopShimmer()
                    handleFetchAddressResponse(result.data)
                }
                is BaseResult.Error -> {
                    stopShimmer()
                    showSomethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FETCH ADDRESS
    // ─────────────────────────────────────────────────────────────

    private fun fetchAddress() {
        if (!MyApplication.getInstance().isOnline()) return

        uiState = uiState.copy(isShimmerLoading = true)

        val params = HashMap<String, String>().apply {
            val lat = Preferences.get(this@SavedLocationActivity, Preferences.KEY_LATITUDE)
            val lng = Preferences.get(this@SavedLocationActivity, Preferences.KEY_LONGITUDE)
            if (lat.isNotEmpty()) {
                put("latitude", lat)
                put("longitude", lng)
            }
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(this@SavedLocationActivity, Preferences.ACCESS_TOKEN))
            HomeUtil().putDefaultParams(this)
        }
        viewModel.fetchUserAddress(params)
    }

    /**
     * Public method so that old Java adapters can call it if needed.
     */
    fun callFetchAddress() {
        fetchAddress()
    }

    private fun handleFetchAddressResponse(data: com.inride.client.domain.models.fetchaddress.FetchAddress?) {
        try {
            if (data == null) return

            when {
                data.flag == 200 -> {
                    Handler(Looper.getMainLooper()).postDelayed({
                        val savedAddresses = data.data?.savedAddress
                        if (!savedAddresses.isNullOrEmpty()) {
                            rawAddresses = ArrayList(savedAddresses)
                            val items = savedAddresses.map { addr ->
                                SavedLocationListItem(
                                    id = addr.id ?: 0,
                                    addressName = if (!addr.instr.isNullOrEmpty()) addr.instr ?: "" else (addr.addr ?: ""),
                                    addressDescription = addr.addr ?: ""
                                )
                            }
                            uiState = uiState.copy(locations = items)
                        } else {
                            rawAddresses.clear()
                            uiState = uiState.copy(locations = emptyList())
                        }
                    }, 1000)
                }
                data.flag == 101 || data.flag == 401 -> {
                    Utils.logoutUser(this, this)
                }
                data.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    showSomethingWentWrongDialog()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE ADDRESS (mirrors old adapter's callDeleteAddress)
    // ─────────────────────────────────────────────────────────────

    private fun callDeleteAddress(address: SavedAddress) {
        if (!MyApplication.getInstance().isOnline()) return

        // Find the index before making the API call so we can remove it locally on success
        val deleteIndex = rawAddresses.indexOfFirst { it.id == address.id }

        try {
            val apiInterface = ApiClient.client?.create(ApiInterface::class.java)
            val currentLatitude = Preferences.get(this, Preferences.KEY_LATITUDE)
            val currentLongitude = Preferences.get(this, Preferences.KEY_LONGITUDE)
            val local = LocaleHelper.getLanguage(MyApplication.getInstance())

            val request = RequestDeleteAddress().apply {
                access_token = Preferences.get(this@SavedLocationActivity, Preferences.ACCESS_TOKEN)
                address_id = (address.id ?: 0).toString()
                operator_token = getString(R.string.operator_token)
                client_id = "EEBUOvQq7RRJBxJm"
                locale = local
                app_version = MyApplication.getInstance().appVersion().toString()
                login_type = "0"
                device_type = "0"
                latitude = currentLatitude
                longitude = currentLongitude
            }

            apiInterface?.deleteAddress(request)?.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        if (response.code() == 200) {
                            Utils.deleteSavedAddres(this@SavedLocationActivity, address.id ?: 0, "Saved")
                            setResult(RESULT_OK)
                            // Remove the item locally instead of re-fetching the entire list
                            if (deleteIndex in rawAddresses.indices) {
                                rawAddresses.removeAt(deleteIndex)
                                val updatedItems = rawAddresses.map { addr ->
                                    SavedLocationListItem(
                                        id = addr.id ?: 0,
                                        addressName = if (!addr.instr.isNullOrEmpty()) addr.instr ?: "" else (addr.addr ?: ""),
                                        addressDescription = addr.addr ?: ""
                                    )
                                }
                                uiState = uiState.copy(locations = updatedItems)
                            }
                            org.greenrobot.eventbus.EventBus.getDefault().post(
                                com.inride.client.domain.models.hometab.AddressUpdateEvent("REFRESH")
                            )
                        } else if (response.code() == 401 || response.code() == 101) {
                            logoutUser()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(
                            this@SavedLocationActivity,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(
                        this@SavedLocationActivity,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SHIMMER HELPER
    // ─────────────────────────────────────────────────────────────

    private fun stopShimmer() {
        Handler(Looper.getMainLooper()).postDelayed({
            uiState = uiState.copy(isShimmerLoading = false)
        }, 1000)
    }

    // ─────────────────────────────────────────────────────────────
    // SESSION / LOGOUT
    // ─────────────────────────────────────────────────────────────

    fun logoutUser() {
        Utils.logoutUser(this, this)
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOGS
    // ─────────────────────────────────────────────────────────────

    private fun showSomethingWentWrongDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.something_went_wrong))
            .setMessage(getString(R.string.please_check_your_internet_connection_and_try_again))
            .setPositiveButton(getString(R.string.ok)) { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    // ─────────────────────────────────────────────────────────────
    // LANGUAGE
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
