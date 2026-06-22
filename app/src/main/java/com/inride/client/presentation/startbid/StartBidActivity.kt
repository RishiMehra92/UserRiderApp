package com.inride.client.presentation.startbid

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.animation.ValueAnimator
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.CountDownTimer
import android.util.Log
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.SocketDebugOverlay
import com.inride.client.core.network.socket.SocketConnectionStatusEvent
import com.inride.client.BuildConfig
import android.view.View
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.FragmentContainerView
import coil.compose.AsyncImage
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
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

import com.inride.client.R

import com.inride.client.core.base.BaseResult

import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.home.helper.ArriveHelper
import com.inride.client.presentation.rating.RatingScreenActivity
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.startbid.ui.ViewingDriverAvatar
import com.inride.client.presentation.startbid.ui.DUMMY_DRIVER_AVATARS
import com.inride.client.presentation.startbid.ui.LookingForDriversTopBar
import com.inride.client.presentation.startbid.ui.DriverViewingStrip
import com.inride.client.presentation.startbid.ui.FareAdjustmentBottomSheet
import com.inride.client.presentation.startbid.ui.FareAdjustUiState
import com.inride.client.presentation.startbid.ui.FareAdjustCallbacks
import com.inride.client.presentation.startbid.ui.MoreOffersBottomSheet
import com.inride.client.presentation.startbid.ui.MoreOffersUiState
import com.inride.client.presentation.startbid.ui.MoreOffersCallbacks
import com.inride.client.presentation.startbid.ui.AcceptButtonWithTimer


import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.PushFlags
import com.inride.client.core.fcm.GCMIntentService
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_FLAG
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_MESSAGE
import com.inride.client.core.interfaces.Internetchange
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.socket.CustomerRequestSocket
import com.inride.client.core.receiver.MyInternetReceiver
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.BiddingTextHelper
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.startbid.RideRequestDriverList
import com.inride.client.domain.models.settingModel.BiddingText
import com.inride.client.domain.models.verifyOTP.ActiveBid
import com.inride.client.domain.models.verifyOTP.MORE_OFFER
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.domain.models.verifyOTP.UserCurrentStatus
import com.inride.client.presentation.activity.SessionExpiredActivity

import com.inride.client.presentation.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.util.Timer
import java.util.TimerTask


import com.inride.client.core.base.BaseActivity

@AndroidEntryPoint
class StartBidActivity : BaseActivity(), OnMapReadyCallback, Internetchange {

    private val viewModel: StartBidViewModel by viewModels()
    override val logger = AppLogger.create<StartBidActivity>()

    // ── Google Map state (kept imperative — Compose does not own the map) ──
    private var mMap: GoogleMap? = null
    private var isAcceptingBid = false

    private val rippleCircles = mutableListOf<Circle>()
    private val rippleAnimators = mutableListOf<ValueAnimator>()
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

    /** The original customer_base_fare received from OfferYourFareActivity.
     *  Set once from the Intent and never mutated, so retries always send
     *  the same value as the first bid request. */
    private var originalBaseFare = ""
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
    private var biddingText: BiddingText? = null
    private var fareErrorMessage by mutableStateOf<String?>(null)

    private var isRaiseFareLoading by mutableStateOf(false)
    private var isCancelLoading by mutableStateOf(false)
    private var toastMessage by mutableStateOf<String?>(null)

    // Driver list dialog state
    // ─── Unified Popup State Manager ───
    private var showDriverRequest by mutableStateOf(false)
    private var showTryAgain by mutableStateOf(false)
    private var activeDriverRequestId by mutableStateOf<String?>(null)
    private var requestCountdownRunning by mutableStateOf(false)

    private fun logPopupState() {
        logger.i("POPUP_STATE_CHANGED: showTryAgain=$showTryAgain, showDriverRequest=$showDriverRequest, activeDriverRequestId=$activeDriverRequestId")
    }

    private val driverList = mutableStateListOf<RideRequestDriverList>()
    private var countdownSeconds by mutableIntStateOf(0)
    private var countdownReceivedAt: Long = 0L
    private var showFarePanel by mutableStateOf(true)

    // Progressive driver reveal: controls how many drivers are visible at a time
    private var visibleDriverCount by mutableIntStateOf(0)
    private var driverRevealTimer: Timer? = null

    // "Drivers viewing your request" state
    private var viewingDriverCount by mutableIntStateOf(0)
    private val viewingAvatars = mutableStateListOf<ViewingDriverAvatar>()
    private var isMatchingNearby by mutableStateOf(true)

    // More offers dialog state
    private var moreOfferTexts by mutableStateOf<MORE_OFFER?>(null)

    // Cancel confirmation dialog state
    private var showCancelConfirmDialog by mutableStateOf(false)
    private var isCancelConfirmLoading by mutableStateOf(false)
    private var isCheckingServerStatus by mutableStateOf(false)

    // BroadcastReceiver
    private var mReceiver: BroadcastReceiver? = null

    private var socketDebugOverlay: SocketDebugOverlay? = null
    private var isNavigatingToHome = false

    // Timer state management
    private var requestTimer: CountDownTimer? = null
    private var isRequestTimerRunning = false
    private var hasActiveDriverRequests = false


    // ════════════════════════════════════════════════════════════════
    // onCreate
    // ════════════════════════════════════════════════════════════════
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mReceiver = MyInternetReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        parseIntentOrSession()
        loadBiddingText()
        refreshFareValidation()
        observeViewModelStates()

        Handler(Looper.getMainLooper()).postDelayed({ Utils.hideKeyboard(this) }, 200)

        setContent {
            InRideTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = InRideColors.White) {
                    StartBidScreen()
                }
            }
        }

        if (BuildConfig.DEBUG) {
            socketDebugOverlay = SocketDebugOverlay(this)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Lifecycle & EventBus
    // ════════════════════════════════════════════════════════════════
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val fromStartBid = intent.getBooleanExtra("fromStartBid", false)
        if (fromStartBid) {
            parseActiveBidsFromIntent()
            if (driverList.isNotEmpty()) {
                if (!showDriverRequest) {
                    showDriverRequest = true
                    showFarePanel = false
                    startDriverCountdownTimer()
                } else {
                    visibleDriverCount = driverList.size
                }
            }

            if (sourceLatitude == 0.0) {
                callApiLoginAccessToken()
            }
        }
    }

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
        val lastSessionData = Preferences.get(this, Preferences.LAST_SESSION_DATA) ?: ""
        if (lastSessionData.isEmpty() && !isFromFindDriver) {
            logger.i("StartBidActivity: LAST_SESSION_DATA is empty in onResume. Redirecting to HomeActivity.")
            val intent = Intent(this, com.inride.client.presentation.home.HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            startActivity(intent)
            finish()
            return
        }
        logger.i("DRIVER_REQUEST_TIMER: app_foreground - Resuming StartBidActivity")
        loadBiddingText()
        refreshFareValidation()
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.connectSocket(this)
        callApiLoginAccessToken()

        // DRIVER_REQUEST_TIMER: Restart dummy viewing animation to show fresh avatars and jitter
        if (driverList.isEmpty()) {
            initDummyViewingAvatars()
        }
    }

    override fun onPause() {
        super.onPause()
        logger.i("DRIVER_REQUEST_TIMER: app_background - Pausing StartBidActivity")
        // DO NOT disconnect the 5013 socket on pause! 
        // If the driver accepts the ride while the app is in the background, we need to receive that notification!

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
        cancelZoomOut()
        // Stop ripple and release map references
        stopMapRippleAnimation()
        mMap?.clear()
        mMap = null
        markersCustomers.clear()
        showDriverRequest = false
        showTryAgain = false
        try {
            unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (showTryAgain || showDriverRequest) {
            // Restrict back button on Timeout or Driver List screens (Requirement)
            return
        }
        super.onBackPressed()
    }


    override fun onInternetStateChange(status: Boolean?) {
        // Optionally react to internet changes
    }

    private fun parseIntentOrSession() {
        val fromFindDriver = intent.getBooleanExtra("isFromFindDriver", false)
        val fromStartBid = intent.getBooleanExtra("fromStartBid", false)

        if (fromFindDriver) {
            // Fresh ride: read all intent extras and start driver countdown
            isFromFindDriver = true
            sourceLatitude = intent.getDoubleExtra("latitude", 0.0)
            sourceLongitude = intent.getDoubleExtra("longitude", 0.0)
            destinationLatitude = intent.getDoubleExtra("op_drop_latitude", 0.0)
            destinationLongitude = intent.getDoubleExtra("op_drop_longitude", 0.0)
            destinationName =
                AddressUtil.safeAddress(intent.getStringExtra("drop_location_address"), "")
            val intentPickup = intent.getStringExtra("pickup_location_address")
            sourceName = if (intentPickup.isNullOrBlank() || AddressUtil.isPlaceHolderLabel(
                    intentPickup,
                    this
                )
            ) {
                AddressUtil.getActualPickupAddress(this)
            } else {
                AddressUtil.safeAddress(intentPickup, "")
            }
            distanceValue = intent.getStringExtra("ride_distance") ?: ""
            currency = intent.getStringExtra("currency") ?: ""
            enteredAmount = intent.getDoubleExtra("enteredAmount", 0.0)
            minFare = intent.getDoubleExtra("minFare", 0.0)
            maxFare = intent.getDoubleExtra("maxFare", 0.0)
            fareInterval = intent.getDoubleExtra("fare_interval", 0.0)
            regionId = intent.getIntExtra("region_id", 0)

            // Persist original values to ensure they survive app kills
            if (minFare > 0.0) Preferences.saveFloat(
                this,
                Preferences.KEY_ORIGINAL_MIN_FARE,
                minFare.toFloat()
            )
            if (maxFare > 0.0) Preferences.saveFloat(
                this,
                Preferences.KEY_ORIGINAL_MAX_FARE,
                maxFare.toFloat()
            )
            if (enteredAmount > 0.0) Preferences.saveFloat(
                this,
                Preferences.KEY_ORIGINAL_ENTERED_AMOUNT,
                enteredAmount.toFloat()
            )
            customerVat = intent.getIntExtra("customer_vat", 0)
            refreshFareValidation()
            rideTime = intent.getStringExtra("ride_time")
            driverEta = intent.getStringExtra("driver_eta_time")
            mainFare = intent.getStringExtra("mainFare") ?: ""
            // Capture once; never overwritten so retries send the same customer_base_fare.
            if (originalBaseFare.isEmpty()) originalBaseFare = mainFare
            promoToApply = intent.getStringExtra("promo_to_apply") ?: "-1"
            slotMatched = intent.getIntExtra("slot_matched", -1)
            slotHour = intent.getStringExtra("slot_hour")
            promoApplied = intent.getStringExtra("promo_applied") ?: "0"
            biddingStructure = intent.getStringExtra("bidding_structure") ?: ""
            sessionId = intent.getIntExtra("sessionId", 0)

            Preferences.save(this, Preferences.DRIVER_ETA, rideTime ?: "")
            Preferences.save(this, Preferences.RIDE_TIME, driverEta ?: "")

            // Clear stale session and original data so it doesn't interfere with new ride
            val fakeStatus = JSONObject().apply {
                put("session_id", sessionId)
                put("latitude", sourceLatitude)
                put("longitude", sourceLongitude)
                put("op_drop_latitude", destinationLatitude)
                put("op_drop_longitude", destinationLongitude)
                put("drop_location_address", destinationName)
                put("pickup_location_address", sourceName)
                put("currency", currency)
                put("final_settled_fare", enteredAmount)
                put("min_fare", minFare)
                put("max_fare", maxFare)
            }
            Preferences.save(this, Preferences.LAST_SESSION_DATA, fakeStatus.toString())
            Preferences.save(this, Preferences.KEY_ORIGINAL_MIN_FARE, "0")
            Preferences.save(this, Preferences.KEY_ORIGINAL_MAX_FARE, "0")
            Preferences.save(this, Preferences.KEY_ORIGINAL_ENTERED_AMOUNT, "0")

            val timerStr = Preferences.get(this, Preferences.SESSION_TIMER) ?: "0"
            initialTimer = timerStr.toIntOrNull() ?: 0
            initialTimer = timerStr.toIntOrNull() ?: 0
            if (initialTimer <= 0) initialTimer = 60 // Safety fallback
            countdownSeconds = initialTimer
            countdownReceivedAt = System.currentTimeMillis()
            logger.i("DRIVER_REQUEST_TIMER: request_received - Global countdown started: $countdownSeconds s")

            // Show "Looking for drivers" — NOT MoreOffersBottomSheet
            showTryAgain = false
            showDriverRequest = true
            showFarePanel = false
            driverList.clear()
            startDriverCountdownTimer()

        } else {
            // Not from OfferYourFare — check for session restore
            val lastSessionData = Preferences.get(this, Preferences.LAST_SESSION_DATA) ?: ""

            if (lastSessionData.isNotEmpty()) {
                val gson = GsonBuilder().create()
                userCurrentStatus =
                    gson.fromJson(lastSessionData, object : TypeToken<UserCurrentStatus>() {}.type)

                userCurrentStatus?.let { ucs ->
                    sourceLatitude = ucs.latitude ?: 0.0
                    sourceLongitude = ucs.longitude ?: 0.0
                    destinationLatitude = ucs.opDropLatitude ?: 0.0
                    destinationLongitude = ucs.opDropLongitude ?: 0.0
                    destinationName = ucs.dropLocationAddress ?: ""
                    sourceName = ucs.pickupLocationAddress ?: ""
                    distanceValue = "10"
                    sessionId = ucs.sessionId ?: 0
                    currency = ucs.currency ?: ""

                    // Prioritize preserved original values over dynamic session data
                    val originalMin =
                        Preferences.getDouble(this, Preferences.KEY_ORIGINAL_MIN_FARE).toDouble()
                    val originalMax =
                        Preferences.getDouble(this, Preferences.KEY_ORIGINAL_MAX_FARE).toDouble()
                    val originalAmount =
                        Preferences.getDouble(this, Preferences.KEY_ORIGINAL_ENTERED_AMOUNT)
                            .toDouble()

                    enteredAmount =
                        if (originalAmount > 0.0) originalAmount else (ucs.finalSettledFare ?: 0.0)

                    val newMinFare = ucs.min_fare ?: 0.0
                    if (originalMin > 0.0) {
                        minFare = originalMin
                    } else if (minFare <= 0.0 && newMinFare > 0.0) {
                        minFare = newMinFare
                        Preferences.saveFloat(
                            this,
                            Preferences.KEY_ORIGINAL_MIN_FARE,
                            minFare.toFloat()
                        )
                    }

                    val newMaxFare = ucs.max_fare ?: 0.0
                    if (originalMax > 0.0) {
                        maxFare = originalMax
                    } else if (maxFare <= 0.0 && newMaxFare > 0.0) {
                        maxFare = newMaxFare
                        Preferences.saveFloat(
                            this,
                            Preferences.KEY_ORIGINAL_MAX_FARE,
                            maxFare.toFloat()
                        )
                    }

                    fareInterval = ucs.fare_interval ?: 0.0
                    regionId = ucs.regionId ?: 0
                    customerVat = ucs.customer_vat ?: 0
                    refreshFareValidation()
                    mainFare = "${ucs.finalSettledFare ?: 0.0}"
                    sessionStarted = ucs.sessionStarted ?: 0
                    activeBid = ArrayList(ucs.activeBids.orEmpty())

                    val timerStr = Preferences.get(this, Preferences.SESSION_TIMER) ?: "0"
                    initialTimer = timerStr.toIntOrNull() ?: 0
                    if (initialTimer <= 0) initialTimer = 60 // Safety fallback

                    if (sessionStarted < initialTimer) {
                        countdownSeconds = initialTimer - sessionStarted
                        countdownReceivedAt = System.currentTimeMillis() - (sessionStarted * 1000L)
                        logger.i("DRIVER_REQUEST_TIMER: request_received - Restored global countdown: $countdownSeconds s (elapsed: $sessionStarted s)")
                    } else {
                        countdownSeconds = 0
                    }

                    // Priority 1: Active Bids (Offers)
                    if (activeBid.isNotEmpty() || fromStartBid) {
                        parseActiveBidsFromIntent()
                        showDriverRequest = true
                        showFarePanel = false
                        startDriverCountdownTimer()

                        // If coordinates are missing (e.g. session data incomplete), fetch from server
                        if (sourceLatitude == 0.0) {
                            callApiLoginAccessToken()
                        }
                    }
                    // Priority 2: Logic-based Dialogs (More Offers/Try Again)
                    else if (ucs.flag == 402 || sessionStarted > initialTimer) {
                        logger.d("StartBid: flag=402 or timeout in parseIntentOrSession. Staying on TryAgain screen. sessionStarted=$sessionStarted, initialTimer=$initialTimer")
                        showTryAgainWithType("3")
                    } else if (ucs.flag == 105) {
                        showDriverRequest = true
                        showFarePanel = false
                        startDriverCountdownTimer()
                    }
                }
            } else {
                // No session data and not from find driver — read intent extras normally
                sourceLatitude = intent.getDoubleExtra("latitude", 0.0)
                sourceLongitude = intent.getDoubleExtra("longitude", 0.0)
                destinationLatitude = intent.getDoubleExtra("op_drop_latitude", 0.0)
                destinationLongitude = intent.getDoubleExtra("op_drop_longitude", 0.0)
                destinationName =
                    AddressUtil.safeAddress(intent.getStringExtra("drop_location_address"), "")
                val intentPickup = intent.getStringExtra("pickup_location_address")
                sourceName = if (intentPickup.isNullOrBlank() || AddressUtil.isPlaceHolderLabel(
                        intentPickup,
                        this
                    )
                ) {
                    AddressUtil.getActualPickupAddress(this)
                } else {
                    AddressUtil.safeAddress(intentPickup, "")
                }
                distanceValue = intent.getStringExtra("ride_distance") ?: ""
                currency = intent.getStringExtra("currency") ?: ""
                enteredAmount = intent.getDoubleExtra("enteredAmount", 0.0)
                minFare = intent.getDoubleExtra("minFare", 0.0)
                maxFare = intent.getDoubleExtra("maxFare", 0.0)
                fareInterval = intent.getDoubleExtra("fare_interval", 0.0)
                regionId = intent.getIntExtra("region_id", 0)
                customerVat = intent.getIntExtra("customer_vat", 0)
                rideTime = intent.getStringExtra("ride_time")
                driverEta = intent.getStringExtra("driver_eta_time")
                mainFare = intent.getStringExtra("mainFare") ?: ""
                if (originalBaseFare.isEmpty()) originalBaseFare = mainFare
                promoToApply = intent.getStringExtra("promo_to_apply") ?: "-1"
                slotMatched = intent.getIntExtra("slot_matched", -1)
                slotHour = intent.getStringExtra("slot_hour")
                promoApplied = intent.getStringExtra("promo_applied") ?: "0"
                biddingStructure = intent.getStringExtra("bidding_structure") ?: ""

                Preferences.save(this, Preferences.DRIVER_ETA, rideTime ?: "")
                Preferences.save(this, Preferences.RIDE_TIME, driverEta ?: "")

                val timerStr = Preferences.get(this, Preferences.SESSION_TIMER) ?: "0"
                initialTimer = timerStr.toIntOrNull() ?: 0
                if (initialTimer <= 0) initialTimer = 60 // Safety fallback
                countdownSeconds = initialTimer

                if (fromStartBid) {
                    parseActiveBidsFromIntent()
                    showDriverRequest = true
                    showFarePanel = false
                    startDriverCountdownTimer()

                    // Critical: if launched from notification after being killed, coordinates will be 0.0
                    // Trigger a status check to recover the map and ride details.
                    if (sourceLatitude == 0.0) {
                        callApiLoginAccessToken()
                    }
                }
            }
        }
        // No polyline — only show user marker with ripple
    }

    private fun extractSlotInfo(ucs: UserCurrentStatus) {
        if (ucs.slot_hour != null && ucs.slot_hour != 0.0) {
            slotHour = ucs.slot_hour.toString()
            slotMatched = ucs.slot_matched ?: -1
        }
    }

    private fun parseActiveBidsFromIntent() {
        if (intent.getBooleanExtra(
                "fromStartBid",
                false
            ) && intent.getStringExtra("messageJson") != null
        ) {
            try {
                val jObj = JSONObject(intent.getStringExtra("messageJson")!!)
                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
                    val driverId = jObj.optInt("driver_id", -1)
                    if (driverList.none { it.driverID == driverId.toLong() }) {
                        driverList.add(parseDriverFromJson(jObj))
                    }
                }
            } catch (e: Exception) {
                logger.e("Parse messageJson error", e)
            }
        }
        
        if (activeBid.isNotEmpty()) {
            for (bid in activeBid) {
                try {
                    val logStr = bid.notificationLog?.trim() ?: continue
                    if (!logStr.startsWith("{")) continue
                    val jObj = JSONObject(logStr)
                    if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
                        val driver = parseDriverFromJson(jObj)
                        if (driverList.none { it.driverID == driver.driverID }) {
                            val elapsed = bid.sessionStarted ?: 0
                            driver.driverTimer = driver.driverActualTimer - elapsed
                            driver.receivedAt = System.currentTimeMillis() - (elapsed * 1000L)
                            logger.i("DRIVER_REQUEST_TIMER: request_received - Restored driver bid: ${driver.driverID}, remaining: ${driver.driverTimer} s (elapsed: $elapsed s)")
                            driverList.add(driver)
                        }
                    }
                } catch (e: Exception) {
                    logger.e("Parse activeBid error", e)
                }
            }
        }

        if (driverList.isNotEmpty()) {
            stopMainRequestTimer()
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
        driver.receivedAt = System.currentTimeMillis()
        logger.i("DRIVER_REQUEST_TIMER: request_received - New driver bid: ${driver.driverID}, timer: ${driver.driverTimer} s")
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
                        when (flag) {
                            200 -> {
                                // Extract session_id from response if available
                                val data = jObj.optJSONObject("data")
                                if (data != null && data.has("session_id")) {
                                    sessionId = data.getInt("session_id")
                                }

                                // Re-read initialTimer from preferences (may have been updated)
                                val timerStr =
                                    Preferences.get(this, Preferences.SESSION_TIMER) ?: "0"
                                initialTimer = timerStr.toIntOrNull() ?: 0
                                if (initialTimer <= 0) initialTimer = 60 // Safety fallback

                                timerDriver = Timer()
                                countdownSeconds = initialTimer
                                countdownReceivedAt = System.currentTimeMillis()
                                logger.i("DRIVER_REQUEST_TIMER: request_received - New bid session started: $countdownSeconds s")

                                // Ensure MoreOffers is hidden and driver list shows
                                showTryAgain = false
                                showDriverRequest = true
                                showFarePanel = false
                                driverList.clear()
                                startDriverCountdownTimer()

                                // Restart looping zoom-out + ripple (may have been stopped by cancelDriverETATime)
                                startLoopingZoomOut()
                            }

                            426 -> {
                                Toast.makeText(this, jObj.getString("message"), Toast.LENGTH_SHORT)
                                    .show()
                            }

                            ApiResponseFlags.SESSIONEXPIRED401.getOrdinal(), ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                Utils.logoutUser(this, this)
                            }

                            603 -> logoutUser()
                            ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                Toast.makeText(
                                    this,
                                    getString(R.string.we_are_unable_to_process_your_request),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        logger.e("startBid parse error", e)
                    }
                }

                is BaseResult.Error -> {
                    isRaiseFareLoading = false
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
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
                    Preferences.save(this, Preferences.KEY_ORIGINAL_MIN_FARE, "0")
                    Preferences.save(this, Preferences.KEY_ORIGINAL_MAX_FARE, "0")
                    Preferences.save(this, Preferences.KEY_ORIGINAL_ENTERED_AMOUNT, "0")
                    showDriverRequest = false
                    showTryAgain = false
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
                                Toast.makeText(
                                    this,
                                    getString(R.string.we_are_unable_to_process_your_request),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (_: Exception) {
                    }
                    navigateToHome()
                }

                is BaseResult.Error -> {
                    isCancelLoading = false
                    isCancelConfirmLoading = false
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // ── Cancel Bid (Missed) ──
        viewModel.cancelBidMissedState.observe(this) { _ ->
            // Bidding session missed call handled - just a background notification to server.
            // Clear cache to prevent stale session restoration.
            Preferences.save(this, Preferences.LAST_SESSION_DATA, "")
            Preferences.save(this, Preferences.KEY_ORIGINAL_MIN_FARE, "0")
            Preferences.save(this, Preferences.KEY_ORIGINAL_MAX_FARE, "0")
            Preferences.save(this, Preferences.KEY_ORIGINAL_ENTERED_AMOUNT, "0")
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
                                isAcceptingBid = false
                                Utils.logoutUser(this, this)
                            }

                            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                isAcceptingBid = false
                                Toast.makeText(
                                    this,
                                    getString(R.string.we_are_unable_to_process_your_request),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            else -> isAcceptingBid = false
                        }
                    } catch (e: Exception) {
                        isAcceptingBid = false
                        logger.e("acceptDriver parse error", e)
                    }
                }

                is BaseResult.Error -> {
                    isAcceptingBid = false
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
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
                                Toast.makeText(
                                    this,
                                    getString(R.string.we_are_unable_to_process_your_request),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (_: Exception) {
                    }
                }

                is BaseResult.Error -> {
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }

                else -> {}
            }
        }


        viewModel.userStatusState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    isCheckingServerStatus = false
                    handleUserStatusResponse(result.data)
                }
                is BaseResult.Error -> {
                    isCheckingServerStatus = false
                    if (driverList.isEmpty() && countdownSeconds <= 0 && !isRequestTimerRunning) {
                        showTryAgainWithType("3")
                    }
                }
                else -> {}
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
                    logger.e("isInRide error", e)
                }
            }
        }
    }


    override fun onMapReady(googleMap: GoogleMap) {
        logger.d("onMapReady called! googleMap=$googleMap, srcLat=$sourceLatitude, srcLng=$sourceLongitude")
        mMap = googleMap
        mMap?.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))

        mMap?.isBuildingsEnabled = false
        // Disable map gestures during searching
        mMap?.uiSettings?.apply {
            isScrollGesturesEnabled = false
            isRotateGesturesEnabled = false
            isTiltGesturesEnabled = false
            isZoomControlsEnabled = false
            isZoomGesturesEnabled = false
        }


        val pickupLocation = LatLng(sourceLatitude, sourceLongitude)
        mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(pickupLocation, ZOOM_START))

        // Query the actual max zoom at this location so we can clamp ZOOM_START
        mMap?.setOnMapLoadedCallback {
            onPickupLocationReady(pickupLocation)
        }
    }


    private fun onPickupLocationReady(pickupLocation: LatLng) {
        addCustomerMarker(addCustomerPointA(pickupLocation, ""))

        if (showDriverRequest) {
            // startLoopingZoomOut creates the initial ripple itself
            startLoopingZoomOut()
        }
    }

    private fun addCustomerPointA(latLng: LatLng, time: String): Marker? {
        val options = MarkerOptions()
            .title("Pickup location")
            .position(latLng)
            .zIndex(2.0f)
            .icon(ArriveHelper().bitmapDescriptorFromVector(this, R.drawable.ic_bid_marker))
        return mMap?.addMarker(options)
    }

    private fun addCustomerMarker(marker: Marker?) {
        marker?.let { markersCustomers.add(it) }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: CustomerRequestSocket) {
        val msg = data.message ?: "NULL"
        logger.w("SOCKET_REQUEST_DEBUG: >>> StartBidActivity RECEIVED CustomerRequestSocket <<< Content: $msg")
        try {
            val jObj = JSONObject(msg)
            val flag = jObj.optInt(KEY_FLAG, -1)
            logger.w("SOCKET_REQUEST_DEBUG: Processing flag: $flag")

            // Flag 7 — driver cancelled ride, return quickly to find-driver state on Home.
            if (flag == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal()) {
                logger.w("SOCKET_REQUEST_DEBUG: Driver cancelled ride (flag=7). Redirecting to Home find-driver.")
                Preferences.save(this, Preferences.LAST_SESSION_DATA, "")
                val homeIntent = Intent(this, HomeActivity::class.java).apply {
                    putExtra("RideCancel", "Yes")
                    addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                Intent.FLAG_ACTIVITY_NEW_TASK
                    )
                }
                startActivity(homeIntent)
                overridePendingTransition(0, 0)
                finish()
                return
            }

            // Flag 301 — new driver bid
            if (flag == 301) {
                GCMIntentService.startRing(this, 1)

                // DRIVER_REQUEST_TIMER: Pause main search timer immediately
                stopMainRequestTimer()

                // Hide Cancel Dialog if a new driver offer comes in
                showCancelConfirmDialog = false

                val driverId = jObj.optInt("driver_id", -1)

                logger.i("DRIVER_REQUEST_RECEIVED: driverRequestId=$driverId, wasTryAgainVisible=$showTryAgain, action=DISMISS_TRY_AGAIN_SHOW_DRIVER_REQUEST")

                showTryAgain = false
                showDriverRequest = true
                activeDriverRequestId = driverId.toString()
                requestCountdownRunning = true
                logPopupState()
                val alreadyExists = driverList.any { it.driverID == driverId.toLong() }
                if (!alreadyExists) {
                    val driver = parseDriverFromJson(jObj)
                    driverList.add(driver)

                    // Update viewing avatars from real driver data
                    val driverImg = jObj.optString("driver_image", "")
                    val driverName = jObj.optString("driver_name", "Driver")
                    if (!viewingAvatars.any { it.name == driverName && it.imageUrl == driverImg }) {
                        viewingAvatars.add(ViewingDriverAvatar(driverImg, driverName))
                    }
                    viewingDriverCount = viewingAvatars.size.coerceAtMost(10)

                    // Progressive reveal: show this new driver after a short delay
                    Handler(Looper.getMainLooper()).postDelayed({
                        visibleDriverCount = driverList.size
                    }, 1500)
                }
            }

            // Flag 5 — ride accepted, Flag 72 — driver arrived, Flag 3 — ride started, or Flag 4 — ride ended
            if (flag == 5 || flag == 72 || flag == 3 || flag == 4) {
                if (flag == 5 || flag == 3 || flag == 4) {
                    // notificationForAcceptedRide posts a system notification and plays
                    // the accept sound ONLY when the app is in the background (appMinimized=true).
                    // For the foreground case, we play the sound directly below.
                    GCMIntentService.notificationForAcceptedRide(
                        this,
                        jObj.optString("title"),
                        jObj.optString("message")
                    )
                }
                // Play accept sound immediately when the app is in the foreground.
                // If the app is minimized, notificationForAcceptedRide already handles it —
                // do NOT add PlayRideStartSound to the intent or the sound will play twice.
                if (flag == 5 && !com.inride.client.core.util.MyApplication.appMinimized) {
                    GCMIntentService.playRideStart(this)
                }
                // When receiving flag 5 or 72 from the socket, the engagement is actively accepted/arrived,
                // even if the status field is not explicitly included in the socket JSON payload.
                cancelDriverETATime()
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, data.message ?: "")
                val i = Intent(this, HomeActivity::class.java).apply {
                    putExtra("RestoreActiveRide", true)
                    // PlayRideStartSound intentionally omitted — sound is handled above
                    // to prevent double-play when the app was in the background.
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(i)
            }

            // Flag 317 — status change
            if (flag == 317) {
                callApiLoginAccessToken()
            }
        } catch (e: Exception) {
            logger.e("onEvent socket error", e)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onSocketConnectionStatus(event: SocketConnectionStatusEvent) {
        socketDebugOverlay?.updateStatus(event)
    }

    @Suppress("UNCHECKED_CAST")
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: Map<*, *>) {
        logger.d("onEvent map data: $data")
        try {
            val message = data[KEY_MESSAGE]?.toString() ?: return
            val jObj = JSONObject(message)
            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
                GCMIntentService.startRing(this, 1)
                // Hide Cancel Dialog if a new driver offer comes in
                showCancelConfirmDialog = false

                val driverId = jObj.optInt("driver_id", -1)
                val alreadyExists = driverList.any { it.driverID == driverId.toLong() }
                if (!alreadyExists) {
                    val driver = parseDriverFromJson(jObj)
                    driverList.add(driver)
                    hasActiveDriverRequests = true
                    stopMainRequestTimer()

                    // Update viewing avatars from real driver data
                    val driverImg = jObj.optString("driver_image", "")
                    val driverName = jObj.optString("driver_name", "Driver")
                    if (!viewingAvatars.any { it.name == driverName && it.imageUrl == driverImg }) {
                        viewingAvatars.add(ViewingDriverAvatar(driverImg, driverName))
                    }
                    viewingDriverCount = viewingAvatars.size.coerceAtMost(10)

                    // Reveal new driver after a short delay
                    Handler(Looper.getMainLooper()).postDelayed({
                        visibleDriverCount = driverList.size
                    }, 1500)
                }
            }
        } catch (e: Exception) {
            logger.e("onEvent map error", e)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: com.inride.client.core.fcm.FCMEvent) {
        logger.d("onEvent FCMEvent data: ${event.data}")
        try {
            val message = event.data[KEY_MESSAGE]?.toString() ?: return
            val jObj = JSONObject(message)
            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
                GCMIntentService.startRing(this, 1)
                // Hide Cancel Dialog if a new driver offer comes in
                showCancelConfirmDialog = false

                val driverId = jObj.optInt("driver_id", -1)
                val alreadyExists = driverList.any { it.driverID == driverId.toLong() }
                if (!alreadyExists) {
                    val driver = parseDriverFromJson(jObj)
                    driverList.add(driver)
                    hasActiveDriverRequests = true
                    stopMainRequestTimer()

                    // Update viewing avatars from real driver data
                    val driverImg = jObj.optString("driver_image", "")
                    val driverName = jObj.optString("driver_name", "Driver")
                    if (!viewingAvatars.any { it.name == driverName && it.imageUrl == driverImg }) {
                        viewingAvatars.add(ViewingDriverAvatar(driverImg, driverName))
                    }
                    viewingDriverCount = viewingAvatars.size.coerceAtMost(10)

                    if (!showDriverRequest) {
                        showDriverRequest = true
                        showFarePanel = false
                        startDriverCountdownTimer()
                    } else {
                        // Reveal new driver after a short delay
                        Handler(Looper.getMainLooper()).postDelayed({
                            visibleDriverCount = driverList.size
                        }, 1500)
                    }
                }
            }
        } catch (e: Exception) {
            logger.e("onEvent FCMEvent error", e)
        }
    }

    private var viewingRevealTimer: Timer? = null

    private fun initDummyViewingAvatars() {
        // Pre-load 10 avatars (max we'll show) and SHUFFLE them for variety
        viewingAvatars.clear()
        viewingAvatars.addAll(DUMMY_DRIVER_AVATARS.shuffled().take(10))
        viewingDriverCount = 0
        isMatchingNearby = true // Show "Matching nearby drivers..." first

        // Build steps: start at 1, then random increments (1..3), max 10
        val steps = mutableListOf(1)
        var current = 1
        while (current < 10) {
            val jump = (1..3).random()
            current = (current + jump).coerceAtMost(10)
            steps.add(current)
        }
        // Pick a random stop point from 7..10 — trim steps that exceed it
        val target = (7..10).random()
        val finalSteps = steps.takeWhile { it <= target }.toMutableList()
        if (finalSteps.last() != target) finalSteps.add(target)

        cancelViewingRevealTimer()
        viewingRevealTimer = Timer()
        var stepIndex = 0

        // Show "Matching nearby drivers..." for 3s, then start revealing
        viewingRevealTimer?.schedule(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    isMatchingNearby = false
                    viewingDriverCount = finalSteps[stepIndex]
                    stepIndex++
                    if (stepIndex < finalSteps.size) {
                        scheduleNextStep(finalSteps, stepIndex)
                    } else {
                        // Once we reach the target, start jittering +/- 1
                        startJitteringViewingCount(viewingDriverCount)
                    }
                }
            }
        }, 3000)
    }

    private fun startJitteringViewingCount(baseCount: Int) {
        // Random delay between 5s and 10s for the jitter
        val delay = (5000L..10000L).random()
        viewingRevealTimer = Timer()
        viewingRevealTimer?.schedule(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    // Jitter by -1, 0, or +1
                    val jitter = (-1..1).random()
                    val newCount = (baseCount + jitter).coerceIn(6, 10)
                    viewingDriverCount = newCount
                    // Schedule next jitter
                    startJitteringViewingCount(newCount)
                }
            }
        }, delay)
    }

    private fun scheduleNextStep(steps: List<Int>, index: Int) {
        if (index >= steps.size) return
        // Random delay between 2s and 4.5s
        val delay = (2000L..4500L).random()
        viewingRevealTimer = Timer()
        viewingRevealTimer?.schedule(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    viewingDriverCount = steps[index]
                    if (index + 1 < steps.size) {
                        scheduleNextStep(steps, index + 1)
                    } else {
                        // Once we reach the target, start jittering +/- 1
                        startJitteringViewingCount(viewingDriverCount)
                    }
                }
            }
        }, delay)
    }

    private fun cancelViewingRevealTimer() {
        try {
            viewingRevealTimer?.cancel()
            viewingRevealTimer?.purge()
            viewingRevealTimer = null
        } catch (_: Exception) {
        }
    }

    private fun startMainRequestTimer(seconds: Int) {
        if (isRequestTimerRunning) return
        if (seconds <= 0) {
            if (driverList.isEmpty()) {
                showDriverRequest = false
                showTryAgainWithType("3")
            }
            return
        }

        logger.i("DRIVER_REQUEST_TIMER: main_timer_started - Starting at $seconds s")
        isRequestTimerRunning = true
        requestTimer?.cancel()
        requestTimer = object : CountDownTimer(seconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                countdownSeconds = (millisUntilFinished / 1000).toInt()
                logger.v("DRIVER_REQUEST_TIMER: main_timer_tick - Remaining: $countdownSeconds s")
            }

            override fun onFinish() {
                isRequestTimerRunning = false
                countdownSeconds = 0
                if (driverList.isEmpty() && countdownSeconds <= 0) {
                    logger.i("DRIVER_REQUEST_TIMER: main_timer_expired - Global search timeout. Verifying with server.")
                    stopMainRequestTimer()
                    isCheckingServerStatus = true
                    callApiLoginAccessToken()
                }
            }
        }.start()
    }

    private fun stopMainRequestTimer() {
        if (!isRequestTimerRunning) return
        logger.i("DRIVER_REQUEST_TIMER: main_timer_stopped - Paused at $countdownSeconds s")
        requestTimer?.cancel()
        requestTimer = null
        isRequestTimerRunning = false
    }

    private fun cancelDriverRevealTimer() {
        try {
            driverRevealTimer?.cancel()
            driverRevealTimer?.purge()
            driverRevealTimer = null
        } catch (_: Exception) {
        }
    }

    private fun startDriverCountdownTimer() {
        cancelDriverETATimeOnly()
        initDummyViewingAvatars()
        visibleDriverCount = 0
        startProgressiveDriverReveal()

        if (driverList.isEmpty()) {
            startMainRequestTimer(countdownSeconds)
        }

        timerDriver = Timer()
        driverTimerTaskETA = object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    val currentTime = System.currentTimeMillis()

                    if (driverList.isNotEmpty()) {
                        if (isRequestTimerRunning) {
                            stopMainRequestTimer()
                        }
                        hasActiveDriverRequests = true

                        val iterator = driverList.listIterator()
                        var changed = false
                        while (iterator.hasNext()) {
                            val driver = iterator.next()
                            val elapsedS = ((currentTime - driver.receivedAt) / 1000).toInt()
                            val newTimer = (driver.driverActualTimer - elapsedS).coerceAtLeast(-1)
                            if (driver.driverTimer != newTimer.coerceAtLeast(0)) {
                                driver.driverTimer = newTimer.coerceAtLeast(0)
                                changed = true
                            }

                            if (newTimer < 0) {
                                logger.i("DRIVER_REQUEST_TIMER: request_expired - Driver ${driver.driverID} bid expired")
                                clearNotification(driver.driverID)
                                iterator.remove()
                                changed = true
                            }
                        }

                        if (changed) {
                            val snapshot = ArrayList(driverList)
                            driverList.clear()
                            driverList.addAll(snapshot)
                        }
                    } else {
                        hasActiveDriverRequests = false
                        if (!isRequestTimerRunning && !showTryAgain && !showCancelConfirmDialog) {
                            startMainRequestTimer(countdownSeconds)
                        }
                    }
                }
            }
        }
        timerDriver?.scheduleAtFixedRate(driverTimerTaskETA, 1000, 1000)
    }

    private fun cancelDriverETATime() {
        cancelDriverETATimeOnly()
        stopMapRippleAnimation()
        cancelZoomOut()
    }

    /**
     * Cancels only the countdown timer and reveal timers
     * WITHOUT stopping the map ripple and zoom-out animations.
     */
    private fun cancelDriverETATimeOnly() {
        logger.i("DRIVER_REQUEST_TIMER: timer_cancelled - Stopping all countdown timers")
        stopMainRequestTimer()
        try {
            driverTimerTaskETA?.cancel()
            driverTimerTaskETA = null
            timerDriver?.cancel()
            timerDriver?.purge()
            timerDriver = null
        } catch (_: Exception) {
        }
        cancelDriverRevealTimer()
        cancelViewingRevealTimer()
    }

    companion object {
        /** Initial camera zoom — close-up on current location. */
        private const val ZOOM_START = 18f

        /** Target camera zoom — zoomed out over 30 seconds. */
        private const val ZOOM_END = 12f

        /** Duration (ms) for one zoom-out cycle. */
        private const val ZOOM_OUT_DURATION = 45_000L

        /** Number of native ripple circles. */
        private const val RIPPLE_COUNT = 3

        /** Ripple animation cycle duration (ms) — each circle expands over this time. */
        private const val RIPPLE_DURATION = 3_500L

        /** Max ripple radius in metres. */
        private const val RIPPLE_MAX_RADIUS = 5000.0

        /** Ripple fill color (light blue with transparency). */
        private const val RIPPLE_FILL_ALPHA = 40

        /** Ripple stroke color alpha. */
        private const val RIPPLE_STROKE_ALPHA = 60
    }

    // ── Ripple animation (native Circle-based — no black shadow) ──


    private fun rippleRadiusForCurrentZoom(): Double {
        val zoom = mMap?.cameraPosition?.zoom ?: effectiveZoomStart
        val lat = Math.toRadians(sourceLatitude)
        // metres-per-pixel at this zoom & latitude
        val metersPerPx = 156543.03392 * kotlin.math.cos(lat) / Math.pow(2.0, zoom.toDouble())
        val screenWidth = resources.displayMetrics.widthPixels
        return metersPerPx * screenWidth * 0.35   // 35 % of visible width
    }

    /**
     * Creates expanding ripple circles using native Google Maps Circle API.
     * Radius scales dynamically with the camera zoom so the ripple always
     * looks proportional — never covers the entire screen at high zoom.
     */
    private fun createRipple(distance: Double) {
        try {
            stopMapRippleAnimation()

            val currentLocation = LatLng(sourceLatitude, sourceLongitude)
            val map = mMap ?: return
            logger.d("createRipple: loc=$currentLocation")

            val baseColor = ContextCompat.getColor(this, R.color.light_blue)

            for (i in 0 until RIPPLE_COUNT) {
                val circle = map.addCircle(
                    CircleOptions()
                        .center(currentLocation)
                        .radius(0.0)
                        .fillColor(ColorUtils.setAlphaComponent(baseColor, RIPPLE_FILL_ALPHA))
                        .strokeColor(ColorUtils.setAlphaComponent(baseColor, RIPPLE_STROKE_ALPHA))
                        .strokeWidth(2f)
                )
                rippleCircles.add(circle)

                val animator = ValueAnimator.ofFloat(0f, 1f).apply {
                    duration = RIPPLE_DURATION
                    startDelay = (i * RIPPLE_DURATION / RIPPLE_COUNT)
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.RESTART
                    addUpdateListener { anim ->
                        val fraction = anim.animatedFraction
                        // Dynamic radius — proportional to visible map area at current zoom
                        val maxRadius = rippleRadiusForCurrentZoom()
                        circle.radius = maxRadius * fraction
                        // Fade out as it expands
                        val alpha = ((1f - fraction) * RIPPLE_FILL_ALPHA).toInt().coerceIn(0, 255)
                        val strokeAlpha =
                            ((1f - fraction) * RIPPLE_STROKE_ALPHA).toInt().coerceIn(0, 255)
                        circle.fillColor = ColorUtils.setAlphaComponent(baseColor, alpha)
                        circle.strokeColor = ColorUtils.setAlphaComponent(baseColor, strokeAlpha)
                    }
                    start()
                }
                rippleAnimators.add(animator)
            }
        } catch (e: Exception) {
            logger.e("createRipple error", e)
        }
    }

    private fun stopMapRippleAnimation() {
        try {
            rippleAnimators.forEach { it.cancel() }
            rippleAnimators.clear()
            rippleCircles.forEach { it.remove() }
            rippleCircles.clear()
        } catch (_: Exception) {
        }
    }

    // ── Looping zoom-out animation ──

    private val zoomOutHandler = Handler(Looper.getMainLooper())

    /** Guard against overlapping zoom cycles. */
    private var isZoomingOut = false

    private var effectiveZoomStart = ZOOM_START
    private var zoomAnimator: ValueAnimator? = null

    private fun startLoopingZoomOut() {
        val map = mMap ?: run {
            logger.w("startLoopingZoomOut: mMap is null, skipping")
            return
        }

        // Cancel any existing cycle first
        cancelZoomOut()

        isZoomingOut = true
        val location = LatLng(sourceLatitude, sourceLongitude)

        // Clamp ZOOM_START to max zoom available at this location (avoids grey tiles)
        val maxZoom = map.maxZoomLevel
        effectiveZoomStart = ZOOM_START.coerceAtMost(maxZoom)
        logger.d("startLoopingZoomOut: maxZoom=$maxZoom, effectiveStart=$effectiveZoomStart, end=$ZOOM_END at $location")

        // Focus camera on current location at max close-up zoom
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(location, effectiveZoomStart))

        // Start ripple once — it loops infinitely via ValueAnimator.INFINITE
        createRipple(RIPPLE_MAX_RADIUS)

        // Kick off the first zoom cycle
        startOneZoomCycle(location)
    }

    private fun startOneZoomCycle(location: LatLng) {
        if (!isZoomingOut) return
        val map = mMap ?: return

        zoomAnimator?.cancel()
        zoomAnimator = ValueAnimator.ofFloat(effectiveZoomStart, ZOOM_END).apply {
            duration = ZOOM_OUT_DURATION
            interpolator = android.view.animation.LinearInterpolator()
            addUpdateListener { animation ->
                if (!isZoomingOut) {
                    cancel()
                    return@addUpdateListener
                }
                val zoom = animation.animatedValue as Float
                try {
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(location, zoom))
                } catch (_: Exception) {
                }
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (!isZoomingOut) return
                    val currentMap = mMap ?: return
                    // Snap back to close-up and repeat
                    currentMap.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            location,
                            effectiveZoomStart
                        )
                    )
                    zoomOutHandler.postDelayed({ startOneZoomCycle(location) }, 500)
                }
            })
            start()
        }
    }

    private fun cancelZoomOut() {
        isZoomingOut = false
        zoomOutHandler.removeCallbacksAndMessages(null)
        zoomAnimator?.cancel()
        zoomAnimator = null
        // Stop any running camera animation so onFinish won't fire
        try {
            mMap?.stopAnimation()
        } catch (_: Exception) {
        }
    }

    private fun startProgressiveDriverReveal() {
        cancelDriverRevealTimer()
        driverRevealTimer = Timer()
        driverRevealTimer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    if (driverList.isNotEmpty() && visibleDriverCount < driverList.size) {
                        visibleDriverCount += 1
                    }
                }
            }
        }, 2000, 2000)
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
                    try {
                        callCheckStatus()
                    } catch (e: Exception) {
                        logger.e("checkStatus error", e)
                    }
                }
            }
            checkDriveStatusTimer?.scheduleAtFixedRate(
                checkDriveStatusTimerTask,
                interval,
                interval
            )
        } catch (_: Exception) {
        }
    }

    private fun cancelDriveStatusTimer() {
        try {
            checkDriveStatusTimerTask?.cancel()
            checkDriveStatusTimerTask = null
            checkDriveStatusTimer?.cancel()
            checkDriveStatusTimer?.purge()
            checkDriveStatusTimer = null
        } catch (_: Exception) {
        }
    }

    private fun callApiStartBid() {
        if (!MyApplication.getInstance().isOnline()) {
            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT)
                .show()
            return
        }
        if (!isFareValid()) return
        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        params["drop_location_address"] = destinationName
        params["ride_distance"] = distanceValue
        params["latitude"] = "$sourceLatitude"
        params["op_drop_latitude"] = "$destinationLatitude"
        params["pickup_location_address"] = AddressUtil.safeAddress(sourceName, "")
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
        val roundedFare = kotlin.math.round(enteredAmount).toLong().toString()
        params["fare"] = roundedFare
        // Always use the original base fare from the first request so retries
        // send the same customer_base_fare value as the initial bid.
        params["customer_base_fare"] = originalBaseFare.ifEmpty { mainFare }
        params["current_latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["current_longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        params["payment_preference"] =
            Preferences.get(this, Preferences.KEY_PAYMENT_PREFERENCE) ?: ""
        if (biddingStructure.isNotEmpty()) params["bidding_structure"] = biddingStructure

        val shortPickup = Preferences.get(this, Preferences.KEY_SOURCE_NAME_SHORT) ?: ""
        params["short_picup_address"] =
            shortPickup.ifEmpty { Preferences.get(this, Preferences.KEY_SOURCE_NAME) ?: "" }
        val shortDrop = Preferences.get(this, Preferences.KEY_DESTINATION_NAME_SHORT) ?: ""
        params["short_drop_address"] =
            shortDrop.ifEmpty { Preferences.get(this, Preferences.KEY_DESTINATION_NAME) ?: "" }

        HomeUtil().putDefaultParams(params)
        try {
            Preferences.save(this, "LAST_START_BID_PARAMS", Gson().toJson(params))
        } catch (e: Exception) {
            e.printStackTrace()
        }
        viewModel.startBid(params)
    }

    fun callAcceptRide(driverId: Long, fare: Double) {
        clearAllNotifications()
        showTryAgain = false
        if (!MyApplication.getInstance().isOnline()) return

        // Join engagement room immediately for real-time updates
        MyApplication.getInstance().getSocketRequestManager()?.setupDriverEtaSocket(sessionId)

        val params = buildCommonBidParams()
        val roundedFare = kotlin.math.round(fare).toLong().toString()
        params["fare"] = roundedFare
        params["driver_id"] = "$driverId"
        HomeUtil().putDefaultParams(params)
        viewModel.acceptDriver(params)
    }

    fun callDeclinedApi(driverId: Long, fare: Double) {
        clearNotification(driverId)
        driverList.removeAll { it.driverID == driverId }

        activeDriverRequestId = null
        logger.i("DRIVER_REQUEST_EXPIRED_OR_REJECTED: driverRequestId=$driverId, action=SHOW_TRY_AGAIN_IF_NO_ACTIVE_REQUEST")

        if (driverList.isEmpty()) {
            hasActiveDriverRequests = false
            requestCountdownRunning = false

            if (countdownSeconds <= 0) {
                showDriverRequest = false
                showTryAgainWithType("3")
            } else {
                showDriverRequest = true
                startMainRequestTimer(countdownSeconds)
            }
            logPopupState()

            logger.i("DECLINE_SUCCESS_STATE_AFTER: countdownSeconds=$countdownSeconds, driverListSize=${driverList.size}, showDriverRequest=$showDriverRequest, showTryAgain=$showTryAgain, showRouteMap=true")
        }
        if (!MyApplication.getInstance().isOnline()) return
        val params = buildCommonBidParams()
        val roundedFare = kotlin.math.round(enteredAmount).toLong().toString()
        params["fare"] = roundedFare
        params["customer_base_fare"] = originalBaseFare.ifEmpty { mainFare }
        params["last_fare"] = "$fare"
        params["driver_id"] = "$driverId"
        HomeUtil().putDefaultParams(params)
        viewModel.declineDriver(params)
    }

    private fun callCancelRequest() {
        clearAllNotifications()
        if (!MyApplication.getInstance().isOnline()) return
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
        if (!MyApplication.getInstance().isOnline()) return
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
        if (!MyApplication.getInstance().isOnline()) return
        val params = HashMap<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["country"] = MyApplication.getInstance().country()
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        params["login_type"] = "0"
        HomeUtil().putDefaultParams(params)
        Log.d("sdhfjshdfjh ", params.toList().toString())
        viewModel.getUserCurrentStatus(params)
    }

    private fun callCheckStatus() {
        if (!MyApplication.getInstance().isOnline()) return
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
        params["drop_location_address"] = AddressUtil.getActualDropAddress(this)
        params["ride_distance"] = distanceValue
        params["latitude"] = "$sourceLatitude"
        params["op_drop_latitude"] = "$destinationLatitude"

        params["pickup_location_address"] = AddressUtil.getActualPickupAddress(this)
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


    private fun handleUserStatusResponse(response: RideStatusResponse) {
        val gson = Gson()
        logger.d("StartBid: handleUserStatusResponse - flag=${response.flag}, sessionId=${response.sessionId}, sessionStarted=${response.sessionStarted}")

        // Synchronize ride coordinates and session data from response
        val wasMissingCoordinates = sourceLatitude == 0.0

        sourceLatitude = response.latitude ?: sourceLatitude
        sourceLongitude = response.longitude ?: sourceLongitude
        destinationLatitude = response.opDropLatitude ?: destinationLatitude
        destinationLongitude = response.opDropLongitude ?: destinationLongitude
        destinationName = AddressUtil.safeAddress(response.dropLocationAddress, destinationName)

        val newSource = response.pickupLocationAddress ?: ""
        val geocoded = Preferences.get(this, Preferences.KEY_CURRENT_LOCATION) ?: ""
        sourceName = if (AddressUtil.isPlaceHolderLabel(newSource, this)) {
            if (AddressUtil.isPlaceHolderLabel(geocoded, this)) sourceName else geocoded
        } else {
            newSource
        }
        sessionId = response.sessionId ?: sessionId
        currency = response.currency ?: currency
        enteredAmount = if (enteredAmount <= 0.0) (response.finalSettledFare
            ?: enteredAmount) else enteredAmount

        val responseMinFare = response.min_fare ?: 0.0
        // Lock fare bounds once set (either from intent or first valid status)
        if (minFare <= 0.0 && responseMinFare > 0.0) {
            minFare = responseMinFare
            Preferences.saveFloat(this, Preferences.KEY_ORIGINAL_MIN_FARE, minFare.toFloat())
        }

        val responseMaxFare = response.max_fare ?: 0.0
        if (maxFare <= 0.0 && responseMaxFare > 0.0) {
            maxFare = responseMaxFare
            Preferences.saveFloat(this, Preferences.KEY_ORIGINAL_MAX_FARE, maxFare.toFloat())
        }
        fareInterval = response.fare_interval ?: fareInterval
        regionId = response.regionId ?: regionId
        customerVat = response.customer_vat ?: customerVat
        refreshFareValidation()
        mainFare = "${response.finalSettledFare ?: enteredAmount}"

        // Update active bids if available
        if (response.activeBids?.isNotEmpty() == true) {
            activeBid = ArrayList(response.activeBids!!)
            // We NO LONGER clear driverList here! 
            // Clearing it causes flickering or hides the dialog if activeBids notificationLog is empty or delayed.
            parseActiveBidsFromIntent() // Re-parse to populate driverList
            
            // If we have active bids, ensure the correct UI state is set
            runOnUiThread {
                if (driverList.isNotEmpty()) {
                    if (!showDriverRequest) {
                        showDriverRequest = true
                        showFarePanel = false
                        startDriverCountdownTimer()
                    } else {
                        visibleDriverCount = driverList.size
                    }
                }
            }
        }

        // If coordinates were recovered, move camera and start animations
        if (wasMissingCoordinates && sourceLatitude != 0.0) {
            runOnUiThread {
                resetMapToInitialZoom()
                stopMapRippleAnimation()
                createRipple(rippleRadiusForCurrentZoom())
            }
        }

        // Check for encrypted data
        if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == response.flag) {
            val encUrls = Preferences.get(this, Preferences.ENCRYPTION_URLS) ?: ""
            if (encUrls.contains("get_current_user_status")) {
                val decrypted = EncryptionUtils.decrypt(response.encryptData ?: "")
                val decryptedResponse = gson.fromJson(decrypted, RideStatusResponse::class.java)
                handleUserStatusResponse(decryptedResponse)
                return
            }
        }

        // Flag 402 — bidding session timed out / no drivers found
        if (response.flag == 402) {
            logger.d("StartBid: flag=402 (Timeout) received. sessionStarted=${response.sessionStarted}, initialTimer=$initialTimer. Staying on TryAgain screen.")

            // Show Try Again dialog and STAY on screen (Requirement)
            // But ONLY if there are no pending driver offers to view AND the local timer is up.
            if (driverList.isEmpty() && countdownSeconds <= 0) {
                showTryAgainWithType("3")
            }
            return
        }


        // Flag 105 — active bidding session (drivers may still be bidding)
        if (response.flag == 105) {
            val sStarted = response.sessionStarted ?: 0
            val serverRemaining = (initialTimer - sStarted).coerceAtLeast(0)

            // TIMER_SYNC: Only update local countdown if the server offers more time than we have,
            // OR if our local timer is empty but the server says we still have time.
            // This preserves the "paused" time when bids expire.
            if (serverRemaining > countdownSeconds && driverList.isEmpty()) {
                countdownSeconds = serverRemaining
                countdownReceivedAt = System.currentTimeMillis() - (sStarted * 1000L)
                logger.i("DRIVER_REQUEST_TIMER: recalculated_remaining - Synchronized global timer: $countdownSeconds s")
            }
            Preferences.save(this, Preferences.LAST_RIDE_DATA, "")
            if (response.lastEngagementInfo != null) {
                val lastEngagement = response.lastEngagementInfo?.getOrNull(0) ?: run {
                    // Empty list — still in bidding, stay on screen
                    logger.d("Flag 105: empty lastEngagementInfo, staying on bidding screen")
                    return
                }
                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.STARTED.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagement.status
                ) {
                    // Ride accepted — navigate to arriving driver screen
                    cancelDriverETATime()
                    val engData = gson.toJson(lastEngagement)
                    Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, engData)
                    val i = Intent(this, HomeActivity::class.java).apply {
                        putExtra("RestoreActiveRide", true)
                        putExtra("PlayRideStartSound", true)
                        addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    startActivity(i)
                    activeBid.clear()
                    driverList.clear()
                    return
                } else {
                    // Engagement exists but not yet accepted — still bidding, stay on screen
                    logger.d("Flag 105: engagement status=${lastEngagement.status}, staying on bidding screen")
                    return
                }
            }
            // lastEngagementInfo is null — still in bidding, stay on screen
            logger.d("Flag 105: null lastEngagementInfo, staying on bidding screen")
            return
        }

        // Flag 132/5/107/178 — engagement data (ride accepted by driver via other means)
        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == response.flag ||
            response.flag == 132 ||
            response.flag == 5 || response.flag == 107 || response.flag == 178
        ) {
            Preferences.save(this, Preferences.LAST_RIDE_DATA, "")
            if (response.lastEngagementInfo != null) {
                val lastEngagement = response.lastEngagementInfo?.getOrNull(0) ?: return
                val engData = gson.toJson(lastEngagement)
                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.STARTED.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagement.status ||
                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagement.status
                ) {
                    cancelDriverETATime()
                    Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, engData)
                    val i = Intent(this, HomeActivity::class.java).apply {
                        putExtra("RestoreActiveRide", true)
                        putExtra("PlayRideStartSound", true)
                        addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    startActivity(i)
                    activeBid.clear()
                    driverList.clear()
                    return
                } else {
                    navigateToHome()
                    return
                }
            }
            return
        }

        if (response.flag == 134) {
            cancelDriverETATime()
            Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
            val lastRide = response.lastRide
            Preferences.save(this, Preferences.LAST_RIDE_DATA, gson.toJson(lastRide))

            val intent = Intent(this, RatingScreenActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
            return
        }

        if (response.flag == 101 || response.flag == 401) {
            cancelDriverETATime()
            Toast.makeText(this, response.error ?: "", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ChooseLoginActivity::class.java)
            intent.putExtra("no_anim", "yes")
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            return
        }

        // Default: navigate home (only for flags we don't recognize)
        if (response.flag != null &&
            response.flag != 105 && response.flag != 402 &&
            response.flag != 132 && response.flag != 5 &&
            response.flag != 107 && response.flag != 178
        ) {
            logger.d("Unhandled flag=${response.flag}, navigating to home")
            navigateToHome()
        }
    }

    private fun navigateToHome() {
        if (isNavigatingToHome) return
        isNavigatingToHome = true
        logger.d("StartBid: navigateToHome called, will navigate in 1s")
        cancelDriverETATime()
        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
        Preferences.save(this, Preferences.LAST_SESSION_DATA, "")
        Preferences.save(this, Preferences.KEY_ORIGINAL_MIN_FARE, "0")
        Preferences.save(this, Preferences.KEY_ORIGINAL_MAX_FARE, "0")
        Preferences.save(this, Preferences.KEY_ORIGINAL_ENTERED_AMOUNT, "0")
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, HomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }, 1000)
    }

    // ════════════════════════════════════════════════════════════════
    // More offers dialog
    // ════════════════════════════════════════════════════════════════
    private fun showTryAgainWithType(type: String) {
        // Stop all animations (timer, zoom, and ripple) when the dialog appears
        cancelDriverETATime()

        // Suppress ringtone for the "More Offers" / "Try Again" dialog.
        // Ringtone should only play for actual driver bids (Flag 301).
        callCancelRequestMissed()

        val moreOfferJson = Preferences.get(this, Preferences.KEY_MORE_OFFER) ?: ""
        if (moreOfferJson.isNotEmpty()) {
            val gson = GsonBuilder().create()
            moreOfferTexts = gson.fromJson(moreOfferJson, object : TypeToken<MORE_OFFER>() {}.type)
        }

        // Keep current map zoom instead of resetting it
        // resetMapToInitialZoom()

        showTryAgain = true
        showDriverRequest = false
        showCancelConfirmDialog = false
    }

    private fun resetMapToInitialZoom() {
        // Stop map zoom animation but keep ripple playing
        cancelZoomOut()

        mMap?.let { map ->
            val location = LatLng(sourceLatitude, sourceLongitude)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(location, effectiveZoomStart))
        }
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
            logger.e("logoutUser error", e)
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
                                    val encoded = routes.getJSONObject("overview_polyline")
                                        .getString("points")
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
                val url = Utils.makeURL(
                    key,
                    sourceLatitude,
                    sourceLongitude,
                    destinationLatitude,
                    destinationLongitude
                )
                callDirectionApi(url, next, modify)
            }

            mapName.equals("OPENSTREET", ignoreCase = true) -> callOpenStreetPolyline(next, modify)
            mapName.equals("SELFSERVER", ignoreCase = true) -> {
                val selfUrl = modify[next].info?.url ?: ""
                val url = Utils.makeURLForSelf(
                    selfUrl,
                    sourceLatitude,
                    sourceLongitude,
                    destinationLatitude,
                    destinationLongitude
                )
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
                    setPadding(150, 450, 150, 50)
                    animateCamera(
                        CameraUpdateFactory.newLatLngBounds(builder!!.build(), 150),
                        1500,
                        null
                    )
                    uiSettings.isScrollGesturesEnabled = false
                    uiSettings.isRotateGesturesEnabled = false
                    uiSettings.isTiltGesturesEnabled = false
                    uiSettings.isZoomControlsEnabled = false
                    uiSettings.isZoomGesturesEnabled = false
                }
            } catch (e: Exception) {
                logger.e("drawPolyline error", e)
            }
        }
    }


    @Composable
    private fun StartBidScreen() {
        Box(modifier = Modifier.fillMaxSize()) {
            // ── Google Map (SupportMapFragment via AndroidView) ──
            AndroidView(
                factory = { ctx ->
                    logger.d("AndroidView factory: creating FragmentContainerView")
                    val containerId = View.generateViewId()
                    FragmentContainerView(ctx).apply {
                        id = containerId
                        post {
                            if (isFinishing || isDestroyed) return@post
                            // Remove any stale fragment first
                            val existing = supportFragmentManager.findFragmentById(id)
                            if (existing != null) {
                                supportFragmentManager.beginTransaction()
                                    .remove(existing)
                                    .commitNowAllowingStateLoss()
                            }
                            val fragment = SupportMapFragment.newInstance()
                            supportFragmentManager.beginTransaction()
                                .replace(id, fragment)
                                .commitNowAllowingStateLoss()
                            fragment.getMapAsync(this@StartBidActivity)
                            logger.d("Map fragment committed, waiting for onMapReady")
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // ── Grey Shadow Scrim ──
            // Appears only when a dialog/offer panel is actually being shown to the user.
            val shouldShowShadow = showFarePanel || showTryAgain || showDriverRequest

            if (shouldShowShadow) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(enabled = true, onClick = { /* Consume clicks */ })
                )
            }


            // ── "Looking for drivers" overlay (top bar + driver viewing strip + driver list) ──
            if (showDriverRequest) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                ) {
                    LookingForDriversTopBar(
                        countdownSeconds = countdownSeconds,
                        initialTimer = initialTimer,
                        onCancelRequest = { showCancelConfirmDialog = true },
                        showTimer = driverList.isEmpty()
                    )

                    // ── Driver cards sliding down from below top bar ──
                    val driversToShow = driverList.take(visibleDriverCount)

                    // Show dummy viewing strip ONLY when no real driver bids are visible
                    if (driversToShow.isEmpty()) {
                        DriverViewingStrip(
                            viewingCount = viewingDriverCount,
                            avatars = viewingAvatars,
                            isMatchingNearby = isMatchingNearby
                        )
                    }

                    if (driversToShow.isNotEmpty()) {
                        // Transparent container — each DriverItemCard has its own white background
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            driversToShow.forEachIndexed { index, driver ->
                                AnimatedVisibility(
                                    visible = true,
                                    enter = slideInVertically(
                                        initialOffsetY = { -it },
                                        animationSpec = tween(
                                            durationMillis = 500,
                                            delayMillis = index * 300
                                        )
                                    ) + fadeIn(
                                        animationSpec = tween(
                                            durationMillis = 500,
                                            delayMillis = index * 300
                                        )
                                    )
                                ) {
                                    DriverItemCard(driver)
                                }
                            }
                        }
                    }
                }
            }

            // ── Bottom fare adjustment panel (new slider design) ──
            if (showFarePanel) {
                FareAdjustmentBottomSheet(
                    state = FareAdjustUiState(
                        currentFare = enteredAmount,
                        minFare = minFare,
                        maxFare = maxFare,
                        currency = currency,
                        fareErrorMessage = fareErrorMessage
                    ),
                    isRaiseFareLoading = isRaiseFareLoading,
                    isCancelLoading = isCancelLoading,
                    callbacks = FareAdjustCallbacks(
                        onFareChanged = { newFare ->
                            enteredAmount = newFare
                            refreshFareValidation()
                        },
                        onTryAgain = {
                            // Restart zoom from 24→12 immediately
                            if (isFareValid()) {
                                startLoopingZoomOut()
                                callApiStartBid()
                            }
                        },
                        onCancelRequest = { callCancelRequest() }
                    ),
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

            // ── More Offers Bottom Sheet (new slider design) ──
            if (showTryAgain) {
                MoreOffersBottomSheet(
                    state = MoreOffersUiState(
                        title = moreOfferTexts?.DINNOT ?: getString(R.string.didnt_find),
                        description = moreOfferTexts?.WE_RECOMMENT
                            ?: getString(R.string.recemmend_try_again),
                        getMoreOffersText = moreOfferTexts?.GETMORE_OFFER
                            ?: getString(R.string.try_again),
                        changeFareText = moreOfferTexts?.CHANGE_FARE
                            ?: getString(R.string.changes_fare),
                        cancelRequestText = moreOfferTexts?.CANCEL_REQUEST
                            ?: getString(R.string.cancel_request),
                        showChangeFare = slotHour.isNullOrEmpty(),
                        isCancelLoading = isCancelLoading
                    ),
                    fareState = FareAdjustUiState(
                        currentFare = enteredAmount,
                        minFare = minFare,
                        maxFare = maxFare,
                        currency = currency,
                        fareErrorMessage = fareErrorMessage
                    ),
                    callbacks = MoreOffersCallbacks(
                        onGetMoreOffers = {
                            if (MyApplication.getInstance().isOnline()) {
                                cancelDriverETATimeOnly()
                                showTryAgain = false
                                // Immediately restart zoom from 24→12 so user sees
                                // the animation reset when they tap "Try again"
                                startLoopingZoomOut()
                                callApiStartBid()
                            }
                        },
                        onChangeFare = {
                            if (MyApplication.getInstance().isOnline()) {
                                cancelDriverETATimeOnly()
                                showTryAgain = false
                                showFarePanel = true
                            }
                        },
                        onCancelRequest = {
                            if (MyApplication.getInstance().isOnline()) {
                                cancelDriverETATime()
                                callCancelRequest()
                            }
                        }
                    ),
                    onFareChanged = { newFare ->
                        enteredAmount = newFare
                        refreshFareValidation()
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        // ── Cancel Confirmation Dialog ──
        if (showCancelConfirmDialog) {
            CancelConfirmDialogContent()
        }

        // ── Checking Server Status Loader ──
        if (isCheckingServerStatus) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(com.inride.client.presentation.theme.InRideColors.DarkBlue.copy(alpha = 0.5f))
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = com.inride.client.presentation.theme.InRideColors.White
                )
            }
        }
    }

    private fun loadBiddingText() {
        biddingText = BiddingTextHelper.loadBiddingText(this)
    }

    private fun refreshFareValidation(): Boolean {
        if (minFare <= 0.0 || maxFare <= 0.0) {
            fareErrorMessage = null
            return true
        }

        val validation = BiddingTextHelper.validateFare(
            context = this,
            enteredFare = enteredAmount,
            minFare = minFare,
            maxFare = maxFare,
            biddingText = biddingText
        )
        fareErrorMessage = validation.message
        return validation.type == "valid"
    }

    private fun isFareValid(): Boolean = refreshFareValidation()

    // ── Single Driver Card (matches screenshot design) ────────────
    @Composable
    private fun DriverItemCard(driver: RideRequestDriverList) {
        val currencySymbol = Preferences.get(this@StartBidActivity, Preferences.CURRENCY) ?: ""

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Driver image
                    AsyncImage(
                        model = driver.driverImage.ifEmpty { null },
                        contentDescription = stringResource(R.string.driver),
                        placeholder = painterResource(R.drawable.ic_driver),
                        error = painterResource(R.drawable.ic_driver),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Left column: vehicle, name, rating
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        // Vehicle: "Brand - Model"
                        PoppinsText(
                            text = "${driver.brand} - ${driver.model}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        // Driver name + ride count
                        PoppinsText(
                            text = "${driver.driverName} (${driver.total_ride_taken} ${getString(R.string.rides)})",
                            fontSize = 14.sp,
                            color = InRideColors.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        // Rating
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.star_ic),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            PoppinsText(
                                text = "%.1f".format(driver.rating),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = InRideColors.Black
                            )
                        }
                    }

                    // Right column: fare, time, distance
                    Column(horizontalAlignment = Alignment.End) {
                        PoppinsText(
                            text = "$currencySymbol ${driver.driverFare}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (driver.isSamePrice) InRideColors.Green else InRideColors.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        PoppinsText(
                            text = Utils.getLocalizedTime(this@StartBidActivity, driver.pickupTime),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        PoppinsText(
                            text = Utils.getLocalizedDistance(
                                this@StartBidActivity,
                                driver.pickupDistance
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.Black
                        )
                    }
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

                Spacer(modifier = Modifier.height(12.dp))

                // Accept / Decline buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!driver.isAcceptclick) {
                        PoppinsButton(
                            text = stringResource(R.string.declined),
                            onClick = {
                                logger.i("DRIVER_REQUEST_TIMER: timer_cancelled - Driver ${driver.driverID} bid declined by user")
                                driver.driverTimer = 0
                                callDeclinedApi(driver.driverID, driver.driverFare)
                            },
                            modifier = Modifier.weight(1f),
                            backgroundColor = Color.White,
                            textColor = InRideColors.BlueLight,
                            borderColor = InRideColors.BlueLight,
                            cornerRadius = 24.dp,
                            height = 44.dp
                        )
                        // Accept button with depleting timer animation
                        AcceptButtonWithTimer(
                            text = stringResource(R.string.accept),
                            fraction = if (driver.driverActualTimer > 0)
                                driver.driverTimer.toFloat() / driver.driverActualTimer.toFloat()
                            else 1f,
                            onClick = {
                                if (isAcceptingBid) return@AcceptButtonWithTimer
                                isAcceptingBid = true
                                driver.isAcceptclick = true
                                // Immediately join the engagement room using sessionId to be ready for ETA updates
                                if (sessionId != 0) {
                                    MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()
                                        ?.setupDriverEtaSocket(sessionId)
                                }
                                callAcceptRide(driver.driverID, driver.driverFare)
                                // Force recompose
                                val snapshot = ArrayList(driverList)
                                driverList.clear()
                                driverList.addAll(snapshot)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Disabled decline button
                        PoppinsButton(
                            text = stringResource(R.string.declined),
                            onClick = {},
                            isEnabled = false,
                            modifier = Modifier.weight(1f),
                            cornerRadius = 24.dp,
                            height = 44.dp
                        )
                        // Accept button with loading spinner (same half-width)
                        PoppinsButton(
                            text = "",
                            onClick = {},
                            isLoading = true,
                            modifier = Modifier.weight(1f),
                            backgroundColor = InRideColors.DarkBlue,
                            cornerRadius = 24.dp,
                            height = 44.dp
                        )
                    }
                }
            }
        }
    }

    // ── Cancel Confirm Dialog ─────────────────────────────────────
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun CancelConfirmDialogContent() {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showCancelConfirmDialog = false },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            dragHandle = null,
            scrimColor = Color(0x99000000)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 16.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Illustration
                Image(
                    painter = painterResource(R.drawable.cancel_ride),
                    contentDescription = null,
                    modifier = Modifier.size(160.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                PoppinsText(
                    text = stringResource(R.string.cancel_your_ride),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                PoppinsText(
                    text = stringResource(R.string.cancelling),
                    fontSize = 13.sp,
                    color = Color(0xFF757575),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // "Cancel Ride" — red pill
                    PoppinsButton(
                        text = stringResource(R.string.cancel_ride),
                        onClick = {
                            isCancelConfirmLoading = true
                            callCancelRequest()
                        },
                        isLoading = isCancelConfirmLoading,
                        isEnabled = !isCancelConfirmLoading,
                        backgroundColor = Color(0xFFC62828),
                        textColor = Color.White,
                        cornerRadius = 28.dp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // "No, keep my ride" — gray pill
                    PoppinsButton(
                        text = stringResource(R.string.keep_seaerching),
                        onClick = { showCancelConfirmDialog = false },
                        isEnabled = !isCancelConfirmLoading,
                        backgroundColor = Color(0xFFF2F2F5),
                        textColor = InRideColors.Black,
                        cornerRadius = 28.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
