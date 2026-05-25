package com.inride.client.presentation.ticket

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.domain.models.Datum1
import com.inride.client.domain.models.TicketResponse
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.HomeUtil
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.supportchat.SupportChatActivity
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.inride.client.presentation.ticket.ui.TicketListScreen
import com.inride.client.presentation.ticket.ui.TicketListUiState
import com.inride.client.presentation.ticket.ui.TicketItemUi
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of TicketListActivity (Support Inbox screen).
 * Old TicketListActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class TicketListActivity : BaseComposeActivity() {

    private var uiState by mutableStateOf(TicketListUiState())
    private var mReceiver: BroadcastReceiver? = null
    private lateinit var apiInterface: ApiInterface

    companion object {
        private const val TAG = "TicketListActivity"
    }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        apiInterface = ApiClient.client.create(ApiInterface::class.java)

        setThemedContent {
                TicketListScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onTicketClick = { ticket -> navigateToChat(ticket) }
                )
            }

        fetchTickets()
    }

    override fun onResume() {
        super.onResume()
        // Refresh tickets when returning from chat (unread count may change)
        if (!uiState.isLoading) {
            fetchTickets()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    // ─────────────────────────────────────────────────────────────
    // API CALL
    // ─────────────────────────────────────────────────────────────

    private fun fetchTickets() {
        if (!MyApplication.getInstance().isOnline()) return

        uiState = uiState.copy(isLoading = true, isEmpty = false)

        try {
            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
            val coordinates = HomeUtil.getValidatedCurrentCoordinates(this) ?: run {
                uiState = uiState.copy(isLoading = false, isEmpty = true)
                return
            }

            val request = RequestTransactionHistoryModel().apply {
                setAccessToken(accessToken)
                appVersion = MyApplication.getInstance().appVersion().toString()
                clientId = "EEBUOvQq7RRJBxJm"
                operatorToken = "249469694e7e17f335cf23e203dd64ba"
                loginType = "0"
                deviceType = "1"
                page = 1
                locale = Preferences.get(this@TicketListActivity, Preferences.KEY_LANGUAGE)
                parPageLimit = 10
                latitude = coordinates.latitude.toDouble()
                setLongitude(coordinates.longitude.toDouble())
            }

            apiInterface.getTicket(request).enqueue(object : Callback<TicketResponse> {
                override fun onResponse(
                    call: Call<TicketResponse>,
                    response: Response<TicketResponse>
                ) {
                    try {
                        if (response.code() == 401 || response.code() == 101) {
                            logoutUser()
                            return
                        }

                        val body = response.body()
                        if (body != null && body.flag == 200) {
                            val data = body.data
                            if (!data.isNullOrEmpty()) {
                                val tickets = mapTickets(data)
                                uiState = uiState.copy(
                                    isLoading = false,
                                    tickets = tickets,
                                    isEmpty = false
                                )
                            } else {
                                uiState = uiState.copy(
                                    isLoading = false,
                                    tickets = emptyList(),
                                    isEmpty = true
                                )
                            }
                        } else {
                            uiState = uiState.copy(isLoading = false, isEmpty = true)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        uiState = uiState.copy(isLoading = false)
                    }
                }

                override fun onFailure(call: Call<TicketResponse>, t: Throwable) {
                    t.printStackTrace()
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(
                        this@TicketListActivity,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            uiState = uiState.copy(isLoading = false)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MAPPING
    // ─────────────────────────────────────────────────────────────

    private fun mapTickets(data: List<Datum1>): List<TicketItemUi> {
        return data.map { datum ->
            TicketItemUi(
                supportId = datum.supportId ?: 0,
                engagementId = datum.engagementId ?: 0,
                subject = datum.subject ?: "",
                title = "${getString(R.string.team_inride)} #${datum.engagementId ?: 0}",
                lastMessage = datum.message ?: "",
                isVoiceNote = datum.message_type == "2",
                status = mapTicketStatus(datum.ticket_status),
                time = formatTicketTime(datum.last_message_on),
                unreadCount = datum.un_read_message ?: 0,
                ticketStatus = datum.ticket_status ?: 0
            )
        }
    }

    private fun mapTicketStatus(ticketStatus: Int?): String {
        return when (ticketStatus) {
            1 -> getString(R.string.closed)
            else -> getString(R.string.pending)
        }
    }

    private fun formatTicketTime(dateStr: String?): String {
        if (dateStr.isNullOrEmpty()) return ""
        return try {
            val formats = listOf(
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd'T'HH:mm:ss"
            )
            var parsedDate: java.util.Date? = null
            for (fmt in formats) {
                try {
                    val sdf = SimpleDateFormat(fmt, Locale.ENGLISH)
                    if (fmt.contains("'Z'")) {
                        sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
                    }
                    parsedDate = sdf.parse(dateStr)
                    if (parsedDate != null) break
                } catch (_: Exception) {}
            }
            if (parsedDate == null) return dateStr
            val outFormat = SimpleDateFormat("d MMM yyyy h:mma", Locale.ENGLISH)
            outFormat.format(parsedDate)
        } catch (e: Exception) {
            dateStr
        }
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────

    private fun navigateToChat(ticket: TicketItemUi) {
        try {
            val intent = Intent(this, SupportChatActivity::class.java).apply {
                putExtra("Issue", ticket.subject)
                putExtra("support_id", ticket.supportId)
                putExtra("engagementID", ticket.engagementId.toString())
                putExtra("ticket_status", ticket.ticketStatus)
                putExtra("supportID", ticket.supportId.toString())
                putExtra("date", ticket.time)
                putExtra("is_from_side_menu", true)
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // LOGOUT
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
    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
