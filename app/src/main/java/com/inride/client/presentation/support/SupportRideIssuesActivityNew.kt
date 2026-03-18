package com.inride.client.presentation.support

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.ridedetails.Data
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.presentation.activity.SupportChatActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.rideissuesupport.RideIssueSupportViewModel
import com.inride.client.presentation.rideissuesupport.RideSuccessIssueSupportActivityNew
import com.inride.client.presentation.support.ui.FaqItemUi
import com.inride.client.presentation.support.ui.RideDetailUi
import com.inride.client.presentation.support.ui.SupportRideIssuesScreen
import com.inride.client.presentation.support.ui.SupportRideIssuesUiState
import com.inride.client.presentation.supportchat.SupportChatActivityNew
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

/**
 * Compose version of SupportRideIssuesActivity (MVVM + Hilt).
 * Displays ride summary info and FAQ issue list for support.
 */
@AndroidEntryPoint
class SupportRideIssuesActivityNew : ComponentActivity() {

    private val viewModel: RideIssueSupportViewModel by viewModels()

    private var engagementID = ""
    private var status = ""
    private var ticketStatus = 0
    private var rideDetailModel: Data? = null

    private var uiState by mutableStateOf(SupportRideIssuesUiState())

    companion object {
        private const val TAG = "SupportRideIssuesNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get intent extras
        engagementID = intent.getStringExtra("E_id") ?: ""
        status = intent.getStringExtra("status") ?: ""
        ticketStatus = intent.getIntExtra("ticket_status", 0)

        // Load ride detail from preferences
        loadRideDetailModel()

        setContent {
            InRideTheme {
                SupportRideIssuesScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onFaqItemClick = { faqItem -> handleFaqItemClick(faqItem) }
                )
            }
        }

        uiState = uiState.copy(title = getString(R.string.get_help))

        // Observe states
        observeRideIssueState()
        observeRideDetailsState()

        // Fetch ride issues
        fetchRideIssues()
    }

    // ─────────────────────────────────────────────────────────────
    // RIDE DETAIL (from saved Preferences)
    // ─────────────────────────────────────────────────────────────

    private fun loadRideDetailModel() {
        try {
            val gson = GsonBuilder().create()
            val json = Preferences.get(this, Preferences.RIDE_DETAIL_RESPONSE)
            if (!json.isNullOrEmpty()) {
                rideDetailModel = gson.fromJson(json, object : TypeToken<Data>() {}.type)
                
                rideDetailModel?.let { model ->
                    val detailUi = RideDetailUi(
                        driverName = model.driver_name ?: "",
                        driverCarNumber = "${model.driverId ?: ""}",
                        pickupAddress = model.pickupAddress ?: "",
                        dropAddress = model.dropAddress ?: "",
                        pickupTime = model.pickup_time ?: "-",
                        dropTime = model.drop_time ?: "-",
                        date = model.dateV2 ?: "",
                        amount = model.amount?.toString() ?: "",
                        currency = model.currency ?: "",
                        driverProfilePic = model.driver_image ?: ""
                    )
                    uiState = uiState.copy(rideDetail = detailUi)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun buildRequestParams(): RequestTransactionHistoryModel {
        return RequestTransactionHistoryModel().apply {
            accessToken = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.ACCESS_TOKEN)
            appVersion = MyApplication.getInstance().appVersion().toString()
            clientId = "EEBUOvQq7RRJBxJm"
            operatorToken = "249469694e7e17f335cf23e203dd64ba"
            loginType = "1"
            locale = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LANGUAGE)
            deviceType = "1"
            category = if (status.equals("3", ignoreCase = true)) "2" else "3"
            latitude = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
            longitude = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
        }
    }

    private fun fetchRideIssues() {
        if (!MyApplication.getInstance().isOnline()) return
        viewModel.getRideIssue(buildRequestParams())
    }

    private fun fetchRideDetails() {
        if (!MyApplication.getInstance().isOnline()) return
        val params = RequestTransactionHistoryModel().apply {
            accessToken = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.ACCESS_TOKEN)
            appVersion = MyApplication.getInstance().appVersion().toString()
            clientId = "EEBUOvQq7RRJBxJm"
            operatorToken = "249469694e7e17f335cf23e203dd64ba"
            loginType = "1"
            deviceType = "1"
            locale = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LANGUAGE)
            parPageLimit = 10
            latitude = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
            longitude = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
            ride_id = engagementID
        }
        viewModel.getRideDetails(params)
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeRideIssueState() {
        viewModel.rideIssueState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    val flag = result.data.flag ?: 0
                    when {
                        flag == 200 -> {
                            val data = result.data.data ?: emptyList()
                            val items = data.map { datum ->
                                FaqItemUi(
                                    supportId = datum.supportId ?: 0,
                                    text = datum.text ?: "",
                                    originalDatum = datum
                                )
                            }
                            uiState = uiState.copy(isLoading = false, faqItems = items)
                        }
                        flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            uiState = uiState.copy(isLoading = false)
                            com.inride.client.core.util.Utils.logoutUser(this, this)
                        }
                        flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                            uiState = uiState.copy(isLoading = false)
                            // Call standard method or toast depending on BaseActivity vs ComponentActivity
                            Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            uiState = uiState.copy(isLoading = false)
                            Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeRideDetailsState() {
        viewModel.rideDetailsState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    try {
                        val data = result.data.data
                        if (data?.last_message_on != null) {
                            ticketStatus = data.ticket_status
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                else -> { /* ignore */ }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FAQ ITEM CLICK HANDLER
    // ─────────────────────────────────────────────────────────────

    private fun handleFaqItemClick(faqItemUi: FaqItemUi) {
        val item = faqItemUi.originalDatum ?: return
        
        if (item.supportId == 6) {
            val intent = Intent(this, RideSuccessIssueSupportActivityNew::class.java).apply {
                putExtra("Issue", item.text)
                putExtra("description", item.items?.text ?: "")
                putExtra("phone", Preferences.get(this@SupportRideIssuesActivityNew, Preferences.USER_PHONE))
                putExtra("engagementID", engagementID)
                putExtra("rideCancel", "0")
                putExtra("supportID", item.items?.supportId?.toString() ?: "")
                putExtra("date", rideDetailModel?.date?.toString() ?: "")
            }
            startActivity(intent)
            overridePendingTransition(R.anim.right_in, R.anim.right_out)
        } else {
            val intent = Intent(this, SupportChatActivityNew::class.java).apply {
                putExtra("Issue", item.text)
                putExtra("support_id", item.supportId ?: 0)
                putExtra("engagementID", engagementID)
                putExtra("ticket_status", ticketStatus)
                putExtra("date", rideDetailModel?.date?.toString() ?: "")
            }
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.connectSocket(this)
        fetchRideDetails()
    }
}
