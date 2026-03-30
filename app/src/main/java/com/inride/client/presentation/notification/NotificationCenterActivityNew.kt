package com.inride.client.presentation.notification

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.Gson
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.activity.NotificationImageActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.data.remote.response.notification.NotificationModel
import com.inride.client.data.remote.response.notification.Push
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import com.inride.client.presentation.notification.ui.NotificationCenterScreen
import com.inride.client.presentation.notification.ui.NotificationCenterUiState
import com.inride.client.presentation.notification.ui.NotificationSection
import com.inride.client.presentation.notification.ui.NotificationItem
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of NotificationCenterActivity (Hilt + Compose).
 * Old NotificationCenterActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class NotificationCenterActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(NotificationCenterUiState())

    private var mReceiver: BroadcastReceiver? = null
    private var notificationList: ArrayList<Push> = arrayListOf()
    private var pageSize = 1
    private var loading = true
    private var hasMoreData = true

    companion object {
        private const val TAG = "NotificationCenterNew"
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

        setContent {
            InRideTheme {
                NotificationCenterScreen(
                    uiState = uiState,
                    onBackClick = {
                        finish()
                        @Suppress("DEPRECATION")
                        overridePendingTransition(R.anim.left_in, R.anim.left_out)
                    },
                    onNotificationClick = { item ->
                        val intent = Intent(this, NotificationImageActivityNew::class.java).apply {
                            putExtra("imageUrl", item.notificationImageUrl)
                            putExtra("title", item.title)
                            putExtra("desc", item.message)
                        }
                        startActivity(intent)
                    },
                    onLoadMore = { loadMoreIfNeeded() }
                )
            }
        }

        // Initial load
        getNotificationInboxApi(refresh = true)
        uiState = uiState.copy(isLoading = true)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
    }

    // ─────────────────────────────────────────────────────────────
    // API CALL (mirrors old getNotificationInboxApi)
    // ─────────────────────────────────────────────────────────────

    private fun getNotificationInboxApi(refresh: Boolean) {
        try {
            if (!MyApplication.getInstance().isOnline()) {
                Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                uiState = uiState.copy(isLoading = false)
                return
            }

            val params = HashMap<String, String>().apply {
                put(Constants.KEY_ACCESS_TOKEN, Preferences.get(this@NotificationCenterActivityNew, Preferences.ACCESS_TOKEN))
                put("par_page_limit", "10")
                put("page", "$pageSize")
                HomeUtil().putDefaultParams(this)
            }
            Log.i(TAG, "getNotificationInboxApi: params=$params")

            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            apiInterface.notificationInbox(params).enqueue(object : Callback<NotificationModel> {
                override fun onResponse(call: Call<NotificationModel>, response: Response<NotificationModel>) {
                    try {
                        val body = response.body() ?: return
                        val successResponse = Gson().toJson(body)
                        Log.i(TAG, "response: $successResponse")

                        uiState = uiState.copy(isLoading = false, isLoadingMore = false)

                        when {
                            body.flag == ApiResponseFlags.ACTION_RIDE.getOrdinal() -> {
                                val pushes = body.pushes
                                if (!pushes.isNullOrEmpty() && pushes.size > 0) {
                                    loading = true
                                    hasMoreData = true

                                    if (refresh) {
                                        notificationList.clear()
                                    }

                                    // Merge logic from old adapter
                                    mergePushes(pushes)
                                    refreshComposeState()
                                } else {
                                    hasMoreData = false
                                    loading = false
                                    if (refresh) {
                                        notificationList.clear()
                                        refreshComposeState()
                                    }
                                }

                                uiState = uiState.copy(
                                    showEmpty = notificationList.isEmpty()
                                )
                            }
                            body.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            body.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                Utils.logoutUser(this@NotificationCenterActivityNew, this@NotificationCenterActivityNew)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<NotificationModel>, t: Throwable) {
                    t.printStackTrace()
                    loading = false
                    uiState = uiState.copy(isLoading = false, isLoadingMore = false)
                    Toast.makeText(
                        this@NotificationCenterActivityNew,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            uiState = uiState.copy(isLoading = false, isLoadingMore = false)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MERGE (mirrors old NotificationHeadingAdapter.setList logic)
    // ─────────────────────────────────────────────────────────────

    private fun mergePushes(newPushes: List<Push>) {
        if (notificationList.isNotEmpty()) {
            val lastKey = notificationList.last().key
            for (push in newPushes) {
                if (push.key.equals(lastKey, ignoreCase = true)) {
                    // Same date group — merge data items
                    notificationList.last().data?.addAll(push.data ?: emptyList())
                } else {
                    notificationList.add(push)
                }
            }
        } else {
            notificationList.addAll(newPushes)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // COMPOSE STATE REFRESH
    // ─────────────────────────────────────────────────────────────

    private fun refreshComposeState() {
        val sections = notificationList.map { push ->
            NotificationSection(
                dateKey = push.key ?: "",
                items = (push.data ?: emptyList()).map { datum ->
                    NotificationItem(
                        notificationId = datum.notificationId ?: 0,
                        title = datum.title ?: "",
                        message = datum.message ?: "",
                        imageUrl = datum.image ?: "",
                        notificationImageUrl = datum.notification_image ?: ""
                    )
                }
            )
        }
        uiState = uiState.copy(
            sections = sections,
            showEmpty = sections.isEmpty()
        )
    }

    // ─────────────────────────────────────────────────────────────
    // PAGINATION (called from Compose LazyColumn end-of-list)
    // ─────────────────────────────────────────────────────────────

    // Note: For pagination, the old code used RecyclerView.OnScrollListener.
    // In Compose, we can detect end-of-list via LazyListState. For simplicity,
    // we expose a public method and keep the same logic.

    fun loadMoreIfNeeded() {
        if (loading && hasMoreData) {
            loading = false
            pageSize++
            uiState = uiState.copy(isLoadingMore = true)
            getNotificationInboxApi(refresh = false)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // PUBLIC METHODS (for Java compat)
    // ─────────────────────────────────────────────────────────────

    fun performBackPressed() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    fun updateListData() {
        uiState = uiState.copy(showEmpty = notificationList.isEmpty())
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
