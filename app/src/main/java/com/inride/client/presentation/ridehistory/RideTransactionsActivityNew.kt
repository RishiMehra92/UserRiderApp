package com.inride.client.presentation.ridehistory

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
import com.inride.client.HomeUtil
import com.inride.client.Models.rideHistory.Datum
import com.inride.client.Models.rideHistory.RideHistoryModel
import com.inride.client.R
import com.inride.client.RideHistory.Detail.ScheduleRideDetailsActivity
import com.inride.client.RideHistory.RideDetail.RideDetailActivity
import com.inride.client.RideHistory.UpcomingRide
import com.inride.client.RideHistory.UpcomingRideResponse
import com.inride.client.Utils.MyApplication
import com.inride.client.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.activity.SessionExpiredActivity
import com.inride.client.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.receiver.MyReceiver
import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

/**
 * Compose version of RideTransactionsActivity (Hilt + Compose).
 * Replaces the Fragment-based tab architecture with Compose state.
 * Old RideTransactionsActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class RideTransactionsActivityNew : ComponentActivity() {

    private var uiState by mutableStateOf(RideTransactionsUiState())
    private var mReceiver: BroadcastReceiver? = null
    private lateinit var apiInterface: ApiInterface

    // Recent rides pagination
    private var recentPage = 1
    private var recentPageSize = 20
    private var recentLoading = false

    companion object {
        private const val TAG = "RideTransactionsNew"
    }

    // ─────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        // Check intent for initial tab ("2" = Schedule Rides)
        val type = intent.getStringExtra("type")
        val initialTab = if (type == "2") RideTab.SCHEDULE else RideTab.RECENT
        uiState = uiState.copy(selectedTab = initialTab)

        setContent {
            InRideTheme {
                RideTransactionsScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onTabSelected = { tab -> onTabSelected(tab) },
                    onRecentRideClick = { ride -> navigateToRideDetail(ride) },
                    onBookAgainClick = { ride -> handleBookAgain(ride) },
                    onLoadMoreClick = { loadMoreRecentRides() },
                    onGetRideClick = { navigateToHome() },
                    onReachEnd = { onRecentReachEnd() },
                    onScheduleRideClick = { ride -> navigateToScheduleDetail(ride) },
                    onDeleteScheduleClick = { /* Delete not implemented in old code */ }
                )
            }
        }

        // Fetch initial data based on selected tab
        if (initialTab == RideTab.RECENT) {
            fetchRecentRides(refresh = true)
        } else {
            fetchUpcomingRides()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    // ─────────────────────────────────────────────────────────
    // TAB SELECTION
    // ─────────────────────────────────────────────────────────

    private fun onTabSelected(tab: RideTab) {
        if (tab == uiState.selectedTab) return
        uiState = uiState.copy(selectedTab = tab)

        when (tab) {
            RideTab.RECENT -> {
                if (uiState.recentRideGroups.isEmpty()) {
                    recentPage = 1
                    recentPageSize = 20
                    uiState = uiState.copy(recentShowShimmer = true, recentShowEmpty = false)
                    fetchRecentRides(refresh = true)
                }
            }
            RideTab.SCHEDULE -> {
                if (uiState.scheduleRides.isEmpty()) {
                    uiState = uiState.copy(scheduleShowShimmer = true, scheduleShowEmpty = false)
                    fetchUpcomingRides()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    // RECENT RIDES API
    // ─────────────────────────────────────────────────────────

    private fun fetchRecentRides(refresh: Boolean) {
        if (!MyApplication.getInstance().isOnline) return
        recentLoading = true

        try {
            val request = RequestTransactionHistoryModel().apply {
                setAccessToken(Preferences.get(this@RideTransactionsActivityNew, Preferences.ACCESS_TOKEN))
                setAppVersion(MyApplication.getInstance().appVersion().toString())
                setClientId("EEBUOvQq7RRJBxJm")
                setOperatorToken("249469694e7e17f335cf23e203dd64ba")
                setLoginType("1")
                setDeviceType("1")
                setPage(recentPage)
                setLocale(Preferences.get(this@RideTransactionsActivityNew, Preferences.KEY_LANGUAGE))
                setParPageLimit(recentPageSize)
                setLatitude(
                    Preferences.get(this@RideTransactionsActivityNew, Preferences.KEY_LATITUDE)
                        .toDoubleOrNull() ?: 0.0
                )
                setLongitude(
                    Preferences.get(this@RideTransactionsActivityNew, Preferences.KEY_LONGITUDE)
                        .toDoubleOrNull() ?: 0.0
                )
            }

            val params = HashMap<String, String>()
            HomeUtil().putDefaultParams(params)

            apiInterface.getRecentRides(request).enqueue(object : Callback<RideHistoryModel> {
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
                            uiState = uiState.copy(
                                recentShowShimmer = false,
                                recentShowBottomProgress = false
                            )
                            recentLoading = false
                            updateRecentEmptyState()
                            return
                        }

                        val data = body.data
                        if (data != null && data.isNotEmpty()) {
                            val groups = mapRecentRideGroups(data as ArrayList<Datum>)
                            recentLoading = false
                            uiState = uiState.copy(
                                recentShowShimmer = false,
                                recentShowBottomProgress = false,
                                recentRideGroups = groups,
                                recentShowEmpty = false,
                                recentShowLoadMore = false
                            )
                        } else {
                            recentLoading = false
                            uiState = uiState.copy(
                                recentShowShimmer = false,
                                recentShowBottomProgress = false
                            )
                            updateRecentEmptyState()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        recentLoading = false
                        uiState = uiState.copy(
                            recentShowShimmer = false,
                            recentShowBottomProgress = false
                        )
                        updateRecentEmptyState()
                    }
                }

                override fun onFailure(call: Call<RideHistoryModel>, t: Throwable) {
                    t.printStackTrace()
                    recentLoading = false
                    uiState = uiState.copy(
                        recentShowShimmer = false,
                        recentShowBottomProgress = false
                    )
                    Toast.makeText(
                        this@RideTransactionsActivityNew,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                    updateRecentEmptyState()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            recentLoading = false
            uiState = uiState.copy(
                recentShowShimmer = false,
                recentShowBottomProgress = false
            )
            updateRecentEmptyState()
        }
    }

    private fun updateRecentEmptyState() {
        if (recentPage == 1 && uiState.recentRideGroups.isEmpty()) {
            uiState = uiState.copy(recentShowEmpty = true)
        }
    }

    private fun onRecentReachEnd() {
        if (recentLoading) return
        recentPageSize += 20
        uiState = uiState.copy(recentShowBottomProgress = true)
        fetchRecentRides(refresh = false)
    }

    private fun loadMoreRecentRides() {
        recentPage += 1
        fetchRecentRides(refresh = false)
    }

    // ─────────────────────────────────────────────────────────
    // UPCOMING / SCHEDULE RIDES API
    // ─────────────────────────────────────────────────────────

    private fun fetchUpcomingRides() {
        if (!MyApplication.getInstance().isOnline) return

        try {
            val request = RequestTransactionHistoryModel().apply {
                setAccessToken(Preferences.get(this@RideTransactionsActivityNew, Preferences.ACCESS_TOKEN))
                setAppVersion(MyApplication.getInstance().appVersion().toString())
                setClientId("EEBUOvQq7RRJBxJm")
                setOperatorToken("249469694e7e17f335cf23e203dd64ba")
                setLoginType("1")
                setDeviceType("1")
                setLocale(Preferences.get(this@RideTransactionsActivityNew, Preferences.KEY_LANGUAGE))
                setPage(1)
                setParPageLimit(30)
                setLatitude(
                    Preferences.get(this@RideTransactionsActivityNew, Preferences.KEY_LATITUDE)
                        .toDoubleOrNull() ?: 0.0
                )
                setLongitude(
                    Preferences.get(this@RideTransactionsActivityNew, Preferences.KEY_LONGITUDE)
                        .toDoubleOrNull() ?: 0.0
                )
            }

            apiInterface.upcomingRides(request).enqueue(object : Callback<UpcomingRideResponse> {
                override fun onResponse(
                    call: Call<UpcomingRideResponse>,
                    response: Response<UpcomingRideResponse>
                ) {
                    try {
                        val body = response.body() ?: run {
                            uiState = uiState.copy(
                                scheduleShowShimmer = false,
                                scheduleShowEmpty = true
                            )
                            return
                        }

                        val flag = body.flag

                        when {
                            flag == ApiResponseFlags.ACTION_COMPLETE.getOrdinal() -> {
                                val list = body.list
                                if (!list.isNullOrEmpty()) {
                                    val items = mapScheduleRides(list)
                                    uiState = uiState.copy(
                                        scheduleShowShimmer = false,
                                        scheduleRides = items,
                                        scheduleShowEmpty = false
                                    )
                                } else {
                                    uiState = uiState.copy(
                                        scheduleShowShimmer = false,
                                        scheduleShowEmpty = true
                                    )
                                }
                            }
                            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                logoutUser()
                            }
                            else -> {
                                uiState = uiState.copy(
                                    scheduleShowShimmer = false,
                                    scheduleShowEmpty = true
                                )
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        uiState = uiState.copy(
                            scheduleShowShimmer = false,
                            scheduleShowEmpty = true
                        )
                    }
                }

                override fun onFailure(call: Call<UpcomingRideResponse>, t: Throwable) {
                    t.printStackTrace()
                    uiState = uiState.copy(
                        scheduleShowShimmer = false,
                        scheduleShowEmpty = true
                    )
                    Toast.makeText(
                        this@RideTransactionsActivityNew,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            uiState = uiState.copy(
                scheduleShowShimmer = false,
                scheduleShowEmpty = true
            )
        }
    }

    // ─────────────────────────────────────────────────────────
    // MAPPING
    // ─────────────────────────────────────────────────────────

    private fun mapRecentRideGroups(data: ArrayList<Datum>): List<RecentRideGroupUi> {
        return data.map { datum ->
            val rides = datum.data?.map { rideInfo ->
                RecentRideItemUi(
                    engagementId = rideInfo.engagementId ?: 0,
                    dropAddress = rideInfo.dropLocationAddress ?: "",
                    pickupAddress = rideInfo.pickupLocationAddress ?: "",
                    dateText = rideInfo.dateV2 ?: "",
                    statusText = rideInfo.statusText ?: "",
                    amount = rideInfo.amount?.toString() ?: "",
                    currency = rideInfo.currency ?: "",
                    historyIconUrl = rideInfo.historyIcon ?: "",
                    status = rideInfo.status ?: 0,
                    dropLatitude = rideInfo.dropLatitude ?: 0.0,
                    dropLongitude = rideInfo.dropLongitude ?: 0.0,
                    opDropLatitude = rideInfo.op_drop_latitude ?: 0.0,
                    opDropLongitude = rideInfo.op_drop_longitude ?: 0.0
                )
            } ?: emptyList()

            RecentRideGroupUi(
                monthLabel = datum.key ?: "",
                rides = rides
            )
        }
    }

    private fun mapScheduleRides(list: List<UpcomingRide>): List<ScheduleRideItemUi> {
        return list.map { ride ->
            ScheduleRideItemUi(
                engagementId = ride.engagementId,
                pickupAddress = ride.pickUpAddress,
                destinationAddress = ride.destinationAddress,
                vehicleName = ride.vehicleName,
                scheduledIconUrl = ride.scheduledIcon,
                pickupTime = ride.pickUpTime,
                statusText = ride.status_text,
                rideStatus = ride.getRideStatus(),
                showDelete = ride.status_text == "Ride Scheduled",
                latitude = ride.latitude,
                longitude = ride.longitude,
                opDropLatitude = ride.op_drop_latitude,
                opDropLongitude = ride.op_drop_longitude,
                fare = ride.fare,
                driverName = ride.driver_name,
                vehicleNo = ride.vehicle_no,
                colorText = ride.color_text,
                phoneNo = ride.phone_no,
                brandText = ride.brand_text,
                modelText = ride.model_text,
                driverImage = ride.driver_image
            )
        }
    }

    // ─────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────

    private fun navigateToRideDetail(ride: RecentRideItemUi) {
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

    private fun handleBookAgain(ride: RecentRideItemUi) {
        Preferences.save(this, Preferences.KEY_DESTINATION_NAME, ride.dropAddress)
        Preferences.save(this, Preferences.KEY_SOURCE_NAME, ride.pickupAddress)

        val intent = Intent(this, HomeActivity::class.java).apply {
            putExtra("isFromBookAgain", true)
            if (ride.dropLatitude != 0.0) {
                putExtra("dropLatitude", ride.dropLatitude)
                putExtra("dropLongitude", ride.dropLongitude)
            } else {
                putExtra("dropLatitude", ride.opDropLatitude)
                putExtra("dropLongitude", ride.opDropLongitude)
            }
        }
        startActivity(intent)
    }

    private fun navigateToScheduleDetail(ride: ScheduleRideItemUi) {
        val intent = Intent(this, ScheduleRideDetailsActivity::class.java).apply {
            putExtra("pickup_id", ride.engagementId)
            putExtra("latitude", ride.latitude)
            putExtra("longitude", ride.longitude)
            putExtra("op_drop_latitude", ride.opDropLatitude)
            putExtra("op_drop_longitude", ride.opDropLongitude)
            putExtra("pickup_location_address", ride.pickupAddress)
            putExtra("drop_location_address", ride.pickupAddress)
            putExtra("pickup_time", ride.pickupTime)
            putExtra("vehical_type", ride.vehicleName)
            putExtra("status", ride.rideStatus)
            putExtra("fare", ride.fare)
            putExtra("driverName", ride.driverName)
            putExtra("vehicle_no", ride.vehicleNo)
            putExtra("color_text", ride.colorText)
            putExtra("phone_no", ride.phoneNo)
            putExtra("brand", ride.brandText)
            putExtra("model", ride.modelText)
            putExtra("dImage", ride.driverImage)
        }
        startActivity(intent)
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java).apply {
            putExtra("comesFrom", "ride")
        }
        startActivity(intent)
        finish()
    }

    // ─────────────────────────────────────────────────────────
    // LOGOUT
    // ─────────────────────────────────────────────────────────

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

    // ─────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────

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
