package com.inride.client.presentation.arriving

import android.Manifest
import android.app.ActivityManager
import android.app.Dialog
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.graphics.drawable.ColorDrawable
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
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.activity.viewModels
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.google.maps.android.PolyUtil
import com.inride.client.*
import com.inride.client.R
import com.inride.client.Models.*
import com.inride.client.Models.LoginOtp.LastEngagementInfo
import com.inride.client.Models.verifyOTP.*
import com.inride.client.Utils.DateOperations
import com.inride.client.Utils.EncryptionUtils
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.Utils
import com.inride.client.activity.*
import com.inride.client.common.*
import com.inride.client.database.LocationModel
import com.inride.client.fcm.*
import com.inride.client.home.movecar.AnimationCarUtils
import com.inride.client.location.IBaseLocationListener
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.home.helper.CancelRideHelper
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.retrofit.*
import com.inride.client.ChangeLocation.ChangeDropLocationActivity
import com.inride.client.socketcode.CustomerArrivedSocket
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.round

/**
 * ArrvingDriverActivity - Driver arriving screen for ride-hailing app
 * Extends BaseActivity (which extends AppCompatActivity and implements IBaseLocationListener)
 * Uses ViewModel for business logic, keeps UI state and map operations in Activity
 */
@AndroidEntryPoint
class ArrvingDriverActivity : BaseActivity(), OnMapReadyCallback, IBaseLocationListener {

    // ========== ViewModel ==========
    private val viewModel: ArrvingDriverViewModel by viewModels()

    // ========== Map References ==========
    internal var mMap: GoogleMap? = null
    private var mapFragment: SupportMapFragment? = null
    internal var driverLocationMarker: Marker? = null
    private var carImageIcon: Bitmap? = null

    // ========== Polyline ==========
    private var pathToDropLocationPolylineOptions: PolylineOptions? = null
    private var pathToDropLocationPolyline: Polyline? = null

    // ========== Car Animation Positions ==========
    private var moveCarInitialSource: LatLng? = null
    internal var moveCarCurrentSource: LatLng? = null
    private var moveCarDestination: LatLng? = null

    // ========== ETA Tracking ==========
    private var pastLatLong: LatLng? = null
    private var currentLatLong: LatLng? = null
    private var numberOfAttempts = 0

    // ========== Markers ==========
    private val markersCustomers = ArrayList<Marker>()

    // ========== Screen Metrics ==========
    internal var screenHeight = 0

    // ========== Timers and Handlers ==========
    private var timerDriver: Timer? = null
    private var driverTimerTaskETA: TimerTask? = null
    private var handlerCancelRefresh: Handler? = null
    private var runnableCancelRefresh: Runnable? = null
    private var handlerHourly: Handler? = null
    private var runnableHourly: Runnable? = null

    // ========== Local State ==========
    internal var currentStatus = 0
    private var isRoR = false
    private var fromUpdatefare = false
    private var islocationUpdate = false
    private var sessionid = ""
    private var sessionTimer = 40
    private var driverETA = 0
    private var timeToReach = "0"
    private var elapsedTime = 0L
    private var elapsedTimeHourly = 0L

    // ========== Engagement Data ==========
    private var lastEngagementInfo: LastEngagementInfo? = null
    private var engagementID = ""
    private var driverID = ""
    private var driverNumber = ""
    private var driverName = ""
    private var driverCarPlate = ""
    private var shareEncryptedId = ""
    private var userimage = ""

    // ========== Location ==========
    private var sourceLatitude = 0.0
    private var sourceLongitude = 0.0
    private var destinationLatitude = 0.0
    private var destinationLongitude = 0.0
    private var driverLatitude = 0.0
    private var driverLongitude = 0.0
    private var rorLatitude = 0.0
    private var rorLongitude = 0.0

    // ========== Bottom Sheets ==========
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<ConstraintLayout>
    private lateinit var bottomSheetBehaviorCallEmergency: BottomSheetBehavior<ConstraintLayout>
    private var bottomSheetDialog: BottomSheetDialog? = null
    private var dialogOffer: Dialog? = null

    // ========== Cancel Ride Helper ==========
    private lateinit var cancelRideHelper: CancelRideHelper

    // ========== View References (types match Java findViewById casts) ==========
    private lateinit var llNoRegionFound: RelativeLayout
    private lateinit var messagge: TextView
    private lateinit var vvCouponCode: View
    private lateinit var relativeLayoutInRideCoupon: RelativeLayout
    private lateinit var textViewInRidePromoName: TextView
    private lateinit var tvTest: TextView
    private lateinit var textViewInRideState: TextView
    private lateinit var textViewInRideDriverCarNumber: TextView
    private lateinit var textViewInRideDriverName: TextView
    private lateinit var textViewFinalDropLocationClick: TextView
    private lateinit var llDriverImage: LinearLayout
    private lateinit var buttonCallDriver: RelativeLayout          // Java: RelativeLayout
    private lateinit var llCancelRide: RelativeLayout               // Java: RelativeLayout
    private lateinit var backgroundTransparent: RelativeLayout      // Java: RelativeLayout
    private lateinit var backgroundTransparent_second: RelativeLayout // Java: RelativeLayout
    private lateinit var lblVehiclePlate: TextView
    private lateinit var lblVehicle_Model: TextView
    private lateinit var lblVehicleColor: TextView
    private lateinit var tvPickup2: TextView
    private lateinit var tvDropLoc: TextView
    private lateinit var textViewPayAmount: TextView
    private lateinit var tvRemainingMessage: TextView
    private lateinit var imageViewInRideDriver: CircleImageView
    private lateinit var btnCurrentPolyline: ImageView              // Java: ImageView
    private lateinit var vvBaseLine2: View
    private lateinit var slidingLayoutAssigning: ConstraintLayout
    private lateinit var slidingLayoutSafty: ConstraintLayout
    private lateinit var slidingLayoutEmegrency: ConstraintLayout
    private lateinit var cancel_button: ImageView
    private lateinit var cancel_button_emergency: ImageView
    private lateinit var llPaymentMethod: RelativeLayout            // Java: RelativeLayout
    private lateinit var tvCallSafety: TextView
    private lateinit var tvDisableSafety: TextView
    private lateinit var tvMesageSafety: TextView
    private lateinit var sos_pdLoadingDisable: ProgressBar
    private lateinit var txt_call_number: TextView
    private lateinit var llDropLocationFinal: RelativeLayout         // Java: RelativeLayout
    private lateinit var rrUpdateFare: RelativeLayout
    private lateinit var relDriverFinishAnother: RelativeLayout
    private lateinit var ll_Chat: LinearLayout
    private lateinit var buttonSafty: LinearLayout                  // Java: LinearLayout
    private lateinit var scView: ScrollView
    private lateinit var tvLogs: TextView
    private lateinit var lottiChat: LottieAnimationView
    private lateinit var buttonInrideAudio: LinearLayout            // Java: LinearLayout
    private lateinit var nestedscroll: NestedScrollView
    private lateinit var pdLoadingAnimation: LottieAnimationView    // Java: LottieAnimationView
    private lateinit var pdLoading: LottieAnimationView             // Java: LottieAnimationView
    private lateinit var pdLoadingSafety: ProgressBar
    private lateinit var rr_emergencyAssist: RelativeLayout
    private lateinit var rr_shareDetailsRide: RelativeLayout
    private lateinit var btnPhoneEmergency: RelativeLayout          // Java: RelativeLayout
    private lateinit var txt_rideAddress: TextView
    private lateinit var car_details_txt: TextView
    private lateinit var imgChat: ImageView
    private lateinit var rr_card_one: RelativeLayout
    private lateinit var rr_card_two_looking: LinearLayout          // Java: LinearLayout
    private lateinit var progressLine: ProgressBar
    private lateinit var tvCancelRide: TextView
    private lateinit var relCustomerWarningMessage: RelativeLayout
    private lateinit var tvCustomerWarning: TextView
    private lateinit var relPaidWaitingTime: RelativeLayout
    private lateinit var tvPaidWaitingTime: TextView
    private lateinit var vvPaidTimer: View
    private lateinit var tvLblFreeTime: TextView
    private lateinit var tvLblPaidTime: TextView
    private lateinit var relWaitingTime: RelativeLayout
    private lateinit var tvFreeWaitingTime: TextView
    private lateinit var vvFreeTimer: View
    private lateinit var cardCompanyInfo: CardView
    private lateinit var tvTaxiCompany: TextView
    private lateinit var tvLicenseNo: TextView
    private lateinit var tvCompanyRating: TextView
    private var timeDifference = 0
    private var differenceInDays = 0L
    private var totalSlidingHgt = 0
    private var llPaymentLayoutHgt = 0

    // ========== Companion Object ==========
    companion object {
        const val HOME_MARKER_ZINDEX = 2.0f
        private var timerForUpdateETA: Timer? = null
        private var timeTaskForUpdateEta: TimerTask? = null
    }

    // ========== Lifecycle: onCreate ==========
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_final)

        // Screen metrics
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        screenHeight = displayMetrics.heightPixels

        // Initialize CancelRideHelper
        cancelRideHelper = CancelRideHelper(this)

        // Initialize MapFragment
        mapFragment = supportFragmentManager.findFragmentById(R.id.googleMap) as? SupportMapFragment

        // Firebase token
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful && task.isComplete) {
                Log.e("DeviceToken===", "onComplete: new Token got: ${task.result}")
                Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, task.result)
            }
        }

        // Initialize views and listeners
        initViews()
        setupClickListeners()
        setupBottomSheet()

        // Observe ViewModel
        observeState()
        collectEvents()

        // Handle intent extras — update fare dialog from notification
        if (intent.getBooleanExtra("updateFare", false)) {
            try {
                val jObj = JSONObject(intent.getStringExtra("messageJson") ?: "")
                if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 304) {
                    openUpdateFareDialog(jObj.getString("message"), jObj.getInt("ride_id"), jObj.getString("fare"))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            try {
                val messageJson = intent.getStringExtra("messageJson")
                if (messageJson != null) {
                    val engData = Preferences.get(this, Preferences.LAST_ENGAGEMENT_DATA)
                    if (engData != null && engData.isNotEmpty()) {
                        val jObj = JSONObject(messageJson)
                        if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 600) {
                            val gson = GsonBuilder().create()
                            val lastEngForChat: LastEngagementInfo = gson.fromJson(engData, object : TypeToken<LastEngagementInfo>() {}.type)
                            lottiChat.visibility = View.VISIBLE
                            val chatIntent = Intent(this, ChatActivity::class.java).apply {
                                putExtra("engagementId", jObj.getString("rideId"))
                                putExtra("customerID", jObj.getString("receiverId"))
                                putExtra("DriverID", jObj.getString("senderId"))
                                putExtra("customerName", jObj.getString("sender_user_name"))
                                putExtra("vehicle_detail", "${lastEngForChat.vehicleName}.${lastEngForChat.driverCarNo}")
                                putExtra("userImage", lastEngForChat.userImage)
                            }
                            startActivity(chatIntent)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Call API if last session data exists
        val lastSessionData = Preferences.get(this, Preferences.LAST_SESSION_DATA)
        if (lastSessionData != null && lastSessionData.isNotEmpty()) {
            callApiLoginAccessToken(this, "")
        }

        // Bottom sheet initial state
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED

        // NestedScroll listener
        nestedscroll.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { v, _, scrollY, _, _ ->
            val child = v.getChildAt(0)
            if (child != null && child.bottom <= nestedscroll.height + scrollY) {
                pdLoadingAnimation.visibility = View.GONE
            }
        })
    }

    // ========== View Initialization ==========
    private fun initViews() {
        llNoRegionFound = findViewById(R.id.llNoRegionFound)
        messagge = findViewById(R.id.messagge)
        vvCouponCode = findViewById(R.id.vvCouponCode)
        relativeLayoutInRideCoupon = findViewById(R.id.relativeLayoutInRideCoupon)
        textViewInRidePromoName = findViewById(R.id.textViewInRidePromoName)
        tvTest = findViewById(R.id.tvTest)
        textViewInRideState = findViewById(R.id.textViewInRideState)
        textViewInRideDriverCarNumber = findViewById(R.id.textViewInRideDriverCarNumber)
        textViewInRideDriverName = findViewById(R.id.textViewInRideDriverName)
//textViewFinalDropLocationClick = findViewById(R.id.textViewFinalDropLocationClick)
        llDriverImage = findViewById(R.id.llDriverImage)
        buttonCallDriver = findViewById(R.id.buttonCallDriver)
        llCancelRide = findViewById(R.id.llCancelRide)
        backgroundTransparent = findViewById(R.id.backgroundTransparent)
        backgroundTransparent_second = findViewById(R.id.backgroundTransparent_second)
        lblVehiclePlate = findViewById(R.id.lblVehiclePlate)
        lblVehicle_Model = findViewById(R.id.lblVehicle_Model)
        lblVehicleColor = findViewById(R.id.lblVehicleColor)
        tvPickup2 = findViewById(R.id.tvPickup2)
        tvDropLoc = findViewById(R.id.tvDropLoc)
        textViewPayAmount = findViewById(R.id.tv_PayAmount)
        tvRemainingMessage = findViewById(R.id.tvRemainingMessage)
        imageViewInRideDriver = findViewById(R.id.imageViewInRideDriver)
        btnCurrentPolyline = findViewById(R.id.btnCurrentPolyline)
        vvBaseLine2 = findViewById(R.id.vvBaseLine2)
        slidingLayoutAssigning = findViewById(R.id.slidingLayoutAssigning)
        slidingLayoutSafty = findViewById(R.id.slidingLayoutSafty)
        slidingLayoutEmegrency = findViewById(R.id.slidingLayoutEmegrency)
        cancel_button = findViewById(R.id.cancel_button_safty)
        cancel_button_emergency = findViewById(R.id.cancel_button_emergency)
        llPaymentMethod = findViewById(R.id.llPaymentMethod)
        tvCallSafety = findViewById(R.id.tvCallSafety)
        tvDisableSafety = findViewById(R.id.tvDisableSafety)
        tvMesageSafety = findViewById(R.id.tvMesageSafety)
        sos_pdLoadingDisable = findViewById(R.id.sos_pdLoadingDisable)
        txt_call_number = findViewById(R.id.txt_call_number)
        llDropLocationFinal = findViewById(R.id.llDropLocationFinal)
        rrUpdateFare = findViewById(R.id.rrUpdateFare)
        relDriverFinishAnother = findViewById(R.id.relDriverFinishAnother)
        ll_Chat = findViewById(R.id.ll_Chat)
        buttonSafty = findViewById(R.id.buttonSafty)
        scView = findViewById(R.id.scView)
        tvLogs = findViewById(R.id.tvLogs)
        lottiChat = findViewById(R.id.lottiChat)
        buttonInrideAudio = findViewById(R.id.buttonInrideAudio)
        nestedscroll = findViewById(R.id.nestedscroll)
        pdLoadingAnimation = findViewById(R.id.pdLoadingAnimation)
        pdLoading = findViewById(R.id.pdLoading)
        pdLoadingSafety = findViewById(R.id.pdLoadingSafety)
        rr_emergencyAssist = findViewById(R.id.rr_emergencyAssist)
        rr_shareDetailsRide = findViewById(R.id.rr_shareDetailsRide)
        btnPhoneEmergency = findViewById(R.id.btnPhoneEmergency)
        txt_rideAddress = findViewById(R.id.txt_rideAddress)
        car_details_txt = findViewById(R.id.car_details_txt)
        imgChat = findViewById(R.id.imgChat)
        rr_card_one = findViewById(R.id.rr_card_one)
        rr_card_two_looking = findViewById(R.id.rr_card_two_looking)
        progressLine = findViewById(R.id.progressLine)
        tvCancelRide = findViewById(R.id.tvCancelRide)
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
        cardCompanyInfo = findViewById(R.id.cardCompanyInfo)
        tvTaxiCompany = findViewById(R.id.tvTaxiCompany)
        tvLicenseNo = findViewById(R.id.tvLicenseNo)
        tvCompanyRating = findViewById(R.id.tvCompanyRating)

        // Set typeface on tvDropLoc
        val typeface = ResourcesCompat.getFont(this, R.font.poppins_regular)
        tvDropLoc.typeface = typeface

        // Chat icon
        imgChat.setBackgroundResource(R.drawable.ic_chat_icon)

        // Emergency bottom sheet setup
        bottomSheetBehaviorCallEmergency = BottomSheetBehavior.from(slidingLayoutEmegrency)
        bottomSheetBehaviorCallEmergency.isDraggable = false
        bottomSheetBehaviorCallEmergency.isHideable = true
        bottomSheetBehaviorCallEmergency.state = BottomSheetBehavior.STATE_HIDDEN
    }

    // ========== Click Listeners ==========
    private fun setupClickListeners() {
        rrUpdateFare.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
            nestedscroll.scrollTo(0, 0)
            openUpdateFareDialog()
        }

        btnCurrentPolyline.setOnClickListener {
            if (driverLatitude != 0.0) {
                val currentLocation = LatLng(driverLatitude, driverLongitude)
                Handler(Looper.getMainLooper()).postDelayed({
                    mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 1000, null)
                }, 500)
            } else {
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
                val lng = Preferences.get(this, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
                val currentLocation = LatLng(lat, lng)
                Handler(Looper.getMainLooper()).postDelayed({
                    mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 1000, null)
                }, 500)
            }
        }

        buttonCallDriver.setOnClickListener {
            com.inride.client.common.Utils.openCallIntent(this, driverNumber)
        }

        btnPhoneEmergency.setOnClickListener {
            com.inride.client.common.Utils.openCallIntent(this, driverNumber)
        }

        llCancelRide.setOnClickListener {
            if (sessionid.isEmpty()) {
                val cancelTime = Preferences.get(this, Preferences.CANCELATION_TIME)
                if (!cancelTime.isNullOrEmpty() && cancelTime != "null" && cancelTime != "0") {
                    val timeDiff = getCurretDateAndTimeForRide(lastEngagementInfo?.ride_accept_time ?: "")
                    val time = cancelTime.toIntOrNull() ?: 0
                    if (differenceInDays <= 0) {
                        dialogCancelRide(timeDiff > time)
                    } else {
                        dialogCancelRide(false)
                    }
                } else {
                    dialogCancelRide(false)
                }
            } else {
                callCancelRequest("BUTTON_CLICK")
            }
        }

        llDropLocationFinal.setOnClickListener {
            islocationUpdate = false
            val i = Intent(this, ChangeDropLocationActivity::class.java).apply {
                putExtra("screen", "arrving")
                putExtra("engagement_id", engagementID)
            }
            startActivityForResult(i, 101)
        }

        buttonSafty.setOnClickListener {
            slidingLayoutAssigning.visibility = View.GONE
            slidingLayoutSafty.visibility = View.VISIBLE
        }

        cancel_button.setOnClickListener {
            EmergencyAlertDisableAPI()
            slidingLayoutAssigning.visibility = View.VISIBLE
            bottomSheetBehavior.isDraggable = true
            slidingLayoutSafty.visibility = View.GONE
            backgroundTransparent_second.visibility = View.GONE
        }

        rr_emergencyAssist.setOnClickListener {
            com.inride.client.common.Utils.openCallIntent(this, "911")
        }

        rr_shareDetailsRide.setOnClickListener {
            try {
                val url = Preferences.get(this, Preferences.SharingUrl) ?: ""
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "InRide")
                    putExtra(Intent.EXTRA_TEXT, "$url$shareEncryptedId")
                }
                startActivity(Intent.createChooser(shareIntent, "choose one"))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        tvCallSafety.setOnClickListener {
            EmergencyAlertAPI()
        }

        tvDisableSafety.setOnClickListener {
            EmergencyAlertDisableAPI()
        }

        cancel_button_emergency.setOnClickListener {
            val keyEmergency = Preferences.get(this, Preferences.KEY_EMERGENCY) ?: "0"
            if (keyEmergency == "0") {
                bottomSheetBehaviorCallEmergency.state = BottomSheetBehavior.STATE_HIDDEN
            } else {
                EmergencyAlertDisableAPI()
            }
        }

        slidingLayoutAssigning.setOnClickListener { /* consume touch */ }
        slidingLayoutSafty.setOnClickListener { /* consume touch */ }
        slidingLayoutEmegrency.setOnClickListener { /* consume touch */ }

        ll_Chat.setOnClickListener {
            lastEngagementInfo?.let { engagement ->
                val chatIntent = Intent(this, ChatActivity::class.java).apply {
                    putExtra("engagementId", engagementID)
                    putExtra("customerID", "${engagement.userId}")
                    putExtra("DriverID", "${engagement.driverId}")
                    putExtra("customerName", "${engagement.userName}")
                    putExtra("vehicle_detail", "${engagement.vehicleName}.${engagement.driverCarNo}")
                    putExtra("userImage", userimage)
                }
                startActivity(chatIntent)
            }
        }

        buttonInrideAudio.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 2)
            } else {
                lastEngagementInfo?.let { engagement ->
                    val i = Intent(this, CallActivity::class.java).apply {
                        putExtra("callerName", engagement.userName)
                        putExtra("callerImage", engagement.userImage)
                        putExtra("callerID", driverID)
                    }
                    startActivity(i)
                }
            }
        }
    }

    // ========== Bottom Sheet Setup ==========
    private fun setupBottomSheet() {
        bottomSheetBehavior = BottomSheetBehavior.from(slidingLayoutAssigning)

        if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_EXPANDED) {
            backgroundTransparent.alpha = 1f
        } else if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_COLLAPSED) {
            backgroundTransparent.animate().alpha(0f)
        }

        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {}

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                when {
                    slideOffset > 0.7 -> backgroundTransparent.alpha = 1f
                    slideOffset > 0.6 -> backgroundTransparent.alpha = 1f
                    slideOffset == 0.0f -> backgroundTransparent.animate().alpha(0f)
                }
            }
        })
    }

    // ========== ViewModel Observation ==========
    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateUiFromState(state)
                }
            }
        }
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    handleEvent(event)
                }
            }
        }
    }

    private fun updateUiFromState(state: ArrvingDriverUiState) {
        // Loading
        pdLoading.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        pdLoadingSafety.visibility = if (state.isSafetyLoading) View.VISIBLE else View.GONE

        // ETA display
        if (state.etaDisplayText.isNotEmpty()) {
            textViewInRideState.text = state.etaDisplayText
        }

        // Emergency state
        tvCallSafety.visibility = if (state.isEmergencyActive) View.GONE else View.VISIBLE
        tvDisableSafety.visibility = if (state.isEmergencyActive) View.VISIBLE else View.GONE

        // Waiting time timers
        relWaitingTime.visibility = if (state.showFreeWaitingTime) View.VISIBLE else View.GONE
        vvFreeTimer.visibility = if (state.showFreeWaitingTime) View.VISIBLE else View.GONE
        relPaidWaitingTime.visibility = if (state.showPaidWaitingTime) View.VISIBLE else View.GONE
        vvPaidTimer.visibility = if (state.showPaidWaitingTime) View.VISIBLE else View.GONE
        tvFreeWaitingTime.text = state.freeWaitingTimeText
        tvPaidWaitingTime.text = state.paidWaitingTimeText

        // Bottom sheet draggable
        bottomSheetBehavior.isDraggable = state.isBottomSheetDraggable

        // Cancel button text
        if (state.cancelButtonText.isNotEmpty()) {
            tvCancelRide.text = state.cancelButtonText
        }

        // Visibility states
        llCancelRide.visibility = if (state.showCancelRide) View.VISIBLE else View.GONE
        rrUpdateFare.visibility = if (state.showUpdateFare) View.VISIBLE else View.GONE
        btnCurrentPolyline.visibility = if (state.showCurrentPolylineBtn) View.VISIBLE else View.GONE
        relDriverFinishAnother.visibility = if (state.showDriverFinishAnother) View.VISIBLE else View.GONE
        lottiChat.visibility = if (state.showChatBadge) View.VISIBLE else View.GONE

        // Promotion
        relativeLayoutInRideCoupon.visibility = if (state.showPromotion) View.VISIBLE else View.GONE
        if (state.showPromotion) {
            textViewInRidePromoName.text = state.promotionText
            vvCouponCode.visibility = View.VISIBLE
        }

        // Customer warning
        relCustomerWarningMessage.visibility = if (state.showCustomerWarning) View.VISIBLE else View.GONE
        if (state.showCustomerWarning) {
            tvCustomerWarning.text = state.customerWarning
        }

        // Company info
        cardCompanyInfo.visibility = if (state.showCompanyInfo) View.VISIBLE else View.GONE
        if (state.showCompanyInfo) {
            tvTaxiCompany.text = state.taxiCompanyName
            tvLicenseNo.text = state.licenseNo
            tvCompanyRating.text = state.companyRating
        }

        // Rebook looking state
        rr_card_one.visibility = if (state.showRebookLooking) View.GONE else View.VISIBLE
        rr_card_two_looking.visibility = if (state.showRebookLooking) View.VISIBLE else View.GONE
    }

    private fun handleEvent(event: ArrvingDriverEvent) {
        when (event) {
            is ArrvingDriverEvent.ShowToast -> {
                Toast.makeText(this, event.message, Toast.LENGTH_SHORT).show()
            }
            is ArrvingDriverEvent.NavigateToHome -> {
                val intent = Intent(this, HomeActivityNew::class.java).apply {
                    if (event.rideCancel) putExtra("RideCancel", "Yes")
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
                finishAffinity()
            }
            is ArrvingDriverEvent.NavigateToRating -> {
                cancelETATime()
                startActivity(Intent(this, RatingScreenActivityNew::class.java))
                finishAffinity()
            }
            is ArrvingDriverEvent.NavigateToLogin -> {
                val intent = Intent(this, ChooseLoginActivityNew::class.java).apply {
                    putExtra("no_anim", "yes")
                }
                startActivity(intent)
                finish()
            }
            is ArrvingDriverEvent.SessionExpired -> {
                logoutUser()
            }
            is ArrvingDriverEvent.OpenChat -> {
                val intent = Intent(this, ChatActivity::class.java).apply {
                    putExtra("engagementId", event.engagementId)
                    putExtra("customerID", event.customerId)
                    putExtra("DriverID", event.driverId)
                    putExtra("customerName", event.customerName)
                    putExtra("vehicle_detail", event.vehicleDetail)
                    putExtra("userImage", event.userImage)
                }
                startActivity(intent)
            }
            is ArrvingDriverEvent.OpenUpdateFareDialog -> {
                openUpdateFareDialog(event.message, event.rideId, event.fare)
            }
            is ArrvingDriverEvent.UpdateFareAccepted -> {
                textViewPayAmount.text = "${event.currency}${event.fare}"
                tvRemainingMessage.text = event.paymentDescription
                dialogOffer?.dismiss()
            }
            is ArrvingDriverEvent.ShowSomethingWentWrong -> {
                if (!isDialodShow()) {
                    somethingWentWrongDialog()
                }
            }
            is ArrvingDriverEvent.StartLookingDriverTimer -> {
                rr_card_one.visibility = View.GONE
                rr_card_two_looking.visibility = View.VISIBLE
                bottomSheetBehavior.isDraggable = false
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                startTimerForLookingDriver()
            }
            is ArrvingDriverEvent.RefreshLoginData -> {
                callApiLoginAccessToken(this@ArrvingDriverActivity, "")
            }
            is ArrvingDriverEvent.ShowError -> {
                Toast.makeText(this, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ========== Screen Configuration ==========
    private fun changeScreenAsPerRideStatus() {
        val engData = Preferences.get(this, Preferences.LAST_ENGAGEMENT_DATA)
        if (engData.isNullOrEmpty()) return

        val gson = GsonBuilder().create()
        lastEngagementInfo = gson.fromJson(engData, object : TypeToken<LastEngagementInfo>() {}.type)
        val engagement = lastEngagementInfo ?: return

        // Company info
        if (engagement.driverFleet?.fleet_name != null) {
            cardCompanyInfo.visibility = View.VISIBLE
            val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: ""
            tvTaxiCompany.text = if (lang.equals("en", ignoreCase = true)) engagement.driverFleet.fleet_name else engagement.driverFleet.fleet_name_ar
            tvLicenseNo.text = engagement.driverFleet.commercial_reg_no ?: ""
            tvCompanyRating.text = engagement.driverFleet.company_rating ?: ""
        } else {
            cardCompanyInfo.visibility = View.GONE
        }

        // Customer warning
        if (!engagement.customer_ride_warning.isNullOrEmpty()) {
            relCustomerWarningMessage.visibility = View.VISIBLE
            tvCustomerWarning.text = engagement.customer_ride_warning
        } else {
            relCustomerWarningMessage.visibility = View.GONE
        }

        // Promotion
        if (!engagement.promotion.isNullOrEmpty()) {
            relativeLayoutInRideCoupon.visibility = View.VISIBLE
            vvCouponCode.visibility = View.VISIBLE
            textViewInRidePromoName.text = engagement.promotion
        } else {
            relativeLayoutInRideCoupon.visibility = View.GONE
            vvCouponCode.visibility = if (!engagement.customer_ride_warning.isNullOrEmpty()) View.VISIBLE else View.INVISIBLE
        }

        // Chat badge
        lottiChat.visibility = if (engagement.total_messages != null && engagement.total_messages != 0) View.VISIBLE else View.GONE

        currentStatus = engagement.status
        Log.e("onMessageReceivedStatus", "$currentStatus")

        // Bottom sheet state
        if (bottomSheetBehaviorCallEmergency.state == BottomSheetBehavior.STATE_EXPANDED) {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
            backgroundTransparent.alpha = 0f
            nestedscroll.scrollTo(0, 0)
        } else {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
            nestedscroll.scrollTo(0, 0)
            backgroundTransparent.alpha = 1f
        }

        // Cancel driver timer
        if (timerDriver != null) {
            timerDriver?.cancel()
            timerDriver?.purge()
            timerDriver = null
        }

        // Status-based visibility
        if (currentStatus == EngagementStatus.STARTED.ordinal) {
            if (engagement.slot_matched != null && engagement.slot_matched != 0) {
                rrUpdateFare.visibility = View.GONE
            } else {
                rrUpdateFare.visibility = View.VISIBLE
            }
            llCancelRide.visibility = View.GONE
            relDriverFinishAnother.visibility = View.GONE
            btnCurrentPolyline.visibility = View.VISIBLE
        } else {
            if (currentStatus == EngagementStatus.ACCEPTED.ordinal) {
                rr_card_one.visibility = View.VISIBLE
                rr_card_two_looking.visibility = View.GONE
                rrUpdateFare.visibility = if (engagement.slot_matched != null && engagement.slot_matched != 0) View.GONE else View.VISIBLE
                buttonInrideAudio.visibility = View.GONE
                buttonCallDriver.visibility = View.VISIBLE
                llDropLocationFinal.visibility = View.VISIBLE
            }
            btnCurrentPolyline.visibility = View.VISIBLE
            rrUpdateFare.visibility = View.GONE
            llCancelRide.visibility = View.VISIBLE
            relDriverFinishAnother.visibility = View.GONE
            if (currentStatus == EngagementStatus.RIDE_ON_RIDE.ordinal) {
                btnCurrentPolyline.visibility = View.GONE
                relDriverFinishAnother.visibility = View.VISIBLE
                isRoR = true
                engagement.ror_latitude?.let { rorLatitude = it }
                engagement.ror_longitude?.let { rorLongitude = it }
            }
        }

        // Driver/Engagement info
        engagement.driverId?.let { driverID = "$it" }
        engagement.engagementId?.let { engagementID = "$it" }
        shareEncryptedId = "${engagement.encrypted}"
        driverNumber = engagement.phoneNo ?: ""
        driverName = engagement.userName ?: ""

        engagement.eta?.let {
            driverETA = ceil(it.toDouble()).toInt()
            timeToReach = "$driverETA"
        }

        // ETA text
        when (currentStatus) {
            EngagementStatus.ACCEPTED.ordinal, EngagementStatus.RIDE_ON_RIDE.ordinal -> {
                textViewInRideState.text = "${getString(R.string.arriving_in_time)} $driverETA ${getString(R.string.min)}"
            }
            EngagementStatus.STARTED.ordinal -> {
                textViewInRideState.text = "${getString(R.string.reaching_in_time)} $driverETA ${getString(R.string.min)}"
            }
        }

        driverCarPlate = engagement.driverCarNo ?: ""
        textViewInRideDriverCarNumber.text = engagement.driverCarNo ?: ""
        textViewInRideDriverName.text = engagement.userName ?: ""

        // Driver image
        if (!engagement.userImage.isNullOrEmpty()) {
            userimage = engagement.userImage
            Picasso.get()
                .load(engagement.userImage)
                .error(R.drawable.ic_profile)
                .placeholder(R.drawable.ic_profile)
                .into(imageViewInRideDriver)
        }

        sourceLatitude = engagement.pickupLatitude ?: 0.0
        sourceLongitude = engagement.pickupLongitude ?: 0.0
        driverLatitude = engagement.currentLocationLatitude ?: 0.0
        driverLongitude = engagement.currentLocationLongitude ?: 0.0

        // Vehicle info
        if (!engagement.vehicle_brand.isNullOrEmpty() && engagement.vehicle_brand != "null") {
            lblVehiclePlate.text = engagement.vehicle_brand
        }
        if (!engagement.vehicle_model.isNullOrEmpty() && engagement.vehicle_model != "null") {
            lblVehicle_Model.text = ", ${engagement.vehicle_model}"
        }
        if (!engagement.vehicle_color.isNullOrEmpty() && engagement.vehicle_color != "null") {
            lblVehicleColor.text = engagement.vehicle_color
        }

        tvPickup2.text = engagement.pickupLocationAddress ?: ""

        if (!islocationUpdate) {
            tvDropLoc.text = engagement.dropLocationAddress ?: ""
            destinationLatitude = engagement.opDropLatitude ?: 0.0
            destinationLongitude = engagement.opDropLongitude ?: 0.0
        }

        if (!fromUpdatefare) {
            textViewPayAmount.text = "${engagement.currency}${engagement.final_settled_fare}"
            tvRemainingMessage.text = engagement.payment_description ?: ""
        }

        generateImageToBitmap(engagement.markerIcon ?: "")

        // Load map after delay
        Handler(Looper.getMainLooper()).postDelayed({
            mapFragment?.getMapAsync(this)
        }, 900)

        // Status-specific actions
        when {
            EngagementStatus.ACCEPTED.ordinal == engagement.status -> {
                llCancelRide.visibility = View.VISIBLE
                if (!Preferences.getBool(this, Preferences.KEY_IS_SOCKET)) {
                    startShowingETA()
                }
            }
            EngagementStatus.RIDE_ON_RIDE.ordinal == engagement.status -> {
                llCancelRide.visibility = View.VISIBLE
                if (!Preferences.getBool(this, Preferences.KEY_IS_SOCKET)) {
                    startShowingETA()
                }
            }
            EngagementStatus.ARRIVED.ordinal == engagement.status -> {
                if (!Preferences.getBool(this, Preferences.KEY_IS_SOCKET)) {
                    startShowingETA()
                }
                llCancelRide.visibility = View.VISIBLE
                textViewInRideState.text = resources.getString(R.string.arrived_at_pickup)

                Preferences.save(this, Preferences.RIDE_ARRIVED_TIME, engagement.arrived_at ?: "")
                val formattedDate = Utils.parseDateToyyyMMdd(engagement.arrived_at ?: "")
                val mTimeSec = engagement.fareDetails?.driverWaitTimeAfterArrival ?: 0

                try {
                    val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    val d = df.parse(formattedDate)
                    val cal = Calendar.getInstance().apply {
                        time = d!!
                        add(Calendar.MINUTE, mTimeSec)
                    }
                    val timeAfter5Min = df.format(cal.time)
                    Preferences.save(this, Preferences.RIDE_ARRIVED_5_MINTIME, timeAfter5Min)
                } catch (e: ParseException) {
                    e.printStackTrace()
                }

                relCustomerWarningMessage.visibility = View.GONE
                vvCouponCode.visibility = View.GONE
                checkCancelRequestTimer(engagement)
                initiateCancelTimer(engagement)
            }
            EngagementStatus.STARTED.ordinal == engagement.status -> {
                Preferences.save(this, Preferences.RIDE_START_TIME, engagement.rideStartTime ?: "")

                if (!engagement.customer_ride_warning.isNullOrEmpty()) {
                    relCustomerWarningMessage.visibility = View.VISIBLE
                    vvCouponCode.visibility = View.VISIBLE
                    tvCustomerWarning.text = engagement.customer_ride_warning
                } else {
                    relCustomerWarningMessage.visibility = View.GONE
                    vvCouponCode.visibility = View.GONE
                }

                relWaitingTime.visibility = View.GONE
                relPaidWaitingTime.visibility = View.GONE
                vvPaidTimer.visibility = View.GONE
                vvFreeTimer.visibility = View.GONE
                clearCancelHandler()

                if (!Preferences.getBool(this, Preferences.KEY_IS_SOCKET)) {
                    startShowingETA()
                }

                // Hourly booking timer
                if (engagement.slot_matched != null && engagement.slot_matched != 0) {
                    try {
                        val formattedDate = Utils.parseDateToyyyMMdd(engagement.rideStartTime ?: "")
                        val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        val d = df.parse(formattedDate)
                        val mTimeSec = ((engagement.slot_hour ?: 0.0) * 60).toInt()
                        val cal = Calendar.getInstance().apply {
                            time = d!!
                            add(Calendar.MINUTE, mTimeSec)
                        }
                        Preferences.save(this, Preferences.RIDE_HOURLY_AFTER_COMPLETED, df.format(cal.time))
                        initiateHourlyTimer()
                    } catch (e: ParseException) {
                        e.printStackTrace()
                    }
                }
            }
            else -> {
                llCancelRide.visibility = View.GONE
                if (!Preferences.getBool(this, Preferences.KEY_IS_SOCKET)) {
                    startShowingETA()
                }
            }
        }
    }

    // ========== Map Callbacks ==========
    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap?.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
        moveCarInitialSource = LatLng(sourceLatitude, sourceLongitude)
        moveCarDestination = LatLng(destinationLatitude, destinationLongitude)
        mMap?.clear()
        mMap?.setPadding(10, 0, 0, 200)
        mMap?.uiSettings?.isRotateGesturesEnabled = false

        val engagement = lastEngagementInfo ?: return
        val driverLatLng = LatLng(
            engagement.currentLocationLatitude ?: 0.0,
            engagement.currentLocationLongitude ?: 0.0
        )

        when (currentStatus) {
            EngagementStatus.ACCEPTED.ordinal -> {
                filterPolylineData("1", driverLatLng, moveCarInitialSource!!, moveCarDestination!!, true)
            }
            EngagementStatus.RIDE_ON_RIDE.ordinal -> {
                moveCarInitialSource = LatLng(driverLatitude, driverLongitude)
                moveCarDestination = LatLng(sourceLatitude, sourceLongitude)
                filterPolylineData("6", driverLatLng, moveCarInitialSource!!, moveCarDestination!!, true)
            }
            EngagementStatus.ARRIVED.ordinal -> {
                clearCustomerMarkers()
                addCustomerMarker(addCustomerPointAArrived(mMap!!, moveCarInitialSource!!), "arrivedSource")
                driverLocationMarker = getAssignedDriverCarMarkerOptions("1183", driverLatLng)
                addCustomerMarker(driverLocationMarker!!, "driverMarker")
            }
            else -> {
                filterPolylineData("3", driverLatLng, moveCarInitialSource!!, moveCarDestination!!, true)
            }
        }

        mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(moveCarInitialSource!!, 14f))

        mMap?.setOnCameraIdleListener {
            mMap?.uiSettings?.isScrollGesturesEnabled = true
            mMap?.uiSettings?.isScrollGesturesEnabledDuringRotateOrZoom = true
        }
    }

    // ========== Marker Methods ==========
    private fun generateImageToBitmap(markerUrl: String) {
        if (markerUrl.isEmpty()) return
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                Glide.with(this)
                    .asBitmap()
                    .load(markerUrl)
                    .into(object : CustomTarget<Bitmap>(60, 114) {
                        override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                            carImageIcon = resource
                        }
                        override fun onLoadCleared(placeholder: Drawable?) {}
                        override fun onLoadFailed(errorDrawable: Drawable?) {
                            super.onLoadFailed(errorDrawable)
                        }
                    })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, 100)
    }

    internal fun getAssignedDriverCarMarkerOptions(line: String, driverInfo: LatLng): Marker {
        val markerOptions = MarkerOptions().apply {
            position(driverInfo)
            anchor(0.5f, 0.5f)
            zIndex(HOME_MARKER_ZINDEX)
            if (carImageIcon != null) {
                icon(BitmapDescriptorFactory.fromBitmap(carImageIcon!!))
            } else {
                val bmp = BitmapFactory.decodeResource(resources, R.drawable.ic_car_marker)
                icon(BitmapDescriptorFactory.fromBitmap(bmp))
            }
        }
        return mMap!!.addMarker(markerOptions)!!
    }

    private fun updateDriverCarMarkerOptions(b: Bitmap) {
        if (sourceLatitude != driverLatitude) {
            val markerOptions = MarkerOptions().apply {
                position(LatLng(driverLatitude, driverLongitude))
                anchor(0.5f, 0.5f)
                zIndex(HOME_MARKER_ZINDEX)
                icon(BitmapDescriptorFactory.fromBitmap(b))
            }
            // Remove old driver marker
            markersCustomers.removeAll { marker ->
                if (marker.tag?.toString() == "driverMarker") {
                    marker.remove(); true
                } else false
            }
            mMap?.addMarker(markerOptions)?.let { addCustomerMarker(it, "driverMarker") }
        }
    }

    internal fun addCustomerPointA(map: GoogleMap, latLng: LatLng): Marker {
        val markerOptions = MarkerOptions().apply {
            snippet("")
            position(latLng)
            anchor(0.5f, 0.5f)
            zIndex(2.0f)
            icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(timeToReach)))
        }
        return map.addMarker(markerOptions)!!
    }

    internal fun addCustomerPointB(map: GoogleMap, latLng: LatLng): Marker {
        val markerOptions = MarkerOptions().apply {
            snippet("")
            position(latLng)
            anchor(0.5f, 0.5f)
            zIndex(2.0f)
            icon(BitmapDescriptorFactory.fromBitmap(
                getArriveTextBitmapSvg(this@ArrvingDriverActivity, "${getString(R.string.arriving_in_time)} $timeToReach${getString(R.string.mins)}", 15)))
        }
        return map.addMarker(markerOptions)!!
    }

    internal fun addCustomerPointAArrived(map: GoogleMap, latLng: LatLng): Marker {
        val markerOptions = MarkerOptions().apply {
            snippet("")
            position(latLng)
            anchor(0.5f, 0.5f)
            zIndex(2.0f)
            icon(BitmapDescriptorFactory.fromBitmap(createArrivedMarker()))
        }
        return map.addMarker(markerOptions)!!
    }

    internal fun addCustomerPointBArrived(map: GoogleMap, latLng: LatLng): Marker {
        val markerOptions = MarkerOptions().apply {
            snippet("")
            position(latLng)
            anchor(0.5f, 0.5f)
            zIndex(2.0f)
            icon(BitmapDescriptorFactory.fromBitmap(createArrivedDestinationMarker()))
        }
        return map.addMarker(markerOptions)!!
    }

    private fun createStoreMarker(time: String): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.store_marker_layout, null)
        val markerImage = markerLayout.findViewById<ImageView>(R.id.marker_image)
        val markerRating = markerLayout.findViewById<TextView>(R.id.marker_text)
        markerImage.setImageResource(R.drawable.marker_newpink)
        markerRating.text = time
        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        markerLayout.layout(0, 0, markerLayout.measuredWidth, markerLayout.measuredHeight)
        val bitmap = Bitmap.createBitmap(markerLayout.measuredWidth, markerLayout.measuredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }

    private fun createArrivedMarker(): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.pink_marker_layout, null)
        val markerImage = markerLayout.findViewById<ImageView>(R.id.marker_image)
        markerImage.setImageResource(R.drawable.source_new_pink_icon)
        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        markerLayout.layout(0, 0, markerLayout.measuredWidth, markerLayout.measuredHeight)
        val bitmap = Bitmap.createBitmap(markerLayout.measuredWidth, markerLayout.measuredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }

    private fun createArrivedDestinationMarker(): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.destination_marker_layout, null)
        val markerImage = markerLayout.findViewById<ImageView>(R.id.marker_image)
        markerImage.setImageResource(R.drawable.ic_setmap_destination)
        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        markerLayout.layout(0, 0, markerLayout.measuredWidth, markerLayout.measuredHeight)
        val bitmap = Bitmap.createBitmap(markerLayout.measuredWidth, markerLayout.measuredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }

    private fun getArriveTextBitmapSvg(context: Context, text: String, fontSize: Int): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.arrived_marker_layout, null)
        val markerImage = markerLayout.findViewById<ImageView>(R.id.marker_image)
        val markerRating = markerLayout.findViewById<TextView>(R.id.marker_text)
        markerImage.setImageResource(R.drawable.ic_arrived_marker)
        markerRating.text = text
        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        markerLayout.layout(0, 0, markerLayout.measuredWidth, markerLayout.measuredHeight)
        val bitmap = Bitmap.createBitmap(markerLayout.measuredWidth, markerLayout.measuredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }

    internal fun clearCustomerMarkers() {
        markersCustomers.forEach { it.remove() }
        markersCustomers.clear()
    }

    internal fun addCustomerMarker(marker: Marker, tag: String) {
        marker.tag = tag
        markersCustomers.add(marker)
    }

    internal fun clearOtherMarkers() {
        markersCustomers.removeAll { marker ->
            if (marker.tag?.toString() != "driverMarker") {
                marker.remove(); true
            } else false
        }
    }


    internal fun parseMapSequence(data: String): ArrayList<MapPriority>? {
        if (data.isNullOrEmpty()) return null
        return try {
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority>>() {}.type
            val mapPolylineList: ArrayList<MapPriority> = Gson().fromJson(data, mapPriorityListType)
            val modify = ArrayList<MapPriority>()
            for (i in mapPolylineList.indices) {
                val priorityOrder = mapPolylineList[i].priorityOrder
                if (priorityOrder >= 0 && priorityOrder < mapPolylineList.size) {
                    modify.add(mapPolylineList[priorityOrder])
                }
            }
            modify
        } catch (e: Exception) {
            Log.e("ArrvingDriver", "parseMapSequence error", e)
            null
        }
    }

    internal fun getPolylineSourceDest(driverLatLng: LatLng, source: LatLng, destination: LatLng): Pair<LatLng, LatLng> {
        return when (currentStatus) {
            EngagementStatus.ACCEPTED.ordinal -> driverLatLng to source
            EngagementStatus.STARTED.ordinal -> driverLatLng to destination
            else -> source to destination
        }
    }

    // ========== Polyline Methods (priority-based fallback) ==========
    private fun filterPolylineData(type: String, driverLatLng: LatLng, source: LatLng, destination: LatLng, isZoomPerform: Boolean) {
        val gson = Gson()
        val mapSequenceData = Preferences.get(this, Preferences.KEY_MAP_SEQUANCE) ?: ""
        if (mapSequenceData.isNotEmpty()) {
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority>>() {}.type
            val mapPolylineList: ArrayList<MapPriority> = gson.fromJson(mapSequenceData, mapPriorityListType)
            val modify: ArrayList<MapPriority> = gson.fromJson(mapSequenceData, mapPriorityListType)
            for (i in mapPolylineList.indices) {
                val priorityOrder = mapPolylineList[i].priorityOrder
                modify[priorityOrder - 1] = mapPolylineList[i]
            }
            if (modify.size > 0) {
                val mapName = mapPolylineList[0].mapName
                when {
                    mapName.equals("GOOGLE", ignoreCase = true) -> callGoogleDirection1(0, modify, type, driverLatLng, source, destination, isZoomPerform)
                    mapName.equals("OPENSTREET", ignoreCase = true) -> callApiOpenStreetPolyline(0, modify, type, driverLatLng, source, destination, isZoomPerform)
                    mapName.equals("SELFSERVER", ignoreCase = true) -> callSelfDirection1(0, modify, type, driverLatLng, source, destination, isZoomPerform)
                }
            }
        }
    }

    private fun callPolylineAfterFail(linePosition: Int, modify: ArrayList<MapPriority>, type: String, driverLatLng: LatLng, source: LatLng, destination: LatLng, isZoomPerform: Boolean) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) return
        val mapName = modify[updatePosition].mapName
        when {
            mapName.equals("GOOGLE", ignoreCase = true) -> callGoogleDirection1(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
            mapName.equals("OPENSTREET", ignoreCase = true) -> callApiOpenStreetPolyline(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
            mapName.equals("SELFSERVER", ignoreCase = true) -> callSelfDirection1(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
        }
    }

    private fun callApiOpenStreetPolyline(linePosition: Int, modify: ArrayList<MapPriority>, type: String, driverLatLng: LatLng, source: LatLng, destination: LatLng, isZoomPerform: Boolean) {
        if (!MyApplication.getInstance().isOnline) return
        try {
            clearCustomerMarkers()
            // Add markers based on status
            when (currentStatus) {
                EngagementStatus.ACCEPTED.ordinal -> addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                EngagementStatus.ARRIVED.ordinal -> {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "arrivedSource")
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "arrivedDestination")
                }
                EngagementStatus.RIDE_ON_RIDE.ordinal -> addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                else -> addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
            }

            driverLocationMarker = if (!isZoomPerform) {
                getAssignedDriverCarMarkerOptions("1183", moveCarCurrentSource ?: driverLatLng)
            } else {
                getAssignedDriverCarMarkerOptions("1186", driverLatLng)
            }
            addCustomerMarker(driverLocationMarker!!, "driverMarker")

            // Set rotation
            val prevLoc = Location("service Provider").apply { latitude = destination.latitude; longitude = destination.longitude }
            val newLoc = Location("service Provider").apply { latitude = source.latitude; longitude = source.longitude }
            driverLocationMarker?.rotation = prevLoc.bearingTo(newLoc)

            // Determine polyline source/dest based on status
            val polySrcLat: String
            val polySrcLng: String
            val polyDestLat: String
            val polyDestLng: String
            when (currentStatus) {
                EngagementStatus.ACCEPTED.ordinal -> {
                    polySrcLat = "${driverLatLng.latitude}"; polySrcLng = "${driverLatLng.longitude}"
                    polyDestLat = "${source.latitude}"; polyDestLng = "${source.longitude}"
                }
                EngagementStatus.STARTED.ordinal -> {
                    polySrcLat = "${driverLatLng.latitude}"; polySrcLng = "${driverLatLng.longitude}"
                    polyDestLat = "${destination.latitude}"; polyDestLng = "${destination.longitude}"
                }
                else -> {
                    polySrcLat = "${source.latitude}"; polySrcLng = "${source.longitude}"
                    polyDestLat = "${destination.latitude}"; polyDestLng = "${destination.longitude}"
                }
            }

            val apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface::class.java)
            val resultCall = apiInterface.createPolyLine(polySrcLng, polySrcLat, polyDestLng, polyDestLat, "false", "polyline", "true")
            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        if (response.code() == 400) {
                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                        } else {
                            val mLatLongList = Utils.getLatLngListFromOSM(response.body().toString())
                            if (mLatLongList.size > 0) {
                                runOnUiThread {
                                    try {
                                        pathToDropLocationPolyline?.remove()
                                        pathToDropLocationPolylineOptions = PolylineOptions().apply {
                                            color(ContextCompat.getColor(this@ArrvingDriverActivity,
                                                if (currentStatus == EngagementStatus.STARTED.ordinal) R.color.dark_blue else R.color.blue_new))
                                            geodesic(true); zIndex(0f); width(10f)
                                        }
                                        for (latLng in mLatLongList) { pathToDropLocationPolylineOptions!!.add(latLng) }
                                        pathToDropLocationPolyline?.remove()
                                        pathToDropLocationPolyline = mMap?.addPolyline(pathToDropLocationPolylineOptions!!)

                                        if (isZoomPerform) {
                                            val builder = LatLngBounds.Builder()
                                            builder.include(mLatLongList.first()).include(mLatLongList.last())
                                            val padding = (screenHeight / 100.0f * 15).toInt()
                                            mMap?.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null)
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                        callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                                    }
                                }
                            } else {
                                callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                    }
                }
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                }
            })
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun callGoogleDirection1(linePosition: Int, modify: ArrayList<MapPriority>, type: String, driverLatLng: LatLng, source: LatLng, destination: LatLng, isZoomPerform: Boolean) {
        if (!MyApplication.getInstance().isOnline) return
        try {
            clearCustomerMarkers()
            when (currentStatus) {
                EngagementStatus.ACCEPTED.ordinal -> addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                EngagementStatus.ARRIVED.ordinal -> {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "arrivedSource")
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "arrivedDestination")
                }
                else -> addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
            }
            driverLocationMarker = getAssignedDriverCarMarkerOptions("G1", driverLatLng)
            addCustomerMarker(driverLocationMarker!!, "driverMarker")

            val polySrc: LatLng
            val polyDest: LatLng
            when (currentStatus) {
                EngagementStatus.ACCEPTED.ordinal -> { polySrc = driverLatLng; polyDest = source }
                EngagementStatus.STARTED.ordinal -> { polySrc = driverLatLng; polyDest = destination }
                else -> { polySrc = source; polyDest = destination }
            }

            val googleKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
            val url = Utils.makeURL(googleKey, polySrc.latitude, polySrc.longitude, polyDest.latitude, polyDest.longitude)
            val apiInterface = ApiClient.getGoogleClient().create(ApiInterface::class.java)
            apiInterface.getGoogleDirection(url).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val mObj = JSONObject(response.body().toString())
                        val routes = mObj.getJSONArray("routes")
                        if (routes.length() > 0) {
                            val legs = routes.getJSONObject(0).getJSONArray("legs")
                            val steps = legs.getJSONObject(0).getJSONArray("steps")
                            val points = mutableListOf<LatLng>()
                            for (i in 0 until steps.length()) {
                                val polyline = steps.getJSONObject(i).getJSONObject("polyline").getString("points")
                                points.addAll(Utils.decodePoly(polyline))
                            }
                            runOnUiThread {
                                pathToDropLocationPolyline?.remove()
                                pathToDropLocationPolylineOptions = PolylineOptions().apply {
                                    color(ContextCompat.getColor(this@ArrvingDriverActivity,
                                        if (currentStatus == EngagementStatus.STARTED.ordinal) R.color.dark_blue else R.color.blue_new))
                                    geodesic(true); zIndex(0f); width(10f)
                                    addAll(points)
                                }
                                pathToDropLocationPolyline = mMap?.addPolyline(pathToDropLocationPolylineOptions!!)
                                if (isZoomPerform && points.isNotEmpty()) {
                                    val builder = LatLngBounds.Builder()
                                    builder.include(points.first()).include(points.last())
                                    val padding = (screenHeight / 100.0f * 15).toInt()
                                    mMap?.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null)
                                }
                            }
                        } else {
                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                        }
                    } catch (e: Exception) {
                        callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                    }
                }
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                }
            })
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun callSelfDirection1(linePosition: Int, modify: ArrayList<MapPriority>, type: String, driverLatLng: LatLng, source: LatLng, destination: LatLng, isZoomPerform: Boolean) {
        if (!MyApplication.getInstance().isOnline) return
        try {
            clearCustomerMarkers()
            driverLocationMarker = getAssignedDriverCarMarkerOptions("S1", driverLatLng)
            addCustomerMarker(driverLocationMarker!!, "driverMarker")

            val polySrc: LatLng
            val polyDest: LatLng
            when (currentStatus) {
                EngagementStatus.ACCEPTED.ordinal -> { polySrc = driverLatLng; polyDest = source }
                EngagementStatus.STARTED.ordinal -> { polySrc = driverLatLng; polyDest = destination }
                else -> { polySrc = source; polyDest = destination }
            }

            val selfServerUrl = modify[linePosition].info.url ?: ""
            val url = Utils.makeURLForSelf(selfServerUrl, polySrc.latitude, polySrc.longitude, polyDest.latitude, polyDest.longitude)
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.getGoogleDirection(url).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val points = Utils.extractLatLngFromSelfServer(response.body().toString())
                        if (points.isNotEmpty()) {
                            runOnUiThread {
                                pathToDropLocationPolyline?.remove()
                                pathToDropLocationPolylineOptions = PolylineOptions().apply {
                                    color(ContextCompat.getColor(this@ArrvingDriverActivity,
                                        if (currentStatus == EngagementStatus.STARTED.ordinal) R.color.dark_blue else R.color.blue_new))
                                    geodesic(true); zIndex(0f); width(10f)
                                    addAll(points)
                                }
                                pathToDropLocationPolyline = mMap?.addPolyline(pathToDropLocationPolylineOptions!!)
                                if (isZoomPerform && points.isNotEmpty()) {
                                    val builder = LatLngBounds.Builder()
                                    builder.include(points.first()).include(points.last())
                                    val padding = (screenHeight / 100.0f * 15).toInt()
                                    mMap?.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null)
                                }
                            }
                        } else {
                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                        }
                    } catch (e: Exception) {
                        callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                    }
                }
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
                }
            })
        } catch (e: Exception) { e.printStackTrace() }
    }

    // Animated polyline filter (same priority logic)
    private fun AnimatefilterPolylineData(type: String, pastLL: LatLng, currentLL: LatLng, moveCurrent: LatLng, moveInitial: LatLng, moveDest: LatLng, isZoom: Boolean) {
        // Simplified: call OpenStreet animate polyline directly
        // Full implementation would mirror filterPolylineData with animate variants
        // For now, redraw polyline with current driver position
        val driverLatLng = LatLng(driverLatitude, driverLongitude)
        filterPolylineData(type, driverLatLng, moveInitial, moveDest, false)
    }

    private fun updateDriverMarkerPosition(position: LatLng) {
        driverLocationMarker?.position = position
        driverLatitude = position.latitude
        driverLongitude = position.longitude
    }

    // ========== API Methods ==========
    private fun callApiLoginAccessToken(mContext: Context, type: String) {
        if (!MyApplication.getInstance().isOnline) return
        try {
            Utils.hideKeyboard(this)
            val params = HashMap<String, String>()
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
            val longt = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
            params["access_token"] = Preferences.get(mContext, Preferences.ACCESS_TOKEN) ?: ""
            params["device_name"] = MyApplication.getInstance().deviceName()
            params["os_version"] = MyApplication.getInstance().osVersion()
            params["country"] = MyApplication.getInstance().country()
            params["latitude"] = lat
            params["longitude"] = longt
            params["login_type"] = "0"
            params["device_token"] = Preferences.get(mContext, Preferences.KEY_DEVICE_TOKEN) ?: ""

            HomeUtil().putDefaultParams(params)
            Log.i("OTPparams", "${JSONObject(params as Map<*, *>)}")

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val resultCall = apiInterface.loginUsingAccessToken(params)
            resultCall.enqueue(object : Callback<VerifyOTPResponse> {
                override fun onResponse(call: Call<VerifyOTPResponse>, response: Response<VerifyOTPResponse>) {
                    if (response.code() == 401 || response.code() == 101) {
                        logoutUser()
                    } else if (response.code() == 500 || response.code() == 502) {
                        somethingWentWrongDialog()
                    } else {
                        val body = response.body() ?: return
                        val flag = body.flag ?: return

                        if (ApiResponseFlags.SUCCESS_FLAG.ordinal == flag) {
                            sessionid = ""
                            bottomSheetBehavior.isDraggable = true
                            tvCancelRide.text = mContext.resources.getString(R.string.cancel_ride)
                            val gson = Gson()
                            Log.i("ResponseLogin - ", gson.toJson(body))

                            // Decrypt if needed
                            val encryptionUrls = Preferences.get(mContext, Preferences.ENCRYPTION_URLS) ?: ""
                            if (encryptionUrls.contains("login_using_access_token")) {
                                val decryptedData = EncryptionUtils.decrypt(body.encryptedData)
                                val mDataResponse = gson.fromJson(decryptedData, Datum::class.java)
                                body.data = mDataResponse
                            }

                            // Language
                            val locale = body.data?.locale
                            if (!locale.isNullOrEmpty()) {
                                Preferences.save(mContext, Preferences.KEY_LANGUAGE, locale)
                            } else {
                                val currentLang = Preferences.get(mContext, Preferences.KEY_LANGUAGE)
                                val deviceLang = if (currentLang.isNullOrEmpty()) {
                                    LocaleHelper.getLanguage(MyApplication.getInstance())
                                } else {
                                    currentLang
                                }
                                Preferences.save(mContext, Preferences.KEY_LANGUAGE, deviceLang)
                            }
                            ChangeLang()

                            // Map priority
                            val mapPriorities = body.data?.mapPriority
                            if (mapPriorities != null) {
                                val mapJson = Gson().toJson(mapPriorities)
                                Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, mapJson)
                            } else {
                                Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, "")
                            }

                            // Session timer
                            body.data?.session_timer?.let { sessionTimer = it }

                            // Clear old data
                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
                            Preferences.save(mContext, Preferences.LAST_SESSION_DATA, "")
                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")

                            val userStatus = body.data?.userCurrentStatus
                            when {
                                // Flag 132 — Active engagement
                                userStatus != null && userStatus.flag == 132 -> {
                                    val engInfo = userStatus.lastEngagementInfo?.get(0) ?: return
                                    val mLastEngData = gson.toJson(engInfo)
                                    val status = engInfo.status

                                    if (status == EngagementStatus.ACCEPTED.ordinal ||
                                        status == EngagementStatus.STARTED.ordinal ||
                                        status == EngagementStatus.RIDE_ON_RIDE.ordinal ||
                                        status == EngagementStatus.ARRIVED.ordinal
                                    ) {
                                        Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngData)
                                        changeScreenAsPerRideStatus()
                                    } else {
                                        Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                        Handler(Looper.getMainLooper()).postDelayed({
                                            redirectToHome("1")
                                        }, 1000)
                                    }
                                }
                                // Flag 402/105 — Session/rebook
                                userStatus != null && (userStatus.flag == 402 || userStatus.flag == 105) -> {
                                    sessionid = "${userStatus.sessionId}"
                                    tvCancelRide.text = mContext.resources.getString(R.string.cancel_request)
                                    tvPickup2.text = userStatus.pickupLocationAddress
                                    tvDropLoc.text = userStatus.dropLocationAddress
                                    textViewPayAmount.text = "${userStatus.currency}${userStatus.finalSettledFare}"
                                    tvRemainingMessage.text = userStatus.payment_description

                                    if (userStatus.rebooked_after_cancel == 1) {
                                        rr_card_one.visibility = View.GONE
                                        rr_card_two_looking.visibility = View.VISIBLE
                                        bottomSheetBehavior.isDraggable = false
                                        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                                        rrUpdateFare.visibility = View.GONE
                                        buttonInrideAudio.visibility = View.GONE
                                        buttonCallDriver.visibility = View.GONE
                                        llDropLocationFinal.visibility = View.GONE
                                        startTimerForLookingDriver()
                                    } else {
                                        callCancelRequest("BUTTON_CLICK")
                                    }
                                }
                                // Flag 134 — Rating
                                userStatus != null && userStatus.flag == 134 -> {
                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                    val lastRide = userStatus.lastRide
                                    Preferences.save(mContext, Preferences.LAST_RIDE_DATA, gson.toJson(lastRide))
                                    cancelETATime()
                                    startActivity(Intent(mContext, RatingScreenActivityNew::class.java))
                                    finishAffinity()
                                }
                                // Default — no active engagement
                                else -> {
                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                    Handler(Looper.getMainLooper()).postDelayed({
                                        if (type == "7") {
                                            val intent = Intent(mContext, HomeActivityNew::class.java).apply {
                                                putExtra("RideCancel", "Yes")
                                            }
                                            startActivity(intent)
                                            finishAffinity()
                                        } else {
                                            redirectToHome("1")
                                        }
                                    }, 1000)
                                }
                            }
                        } else if (flag == 401) {
                            logoutUser()
                        } else {
                            redirectToHome("2")
                        }
                    }
                }

                override fun onFailure(call: Call<VerifyOTPResponse>, t: Throwable) {
                    t.printStackTrace()
                }
            })
        } catch (e: Exception) {
            val intent = Intent(mContext, ChooseLoginActivityNew::class.java).apply {
                putExtra("no_anim", "yes")
            }
            startActivity(intent)
            finish()
            e.printStackTrace()
        }
    }

    // These are delegated to ViewModel via repository
    private fun callAcceptUpdatedFareRide(rideId: Int, fare: String, dialog: Dialog) {
        viewModel.acceptUpdatedFare(rideId, fare)
        dialog.dismiss()
    }

    private fun callDeclinedUpdatedFareRide(rideId: Int, fare: String, dialog: Dialog) {
        viewModel.declineUpdatedFare(rideId, fare)
        dialog.dismiss()
    }

    // ========== EventBus Subscriptions ==========
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: Map<*, *>) {
        Log.e("DheerajJi-Arr-", "$data")
        if (data == null) return
        val message = data[NotificationConstant.KEY_MESSAGE]?.toString() ?: return
        try {
            val jObj = JSONObject(message)
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 304) {
                openUpdateFareDialog(jObj.getString("message"), jObj.getInt("ride_id"), jObj.getString("fare"))
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 600) {
                lottiChat.visibility = View.VISIBLE
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 308) {
                if (jObj.has("fare")) {
                    fromUpdatefare = true
                    val fare = jObj.getString("fare")
                    textViewPayAmount.text = "${lastEngagementInfo?.currency}$fare"
                    tvRemainingMessage.text = lastEngagementInfo?.payment_description ?: ""
                }
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 317) {
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 319) {
                Toast.makeText(this, jObj.getString(NotificationConstant.KEY_MESSAGE), Toast.LENGTH_SHORT).show()
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == PushFlags.RIDE_REJECTED_BY_DRIVER.ordinal) {
                val title = jObj.optString(NotificationConstant.KEY_TITLE, resources.getString(R.string.app_name))
                notificationManager(this, title, jObj.getString(NotificationConstant.KEY_MESSAGE))
                Handler(Looper.getMainLooper()).postDelayed({
                    callApiLoginAccessToken(this, "7")
                }, 500)
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 321) {
                callApiLoginAccessToken(this, "")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: CustomerArrivedSocket) {
        Log.e("DheerajJi-ArrivingScreen", "${data.message}")
        try {
            val jObj = JSONObject(data.message)
            val flag = jObj.getInt(NotificationConstant.KEY_FLAG)

            if (jObj.has(NotificationConstant.KEY_FLAG) && flag == 143) {
                if (ApiResponseFlags.ACTION_RIDE.ordinal == flag) {
                    try {
                        val mDataObj = jObj.getJSONObject("data")
                        val total = ceil(mDataObj.getDouble("ride_time")).toInt()
                        timeToReach = "$total"

                        if (currentStatus == EngagementStatus.ACCEPTED.ordinal || currentStatus == EngagementStatus.RIDE_ON_RIDE.ordinal) {
                            textViewInRideState.text = "${getString(R.string.arriving_in_time)} $total ${getString(R.string.min)}"
                        } else if (currentStatus == EngagementStatus.STARTED.ordinal) {
                            textViewInRideState.text = "${getString(R.string.reaching_in_time)} $total ${getString(R.string.min)}"
                        }

                        val lat = mDataObj.getDouble("start_latitude")
                        val lngg = mDataObj.getDouble("start_longitude")
                        driverLatitude = lat
                        driverLongitude = lngg

                        if (mDataObj.getInt("status") != currentStatus) {
                            callApiLoginAccessToken(this, "")
                        }

                        val updateLatLng = LatLng(lat, lngg)
                        if (currentLatLong != null && pastLatLong != null) {
                            pastLatLong = currentLatLong
                            currentLatLong = updateLatLng
                        } else {
                            pastLatLong = updateLatLng
                            currentLatLong = updateLatLng
                        }

                        if (currentLatLong?.latitude == pastLatLong?.latitude) {
                            numberOfAttempts++
                        } else {
                            numberOfAttempts = 0
                        }
                        if (numberOfAttempts == 6) numberOfAttempts = 0

                        runOnUiThread {
                            if (currentStatus == EngagementStatus.ACCEPTED.ordinal ||
                                currentStatus == EngagementStatus.STARTED.ordinal ||
                                currentStatus == EngagementStatus.ARRIVED.ordinal ||
                                currentStatus == 3
                            ) {
                                pastLatLong?.let { past -> currentLatLong?.let { curr -> driverLocationMarker?.let { marker -> AnimationCarUtils.updateBusLocation(past, curr, marker) } } }
                            }

                            Handler(Looper.getMainLooper()).postDelayed({
                                moveCarCurrentSource = updateLatLng
                                when (currentStatus) {
                                    EngagementStatus.ACCEPTED.ordinal -> {
                                        AnimatefilterPolylineData("4", pastLatLong!!, currentLatLong!!, moveCarCurrentSource!!, moveCarInitialSource!!, moveCarDestination!!, true)
                                    }
                                    EngagementStatus.ARRIVED.ordinal -> {
                                        clearCustomerMarkers()
                                        addCustomerMarker(addCustomerPointAArrived(mMap!!, moveCarInitialSource!!), "arrivedSource")
                                        driverLocationMarker = getAssignedDriverCarMarkerOptions("1183", moveCarCurrentSource!!)
                                        addCustomerMarker(driverLocationMarker!!, "driverMarker")
                                    }
                                    else -> {
                                        AnimatefilterPolylineData("4", pastLatLong!!, currentLatLong!!, moveCarCurrentSource!!, moveCarInitialSource!!, moveCarDestination!!, true)
                                    }
                                }
                            }, 5000)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                    Utils.logoutUser(this, this)
                } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal) {
                    if (!isDialodShow()) somethingWentWrongDialog()
                } else {
                    cancelETATime()
                }
            }

            // Additional flag checks
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 5) {
                callApiLoginAccessToken(this, "")
            }
            if (PushFlags.DRIVER_ARRIVED.ordinal == flag) {
                callApiLoginAccessToken(this, "")
            }
            if (PushFlags.RIDE_STARTED.ordinal == flag) {
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 304) {
                openUpdateFareDialog(jObj.getString("message"), jObj.getInt("ride_id"), jObj.getString("fare"))
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 600) {
                lottiChat.visibility = View.VISIBLE
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 308) {
                if (jObj.has("fare")) {
                    fromUpdatefare = true
                    textViewPayAmount.text = "${lastEngagementInfo?.currency}${jObj.getString("fare")}"
                    tvRemainingMessage.text = lastEngagementInfo?.payment_description ?: ""
                }
            }
            if (PushFlags.RIDE_ENDED.ordinal == flag) {
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                callApiLoginAccessToken(this, "")
            }
            if (PushFlags.RIDE_REJECTED_BY_DRIVER.ordinal == flag) {
                callApiLoginAccessToken(this, "7")
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 19) {
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 317) {
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 319) {
                Toast.makeText(this, jObj.getString(NotificationConstant.KEY_MESSAGE), Toast.LENGTH_SHORT).show()
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 321) {
                callApiLoginAccessToken(this, "")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ========== Timer Methods ==========
    private fun startShowingETA() {
        try {
            Thread.sleep(700)
        } catch (_: InterruptedException) {}
        cancelETATime()
        try {
            timerForUpdateETA = Timer()
            timeTaskForUpdateEta = object : TimerTask() {
                override fun run() {
                    try {
                        if (engagementID.isEmpty()) {
                            cancelETATime()
                        } else if (sessionid.isNotEmpty()) {
                            cancelETATime()
                        } else {
                            runOnUiThread {
                                tvTest.text = "Calling Api..$numberOfAttempts"
                            }
                            if (!Preferences.getBool(this@ArrvingDriverActivity, Preferences.KEY_IS_SOCKET)) {
                                setCurrentLocation()
                                getArrivingETA()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            timerForUpdateETA?.scheduleAtFixedRate(timeTaskForUpdateEta, 10000, 10000)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener(this) { location ->
            if (location != null) {
                Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
                Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
            } else {
                locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    val criteria = Criteria().apply { accuracy = Criteria.ACCURACY_COARSE }
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        locationManager.requestSingleUpdate(criteria, this, null)
                    }
                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    val criteria = Criteria().apply { accuracy = Criteria.ACCURACY_COARSE }
                    locationManager.requestSingleUpdate(criteria, this, null)
                }
            }
        }
    }

    private fun getArrivingETA() {
        if (!MyApplication.getInstance().isOnline) return
        try {
            val mRequestETAModel = RequestETAModel().apply {
                engagementId = engagementID
                locale = Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LANGUAGE)
                latitude = Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE)
                longitude = Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE)
            }
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.getDriverETA(mRequestETAModel).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        val flag = jObj.getInt("flag")
                        if (ApiResponseFlags.ACTION_RIDE.ordinal == flag) {
                            val mDataObj = jObj.getJSONObject("data")
                            val total = ceil(mDataObj.getDouble("ride_time")).toInt()
                            timeToReach = total.toString()
                            when (currentStatus) {
                                1, 20 -> {
                                    val arrivingETA = "${getString(R.string.arriving_in_time)} $total ${getString(R.string.min)}"
                                    textViewInRideState.text = arrivingETA
                                }
                                2 -> {
                                    val reachingETA = "${getString(R.string.reaching_in_time)} $total ${getString(R.string.min)}"
                                    textViewInRideState.text = reachingETA
                                }
                            }
                            val lat = mDataObj.getDouble("start_latitude")
                            val lngg = mDataObj.getDouble("start_longitude")
                            driverLatitude = lat
                            driverLongitude = lngg

                            if (mDataObj.getInt("status") != currentStatus) {
                                callApiLoginAccessToken(this@ArrvingDriverActivity, "")
                            }

                            val updateLatLng = LatLng(lat, lngg)
                            if (currentLatLong != null && pastLatLong != null) {
                                pastLatLong = currentLatLong
                                currentLatLong = updateLatLng
                            } else {
                                pastLatLong = updateLatLng
                                currentLatLong = updateLatLng
                            }

                            if (currentLatLong!!.latitude == pastLatLong!!.latitude) {
                                numberOfAttempts++
                            } else {
                                numberOfAttempts = 0
                            }
                            if (numberOfAttempts == 6) {
                                numberOfAttempts = 0
                            }

                            runOnUiThread {
                                when (currentStatus) {
                                    EngagementStatus.ACCEPTED.ordinal,
                                    EngagementStatus.STARTED.ordinal,
                                    EngagementStatus.RIDE_ON_RIDE.ordinal,
                                    EngagementStatus.ARRIVED.ordinal,
                                    3 -> {
                                        pastLatLong?.let { past -> currentLatLong?.let { curr -> driverLocationMarker?.let { marker -> AnimationCarUtils.updateBusLocation(past, curr, marker) } } }
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun animateCamera(latLng: LatLng) {
        val cameraPosition = CameraPosition.Builder().target(latLng).zoom(15f).build()
        mMap?.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
    }

    fun cancelETATime() {
        Log.e("cancelETATime", "cancelETATime")
        try {
            timeTaskForUpdateEta?.cancel()
            timeTaskForUpdateEta = null
            timerForUpdateETA?.cancel()
            timerForUpdateETA?.purge()
            timerForUpdateETA = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun initiateCancelTimer(lastEngagementInfo: LastEngagementInfo) {
        handlerCancelRefresh = Handler(Looper.getMainLooper())
        runnableCancelRefresh = object : Runnable {
            override fun run() {
                if (handlerCancelRefresh != null) {
                    handlerCancelRefresh?.postDelayed(this, 1000)
                    checkCancelRequestTimer(lastEngagementInfo)
                }
            }
        }
        handlerCancelRefresh?.postDelayed(runnableCancelRefresh!!, 1000)
    }

    fun checkCancelRequestTimer(lastEngagementInfo: LastEngagementInfo) {
        tvLblPaidTime.text = getString(R.string.paid_time)
        tvLblFreeTime.text = getString(R.string.free_time)
        val currentDateandTime = Utils.getCurrentTime()

        val time1 = Utils.parseDateToyyyMMdd(Preferences.get(this, Preferences.RIDE_ARRIVED_TIME))
        val time2 = currentDateandTime
        val mTimeSec = lastEngagementInfo.fareDetails.driverWaitTimeAfterArrival

        val minute3ToMill = mTimeSec.toLong() * 60 * 1000
        val totalTimeInMills = Utils.getTimeDifferenceInMillis(time1, time2)
        val finalRemainingTime = totalTimeInMills - minute3ToMill

        if (finalRemainingTime > 0) {
            elapsedTime = finalRemainingTime
            runOnUiThread {
                elapsedTime += 1000
                val seconds = (elapsedTime / 1000) % 60
                val minutes = (elapsedTime / 1000) / 60
                tvPaidWaitingTime.text = String.format("%02d:%02d", minutes, seconds)
                relWaitingTime.visibility = View.GONE
                vvFreeTimer.visibility = View.GONE
                vvPaidTimer.visibility = View.VISIBLE
                relPaidWaitingTime.visibility = View.VISIBLE
            }
        } else {
            relWaitingTime.visibility = View.VISIBLE
            vvFreeTimer.visibility = View.VISIBLE
            vvPaidTimer.visibility = View.GONE
            relPaidWaitingTime.visibility = View.GONE

            val millisUntilFinished = DateOperations.getTimeDifference(
                Preferences.get(this, Preferences.RIDE_ARRIVED_5_MINTIME), currentDateandTime
            )
            val text = String.format(
                Locale.getDefault(), "%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60,
                TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
            )
            tvFreeWaitingTime.text = text
            if (text == "00.00") {
                relPaidWaitingTime.visibility = View.VISIBLE
                relWaitingTime.visibility = View.GONE
                vvFreeTimer.visibility = View.GONE
                vvPaidTimer.visibility = View.VISIBLE
            }
        }
    }

    fun clearCancelHandler() {
        if (handlerCancelRefresh != null && runnableCancelRefresh != null) {
            Preferences.save(this, Preferences.RIDE_ARRIVED_5_MINTIME, "")
            Preferences.save(this, Preferences.RIDE_ARRIVED_TIME, "")
            handlerCancelRefresh?.removeCallbacks(runnableCancelRefresh!!)
            handlerCancelRefresh = null
        }
    }

    fun initiateHourlyTimer() {
        handlerHourly = Handler(Looper.getMainLooper())
        runnableHourly = object : Runnable {
            override fun run() {
                if (handlerHourly != null) {
                    handlerHourly?.postDelayed(this, 1000)
                    checkHourlyTimer()
                }
            }
        }
        handlerHourly?.postDelayed(runnableHourly!!, 1000)
    }

    fun checkHourlyTimer() {
        tvLblPaidTime.text = getString(R.string.extra_time)
        tvLblFreeTime.text = getString(R.string.reserverd_time)

        val currentDateandTime = Utils.getCurrentTime()
        val time1 = Utils.parseDateToyyyMMdd(Preferences.get(this, Preferences.RIDE_START_TIME))
        val time2 = currentDateandTime
        val mTimeSec = (lastEngagementInfo?.slot_hour?.times(60))?.toInt() ?: 0

        val minute3ToMill = mTimeSec.toLong() * 60 * 1000
        val totalTimeInMills = Utils.getTimeDifferenceInMillis(time1, time2)
        val finalRemainingTime = totalTimeInMills - minute3ToMill

        if (finalRemainingTime > 0) {
            elapsedTimeHourly = finalRemainingTime
            runOnUiThread {
                elapsedTimeHourly += 1000
                val seconds = (elapsedTimeHourly / 1000) % 60
                val minutes = (elapsedTimeHourly / 1000) / 60
                tvPaidWaitingTime.text = String.format("%02d:%02d", minutes, seconds)
                relWaitingTime.visibility = View.GONE
                vvFreeTimer.visibility = View.GONE
                vvPaidTimer.visibility = View.VISIBLE
                relPaidWaitingTime.visibility = View.VISIBLE
            }
        } else {
            relWaitingTime.visibility = View.VISIBLE
            vvFreeTimer.visibility = View.VISIBLE
            vvPaidTimer.visibility = View.GONE
            relPaidWaitingTime.visibility = View.GONE

            val millisUntilFinished = DateOperations.getTimeDifference(
                Preferences.get(this, Preferences.RIDE_HOURLY_AFTER_COMPLETED), currentDateandTime
            )
            val text = String.format(
                Locale.getDefault(), "%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60,
                TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
            )
            tvFreeWaitingTime.text = text
            if (text == "00.00") {
                relPaidWaitingTime.visibility = View.VISIBLE
                relWaitingTime.visibility = View.GONE
                vvFreeTimer.visibility = View.GONE
                vvPaidTimer.visibility = View.VISIBLE
            }
        }
    }

    fun startTimerForLookingDriver() {
        Log.e("startTimerForLookingDriver===", "calling")
        progressLine.max = 40
        timerDriver = Timer()
        driverTimerTaskETA = object : TimerTask() {
            override fun run() {
                sessionTimer--
                progressLine.progress = sessionTimer
                if (sessionTimer < 0) {
                    callCancelRequest("TIMER_END")
                    cancelDriverTimer()
                    runOnUiThread {
                        if (!isFinishing) dialogLookingDriverTimeout()
                    }
                }
            }
        }
        timerDriver?.scheduleAtFixedRate(driverTimerTaskETA, 1000, 1000)
    }

    fun cancelDriverTimer() {
        timerDriver?.cancel()
        timerDriver?.purge()
        timerDriver = null
        driverTimerTaskETA?.cancel()
        driverTimerTaskETA = null
    }

    // ========== Dialog Methods ==========
    private fun dialogCancelRide(hasCharge: Boolean) {
        cancelETATime()
        val chargeMessage = if (hasCharge) {
            val cancelAmount = Preferences.get(this, Preferences.CANCELATION_AMOUNT)
            val cancelTime = Preferences.get(this, Preferences.CANCELATION_TIME)
            "Cancellation charge of $cancelAmount SAR will be applied, if you cancel after $cancelTime minutes."
        } else {
            getString(R.string.you_might_have_to_wait_longer_if_you_cancel)
        }
        cancelRideHelper.show(isRoR, chargeMessage)
    }

    private fun dialogLookingDriverTimeout() {
        val dialog = Dialog(this).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCancelable(false)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setContentView(R.layout.dialog_timeout)
        }
        val brnCancel = dialog.findViewById<TextView>(R.id.brnCancel)
        brnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()

        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, HomeActivityNew::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            finish()
        }, 2500)
    }

    fun openUpdateFareDialog(message: String, rideId: Int, fare: String) {
        dialogOffer = Dialog(this, R.style.Theme_DialogKeyboard).apply {
            setCancelable(true)
            setCanceledOnTouchOutside(true)
            setContentView(R.layout.dialog_fare_request)
        }
        val params = window?.attributes
        params?.width = WindowManager.LayoutParams.MATCH_PARENT
        params?.height = WindowManager.LayoutParams.MATCH_PARENT
        params?.gravity = Gravity.CENTER
        window?.attributes = params
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)

        val tvUpdateFareMsg = dialogOffer!!.findViewById<TextView>(R.id.tvUpdateFareMsg)
        tvUpdateFareMsg.text = message
        val btnDeclined = dialogOffer!!.findViewById<TextView>(R.id.btnDeclined)
        val btnAccept = dialogOffer!!.findViewById<TextView>(R.id.btnAccept)

        btnDeclined.setOnClickListener {
            callDeclinedUpdatedFareRide(rideId.toLong(), fare, dialogOffer!!)
        }
        btnAccept.setOnClickListener {
            callAcceptUpdatedFareRide(rideId.toLong(), fare, dialogOffer!!)
        }

        dialogOffer?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogOffer?.show()
    }

    fun callAcceptUpdatedFareRide(rideId: Long, fare: String, mDialog: Dialog) {
        if (!MyApplication.getInstance().isOnline) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@ArrvingDriverActivity, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("login_type", "0")
                put("latitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE))
                put("current_latitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE))
                put("current_longitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE))
                put("fare", fare)
                put("engagement_id", rideId.toString())
            }
            HomeUtil().putDefaultParams(params)
            apiInterface.acceptUpdatedFare(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        val flag = jObj.getInt("flag")
                        if (flag == 200) {
                            mDialog.dismiss()
                            textViewPayAmount.text = "${lastEngagementInfo?.currency}$fare"
                            tvRemainingMessage.text = lastEngagementInfo?.payment_description
                        } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal) {
                            if (!isDialodShow()) somethingWentWrongDialog()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                            Utils.logoutUser(this@ArrvingDriverActivity, this@ArrvingDriverActivity)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    if (!isDialodShow()) somethingWentWrongDialog()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun callDeclinedUpdatedFareRide(rideId: Long, fare: String, mDialog: Dialog) {
        if (!MyApplication.getInstance().isOnline) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@ArrvingDriverActivity, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("login_type", "0")
                put("latitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE))
                put("current_latitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE))
                put("current_longitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE))
                put("fare", fare)
                put("engagement_id", rideId.toString())
            }
            HomeUtil().putDefaultParams(params)
            apiInterface.declinedUpdatedFare(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        val flag = jObj.getInt("flag")
                        if (flag == 200) {
                            mDialog.dismiss()
                            mDialog.cancel()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                            Utils.logoutUser(this@ArrvingDriverActivity, this@ArrvingDriverActivity)
                        } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal) {
                            if (!isDialodShow()) somethingWentWrongDialog()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    if (!isDialodShow()) somethingWentWrongDialog()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openUpdateFareDialog() {
        bottomSheetDialog = BottomSheetDialog(this).apply {
            setContentView(R.layout.offer_fare_bottom_sheet_dialog_layout)
            setCancelable(false)
            window?.setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
            )
        }
        val btnBack = bottomSheetDialog!!.findViewById<TextView>(R.id.btnBack)
        val buttonConfirmRequest = bottomSheetDialog!!.findViewById<TextView>(R.id.buttonConfirmRequest)
        val tvLoading = bottomSheetDialog!!.findViewById<TextView>(R.id.tvLoading)
        val tvCurrency = bottomSheetDialog!!.findViewById<TextView>(R.id.tvCurrency)
        val lblRecemeded = bottomSheetDialog!!.findViewById<TextView>(R.id.lblRecemeded)
        val lblOfferReason = bottomSheetDialog!!.findViewById<TextView>(R.id.lblOfferReason)
        val cancelBtn = bottomSheetDialog!!.findViewById<ImageView>(R.id.cancel_button)
        val llOfferPrice = bottomSheetDialog!!.findViewById<LinearLayout>(R.id.llOfferPrice)
        val etOfferPrice = bottomSheetDialog!!.findViewById<EditText>(R.id.etOfferPrice)
        etOfferPrice?.requestFocus()
        val txtfare = bottomSheetDialog!!.findViewById<TextView>(R.id.txtfare)
        txtfare?.text = getString(R.string.update_fare)
        tvCurrency?.text = lastEngagementInfo?.currency

        bottomSheetDialog?.show()
        bottomSheetDialog?.behavior?.isDraggable = false
        bottomSheetDialog?.behavior?.maxHeight = 600 * 3

        llOfferPrice?.setOnClickListener {
            com.inride.client.Utils.Utils.showSoftKeyboard(this, etOfferPrice)
            val enteredFare = etOfferPrice?.text.toString().toDoubleOrNull() ?: 0.0
            if (enteredFare != 0.0) {
                etOfferPrice?.requestFocus()
            }
        }

        cancelBtn?.setOnClickListener {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(btnBack?.windowToken, InputMethodManager.RESULT_UNCHANGED_SHOWN)
            bottomSheetDialog?.dismiss()
        }

        buttonConfirmRequest?.setOnClickListener {
            val text = etOfferPrice?.text.toString()
            if (text.isNotEmpty()) {
                val enteredFare = text.toDoubleOrNull() ?: 0.0
                if (enteredFare != 0.0) {
                    val rideFare = lastEngagementInfo?.final_settled_fare?.toDoubleOrNull() ?: 0.0
                    if (rideFare < enteredFare) {
                        updateOfferFareByCustomer(enteredFare.toString())
                    } else {
                        Toast.makeText(this, "Amount should be greater than ride fare", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // ========== Navigation and Utilities ==========
    private fun redirectToHome(type: String = "") {
        val intent = Intent(this, HomeActivityNew::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
        finish()
    }

    fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            runOnUiThread {
                val intent = Intent(this, SessionExpiredActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun notificationManager(context: Context, title: String, message: String) {
        try {
            val `when` = System.currentTimeMillis()
            val notificationManager = GCMIntentService.getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT)

            val notificationIntent = if (Preferences.get(context, Preferences.ACCESS_TOKEN).isNotEmpty()) {
                Intent(context, SplashScreenActivity::class.java)
            } else {
                Intent(context, ChooseLoginActivityNew::class.java)
            }
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)

            val builder = NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT).apply {
                setAutoCancel(true)
                setContentTitle(title)
                setStyle(NotificationCompat.BigTextStyle().bigText(message))
                setContentText(message)
                setTicker(message)
                setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT)
                setWhen(`when`)
                setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
                setSmallIcon(R.mipmap.new_notification_ic)
                setContentIntent(intent)
                if (Build.VERSION.SDK_INT >= 16) {
                    priority = Notification.COLOR_DEFAULT
                }
            }
            val notification = builder.build()

            if (MyApplication.appMinimized) {
                notificationManager?.notify(2090, notification)
            } else {
                if (MyApplication.appActivity != "com.inride.client.activity.ArrvingDriverActivity") {
                    notificationManager?.notify(1, notification)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addTextToTextView(strTemp: String) {
        if (::tvLogs.isInitialized) {
            runOnUiThread {
                val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val currentDateandTime = sdf.format(Date())
                tvLogs.append("$currentDateandTime ~ $strTemp\n**********************\n")
                scView.post {
                    scView.fullScroll(View.FOCUS_DOWN)
                }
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

    fun getCurretDateAndTimeForRide(scheduleDate: String): Long {
        val currentdate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        val endDate = getFormattedCurrentDateTime(cdate)
        val startDate = getFormattedDateTime(scheduleDate)

        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return try {
            val d1 = sdf.parse(startDate)
            val d2 = sdf.parse(endDate)
            val differenceInTime = d2!!.time - d1!!.time
            val differenceInMinutes = (differenceInTime / (1000 * 60)) % 60
            differenceInDays = (differenceInTime / (1000 * 60 * 60 * 24)) % 365
            differenceInMinutes
        } catch (e: ParseException) {
            e.printStackTrace()
            0
        }
    }

    fun setPeekHeight() {
        Handler(Looper.getMainLooper()).postDelayed({
            totalSlidingHgt = slidingLayoutAssigning.measuredHeight
            llPaymentLayoutHgt = when (currentStatus) {
                EngagementStatus.ACCEPTED.ordinal, EngagementStatus.ARRIVED.ordinal -> {
                    llPaymentMethod.measuredHeight + llCancelRide.measuredHeight + (vvBaseLine2.measuredHeight * 16)
                }
                else -> {
                    llPaymentMethod.measuredHeight + llCancelRide.measuredHeight + (vvBaseLine2.measuredHeight * 14)
                }
            }
        }, 1000)
    }

    fun EmergencyAlertAPI() {
        if (!MyApplication.getInstance().isOnline) return
        try {
            pdLoadingSafety.visibility = View.VISIBLE
            tvCallSafety.visibility = View.GONE

            val params = HashMap<String, String>().apply {
                put(Constants.KEY_ACCESS_TOKEN, Preferences.get(this@ArrvingDriverActivity, Preferences.ACCESS_TOKEN))
                put(Constants.KEY_ENGAGEMENT_ID, engagementID)
                put("product_type", "1")
                put("latitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE))
                put("client_id", "EEBUOvQq7RRJBxJm")
            }
            HomeUtil.addDefaultParams(params)

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.emergencyAlert(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    pdLoadingSafety.visibility = View.GONE
                    tvCallSafety.visibility = View.VISIBLE
                    try {
                        val jObj = JSONObject(response.body().toString())
                        if (jObj.has("flag")) {
                            val flag = jObj.getInt("flag")
                            if (ApiResponseFlags.ACTION_RIDE.ordinal == flag) {
                                tvMesageSafety.visibility = View.VISIBLE
                                tvMesageSafety.text = getString(R.string.operation_team_call)
                                Preferences.save(this@ArrvingDriverActivity, Preferences.KEY_EMERGENCY, "1")
                                Handler(Looper.getMainLooper()).postDelayed({
                                    tvMesageSafety.text = getString(R.string.everything_is_ok_i_don_t_need_help)
                                    tvCallSafety.visibility = View.GONE
                                    tvDisableSafety.visibility = View.VISIBLE
                                    slidingLayoutAssigning.visibility = View.VISIBLE
                                    bottomSheetBehavior.isDraggable = true
                                    slidingLayoutSafty.visibility = View.GONE
                                    backgroundTransparent_second.visibility = View.GONE
                                }, 2000)
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                                Utils.logoutUser(this@ArrvingDriverActivity, this@ArrvingDriverActivity)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    pdLoadingSafety.visibility = View.GONE
                    tvCallSafety.visibility = View.VISIBLE
                    t.printStackTrace()
                    Toast.makeText(this@ArrvingDriverActivity, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            pdLoadingSafety.visibility = View.GONE
            tvCallSafety.visibility = View.VISIBLE
            e.printStackTrace()
        }
    }

    fun EmergencyAlertDisableAPI() {
        if (!MyApplication.getInstance().isOnline) return
        try {
            pdLoadingSafety.visibility = View.VISIBLE
            tvDisableSafety.visibility = View.GONE

            val params = HashMap<String, String>().apply {
                put(Constants.KEY_ACCESS_TOKEN, Preferences.get(this@ArrvingDriverActivity, Preferences.ACCESS_TOKEN))
                put(Constants.KEY_ENGAGEMENT_ID, engagementID)
                put("product_type", "1")
                put("latitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE))
                put("client_id", "EEBUOvQq7RRJBxJm")
            }
            HomeUtil.addDefaultParams(params)

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.emergencyAlertDisable(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    pdLoadingSafety.visibility = View.GONE
                    tvDisableSafety.visibility = View.VISIBLE
                    try {
                        val jObj = JSONObject(response.body().toString())
                        if (jObj.has("flag")) {
                            val flag = jObj.getInt("flag")
                            if (ApiResponseFlags.ACTION_RIDE.ordinal == flag) {
                                Preferences.save(this@ArrvingDriverActivity, Preferences.KEY_EMERGENCY, "0")
                                slidingLayoutAssigning.visibility = View.VISIBLE
                                bottomSheetBehavior.isDraggable = true
                                slidingLayoutSafty.visibility = View.GONE
                                backgroundTransparent_second.visibility = View.GONE
                                tvMesageSafety.text = ""
                                tvCallSafety.visibility = View.VISIBLE
                                tvDisableSafety.visibility = View.GONE
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                                Utils.logoutUser(this@ArrvingDriverActivity, this@ArrvingDriverActivity)
                            } else {
                                pdLoading.visibility = View.GONE
                                cancel_button_emergency.visibility = View.VISIBLE
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        pdLoading.visibility = View.GONE
                        cancel_button_emergency.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    pdLoadingSafety.visibility = View.GONE
                    tvDisableSafety.visibility = View.VISIBLE
                    pdLoading.visibility = View.GONE
                    cancel_button_emergency.visibility = View.VISIBLE
                    Toast.makeText(this@ArrvingDriverActivity, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            pdLoadingSafety.visibility = View.GONE
            tvDisableSafety.visibility = View.VISIBLE
            e.printStackTrace()
        }
    }

    fun callCancelRequest(mType: String) {
        if (!MyApplication.getInstance().isOnline) return
        try {
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
            val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
            val params = HashMap<String, String>().apply {
                put("access_token", Preferences.get(this@ArrvingDriverActivity, Preferences.ACCESS_TOKEN))
                put("os_version", MyApplication.getInstance().osVersion())
                put("latitude", lat)
                put("longitude", longt)
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("login_type", "0")
                put("session_id", sessionid)
                put("cancellation_reasons", "changed the plan")
            }
            HomeUtil().putDefaultParams(params)

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.cancleRequestBid(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    Preferences.save(this@ArrvingDriverActivity, Preferences.LAST_SESSION_DATA, "")
                    try {
                        if (response?.body() != null) {
                            val jObj = JSONObject(response.body().toString())
                            val flag = jObj.getInt("flag")
                            if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                                Utils.logoutUser(this@ArrvingDriverActivity, this@ArrvingDriverActivity)
                            } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal) {
                                if (!isDialodShow()) somethingWentWrongDialog()
                            } else {
                                if (mType == "BUTTON_CLICK") {
                                    val intent = Intent(this@ArrvingDriverActivity, HomeActivityNew::class.java).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    if (!isDialodShow()) somethingWentWrongDialog()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateOfferFareByCustomer(fare: String) {
        if (!MyApplication.getInstance().isOnline) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@ArrvingDriverActivity, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("login_type", "0")
                put("latitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE))
                put("current_latitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LATITUDE))
                put("current_longitude", Preferences.get(this@ArrvingDriverActivity, Preferences.KEY_LONGITUDE))
                put("fare", fare)
                put("engagement_id", engagementID)
            }
            HomeUtil().putDefaultParams(params)
            apiInterface.updatedMyFare(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        val flag = jObj.getInt("flag")
                        if (flag == 200) {
                            messagge.text = jObj.getString("message")
                            if (llNoRegionFound.visibility != View.VISIBLE) {
                                llNoRegionFound.visibility = View.VISIBLE
                                llNoRegionFound.postDelayed({ llNoRegionFound.visibility = View.GONE }, 3000)
                            }
                            bottomSheetDialog?.dismiss()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                            Utils.logoutUser(this@ArrvingDriverActivity, this@ArrvingDriverActivity)
                        } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal) {
                            if (!isDialodShow()) somethingWentWrongDialog()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    addTextToTextView("API PARAMS UpdateCustomer -${t.message}")
                    if (!isDialodShow()) somethingWentWrongDialog()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getFormattedDateTime(scheduleDateTime: String): String {
        val date = DateOperations.parseDateChange(scheduleDateTime)
        return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
    }

    private fun getFormattedCurrentDateTime(scheduleDateTime: String): String {
        val date = DateOperations.CurrentDateChange(scheduleDateTime)
        return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
    }

    // ========== Lifecycle: onStart ==========
    override fun onStart() {
        super.onStart()
        EventBus.getDefault().register(this)
    }

    // ========== Lifecycle: onResume ==========
    override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION.socketManager.connectSocket(this)
        MyApplication.REF_SMART_APPLICATION.socketRequestManager.connectSocket(this)
        changeScreenAsPerRideStatus()
        callApiLoginAccessToken(this, "")
    }

    // ========== Lifecycle: onPause ==========
    override fun onPause() {
        super.onPause()
        MyApplication.REF_SMART_APPLICATION.socketRequestManager.disconnectSocket()
    }

    // ========== Lifecycle: onDestroy ==========
    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        cancelETATime()
        MyApplication.REF_SMART_APPLICATION.socketManager.disconnectSocket()
    }

    // ========== onActivityResult ==========
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101) {
            if (data != null) {
                islocationUpdate = true
                val sds = data.getStringExtra("loc")
                destinationLatitude = data.getStringExtra("drop_lat")?.toDoubleOrNull() ?: 0.0
                destinationLongitude = data.getStringExtra("drop_long")?.toDoubleOrNull() ?: 0.0
                tvDropLoc.text = sds
                callApiLoginAccessToken(this, "")
            }
        }
    }

    // ========== onBackPressed ==========
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val startMain = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(startMain)
        finishAffinity()
    }

    // ========== Location Callbacks ==========
    override fun onLocationChanged(location: Location) {
        Log.e("GettingCurrentLocation", "${location.latitude}")
        Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
        Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
    }

    override fun onProviderDisabled(provider: String) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {}
    override fun onGpsStatusChanged(event: Int) {}
}
