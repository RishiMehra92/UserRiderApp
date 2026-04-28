package com.inride.client.presentation.arriving

import android.Manifest
import android.app.ActivityManager
import android.app.Dialog
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.DisplayMetrics
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.SocketDebugOverlay
import com.inride.client.core.network.socket.SocketConnectionStatusEvent
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.NestedScrollView
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.google.maps.android.PolyUtil
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.Preferences.clearPreference
import com.inride.client.core.common.Preferences.get
import com.inride.client.core.common.Preferences.save
import com.inride.client.core.common.PushFlags
import com.inride.client.core.database.LocationModel
import com.inride.client.core.fcm.GCMIntentService.Companion.getNotificationManager
import com.inride.client.core.fcm.NotificationConstant
import com.inride.client.core.location.IBaseLocationListener
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.network.socket.CustomerArrivedSocket
import com.inride.client.core.util.ASSL.Companion.Xscale
import com.inride.client.core.util.ASSL.Companion.Yscale
import com.inride.client.core.util.DateOperations.CurrentDateChange
import com.inride.client.core.util.DateOperations.addCalendarFieldValueToDateTime
import com.inride.client.core.util.DateOperations.getTimeDifference
import com.inride.client.core.util.DateOperations.parseDateChange
import com.inride.client.core.util.EncryptionUtils.decrypt
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
import com.inride.client.core.util.LocationRoutingPolicy
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.AppToast
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.core.util.MyApplication.Companion.getInstance
import com.inride.client.core.util.Utils
import com.inride.client.core.util.Utils.decodePoly
import com.inride.client.core.util.Utils.extractLatLngFromSelfServer
import com.inride.client.core.util.Utils.getCurrentTime
import com.inride.client.core.util.Utils.getLatLngListFromOSM
import com.inride.client.core.util.Utils.getTimeDifferenceInMillis
import com.inride.client.core.util.Utils.hideKeyboard
import com.inride.client.core.util.Utils.logoutUser
import com.inride.client.core.util.Utils.makeURL
import com.inride.client.core.util.Utils.makeURLForSelf
import com.inride.client.core.util.Utils.parseDateToyyyMMdd
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.EventCurrentLocation
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.verifyOTP.Datum
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.domain.models.verifyOTP.UserCurrentStatus
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.presentation.activity.CallActivity
import com.inride.client.presentation.activity.ChatActivity
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.auth.splash.SplashScreenActivity
 import com.inride.client.presentation.composables.DialogBridge
import com.inride.client.presentation.composables.DialogBridge.OfferFareCallback
import com.inride.client.presentation.composables.DialogBridge.showFareRequestDialogReturning
import com.inride.client.presentation.composables.DialogBridge.showTimeoutDialog
import com.inride.client.presentation.home.helper.CancelRideHelper
import com.inride.client.presentation.home.helper.MarkerHelper
import com.inride.client.presentation.rating.RatingScreenActivity
import de.hdodenhof.circleimageview.CircleImageView
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

import org.greenrobot.eventbus.EventBus
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.Timer
import java.util.TimerTask
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.min
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.inride.client.core.fcm.GCMIntentService
import com.inride.client.home.movecar.AnimationCarUtils
import com.inride.client.presentation.adapters.ui.DialogTryAgainBridge
import com.inride.client.presentation.arriving.helper.EditDestinationHelper
import com.inride.client.presentation.arriving.model.*
 import com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel
import com.inride.client.presentation.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

@AndroidEntryPoint
class ArrvingDriverActivity : BaseActivity(), OnMapReadyCallback, IBaseLocationListener {
    var mContext: Context = this
    private var mMap: GoogleMap? = null

    // ─── MVVM ViewModel ─────────────────────────────────────────────────
    private val viewModel: ArrivingDriverViewModel by viewModels()
    override val logger = AppLogger.create<ArrvingDriverActivity>()

    // ─── Place Picker (Set on Map) for updating pickup location ─────────
    val placePickerState = com.inride.client.presentation.home.ui.PlacePickerState()
    private var selectedPickupLat: Double = 0.0
    private var selectedPickupLng: Double = 0.0
    private var selectedPickupAddress: String = ""
    private var originalCameraIdleListener: GoogleMap.OnCameraIdleListener? = null
    var sourceLatitude: Double = 0.0
    var destinationLatitude: Double = 0.0
    var sourceLongitude: Double = 0.0
    var destinationLongitude: Double = 0.0
    var currentLatitude: Double = 0.0
    var currentLongitude: Double = 0.0
    var timeDifference: Int = 0
    var difference_In_Days: Long = 0
    var driverLatitude: Double = 0.0
    var driverLongitude: Double = 0.0
    var rorLatitude: Double = 0.0
    var rorLongitude: Double = 0.0
    
    // ── Auto-recenter state ──
    private var isUserMovingMap = false
    private val recenterHandler = Handler(Looper.getMainLooper())
    private val recenterRunnable = Runnable {
        logger.d("recenterRunnable: Auto-recentering map...")
        isUserMovingMap = false
        refreshMarkersAndPolyline(isInitialZoom = true)
    }
    private var currentBottomSheetHeight = 0
    var pathToDropLocationPolylineOptions: PolylineOptions? = null
    var pathToDropLocationPolyline: Polyline? = null
    var screenHeight: Int = 0

    private var mapPlaceholder: ImageView? = null
    var driverNumber: String? = ""
    var engagementID: String = ""
    var shareEncyryptedId: String = ""
    var driverID: String = ""
    var currentStatus: Int = 0
    var isRoR: Boolean = false
    private var cancelRideHelper: CancelRideHelper? = null
    private var editDestinationHelper:  EditDestinationHelper? = null
    var driverLocationMarker: Marker? = null
    private var isMapInitialized = false
    var lastEngagementInfo: LastEngagementInfo? = null
    var userCurrentStatus: UserCurrentStatus? = null
    var userimage: String? = ""
    var carImageIcon: Bitmap? = null
    var driverName: String? = ""
    var driverCarPlate: String? = ""
    var driverETA: Int = 0
    var mapFragment: SupportMapFragment? = null
    var sessionid: String = ""
    var sessionTimer: Int = 40

    private var socketDebugOverlay: SocketDebugOverlay? = null
    private var isDriverCancelNavigationInProgress: Boolean = false
    private var hasAppliedInitialRestoreCamera: Boolean = false
    private var lastCameraBoundsKey: String = ""
    private var lastCameraAnimateAtMs: Long = 0L
    private var inFlightPolylineRouteKey: String? = null
    private var cachedPolylineRouteKey: String? = null
    private var cachedPolylinePoints: List<LatLng>? = null
    private var isLiveLocationUpdatesActive: Boolean = false
    private val liveLocationRequest: LocationRequest by lazy {
        LocationRequest.create().apply {
            interval = 6000L
            fastestInterval = 4000L
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }
    }
    private val liveLocationCallback: LocationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            for (location in locationResult.locations) {
                handleLiveUserLocation(location, "fused_callback")
            }
        }
    }

    // ─── UI ELEMENTS (Migrated from legacy layout) ───────────────────
    private var llNoRegionFound: RelativeLayout? = null
    private var messagge: TextView? = null
    private var vvCouponCode: View? = null
    private var relativeLayoutInRideCoupon: RelativeLayout? = null
    private var textViewInRidePromoName: TextView? = null
    private var textViewInRideState: TextView? = null
    private var textViewInRideDriverCarNumber: TextView? = null
    private var textViewInRideDriverName: TextView? = null
     private var buttonCallDriver: RelativeLayout? = null
    private var llCancelRide: RelativeLayout? = null
    private var backgroundTransparent: RelativeLayout? = null
     private var lblVehiclePlate: TextView? = null
    private var lblVehicle_Model: TextView? = null
    private var lblVehicleColor: TextView? = null
    private var tvPickup2: TextView? = null
    private var tvDropLoc: TextView? = null
    private var textViewPayAmount: TextView? = null
    private var tvRemainingMessage: TextView? = null
    private var imageViewInRideDriver: CircleImageView? = null

    private var Time_toReac: String = "0"
    private var llDropLocationFinal: RelativeLayout? = null
    private var rrUpdateFare: RelativeLayout? = null
    private var relDriverFinishAnother: RelativeLayout? = null
    private var moveCarInitialSource: LatLng? = null
    private var moveCarCurrentSource: LatLng? = null
    private var moveCarDestination: LatLng? = null
    private var ll_Chat: LinearLayout? = null
    private var buttonSafty: LinearLayout? = null
    private var scView: ScrollView? = null
    private var tvLogs: TextView? = null
    private var lottiChat: LottieAnimationView? = null
    private var fromUpdatefare: Boolean = false
    private var buttonInrideAudio: LinearLayout? = null
    private var islocationUpdate: Boolean = false
    /** Suppresses callApiLoginAccessToken in onResume() when returning from PlacePickerActivity.
     *  Prevents login redirect caused by onResume() running before onActivityResult(102). */
    private var isReturningFromPlacePicker: Boolean = false
    private var nestedscroll: NestedScrollView? = null
    private var pdLoadingAnimation: LottieAnimationView? = null
    private var pdLoading: LottieAnimationView? = null
    private var pdLoadingSafety: ProgressBar? = null
    private var rr_emergencyAssist: RelativeLayout? = null
    private var rr_shareDetailsRide: RelativeLayout? = null
    private var btnPhoneEmergency: RelativeLayout? = null
    private var txt_rideAddress: TextView? = null
    private var car_details_txt: TextView? = null
    private var imgChat: ImageView? = null
    private var rr_card_one: RelativeLayout? = null
    private var rr_card_two_looking: LinearLayout? = null
    private var progressLine: ProgressBar? = null
    private var tvCancelRide: TextView? = null
    private var relCustomerWarningMessage: RelativeLayout? = null
    private var tvCustomerWarning: TextView? = null
    private var relPaidWaitingTime: RelativeLayout? = null
    private var tvPaidWaitingTime: TextView? = null
    private var vvPaidTimer: View? = null
    private var tvLblFreeTime: TextView? = null
    private var tvLblPaidTime: TextView? = null
    private var relWaitingTime: RelativeLayout? = null
    private var tvFreeWaitingTime: TextView? = null
    private var vvFreeTimer: View? = null
    private var cardCompanyInfo: CardView? = null
    private var tvTaxiCompany: TextView? = null
    private var tvLicenseNo: TextView? = null
    private var tvCompanyRating: TextView? = null
    private var btnCurrentPolyline: RelativeLayout? = null
    private var tryAgainDialog: Dialog? = null
    private var isFirstUpdateAfterResume = false
    private var isCameraResumeFocused = false

    private var slidingLayoutAssigning: ConstraintLayout? = null
    private var slidingLayoutSafty: ConstraintLayout? = null
    private var slidingLayoutEmegrency: ConstraintLayout? = null
    private var bottomSheetBehaviorCallEmergency: BottomSheetBehavior<ConstraintLayout>? = null
    private var bottomSheetBehavior: BottomSheetBehavior<ConstraintLayout>? = null
    private var cancel_button: ImageView? = null
    private var cancel_button_emergency: ImageView? = null
    private var vvBaseLine2: View? = null
    private var tvCallSafety: TextView? = null
    private var tvDisableSafety: TextView? = null
    private var lastClickTime: Long = 0
    private var tvMesageSafety: TextView? = null

    private var timerDriver: Timer? = null


    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Pre-warm the Maps renderer so getMapAsync completes faster.
        // MapsInitializer is idempotent — safe to call even if already initialized.
        try {
            MapsInitializer.initialize(applicationContext, MapsInitializer.Renderer.LATEST) { renderer ->
                logger.d("MapWarmup: ArrivingDriver renderer initialized: $renderer")
            }
        } catch (e: Exception) {
            logger.w("MapWarmup: renderer init failed", e)
        }
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        setContentView(R.layout.activity_arriving_driver)
        screenHeight = displayMetrics.heightPixels

//        if (BuildConfig.DEBUG) {
//            socketDebugOverlay = SocketDebugOverlay(this)
//        }

        if (get(mContext, Preferences.KEY_LATITUDE) != "") {
            currentLatitude = (get(mContext, Preferences.KEY_LATITUDE) ?: "0.0").toDouble()
            currentLongitude = (get(mContext, Preferences.KEY_LONGITUDE) ?: "0.0").toDouble()
        }
        // Seed coordinates from cached active-ride data so map can start near ride location
        // instead of showing world/default zoom while API/socket refreshes.
        seedCoordinatesFromCachedEngagement()

        // Map placeholder — animate zoom-out while map tiles load
        mapPlaceholder = findViewById(R.id.mapPlaceholder)
        startMapPlaceholderZoomOut()

        cancelRideHelper = CancelRideHelper(this)
        editDestinationHelper = com.inride.client.presentation.arriving.helper.EditDestinationHelper(this) { loc, lat, lng ->
            // Same logic as onActivityResult requestCode==101
            islocationUpdate = true
            destinationLatitude = lat.toDoubleOrNull() ?: 0.0
            destinationLongitude = lng.toDoubleOrNull() ?: 0.0
            driverETA = 0
            viewModel.updateDestination(destinationLatitude, destinationLongitude, loc)
            refreshMarkersAndPolyline(isInitialZoom = false)
            callApiLoginAccessToken(this, "")
        }
        mapFragment = supportFragmentManager
            .findFragmentById(R.id.googleMap) as SupportMapFragment?

        // ────────────────────────────────────────────────────────────────

        FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    if (task.isComplete) {
                        logger.e("DeviceToken: onComplete: new Token got: ${task.result}")
                        Preferences.save(
                            mContext,
                            Preferences.KEY_DEVICE_TOKEN,
                            task.getResult()!!
                        )
                    }
                }
            }
        // ─── COMPOSE CONTENT ───────────────────────────────────────────
        setupComposeBottomSheet()
        // ────────────────────────────────────────────────────────────────

        if (get(mContext, Preferences.LAST_SESSION_DATA) != "") {
            callApiLoginAccessToken(mContext, "")
        }

        // ─── VIEW INITIALIZATIONS (Migrated from legacy layout) ───────
        // Note: These IDs are from a legacy layout that has been replaced by Compose. 
        // Initializing them to null as they no longer exist in activity_arriving_driver.xml
        /*
        tvCompanyRating = findViewById(R.id.tvCompanyRating)
        tvLicenseNo = findViewById(R.id.tvLicenseNo)
        tvTaxiCompany = findViewById(R.id.tvTaxiCompany)
        cardCompanyInfo = findViewById(R.id.cardCompanyInfo)
        txt_rideAddress = findViewById(R.id.txt_rideAddress)
        car_details_txt = findViewById(R.id.car_details_txt)
        btnPhoneEmergency = findViewById(R.id.btnPhoneEmergency)
        imgChat = findViewById(R.id.imgChat)
        lottiChat = findViewById(R.id.lottiChat)
        scView = findViewById(R.id.scView)
        relCustomerWarningMessage = findViewById(R.id.relCustomerWarningMessage)
        tvCustomerWarning = findViewById(R.id.tvCustomerWarning)

        relPaidWaitingTime = findViewById(R.id.relPaidWaitingTime)
        tvPaidWaitingTime = findViewById(R.id.tvPaidWaitingTime)
        vvPaidTimer = findViewById(R.id.vvPaidTimer)
        tvLblFreeTime = findViewById(R.id.tvLblFreeTime)
        tvLblPaidTime = findViewById(R.id.tvLblPaidTime)

        relWaitingTime = findViewById(R.id.relWaitingTime)
        tvFreeWaitingTime = findViewById(R.id.tvFreeWaitingTime)
        vvFreeTimer = findViewById(R.id.vvFreeTimer)

        tvCallSafety = findViewById(R.id.tvCallSafety)
        tvDisableSafety = findViewById(R.id.tvDisableSafety)
        tvMesageSafety = findViewById(R.id.tvMesageSafety)

        tvLogs = findViewById(R.id.tvLogs)
        tvCancelRide = findViewById(R.id.tvCancelRide)
        rr_shareDetailsRide = findViewById(R.id.rr_shareDetailsRide)
        rr_card_one = findViewById(R.id.rr_card_one)
        rr_card_two_looking = findViewById(R.id.rr_card_two_looking)
        progressLine = findViewById(R.id.progressLine)
        buttonInrideAudio = findViewById(R.id.buttonInrideAudio)
        rr_emergencyAssist = findViewById(R.id.rr_emergencyAssist)
        textViewPayAmount = findViewById(R.id.tv_PayAmount)
        tvRemainingMessage = findViewById(R.id.tvRemainingMessage)
        tvDropLoc = findViewById(R.id.tvDropLoc)
        val typeface = ResourcesCompat.getFont(this, R.font.poppins_regular)
        tvDropLoc?.typeface = typeface
        tvPickup2 = findViewById(R.id.tvPickup2)
        lblVehiclePlate = findViewById(R.id.lblVehiclePlate)
        lblVehicle_Model = findViewById(R.id.lblVehicle_Model)
        lblVehicleColor = findViewById(R.id.lblVehicleColor)
        sos_pdLoadingDisable = findViewById(R.id.sos_pdLoadingDisable)
        pdLoadingSafety = findViewById(R.id.pdLoadingSafety)
        txt_call_number = findViewById(R.id.txt_call_number)
        vvBaseLine2 = findViewById(R.id.vvBaseLine2)
        buttonSafty = findViewById(R.id.buttonSafty)
        slidingLayoutAssigning = findViewById(R.id.slidingLayoutAssigning)
        slidingLayoutSafty = findViewById(R.id.slidingLayoutSafty)
        slidingLayoutEmegrency = findViewById(R.id.slidingLayoutEmegrency)

        slidingLayoutEmegrency?.let {
            bottomSheetBehaviorCallEmergency = BottomSheetBehavior.from(it)
        }
        slidingLayoutAssigning?.let {
            bottomSheetBehavior = BottomSheetBehavior.from(it)
        }

        btnCurrentPolyline = findViewById(R.id.btnCurrentPolyline)
        cancel_button = findViewById(R.id.cancel_button_safty)
        cancel_button_emergency = findViewById(R.id.cancel_button_emergency)
        vvCouponCode = findViewById(R.id.vvCouponCode)
        relativeLayoutInRideCoupon = findViewById(R.id.relativeLayoutInRideCoupon)
        llNoRegionFound = findViewById(R.id.llNoRegionFound)
        messagge = findViewById(R.id.messagge)
        textViewInRidePromoName = findViewById(R.id.textViewInRidePromoName)
        tvTest = findViewById(R.id.tvTest)
        textViewInRideState = findViewById(R.id.textViewInRideState)
        textViewInRideDriverCarNumber = findViewById(R.id.textViewInRideDriverCarNumber)
        textViewInRideDriverName = findViewById(R.id.textViewInRideDriverName)
        buttonCallDriver = findViewById(R.id.buttonCallDriver)
        llDriverImage = findViewById(R.id.llDriverImage)
        llCancelRide = findViewById(R.id.llCancelRide)
        backgroundTransparent = findViewById(R.id.backgroundTransparent)
        backgroundTransparent_second = findViewById(R.id.backgroundTransparent_second)
        imageViewInRideDriver = findViewById(R.id.imageViewInRideDriver)
        llDropLocationFinal = findViewById(R.id.llDropLocationFinal)
        rrUpdateFare = findViewById(R.id.rrUpdateFare)
        relDriverFinishAnother = findViewById(R.id.relDriverFinishAnother)
        nestedscroll = findViewById(R.id.nestedscroll)
        ll_Chat = findViewById(R.id.ll_Chat)
        pdLoadingAnimation = findViewById(R.id.pdLoadingAnimation)
        */
        // pdLoading = findViewById(R.id.pdLoading)
    }

    fun getCurretDateAndTimeForRide(scheduleDate: String): Long {
        // Use plain 24-hour format with Locale.ENGLISH.
        // Previously used "yyyy-MM-dd HH:mm:ss a" with Locale.getDefault() which
        // produced strings like "15:34:22 PM" — an invalid mix of 24-hour clock
        // and AM/PM marker that caused ParseException in CurrentDateChange.
        val currentdate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
        val cdate = currentdate.format(Date())
        val end_date: String = getFormattedCurrentDateTime(cdate)
        val start_date: String = getFormattedDateTime(scheduleDate)

        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
        try {
            val d1 = sdf.parse(start_date)
            val d2 = sdf.parse(end_date)
            val difference_In_Time = d2!!.time - d1!!.time

            // Calculate time difference in
            // seconds, minutes, hours, years,
            // and days
            val difference_In_Minutes = (difference_In_Time / (1000 * 60)) % 60

            val _difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24

            val _difference_In_Years = (difference_In_Time / (1000L * 60 * 60 * 24 * 365))

            difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365

            // Print the date difference in
            // years, in days, in hours, in
            // minutes, and in seconds
            return difference_In_Minutes
        } catch (e: ParseException) {
            logger.e("Error parsing date for ride", e)
        }
        return 0
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101) {
            // Legacy path (no longer triggered — EditDestinationHelper handles via callback)
            if (data != null) {
                islocationUpdate = true
                val sds = data.getStringExtra("loc")
                destinationLatitude = (data.getStringExtra("drop_lat") ?: "0").toDouble()
                destinationLongitude = (data.getStringExtra("drop_long") ?: "0").toDouble()
                driverETA = 0
                viewModel.updateDestination(destinationLatitude, destinationLongitude, sds ?: "")
                refreshMarkersAndPolyline(isInitialZoom = false)
                callApiLoginAccessToken(this, "")
            }
        } else if (requestCode == com.inride.client.presentation.arriving.helper.EditDestinationHelper.PLACE_PICKER_REQUEST_CODE) {
            // Place picker result from EditDestinationHelper's openDropPlacePicker()
            if (resultCode == RESULT_OK && data != null) {
                val fullAddress = data.getStringExtra("fullAddress") ?: ""
                val dropLat = data.getDoubleExtra("sourceLatitude", 0.0)
                val dropLng = data.getDoubleExtra("sourceLongitude", 0.0)
                editDestinationHelper?.handlePlacePickerResult(fullAddress, dropLat, dropLng)
            }
        } else if (requestCode == 102) {
            // Update pickup location result from PlacePickerActivity.
            // Clear the flag first — we're back on this screen regardless of result.
            isReturningFromPlacePicker = false

            if (resultCode == RESULT_OK && data != null) {
                val newPickup = data.getStringExtra("fullAddress") ?: ""
                val pickupLat = data.getDoubleExtra("sourceLatitude", 0.0)
                val pickupLong = data.getDoubleExtra("sourceLongitude", 0.0)

                if (pickupLat != 0.0 && pickupLong != 0.0) {
                    viewModel.updatePickupLocation(pickupLat, pickupLong, newPickup)
                }
            }
        }
    }


    private val HOME_MARKER_ZINDEX = 2.0f

    fun generateImageToBitmap(markerUrl: String?) {
        logger.d("generateImageToBitmap started")
        if (!TextUtils.isEmpty(markerUrl)) {
            logger.d("markerUrl is not empty")
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    Glide.with(mContext)
                        .asBitmap()
                        .load(markerUrl)
                        .into(object : CustomTarget<Bitmap?>(60, 114) {
                            override fun onResourceReady(
                                resource11: Bitmap,
                                transition: Transition<in Bitmap?>?
                            ) {
                                logger.d("Glide onResourceReady")
                                carImageIcon = resource11
                                refreshMarkersAndPolyline() // Trigger refresh once icon is ready
                                logger.d("onResourceReady: bitmap updated")
                            }

                            override fun onLoadCleared(placeholder: Drawable?) {
                                logger.d("Glide onLoadCleared")
                            }

                            override fun onLoadFailed(errorDrawable: Drawable?) {
                                logger.e("Glide onLoadFailed")
                                super.onLoadFailed(errorDrawable)
                            }
                        })
                } catch (e: Exception) {
                    logger.e("markerCreate error", e)
                    e.printStackTrace()
                }
            }, 100)
        }
    }

    fun getAssignedDriverCarMarkerOptions(line: String, driverInfo: LatLng): Marker {
        logger.d("getAssignedDriverCarMarkerOptions: $line")
        val markerOptions1 = MarkerOptions()

        markerOptions1.position(driverInfo)
        markerOptions1.anchor(0.5f, 0.5f)
        markerOptions1.zIndex(HOME_MARKER_ZINDEX)
        if (carImageIcon != null) {
            logger.d("Using carImageIcon for marker")
            markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(carImageIcon!!))
        } else {
            val bmp = BitmapFactory.decodeResource(
                mContext.resources,
                R.drawable.ic_car_marker
            )
            markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(bmp))
        }
        return mMap!!.addMarker(markerOptions1)!!
        // return driverInfo.addMarkerToMap(driverInfo.getMarkerUrl(), this, map, markerOptions1);
    }


    fun updateDriverCarMarkerOptions(b: Bitmap?) {
        logger.d("updateDriverCarMarkerOptions: lat=$driverLatitude")
        if (sourceLatitude != driverLatitude) {
            val markerOptions1 = MarkerOptions()
            val driverInfo = LatLng(driverLatitude, driverLongitude)
            markerOptions1.position(driverInfo)
            markerOptions1.anchor(0.5f, 0.5f)
            markerOptions1.zIndex(HOME_MARKER_ZINDEX)
            if (b != null) {
                logger.d("Updating driver marker icon")
                markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(b))
            } else {
                val bmp = BitmapFactory.decodeResource(
                    mContext.resources,
                    R.drawable.ic_car_marker
                )
                markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(bmp))
            }

            logger.d("Current customer markers size: ${markersCustomers?.size ?: 0}")

            if ((markersCustomers?.size ?: 0) > 0) {
                for (i in markersCustomers!!.indices) {
                    if (markersCustomers[i].tag != null && markersCustomers[i].tag
                            .toString() == "driverMarker"
                    ) {
                        markersCustomers[i].remove()
                        break
                    }
                }
            }

            addCustomerMarker(mMap!!.addMarker(markerOptions1)!!, "driverMarker")
        }
        // return driverInfo.addMarkerToMap(driverInfo.getMarkerUrl(), this, map, markerOptions1);
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        if (!isMapInitialized) {
            // ─── First-time map setup (only once) ───
            mMap!!.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))

            // Padding in dp like MapHelper.kt: horizontal=40dp, top=70dp
            // Keeps polyline markers away from screen edges same as Home screen
            val dp = resources.displayMetrics.density
            val bottomPad = maxOf(currentBottomSheetHeight, (screenHeight * 0.45f).toInt()) + (16 * dp).toInt()
            val horizontalPad = (40 * dp).toInt()
            val topPad = (70 * dp).toInt()
            mMap!!.setPadding(horizontalPad, topPad, horizontalPad, bottomPad)
            mMap!!.uiSettings.isRotateGesturesEnabled = false

            mMap!!.setOnCameraMoveStartedListener { reason ->
                if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) {
                    logger.d("onCameraMoveStarted: User gestured on map. Starting auto-recenter timer.")
                    startAutoRecenterTimer()
                }
            }

            mMap!!.setOnCameraIdleListener {
                mMap!!.uiSettings.isScrollGesturesEnabled = true
                mMap!!.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = true
            }

            observeUiState()
            observeViewModelEvents()

            // ─── ViewModel: Load initial ride state ─────────────────────────
            viewModel.loadRideState()

            isMapInitialized = true
        }

        applyInitialRestoreCameraIfNeeded()

        // Hide placeholder as soon as map is interactive (onMapReady), same as HomeActivity.
        // PLACEHOLDER_MIN_DISPLAY_MS = 1000ms ensures it shows for at least 1s so the
        // transition feels smooth and grey tiles are hidden during that window.
        fadeOutMapPlaceholderSafe()

        // ─── Refresh markers & polyline (called on every map-ready / status update) ───
        // Avoid forcing a world/default jump when coordinates are not yet available.
        if (hasAnyRouteCoordinate()) {
            refreshMarkersAndPolyline(isInitialZoom = true)
        } else {
            logger.d("onMapReady: ride coordinates not ready, waiting for ViewModel/API updates")
        }
    }

    /**
     * Creates markers and draws polyline based on current ride status.
     * Called on initial map setup AND on every status update.
     * Does NOT call mMap.clear() — only clears customer markers to avoid
     * the map turning blue/blank during re-initialization.
     */
    fun refreshMarkersAndPolyline(isInitialZoom: Boolean = false) {
        val map = mMap ?: return
        if (!hasAnyRouteCoordinate()) {
            logger.d("refreshMarkersAndPolyline: skipped, ride coordinates unavailable")
            return
        }

        moveCarInitialSource = LatLng(sourceLatitude, sourceLongitude)
        moveCarDestination = LatLng(destinationLatitude, destinationLongitude)

        val driverLatLng = LatLng(
            if (driverLatitude != 0.0) driverLatitude else (lastEngagementInfo?.currentLocationLatitude ?: 0.0),
            if (driverLongitude != 0.0) driverLongitude else (lastEngagementInfo?.currentLocationLongitude ?: 0.0)
        )
        
        logger.d("refreshMarkersAndPolyline: driverLatLng=$driverLatLng, status=$currentStatus, source=($sourceLatitude,$sourceLongitude)")

        logger.d("refreshMarkersAndPolyline status=$currentStatus, lat=$driverLatitude, lng=$driverLongitude")

        // ── 1. Clear old markers (keeping driver marker if it exists) ──
        clearCustomerMarkers(keepDriver = true)
        // Polyline will be replaced by drawPolylineOnMap without immediate removal to prevent blinking

        val stateEtaMinutes = viewModel.uiState.value.etaMinutes.toIntOrNull() ?: driverETA
        val arrivalTime = if (stateEtaMinutes > 0) getArrivalTime(stateEtaMinutes) else ""

        if (driverLocationMarker == null) {
            driverLocationMarker = getAssignedDriverCarMarkerOptions("refresh_init", driverLatLng)
            addCustomerMarker(driverLocationMarker!!, "driverMarker")
        } else {
            // Marker already exists; position and rotation are handled by smooth animation in observeUiState
            // Ensure it's in our tracking list
            var found = false
            for (m in markersCustomers!!) {
                if (m.tag == "driverMarker") { found = true; break }
            }
            if (!found) addCustomerMarker(driverLocationMarker!!, "driverMarker")
        }

        // ── 3. Add source/destination markers ──
        when (currentStatus) {
            EngagementStatus.ACCEPTED.getOrdinal() -> {
                val arrivingLabel = if (stateEtaMinutes > 0) "$stateEtaMinutes min" else "1 min"
                addCustomerMarker(
                    addCustomerPointA(map, moveCarInitialSource!!, arrivingLabel),
                    "acceptedSource"
                )
            }

            EngagementStatus.ARRIVED.getOrdinal() -> {
                addCustomerMarker(
                    addCustomerPointAArrived(map, moveCarInitialSource!!),
                    "arrivedSource"
                )
                if (destinationLatitude != 0.0 && destinationLongitude != 0.0) {
                    addCustomerMarker(
                        addCustomerPointB(map, moveCarDestination!!, arrivalTime),
                        "destination"
                    )
                }
            }

            EngagementStatus.STARTED.getOrdinal(), EngagementStatus.RIDE_ON_RIDE.getOrdinal() -> {
                addCustomerMarker(
                    addCustomerPointB(map, moveCarDestination!!, arrivalTime),
                    "destination"
                )
            }

            else -> {
                addCustomerMarker(
                    addCustomerPointB(map, moveCarDestination!!, arrivalTime),
                    "destination"
                )
            }
        }

            // Rotation is now handled by AnimationCarUtils.updateBusLocation
            // to ensure smooth interpolation between points.

        // ── Zoom to fit markers on initial load or if user is not manually moving map ──
        if (isInitialZoom || !isUserMovingMap) {
            try {
                val boundsPoints = mutableListOf<LatLng>()
                if (driverLatLng.latitude != 0.0 || driverLatLng.longitude != 0.0) {
                    boundsPoints.add(driverLatLng)
                }
                if (sourceLatitude != 0.0 || sourceLongitude != 0.0) {
                    boundsPoints.add(moveCarInitialSource!!)
                }
                if (destinationLatitude != 0.0 || destinationLongitude != 0.0) {
                    boundsPoints.add(moveCarDestination!!)
                }
                if (boundsPoints.isEmpty()) return

                val boundsKey = buildCameraBoundsKey(boundsPoints)
                val nowMs = android.os.SystemClock.elapsedRealtime()
                val shouldAnimateBounds = isInitialZoom ||
                    boundsKey != lastCameraBoundsKey ||
                    (nowMs - lastCameraAnimateAtMs) > 1200L
                if (!shouldAnimateBounds) {
                    logger.d("refreshMarkersAndPolyline: skip duplicate camera animation key=$boundsKey")
                } else {
                    val builder = LatLngBounds.Builder()
                    boundsPoints.forEach { builder.include(it) }
                // Match MapHelper.kt: dp-based padding exactly like Home screen
                val dp = resources.displayMetrics.density
                val horizontalPad = (40 * dp).toInt()
                val topPad = (70 * dp).toInt()
                
                // Dynamically adjust bottom padding based on the actual height of the bottom sheet
                // Falls back to 45% of screen height if the sheet is not present/measured yet.
                val bottomPad = maxOf(currentBottomSheetHeight, (screenHeight * 0.45f).toInt()) + (16 * dp).toInt()
                val boundsInternalPadding = (16 * dp).toInt()
                
                mMap!!.setPadding(horizontalPad, topPad, horizontalPad, bottomPad)
                    map.animateCamera(
                        CameraUpdateFactory.newLatLngBounds(builder.build(), boundsInternalPadding),
                        450, null
                    )
                    lastCameraBoundsKey = boundsKey
                    lastCameraAnimateAtMs = nowMs
                }
            } catch (e: Exception) {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(moveCarInitialSource!!, 14f))
            }
        }

        // ── Draw polyline (async — markers are already visible) ──
        val mapSequenceData = get(mContext, Preferences.KEY_MAP_SEQUANCE)
        logger.d("Drawing polyline for status: $currentStatus, driverLatLng: $driverLatLng")

        when (currentStatus) {
            EngagementStatus.ACCEPTED.getOrdinal() -> {
                filterPolylineData(
                    "1",
                    driverLatLng,
                    moveCarInitialSource!!,
                    moveCarDestination!!,
                    false
                )
            }

            EngagementStatus.ARRIVED.getOrdinal() -> {
                // User wants no polyline between source and destination when driver has arrived.
                // It will be drawn only when the ride starts.
                pathToDropLocationPolyline?.remove()
                pathToDropLocationPolyline = null
            }

            EngagementStatus.STARTED.getOrdinal(), EngagementStatus.RIDE_ON_RIDE.getOrdinal() -> {
                filterPolylineData(
                    "3",
                    driverLatLng,
                    moveCarInitialSource!!,
                    moveCarDestination!!,
                    false
                )
            }

            else -> {
                // Draw polyline for any other active status using destination
                if (sourceLatitude != 0.0 && destinationLatitude != 0.0) {
                    filterPolylineData(
                        "1",
                        driverLatLng,
                        moveCarInitialSource!!,
                        moveCarDestination!!,
                        false
                    )
                }
            }
        }
    }

    private fun hasAnyRouteCoordinate(): Boolean {
        return (sourceLatitude != 0.0 || sourceLongitude != 0.0) ||
            (destinationLatitude != 0.0 || destinationLongitude != 0.0) ||
            (driverLatitude != 0.0 || driverLongitude != 0.0)
    }

    private fun seedCoordinatesFromCachedEngagement() {
        try {
            val engagementDataJson = get(mContext, Preferences.LAST_ENGAGEMENT_DATA)
            if (engagementDataJson.isNullOrBlank()) return
            val cached = Gson().fromJson(engagementDataJson, LastEngagementInfo::class.java) ?: return
            if (sourceLatitude == 0.0 && sourceLongitude == 0.0) {
                sourceLatitude = cached.pickupLatitude ?: 0.0
                sourceLongitude = cached.pickupLongitude ?: 0.0
            }
            if (destinationLatitude == 0.0 && destinationLongitude == 0.0) {
                destinationLatitude = cached.opDropLatitude ?: 0.0
                destinationLongitude = cached.opDropLongitude ?: 0.0
            }
            if (driverLatitude == 0.0 && driverLongitude == 0.0) {
                driverLatitude = cached.currentLocationLatitude ?: 0.0
                driverLongitude = cached.currentLocationLongitude ?: 0.0
            }
            lastEngagementInfo = lastEngagementInfo ?: cached
            logger.d(
                "seedCoordinatesFromCachedEngagement: pickup=($sourceLatitude,$sourceLongitude), drop=($destinationLatitude,$destinationLongitude), driver=($driverLatitude,$driverLongitude)"
            )
        } catch (e: Exception) {
            logger.w("seedCoordinatesFromCachedEngagement failed", e)
        }
    }

    private fun applyInitialRestoreCameraIfNeeded() {
        val map = mMap ?: return
        if (hasAppliedInitialRestoreCamera) return
        if (!hasAnyRouteCoordinate()) return

        val initialTarget = when {
            driverLatitude != 0.0 || driverLongitude != 0.0 -> LatLng(driverLatitude, driverLongitude)
            sourceLatitude != 0.0 || sourceLongitude != 0.0 -> LatLng(sourceLatitude, sourceLongitude)
            else -> LatLng(destinationLatitude, destinationLongitude)
        }
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(initialTarget, 14.5f))
        hasAppliedInitialRestoreCamera = true
        logger.d("applyInitialRestoreCameraIfNeeded: moved camera to $initialTarget")
    }

    private fun buildCameraBoundsKey(points: List<LatLng>): String {
        return points.joinToString("|") {
            "${"%.5f".format(Locale.US, it.latitude)},${"%.5f".format(Locale.US, it.longitude)}"
        } + "|status=$currentStatus"
    }

    /**
     * Sets up the ComposeView overlay that will replace the XML bottom sheet.
     * To activate, set composeBottomSheet visibility to VISIBLE and
     * slidingLayoutAssigning to GONE.
     */
    private fun setupComposeBottomSheet() {
        val composeView = findViewById<ComposeView>(R.id.composeContent)
        composeView?.setViewTreeLifecycleOwner(this)
        composeView?.setViewTreeSavedStateRegistryOwner(this)
        composeView?.setViewCompositionStrategy(
            androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        composeView?.setContent {
            androidx.compose.material3.MaterialTheme {
                com.inride.client.presentation.arriving.ui.ArrivingDriverScreen(
                    viewModel = viewModel,
                    placePickerState = placePickerState,
                    onCallDriver = {
                        if (android.os.SystemClock.elapsedRealtime() - lastClickTime < 1000) return@ArrivingDriverScreen
                        lastClickTime = android.os.SystemClock.elapsedRealtime()
                        Utils.openCallIntent(this@ArrvingDriverActivity, driverNumber ?: "")
                    },
                    onCancelRide = {
                        if (sessionid == "") {
                            val cancelTime = Preferences.get(mContext, Preferences.CANCELATION_TIME)
                            if (!cancelTime.isNullOrEmpty() && cancelTime != "null" && cancelTime != "0") {
                                val timeDifference = getCurretDateAndTimeForRide(
                                    lastEngagementInfo?.ride_accept_time ?: ""
                                )
                                val time = cancelTime.toIntOrNull() ?: 0
                                if (difference_In_Days <= 0 && timeDifference > time) {
                                    dialogCancelRide(true)
                                } else {
                                    dialogCancelRide(false)
                                }
                            } else {
                                dialogCancelRide(false)
                            }
                        } else {
                            callCancelRequest("BUTTON_CLICK")
                        }
                    },
                    onChat = {
                        if (android.os.SystemClock.elapsedRealtime() - lastClickTime < 1000) return@ArrivingDriverScreen
                        lastClickTime = android.os.SystemClock.elapsedRealtime()
                        
                        val chatIntent =
                            Intent(this@ArrvingDriverActivity, ChatActivity::class.java)
                        chatIntent.putExtra("engagementId", engagementID)
                        chatIntent.putExtra(
                            "customerID",
                            lastEngagementInfo?.userId?.toString() ?: ""
                        )
                        chatIntent.putExtra(
                            "DriverID",
                            lastEngagementInfo?.driverId?.toString() ?: ""
                        )
                        chatIntent.putExtra("customerName", lastEngagementInfo?.userName ?: "")
                        chatIntent.putExtra(
                            "vehicle_detail",
                            "${lastEngagementInfo?.vehicleName ?: ""}.${lastEngagementInfo?.driverCarNo ?: ""}"
                        )
                        chatIntent.putExtra("userImage", userimage)
                        startActivity(chatIntent)
                    },
                    onWhatsApp = {
                        if (android.os.SystemClock.elapsedRealtime() - lastClickTime < 1000) return@ArrivingDriverScreen
                        lastClickTime = android.os.SystemClock.elapsedRealtime()
                        openWhatsApp(driverNumber ?: "")
                    },
                    onShareRide = {
                        viewModel.onShareRideClicked()
                    },
                    onSafety = {
                        viewModel.showSafetySheet()
                    },
                    onUpdateFare = {
                        viewModel.showUpdateFareSheet()
                    },
                    onEditDestination = {
                        if (android.os.SystemClock.elapsedRealtime() - lastClickTime < 1000) return@ArrivingDriverScreen
                        lastClickTime = android.os.SystemClock.elapsedRealtime()

                        islocationUpdate = false
                        val uiState = viewModel.uiState.value
                        editDestinationHelper?.show(
                            pickupAddress = uiState.pickupAddress,
                            dropAddress = uiState.dropAddress,
                            engagementId = engagementID
                        )
                    },
                    onUpdateCurrentLocation = {
                        openPlacePicker()
                    },
                    onBackClick = {
                        onBackPressed()
                    },
                    onEmergencyAssist = {
                        viewModel.showEmergencySheet()
                    },
                    onShareTripDetails = {
                        if (android.os.SystemClock.elapsedRealtime() - lastClickTime < 1000) return@ArrivingDriverScreen
                        lastClickTime = android.os.SystemClock.elapsedRealtime()
                        
                        try {
                            val url = get(mContext, Preferences.SharingUrl)
                            val shareIntent = Intent(Intent.ACTION_SEND)
                            shareIntent.type = "text/plain"
                            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "InRide")
                            shareIntent.putExtra(Intent.EXTRA_TEXT, url + shareEncyryptedId)
                            startActivity(Intent.createChooser(shareIntent, "choose one"))
                        } catch (e: Exception) {
                        }
                    },
                    onInRideSupport = {
                        viewModel.sendEmergencyAlert()
                    },
                    onEmergencyCall = {
                        if (android.os.SystemClock.elapsedRealtime() - lastClickTime < 1000) return@ArrivingDriverScreen
                        lastClickTime = android.os.SystemClock.elapsedRealtime()
                        
                        val emergencyNumber = get(mContext, Preferences.KEY_EMERGENCY)
                        if (emergencyNumber.isNotBlank() && emergencyNumber != "0") {
                            Utils.openCallIntent(this@ArrvingDriverActivity, emergencyNumber)
                        } else {
                            Utils.openCallIntent(this@ArrvingDriverActivity, "911")
                        }
                    },
                    onDismissSafety = {
                        viewModel.dismissSafetySheet()
                    },
                    onDismissEmergency = {
                        viewModel.dismissEmergencySheet()
                    },
                    onMyLocationClick = {
                        moveToDriverLocation()
                    },
                    onDismissUpdateFare = {
                        viewModel.dismissUpdateFareSheet()
                    },
                    onConfirmUpdateFare = { newFare ->
                        viewModel.updateFinalFare(newFare)
                        viewModel.dismissUpdateFareSheet()
                    },
                    onPlacePickerBack = {
                        placePickerState.isVisible = false
                    },
                    onPlacePickerMyLocation = {
                        moveToDriverLocation()
                    },
                    onPlacePickerConfirm = {
                        // Logic handled by PlacePicker activity results
                    },
                    onBottomSheetHeightChanged = { height ->
                        currentBottomSheetHeight = height
                        mMap?.setPadding(0, 0, 0, height)
                    }
                )
            }
        }
    }

    private fun startAutoRecenterTimer() {
        isUserMovingMap = true
        recenterHandler.removeCallbacks(recenterRunnable)
        recenterHandler.postDelayed(recenterRunnable, 10000)
    }

    private fun moveToDriverLocation() {
        val lat = if (driverLatitude != 0.0) driverLatitude else (lastEngagementInfo?.currentLocationLatitude ?: 0.0)
        val lng = if (driverLongitude != 0.0) driverLongitude else (lastEngagementInfo?.currentLocationLongitude ?: 0.0)
        
        if (lat != 0.0 && lng != 0.0) {
            startAutoRecenterTimer()
            mMap?.animateCamera(
                com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                    LatLng(lat, lng), 17f
                )
            )
        }
    }

    private fun openPlacePicker() {
        val lat = sourceLatitude
        val lng = sourceLongitude

        // Set flag so onResume() skips callApiLoginAccessToken when returning from this screen.
        // onActivityResult(102) handles the result and clears this flag.
        isReturningFromPlacePicker = true

        val intent = com.inride.client.presentation.placepicker.PlacePickerNew.IntentBuilder()
            .setLatLong(lat, lng)
            .setTitle("Current Location")
            .setMapZoom(17f)
            .setMapRawResourceStyle(R.raw.map_style)
            .setMapType(com.inride.client.presentation.placepicker.legacy.MapType.NORMAL)
            .setIsSource(1)
            .build(this)

        @Suppress("DEPRECATION")
        startActivityForResult(intent, 102)
    }

    private var placeholderStartTime = 0L
    // Show placeholder for at least 1s so grey tiles are hidden during map load.
    private val PLACEHOLDER_MIN_DISPLAY_MS = 1000L

    /**
     * Shows the map placeholder. No zoom animation — it hides on onMapReady
     * (respecting the 1s minimum), so an entry animation would just compete.
     */
    private fun startMapPlaceholderZoomOut() {
        mapPlaceholder?.let { placeholder ->
            placeholderStartTime = System.currentTimeMillis()
            placeholder.scaleX = 1.0f
            placeholder.scaleY = 1.0f
            placeholder.alpha = 1f
            placeholder.visibility = View.VISIBLE
        }
    }

    /**
     * Ensures placeholder is visible for at least [PLACEHOLDER_MIN_DISPLAY_MS]
     * before fading out. If map loads too fast (cached), delays the fade.
     */
    private fun fadeOutMapPlaceholderSafe() {
        val elapsed = System.currentTimeMillis() - placeholderStartTime
        val remaining = PLACEHOLDER_MIN_DISPLAY_MS - elapsed
        if (remaining > 0) {
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                fadeOutMapPlaceholder()
            }, remaining)
        } else {
            fadeOutMapPlaceholder()
        }
    }

    /**
     * Fades out the map placeholder after tiles are rendered.
     */
    private fun fadeOutMapPlaceholder() {
        mapPlaceholder?.let { placeholder ->
            if (placeholder.alpha == 0f) return@let
            placeholder.animate().cancel()
            placeholder.animate()
                .alpha(0f)
                .setDuration(200)
                .withEndAction {
                    placeholder.visibility = View.GONE
                }
                .start()
        }
    }


    private fun observeViewModelEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiEvents.collectLatest { event ->
                    when (event) {
                        is ArrivingUiEvent.ShowToast -> {
                            Toast.makeText(mContext, event.message, Toast.LENGTH_SHORT).show()
                        }

                        is ArrivingUiEvent.NavigateToHome -> {
                            val intent = Intent(
                                mContext,
                                com.inride.client.presentation.home.HomeActivity::class.java
                            )
                            if (event.type == "Yes") {
                                val hasLastEngagement = get(mContext, Preferences.LAST_ENGAGEMENT_DATA).isNotEmpty()
                                logger.w(
                                    "RideCancelNav: restoreSource=ArrivingUiEvent, " +
                                        "hasLastEngagement=$hasLastEngagement, target=Home(RideCancel), clearTask=true"
                                )
                                intent.putExtra("RideCancel", "Yes")
                                intent.putExtra("RideCancelSource", "ARRIVING_UI_EVENT")
                                intent.addFlags(
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                        Intent.FLAG_ACTIVITY_NEW_TASK
                                )
                                startActivity(intent)
                                overridePendingTransition(0, 0)
                                finish()
                                return@collectLatest
                            }
                            startActivity(intent)
                            finishAffinity()
                        }

                        is ArrivingUiEvent.NavigateToRating -> {
                            Preferences.save(
                                mContext,
                                Preferences.LAST_RIDE_DATA,
                                event.lastRideJson
                            )
                            ArrvingDriverActivity.cancelETATime()
                            MyApplication.mSocketManager5009?.clearEngagement()
                            startActivity(Intent(mContext, RatingScreenActivity::class.java))
                            finishAffinity()
                        }

                        is ArrivingUiEvent.NavigateToChat -> {
                            // Reuse existing chat navigation
                        }


                        is ArrivingUiEvent.OpenPhoneDialer -> {
                            try {
                                val callIntent = Intent(Intent.ACTION_DIAL)
                                callIntent.data = android.net.Uri.parse("tel:${event.phoneNumber}")
                                startActivity(callIntent)
                            } catch (e: Exception) {
                                logger.e("Failed to open dialer", e)
                            }
                        }

                        is ArrivingUiEvent.ShareRideDetails -> {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, event.shareText)
                            }
                            startActivity(Intent.createChooser(shareIntent, "Share ride"))
                        }

                        is ArrivingUiEvent.ShowCancellationDialog -> {
                            cancelRideHelper?.show()
                        }

                        is ArrivingUiEvent.ShowFareUpdateDialog -> {
                            openUpdateFareDialog(
                                "Driver has proposed a new fare: ${event.newFare} ${event.currency}",
                                viewModel.uiState.value.engagementId.toIntOrNull() ?: 0,
                                event.newFare
                            )
                        }

                        is ArrivingUiEvent.RefreshLoginSession -> {
                            callApiLoginAccessToken(mContext, "")
                        }

                        is ArrivingUiEvent.PickupLocationConfirmed -> {
                            // Update Activity-level coordinates so the pickup marker moves correctly
                            sourceLatitude = event.lat
                            sourceLongitude = event.lng
                            // Also update SharedPreferences to keep them in sync
                            Preferences.save(mContext, Preferences.KEY_LATITUDE, event.lat.toString())
                            Preferences.save(mContext, Preferences.KEY_LONGITUDE, event.lng.toString())
                            // Refresh markers and polyline so the pickup pin moves on the map
                            refreshMarkersAndPolyline(isInitialZoom = false)
                        }

                        is ArrivingUiEvent.ShowError -> {
                            Toast.makeText(mContext, event.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }


    private fun isMyServiceRunning(serviceClass: Class<*>): Boolean {
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.Companion.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }

    protected override fun onResume() {
        super.onResume()
        startLiveLocationUpdates()
        setCurrentLocation()
        MyApplication.REF_SMART_APPLICATION!!.getSocketManager()!!.connectSocket(this)
        MyApplication.REF_SMART_APPLICATION!!.getSocketRequestManager()!!.connectSocket(this)
        changeScreenAsPerRideStatus()
        // Skip the session refresh when returning from PlacePickerActivity —
        // onActivityResult(102) will call checkFareForPickupUpdate() instead.
        // Calling callApiLoginAccessToken here would clear LAST_ENGAGEMENT_DATA
        // before the server responds, potentially redirecting to Login.
        if (!isReturningFromPlacePicker) {
            callApiLoginAccessToken(mContext, "")
        }
        // Signal that the next location update should be a fade-in snap to catch up smoothly
        // Only trigger the focus animation sequence on the very first load.
        // On subsequent resumes (e.g. back from Chat), we just refresh data
        // to prevent the map from 'jumping' or feeling like it's reloading.
        if (!isMapInitialized) {
            isFirstUpdateAfterResume = true
            isCameraResumeFocused = false
        }
        isUserMovingMap = false
        recenterHandler.removeCallbacks(recenterRunnable)
        // Polyline fade animation has been removed to prevent blinking on resume
    }

    override fun onPause() {
        stopLiveLocationUpdates()
        super.onPause()
        // MyApplication.REF_SMART_APPLICATION.getSocketManager().disconnectSocket();
        // MyApplication.REF_SMART_APPLICATION!!.getSocketRequestManager()!!.disconnectSocket()
    }


    fun changeScreenAsPerRideStatus() {
        val engagementDataJson = get(mContext, Preferences.LAST_ENGAGEMENT_DATA)
        if (engagementDataJson != "") {
            val gson = GsonBuilder().create()
            lastEngagementInfo = gson.fromJson(
                engagementDataJson,
                object : TypeToken<LastEngagementInfo?>() {
                }.type
            )

            val info = lastEngagementInfo ?: return

            if (info.driverFleet != null && info.driverFleet?.fleet_name != null) {
                cardCompanyInfo?.visibility = View.VISIBLE
                if (get(mContext, Preferences.KEY_LANGUAGE).equals("en", ignoreCase = true)) {
                    tvTaxiCompany?.text = info.driverFleet?.fleet_name
                } else {
                    tvTaxiCompany?.text = info.driverFleet?.fleet_name_ar
                }

                tvLicenseNo?.text = info.driverFleet?.commercial_reg_no
                tvCompanyRating?.text = info.driverFleet?.company_rating
            } else {
                cardCompanyInfo?.visibility = View.GONE
            }

            if (info.customer_ride_warning != null && info.customer_ride_warning != "") {
                relCustomerWarningMessage?.visibility = View.VISIBLE
                tvCustomerWarning?.text = info.customer_ride_warning
            } else {
                relCustomerWarningMessage?.visibility = View.GONE
            }

            if (info.promotion != null && info.promotion != "") {
                relativeLayoutInRideCoupon?.visibility = View.VISIBLE
                vvCouponCode?.visibility = View.VISIBLE
                textViewInRidePromoName?.text = info.promotion
            } else {
                relativeLayoutInRideCoupon?.visibility = View.GONE
                if (info.customer_ride_warning != null && info.customer_ride_warning != "") {
                    vvCouponCode?.visibility = View.VISIBLE
                } else {
                    vvCouponCode?.visibility = View.INVISIBLE
                }
            }
            if (info.total_messages != null && info.total_messages != 0) {
                lottiChat?.visibility = View.VISIBLE
            } else {
                lottiChat?.visibility = View.GONE
            }
            currentStatus = info.status ?: 0
            logger.d("onMessageReceivedStatus: $currentStatus")

            // Bottom sheet behavior based on status
            bottomSheetBehavior?.let { behavior ->
                if (bottomSheetBehaviorCallEmergency?.state == BottomSheetBehavior.STATE_EXPANDED) {
                    behavior.state = BottomSheetBehavior.STATE_COLLAPSED
                    backgroundTransparent?.alpha = 0f
                    nestedscroll?.scrollTo(0, 0)
                } else {
                    behavior.state = BottomSheetBehavior.STATE_EXPANDED
                    nestedscroll?.scrollTo(0, 0)
                    backgroundTransparent?.alpha = 1f
                }
            }

            if (timerDriver != null) {
                timerDriver!!.cancel()
                timerDriver!!.purge()
                timerDriver = null
            }

            if (currentStatus == 2) {
                if (info.slot_matched != null && info.slot_matched != 0) {
                    rrUpdateFare?.visibility = View.GONE
                } else {
                    rrUpdateFare?.visibility = View.VISIBLE
                }
                llCancelRide?.visibility = View.GONE
                relDriverFinishAnother?.visibility = View.GONE
                btnCurrentPolyline?.visibility = View.VISIBLE
            } else {
                if (currentStatus == 1) {
                    rr_card_one?.visibility = View.VISIBLE
                    rr_card_two_looking?.visibility = View.GONE
                    if (info.slot_matched != null && info.slot_matched != 0) {
                        rrUpdateFare?.visibility = View.GONE
                    } else {
                        rrUpdateFare?.visibility = View.VISIBLE
                    }
                    buttonInrideAudio?.visibility = View.GONE
                    buttonCallDriver?.visibility = View.VISIBLE
                    llDropLocationFinal?.visibility = View.VISIBLE
                }
                btnCurrentPolyline?.visibility = View.VISIBLE
                rrUpdateFare?.visibility = View.GONE
                llCancelRide?.visibility = View.VISIBLE
                relDriverFinishAnother?.visibility = View.GONE
                if (currentStatus == 20) {
                    btnCurrentPolyline?.visibility = View.GONE
                    relDriverFinishAnother?.visibility = View.VISIBLE
                    isRoR = true
                    if (info.ror_latitude != null) {
                        rorLatitude = info.ror_latitude!!
                        rorLongitude = info.ror_longitude!!
                    }
                }
            }

            // Sync essentials for activity logic (map, API calls)
            if (info.driverId != null) {
                driverID = info.driverId.toString()
            }
            if (info.engagementId != null) {
                engagementID = info.engagementId.toString()
            }
            shareEncyryptedId = info.encrypted ?: ""
            driverNumber = info.phoneNo
            driverName = info.userName

            if (info.eta != null) {
                driverETA = kotlin.math.ceil(info.eta as Double).toInt()
                if (driverETA <= 0) driverETA = 1
                Time_toReac = driverETA.toString()
            }

            // Update UI text for ETA
            val statusText = when (currentStatus) {
                1 -> getString(R.string.arriving_in_time) + " " + driverETA + " " + getString(R.string.min)
                2, 20 -> "Driving to destination"
                else -> ""
            }
            if (statusText.isNotEmpty()) {
                textViewInRideState?.text = statusText
            }

            textViewInRideDriverCarNumber?.text =
                info.vehicleNo?.takeIf { it.isNotBlank() && it != "null" } ?: info.driverCarNo
            textViewInRideDriverName?.text = info.userName

            if (info.userImage != null && info.userImage != "") {
                userimage = info.userImage
                imageViewInRideDriver?.let {
                    Glide.with(this)
                        .load(info.userImage)
                        .error(R.drawable.ic_profile)
                        .placeholder(R.drawable.ic_profile)
                        .into(it)
                }
            }

            sourceLatitude = info.pickupLatitude ?: 0.0
            sourceLongitude = info.pickupLongitude ?: 0.0
            driverLatitude = info.currentLocationLatitude ?: 0.0
            driverLongitude = info.currentLocationLongitude ?: 0.0

            if (info.vehicle_brand != null && info.vehicle_brand != "null" && info.vehicle_brand != "") {
                lblVehiclePlate?.text = info.vehicle_brand
            }
            if (info.vehicle_model != null && info.vehicle_model != "null" && info.vehicle_model != "") {
                lblVehicle_Model?.text = ", " + info.vehicle_model
            }
            if (info.vehicle_color != null && info.vehicle_color != "null" && info.vehicle_color != "") {
                lblVehicleColor?.text = info.vehicle_color
            }

            tvPickup2?.text = info.pickupLocationAddress

            if (currentStatus == EngagementStatus.STARTED.getOrdinal() || 
                currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                islocationUpdate = false
            }

            if (!islocationUpdate) {
                tvDropLoc?.text = info.dropLocationAddress
                destinationLatitude = info.opDropLatitude ?: 0.0
                destinationLongitude = info.opDropLongitude ?: 0.0
            }

            if (!fromUpdatefare) {
                textViewPayAmount?.text = info.currency + "" + info.final_settled_fare
                tvRemainingMessage?.text = info.payment_description
            }

            generateImageToBitmap(info.markerIcon)

            if (!isMapInitialized || mMap == null) {
                mapFragment?.getMapAsync(this@ArrvingDriverActivity)
            }


            val KEY_EMERGENCY = get(mContext, Preferences.KEY_EMERGENCY)
            if (KEY_EMERGENCY == "1") {
            }

            if (EngagementStatus.ACCEPTED.getOrdinal() == currentStatus || EngagementStatus.RIDE_ON_RIDE.getOrdinal() == currentStatus) {
                llCancelRide?.visibility = View.VISIBLE
                startShowingETA()
            } else if (EngagementStatus.ARRIVED.getOrdinal() == currentStatus) {
                startShowingETA()
                llCancelRide?.visibility = View.VISIBLE
                textViewInRideState?.text = getString(R.string.arrived_at_pickup)

                val locationModel = LocationModel(mContext)
                if (locationModel.latLngArray.size > 0) {
                    val encodeddValue = PolyUtil.encode(locationModel.latLngArray)
                    logger.d("encodeddValue: $encodeddValue")
                    callApiPolyLineUpdate(encodeddValue)
                }

                // arrived_at is already in "yyyy-MM-dd HH:mm:ss" format — save directly
                Preferences.save(mContext, Preferences.RIDE_ARRIVED_TIME, info.arrived_at ?: "")
                val arrivedAtRaw = info.arrived_at ?: ""
                val mTimeSec: Int = info.fareDetails?.driverWaitTimeAfterArrival ?: 3

                val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
                var d: Date? = null
                try {
                    if (arrivedAtRaw.isNotEmpty()) {
                        d = df.parse(arrivedAtRaw)
                    }
                } catch (e: ParseException) {
                    logger.e("Error parsing arrivedAt time", e)
                }

                if (d != null) {
                    val cal = Calendar.getInstance()
                    cal.setTime(d)
                    cal.add(Calendar.MINUTE, mTimeSec)
                    val timeAfter5Min = df.format(cal.getTime())

                    save(mContext, Preferences.RIDE_ARRIVED_5_MINTIME, timeAfter5Min)
                    logger.d("timeAfter5Min: $timeAfter5Min")
                }

                relCustomerWarningMessage?.visibility = View.GONE
                vvCouponCode?.visibility = View.GONE
                checkCancelRequestTimer(info)
                initiateCancelTimer(info)
            } else if (EngagementStatus.STARTED.getOrdinal() == currentStatus) {
                Preferences.save(mContext, Preferences.RIDE_START_TIME, info.rideStartTime ?: "")

                if (info.customer_ride_warning != null && info.customer_ride_warning != "") {
                    relCustomerWarningMessage?.visibility = View.VISIBLE
                    vvCouponCode?.visibility = View.VISIBLE
                    tvCustomerWarning?.text = info.customer_ride_warning
                } else {
                    relCustomerWarningMessage?.visibility = View.GONE
                    vvCouponCode?.visibility = View.GONE
                }

                relWaitingTime?.visibility = View.GONE
                relPaidWaitingTime?.visibility = View.GONE
                vvPaidTimer?.visibility = View.GONE
                vvFreeTimer?.visibility = View.GONE

                clearCancelHandler()
                startShowingETA()

                if (info.slot_matched != null && info.slot_matched != 0) {
                    val formatteDate = Utils.parseDateToyyyMMdd(info.rideStartTime ?: "")
                    val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    var d: Date? = null
                    try {
                        if (formatteDate != null) {
                            d = df.parse(formatteDate)
                        }
                    } catch (e: ParseException) {
                        e.printStackTrace()
                    }

                    val mTimeMin = ((info.slot_hour ?: 0.0) * 60).toInt()

                    if (d != null) {
                        val cal = Calendar.getInstance()
                        cal.setTime(d)
                        cal.add(Calendar.MINUTE, mTimeMin)
                        val timeAfterMin = df.format(cal.getTime())
                        save(mContext, Preferences.RIDE_HOURLY_AFTER_COMPLETED, timeAfterMin)
                        initiateHourlyTimer()
                    }
                }
            } else {
                llCancelRide?.visibility = View.GONE
                startShowingETA()
            }
        }
    }

    var handlerCancelRefresh: Handler? = null
    var runnableCancelRefresh: Runnable? = null

    fun initiateCancelTimer(lastEngagementInfo: LastEngagementInfo) {
        handlerCancelRefresh = Handler(Looper.getMainLooper())
        runnableCancelRefresh = Runnable {
            if (handlerCancelRefresh != null) {
                handlerCancelRefresh!!.postDelayed(runnableCancelRefresh!!, 1000)
                checkCancelRequestTimer(lastEngagementInfo)
            }
        }

        handlerCancelRefresh!!.postDelayed(runnableCancelRefresh!!, 1000)
    }


    var elapsedTime: Long = 0
    fun checkCancelRequestTimer(lastEngagementInfo: LastEngagementInfo) {
        tvLblPaidTime?.text = mContext.getString(R.string.paid_time)
        tvLblFreeTime?.text = mContext.getString(R.string.free_time)
        val currentDateandTime = getCurrentTime()

        // arrived_at is saved in "yyyy-MM-dd HH:mm:ss" — use directly (no 12-hour conversion)
        val time1 = get(mContext, Preferences.RIDE_ARRIVED_TIME).ifEmpty { null }
        val time2 = currentDateandTime
        val mTimeSec: Int = lastEngagementInfo.fareDetails?.driverWaitTimeAfterArrival ?: 3
        // mTimeSec = free wait minutes (driverWaitTimeAfterArrival), same field used to compute RIDE_ARRIVED_5_MINTIME
        val minute3ToMill = (mTimeSec * 60 * 1000).toLong()
        val totalTimeInMills = getTimeDifferenceInMillis(time1, time2)
        val finalRemainingTime = totalTimeInMills - minute3ToMill
        logger.d("TimingCalculation start: $time2")
        logger.d("TimingCalculation data: time1=$time1, remaining=$finalRemainingTime")


        if (finalRemainingTime > 0) {
            // For displaying paid time
            elapsedTime = finalRemainingTime
            runOnUiThread {
                elapsedTime += 1000 // Increase by 1 second
                var seconds = elapsedTime / 1000
                val minutes = seconds / 60
                seconds = seconds % 60
                tvPaidWaitingTime?.text = String.format("%02d:%02d", minutes, seconds)

                relWaitingTime?.visibility = View.GONE
                vvFreeTimer?.visibility = View.GONE
                vvPaidTimer?.visibility = View.VISIBLE
                relPaidWaitingTime?.visibility = View.VISIBLE
            }
        } else {
            // For displaying free time
            relWaitingTime?.visibility = View.VISIBLE
            vvFreeTimer?.visibility = View.VISIBLE
            vvPaidTimer?.visibility = View.GONE
            relPaidWaitingTime?.visibility = View.GONE

            val millisUntilFinished = getTimeDifference(
                get(mContext, Preferences.RIDE_ARRIVED_5_MINTIME),
                currentDateandTime
            )

            //long timeDiffInSec = timeDiff / 1000;
            val text = String.format(
                Locale.getDefault(), "%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished),
                TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
            )

            tvFreeWaitingTime?.text = text
            if (text == "00:00") {
                relPaidWaitingTime?.visibility = View.VISIBLE
                relWaitingTime?.visibility = View.GONE
                vvFreeTimer?.visibility = View.GONE
                vvPaidTimer?.visibility = View.VISIBLE
            }
        }
    }


    fun clearCancelHandler() {
        if (handlerCancelRefresh != null && runnableCancelRefresh != null) {
            save(mContext, Preferences.RIDE_ARRIVED_5_MINTIME, "")
            save(mContext, Preferences.RIDE_ARRIVED_TIME, "")
            handlerCancelRefresh!!.removeCallbacks(runnableCancelRefresh!!)
            handlerCancelRefresh = null
        }
    }


    var handlerHourly: Handler? = null
    var runnableHourly: Runnable? = null

    fun initiateHourlyTimer() {
        handlerHourly = Handler(Looper.getMainLooper())
        runnableHourly = Runnable {
            if (handlerHourly != null) {
                handlerHourly!!.postDelayed(runnableHourly!!, 1000)
                checkHourlyTimer()
            }
        }

        handlerHourly!!.postDelayed(runnableHourly!!, 1000)
    }


    var elapsedTimeHourly: Long = 0
    fun checkHourlyTimer() {
        tvLblPaidTime?.text = mContext.getString(R.string.extra_time)
        tvLblFreeTime?.text = mContext.getString(R.string.reserverd_time)

        val currentDateandTime = getCurrentTime()

        val time1 = parseDateToyyyMMdd(get(mContext, Preferences.RIDE_START_TIME))
        val time2 = currentDateandTime
        val mTimeSec = ((lastEngagementInfo?.slot_hour ?: 0.0) * 60).toInt()

        val minute3ToMill = (mTimeSec * 60 * 1000).toLong()
        val totalTimeInMills = getTimeDifferenceInMillis(time1, time2)
        val finalRemainingTime = totalTimeInMills - minute3ToMill
        logger.d("TimingCalculation: time2=$time2, time1=$time1, remaining=$finalRemainingTime")


        if (finalRemainingTime > 0) {
            // For displaying paid time
            elapsedTimeHourly = finalRemainingTime
            runOnUiThread {
                elapsedTimeHourly += 1000 // Increase by 1 second
                var seconds = elapsedTimeHourly / 1000
                val minutes = seconds / 60
                seconds = seconds % 60
                tvPaidWaitingTime?.text = String.format("%02d:%02d", minutes, seconds)

                relWaitingTime?.visibility = View.GONE
                vvFreeTimer?.visibility = View.GONE
                vvPaidTimer?.visibility = View.VISIBLE
                relPaidWaitingTime?.visibility = View.VISIBLE
            }
        } else {
            // For displaying free time
            relWaitingTime?.visibility = View.VISIBLE
            vvFreeTimer?.visibility = View.VISIBLE
            vvPaidTimer?.visibility = View.GONE
            relPaidWaitingTime?.visibility = View.GONE

            val millisUntilFinished = getTimeDifference(
                get(mContext, Preferences.RIDE_HOURLY_AFTER_COMPLETED),
                currentDateandTime
            )

            //long timeDiffInSec = timeDiff / 1000;
            val text = String.format(
                Locale.getDefault(), "%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60,
                TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
            )

            tvFreeWaitingTime?.text = text
            if (text == "00:00") {
                relPaidWaitingTime?.visibility = View.VISIBLE
                relWaitingTime?.visibility = View.GONE
                vvFreeTimer?.visibility = View.GONE
                vvPaidTimer?.visibility = View.VISIBLE
            }
        }
    }


    // ─────────────────── WhatsApp ───────────────────

    private fun openWhatsApp(phoneNumber: String) {
        if (phoneNumber.isBlank()) {
            Toast.makeText(this, getString(R.string.driver_phone_not_available), Toast.LENGTH_SHORT).show()
            return
        }
        try {
            // Check if WhatsApp is installed
            val pm = packageManager
            val isWhatsAppInstalled = try {
                pm.getPackageInfo("com.whatsapp", 0)
                true
            } catch (e: Exception) {
                false
            }
            val isWhatsAppBusinessInstalled = try {
                pm.getPackageInfo("com.whatsapp.w4b", 0)
                true
            } catch (e: Exception) {
                false
            }

            if (isWhatsAppInstalled || isWhatsAppBusinessInstalled) {
                val cleanNumber = phoneNumber.replace("+", "").replace(" ", "").replace("-", "")
                val url = "https://api.whatsapp.com/send?phone=$cleanNumber"
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = android.net.Uri.parse(url)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, getString(R.string.whatsapp_not_installed), Toast.LENGTH_SHORT)
                    .show()
            }
        } catch (e: Exception) {
            logger.e("WhatsApp error", e)
            Toast.makeText(this, getString(R.string.unable_to_open_whatsapp), Toast.LENGTH_SHORT).show()
        }
    }

    // ─── Place Picker Overlay (Set on Map) ────────────────────────────────

    /**
     * Shows the PlacePickerOverlay for updating pickup location.
     * Enables camera idle listener for reverse geocoding.
     */
    private fun showPlacePickerOverlay() {
        islocationUpdate = true
        val map = mMap ?: return

        // Set initial state
        placePickerState.isSource = true
        placePickerState.buttonText = getString(R.string.confirm_location)
        placePickerState.placeName = getString(R.string.set_pickup_loc)
        placePickerState.placeAddress = getString(R.string.confirm_pickup_loc)
        placePickerState.isLoading = true
        placePickerState.isNoRegion = false
        placePickerState.isVisible = true

        // Move map to current pickup location
        val pickupLat = sourceLatitude
        val pickupLng = sourceLongitude
        if (pickupLat != 0.0 && pickupLng != 0.0) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(pickupLat, pickupLng), 17f))
        }

        // Remove bottom padding so the map pin is centered properly
        map.setPadding(10, 80, 10, 0)

        // Set up camera idle listener for geocoding
        map.setOnCameraIdleListener {
            if (placePickerState.isVisible) {
                val center = map.cameraPosition.target
                selectedPickupLat = center.latitude
                selectedPickupLng = center.longitude
                reverseGeocodeForPlacePicker(center.latitude, center.longitude)
            } else {
                // Restore normal behavior
                map.uiSettings.isScrollGesturesEnabled = true
                map.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = true
            }
        }
    }

    /**
     * Hides the PlacePickerOverlay and restores normal map behavior.
     */
    private fun hidePlacePickerOverlay() {
        placePickerState.isVisible = false

        val map = mMap ?: return
        // Restore dp-based padding matching MapHelper.kt (same as Home screen)
        val dp = resources.displayMetrics.density
        val horizontalPad = (40 * dp).toInt()
        val topPad = (120 * dp).toInt()
        val bottomPad = (screenHeight * 0.52f).toInt()
        map.setPadding(horizontalPad, topPad, horizontalPad, bottomPad)

        // Restore the original camera idle listener
        map.setOnCameraIdleListener {
            map.uiSettings.isScrollGesturesEnabled = true
            map.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = true
        }
    }

    /**
     * Moves the map camera to the user's current location.
     */
    private fun moveMapToCurrentLocation() {
        val map = mMap ?: return
        val lat = Preferences.get(mContext, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
        val lng = Preferences.get(mContext, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
        if (lat != 0.0 && lng != 0.0) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), 17f))
        }
    }

    /**
     * Confirms pickup from PlacePicker, updates address and calls API.
     */
    private fun confirmPickupFromPlacePicker() {
        if (selectedPickupAddress.isBlank()) {
            Toast.makeText(this, getString(R.string.wait_for_address_to_load), Toast.LENGTH_SHORT).show()
            return
        }

        // Update ViewModel and UI
        viewModel.updatePickupAddress(selectedPickupAddress)

        // Update legacy fields
        sourceLatitude = selectedPickupLat
        sourceLongitude = selectedPickupLng

        // Save to preferences
        save(mContext, Preferences.KEY_SOURCE_NAME, selectedPickupAddress)
        save(mContext, Preferences.KEY_LATITUDE, selectedPickupLat.toString())
        save(mContext, Preferences.KEY_LONGITUDE, selectedPickupLng.toString())

        // Hide the overlay
        hidePlacePickerOverlay()

        // Refresh engagement via login API to apply new pickup
        callApiLoginAccessToken(this, "")
    }

    /**
     * Reverse geocodes a lat/lng and updates the PlacePickerState.
     */
    private fun reverseGeocodeForPlacePicker(lat: Double, lng: Double) {
        placePickerState.isLoading = true

        if (!MyApplication.getInstance().isOnline()) {
            placePickerState.isLoading = false
            return
        }

        val local = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"
        val finalUrl =
            "${Constants.REVERSE_GEOCODE_URL}?lat=$lat&lon=$lng&zoom=18&format=json&accept-language=$local"

        val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)
        val resultCall = apiInterface.getGoogleDirection(finalUrl)
        resultCall.enqueue(object : Callback<JsonObject?> {
            override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                try {
                    val body = response.body()
                    if (!response.isSuccessful || body == null) {
                        // Try Nominatim fallback
                        reverseGeocodeNominatim(lat, lng, local)
                        return
                    }
                    val mObj = JSONObject(body.toString())
                    if (mObj.has("error")) {
                        reverseGeocodeNominatim(lat, lng, local)
                        return
                    }
                    handlePlacePickerGeocodeResult(mObj)
                } catch (e: Exception) {
                    logger.e("PlacePicker Geocode parse error", e)
                    reverseGeocodeNominatim(lat, lng, local)
                }
            }

            override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                logger.e("PlacePicker Geocode network failure", t)
                reverseGeocodeNominatim(lat, lng, local)
            }
        })
    }

    /**
     * Fallback geocoding using public Nominatim.
     */
    private fun reverseGeocodeNominatim(lat: Double, lng: Double, local: String) {
        val finalUrl =
            "https://nominatim.openstreetmap.org/reverse?lat=$lat&lon=$lng&zoom=18&format=json&accept-language=$local"

        val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)
        val resultCall = apiInterface.getGoogleDirection(finalUrl)
        resultCall.enqueue(object : Callback<JsonObject?> {
            override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                try {
                    val body = response.body()
                    if (!response.isSuccessful || body == null) {
                        placePickerState.isLoading = false
                        return
                    }
                    val mObj = JSONObject(body.toString())
                    if (mObj.has("error")) {
                        placePickerState.isLoading = false
                        return
                    }
                    handlePlacePickerGeocodeResult(mObj)
                } catch (e: Exception) {
                    logger.e("PlacePicker Nominatim parse error", e)
                    placePickerState.isLoading = false
                }
            }

            override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                logger.e("PlacePicker Nominatim network failure", t)
                placePickerState.isLoading = false
            }
        })
    }

    /**
     * Handles geocode result and updates PlacePickerState.
     */
    private fun handlePlacePickerGeocodeResult(mObj: JSONObject) {
        val displayName = mObj.optString("display_name", "")
        if (displayName.isEmpty()) {
            placePickerState.isLoading = false
            return
        }

        selectedPickupAddress = displayName

        placePickerState.isLoading = false
        placePickerState.isNoRegion = false
        placePickerState.placeName = displayName
        placePickerState.placeAddress = getString(R.string.pick_uploc)
    }

    private fun dialogCancelRide(hasCharge: Boolean) {
        cancelETATime()
        val chargeMessage: String?
        if (hasCharge) {
            val cancelAmount = get(mContext, Preferences.CANCELATION_AMOUNT)
            val cancelTime = get(mContext, Preferences.CANCELATION_TIME)
            chargeMessage =
                "Cancellation charge of $cancelAmount SAR will be applied, if you cancel after $cancelTime minutes."
        } else {
            chargeMessage = getString(R.string.you_might_have_to_wait_longer_if_you_cancel)
        }
        cancelRideHelper!!.show(isRoR, chargeMessage)
    }


    fun logoutUser() {
        try {
            clearPreference(mContext)

            runOnUiThread {
                val intent = Intent(mContext, SessionExpiredActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                mContext.startActivity(intent)
                finish()
                overridePendingTransition(
                    R.anim.left_in,
                    R.anim.left_out
                )

                /* AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
                            builder.setMessage(mContext.getResources().getString(R.string.your_login_session_expired)).setTitle(mContext.getResources().getString(R.string.alert));
                            builder.setCancelable(false);
                            builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    try {
                                        dialog.dismiss();
                                        Intent intent = new Intent(mContext, SplashScreenActivity.class);
                                        intent.putExtra("no_anim", "yes");
                                        mContext.startActivity(intent);
                                        finish();
                                        overridePendingTransition(
                                                R.anim.left_in,
                                                R.anim.left_out);
                                    } catch (Exception e) {
                                        logger.i("Exception in logout processing")
                                                e.toString());
                                    }
                                }
                            });

                            AlertDialog alertDialog = builder.create();
                            alertDialog.show();*/
            }

            //TODO commented branch.io
//            Branch.getInstance(cont).logout();
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    var numberOfAttempts: Int = 0
    var pastLatLong: LatLng? = null
    var currentLatLong: LatLng? = null

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collectLatest { state ->
                    // Handle Try Again Dialog
                    if (state.showTryAgainDialog && tryAgainDialog == null) {
                        tryAgainDialog = DialogTryAgainBridge.showDialog(this@ArrvingDriverActivity) {
                            viewModel.resetRetryCounters()
                            tryAgainDialog = null
                        }
                    } else if (!state.showTryAgainDialog && tryAgainDialog != null) {
                        tryAgainDialog?.dismiss()
                        tryAgainDialog = null
                    }

                    val statusChanged = currentStatus != state.currentStatus
                    val etaChanged =
                        Time_toReac != state.etaMinutes && state.etaMinutes.isNotBlank()
                    // Detect destination change: new dropLocation arrived from ViewModel
                    // (set by updateDestination after edit-destination or ETA fetch)
                    val newDropLat = state.dropLocation?.latitude ?: 0.0
                    val newDropLng = state.dropLocation?.longitude ?: 0.0
                    val destinationChanged = newDropLat != 0.0 && newDropLng != 0.0 &&
                        (newDropLat != destinationLatitude || newDropLng != destinationLongitude)
                    // Detect pickup change: set directly by confirmPickupUpdate
                    val newPickupLat = state.pickupLocation?.latitude ?: 0.0
                    val newPickupLng = state.pickupLocation?.longitude ?: 0.0
                    val pickupChanged = newPickupLat != 0.0 && newPickupLng != 0.0 &&
                        (newPickupLat != sourceLatitude || newPickupLng != sourceLongitude)

                    // 1. Sync status and context
                    currentStatus = state.currentStatus
                    lastEngagementInfo = state.lastEngagementInfo
                    engagementID = state.engagementId

                    // 2. Sync ETA (Map Marker uses driverETA + Time_toReac)
                    if (state.etaMinutes.isNotBlank()) {
                        val freshEta = state.etaMinutes.toIntOrNull() ?: 0
                        if (freshEta > 0) driverETA = freshEta
                        Time_toReac = state.etaMinutes
                    }

                    // 3. Sync pickup/drop coordinates from ViewModel dropLocation
                    //    (dropLocation is set by updateDestination, lastEngagementInfo is fallback)
                    if (newDropLat != 0.0 && newDropLng != 0.0) {
                        destinationLatitude = newDropLat
                        destinationLongitude = newDropLng
                    } else {
                        state.lastEngagementInfo?.let { info ->
                            val dropLat = info.opDropLatitude ?: 0.0
                            val dropLng = info.opDropLongitude ?: 0.0
                            if (dropLat != 0.0 && dropLng != 0.0) {
                                destinationLatitude = dropLat
                                destinationLongitude = dropLng
                            }
                        }
                    }
                    // Sync pickup coordinates — prefer the directly-updated pickupLocation
                    // (set by confirmPickupUpdate) over lastEngagementInfo, which is only
                    // updated after a full session refresh.
                    if (newPickupLat != 0.0 && newPickupLng != 0.0) {
                        sourceLatitude = newPickupLat
                        sourceLongitude = newPickupLng
                    } else {
                        state.lastEngagementInfo?.let { info ->
                            val pickupLat = info.pickupLatitude ?: 0.0
                            val pickupLng = info.pickupLongitude ?: 0.0
                            if (pickupLat != 0.0 && pickupLng != 0.0) {
                                sourceLatitude = pickupLat
                                sourceLongitude = pickupLng
                            }
                        }
                    }

                    // 4. Update driver location and animate marker
                    val newLoc = state.driverLocation
                    val prevLoc = state.previousDriverLocation
                    
                    if (newLoc != null) {
                        val locationChanged = prevLoc == null || 
                                (String.format("%.6f", newLoc.latitude) != String.format("%.6f", prevLoc.latitude)) || 
                                (String.format("%.6f", newLoc.longitude) != String.format("%.6f", prevLoc.longitude))
                        
                        logger.d("observeUiState (DriverLoc): newLoc=$newLoc, prevLoc=$prevLoc, changed=$locationChanged")

                        driverLatitude = newLoc.latitude
                        driverLongitude = newLoc.longitude

                        // Map marker management
                        if (mMap != null) {
                            // Stage 1 of Resume Animation: Focus on Car as soon as data arrives
                            if (isFirstUpdateAfterResume && !isCameraResumeFocused) {
                                isCameraResumeFocused = true
                                logger.d("observeUiState: [RESUME] Focus Step 1 - Car (Lat=${newLoc.latitude}, Lng=${newLoc.longitude})")
                                mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(newLoc.latitude, newLoc.longitude), 17f), 600, null)
                                
                                Handler(Looper.getMainLooper()).postDelayed({
                                    if (isFirstUpdateAfterResume) {
                                        logger.d("observeUiState: [RESUME] Focus Step 2 - Default View")
                                        refreshMarkersAndPolyline(isInitialZoom = true)
                                        isFirstUpdateAfterResume = false
                                    }
                                }, 1200)
                            }
                            
                            val fullRefreshNeeded = driverLocationMarker == null || statusChanged || destinationChanged || pickupChanged
                            
                            if (fullRefreshNeeded) {
                                logger.d("observeUiState: Full refresh needed (status/dest/pickup changed or marker null)")
                                refreshMarkersAndPolyline()
                            } else {
                                if (locationChanged) {
                                    logger.d("observeUiState: Smooth update (location changed)")
                                    
                                    val dist = FloatArray(1)
                                    if (prevLoc != null) {
                                        android.location.Location.distanceBetween(
                                            prevLoc.latitude, prevLoc.longitude,
                                            newLoc.latitude, newLoc.longitude,
                                            dist
                                        )
                                    }

                                    // 1. Double-guard: Strict lock if Arrived (Status 14)
                                    val isArrived = currentStatus == EngagementStatus.ARRIVED.getOrdinal()
                                    var shouldAnimate = true
                                    
                                    if (isArrived && prevLoc != null) {
                                        if (dist[0] < 15.0) {
                                            logger.d("observeUiState: [GUARD] Skipping Arrived movement of ${dist[0]}m ( < 15m threshold)")
                                            shouldAnimate = false
                                        }
                                    }

                                    if (shouldAnimate) {
                                        // Update polyline (asynchronously)
                                        filterPolylineData(
                                            if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) "1" else "3",
                                            newLoc,
                                            LatLng(sourceLatitude, sourceLongitude),
                                            LatLng(destinationLatitude, destinationLongitude),
                                            false
                                        )

                                        // Trigger car animation
                                        if (prevLoc != null && driverLocationMarker != null) {
                                            val isLargeJump = dist[0] > 150.0
                                            
                                            val isStartedState = currentStatus == EngagementStatus.STARTED.getOrdinal() || 
                                                               currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()
                                            val isArrivedState = currentStatus == EngagementStatus.ARRIVED.getOrdinal()
                                            
                                            // Enable fade animation if STARTED or Resuming, but strictly NOT if ARRIVED
                                            if (((isFirstUpdateAfterResume || isLargeJump) || isStartedState) && !isArrivedState) {
                                                logger.d("observeUiState: Using FADE animation (resume=$isFirstUpdateAfterResume, jump=$isLargeJump, dist=${dist[0]}m, status=$currentStatus)")
                                                val targetRotation = com.inride.client.home.movecar.MapMovingCarUtils.getRotation(prevLoc, newLoc)
                                                AnimationCarUtils.animateFadeUpdate(
                                                    newLoc,
                                                    driverLocationMarker!!,
                                                    targetRotation
                                                )
                                            } else {
                                                logger.d("observeUiState: Using GLIDE animation (dist=${dist[0]}m)")
                                                AnimationCarUtils.updateBusLocation(
                                                    prevLoc,
                                                    newLoc,
                                                    driverLocationMarker!!
                                                )
                                            }
                                        } else if (driverLocationMarker != null) {
                                            logger.d("observeUiState: Snapping driver marker to first live location")
                                            driverLocationMarker?.position = newLoc
                                        }
                                    }
                                }
                                
                                if (etaChanged) {
                                    logger.d("observeUiState: ETA label changed, refreshing markers")
                                    refreshMarkersAndPolyline()
                                }
                            }
                        }
                    } else if (statusChanged || destinationChanged || pickupChanged || etaChanged) {
                        logger.d("observeUiState: Location null but state changed - full refresh")
                        if (mMap != null) {
                            refreshMarkersAndPolyline()
                        }
                    }
                }
            }
        }
    }

    fun startShowingETA() {
        // Redundant — ETA polling is managed by ArrivingDriverViewModel
    }


    fun setCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        fusedLocationClient!!.lastLocation.addOnSuccessListener(
            this@ArrvingDriverActivity,
            OnSuccessListener { location: Location? ->
                if (location != null) {
                    handleLiveUserLocation(location, "last_location")
                } else {
                    locationManager = getSystemService(LOCATION_SERVICE) as LocationManager?
                    if (locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        if (ActivityCompat.checkSelfPermission(
                                this,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                                this,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                        }
                        locationManager!!.requestSingleUpdate(criteria, this, null)
                    } else if (locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        locationManager!!.requestSingleUpdate(criteria, this, null)
                    }
                }
            })
    }

    private fun animateCamera(latLng: LatLng) {
        val cameraPosition = CameraPosition.Builder().target(latLng).zoom(15f).build()
        logger.d("MapZoom animateCamera")
        mMap!!.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
    }

    fun EmergencyAlertAPI() {
        if (getInstance().isOnline()) {
            try {

                val params = HashMap<String, String>()
                params[Constants.KEY_ACCESS_TOKEN] = get(mContext, Preferences.ACCESS_TOKEN)
                params[Constants.KEY_ENGAGEMENT_ID] = engagementID + ""
                params["product_type"] = "1"
                params["latitude"] = get(mContext, Preferences.KEY_LATITUDE) + ""
                params["longitude"] = "" + get(mContext, Preferences.KEY_LONGITUDE)
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                HomeUtil.addDefaultParams(params)

                logger.d("EmergencyAlert: ${JSONObject(params as Map<*, *>)}")
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.emergencyAlert(params)

                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())

                            val gson = Gson()
                            val successResponse = gson.toJson(response.body())
                            logger.d("EmergencyAlertResponse: $successResponse")
                            if (jObj.has("flag")) {
                                val flag = jObj.getInt("flag")
                                val _msg = jObj.getString("message")
                                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                                    save(mContext, Preferences.KEY_EMERGENCY, "1")
                                    Handler(Looper.getMainLooper()).postDelayed({

                                        bottomSheetBehavior?.isDraggable = true
                                    }, 2000)
                                } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    logoutUser(mContext, this@ArrvingDriverActivity)
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
        }
    }

    fun EmergencyAlertDisableAPI() {
        if (getInstance().isOnline()) {
            try {

                val params = HashMap<String, String>()
                params[Constants.KEY_ACCESS_TOKEN] = get(mContext, Preferences.ACCESS_TOKEN)
                params[Constants.KEY_ENGAGEMENT_ID] = engagementID + ""
                params["product_type"] = "1"
                params["latitude"] = get(mContext, Preferences.KEY_LATITUDE) + ""
                params["longitude"] = "" + get(mContext, Preferences.KEY_LONGITUDE)
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                HomeUtil.addDefaultParams(params)
                logger.d("EmergencyAlert: ${JSONObject(params as Map<*, *>)}")
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.emergencyAlertDisable(params)

                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())

                            val gson = Gson()
                            val successResponse = gson.toJson(response.body())
                            logger.d("EmergencyAlertResponse: $successResponse")
                            if (jObj.has("flag")) {
                                val flag = jObj.getInt("flag")
                                val _msg = jObj.getString("message")
                                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                                    save(mContext, Preferences.KEY_EMERGENCY, "0")
                                    bottomSheetBehavior?.isDraggable = true

                                } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    logoutUser(mContext, this@ArrvingDriverActivity)
                                } else {
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()

                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()

                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
        }
    }


    // Redundant arrivingETA logic removed — using ViewModel observation instead

    private fun callApiPolyLineUpdate(encoded_path: String?) {
        if (getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = get(mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["engagement_id"] = lastEngagementInfo?.engagementId.toString() + ""
                params["action_type"] = "CLIENT"
                params["encoded_path"] = encoded_path ?: ""
                params["polygon_type"] = "ARRIVAL"

                HomeUtil().putDefaultParams(params)
                logger.d("UpdatePolyline API Params: ${JSONObject(params as Map<*, *>)}")


                addTextToTextView("API PARAMS PolylineUpdate -" + JSONObject(params as Map<*, *>))
                val resultCall = apiInterface.updatePolyLineCallback(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        var jObj: JSONObject? = null
                        try {
                            jObj = JSONObject(response.body().toString())

                            if (jObj.getInt("flag") == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                jObj.getInt("flag") == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                logoutUser(mContext, this@ArrvingDriverActivity)
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                if (!isDialodShow()) {
                                    //  somethingWentWrongDialog();
                                }
                            } else {
                                val locationModel = LocationModel(mContext)
                                locationModel.deleteLocationData()

                                /*Intent i = new Intent(mContext, ForegroundLocationService.class);
                                i.putExtra("type","Arrived");
                                i.putExtra("driverName",driverName);
                                i.putExtra("driverCarPlate",driverCarPlate);

                                try{
                                    if(isMyServiceRunning(ForegroundLocationService.class)) {
                                        logger.d("SERVICESTART: ALREADY RUNNING")
                                    }else{
                                        context.startService(i);
                                    }
                                }catch (Exception e){
                                    e.printStackTrace();
                                }*/
                            }
                        } catch (e: JSONException) {
                            throw RuntimeException(e)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        if (!isDialodShow()) {
                            //  somethingWentWrongDialog();
                        }
                        addTextToTextView("API FAIL PolylineUpdate -" + t.message)
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    public override fun onStart() {
        super.onStart()
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
    }

    override fun onDestroy() {
        stopLiveLocationUpdates()
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        cancelETATime()
        recenterHandler.removeCallbacksAndMessages(null)
        clearCancelHandler()
        handlerHourly?.removeCallbacksAndMessages(null)
        handlerHourly = null
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()?.disconnectSocket()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onSocketConnectionStatus(event: SocketConnectionStatusEvent) {
        socketDebugOverlay?.updateStatus(event)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: MutableMap<*, *>?) {
        logger.d("onEvent push data: $data")
        if (data != null) {
            val message = data[NotificationConstant.Companion.KEY_MESSAGE].toString()
            try {
                val jObj = JSONObject(message)
                val flag = jObj.optInt(NotificationConstant.Companion.KEY_FLAG)

                if (flag == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal()) {
                    logger.w("RIDE_REJECTED_BY_DRIVER via push map event. Navigating immediately to find driver.")
                    navigateToFindDriverImmediately()
                    return
                }
                
                // Delegate to ViewModel for state updates
                val dataMap = mutableMapOf<String, Any>()
                jObj.keys().forEach { key -> dataMap[key] = jObj.get(key) }
                viewModel.handlePushEvent(flag, dataMap)

                // Activity-specific side effects that aren't fully in ViewModel yet
                when (flag) {
                    PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal(),
                    PushFlags.DRIVER_ARRIVED.getOrdinal(),
                    PushFlags.RIDE_STARTED.getOrdinal(),
                    PushFlags.RIDE_ENDED.getOrdinal(),
                    PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal(),
                    PushFlags.UPDATE_FARE_REQUEST.getOrdinal() -> {
                        GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                        if (flag == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal()) {
                            val title = jObj.optString(
                                NotificationConstant.Companion.KEY_TITLE,
                                resources.getString(R.string.app_name)
                            )
                            notificationManager(
                                this,
                                title,
                                jObj.optString(NotificationConstant.Companion.KEY_MESSAGE)
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(eventCurrentLocation: EventCurrentLocation) {
        addTextToTextView("Current location: " + eventCurrentLocation.currentLatitude + "," + eventCurrentLocation.currentLongitude)
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: CustomerArrivedSocket) {
        logger.d("onEvent CustomerArrivedSocket: ${data.message}")
        try {
            val jObj = JSONObject(data.message)
            val flag = jObj.optInt(NotificationConstant.Companion.KEY_FLAG, 0)

            // Short-circuit cancel flow: avoid parsing/refresh flicker and return instantly.
            if (flag == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal()) {
                logger.w("RIDE_REJECTED_BY_DRIVER via socket. Navigating immediately to find driver.")
                navigateToFindDriverImmediately()
                return
            }

            // 1. Centralized parsing via ViewModel (GSON-based)
            val jsonObject = JsonParser.parseString(data.message).asJsonObject
            viewModel.parseEtaResponse(jsonObject)

            // 2. Delegate to ViewModel for state/navigation updates
            val dataMap = mutableMapOf<String, Any>()
            jObj.keys().forEach { key -> dataMap[key] = jObj.get(key) }
            viewModel.handlePushEvent(flag, dataMap)

            // 3. Legacy flag handling for special events

            if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
            ) {
                logoutUser(mContext, this@ArrvingDriverActivity)
            } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                if (!isDialodShow()) {
                    somethingWentWrongDialog()
                }
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 5
            ) {
                // Redirection handled via ViewModel status change detection
            }
            if (PushFlags.DRIVER_ARRIVED.getOrdinal() == flag) {
                logger.i("GCMIntentServices: DRIVER_ARRIVED received")
                GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                // Redirection handled via ViewModel status change detection
            }
            if (PushFlags.RIDE_STARTED.getOrdinal() == flag) {
                logger.i("GCMIntentServices: RIDE_STARTED received")
                GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                // Redirection handled via ViewModel status change detection
            }
            if (PushFlags.RIDE_ENDED.getOrdinal() == flag) {
                logger.i("GCMIntentServices: RIDE_ENDED received")
                GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                // Redirection handled via ViewModel status change detection
            }
            if (PushFlags.STATUS_CHANGED.getOrdinal() == flag) {
                logger.i("GCMIntentServices: STATUS_CHANGED received")
                GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                // Redirection handled via ViewModel status change detection
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 304
            ) {
                GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                openUpdateFareDialog(
                    jObj.getString("message"),
                    jObj.getInt("ride_id"),
                    jObj.getString("fare")
                )
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 600
            ) {
                lottiChat?.visibility = View.VISIBLE
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 308
            ) {
                if (jObj.has("fare")) {
                    fromUpdatefare = true
                    val fare = jObj.getString("fare")
                }
            }
            if (PushFlags.RIDE_ENDED.getOrdinal() == flag) {
                logger.i("GCMIntentServices: RIDE_ENDED received, total_fare=${jObj.get("total_fare")}")
                GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                // Handled via ViewModel status change detection
            }

            if (PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() == flag) {
                GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                // Handled via ViewModel.handlePushEvent -> NavigateToHome("Yes")
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 19
            ) {
                // Redundant call removed
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 317
            ) {
                GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
                // Handled via ViewModel.handlePushEvent -> refreshSession()
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 319
            ) {
                Toast.makeText(
                    mContext,
                    jObj.getString(NotificationConstant.Companion.KEY_MESSAGE),
                    Toast.LENGTH_SHORT
                ).show()
                // Handled via ViewModel.handlePushEvent -> refreshSession()
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 321
            ) {
                // Handled via ViewModel.handlePushEvent -> refreshSession()
            }

            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 1323
            ) {
                val breakJson =
                    JSONObject(jObj.getString(NotificationConstant.Companion.KEY_MESSAGE))
                val callerName = breakJson.getString("otherusername")
                //String callerImage = breakJson.getString("sender_image");
                val receiveCallAction = Intent(applicationContext, CallActivity::class.java)
                receiveCallAction.putExtra("callerName", callerName)
                //receiveCallAction.putExtra("callerImage",callerImage);
                receiveCallAction.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(receiveCallAction)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun navigateToFindDriverImmediately() {
        if (isDriverCancelNavigationInProgress || isFinishing || isDestroyed) return
        isDriverCancelNavigationInProgress = true
        runOnUiThread {
            GCMIntentService.startRing(this@ArrvingDriverActivity, 1)
            val hasLastEngagement = get(mContext, Preferences.LAST_ENGAGEMENT_DATA).isNotEmpty()
            logger.w(
                "RideCancelNav: restoreSource=Socket/Push, " +
                    "hasLastEngagement=$hasLastEngagement, target=Home(RideCancel), clearTask=true"
            )
            val intent = Intent(mContext, HomeActivity::class.java).apply {
                putExtra("RideCancel", "Yes")
                putExtra("RideCancelSource", "ARRIVING_SOCKET_PUSH")
                addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_NEW_TASK
                )
            }
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }
    }


    var dialogOffer: Dialog? = null
    fun openUpdateFareDialog(msg: String, ride_id: Int, fare: String?) {
        dialogOffer = showFareRequestDialogReturning(
            mContext,
            msg,
            { callDeclinedUpdatedFareRide(ride_id.toLong(), fare, dialogOffer) }
        ) { callAcceptUpdatedFareRide(ride_id.toLong(), fare, dialogOffer) }
    }

    fun callAcceptUpdatedFareRide(ride_id: Long, fare: String?, mDialog: Dialog?) {
        if (getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = get(mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["login_type"] = "0"
                params["latitude"] = get(mContext, Preferences.KEY_LATITUDE) + ""
                params["longitude"] = get(mContext, Preferences.KEY_LONGITUDE) + ""
                params["current_latitude"] = get(mContext, Preferences.KEY_LATITUDE) + ""
                params["current_longitude"] = get(mContext, Preferences.KEY_LONGITUDE) + ""
                val roundedFare = fare?.toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: (fare ?: "")
                params["fare"] = roundedFare
                params["engagement_id"] = ride_id.toString() + ""

                HomeUtil().putDefaultParams(params)
                logger.d("FindADriver API Params (Accept): ${JSONObject(params as Map<*, *>)}")

                val resultCall = apiInterface.acceptUpdatedFare(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())
                            val flag = jObj.getInt("flag")
                            if (jObj.getInt("flag") == 200) {
                                if (mDialog != null) {
                                    mDialog.dismiss()
                                }
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                if (!isDialodShow()) {
                                    somethingWentWrongDialog()
                                }
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                logoutUser(mContext, this@ArrvingDriverActivity)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        if (!isDialodShow()) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun callDeclinedUpdatedFareRide(ride_id: Long, fare: String?, mDialog: Dialog?) {
        if (getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = get(mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["login_type"] = "0"
                params["latitude"] = get(mContext, Preferences.KEY_LATITUDE) + ""
                params["longitude"] = get(mContext, Preferences.KEY_LONGITUDE) + ""
                params["current_latitude"] = get(mContext, Preferences.KEY_LATITUDE) + ""
                params["current_longitude"] = get(mContext, Preferences.KEY_LONGITUDE) + ""
                val roundedFare = fare?.toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: (fare ?: "")
                params["fare"] = roundedFare
                params["engagement_id"] = ride_id.toString() + ""

                HomeUtil().putDefaultParams(params)
                logger.d("FindADriver API Params (Decline): ${JSONObject(params as Map<*, *>)}")

                val resultCall = apiInterface.declinedUpdatedFare(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())
                            val flag = jObj.getInt("flag")
                            if (jObj.getInt("flag") == 200) {
                                if (mDialog != null) {
                                    mDialog.dismiss()
                                    mDialog.cancel()
                                }
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                logoutUser(mContext, this@ArrvingDriverActivity)
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                if (!isDialodShow()) {
                                    somethingWentWrongDialog()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        if (!isDialodShow()) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    var bottomSheetDialog: BottomSheetDialog? = null
    fun openUpdateFareDialog() {
        bottomSheetDialog = DialogBridge.showOfferFareBottomSheet(
            this,
            lastEngagementInfo?.currency ?: "",
            object : OfferFareCallback {
                override fun onConfirm(price: String) {
                    if (!price.isEmpty()) {
                        try {
                            val enteredFare = price.toDouble()
                            if (enteredFare != 0.0) {
                                var rideFare =
                                    lastEngagementInfo?.final_settled_fare?.toDouble() ?: 0.0
                                if (lastEngagementInfo?.final_settled_fare != null) {
                                    if (rideFare < enteredFare) {
                                        updateOfferFareByCustomer(enteredFare.toString() + "")
                                    } else {
                                        Toast.makeText(
                                            mContext,
                                            "Amount should be greater than ride fare",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        } catch (e: NumberFormatException) {
                            e.printStackTrace()
                        }
                    }
                }

                override fun onCancel() {
                    // bottom sheet already dismissed by bridge
                }
            }
        )
    }

    fun updateOfferFareByCustomer(fare: String?) {
        if (getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = get(mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["login_type"] = "0"
                params["latitude"] = get(mContext, Preferences.KEY_LATITUDE) + ""
                params["longitude"] = get(mContext, Preferences.KEY_LONGITUDE) + ""
                params["current_latitude"] = get(mContext, Preferences.KEY_LATITUDE) + ""
                params["current_longitude"] = get(mContext, Preferences.KEY_LONGITUDE) + ""
                val roundedFare = fare?.toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: (fare ?: "")
                params["fare"] = roundedFare
                params["engagement_id"] = engagementID + ""

                HomeUtil().putDefaultParams(params)
                logger.d("FindADriver API Params (UpdateFare): ${JSONObject(params as Map<*, *>)}")

                val resultCall = apiInterface.updatedMyFare(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())
                            val flag = jObj.getInt("flag")
                                if (jObj.getInt("flag") == 200) {
                                    val msg = jObj.getString("message")
                                    AppToast.showComposeToast(
                                        activity = this@ArrvingDriverActivity,
                                        message = msg,
                                        backgroundColor = InRideColors.DarkBlue
                                    )
                                    if (bottomSheetDialog != null) {
                                        bottomSheetDialog!!.dismiss()
                                    }
                                    // Refresh entire engagement data to get new ETA and update Arrived by time
                                    callApiLoginAccessToken(mContext, "")
                                } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                logoutUser(mContext, this@ArrvingDriverActivity)
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                if (!isDialodShow()) {
                                    if (!isDialodShow()) {
                                        somethingWentWrongDialog()
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        addTextToTextView("API PARAMS UpdateCustomer -" + t.message)
                        if (!isDialodShow()) {
                            if (!isDialodShow()) {
                                somethingWentWrongDialog()
                            }
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private val markersCustomers: ArrayList<Marker> = ArrayList<Marker>()

    private fun clearCustomerMarkers(keepDriver: Boolean = false) {
        logger.e("clearCustomerMarkers: keepDriver=$keepDriver")
        val iterator = markersCustomers!!.iterator()
        while (iterator.hasNext()) {
            val marker = iterator.next()
            if (keepDriver && marker.tag == "driverMarker") {
                // Skip removing driver marker from map and list
                continue
            }
            marker.remove()
            iterator.remove()
        }
    }


    private fun clearOtherMarkers() {
        logger.e("clearOtherMarkers: clearing all non-driver markers")
        for (marker in markersCustomers!!) {
            if (marker.tag != null && marker.tag
                    .toString() != "driverMarker"
            ) marker.remove()
        }
        markersCustomers.clear()
    }

    private fun addCustomerMarker(marker: Marker, tag: String?) {
        marker.tag = tag
        if (markersCustomers != null && !markersCustomers.contains(marker)) {
            markersCustomers.add(marker)
        }
    }

    fun addCustomerPointB(map: GoogleMap, latLng: LatLng, arrivalTime: String = ""): Marker {
        val markerOptions = MarkerOptions()
        markerOptions.snippet("")
        markerOptions.position(latLng)
        markerOptions.anchor(0.5f, 0.5f)
        markerOptions.zIndex(2.0f)
        markerOptions.icon(
            BitmapDescriptorFactory.fromBitmap(
                createArrivedDestinationMarker(arrivalTime)
            )
        )
        // markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_destination_marler));
        return map.addMarker(markerOptions)!!
    }

    private fun getArriveTextBitmapSvg(context: Context?, text: String?, fontSize: Int): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.arrived_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        val markerRating = markerLayout.findViewById<View?>(R.id.marker_text) as TextView
        markerImage.setImageResource(R.drawable.ic_arrived_marker)
        markerRating.text = text
        markerLayout.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        markerLayout.layout(0, 0, markerLayout.measuredWidth, markerLayout.measuredHeight)
        val bitmap = Bitmap.createBitmap(
            markerLayout.measuredWidth,
            markerLayout.measuredHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }

    fun getArriveTextBitmap(context: Context, text: String?, fontSize: Int): Bitmap {
// ic_centre_pin_big
        val textView = TextView(context)
        val textToWrite = if (text == null) "--" else text
        textView.text = textToWrite
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (2 * fontSize.toFloat()).toInt().toFloat())
        val typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold)
        //textView.setGravity(Gravity.CENTER | Gravity.CENTER);
        textView.setTypeface(typeface)
        val boundsText = Rect()
        val width = (220.0f * 0.85 * 2).toInt()
        val height = (100.0f * 0.85 * 2).toInt()

        val conf = Bitmap.Config.ARGB_8888
        val bmpText = Bitmap.createBitmap(width, height, conf)

        val paint: Paint = textView.paint
        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText)
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL


        val canvasText = Canvas(bmpText)
        val shape = context.resources.getDrawable(R.drawable.arrived_marker_ic)
        shape.setBounds(0, 0, bmpText.width, bmpText.height)
        shape.draw(canvasText)
        if (text != null) {
            canvasText.drawText(
                textToWrite,
                (canvasText.width / 2).toFloat(),
                (25f * 2),
                paint
            )
        } else {
            canvasText.drawText(
                textToWrite,
                (canvasText.width / 2).toFloat(),
                (25f * 2),
                paint
            )
        }
        return bmpText
    }

    fun addCustomerPointA(map: GoogleMap, latLng: LatLng, timeToShow: String): Marker {
        val markerOptions = MarkerOptions()
        markerOptions.snippet("")
        markerOptions.position(latLng)
        markerOptions.anchor(0.5f, 0.5f)
        markerOptions.zIndex(2.0f)
        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(timeToShow)))
        return map.addMarker(markerOptions)!!
    }

    private fun createStoreMarker(time: String?): Bitmap {
        return MarkerHelper().createStoreMarker(time, layoutInflater)
    }

    fun addCustomerPointAArrived(map: GoogleMap, latLng: LatLng): Marker {
        val markerOptions = MarkerOptions()
        markerOptions.snippet("")
        markerOptions.position(latLng)
        markerOptions.anchor(0.5f, 0.5f)
        markerOptions.zIndex(2.0f)
        // markerOptions.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, Time_toReac, 16)));
        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(createArrivedMarker()))
        //  markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker));
        return map.addMarker(markerOptions)!!
    }

    private fun createArrivedMarker(): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.pink_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        markerImage.setImageResource(R.drawable.source_new_pink_icon)
        markerLayout.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        markerLayout.layout(0, 0, markerLayout.measuredWidth, markerLayout.measuredHeight)
        val bitmap = Bitmap.createBitmap(
            markerLayout.measuredWidth,
            markerLayout.measuredHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }

    fun addCustomerPointBArrived(map: GoogleMap, latLng: LatLng): Marker {
        val markerOptions = MarkerOptions()
        markerOptions.snippet("")
        markerOptions.position(latLng)
        markerOptions.anchor(0.5f, 0.5f)
        markerOptions.zIndex(2.0f)
        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(createArrivedDestinationMarker()))
        // markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_destination_marler));
        return map.addMarker(markerOptions)!!
    }

    private fun createArrivedDestinationMarker(arrivalTime: String = ""): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.destination_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        val markerText = markerLayout.findViewById<View?>(R.id.marker_text) as TextView
        markerImage.setImageResource(R.drawable.ic_arrived_marker)

        if (arrivalTime.isNotBlank()) {
            markerText.visibility = View.VISIBLE
            // Use "Arrived by" prefix as requested by user for destination markers
            val labelPrefix = if (arrivalTime.contains(":")) "Arrived by " else ""
            markerText.text = "$labelPrefix$arrivalTime"
        } else {
            markerText.visibility = View.GONE
        }

        markerLayout.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        markerLayout.layout(0, 0, markerLayout.measuredWidth, markerLayout.measuredHeight)
        val bitmap = Bitmap.createBitmap(
            markerLayout.measuredWidth,
            markerLayout.measuredHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }

    private fun getArrivalTime(etaMinutes: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MINUTE, etaMinutes)
        // Fix Issue 4: Use Locale.ENGLISH to guarantee "hh:mm" always renders as
        // "02:30" (12-hour with leading zero, NO AM/PM) on all device locales,
        // including Arabic where Locale.getDefault() could add Arabic AM/PM symbols.
        val sdf = SimpleDateFormat("hh:mm", Locale.ENGLISH)
        return sdf.format(calendar.time)
    }


    fun getTextBitmap(context: Context, text: String?, fontSize: Int): Bitmap {
// ic_centre_pin_big
        val _scale = min(Xscale(), Yscale())
        val textView = TextView(context)
        val textToWrite = if (text == null) "--" else text
        textView.text = textToWrite

        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (2 * fontSize.toFloat()).toInt().toFloat())
        val typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold)
        textView.setTypeface(typeface)
        textView.setPadding(0, 5, 0, 0)
        val boundsText = Rect()
        val width = (57.0f * 0.85 * 2).toInt()
        val height = (95.0f * 0.85 * 2).toInt()

        val conf = Bitmap.Config.ARGB_8888
        val bmpText = Bitmap.createBitmap(width, height, conf)

        val paint: Paint = textView.paint
        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText)
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.WHITE

        val canvasText = Canvas(bmpText)

        val shape = context.resources.getDrawable(R.drawable.marker_newpink)
        shape.setBounds(0, 5, bmpText.width, bmpText.height)
        shape.draw(canvasText)
        if (text != null) {
            var minsText = context.getString(R.string.min).uppercase(Locale.getDefault())
            try {
                minsText =
                    if (text.toDouble().roundToLong() > 1) context.getString(R.string.mins)
                        .uppercase(
                            Locale.getDefault()
                        ) else context.getString(R.string.min).uppercase(Locale.getDefault())
            } catch (e: Exception) {
                e.printStackTrace()
            }
            val extraMargin = if (text.equals("-", ignoreCase = true)) (50f * 2).toInt() else 0
            canvasText.drawText(
                minsText,
                (canvasText.width / 2).toFloat(),
                ((23f * 2).toInt() + boundsText.height() + extraMargin).toFloat(),
                paint
            )
            canvasText.drawText(
                textToWrite,
                (canvasText.width / 2).toFloat(),
                (20f * 2),
                paint
            )
        } else {
            canvasText.drawText(
                textToWrite,
                (canvasText.width / 2).toFloat(),
                (23f * 2),
                paint
            )
        }
        return bmpText
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val startMain = Intent(Intent.ACTION_MAIN)
        startMain.addCategory(Intent.CATEGORY_HOME)
        startMain.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(startMain)
        finishAffinity()
    }

    fun addTextToTextView(strTemp: String?) {
        if (tvLogs != null) {
            runOnUiThread {
                val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val currentDateandTime = sdf.format(Date())

                //append the new text to the bottom of the TextView
                tvLogs?.append(currentDateandTime + " ~ " + strTemp + "\n**********************\n")

                //scroll chat all the way to the bottom of the text
                //HOWEVER, this won't scroll all the way down !!!
                //chat_ScrollView.fullScroll(View.FOCUS_DOWN);

                //INSTEAD, scroll all the way down with:
                scView?.post { scView?.fullScroll(View.FOCUS_DOWN) }
            }
        }
    }

    fun getRotation(start: LatLng, end: LatLng): Float {
        val latDifference = abs(start.latitude - end.latitude)
        val lngDifference = abs(start.longitude - end.longitude)
        var rotation = -1f
        if (start.latitude < end.latitude && start.longitude < end.longitude) {
            rotation = Math.toDegrees(atan(lngDifference / latDifference)).toFloat()
        }
        if (start.latitude >= end.latitude && start.longitude < end.longitude) {
            rotation = (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 90).toFloat()
        }
        if (start.latitude >= end.latitude && start.longitude >= end.longitude) {
            rotation = (Math.toDegrees(atan(lngDifference / latDifference)) + 180).toFloat()
        }
        if (start.latitude < end.latitude && start.longitude >= end.longitude) {
            rotation = (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 270).toFloat()
        }
        return rotation
    }


    //====================without animation=================

    private fun filterPolylineData(
        type: String?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        // Determine source/destination points based on ride status
        val srcLat: Double
        val srcLng: Double
        val dstLat: Double
        val dstLng: Double
        when (currentStatus) {
            EngagementStatus.ACCEPTED.getOrdinal() -> {
                // Driver → Pickup (Until arrived)
                srcLat = driverLatLng.latitude; srcLng = driverLatLng.longitude
                dstLat = source.latitude; dstLng = source.longitude
            }
            EngagementStatus.ARRIVED.getOrdinal() -> {
                // User wants no polyline between source and destination when driver has arrived.
                runOnUiThread {
                    pathToDropLocationPolyline?.remove()
                    pathToDropLocationPolyline = null
                }
                return
            }
            EngagementStatus.STARTED.getOrdinal(), EngagementStatus.RIDE_ON_RIDE.getOrdinal() -> {
                // Driving to destination — Driver → Destination
                srcLat = driverLatLng.latitude; srcLng = driverLatLng.longitude
                dstLat = destination.latitude; dstLng = destination.longitude
            }
            else -> {
                // Fallback — Pickup → Destination
                srcLat = source.latitude; srcLng = source.longitude
                dstLat = destination.latitude; dstLng = destination.longitude
            }
        }

        if (srcLat == 0.0 && srcLng == 0.0) {
            logger.e("filterPolylineData: source coords are 0,0 — skipping")
            return
        }
        val routeKey = buildActiveRideRouteKey(srcLat, srcLng, dstLat, dstLng, currentStatus)
        if (routeKey == inFlightPolylineRouteKey) {
            logger.d("filterPolylineData: duplicate active-ride polyline skipped routeKey=$routeKey")
            return
        }
        if (routeKey == cachedPolylineRouteKey && !cachedPolylinePoints.isNullOrEmpty()) {
            logger.d("filterPolylineData: active-ride polyline cache HIT routeKey=$routeKey")
            drawPolylineOnMap(cachedPolylinePoints!!, isZoomPerform)
            return
        }
        inFlightPolylineRouteKey = routeKey

        val suffix = "$srcLng,$srcLat;$dstLng,$dstLat?overview=false&geometries=polyline&steps=true"
        val providerSelection = LocationRoutingPolicy.selectPolylineProvider(
            sourceLat = srcLat,
            sourceLng = srcLng,
            remotePolylineUrl = Constants.POLYLINE_URL,
            openStreetPolylineUrl = Constants.OPEN_STREET_POLYLINE_URL
        )
        val osrmUrl = "${providerSelection.openStreetBaseUrl}/routed-car/route/v1/driving/$suffix"

        val countryForLog = if (providerSelection.isSaudiPickup) "SA" else "NON_SA"
        logger.d(
            "filterPolylineData: country=$countryForLog, selectedProvider=${providerSelection.selectedProvider}, src=($srcLat,$srcLng), dst=($dstLat,$dstLng)"
        )

        if (providerSelection.isSaudiPickup && providerSelection.hasRemotePolylineUrl) {
            val remoteUrl = "${providerSelection.remoteBaseUrl}/$suffix"
            logger.d("filterPolylineData: remoteOrsUrl=$remoteUrl")
            logger.d("filterPolylineData: osrmFallbackUrl=$osrmUrl")
            callOrsPolyline(remoteUrl, osrmUrl, srcLat, srcLng, dstLat, dstLng, isZoomPerform, routeKey)
        } else {
            logger.d("filterPolylineData: nonSaudi -> osrmUrl=$osrmUrl")
            callOsrmFallbackPolyline(osrmUrl, isZoomPerform, routeKey)
        }
    }

    private fun buildActiveRideRouteKey(srcLat: Double, srcLng: Double, dstLat: Double, dstLng: Double, status: Int): String {
        return String.format(Locale.US, "%.5f,%.5f|%.5f,%.5f|%d", srcLat, srcLng, dstLat, dstLng, status)
    }

    /**
     * Calls [primaryUrl] (ORS remote config).
     * On 200 → draws polyline.
     * On ANY non-200 (404, 400, etc.) → retries with [fallbackUrl] (OSRM / routing.openstreetmap.de).
     */
    private fun callOrsPolyline(
        primaryUrl: String,
        fallbackUrl: String,
        srcLat: Double,
        srcLng: Double,
        dstLat: Double,
        dstLng: Double,
        isZoomPerform: Boolean,
        routeKey: String
    ) {
        if (!getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
            logger.d("callOrsPolyline: calling primary=$primaryUrl")
            apiInterface.getGoogleDirection(primaryUrl).enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    logger.d("callOrsPolyline: primary response code=${response.code()}")
                    if (response.code() == 200 && response.body() != null) {
                        val bodyString = response.body().toString()
                        lifecycleScope.launch {
                            val latLngList = withContext(Dispatchers.Default) { getLatLngListFromOSM(bodyString) }
                            if (latLngList.isNotEmpty()) {
                                drawPolylineOnMap(latLngList, isZoomPerform, routeKey)
                                return@launch
                            }
                            logger.d("callOrsPolyline: primary empty, falling back to $fallbackUrl")
                            callOsrmFallbackPolyline(fallbackUrl, isZoomPerform, routeKey)
                        }
                        return
	                    }
	                    // Non-200 or empty → fall back to OSRM
	                    logger.d("callOrsPolyline: primary failed, falling back to $fallbackUrl")
	                    callOsrmFallbackPolyline(fallbackUrl, isZoomPerform, routeKey)
	                }
	                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
	                    logger.e("callOrsPolyline: primary onFailure: ${t.message}")
	                    callOsrmFallbackPolyline(fallbackUrl, isZoomPerform, routeKey)
	                }
	            })
	        } catch (e: Exception) {
	            logger.e("callOrsPolyline: exception: ${e.message}")
	            callOsrmFallbackPolyline(fallbackUrl, isZoomPerform, routeKey)
	        }
	    }

	    /** Fallback: OSRM via routing.openstreetmap.de */
	    private fun callOsrmFallbackPolyline(fullUrl: String, isZoomPerform: Boolean, routeKey: String) {
        if (!getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
            logger.d("callOsrmFallbackPolyline: calling $fullUrl")
            apiInterface.getGoogleDirection(fullUrl).enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    logger.d("callOsrmFallbackPolyline: response code=${response.code()}")
                    if (response.code() == 200 && response.body() != null) {
                        val bodyString = response.body().toString()
                        lifecycleScope.launch {
                            val latLngList = withContext(Dispatchers.Default) { getLatLngListFromOSM(bodyString) }
                            if (latLngList.isNotEmpty()) {
                                drawPolylineOnMap(latLngList, isZoomPerform, routeKey)
                                return@launch
                            }
                            logger.e("callOsrmFallbackPolyline: fallback returned empty route")
                            if (inFlightPolylineRouteKey == routeKey) inFlightPolylineRouteKey = null
                        }
                        return
	                    }
	                    logger.e("callOsrmFallbackPolyline: fallback also failed, code=${response.code()}")
                        if (inFlightPolylineRouteKey == routeKey) inFlightPolylineRouteKey = null
	                }
	                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
	                    logger.e("callOsrmFallbackPolyline: onFailure: ${t.message}")
                        if (inFlightPolylineRouteKey == routeKey) inFlightPolylineRouteKey = null
	                }
	            })
	        } catch (e: Exception) {
	            logger.e("callOsrmFallbackPolyline: exception: ${e.message}")
            if (inFlightPolylineRouteKey == routeKey) inFlightPolylineRouteKey = null
	        }
	    }

	    /** Draws the polyline list on the map (must be called on UI thread via runOnUiThread). */
	    private fun drawPolylineOnMap(latLngList: List<LatLng>, isZoomPerform: Boolean, routeKey: String? = null) {
	        runOnUiThread {
	            try {
                    if (routeKey != null && routeKey != inFlightPolylineRouteKey && routeKey != cachedPolylineRouteKey) {
                        logger.d("drawPolylineOnMap: stale route ignored routeKey=$routeKey")
                        return@runOnUiThread
                    }
                pathToDropLocationPolylineOptions = PolylineOptions()
                val color = if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                    ContextCompat.getColor(mContext, R.color.dark_blue)
                } else {
                    ContextCompat.getColor(mContext, R.color.blue_new)
                }
                pathToDropLocationPolylineOptions!!
                    .color(color)
                    .geodesic(false)
                    .zIndex(5f)
                    .width(10f)
                for (point in latLngList) {
                    pathToDropLocationPolylineOptions!!.add(point)
                }

                if (mMap != null) {
                    val newPolyline = mMap!!.addPolyline(pathToDropLocationPolylineOptions!!)
                    
                    if (pathToDropLocationPolyline != null) {
                        pathToDropLocationPolyline!!.remove()
                    }
                    pathToDropLocationPolyline = newPolyline
                    
	                    logger.d("drawPolylineOnMap: polyline drawn, points=${latLngList.size}")
                        if (routeKey != null) {
                            cachedPolylineRouteKey = routeKey
                            cachedPolylinePoints = latLngList.map { LatLng(it.latitude, it.longitude) }
                            if (inFlightPolylineRouteKey == routeKey) inFlightPolylineRouteKey = null
                        }

	                    if (isZoomPerform) {
                        try {
                            val builder = LatLngBounds.Builder()
                            builder.include(latLngList[0])
                            builder.include(latLngList[latLngList.size - 1])
                            val padding = (screenHeight / 100.0f).toInt() * 15
                            mMap!!.animateCamera(
                                CameraUpdateFactory.newLatLngBounds(builder.build(), padding),
                                1000, null
                            )
                        } catch (e: Exception) {
                            logger.e("drawPolylineOnMap zoom error: ${e.message}")
                        }
                    }
                }
	            } catch (e: Exception) {
	                logger.e("drawPolylineOnMap: exception: ${e.message}")
                    if (routeKey != null && inFlightPolylineRouteKey == routeKey) inFlightPolylineRouteKey = null
	            }
	        }
	    }



    // animatePolylinePulse has been removed

    private fun callPolylineAterFail(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            logger.e("callPolylineAterFail: all providers exhausted")
            return
        }
        val mapName = modify[updatePosition]!!.mapName
        logger.d("callPolylineAterFail: trying position=$updatePosition, mapName=$mapName")

        when {
            mapName.equals("GOOGLE", ignoreCase = true) -> {
                // Skip Google — never used. Try next in sequence.
                logger.d("callPolylineAterFail: skipping GOOGLE, trying next")
                callPolylineAterFail(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
            }
            mapName.equals("OPENSTREET", ignoreCase = true) -> {
                callApiOpenStreetPolyline(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
            }
            mapName.equals("SELFSERVER", ignoreCase = true) -> {
                callSelfDirection1(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
            }
            else -> {
                logger.e("callPolylineAterFail: unknown mapName=$mapName")
            }
        }
    }

    private fun callApiOpenStreetPolyline(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        logger.d("callApiOpenStreetPolyline: isZoomPerform=$isZoomPerform")
        if (getInstance().isOnline()) {
            try {
                // Markers are now managed by refreshMarkersAndPolyline() —
                // this method only handles polyline drawing.
                val prevLoc = Location("service Provider")
                prevLoc.latitude = destination.latitude
                prevLoc.longitude = destination.longitude
                logger.d("newDest: $prevLoc")
                val newLoc = Location("service Provider")
                newLoc.latitude = source.latitude
                newLoc.longitude = source.longitude
                logger.d("newSource: $newLoc")

// Rotation is handled by the smooth animation loop in observeUiState

                var polySourceLatitude = ""
                var polySourceLongitude = ""
                var polyDestinationLatitude = ""
                var polyDestinationLongitude = ""

                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = source.latitude.toString() + ""
                    polyDestinationLongitude = source.longitude.toString() + ""
                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                } else {
                    polySourceLatitude = source.latitude.toString() + ""
                    polySourceLongitude = source.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                }
                logger.d("polySourceLatlong: ${driverLatLng.latitude},${driverLatLng.longitude}-${polyDestinationLatitude},${polyDestinationLongitude}")
                logger.d("polyDestinationLatlong: $polyDestinationLatitude,$polyDestinationLongitude")

                val apiInterface = ApiClient.openStreetPolylineClient
                    .create<ApiInterface>(ApiInterface::class.java)
                val _local = LocaleHelper.getLanguage(getInstance())

                val resultCall = apiInterface.createPolyLine(
                    polySourceLongitude,
                    polySourceLatitude,
                    polyDestinationLongitude, polyDestinationLatitude,
                    "false", "polyline", "true"
                )
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            if (response.code() == 400) {
                                val mObj = JSONObject(response.errorBody()!!.string())
                                if (mObj.getString("code") == "NoRoute") {
                                    Toast.makeText(
                                        mContext,
                                        mObj.getString("code"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        mContext,
                                        response.errorBody()!!.string(),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                callPolylineAterFail(
                                    linePosition,
                                    modify,
                                    type,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            } else {
                                val mObj = JSONObject(response.body().toString())
                                val mArray = mObj.getJSONArray("routes")
                                val _routes = mArray.getJSONObject(0)

                                val mLatLongListForPolyline: List<LatLng> =
                                    getLatLngListFromOSM(response.body().toString())

                                //  if(currentStatus != EngagementStatus.ARRIVED.getOrdinal()){
                                if (mLatLongListForPolyline.size > 0) {
                                    runOnUiThread {
                                        try {
                                            if (pathToDropLocationPolyline != null) {
                                                pathToDropLocationPolyline!!.remove()
                                            }
                                            pathToDropLocationPolylineOptions =
                                                PolylineOptions()

                                            if (currentStatus == 2 || currentStatus == 20) {
                                                pathToDropLocationPolylineOptions!!.color(
                                                    ContextCompat.getColor(
                                                        mContext,
                                                        R.color.dark_blue
                                                    )
                                                )
                                                    .geodesic(false).zIndex(5f)
                                            } else {
                                                pathToDropLocationPolylineOptions!!.color(
                                                    ContextCompat.getColor(
                                                        mContext,
                                                        R.color.blue_new
                                                    )
                                                )
                                                    .geodesic(false).zIndex(5f)
                                            }

                                            pathToDropLocationPolylineOptions!!.width(10f)


                                            for (z in mLatLongListForPolyline.indices) {
                                                pathToDropLocationPolylineOptions!!.add(
                                                    mLatLongListForPolyline[z]
                                                )
                                            }

                                            if (pathToDropLocationPolyline != null) {
                                                pathToDropLocationPolyline!!.remove()
                                            }

                                            pathToDropLocationPolyline = mMap!!.addPolyline(
                                                pathToDropLocationPolylineOptions!!
                                            )


                                            if (isZoomPerform) {
                                                val builder = LatLngBounds.Builder()
                                                builder.include(mLatLongListForPolyline[0]!!)
                                                    .include(
                                                        mLatLongListForPolyline[mLatLongListForPolyline.size - 1]!!
                                                    )

                                                val _bottom = (screenHeight / 100.0f).toInt() * 8
                                                val _top = (screenHeight / 100.0f).toInt() * 25
                                                val padding =
                                                    (screenHeight / 100.0f).toInt() * 15

                                                //   mMap.setPadding(10, 0, 0, 400);
                                                logger.d("Google-Animater animateCamera")
                                                mMap!!.animateCamera(
                                                    CameraUpdateFactory.newLatLngBounds(
                                                        builder.build(),
                                                        padding
                                                    ), 1000, null
                                                )

                                                //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                                                //                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
                                                //                                                        int bottom = 650;
                                                //                                                        mMap.setPadding(150, 150, 150, bottom);
                                                //                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
                                            }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                            callPolylineAterFail(
                                                linePosition,
                                                modify,
                                                type,
                                                driverLatLng,
                                                source,
                                                destination,
                                                isZoomPerform
                                            )
                                        }
                                    }
                                } else {
                                    callPolylineAterFail(
                                        linePosition,
                                        modify,
                                        type,
                                        driverLatLng,
                                        source,
                                        destination,
                                        isZoomPerform
                                    )
                                }

                                // }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callPolylineAterFail(
                                linePosition,
                                modify,
                                type,
                                driverLatLng,
                                source,
                                destination,
                                isZoomPerform
                            )
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        addTextToTextView("API Failure Polyline: " + t.message)
                        callPolylineAterFail(
                            linePosition,
                            modify,
                            type,
                            driverLatLng,
                            source,
                            destination,
                            isZoomPerform
                        )
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun callGoogleDirection1(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        if (getInstance().isOnline()) {
            try {
                // Markers are now managed by refreshMarkersAndPolyline() —
                // this method only handles polyline drawing.
                val prevLoc = Location("service Provider")
                prevLoc.latitude = destination.latitude
                prevLoc.longitude = destination.longitude
                logger.d("newDest: $prevLoc")
                val newLoc = Location("service Provider")
                newLoc.latitude = source.latitude
                newLoc.longitude = source.longitude
                logger.d("newSource: $newLoc")

// Rotation is handled by the smooth animation loop in observeUiState

                var polySourceLatitude = ""
                var polySourceLongitude = ""
                var polyDestinationLatitude = ""
                var polyDestinationLongitude = ""

                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = source.latitude.toString() + ""
                    polyDestinationLongitude = source.longitude.toString() + ""
                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                } else {
                    polySourceLatitude = source.latitude.toString() + ""
                    polySourceLongitude = source.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                }
                logger.d("polySourceLatlong: ${driverLatLng.latitude},${driverLatLng.longitude}-${polyDestinationLatitude},${polyDestinationLongitude}")
                logger.d("polyDestinationLatlong: $polyDestinationLatitude,$polyDestinationLongitude")

                val google_key = get(mContext, Preferences.KEY_GOOGLE_MAP_KEY)
                val urlTopass = makeURL(
                    google_key,
                    polySourceLatitude.toDouble(),
                    polySourceLongitude.toDouble(),
                    polyDestinationLatitude.toDouble(),
                    polyDestinationLongitude.toDouble()
                )

                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val resultCall = apiInterface.getGoogleDirection(urlTopass)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            if (response.code() == 400) {
                                val mObj = JSONObject(response.errorBody()!!.string())
                                if (mObj.getString("code") == "NoRoute") {
                                    Toast.makeText(
                                        mContext,
                                        response.errorBody()!!.string(),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                callPolylineAterFail(
                                    linePosition,
                                    modify,
                                    type,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            } else {
                                try {
                                    // Tranform the string into a json object
                                    val json = JSONObject(response.body().toString())
                                    val routeArray = json.getJSONArray("routes")
                                    if (routeArray.length() > 0) {
                                        val routes = routeArray.getJSONObject(0)
                                        val overviewPolylines = routes
                                            .getJSONObject("overview_polyline")
                                        val encodedString = overviewPolylines.getString("points")
                                        // List<LatLng> list = decodePoly(encodedString);
                                        val mLatLongListForPolyline: List<LatLng> =
                                            decodePoly(encodedString)
                                        if (mLatLongListForPolyline.size > 0) {
                                            runOnUiThread {
                                                try {
                                                    if (pathToDropLocationPolyline != null) {
                                                        pathToDropLocationPolyline!!.remove()
                                                    }
                                                    pathToDropLocationPolylineOptions =
                                                        PolylineOptions()

                                                    if (currentStatus == 2 || currentStatus == 20) {
                                                        pathToDropLocationPolylineOptions!!.color(
                                                            ContextCompat.getColor(
                                                                mContext,
                                                                R.color.dark_blue
                                                            )
                                                        )
                                                            .geodesic(true).zIndex(5f)
                                                    } else {
                                                        pathToDropLocationPolylineOptions!!.color(
                                                            ContextCompat.getColor(
                                                                mContext,
                                                                R.color.blue_new
                                                            )
                                                        )
                                                            .geodesic(true).zIndex(5f)
                                                    }

                                                    pathToDropLocationPolylineOptions!!.width(
                                                        10f
                                                    )


                                                    for (z in mLatLongListForPolyline.indices) {
                                                        pathToDropLocationPolylineOptions!!.add(
                                                            mLatLongListForPolyline[z]
                                                        )
                                                    }

                                                    if (pathToDropLocationPolyline != null) {
                                                        pathToDropLocationPolyline!!.remove()
                                                    }

                                                    pathToDropLocationPolyline =
                                                        mMap!!.addPolyline(
                                                            pathToDropLocationPolylineOptions!!
                                                        )


                                                    if (isZoomPerform) {
                                                        val builder = LatLngBounds.Builder()
                                                        builder.include(
                                                            mLatLongListForPolyline[0]!!
                                                        ).include(
                                                            mLatLongListForPolyline[mLatLongListForPolyline.size - 1]!!
                                                        )

                                                        val bottom =
                                                            (screenHeight / 100.0f).toInt() * 8
                                                        val top =
                                                            (screenHeight / 100.0f).toInt() * 25
                                                        val padding =
                                                            (screenHeight / 100.0f).toInt() * 15

                                                        //   mMap.setPadding(10, 0, 0, 400);
                                                        logger.d("Google-Animater animateCamera")
                                                        mMap!!.animateCamera(
                                                            CameraUpdateFactory.newLatLngBounds(
                                                                builder.build(),
                                                                padding
                                                            ), 1000, null
                                                        )

                                                        //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                                                        //                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
                                                                //                                                        int bottom = 650;
                                                        //                                                        mMap.setPadding(150, 150, 150, bottom);
                                                                //                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
                                                    }
                                                } catch (e: Exception) {
                                                    e.printStackTrace()
                                                    callPolylineAterFail(
                                                        linePosition,
                                                        modify,
                                                        type,
                                                        driverLatLng,
                                                        source,
                                                        destination,
                                                        isZoomPerform
                                                    )
                                                }
                                            }
                                        } else {
                                            callPolylineAterFail(
                                                linePosition,
                                                modify,
                                                type,
                                                driverLatLng,
                                                source,
                                                destination,
                                                isZoomPerform
                                            )
                                        }
                                    } else {
                                        callPolylineAterFail(
                                            linePosition,
                                            modify,
                                            type,
                                            driverLatLng,
                                            source,
                                            destination,
                                            isZoomPerform
                                        )
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    callPolylineAterFail(
                                        linePosition,
                                        modify,
                                        type,
                                        driverLatLng,
                                        source,
                                        destination,
                                        isZoomPerform
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        callPolylineAterFail(
                            linePosition,
                            modify,
                            type,
                            driverLatLng,
                            source,
                            destination,
                            isZoomPerform
                        )
                    }
                })
            } catch (e: Exception) {
                callPolylineAterFail(
                    linePosition,
                    modify,
                    type,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            }
        }
    }

    private fun callSelfDirection1(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        if (getInstance().isOnline()) {
            try {
                // Markers are now managed by refreshMarkersAndPolyline() —
                // this method only handles polyline drawing.
                val prevLoc = Location("service Provider")
                prevLoc.latitude = destination.latitude
                prevLoc.longitude = destination.longitude
                logger.d("newDest: $prevLoc")
                val newLoc = Location("service Provider")
                newLoc.latitude = source.latitude
                newLoc.longitude = source.longitude
                logger.d("newSource: $newLoc")

// Rotation is handled by the smooth animation loop in observeUiState

                var polySourceLatitude = ""
                var polySourceLongitude = ""
                var polyDestinationLatitude = ""
                var polyDestinationLongitude = ""

                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = source.latitude.toString() + ""
                    polyDestinationLongitude = source.longitude.toString() + ""
                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                } else {
                    polySourceLatitude = source.latitude.toString() + ""
                    polySourceLongitude = source.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                }
                logger.d("polySourceLatlong: ${driverLatLng.latitude},${driverLatLng.longitude}-${polyDestinationLatitude},${polyDestinationLongitude}")
                logger.d("polyDestinationLatlong: $polyDestinationLatitude,$polyDestinationLongitude")
                val selfServerUrl = modify[linePosition]!!.info!!.url

                val urlTopass = makeURLForSelf(
                    selfServerUrl!!,
                    polySourceLatitude.toDouble(),
                    polySourceLongitude.toDouble(),
                    polyDestinationLatitude.toDouble(),
                    polyDestinationLongitude.toDouble()
                )


                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.getGoogleDirection(urlTopass)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val gsons = Gson()
                            val successResponses = gsons.toJson(response.body())
                            logger.d("SelfServer Response: $successResponses")
                            if (response.code() == 400) {
                                callPolylineAterFail(
                                    linePosition,
                                    modify,
                                    type,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            } else if (response.code() == 200) {
                                try {
                                    val jsonObject = JSONObject(response.body().toString())
                                    if (jsonObject.has("features")) {
                                        val featuresArray = jsonObject.getJSONArray("features")
                                        if (featuresArray.length() > 0) {
                                            val mLatLongListForPolyline: List<LatLng> =
                                                extractLatLngFromSelfServer(
                                                    response.body().toString()
                                                )
                                            if (mLatLongListForPolyline.size > 0) {
                                                runOnUiThread {
                                                    try {
                                                        if (pathToDropLocationPolyline != null) {
                                                            pathToDropLocationPolyline!!.remove()
                                                        }
                                                        pathToDropLocationPolylineOptions =
                                                            PolylineOptions()

                                                        if (currentStatus == 2 || currentStatus == 20) {
                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.dark_blue
                                                                )
                                                            )
                                                                .geodesic(false).zIndex(5f)
                                                        } else {
                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.blue_new
                                                                )
                                                            )
                                                                .geodesic(false).zIndex(5f)
                                                        }

                                                        pathToDropLocationPolylineOptions!!.width(
                                                            10f
                                                        )


                                                        for (z in mLatLongListForPolyline.indices) {
                                                            pathToDropLocationPolylineOptions!!.add(
                                                                mLatLongListForPolyline[z]
                                                            )
                                                        }

                                                        if (pathToDropLocationPolyline != null) {
                                                            pathToDropLocationPolyline!!.remove()
                                                        }

                                                        pathToDropLocationPolyline =
                                                            mMap!!.addPolyline(
                                                                pathToDropLocationPolylineOptions!!
                                                            )


                                                        if (isZoomPerform) {
                                                            val builder = LatLngBounds.Builder()
                                                            builder.include(
                                                                mLatLongListForPolyline[0]!!
                                                            ).include(
                                                                mLatLongListForPolyline[mLatLongListForPolyline.size - 1]!!
                                                            )

                                                            val bottom =
                                                                (screenHeight / 100.0f).toInt() * 8
                                                            val top =
                                                                (screenHeight / 100.0f).toInt() * 25
                                                            val padding =
                                                                (screenHeight / 100.0f).toInt() * 15

                                                            //   mMap.setPadding(10, 0, 0, 400);
                                                            logger.d("Google-Animater animateCamera (poly)")
                                                            mMap!!.animateCamera(
                                                                CameraUpdateFactory.newLatLngBounds(
                                                                    builder.build(),
                                                                    padding
                                                                ),
                                                                1000,
                                                                null
                                                            )

                                                            //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                                                            //                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
                                                                        //                                                        int bottom = 650;
                                                            //                                                        mMap.setPadding(150, 150, 150, bottom);
                                                                        //                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
                                                        }
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                        callPolylineAterFail(
                                                            linePosition,
                                                            modify,
                                                            type,
                                                            driverLatLng,
                                                            source,
                                                            destination,
                                                            isZoomPerform
                                                        )
                                                    }
                                                }
                                            } else {
                                                callPolylineAterFail(
                                                    linePosition,
                                                    modify,
                                                    type,
                                                    driverLatLng,
                                                    source,
                                                    destination,
                                                    isZoomPerform
                                                )
                                            }
                                        } else {
                                            callPolylineAterFail(
                                                linePosition,
                                                modify,
                                                type,
                                                driverLatLng,
                                                source,
                                                destination,
                                                isZoomPerform
                                            )
                                        }
                                    } else {
                                        callPolylineAterFail(
                                            linePosition,
                                            modify,
                                            type,
                                            driverLatLng,
                                            source,
                                            destination,
                                            isZoomPerform
                                        )
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    callPolylineAterFail(
                                        linePosition,
                                        modify,
                                        type,
                                        driverLatLng,
                                        source,
                                        destination,
                                        isZoomPerform
                                    )
                                }
                            } else {
                                callPolylineAterFail(
                                    linePosition,
                                    modify,
                                    type,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callPolylineAterFail(
                                linePosition,
                                modify,
                                type,
                                driverLatLng,
                                source,
                                destination,
                                isZoomPerform
                            )
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        callPolylineAterFail(
                            linePosition,
                            modify,
                            type,
                            driverLatLng,
                            source,
                            destination,
                            isZoomPerform
                        )
                    }
                })
            } catch (e: Exception) {
                callPolylineAterFail(
                    linePosition,
                    modify,
                    type,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            }
        }
    }


    // ==========  animation ============
    private fun AnimatefilterPolylineData(
        type: String,
        pastLatLong: LatLng?,
        currentLatLong: LatLng?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        logger.d("AnimatefilterPolylineData type: $type")
        val gson = Gson()
        val mapSequenceData = get(mContext, Preferences.KEY_MAP_SEQUANCE)
        if (!mapSequenceData.equals("", ignoreCase = true)) {
            //  String jsonResponse = "[{\"priorityOrder\": 2,\"mapName\": \"OPENSTREET\",\"info\": {\"URL\": \"https://nominatim.openstreetmap.org/reverse?\",\"paramList\": [\"lat\",\"lon\"]}},{\"priorityOrder\": 1,\"mapName\": \"SELFSERVER\",\"info\": {\"URL\": \"http://maps.in-ride.com:8080/ors/v2/directions/driving-car?\",\"paramList\": [\"start\",\"end\"]}},{\"priorityOrder\": 3,\"mapName\": \"GOOGLE\",\"info\": {\"URL\": \"https://maps.googleapis.com/maps/api/geocode/json?\",\"paramList\": [\"latlng\",\"key\"]}}]";
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority?>?>() {}.type
            val mapPolylineList =
                gson.fromJson<ArrayList<MapPriority?>>(mapSequenceData, mapPriorityListType)
            val modify =
                gson.fromJson<ArrayList<MapPriority?>>(mapSequenceData, mapPriorityListType)
            for (i in mapPolylineList.indices) {
                val priorityOrder: Int = mapPolylineList[i]!!.priorityOrder!!
                modify[priorityOrder - 1] = mapPolylineList[i]
            }
            val linePosition = 0

            if (modify.size > 0) {
                val mapName = mapPolylineList[0]!!.mapName
                if (mapName.equals("GOOGLE", ignoreCase = true)) {
                    //aman line
                    callGoogleDirection(
                        linePosition,
                        modify,
                        "6",
                        pastLatLong,
                        currentLatLong,
                        driverLatLng,
                        source,
                        destination,
                        isZoomPerform
                    )
                } else if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                    callOpenStreetAnimatePolyline(
                        linePosition,
                        modify,
                        "6",
                        pastLatLong,
                        currentLatLong,
                        driverLatLng,
                        source,
                        destination,
                        isZoomPerform
                    )
                } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                    //Self_URL
                    callSelfDirection(
                        linePosition,
                        modify,
                        "6",
                        pastLatLong,
                        currentLatLong,
                        driverLatLng,
                        source,
                        destination,
                        isZoomPerform
                    )
                }
            }
        }
    }

    private fun callAnimatePolylineAterFail(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        pastLatLong: LatLng?,
        currentLatLong: LatLng?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            println("Position is greater than the list size.")
        } else {
            val mapName = modify[updatePosition]!!.mapName

            if (mapName.equals("GOOGLE", ignoreCase = true)) {
                //aman line
                callGoogleDirection(
                    updatePosition,
                    modify,
                    "6",
                    pastLatLong,
                    currentLatLong,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            } else if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                callOpenStreetAnimatePolyline(
                    updatePosition,
                    modify,
                    "6",
                    pastLatLong,
                    currentLatLong,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                //Self_URL
                callSelfDirection(
                    updatePosition,
                    modify,
                    "6",
                    pastLatLong,
                    currentLatLong,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            }
        }
    }

    private fun callOpenStreetAnimatePolyline(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        pastLatLong: LatLng?,
        currentLatLong: LatLng?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        logger.d("callSelfDirection1: lat=${driverLatLng.latitude}")
        if (getInstance().isOnline()) {
            try {
                // Markers are now managed by refreshMarkersAndPolyline() —
                // this method only handles polyline drawing + driver animation.
                var polySourceLatitude = ""
                var polySourceLongitude = ""
                var polyDestinationLatitude = ""
                var polyDestinationLongitude = ""

                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = source.latitude.toString() + ""
                    polyDestinationLongitude = source.longitude.toString() + ""
                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                } else {
                    polySourceLatitude = source.latitude.toString() + ""
                    polySourceLongitude = source.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                }
                logger.d("polySourceLatlong: ${driverLatLng.latitude},${driverLatLng.longitude}-${polyDestinationLatitude},${polyDestinationLongitude}")
                logger.d("polyDestinationLatlong: $polyDestinationLatitude,$polyDestinationLongitude")

                val apiInterface = ApiClient.openStreetPolylineClient
                    .create<ApiInterface>(ApiInterface::class.java)
                val _local = LocaleHelper.getLanguage(getInstance())

                val resultCall = apiInterface.createPolyLine(
                    polySourceLongitude,
                    polySourceLatitude,
                    polyDestinationLongitude, polyDestinationLatitude,
                    "false", "polyline", "true"
                )
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            if (response.code() == 400) {
                                val mObj = JSONObject(response.errorBody()!!.string())
                                if (mObj.getString("code") == "NoRoute") {
                                    Toast.makeText(
                                        mContext,
                                        mObj.getString("code"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        mContext,
                                        response.errorBody()!!.string(),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                callAnimatePolylineAterFail(
                                    linePosition,
                                    modify,
                                    "6",
                                    pastLatLong,
                                    currentLatLong,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            } else {
                                val mObj = JSONObject(response.body().toString())
                                val mArray = mObj.getJSONArray("routes")
                                val _routes = mArray.getJSONObject(0)

                                val mLatLongListForPolyline: List<LatLng> =
                                    getLatLngListFromOSM(response.body().toString())

                                //  if(currentStatus != EngagementStatus.ARRIVED.getOrdinal()){
                                if (mLatLongListForPolyline.size > 0) {
                                    runOnUiThread {
                                        try {
                                            if (pathToDropLocationPolyline != null) {
                                                pathToDropLocationPolyline!!.remove()
                                            }
                                            pathToDropLocationPolylineOptions =
                                                PolylineOptions()

                                            if (currentStatus == 2 || currentStatus == 20) {
                                                pathToDropLocationPolylineOptions!!.color(
                                                    ContextCompat.getColor(
                                                        mContext,
                                                        R.color.dark_blue
                                                    )
                                                )
                                                    .geodesic(false).zIndex(5f)
                                            } else {
                                                pathToDropLocationPolylineOptions!!.color(
                                                    ContextCompat.getColor(
                                                        mContext,
                                                        R.color.blue_new
                                                    )
                                                )
                                                    .geodesic(false).zIndex(5f)
                                            }

                                            pathToDropLocationPolylineOptions!!.width(10f)


                                            for (z in mLatLongListForPolyline.indices) {
                                                pathToDropLocationPolylineOptions!!.add(
                                                    mLatLongListForPolyline[z]
                                                )
                                            }

                                            if (pathToDropLocationPolyline != null) {
                                                pathToDropLocationPolyline!!.remove()
                                            }

                                            pathToDropLocationPolyline = mMap!!.addPolyline(
                                                pathToDropLocationPolylineOptions!!
                                            )


                                            if (isZoomPerform) {
                                                val builder = LatLngBounds.Builder()
                                                builder.include(mLatLongListForPolyline[0]!!)
                                                    .include(
                                                        mLatLongListForPolyline[mLatLongListForPolyline.size - 1]!!
                                                    )

                                                val _bottom = (screenHeight / 100.0f).toInt() * 8
                                                val _top = (screenHeight / 100.0f).toInt() * 25
                                                val padding =
                                                    (screenHeight / 100.0f).toInt() * 15

                                                //  mMap.setPadding(10, 0, 0, 400);
                                                logger.d("Google-Animater animateCamera")
                                                mMap!!.animateCamera(
                                                    CameraUpdateFactory.newLatLngBounds(
                                                        builder.build(),
                                                        padding
                                                    ), 800, null
                                                )

                                                //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                                                //                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
                                                //                                                        int bottom = 650;
                                                //                                                        mMap.setPadding(150, 150, 150, bottom);
                                                //                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
                                            }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                            callAnimatePolylineAterFail(
                                                linePosition,
                                                modify,
                                                "6",
                                                pastLatLong,
                                                currentLatLong,
                                                driverLatLng,
                                                source,
                                                destination,
                                                isZoomPerform
                                            )
                                        }
                                    }
                                } else {
                                    callAnimatePolylineAterFail(
                                        linePosition,
                                        modify,
                                        "6",
                                        pastLatLong,
                                        currentLatLong,
                                        driverLatLng,
                                        source,
                                        destination,
                                        isZoomPerform
                                    )
                                }

                                // }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callAnimatePolylineAterFail(
                                linePosition,
                                modify,
                                "6",
                                pastLatLong,
                                currentLatLong,
                                driverLatLng,
                                source,
                                destination,
                                isZoomPerform
                            )
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        addTextToTextView("API Failure Polyline: " + t.message)
                        callAnimatePolylineAterFail(
                            linePosition,
                            modify,
                            "6",
                            pastLatLong,
                            currentLatLong,
                            driverLatLng,
                            source,
                            destination,
                            isZoomPerform
                        )
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                callAnimatePolylineAterFail(
                    linePosition,
                    modify,
                    "6",
                    pastLatLong,
                    currentLatLong,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            }
        }
    }

    private fun callGoogleDirection(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        pastLatLong: LatLng?,
        currentLatLong: LatLng?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        if (getInstance().isOnline()) {
            try {
                // Markers are now managed by refreshMarkersAndPolyline() —
                // this method only handles polyline drawing + driver animation.
                var polySourceLatitude = ""
                var polySourceLongitude = ""
                var polyDestinationLatitude = ""
                var polyDestinationLongitude = ""

                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = source.latitude.toString() + ""
                    polyDestinationLongitude = source.longitude.toString() + ""
                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                } else {
                    polySourceLatitude = source.latitude.toString() + ""
                    polySourceLongitude = source.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                }
                logger.d("polySourceLatlong: ${driverLatLng.latitude},${driverLatLng.longitude}-${polyDestinationLatitude},${polyDestinationLongitude}")
                logger.d("polyDestinationLatlong: $polyDestinationLatitude,$polyDestinationLongitude")

                val google_key = get(mContext, Preferences.KEY_GOOGLE_MAP_KEY)
                val urlTopass = makeURL(
                    google_key,
                    polySourceLatitude.toDouble(),
                    polySourceLongitude.toDouble(),
                    polyDestinationLatitude.toDouble(),
                    polyDestinationLongitude.toDouble()
                )

                val apiInterface =
                    ApiClient.googleClient.create<ApiInterface>(ApiInterface::class.java)

                val resultCall = apiInterface.getGoogleDirection(urlTopass)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            if (response.code() == 400) {
                                val mObj = JSONObject(response.errorBody()!!.string())
                                if (mObj.getString("code") == "NoRoute") {
                                    Toast.makeText(
                                        mContext,
                                        response.errorBody()!!.string(),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                //for polyline
                                callAnimatePolylineAterFail(
                                    linePosition,
                                    modify,
                                    "6",
                                    pastLatLong,
                                    currentLatLong,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            } else {
                                try {
                                    // Tranform the string into a json object
                                    val json = JSONObject(response.body().toString())
                                    val routeArray = json.getJSONArray("routes")
                                    if (routeArray.length() > 0) {
                                        val routes = routeArray.getJSONObject(0)
                                        val overviewPolylines = routes
                                            .getJSONObject("overview_polyline")
                                        val encodedString = overviewPolylines.getString("points")
                                        // List<LatLng> list = decodePoly(encodedString);
                                        val mLatLongListForPolyline: List<LatLng> =
                                            decodePoly(encodedString)
                                        if (mLatLongListForPolyline.size > 0) {
                                            runOnUiThread {
                                                try {
                                                    if (pathToDropLocationPolyline != null) {
                                                        pathToDropLocationPolyline!!.remove()
                                                    }
                                                    pathToDropLocationPolylineOptions =
                                                        PolylineOptions()

                                                    if (currentStatus == 2 || currentStatus == 20) {
                                                        pathToDropLocationPolylineOptions!!.color(
                                                            ContextCompat.getColor(
                                                                mContext,
                                                                R.color.dark_blue
                                                            )
                                                        )
                                                            .geodesic(true).zIndex(5f)
                                                    } else {
                                                        pathToDropLocationPolylineOptions!!.color(
                                                            ContextCompat.getColor(
                                                                mContext,
                                                                R.color.blue_new
                                                            )
                                                        )
                                                            .geodesic(true).zIndex(5f)
                                                    }

                                                    pathToDropLocationPolylineOptions!!.width(
                                                        10f
                                                    )


                                                    for (z in mLatLongListForPolyline.indices) {
                                                        pathToDropLocationPolylineOptions!!.add(
                                                            mLatLongListForPolyline[z]
                                                        )
                                                    }

                                                    if (pathToDropLocationPolyline != null) {
                                                        pathToDropLocationPolyline!!.remove()
                                                    }

                                                    pathToDropLocationPolyline =
                                                        mMap!!.addPolyline(
                                                            pathToDropLocationPolylineOptions!!
                                                        )


                                                    if (isZoomPerform) {
                                                        val builder = LatLngBounds.Builder()
                                                        builder.include(
                                                            mLatLongListForPolyline[0]!!
                                                        ).include(
                                                            mLatLongListForPolyline[mLatLongListForPolyline.size - 1]!!
                                                        )

                                                        val bottom =
                                                            (screenHeight / 100.0f).toInt() * 8
                                                        val top =
                                                            (screenHeight / 100.0f).toInt() * 25
                                                        val padding =
                                                            (screenHeight / 100.0f).toInt() * 15

                                                        //  mMap.setPadding(10, 0, 0, 400);
                                                        logger.d("Google-Animater animateCamera")
                                                        mMap!!.animateCamera(
                                                            CameraUpdateFactory.newLatLngBounds(
                                                                builder.build(),
                                                                padding
                                                            ), 800, null
                                                        )

                                                        //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                                                        //                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
                                                                //                                                        int bottom = 650;
                                                        //                                                        mMap.setPadding(150, 150, 150, bottom);
                                                                //                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
                                                    }
                                                } catch (e: Exception) {
                                                    e.printStackTrace()
                                                }
                                            }
                                        } else {
                                            //for polyline
                                            callAnimatePolylineAterFail(
                                                linePosition,
                                                modify,
                                                "6",
                                                pastLatLong,
                                                currentLatLong,
                                                driverLatLng,
                                                source,
                                                destination,
                                                isZoomPerform
                                            )
                                        }
                                    } else {
                                        callAnimatePolylineAterFail(
                                            linePosition,
                                            modify,
                                            "6",
                                            pastLatLong,
                                            currentLatLong,
                                            driverLatLng,
                                            source,
                                            destination,
                                            isZoomPerform
                                        )
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    //for polyline
                                    callAnimatePolylineAterFail(
                                        linePosition,
                                        modify,
                                        "6",
                                        pastLatLong,
                                        currentLatLong,
                                        driverLatLng,
                                        source,
                                        destination,
                                        isZoomPerform
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        //for polyline
                        callAnimatePolylineAterFail(
                            linePosition,
                            modify,
                            "6",
                            pastLatLong,
                            currentLatLong,
                            driverLatLng,
                            source,
                            destination,
                            isZoomPerform
                        )
                    }
                })
            } catch (e: Exception) {
                callAnimatePolylineAterFail(
                    linePosition,
                    modify,
                    "6",
                    pastLatLong,
                    currentLatLong,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            }
        }
    }

    private fun callSelfDirection(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        pastLatLong: LatLng?,
        currentLatLong: LatLng?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        if (getInstance().isOnline()) {
            try {
                // Markers are now managed by refreshMarkersAndPolyline() —
                // this method only handles polyline drawing + driver animation.
                var polySourceLatitude = ""
                var polySourceLongitude = ""
                var polyDestinationLatitude = ""
                var polyDestinationLongitude = ""

                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = source.latitude.toString() + ""
                    polyDestinationLongitude = source.longitude.toString() + ""
                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                } else {
                    polySourceLatitude = source.latitude.toString() + ""
                    polySourceLongitude = source.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                }
                logger.d("polySourceLatlong: ${driverLatLng.latitude},${driverLatLng.longitude}-${polyDestinationLatitude},${polyDestinationLongitude}")
                logger.d("polyDestinationLatlong: $polyDestinationLatitude,$polyDestinationLongitude")

                val selfServerUrl = modify[linePosition]!!.info!!.url
                val urlTopass = makeURLForSelf(
                    selfServerUrl!!,
                    polySourceLatitude.toDouble(),
                    polySourceLongitude.toDouble(),
                    polyDestinationLatitude.toDouble(),
                    polyDestinationLongitude.toDouble()
                )


                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.getGoogleDirection(urlTopass)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val gsons = Gson()
                            val successResponses = gsons.toJson(response.body())
                            logger.d("SelfServer Response: $successResponses")
                            if (response.code() == 400) {
                                //for polyline
                                callAnimatePolylineAterFail(
                                    linePosition,
                                    modify,
                                    "6",
                                    pastLatLong,
                                    currentLatLong,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            } else if (response.code() == 200) {
                                try {
                                    val jsonObject = JSONObject(response.body().toString())
                                    if (jsonObject.has("features")) {
                                        val featuresArray = jsonObject.getJSONArray("features")
                                        if (featuresArray.length() > 0) {
                                            val mLatLongListForPolyline: List<LatLng> =
                                                extractLatLngFromSelfServer(
                                                    response.body().toString()
                                                )
                                            if (mLatLongListForPolyline.size > 0) {
                                                runOnUiThread {
                                                    try {
                                                        if (pathToDropLocationPolyline != null) {
                                                            pathToDropLocationPolyline!!.remove()
                                                        }
                                                        pathToDropLocationPolylineOptions =
                                                            PolylineOptions()

                                                        if (currentStatus == 2 || currentStatus == 20) {
                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.dark_blue
                                                                )
                                                            )
                                                                .geodesic(false).zIndex(5f)
                                                        } else {
                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.blue_new
                                                                )
                                                            )
                                                                .geodesic(false).zIndex(5f)
                                                        }

                                                        pathToDropLocationPolylineOptions!!.width(
                                                            10f
                                                        )


                                                        for (z in mLatLongListForPolyline.indices) {
                                                            pathToDropLocationPolylineOptions!!.add(
                                                                mLatLongListForPolyline[z]
                                                            )
                                                        }

                                                        if (pathToDropLocationPolyline != null) {
                                                            pathToDropLocationPolyline!!.remove()
                                                        }

                                                        pathToDropLocationPolyline =
                                                            mMap!!.addPolyline(
                                                                pathToDropLocationPolylineOptions!!
                                                            )


                                                        if (isZoomPerform) {
                                                            val builder = LatLngBounds.Builder()
                                                            builder.include(
                                                                mLatLongListForPolyline[0]!!
                                                            ).include(
                                                                mLatLongListForPolyline[mLatLongListForPolyline.size - 1]!!
                                                            )

                                                            val bottom =
                                                                (screenHeight / 100.0f).toInt() * 8
                                                            val top =
                                                                (screenHeight / 100.0f).toInt() * 25
                                                            val padding =
                                                                (screenHeight / 100.0f).toInt() * 15

                                                            //  mMap.setPadding(10, 0, 0, 400);
                                                            logger.d("Google-Animater animateCamera")
                                                            mMap!!.animateCamera(
                                                                CameraUpdateFactory.newLatLngBounds(
                                                                    builder.build(),
                                                                    padding
                                                                ),
                                                                800,
                                                                null
                                                            )

                                                            //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                                                            //                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
                                                                        //                                                        int bottom = 650;
                                                            //                                                        mMap.setPadding(150, 150, 150, bottom);
                                                                        //                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
                                                        }
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                    }
                                                }
                                            } else {
                                                //for polyline
                                                callAnimatePolylineAterFail(
                                                    linePosition,
                                                    modify,
                                                    "6",
                                                    pastLatLong,
                                                    currentLatLong,
                                                    driverLatLng,
                                                    source,
                                                    destination,
                                                    isZoomPerform
                                                )
                                            }
                                        } else {
                                            //for polyline
                                            callAnimatePolylineAterFail(
                                                linePosition,
                                                modify,
                                                "6",
                                                pastLatLong,
                                                currentLatLong,
                                                driverLatLng,
                                                source,
                                                destination,
                                                isZoomPerform
                                            )
                                        }
                                    } else {
                                        //for polyline
                                        callAnimatePolylineAterFail(
                                            linePosition,
                                            modify,
                                            "6",
                                            pastLatLong,
                                            currentLatLong,
                                            driverLatLng,
                                            source,
                                            destination,
                                            isZoomPerform
                                        )
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    //for polyline
                                    callAnimatePolylineAterFail(
                                        linePosition,
                                        modify,
                                        "6",
                                        pastLatLong,
                                        currentLatLong,
                                        driverLatLng,
                                        source,
                                        destination,
                                        isZoomPerform
                                    )
                                }
                            } else {
                                //for polyline
                                callAnimatePolylineAterFail(
                                    linePosition,
                                    modify,
                                    "6",
                                    pastLatLong,
                                    currentLatLong,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            //for polyline
                            callAnimatePolylineAterFail(
                                linePosition,
                                modify,
                                "6",
                                pastLatLong,
                                currentLatLong,
                                driverLatLng,
                                source,
                                destination,
                                isZoomPerform
                            )
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        callAnimatePolylineAterFail(
                            linePosition,
                            modify,
                            "6",
                            pastLatLong,
                            currentLatLong,
                            driverLatLng,
                            source,
                            destination,
                            isZoomPerform
                        )
                    }
                })
            } catch (e: Exception) {
                callAnimatePolylineAterFail(
                    linePosition,
                    modify,
                    "6",
                    pastLatLong,
                    currentLatLong,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            }
        }
    }

    // ======== Multi Color Polyline
    private fun filterMultiColorPolylineData(
        type: String?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        val gson = Gson()
        val mapSequenceData = get(mContext, Preferences.KEY_MAP_SEQUANCE)
        if (!mapSequenceData.equals("", ignoreCase = true)) {
            //  String jsonResponse = "[{\"priorityOrder\": 2,\"mapName\": \"OPENSTREET\",\"info\": {\"URL\": \"https://nominatim.openstreetmap.org/reverse?\",\"paramList\": [\"lat\",\"lon\"]}},{\"priorityOrder\": 1,\"mapName\": \"SELFSERVER\",\"info\": {\"URL\": \"http://maps.in-ride.com:8080/ors/v2/directions/driving-car?\",\"paramList\": [\"start\",\"end\"]}},{\"priorityOrder\": 3,\"mapName\": \"GOOGLE\",\"info\": {\"URL\": \"https://maps.googleapis.com/maps/api/geocode/json?\",\"paramList\": [\"latlng\",\"key\"]}}]";
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority?>?>() {}.type
            val mapPolylineList =
                gson.fromJson<ArrayList<MapPriority?>>(mapSequenceData, mapPriorityListType)
            val modify =
                gson.fromJson<ArrayList<MapPriority?>>(mapSequenceData, mapPriorityListType)
            for (i in mapPolylineList.indices) {
                val priorityOrder: Int = mapPolylineList[i]!!.priorityOrder!!
                modify[priorityOrder - 1] = mapPolylineList[i]
            }
            val linePosition = 0

            if (modify.size > 0) {
                val _mapName = mapPolylineList[0]!!.mapName
                callApiOpenStreetMultiColorPolyline(
                    linePosition,
                    modify,
                    type,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )


                /*if(mapName.equalsIgnoreCase("GOOGLE")){
                    //aman line
                    callGoogleDirectionMultiColor(linePosition,modify, type,driverLatLng, source,destination,isZoomPerform);
                } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
                    callApiOpenStreetMultiColorPolyline(linePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
                }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
                    //Self_URL
                    callSelfDirectionMultiColor(linePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
                }*/
            }
        }
    }


    private fun callApiOpenStreetMultiColorPolyline(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        logger.d("callSelfDirection-last: isZoomPerform=$isZoomPerform")
        if (getInstance().isOnline()) {
            try {
                // Markers are now managed by refreshMarkersAndPolyline() —
                // this method only handles polyline drawing.
                val prevLoc = Location("service Provider")
                prevLoc.latitude = destination.latitude
                prevLoc.longitude = destination.longitude
                logger.d("newDest: $prevLoc")
                val newLoc = Location("service Provider")
                newLoc.latitude = source.latitude
                newLoc.longitude = source.longitude
                logger.d("newSource: $newLoc")

// Rotation is handled by the smooth animation loop in observeUiState

                var polySourceLatitude = ""
                var polySourceLongitude = ""
                var polyDestinationLatitude = ""
                var polyDestinationLongitude = ""

                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = source.latitude.toString() + ""
                    polyDestinationLongitude = source.longitude.toString() + ""
                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                    polySourceLatitude = source.latitude.toString() + ""
                    polySourceLongitude = source.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                } else {
                    polySourceLatitude = source.latitude.toString() + ""
                    polySourceLongitude = source.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                }
                logger.d("polySourceLatlong: ${driverLatLng.latitude},${driverLatLng.longitude}-${polyDestinationLatitude},${polyDestinationLongitude}")
                logger.d("polyDestinationLatlong: $polyDestinationLatitude,$polyDestinationLongitude")


                logger.d("polySourceLatlong: ${driverLatLng.latitude},${driverLatLng.longitude}-${polyDestinationLatitude},${polyDestinationLongitude}")
                logger.d("polyDestinationLatlong: $polyDestinationLatitude,$polyDestinationLongitude")


                logger.d("MULTICOLOR===1: $polySourceLatitude,$polySourceLongitude")
                logger.d("MULTICOLOR===1: $polyDestinationLongitude,$polyDestinationLatitude")


                val apiInterface = ApiClient.openStreetPolylineClient
                    .create<ApiInterface>(ApiInterface::class.java)

                val resultCall = apiInterface.createPolyLine(
                    polySourceLongitude,
                    polySourceLatitude,
                    polyDestinationLongitude, polyDestinationLatitude,
                    "false", "polyline", "true"
                )

                /*Call<JsonObject> resultCall = apiInterface.createPolyLine("75.8577",
                        "22.7196",
                        "76.0534","22.9676",
                        "false", "polyline", "true" );*/
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            if (response.code() == 400) {
                                val mObj = JSONObject(response.errorBody()!!.string())
                                if (mObj.getString("code") == "NoRoute") {
                                    Toast.makeText(
                                        mContext,
                                        mObj.getString("code"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        mContext,
                                        response.errorBody()!!.string(),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                callPolylineAterFail(
                                    linePosition,
                                    modify,
                                    type,
                                    driverLatLng,
                                    source,
                                    destination,
                                    isZoomPerform
                                )
                            } else {
                                val mObj = JSONObject(response.body().toString())
                                val mArray = mObj.getJSONArray("routes")
                                val _routes = mArray.getJSONObject(0)
                                val mLatLongListForPolyline: List<LatLng> =
                                    getLatLngListFromOSM(response.body().toString())
                                if (mLatLongListForPolyline.size > 0) {
                                    runOnUiThread {
                                        try {
                                            if (pathToDropLocationPolyline != null) {
                                                pathToDropLocationPolyline!!.remove()
                                            }
                                            val pathToDropLocationPolylineOptions =
                                                PolylineOptions()
                                            pathToDropLocationPolylineOptions.color(
                                                ContextCompat.getColor(
                                                    mContext,
                                                    R.color.dark_blue
                                                )
                                            )
                                            pathToDropLocationPolylineOptions.width(10f)


                                            for (z in mLatLongListForPolyline.indices) {
                                                pathToDropLocationPolylineOptions.add(
                                                    mLatLongListForPolyline[z]
                                                )
                                            }

                                            mMap!!.addPolyline(pathToDropLocationPolylineOptions)

                                            logger.d("MULTICOLOR===2: ${destination.latitude},${destination.longitude}")
                                            logger.d("MULTICOLOR===2: $sourceLongitude,$sourceLatitude")


                                            val resultCall2 = apiInterface.createPolyLine(
                                                destination.longitude.toString() + "",
                                                destination.latitude.toString() + "",
                                                sourceLongitude.toString() + "",
                                                sourceLatitude.toString() + "",
                                                "false",
                                                "polyline",
                                                "true"
                                            )

                                            /*Call<JsonObject> resultCall2 = apiInterface.createPolyLine( "76.0534",
                                                                                        "22.9676",
                                                                                        "75.7885","23.1765",
                                                                                        "false", "polyline", "true" );*/
                                            resultCall2.enqueue(object : Callback<JsonObject?> {
                                                override fun onResponse(
                                                    call: Call<JsonObject?>,
                                                    response: Response<JsonObject?>
                                                ) {
                                                    try {
                                                        val _mObj = JSONObject(
                                                            response.body().toString()
                                                        )
                                                        val _mArray = _mObj.getJSONArray("routes")
                                                        val mLatLongListForPolyline2: List<LatLng> =
                                                            getLatLngListFromOSM(
                                                                response.body().toString()
                                                            )
                                                        if (mLatLongListForPolyline2.size > 0) {
                                                            runOnUiThread {
                                                                try {
                                                                    val pathToDropLocationPolylineOptions2 =
                                                                        PolylineOptions()
                                                                    pathToDropLocationPolylineOptions2.color(
                                                                        ContextCompat.getColor(
                                                                            mContext,
                                                                            R.color.blue_bg
                                                                        )
                                                                    )
                                                                    pathToDropLocationPolylineOptions2.width(
                                                                        10f
                                                                    )
                                                                    for (l in mLatLongListForPolyline2.indices) {
                                                                        pathToDropLocationPolylineOptions2.add(
                                                                            mLatLongListForPolyline2[l]
                                                                        )
                                                                    }
                                                                    mMap!!.addPolyline(
                                                                        pathToDropLocationPolylineOptions2
                                                                    )
                                                                } catch (e: Exception) {
                                                                    e.printStackTrace()
                                                                }
                                                            }
                                                        }
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                    }
                                                }

                                                override fun onFailure(
                                                    call: Call<JsonObject?>,
                                                    t: Throwable
                                                ) {
                                                    addTextToTextView("API Failure Polyline: " + t.message)
                                                    callPolylineAterFail(
                                                        linePosition,
                                                        modify,
                                                        type,
                                                        driverLatLng,
                                                        source,
                                                        destination,
                                                        isZoomPerform
                                                    )
                                                }
                                            })



                                            if (isZoomPerform) {
                                                val builder = LatLngBounds.Builder()
                                                builder.include(mLatLongListForPolyline[0]!!)
                                                    .include(
                                                        mLatLongListForPolyline[mLatLongListForPolyline.size - 1]!!
                                                    )

                                                val padding =
                                                    (screenHeight / 100.0f).toInt() * 15
                                                logger.d("Google-Animater animateCamera")
                                                mMap!!.animateCamera(
                                                    CameraUpdateFactory.newLatLngBounds(
                                                        builder.build(),
                                                        padding
                                                    ), 1000, null
                                                )
                                            }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                            callPolylineAterFail(
                                                linePosition,
                                                modify,
                                                type,
                                                driverLatLng,
                                                source,
                                                destination,
                                                isZoomPerform
                                            )
                                        }
                                    }
                                } else {
                                    callPolylineAterFail(
                                        linePosition,
                                        modify,
                                        type,
                                        driverLatLng,
                                        source,
                                        destination,
                                        isZoomPerform
                                    )
                                }

                                // }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callPolylineAterFail(
                                linePosition,
                                modify,
                                type,
                                driverLatLng,
                                source,
                                destination,
                                isZoomPerform
                            )
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        addTextToTextView("API Failure Polyline: " + t.message)
                        callPolylineAterFail(
                            linePosition,
                            modify,
                            type,
                            driverLatLng,
                            source,
                            destination,
                            isZoomPerform
                        )
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    var driverTimerTaskETA: TimerTask? = null
        fun startTimerForLookingDriver() {
            logger.d("startTimerForLookingDriver called")
            // Cancel any existing timer before creating a new one.
            // Without this guard, rapid calls accumulate multiple 1s-interval Timer
            // threads that all run concurrently — draining CPU and battery.
            cancelDriverTimer()
            progressLine?.max = 40
            timerDriver = Timer()
            driverTimerTaskETA = object : TimerTask() {
                override fun run() {
                    val finalProgress = sessionTimer - 1
                    sessionTimer = finalProgress
                    progressLine?.progress = sessionTimer
                    logger.v("Progress: $finalProgress")
                    if (finalProgress < 0) {
                        callCancelRequest("TIMER_END")
                        cancelDriverTimer()
                        runOnUiThread { if (!isFinishing) dialogLookingDriverTimeout() }
                    }
                }
            }

            timerDriver!!.scheduleAtFixedRate(driverTimerTaskETA, 1000, 1000)
        }

        fun cancelDriverTimer() {
            if (timerDriver != null) {
                timerDriver!!.cancel()
                timerDriver!!.purge()
                timerDriver = null
            }
            if (driverTimerTaskETA != null) {
                driverTimerTaskETA!!.cancel()
                driverTimerTaskETA = null
            }
        }

        private fun dialogLookingDriverTimeout() {
            showTimeoutDialog(this) {
                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(mContext, HomeActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                }, 2500)
            }
        }

        fun callCancelRequest(mType: String) {
            if (getInstance().isOnline()) {
                try {
                    // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
                    val params = HashMap<String, String>()
                    val lat = get(this, Preferences.KEY_LATITUDE)
                    val longt = get(this, Preferences.KEY_LONGITUDE)
                    params["access_token"] = get(mContext, Preferences.ACCESS_TOKEN)
                    params["os_version"] = getInstance().osVersion()
                    params["latitude"] = "" + lat
                    params["longitude"] = "" + longt
                    params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                    params["login_type"] = "0"
                    params["session_id"] = sessionid + ""
                    params["cancellation_reasons"] = "changed the plan"

                    HomeUtil().putDefaultParams(params)
                    logger.d("OTPparams: ${JSONObject(params as Map<*, *>)}")
                    val apiInterface =
                        ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                    val resultCall = apiInterface.cancleRequestBid(params)
                    resultCall.enqueue(object : Callback<JsonObject?> {
                        override fun onResponse(
                            call: Call<JsonObject?>,
                            response: Response<JsonObject?>
                        ) {
                            save(mContext, Preferences.LAST_SESSION_DATA, "")
                            var jObj: JSONObject? = null
                            try {
                                if (response != null && response.body() != null) {
                                    jObj = JSONObject(response.body().toString())
                                    val flag = jObj.getInt("flag")

                                    if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                        flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                    ) {
                                        logoutUser(mContext, this@ArrvingDriverActivity)
                                    } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                        if (!isDialodShow()) {
                                            somethingWentWrongDialog()
                                        }
                                    } else {
                                        if (mType == "BUTTON_CLICK") {
                                            val intent =
                                                Intent(mContext, HomeActivity::class.java)
                                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            startActivity(intent)
                                            finish()
                                        }
                                    }
                                }
                            } catch (e: JSONException) {
                                //throw new RuntimeException(e);
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                            t.printStackTrace()
                            if (!isDialodShow()) {
                                somethingWentWrongDialog()
                            }
                        }
                    })
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }


        private fun callApiLoginAccessToken(mContext: Context, type: String) {
            if (getInstance().isOnline()) {
                try {
                    hideKeyboard(this)
                    // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
                    val params = HashMap<String, String>()
                    val lat = get(this, Preferences.KEY_LATITUDE)
                    val longt = get(this, Preferences.KEY_LONGITUDE)
                    params["access_token"] = get(mContext, Preferences.ACCESS_TOKEN)
                    params["device_name"] = getInstance().deviceName()
                    params["os_version"] = getInstance().osVersion()
                    params["country"] = getInstance().country()
                    params["latitude"] = "" + lat
                    params["longitude"] = "" + longt
                    // params.put("client_id", Config.getAutosClientId());
                    params["login_type"] = "0"
                    params["device_token"] = get(mContext, Preferences.KEY_DEVICE_TOKEN)

                    //   params.put("reg_wallet_type", String.valueOf(linkedWallet));
                    HomeUtil().putDefaultParams(params)
                    logger.d("OTPparams: ${JSONObject(params as Map<*, *>)}")
                    val apiInterface =
                        ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                    val resultCall = apiInterface.loginUsingAccessTokenCallback(params)
                    resultCall.enqueue(object : Callback<VerifyOTPResponse?> {
                        override fun onResponse(
                            call: Call<VerifyOTPResponse?>,
                            response: Response<VerifyOTPResponse?>
                        ) {
                            if (response.code() == 401 || response.code() == 101) {
                                logoutUser()
                            } else if (response.code() == 500 || response.code() == 502) {
                                somethingWentWrongDialog()
                            } else {
                                if (response.body()!!.flag != null) {
                                    if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body()!!.flag) {
                                        sessionid = "" // For managing driver eta timer
                                        bottomSheetBehavior?.isDraggable = true
                                        val gson = Gson()
                                        val successResponse = gson.toJson(response.body())
                                        logger.d("ResponseLogin: $successResponse")

                                        if (get(
                                                mContext,
                                                Preferences.ENCRYPTION_URLS
                                            ).orEmpty().contains("login_using_access_token")
                                        ) {
                                            val decryptedData =
                                                decrypt(response.body()!!.encryptedData)
                                            val mDataResponse =
                                                gson.fromJson<Datum?>(
                                                    decryptedData,
                                                    Datum::class.java
                                                )
                                            response.body()!!.data = mDataResponse
                                        }

                                        // Fallback decryption: server sent encrypted data but ENCRYPTION_URLS doesn't list it
                                        if (response.body()!!.data == null && !response.body()!!.encryptedData.isNullOrEmpty()) {
                                            try {
                                                val decryptedData =
                                                    decrypt(response.body()!!.encryptedData)
                                                if (!decryptedData.isNullOrEmpty()) {
                                                    response.body()!!.data = gson.fromJson(
                                                        decryptedData,
                                                        Datum::class.java
                                                    )
                                                    logger.d("callApiLoginAccessToken: fallback decryption succeeded")
                                                }
                                            } catch (e: Exception) {
                                                logger.e("callApiLoginAccessToken: fallback decryption failed", e)
                                            }
                                        }

                                        val data = response.body()?.data
                                        if (data == null) {
                                            logger.e("callApiLoginAccessToken: data is null after decryption")
                                            return
                                        }

                                        if (data.locale != null && data.locale != "") {
                                            Preferences.save(
                                                mContext,
                                                Preferences.KEY_LANGUAGE,
                                                data.locale!!
                                            )
                                        } else {
                                            var current_deviceLanguage = ""
                                            if (get(mContext, Preferences.KEY_LANGUAGE) == "") {
                                                current_deviceLanguage = LocaleHelper.getLanguage(
                                                    getInstance()
                                                ) ?: ""
                                            } else {
                                                current_deviceLanguage =
                                                    get(mContext, Preferences.KEY_LANGUAGE)
                                            }
                                            save(
                                                mContext,
                                                Preferences.KEY_LANGUAGE,
                                                current_deviceLanguage
                                            )
                                        }

                                        ChangeLang()

                                        if (data.mapPriority != null) {
                                            var mapPriorities: ArrayList<MapPriority?> =
                                                ArrayList<MapPriority?>()
                                            mapPriorities =
                                                (data.mapPriority as ArrayList<MapPriority?>?)!!
                                            val gsonMap = Gson()
                                            val mapPrioritiesJson = gsonMap.toJson(mapPriorities)
                                            logger.i("mapPrioritiesJson: $mapPrioritiesJson")
                                            save(
                                                mContext,
                                                Preferences.KEY_MAP_SEQUANCE,
                                                mapPrioritiesJson
                                            )
                                        } else {
                                            save(mContext, Preferences.KEY_MAP_SEQUANCE, "")
                                        }

                                        if (data.session_timer != null) {
                                            sessionTimer = data.session_timer!!
                                        }

                                        save(mContext, Preferences.LAST_RIDE_DATA, "")
                                        save(mContext, Preferences.LAST_SESSION_DATA, "")
                                        save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")

                                        if (data.userCurrentStatus != null &&
                                            data.userCurrentStatus!!.flag == 132
                                        ) {
                                            val lastEngagementInfo =
                                                data.userCurrentStatus!!.lastEngagementInfo!![0]
                                            val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                                            if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
                                                EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
                                                EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
                                                EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status ||
                                                EngagementStatus.ENDED.getOrdinal() == lastEngagementInfo.status
                                            ) {
                                                save(
                                                    mContext,
                                                    Preferences.LAST_ENGAGEMENT_DATA,
                                                    mLastEngagmentData
                                                )
                                                // Sync ViewModel so Compose UI (ride details, addresses, fare) updates correctly
                                                viewModel.handleLoginResponse(response.body()!!)
                                                changeScreenAsPerRideStatus()
                                            } else {
                                                save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                                Handler(Looper.getMainLooper()).postDelayed(Runnable {
                                                    if (data.forceUpdate != null) {
                                                        if (data.forceUpdate!!.cur_version != null) {
                                                            if (data.forceUpdate!!.cur_version == getInstance().appVersion()) {
                                                                RedirectToHome("1")
                                                            }
                                                        } else {
                                                            RedirectToHome("1")
                                                        }
                                                    } else {
                                                        RedirectToHome("1")
                                                    }
                                                }, 1000)
                                            }
                                        } else if (data.userCurrentStatus != null &&
                                            (data.userCurrentStatus!!.flag == 402 ||
                                                    data.userCurrentStatus!!.flag == 105)
                                        ) {
                                            val currentStatusData = data.userCurrentStatus!!
                                            // Sync waiting session state to ViewModel for Compose UI
                                            viewModel.handleLoginResponse(response.body()!!)

                                            if (currentStatusData.rebooked_after_cancel == 1) {
                                                startTimerForLookingDriver()
                                            } else {
                                                callCancelRequest("BUTTON_CLICK")
                                            }
                                        } else if (data.userCurrentStatus != null &&
                                            data.userCurrentStatus!!.flag == 134
                                        ) {
                                            logger.i("callApiLoginAccessToken: Ride Ended (Flag 134). Syncing with ViewModel.")
                                            // Sync with ViewModel so it emits NavigateToRating UI event
                                            viewModel.handleLoginResponse(response.body()!!)
                                            
                                            /* Manual navigation fallback - kept commented out to avoid double navigation 
                                            save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                            val lastRide = data.userCurrentStatus!!.lastRide
                                            save(mContext, Preferences.LAST_RIDE_DATA, gson.toJson(lastRide))
                                            cancelETATime()
                                            startActivity(Intent(mContext, RatingScreenActivity::class.java))
                                            finishAffinity() 
                                            */
                                        } else {
                                            save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                            Handler(Looper.getMainLooper()).postDelayed(Runnable {
                                                if (data.forceUpdate != null) {
                                                    if (data.forceUpdate!!.cur_version != null) {
                                                        if (data.forceUpdate!!.cur_version == getInstance().appVersion()) {
                                                            RedirectToHome("1")
                                                        }
                                                    } else {
                                                        RedirectToHome("1")
                                                    }
                                                } else {
                                                    if (type == "7") {
                                                        val `in` = Intent(
                                                            mContext,
                                                            HomeActivity::class.java
                                                        )
                                                        val hasLastEngagement = get(mContext, Preferences.LAST_ENGAGEMENT_DATA).isNotEmpty()
                                                        logger.w(
                                                            "RideCancelNav: restoreSource=LoginAccessToken(type=7), " +
                                                                "hasLastEngagement=$hasLastEngagement, target=Home(RideCancel), clearTask=true"
                                                        )
                                                        `in`.putExtra("RideCancel", "Yes")
                                                        `in`.putExtra("RideCancelSource", "ARRIVING_LOGIN_ACCESS")
                                                        `in`.addFlags(
                                                            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                                                Intent.FLAG_ACTIVITY_NEW_TASK
                                                        )
                                                        startActivity(`in`)
                                                        finish()
                                                    } else {
                                                        RedirectToHome("1")
                                                    }
                                                }
                                            }, 1000)
                                        }
                                    } else if (response.body()!!.flag == 401) {
                                        logoutUser()
                                    } else {
                                        if (response.body()?.data?.forceUpdate != null) {
                                            if (response.body()?.data?.forceUpdate?.cur_version != null) {
                                                if (response.body()?.data?.forceUpdate?.cur_version == getInstance().appVersion()) {
                                                    RedirectToHome("2")
                                                }
                                            } else {
                                                RedirectToHome("2")
                                            }
                                        } else {
                                            RedirectToHome("2")
                                        }
                                    }
                                }
                            }
                        }

                        override fun onFailure(call: Call<VerifyOTPResponse?>, t: Throwable) {
                            t.printStackTrace()
                            /* Intent intent = new Intent(mContext, ChooseLoginActivity.class);
                        intent.putExtra("no_anim", "yes");
                        mContext.startActivity(intent);
                        finish();*/
                        }
                    })
                } catch (e: Exception) {
                    val intent = Intent(mContext, ChooseLoginActivity::class.java)
                    intent.putExtra("no_anim", "yes")
                    mContext.startActivity(intent)
                    finish()
                    e.printStackTrace()
                }
            }
        }

        private fun RedirectToHome(from: String) {
            clearCancelHandler()
            if (from.equals("1", ignoreCase = true)) {
                val intent = Intent(mContext, HomeActivity::class.java)
                startActivity(intent)
                finishAffinity()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            } else if (from.equals("2", ignoreCase = true)) {
                val intent = Intent(mContext, ChooseLoginActivity::class.java)
                intent.putExtra("no_anim", "yes")
                mContext.startActivity(intent)
                finish()
            }
        }


        fun notificationManager(context: Context, title: String?, message: String?) {
            try {
                val `when` = System.currentTimeMillis()

                val notificationManager =
                    getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT)

                val notificationIntent: Intent?
                if (get(context, Preferences.ACCESS_TOKEN) != "") {
                    notificationIntent = Intent(context, SplashScreenActivity::class.java)
                } else {
                    logger.i("GCMIntentService: notificationManager case 2")
                    notificationIntent = Intent(context, ChooseLoginActivity::class.java)
                }
                notificationIntent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                val intent = PendingIntent.getActivity(
                    context,
                    0,
                    notificationIntent,
                    PendingIntent.FLAG_IMMUTABLE
                )
                val builder =
                    NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT)
                builder.setAutoCancel(true)
                builder.setContentTitle(title)
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
                builder.setContentText(message)
                builder.setTicker(message)
                builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT)
                builder.setWhen(`when`)
                builder.setLargeIcon(
                    BitmapFactory.decodeResource(
                        getResources(),
                        R.mipmap.ic_launcher
                    )
                )
                builder.setSmallIcon(R.mipmap.new_notification_ic)
                builder.setContentIntent(intent)
                if (Build.VERSION.SDK_INT >= 16) {
                    builder.setPriority(Notification.COLOR_DEFAULT)
                }
                logger.i("GCMIntentService: notificationManager case 3")
                val notification = builder.build()

                //hideSmallIcon(notification);
                if (MyApplication.appMinimized) {
                    notificationManager.notify(2090, notification)
                } else {
                    if (MyApplication.appActivity == "com.inride.client.activity.ArrvingDriverActivity") {
                    } else {
                        logger.v("notificationManager: app not in foreground activity")
                        notificationManager.notify(1, notification)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        override fun onLocationChanged(location: Location) {
            handleLiveUserLocation(location, "base_location_listener")
        }

        override fun onProviderDisabled() {
        }

        override fun onProviderEnabled() {
        }

        @Deprecated("Deprecated in API 29")
        override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {
        }

        override fun onGpsStatusChanged(event: Int) {
        }

        private fun startLiveLocationUpdates() {
            if (isLiveLocationUpdatesActive) return
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
            ) {
                logger.w("startLiveLocationUpdates: location permission not granted")
                return
            }
            try {
                fusedLocationClient?.requestLocationUpdates(
                    liveLocationRequest,
                    liveLocationCallback,
                    Looper.getMainLooper()
                )
                isLiveLocationUpdatesActive = true
                logger.d("startLiveLocationUpdates: started")
            } catch (e: Exception) {
                logger.e("startLiveLocationUpdates: failed", e)
            }
        }

        private fun stopLiveLocationUpdates() {
            if (!isLiveLocationUpdatesActive) return
            try {
                fusedLocationClient?.removeLocationUpdates(liveLocationCallback)
            } catch (e: Exception) {
                logger.e("stopLiveLocationUpdates: failed", e)
            } finally {
                isLiveLocationUpdatesActive = false
            }
        }

        private fun handleLiveUserLocation(location: Location?, source: String) {
            if (location == null) return
            currentLatitude = location.latitude
            currentLongitude = location.longitude
            save(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE, location.latitude.toString())
            save(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE, location.longitude.toString())
            logger.d(
                "LIVE_LOCATION_UPDATE: source=$source, lat=${location.latitude}, lng=${location.longitude}, engagement_id=$engagementID"
            )
            viewModel.onCurrentLocationUpdate(location.latitude, location.longitude, source)
        }

        companion object {
            private fun getFormattedDateTime(scheduleDateTime: String): String {
                val date = parseDateChange(scheduleDateTime)
                return addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
            }

            private fun getFormattedCurrentDateTime(scheduleDateTime: String): String {
                val date = CurrentDateChange(scheduleDateTime)
                return addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
            }

            var timerForUpdateETA: Timer? = null
            var timeTaskForUpdateEta: TimerTask? = null
            fun cancelETATime() {
                AppLogger.create<ArrvingDriverActivity>().d("cancelETATime called")
                try {
                    if (timeTaskForUpdateEta != null) {
                        timeTaskForUpdateEta!!.cancel()
                        timeTaskForUpdateEta = null
                    }

                    if (timerForUpdateETA != null) {
                        timerForUpdateETA!!.cancel()
                        timerForUpdateETA!!.purge()
                        timerForUpdateETA = null
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
}
