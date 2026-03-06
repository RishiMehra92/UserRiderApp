package com.inride.client.presentation.startbid

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentContainerView
import coil.compose.AsyncImage
import com.arsy.maps_library.MapRipple
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.HomeUtil
import com.inride.client.LocaleHelper
import com.inride.client.Models.EngagementStatus
import com.inride.client.Models.RideResponse.LastEngagementInfo
import com.inride.client.Models.RideResponse.RideStatusResponse
import com.inride.client.Models.startbid.RideRequestDriverList
import com.inride.client.Models.verifyOTP.ActiveBid
import com.inride.client.Models.verifyOTP.MORE_OFFER
import com.inride.client.Models.verifyOTP.MapPriority
import com.inride.client.Models.verifyOTP.UserCurrentStatus
import com.inride.client.R
import com.inride.client.Utils.EncryptionUtils
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.Utils
import com.inride.client.activity.ArrvingDriverActivity
import com.inride.client.activity.SessionExpiredActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.fcm.GCMIntentService
import com.inride.client.fcm.NotificationConstant.KEY_FLAG
import com.inride.client.fcm.NotificationConstant.KEY_MESSAGE
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.receiver.MyInternetReceiver
import com.inride.client.interfacee.Internetchange
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.socketcode.CustomerRequestSocket
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.util.Timer
import java.util.TimerTask

/**
 * Compose-based replacement for StartBidActivity.
 * Uses MVVM + Hilt + Compose with PoppinsText / PoppinsButton custom widgets.
 * Old StartBidActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class StartBidActivityNew : AppCompatActivity(), OnMapReadyCallback, Internetchange {

    private val viewModel: StartBidViewModel by viewModels()

    // ── Google Map state (kept imperative — Compose does not own the map) ──
    private var mMap: GoogleMap? = null
    private var mapRipple: MapRipple? = null
    private var pathToDropLocationPolyline: Polyline? = null
    private var builder: LatLngBounds.Builder? = null
    private val markersCustomers = mutableListOf<Marker>()

    // ── Ride / location data ──
    private var sourceLatitude = 0.0
    private var sourceLongitude = 0.0
    private var destinationLatitude = 0.0
    private var destinationLongitude = 0.0
    private var destinationName = ""
    private var distanceValue = ""
    private var sourceName = ""
    private var currency = ""
    private var regionId = 0
    private var customerVat = 0
    private var sessionId = 0
    private var sessionStarted = 0
    private var isFromFindDriver = false
    private var promoToApply = "-1"
    private var promoApplied = "0"
    private var rideTime: String? = null
    private var driverEta: String? = null
    private var mainFare = ""
    private var biddingStructure = ""
    private var slotMatched = -1
    private var slotHour: String? = null
    private var userCurrentStatus: UserCurrentStatus? = null
    private var activeBid: ArrayList<ActiveBid> = arrayListOf()

    // ── Timer fields ──
    private var timerDriver: Timer? = null
    private var driverTimerTaskETA: TimerTask? = null
    private var initialTimer = 0
    private var checkDriveStatusTimer: Timer? = null
    private var checkDriveStatusTimerTask: TimerTask? = null

    // ── Compose-observable state (set imperatively, read by Composables) ──
    private var enteredAmount by mutableDoubleStateOf(0.0)
    private var minFare by mutableDoubleStateOf(0.0)
    private var maxFare by mutableDoubleStateOf(0.0)
    private var fareInterval by mutableDoubleStateOf(0.0)

    private var isRaiseFareLoading by mutableStateOf(false)
    private var isCancelLoading by mutableStateOf(false)
    private var toastMessage by mutableStateOf<String?>(null)

    // Driver list dialog state
    private var showDriverListDialog by mutableStateOf(false)
    private val driverList = mutableStateListOf<RideRequestDriverList>()
    private var countdownSeconds by mutableIntStateOf(0)
    private var showFarePanel by mutableStateOf(true)

    // More offers dialog state
    private var showMoreOffersDialog by mutableStateOf(false)
    private var moreOfferTexts by mutableStateOf<MORE_OFFER?>(null)

    // Cancel confirmation dialog state
    private var showCancelConfirmDialog by mutableStateOf(false)
    private var isCancelConfirmLoading by mutableStateOf(false)

    // BroadcastReceiver
    private var mReceiver: BroadcastReceiver? = null

    // ════════════════════════════════════════════════════════════════
    // onCreate
    // ════════════════════════════════════════════════════════════════
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mReceiver = MyInternetReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        parseIntentOrSession()
        observeViewModelStates()

        Handler(Looper.getMainLooper()).postDelayed({ Utils.hideKeyboard(this) }, 200)

        setContent {
            InRideTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = InRideColors.White) {
                    StartBidScreen()
                }
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Lifecycle & EventBus
    // ════════════════════════════════════════════════════════════════
    override fun onStart() {
        super.onStart()
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        val blackListApi = Preferences.get(this, Preferences.KEY_BLACKLIST_API) ?: ""
        if (blackListApi.contains("isIn_ride")) {
            checkDriveStatusTimerStart()
        }
    }

    override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION.socketRequestManager.connectSocket(this)
        callApiLoginAccessToken()
    }

    override fun onPause() {
        super.onPause()
        MyApplication.REF_SMART_APPLICATION.socketRequestManager.disconnectSocket()
    }

    override fun onStop() {
        super.onStop()
        cancelDriveStatusTimer()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        cancelDriverETATime()
        showDriverListDialog = false
        showMoreOffersDialog = false
        try { unregisterReceiver(mReceiver) } catch (_: Exception) {}
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Prevent back unless explicitly allowed
    }

    override fun onInternetStateChange(status: Boolean?) {
        // Optionally react to internet changes
    }

    // ════════════════════════════════════════════════════════════════
    // Parse intent extras or restore session
    // ════════════════════════════════════════════════════════════════
    private fun parseIntentOrSession() {
        val lastSessionData = Preferences.get(this, Preferences.LAST_SESSION_DATA) ?: ""

        if (lastSessionData.isNotEmpty()) {
            val gson = GsonBuilder().create()
            userCurrentStatus = gson.fromJson(lastSessionData, object : TypeToken<UserCurrentStatus>() {}.type)

            userCurrentStatus?.let { ucs ->
                sourceLatitude = ucs.latitude
                sourceLongitude = ucs.longitude
                destinationLatitude = ucs.opDropLatitude
                destinationLongitude = ucs.opDropLongitude
                destinationName = ucs.dropLocationAddress ?: ""
                sourceName = ucs.pickupLocationAddress ?: ""
                distanceValue = "10"
                sessionId = ucs.sessionId ?: 0
                currency = ucs.currency ?: ""
                enteredAmount = ucs.finalSettledFare ?: 0.0
                minFare = ucs.min_fare ?: 0.0
                maxFare = ucs.max_fare ?: 0.0
                fareInterval = ucs.fare_interval ?: 0.0
                regionId = ucs.regionId ?: 0
                customerVat = ucs.customer_vat ?: 0
                mainFare = "${ucs.finalSettledFare ?: 0.0}"
                sessionStarted = ucs.sessionStarted ?: 0
                activeBid = ArrayList(ucs.activeBids.orEmpty())

                val timerStr = Preferences.get(this, Preferences.SESSION_TIMER) ?: "0"
                initialTimer = timerStr.toIntOrNull() ?: 0
                if (sessionStarted < initialTimer) {
                    countdownSeconds = initialTimer - sessionStarted
                }

                if (ucs.flag == 402) {
                    extractSlotInfo(ucs)
                    showMoreOffersDialogWithType("1")
                } else if (sessionStarted > initialTimer) {
                    extractSlotInfo(ucs)
                    showMoreOffersDialogWithType("2")
                } else if (ucs.flag == 105) {
                    parseActiveBidsFromIntent()
                    showDriverListDialog = true
                    showFarePanel = false
                    startDriverCountdownTimer()
                }
            }
        } else {
            sourceLatitude = intent.getDoubleExtra("latitude", 0.0)
            sourceLongitude = intent.getDoubleExtra("longitude", 0.0)
            destinationLatitude = intent.getDoubleExtra("op_drop_latitude", 0.0)
            destinationLongitude = intent.getDoubleExtra("op_drop_longitude", 0.0)
            destinationName = intent.getStringExtra("drop_location_address") ?: ""
            sourceName = intent.getStringExtra("pickup_location_address") ?: ""
            distanceValue = intent.getStringExtra("ride_distance") ?: ""
            currency = intent.getStringExtra("currency") ?: ""
            enteredAmount = intent.getDoubleExtra("enteredAmount", 0.0)
            minFare = intent.getDoubleExtra("minFare", 0.0)
            maxFare = intent.getDoubleExtra("maxFare", 0.0)
            fareInterval = intent.getDoubleExtra("fare_interval", 0.0)
            regionId = intent.getIntExtra("region_id", 0)
            customerVat = intent.getIntExtra("customer_vat", 0)
            isFromFindDriver = intent.getBooleanExtra("isFromFindDriver", false)
            rideTime = intent.getStringExtra("ride_time")
            driverEta = intent.getStringExtra("driver_eta_time")
            mainFare = intent.getStringExtra("mainFare") ?: ""
            promoToApply = intent.getStringExtra("promo_to_apply") ?: "-1"
            slotMatched = intent.getIntExtra("slot_matched", -1)
            slotHour = intent.getStringExtra("slot_hour")
            promoApplied = intent.getStringExtra("promo_applied") ?: "0"
            biddingStructure = intent.getStringExtra("bidding_structure") ?: ""

            Preferences.save(this, Preferences.DRIVER_ETA, rideTime ?: "")
            Preferences.save(this, Preferences.RIDE_TIME, driverEta ?: "")

            val timerStr = Preferences.get(this, Preferences.SESSION_TIMER) ?: "0"
            initialTimer = timerStr.toIntOrNull() ?: 0
            countdownSeconds = initialTimer

            if (isFromFindDriver) {
                sessionId = intent.getIntExtra("sessionId", 0)
                showDriverListDialog = true
                showFarePanel = false
                startDriverCountdownTimer()
            }
        }

        filterPolylineData()
    }

    private fun extractSlotInfo(ucs: UserCurrentStatus) {
        if (ucs.slot_hour != null && ucs.slot_hour != 0.0) {
            slotHour = ucs.slot_hour.toString()
            slotMatched = ucs.slot_matched ?: -1
        }
    }

    private fun parseActiveBidsFromIntent() {
        if (intent.getBooleanExtra("fromStartBid", false) && intent.getStringExtra("messageJson") != null) {
            try {
                val jObj = JSONObject(intent.getStringExtra("messageJson")!!)
                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
                    driverList.add(parseDriverFromJson(jObj))
                }
            } catch (e: Exception) {
                Log.e("StartBidNew", "Parse messageJson", e)
            }
        } else if (activeBid.isNotEmpty()) {
            for (bid in activeBid) {
                try {
                    val jObj = JSONObject(bid.notificationLog ?: continue)
                    if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
                        val driver = parseDriverFromJson(jObj)
                        driver.driverTimer = bid.sessionStarted ?: driver.driverTimer
                        driverList.add(driver)
                    }
                } catch (e: Exception) {
                    Log.e("StartBidNew", "Parse activeBid", e)
                }
            }
        }
    }

    private fun parseDriverFromJson(jObj: JSONObject): RideRequestDriverList {
        val driver = RideRequestDriverList()
        driver.driverFare = jObj.optDouble("driver_fare", 0.0)
        driver.driverImage = jObj.optString("driver_image", "")
        driver.driverName = jObj.optString("driver_name", "")
        driver.pickupDistance = jObj.optString("farFrom_pickup_distance", "")
        driver.pickupTime = jObj.optString("farFrom_pickup_time", "")
        driver.driverTimer = jObj.optInt("driverTimer", 0)
        driver.driverActualTimer = jObj.optInt("driverTimer", 0)
        driver.model = jObj.optString("model", "")
        driver.brand = jObj.optString("brand", "")
        driver.rating = jObj.optDouble("rating", 0.0)
        driver.driverID = jObj.optLong("driver_id", 0)
        driver.provider_name = jObj.optString("provider_name", "")
        driver.year = jObj.optInt("year", 0)
        driver.total_ride_taken = jObj.optInt("total_ride_taken", 0)
        if (driver.driverFare == enteredAmount || driver.driverFare < enteredAmount) {
            driver.isSamePrice = true
        }
        return driver
    }

    // ════════════════════════════════════════════════════════════════
    // Observe ViewModel states imperatively (matching project pattern)
    // ════════════════════════════════════════════════════════════════
    private fun observeViewModelStates() {
        // ── Start Bid ──
        viewModel.startBidState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> isRaiseFareLoading = true
                is BaseResult.Success -> {
                    isRaiseFareLoading = false
                    try {
                        val jObj = JSONObject(result.data.toString())
                        val flag = jObj.getInt("flag")
                        when {
                            flag == 200 -> {
                                timerDriver = Timer()
                                countdownSeconds = initialTimer
                                showDriverListDialog = true
                                showFarePanel = false
                                startDriverCountdownTimer()
                            }
                            flag == 426 -> {
                                Toast.makeText(this, jObj.getString("message"), Toast.LENGTH_SHORT).show()
                            }
                            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                Utils.logoutUser(this, this)
                            }
                            flag == 603 -> logoutUser()
                            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("StartBidNew", "startBid parse", e)
                    }
                }
                is BaseResult.Error -> {
                    isRaiseFareLoading = false
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            }
        }

        // ── Cancel Bid ──
        viewModel.cancelBidState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> isCancelLoading = true
                is BaseResult.Success -> {
                    isCancelLoading = false
                    isCancelConfirmLoading = false
                    cancelDriverETATime()
                    Preferences.save(this, Preferences.LAST_SESSION_DATA, "")
                    showDriverListDialog = false
                    showMoreOffersDialog = false
                    showCancelConfirmDialog = false
                    try {
                        val jObj = JSONObject(result.data.toString())
                        val flag = jObj.getInt("flag")
                        when {
                            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                Utils.logoutUser(this, this)
                            }
                            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (_: Exception) {}
                    finish()
                }
                is BaseResult.Error -> {
                    isCancelLoading = false
                    isCancelConfirmLoading = false
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            }
        }

        // ── Accept Driver ──
        viewModel.acceptDriverState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    try {
                        val jObj = JSONObject(result.data.toString())
                        val flag = jObj.getInt("flag")
                        when {
                            flag == 200 -> callApiLoginAccessToken()
                            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                Utils.logoutUser(this, this)
                            }
                            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("StartBidNew", "acceptDriver parse", e)
                    }
                }
                is BaseResult.Error -> {
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        // ── Decline Driver ──
        viewModel.declineDriverState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    try {
                        val jObj = JSONObject(result.data.toString())
                        val flag = jObj.getInt("flag")
                        when {
                            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                Utils.logoutUser(this, this)
                            }
                            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (_: Exception) {}
                }
                is BaseResult.Error -> {
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        // ── User Status (getUserCurrentStatus) ──
        viewModel.userStatusState.observe(this) { result ->
            if (result is BaseResult.Success) {
                handleUserStatusResponse(result.data)
            }
        }

        // ── isInRide ──
        viewModel.isInRideState.observe(this) { result ->
            if (result is BaseResult.Success) {
                try {
                    val response = result.data
                    when {
                        response.flag == 200 -> {
                            if (response.data?.isInRide == true) {
                                callApiLoginAccessToken()
                            }
                        }
                        response.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        response.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            Utils.logoutUser(this, this)
                            cancelDriverETATime()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("StartBidNew", "isInRide", e)
                }
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Google Map callback
    // ════════════════════════════════════════════════════════════════
    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap?.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_json))
        val currentLocation = LatLng(sourceLatitude, sourceLongitude)
        mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16f))

        val timeRide = Preferences.get(this, Preferences.DRIVER_ETA) ?: ""
        val driverETAVal = Preferences.get(this, Preferences.RIDE_TIME) ?: ""

        addCustomerMarker(addCustomerPointB(LatLng(destinationLatitude, destinationLongitude), timeRide))
        addCustomerMarker(addCustomerPointA(LatLng(sourceLatitude, sourceLongitude), driverETAVal))
    }

    private fun addCustomerPointB(latLng: LatLng, time: String): Marker? {
        val options = MarkerOptions()
            .title("End")
            .position(latLng)
            .zIndex(2.0f)
            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET))
        return mMap?.addMarker(options)
    }

    private fun addCustomerPointA(latLng: LatLng, time: String): Marker? {
        val options = MarkerOptions()
            .title("Pickup location")
            .position(latLng)
            .zIndex(2.0f)
            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ROSE))
        return mMap?.addMarker(options)
    }

    private fun addCustomerMarker(marker: Marker?) {
        marker?.let { markersCustomers.add(it) }
    }

    private fun setMapRipple() {
        mapRipple?.stopRippleMapAnimation()
        val currentLocation = LatLng(sourceLatitude, sourceLongitude)
        mMap?.let { map ->
            mapRipple = MapRipple(map, currentLocation, this).apply {
                withNumberOfRipples(2)
                withFillColor(getColor(R.color.light_blue))
                withStrokeColor(getColor(R.color.light_blue))
                withStrokewidth(1)
                withDistance(500.0)
                withRippleDuration(8000)
                withTransparency(0.5f)
                startRippleMapAnimation()
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // EventBus socket handlers
    // ════════════════════════════════════════════════════════════════
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: CustomerRequestSocket) {
        Log.d("StartBidNew-Socket", data.message ?: "")
        try {
            val jObj = JSONObject(data.message ?: return)

            // Flag 301 — new driver bid
            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
                try { MediaPlayer.create(this, R.raw.clientnotification)?.start() } catch (_: Exception) {}
                val driverId = jObj.optInt("driver_id", -1)
                val alreadyExists = driverList.any { it.driverID == driverId.toLong() }
                if (!alreadyExists) {
                    val driver = parseDriverFromJson(jObj)
                    driverList.add(driver)
                }
            }

            // Flag 5 — ride accepted by system
            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 5) {
                GCMIntentService.notificationForAcceptedRide(this, jObj.optString("title"), jObj.optString("message"))
                val gson = Gson()
                val lastEngagementInfo = gson.fromJson(data.message, LastEngagementInfo::class.java)
                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status
                ) {
                    cancelDriverETATime()
                    Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, data.message ?: "")
                    val i = Intent(this, ArrvingDriverActivity::class.java)
                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(i)
                }
            }

            // Flag 317 — status change
            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 317) {
                callApiLoginAccessToken()
            }
        } catch (e: Exception) {
            Log.e("StartBidNew", "onEvent socket", e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: Map<*, *>) {
        Log.d("StartBidNew-Map", "$data")
        try {
            val message = data[KEY_MESSAGE]?.toString() ?: return
            val jObj = JSONObject(message)
            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
                GCMIntentService.startRing(this, 1)
                val driver = parseDriverFromJson(jObj)
                driverList.add(driver)
            }
        } catch (e: Exception) {
            Log.e("StartBidNew", "onEvent map", e)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Timer for driver countdown
    // ════════════════════════════════════════════════════════════════
    private fun startDriverCountdownTimer() {
        cancelDriverETATime()
        timerDriver = Timer()
        driverTimerTaskETA = object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    if (driverList.isEmpty()) {
                        countdownSeconds -= 1
                        if (countdownSeconds <= 0) {
                            clearAllNotifications()
                            cancelDriverETATime()
                            showDriverListDialog = false
                            showMoreOffersDialogWithType("3")
                        }
                    } else {
                        // Decrement each driver's timer
                        val iterator = driverList.listIterator()
                        while (iterator.hasNext()) {
                            val driver = iterator.next()
                            val newTimer = driver.driverTimer - 1
                            driver.driverTimer = newTimer
                            if (newTimer < 0) {
                                clearNotification(driver.driverID)
                                iterator.remove()
                            }
                        }
                        // Force recomposition by reassigning list
                        val snapshot = ArrayList(driverList)
                        driverList.clear()
                        driverList.addAll(snapshot)
                    }
                }
            }
        }
        timerDriver?.scheduleAtFixedRate(driverTimerTaskETA, 1000, 1000)
    }

    private fun cancelDriverETATime() {
        try {
            driverTimerTaskETA?.cancel()
            driverTimerTaskETA = null
            timerDriver?.cancel()
            timerDriver?.purge()
            timerDriver = null
        } catch (_: Exception) {}
    }

    // ════════════════════════════════════════════════════════════════
    // Drive status check timer (isInRide polling)
    // ════════════════════════════════════════════════════════════════
    private fun checkDriveStatusTimerStart() {
        val timerStr = Preferences.get(this, Preferences.KEY_CUSTOMER_LOCATION_TIMER) ?: "30000"
        val interval = timerStr.toLongOrNull() ?: 30000L
        try {
            checkDriveStatusTimer = Timer()
            checkDriveStatusTimerTask = object : TimerTask() {
                override fun run() {
                    try { callCheckStatus() } catch (e: Exception) { Log.e("StartBidNew", "checkStatus", e) }
                }
            }
            checkDriveStatusTimer?.scheduleAtFixedRate(checkDriveStatusTimerTask, interval, interval)
        } catch (_: Exception) {}
    }

    private fun cancelDriveStatusTimer() {
        try {
            checkDriveStatusTimerTask?.cancel()
            checkDriveStatusTimerTask = null
            checkDriveStatusTimer?.cancel()
            checkDriveStatusTimer?.purge()
            checkDriveStatusTimer = null
        } catch (_: Exception) {}
    }

    // ════════════════════════════════════════════════════════════════
    // API Calls — delegate to ViewModel
    // ════════════════════════════════════════════════════════════════
    private fun callApiStartBid() {
        if (!MyApplication.getInstance().isOnline) {
            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            return
        }
        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        params["drop_location_address"] = destinationName
        params["ride_distance"] = distanceValue
        params["latitude"] = "$sourceLatitude"
        params["op_drop_latitude"] = "$destinationLatitude"
        params["pickup_location_address"] = sourceName
        params["promo_to_apply"] = promoToApply
        params["promo_applied"] = promoApplied
        params["ride_time"] = "20"
        params["op_drop_longitude"] = "$destinationLongitude"
        params["longitude"] = "$sourceLongitude"
        params["region_id"] = "$regionId"
        params["customer_vat"] = "$customerVat"
        params["session_id"] = "$sessionId"
        if (!slotHour.isNullOrEmpty()) {
            params["slot_matched"] = "$slotMatched"
            params["slot_hour"] = slotHour ?: ""
        }
        params["fare"] = "$enteredAmount"
        params["customer_base_fare"] = mainFare
        params["current_latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["current_longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        params["payment_preference"] = Preferences.get(this, Preferences.KEY_PAYMENT_PREFERENCE) ?: ""
        if (biddingStructure.isNotEmpty()) params["bidding_structure"] = biddingStructure

        val shortPickup = Preferences.get(this, Preferences.KEY_SOURCE_NAME_SHORT) ?: ""
        params["short_picup_address"] = shortPickup.ifEmpty { Preferences.get(this, Preferences.KEY_SOURCE_NAME) ?: "" }
        val shortDrop = Preferences.get(this, Preferences.KEY_DESTINATION_NAME_SHORT) ?: ""
        params["short_drop_address"] = shortDrop.ifEmpty { Preferences.get(this, Preferences.KEY_DESTINATION_NAME) ?: "" }

        HomeUtil().putDefaultParams(params)
        viewModel.startBid(params)
    }

    fun callAcceptRide(driverId: Long, fare: Double) {
        clearAllNotifications()
        showMoreOffersDialog = false
        if (!MyApplication.getInstance().isOnline) return
        val params = buildCommonBidParams()
        params["fare"] = "$fare"
        params["driver_id"] = "$driverId"
        HomeUtil().putDefaultParams(params)
        viewModel.acceptDriver(params)
    }

    fun callDeclinedApi(driverId: Long, fare: Double) {
        clearNotification(driverId)
        if (!MyApplication.getInstance().isOnline) return
        val params = buildCommonBidParams()
        params["fare"] = "$enteredAmount"
        params["customer_base_fare"] = mainFare
        params["last_fare"] = "$fare"
        params["driver_id"] = "$driverId"
        HomeUtil().putDefaultParams(params)
        viewModel.declineDriver(params)
    }

    private fun callCancelRequest() {
        clearAllNotifications()
        if (!MyApplication.getInstance().isOnline) return
        val params = HashMap<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        params["login_type"] = "0"
        params["session_id"] = "$sessionId"
        params["cancellation_reasons"] = "changed the plan"
        HomeUtil().putDefaultParams(params)
        viewModel.cancelBid(params)
    }

    private fun callCancelRequestMissed() {
        clearAllNotifications()
        if (!MyApplication.getInstance().isOnline) return
        val params = HashMap<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        params["login_type"] = "0"
        params["is_missed"] = "true"
        params["session_id"] = "$sessionId"
        params["cancellation_reasons"] = "changed the plan"
        HomeUtil().putDefaultParams(params)
        viewModel.cancelBidMissed(params)
    }

    private fun callApiLoginAccessToken() {
        if (!MyApplication.getInstance().isOnline) return
        val params = HashMap<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["country"] = MyApplication.getInstance().country()
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        params["login_type"] = "0"
        HomeUtil().putDefaultParams(params)
        viewModel.getUserCurrentStatus(params)
    }

    private fun callCheckStatus() {
        if (!MyApplication.getInstance().isOnline) return
        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        HomeUtil().putDefaultParams(params)
        viewModel.isInRide(params)
    }

    private fun buildCommonBidParams(): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        params["drop_location_address"] = destinationName
        params["ride_distance"] = distanceValue
        params["latitude"] = "$sourceLatitude"
        params["op_drop_latitude"] = "$destinationLatitude"
        params["pickup_location_address"] = sourceName
        params["promo_to_apply"] = promoToApply
        params["promo_applied"] = promoApplied
        params["ride_time"] = "20"
        params["op_drop_longitude"] = "$destinationLongitude"
        params["longitude"] = "$sourceLongitude"
        params["region_id"] = "$regionId"
        params["customer_vat"] = "$customerVat"
        params["session_id"] = "$sessionId"
        params["current_latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["current_longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        return params
    }

    // ════════════════════════════════════════════════════════════════
    // Handle getUserCurrentStatus response
    // ════════════════════════════════════════════════════════════════
    private fun handleUserStatusResponse(response: RideStatusResponse) {
        val gson = Gson()

        // Check for encrypted data
        if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == response.flag) {
            val encUrls = Preferences.get(this, Preferences.ENCRYPTION_URLS) ?: ""
            if (encUrls.contains("get_current_user_status")) {
                val decrypted = EncryptionUtils.decrypt(response.encryptData)
                val decryptedResponse = gson.fromJson(decrypted, RideStatusResponse::class.java)
                handleUserStatusResponse(decryptedResponse)
                return
            }
        }

        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == response.flag ||
            response.flag == 132 || response.flag == 105
        ) {
            Preferences.save(this, Preferences.LAST_RIDE_DATA, "")
            if (response.lastEngagementInfo != null &&
                (response.flag == 132 || response.flag == 105)
            ) {
                val lastEngagement = response.lastEngagementInfo[0]
                val engData = gson.toJson(lastEngagement)
                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.STARTED.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagement.status
                ) {
                    cancelDriverETATime()
                    Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, engData)
                    val i = Intent(this, ArrvingDriverActivity::class.java)
                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(i)
                    activeBid.clear()
                    driverList.clear()
                    return
                } else {
                    navigateToHome()
                    return
                }
            }
        }

        if (response.flag == 134) {
            cancelDriverETATime()
            Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
            val lastRide = response.lastRide
            Preferences.save(this, Preferences.LAST_RIDE_DATA, gson.toJson(lastRide))
            ArrvingDriverActivity.cancelETATime()
            val intent = Intent(this, RatingScreenActivityNew::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            return
        }

        if (response.flag == 101 || response.flag == 401) {
            cancelDriverETATime()
            Toast.makeText(this, response.error ?: "", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ChooseLoginActivityNew::class.java)
            intent.putExtra("no_anim", "yes")
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            return
        }

        // Default: navigate home
        if (response.flag != null && response.flag != 105 && response.flag != 132) {
            navigateToHome()
        }
    }

    private fun navigateToHome() {
        cancelDriverETATime()
        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, HomeActivityNew::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }, 1000)
    }

    // ════════════════════════════════════════════════════════════════
    // More offers dialog
    // ════════════════════════════════════════════════════════════════
    private fun showMoreOffersDialogWithType(type: String) {
        callCancelRequestMissed()

        val moreOfferJson = Preferences.get(this, Preferences.KEY_MORE_OFFER) ?: ""
        if (moreOfferJson.isNotEmpty()) {
            val gson = GsonBuilder().create()
            moreOfferTexts = gson.fromJson(moreOfferJson, object : TypeToken<MORE_OFFER>() {}.type)
        }
        showMoreOffersDialog = true
    }

    // ════════════════════════════════════════════════════════════════
    // Notification helpers
    // ════════════════════════════════════════════════════════════════
    private fun clearNotification(driverId: Long) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(driverId.toInt())
    }

    private fun clearAllNotifications() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancelAll()
    }

    private fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            val intent = Intent(this, SessionExpiredActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Log.e("StartBidNew", "logoutUser", e)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Polyline filtering (delegates to old Utils methods)
    // ════════════════════════════════════════════════════════════════
    private fun filterPolylineData() {
        val mapSequenceData = Preferences.get(this, Preferences.KEY_MAP_SEQUANCE) ?: ""
        if (mapSequenceData.isEmpty()) return

        val gson = Gson()
        val mapType = object : TypeToken<ArrayList<MapPriority>>() {}.type
        val mapPolylineList: ArrayList<MapPriority> = gson.fromJson(mapSequenceData, mapType)
        val modify: ArrayList<MapPriority> = gson.fromJson(mapSequenceData, mapType)

        for (i in mapPolylineList.indices) {
            val order = mapPolylineList[i].priorityOrder
            if (order - 1 in modify.indices) {
                modify[order - 1] = mapPolylineList[i]
            }
        }

        if (modify.isNotEmpty()) {
            val mapName = mapPolylineList[0].mapName ?: ""
            when {
                mapName.equals("GOOGLE", ignoreCase = true) -> {
                    val googleKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY) ?: ""
                    val url = Utils.makeURL(googleKey, sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude)
                    callDirectionApi(url, 0, modify)
                }
                mapName.equals("OPENSTREET", ignoreCase = true) -> {
                    callOpenStreetPolyline(0, modify)
                }
                mapName.equals("SELFSERVER", ignoreCase = true) -> {
                    val selfUrl = mapPolylineList[0].info?.url ?: ""
                    val url = Utils.makeURLForSelf(selfUrl, sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude)
                    callDirectionApi(url, 0, modify)
                }
            }
        }
    }

    private fun callOpenStreetPolyline(position: Int, modify: ArrayList<MapPriority>) {
        viewModel.createPolyLine(
            "$sourceLongitude", "$sourceLatitude",
            "$destinationLongitude", "$destinationLatitude",
            "false", "polyline", "true"
        )
        viewModel.polylineState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    try {
                        val data = result.data.toString()
                        val mObj = JSONObject(data)
                        if (mObj.optString("code") == "NoRoute") {
                            callPolylineAfterFail(position, modify)
                        } else {
                            val latLngs = Utils.getLatLngListFromOSM(data)
                            if (latLngs.isNotEmpty()) drawPolyline(latLngs)
                            else callPolylineAfterFail(position, modify)
                        }
                    } catch (e: Exception) {
                        callPolylineAfterFail(position, modify)
                    }
                }
                is BaseResult.Error -> callPolylineAfterFail(position, modify)
                else -> {}
            }
        }
    }

    private fun callDirectionApi(url: String, position: Int, modify: ArrayList<MapPriority>) {
        viewModel.getDirection(url)
        viewModel.directionState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    try {
                        val data = result.data.toString()
                        val json = JSONObject(data)
                        // Try Google format first
                        if (json.has("routes")) {
                            val routeArray = json.getJSONArray("routes")
                            if (routeArray.length() > 0) {
                                val routes = routeArray.getJSONObject(0)
                                if (routes.has("overview_polyline")) {
                                    val encoded = routes.getJSONObject("overview_polyline").getString("points")
                                    val latLngs = Utils.decodePoly(encoded)
                                    if (latLngs.isNotEmpty()) drawPolyline(latLngs)
                                    else callPolylineAfterFail(position, modify)
                                } else {
                                    callPolylineAfterFail(position, modify)
                                }
                            } else callPolylineAfterFail(position, modify)
                        }
                        // Try self-server format
                        else if (json.has("features")) {
                            val latLngs = Utils.extractLatLngFromSelfServer(data)
                            if (latLngs.isNotEmpty()) drawPolyline(latLngs)
                            else callPolylineAfterFail(position, modify)
                        } else {
                            callPolylineAfterFail(position, modify)
                        }
                    } catch (e: Exception) {
                        callPolylineAfterFail(position, modify)
                    }
                }
                is BaseResult.Error -> callPolylineAfterFail(position, modify)
                else -> {}
            }
        }
    }

    private fun callPolylineAfterFail(position: Int, modify: ArrayList<MapPriority>) {
        val next = position + 1
        if (next >= modify.size) return
        val mapName = modify[next].mapName ?: ""
        when {
            mapName.equals("GOOGLE", ignoreCase = true) -> {
                val key = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY) ?: ""
                val url = Utils.makeURL(key, sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude)
                callDirectionApi(url, next, modify)
            }
            mapName.equals("OPENSTREET", ignoreCase = true) -> callOpenStreetPolyline(next, modify)
            mapName.equals("SELFSERVER", ignoreCase = true) -> {
                val selfUrl = modify[next].info?.url ?: ""
                val url = Utils.makeURLForSelf(selfUrl, sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude)
                callDirectionApi(url, next, modify)
            }
        }
    }

    private fun drawPolyline(latLngs: List<LatLng>) {
        runOnUiThread {
            try {
                pathToDropLocationPolyline?.remove()
                val options = PolylineOptions()
                    .color(ContextCompat.getColor(this, R.color.dark_blue))
                    .geodesic(true)
                    .zIndex(0f)
                    .width(10f)
                latLngs.forEach { options.add(it) }
                pathToDropLocationPolyline = mMap?.addPolyline(options)

                builder = LatLngBounds.Builder().apply {
                    include(latLngs.first())
                    include(latLngs.last())
                }
                mMap?.apply {
                    setPadding(150, 290, 150, 50)
                    animateCamera(CameraUpdateFactory.newLatLngBounds(builder!!.build(), 150), 300, null)
                    uiSettings.isScrollGesturesEnabled = false
                    uiSettings.isRotateGesturesEnabled = false
                    uiSettings.isTiltGesturesEnabled = false
                    uiSettings.isZoomControlsEnabled = false
                    uiSettings.isZoomGesturesEnabled = false
                }
            } catch (e: Exception) {
                Log.e("StartBidNew", "drawPolyline", e)
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ██ COMPOSE UI ██
    // ════════════════════════════════════════════════════════════════

    @Composable
    private fun StartBidScreen() {
        Box(modifier = Modifier.fillMaxSize()) {
            // ── Google Map (SupportMapFragment via AndroidView) ──
            AndroidView(
                factory = { ctx ->
                    FragmentContainerView(ctx).apply {
                        id = R.id.googleMap
                        post {
                            val fragment = SupportMapFragment.newInstance()
                            supportFragmentManager.beginTransaction()
                                .replace(id, fragment)
                                .commitAllowingStateLoss()
                            fragment.getMapAsync(this@StartBidActivityNew)
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // ── Bottom fare adjustment panel ──
            if (showFarePanel) {
                FareAdjustmentPanel(
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // ── Toast message overlay ──
            toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 60.dp)
                        .background(InRideColors.DarkBlue, RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    PoppinsText(text = msg, color = InRideColors.White, fontSize = 13.sp)
                }
                Handler(Looper.getMainLooper()).postDelayed({ toastMessage = null }, 2000)
            }
        }

        // ── Driver List Dialog ──
        if (showDriverListDialog) {
            DriverListDialogContent()
        }

        // ── More Offers Dialog ──
        if (showMoreOffersDialog) {
            MoreOffersDialogContent()
        }

        // ── Cancel Confirmation Dialog ──
        if (showCancelConfirmDialog) {
            CancelConfirmDialogContent()
        }
    }

    // ── Fare Adjustment Panel ─────────────────────────────────────
    @Composable
    private fun FareAdjustmentPanel(modifier: Modifier = Modifier) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = InRideColors.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Fare display with +/- buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Decrease button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(InRideColors.GreyLight)
                            .clickable { onDecreaseFare() },
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "-${fareInterval.toLong()}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.DarkBlue
                        )
                    }

                    // Current fare
                    PoppinsText(
                        text = "$currency$enteredAmount",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.DarkBlue
                    )

                    // Increase button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(InRideColors.GreyLight)
                            .clickable { onIncreaseFare() },
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "+${fareInterval.toLong()}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.DarkBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Raise Fare button
                PoppinsButton(
                    text = stringResource(R.string.raise_fare),
                    onClick = { callApiStartBid() },
                    isLoading = isRaiseFareLoading,
                    isEnabled = !isRaiseFareLoading,
                    backgroundColor = InRideColors.DarkBlue,
                    height = 50.dp,
                    cornerRadius = 12.dp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Cancel Request button
                PoppinsButton(
                    text = stringResource(R.string.cancel_request),
                    onClick = { callCancelRequest() },
                    isLoading = isCancelLoading,
                    isEnabled = !isCancelLoading,
                    backgroundColor = InRideColors.White,
                    textColor = InRideColors.Red,
                    borderColor = InRideColors.Red,
                    height = 50.dp,
                    cornerRadius = 12.dp
                )
            }
        }
    }

    private fun onIncreaseFare() {
        val calculated = enteredAmount + fareInterval
        if (calculated < maxFare) {
            enteredAmount = calculated
        } else {
            toastMessage = "Max fare for this ride is $currency$maxFare"
        }
    }

    private fun onDecreaseFare() {
        val calculated = enteredAmount - fareInterval
        if (calculated < minFare) {
            toastMessage = "Min fare for this ride is $currency$minFare"
        } else {
            enteredAmount = calculated
        }
    }

    // ── Driver List Dialog ────────────────────────────────────────
    @Composable
    private fun DriverListDialogContent() {
        Dialog(
            onDismissRequest = { /* non-dismissable */ },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.White
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Timer progress bar (shown when no drivers)
                    if (driverList.isEmpty() && countdownSeconds > 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(40.dp))
                            PoppinsText(
                                text = stringResource(R.string.looking_for_driver),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            LinearProgressIndicator(
                                progress = if (initialTimer > 0) countdownSeconds.toFloat() / initialTimer else 0f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = InRideColors.DarkBlue,
                                trackColor = InRideColors.GreyLight
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            PoppinsText(
                                text = "$countdownSeconds s",
                                fontSize = 14.sp,
                                color = InRideColors.GreyText
                            )
                        }
                    }

                    // Driver list
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        itemsIndexed(driverList) { _, driver ->
                            DriverItemCard(driver)
                        }
                    }

                    // Cancel button at bottom
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        PoppinsButton(
                            text = stringResource(R.string.cancel_request),
                            onClick = { showCancelConfirmDialog = true },
                            backgroundColor = InRideColors.White,
                            textColor = InRideColors.Red,
                            borderColor = InRideColors.Red,
                            height = 50.dp,
                            cornerRadius = 12.dp
                        )
                    }
                }
            }
        }
    }

    // ── Single Driver Card ────────────────────────────────────────
    @Composable
    private fun DriverItemCard(driver: RideRequestDriverList) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = InRideColors.White)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Driver image
                    AsyncImage(
                        model = driver.driverImage.ifEmpty { null },
                        contentDescription = "Driver",
                        placeholder = painterResource(R.drawable.ic_driver),
                        error = painterResource(R.drawable.ic_driver),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        PoppinsText(
                            text = "${driver.driverName} (${driver.total_ride_taken} ${getString(R.string.rides)})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        PoppinsText(
                            text = "${driver.brand}-${driver.model}",
                            fontSize = 12.sp,
                            color = InRideColors.GreyText
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.star_ic),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            PoppinsText(text = "${driver.rating}", fontSize = 12.sp)
                        }
                    }

                    // Fare
                    PoppinsText(
                        text = "${driver.driverFare} ${Preferences.get(this@StartBidActivityNew, Preferences.CURRENCY) ?: ""}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (driver.isSamePrice) InRideColors.Green else InRideColors.Black
                    )
                }

                // Provider name
                if (driver.provider_name.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    PoppinsText(
                        text = "${getString(R.string.provided_by)} ${driver.provider_name}",
                        fontSize = 11.sp,
                        color = InRideColors.GreyText
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Time and distance row
                Row(modifier = Modifier.fillMaxWidth()) {
                    PoppinsText(
                        text = driver.pickupTime,
                        fontSize = 12.sp,
                        color = InRideColors.GreyText
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    PoppinsText(
                        text = driver.pickupDistance,
                        fontSize = 12.sp,
                        color = InRideColors.GreyText
                    )
                }

                // Timer progress
                if (driver.driverActualTimer > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = driver.driverTimer.toFloat() / driver.driverActualTimer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = InRideColors.DarkBlue,
                        trackColor = InRideColors.GreyLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = InRideColors.GreyLight)
                Spacer(modifier = Modifier.height(8.dp))

                // Accept / Decline buttons
                if (!driver.isAcceptclick) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PoppinsButton(
                            text = stringResource(R.string.declined),
                            onClick = {
                                driver.driverTimer = 0
                                callDeclinedApi(driver.driverID, driver.driverFare)
                            },
                            modifier = Modifier.weight(1f),
                            backgroundColor = InRideColors.GreyLight,
                            textColor = InRideColors.Black,
                            height = 42.dp,
                            cornerRadius = 10.dp
                        )
                        PoppinsButton(
                            text = stringResource(R.string.accept),
                            onClick = {
                                driver.isAcceptclick = true
                                callAcceptRide(driver.driverID, driver.driverFare)
                                // Force recompose
                                val snapshot = ArrayList(driverList)
                                driverList.clear()
                                driverList.addAll(snapshot)
                            },
                            modifier = Modifier.weight(1f),
                            backgroundColor = InRideColors.Green,
                            height = 42.dp,
                            cornerRadius = 10.dp
                        )
                    }
                } else {
                    PoppinsButton(
                        text = "",
                        onClick = {},
                        isLoading = true,
                        height = 42.dp,
                        cornerRadius = 10.dp
                    )
                }
            }
        }
    }

    // ── More Offers Dialog ────────────────────────────────────────
    @Composable
    private fun MoreOffersDialogContent() {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0x99000000)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = InRideColors.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PoppinsText(
                                text = moreOfferTexts?.dinnot ?: getString(R.string.didnt_find),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            PoppinsText(
                                text = moreOfferTexts?.wE_RECOMMENT ?: "",
                                fontSize = 14.sp,
                                color = InRideColors.GreyText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Get More Offers
                            PoppinsButton(
                                text = moreOfferTexts?.getmorE_OFFER ?: getString(R.string.get_more_offer),
                                onClick = {
                                    if (MyApplication.getInstance().isOnline) {
                                        cancelDriverETATime()
                                        showMoreOffersDialog = false
                                        callApiStartBid()
                                    } else {
                                        Toast.makeText(this@StartBidActivityNew, "No Internet Connection", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                height = 50.dp,
                                cornerRadius = 12.dp
                            )

                            // Change Fare (hidden if slot_hour is set)
                            if (slotHour.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                PoppinsButton(
                                    text = moreOfferTexts?.changE_FARE ?: getString(R.string.changes_fare),
                                    onClick = {
                                        if (MyApplication.getInstance().isOnline) {
                                            cancelDriverETATime()
                                            showMoreOffersDialog = false
                                            showFarePanel = true
                                        } else {
                                            Toast.makeText(this@StartBidActivityNew, "No Internet Connection", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    backgroundColor = InRideColors.White,
                                    textColor = InRideColors.DarkBlue,
                                    borderColor = InRideColors.DarkBlue,
                                    height = 50.dp,
                                    cornerRadius = 12.dp
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Cancel Request
                            PoppinsButton(
                                text = moreOfferTexts?.canceL_REQUEST ?: stringResource(R.string.cancel_request),
                                onClick = {
                                    if (MyApplication.getInstance().isOnline) {
                                        cancelDriverETATime()
                                        callCancelRequest()
                                    } else {
                                        Toast.makeText(this@StartBidActivityNew, "No Internet Connection", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                backgroundColor = InRideColors.White,
                                textColor = InRideColors.Red,
                                borderColor = InRideColors.Red,
                                height = 50.dp,
                                cornerRadius = 12.dp
                            )
                        }
                    }
                }
            }
        }
    }

    // ── Cancel Confirm Dialog ─────────────────────────────────────
    @Composable
    private fun CancelConfirmDialogContent() {
        Dialog(
            onDismissRequest = { showCancelConfirmDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Dim background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x66000000))
                        .clickable { showCancelConfirmDialog = false }
                )

                // Bottom sheet card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 100.dp),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = InRideColors.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PoppinsText(
                            text = stringResource(R.string.are_you_sure),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Yes — cancel ride
                        PoppinsButton(
                            text = stringResource(R.string.yes),
                            onClick = {
                                isCancelConfirmLoading = true
                                callCancelRequest()
                            },
                            isLoading = isCancelConfirmLoading,
                            backgroundColor = InRideColors.Red,
                            height = 50.dp,
                            cornerRadius = 12.dp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Back
                        PoppinsButton(
                            text = stringResource(R.string.back),
                            onClick = { showCancelConfirmDialog = false },
                            backgroundColor = InRideColors.GreyLight,
                            textColor = InRideColors.Black,
                            height = 50.dp,
                            cornerRadius = 12.dp
                        )
                    }
                }
            }
        }
    }
}
