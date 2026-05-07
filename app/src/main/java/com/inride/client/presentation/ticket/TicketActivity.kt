package com.inride.client.presentation.ticket

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.rideHistory.Datum
import com.inride.client.domain.models.rideHistory.RideHistoryModel
import com.inride.client.R
import com.inride.client.core.base.BaseComposeActivity
 import com.inride.client.presentation.activity.SendEmailActivity
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.ridehistory.RideDetailActivity
import com.inride.client.presentation.ridehistory.RideTransactionsActivity
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.Utils
import com.inride.client.presentation.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import com.inride.client.presentation.ticket.ui.TicketScreen
import com.inride.client.presentation.ticket.ui.TicketUiState
import com.inride.client.presentation.ticket.ui.RideGroupUi
import com.inride.client.presentation.ticket.ui.RideItemUi


@AndroidEntryPoint
    class TicketActivity : BaseComposeActivity() {

    private var uiState by mutableStateOf(TicketUiState())
    private var mReceiver: BroadcastReceiver? = null
    private lateinit var apiInterface: ApiInterface

    companion object {
        private const val TAG = "TicketActivity"
    }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        apiInterface = ApiClient.client.create(ApiInterface::class.java)

        // Check for new message indicator
        val lastMessage = Preferences.get(this, Preferences.LAST_MESSAGE) ?: ""
        uiState = uiState.copy(
            newMessageLabel = if (lastMessage.isNotEmpty()) getString(R.string.txt_new_message) else "",
            appVersion = MyApplication.getInstance().appVersionName()
        )

        setThemedContent {
                TicketScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onSupportInboxClick = {
                        startActivity(Intent(this, TicketListActivity::class.java))
                    },
                    onRideClick = { ride ->
                        navigateToRideDetail(ride)
                    },
                    onBookAgainClick = { ride ->
                        handleBookAgain(ride)
                    },
                    onSelectOlderRideClick = {
                            startActivity(Intent(this, RideTransactionsActivity::class.java))
                    },
                    onContactUsClick = { handleContactUs() },
                    onChatWithUsClick = { handleChatWithUs() },
                    onEmailSupportClick = { handleEmailSupport() }
                )
            }

        getRecentRidesAPI()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    // ─────────────────────────────────────────────────────────────
    // API CALL (mirrors old getRecentRidesAPI)
    // ─────────────────────────────────────────────────────────────

    private fun getRecentRidesAPI() {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
            val coordinates = HomeUtil.getValidatedCurrentCoordinates(this) ?: run {
                uiState = uiState.copy(showShimmer = false)
                return
            }

            val request = RequestTransactionHistoryModel().apply {
                setAccessToken(accessToken)
                appVersion = MyApplication.getInstance().appVersion().toString()
                clientId = "EEBUOvQq7RRJBxJm"
                operatorToken = "249469694e7e17f335cf23e203dd64ba"
                loginType = "1"
                deviceType = "1"
                page = 1
                locale = Preferences.get(this@TicketActivity, Preferences.KEY_LANGUAGE)
                parPageLimit = 3
                latitude = coordinates.latitude.toDouble()
                longitude = coordinates.longitude.toDouble()
            }

            val params = HashMap<String, String>()
            HomeUtil().putDefaultParams(params)

            apiInterface.getRecentRidesCallback(request).enqueue(object : Callback<RideHistoryModel> {
                override fun onResponse(
                    call: Call<RideHistoryModel>,
                    response: Response<RideHistoryModel>
                ) {
                    try {
                        if (response.code() == 401 || response.code() == 101) {
                            logoutUser()
                            return
                        }

                        val body = response.body() ?: run {
                            uiState = uiState.copy(showShimmer = false)
                            return
                        }

                        val data = body.data
                        if (data != null && data.isNotEmpty()) {
                            val groups = mapRideGroups(data as ArrayList<Datum>)
                            uiState = uiState.copy(
                                showShimmer = false,
                                rideGroups = groups
                            )
                        } else {
                            uiState = uiState.copy(showShimmer = false)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        uiState = uiState.copy(showShimmer = false)
                    }
                }

                override fun onFailure(call: Call<RideHistoryModel>, t: Throwable) {
                    t.printStackTrace()
                    uiState = uiState.copy(showShimmer = false)
                    Toast.makeText(
                        this@TicketActivity,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            uiState = uiState.copy(showShimmer = false)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MAPPING
    // ─────────────────────────────────────────────────────────────

    private fun mapRideGroups(data: ArrayList<Datum>): List<RideGroupUi> {
        return data.map { datum ->
            val rides = datum.data?.map { rideInfo ->
                val effectivePickupLat = (if (rideInfo.pickupLatitude != null && rideInfo.pickupLatitude != 0.0) rideInfo.pickupLatitude else rideInfo.request_latitude) ?: 0.0
                val effectivePickupLng = (if (rideInfo.pickupLatitude != null && rideInfo.pickupLatitude != 0.0) rideInfo.pickupLongitude else rideInfo.request_longitude) ?: 0.0

                RideItemUi(
                    engagementId = rideInfo.engagementId ?: 0,
                    pickupAddress = rideInfo.pickupLocationAddress ?: "",
                    dropAddress = rideInfo.dropLocationAddress ?: "",
                    dateText = rideInfo.dateV2 ?: "",
                    statusText = rideInfo.statusText ?: "",
                    amount = rideInfo.amount?.toString() ?: "",
                    currency = rideInfo.currency ?: "",
                    historyIconUrl = rideInfo.historyIcon ?: "",
                    status = rideInfo.status ?: 0,
                    pickupLatitude = effectivePickupLat,
                    pickupLongitude = effectivePickupLng,
                    dropLatitude = rideInfo.dropLatitude ?: 0.0,
                    dropLongitude = rideInfo.dropLongitude ?: 0.0,
                    opDropLatitude = rideInfo.op_drop_latitude ?: 0.0,
                    opDropLongitude = rideInfo.op_drop_longitude ?: 0.0
                )
            } ?: emptyList()
            RideGroupUi(rides = rides)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────

    private fun navigateToRideDetail(ride: RideItemUi) {
        try {
            val intent = Intent(this, RideDetailActivity::class.java).apply {
                putExtra("E_id", ride.engagementId)
                putExtra("status", ride.status.toString())
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleBookAgain(ride: RideItemUi) {
        // Resolve the effective drop coordinates (prefer dropLatitude if available)
        val effectiveDropLat = if (ride.dropLatitude != 0.0) ride.dropLatitude else ride.opDropLatitude
        val effectiveDropLng = if (ride.dropLatitude != 0.0) ride.dropLongitude else ride.opDropLongitude

        val intent = Intent(this, HomeActivity::class.java).apply {
            putExtra("isFromBookAgain", true)
            putExtra("dropLatitude", effectiveDropLat)
            putExtra("dropLongitude", effectiveDropLng)
            putExtra("pickupLatitude", ride.pickupLatitude)
            putExtra("pickupLongitude", ride.pickupLongitude)
            putExtra("pickupAddress", ride.pickupAddress)
            putExtra("dropAddress", ride.dropAddress)
        }
        startActivity(intent)
    }

    // ─────────────────────────────────────────────────────────────
    // HELP ACTIONS
    // ─────────────────────────────────────────────────────────────

    private fun handleContactUs() {
        val supportNumber = Preferences.get(this, Preferences.CusetomerSupportNumber) ?: ""
        if (supportNumber.isNotEmpty()) {
            Utils.openCallIntent(this, supportNumber)
        }
    }

    private fun handleChatWithUs() {
        val supportChat = Preferences.get(this, Preferences.Support_Chat) ?: ""
        if (supportChat.isNotEmpty()) {
            val url = "https://api.whatsapp.com/send?phone=$supportChat"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
            }
            startActivity(intent)
        }
    }

    private fun handleEmailSupport() {
        val supportEmail = Preferences.get(this, Preferences.Support_Email) ?: ""
        if (supportEmail.isNotEmpty()) {
            startActivity(Intent(this, SendEmailActivity::class.java))
        }
    }

    // ─────────────────────────────────────────────────────────────
    // LOGOUT (mirrors old logoutUser)
    // ─────────────────────────────────────────────────────────────

    private fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            val intent = Intent(this, SessionExpiredActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.left_in, R.anim.left_out)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // HELPERS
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
