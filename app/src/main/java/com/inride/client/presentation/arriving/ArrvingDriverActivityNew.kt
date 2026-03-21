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
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.view.ViewTreeObserver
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
import androidx.recyclerview.widget.LinearLayoutManager
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.OnCameraIdleListener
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
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.google.maps.android.PolyUtil
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.Preferences.clearPreference
import com.inride.client.core.common.Preferences.get
import com.inride.client.core.common.Preferences.getBool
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
import com.inride.client.core.util.MyApplication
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
import com.inride.client.core.util.Utils.openCallIntent
import com.inride.client.core.util.Utils.parseDateToyyyMMdd
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.EventCurrentLocation
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.RequestETAModel
import com.inride.client.domain.models.verifyOTP.Datum
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.domain.models.verifyOTP.UserCurrentStatus
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.home.movecar.AnimationCarUtils
import com.inride.client.presentation.activity.CallActivity
import com.inride.client.presentation.activity.ChatActivity
import com.inride.client.presentation.activity.SessionExpiredActivityNew
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.auth.splash.SplashScreenActivityNew
import com.inride.client.presentation.changelocation.ChangeDropLocationActivityNew
import com.inride.client.presentation.composables.DialogBridge
import com.inride.client.presentation.composables.DialogBridge.OfferFareCallback
import com.inride.client.presentation.composables.DialogBridge.showFareRequestDialogReturning
import com.inride.client.presentation.composables.DialogBridge.showTimeoutDialog
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.home.helper.CancelRideHelper
import com.inride.client.presentation.home.helper.MarkerHelper
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.squareup.picasso.Picasso
import de.hdodenhof.circleimageview.CircleImageView
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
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
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.inride.client.presentation.arriving.model.*
import com.inride.client.presentation.arriving.ui.ArrivingDriverCard
import com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ArrvingDriverActivityNew : BaseActivity(), OnMapReadyCallback, IBaseLocationListener {
    var mContext: Context = this
    private var mMap: GoogleMap? = null

    // ─── MVVM ViewModel ─────────────────────────────────────────────────
    private val viewModel: ArrivingDriverViewModel by viewModels()
    var sourceLatitude: Double = 0.0
    var destinationLatitude: Double = 0.0
    var sourceLongitude: Double = 0.0
    var destinationLongitude: Double = 0.0
    var timeDifference: Int = 0
    var difference_In_Days: Long = 0
    var driverLatitude: Double = 0.0
    var driverLongitude: Double = 0.0
    var rorLatitude: Double = 0.0
    var rorLongitude: Double = 0.0

    var pathToDropLocationPolylineOptions: PolylineOptions? = null
    var pathToDropLocationPolyline: Polyline? = null
    var screenHeight: Int = 0

    var llNoRegionFound: RelativeLayout? = null
    var messagge: TextView? = null
    var vvCouponCode: View? = null
    var relativeLayoutInRideCoupon: RelativeLayout? = null
    var textViewInRidePromoName: TextView? = null
    var tvTest: TextView? = null
    var textViewInRideState: TextView? = null
    var textViewInRideDriverCarNumber: TextView? = null
    var textViewInRideDriverName: TextView? = null
    var llDriverImage: LinearLayout? = null
    var buttonCallDriver: RelativeLayout? = null
    var llCancelRide: RelativeLayout? = null
    var backgroundTransparent: RelativeLayout? = null
    var backgroundTransparent_second: RelativeLayout? = null


    var lblVehiclePlate: TextView? = null
    var lblVehicle_Model: TextView? = null
    var lblVehicleColor: TextView? = null
    var tvPickup2: TextView? = null
    var tvDropLoc: TextView? = null
    var textViewPayAmount: TextView? = null
    var tvRemainingMessage: TextView? = null

    var imageViewInRideDriver: CircleImageView? = null
    var driverNumber: String? = ""
    var engagementID: String = ""
    var shareEncyryptedId: String = ""
    var driverID: String = ""
    var currentStatus: Int = 0
    var isRoR: Boolean = false
    private var cancelRideHelper: CancelRideHelper? = null
    var driverLocationMarker: Marker? = null
    var lastEngagementInfo: LastEngagementInfo? = null
    var userCurrentStatus: UserCurrentStatus? = null
    var userimage: String? = ""
    var carImageIcon: Bitmap? = null
    var driverName: String? = ""
    var driverCarPlate: String? = ""
    var driverETA: Int = 0
    var btnCurrentPolyline: ImageView? = null
    var vvBaseLine4: View? = null
    var mapFragment: SupportMapFragment? = null
    var slidingLayoutAssigning: ConstraintLayout? = null
    var slidingLayoutSafty: ConstraintLayout? = null
    var slidingLayoutEmegrency: ConstraintLayout? = null
    var bottomSheetBehaviorCallEmergency: BottomSheetBehavior<*>? = null
    var bottomSheetBehavior: BottomSheetBehavior<*>? = null
    var cancel_button: ImageView? = null
    var cancel_button_emergency: ImageView? = null
    var llPaymentMethod: RelativeLayout? = null
    var vvBaseLine2: View? = null
    var tvCallSafety: TextView? = null
    var tvDisableSafety: TextView? = null
    var tvMesageSafety: TextView? = null

    var totalSlidinghgt: Int = 0
    var llPaymentLayoutHgt: Int = 0
    var sos_pdLoadingDisable: ProgressBar? = null
    var txt_call_number: TextView? = null
    var Time_toReac: String = "0"

    var llDropLocationFinal: RelativeLayout? = null
    var rrUpdateFare: RelativeLayout? = null
    var relDriverFinishAnother: RelativeLayout? = null
    var moveCarInitialSource: LatLng? = null
    var moveCarCurrentSource: LatLng? = null
    var moveCarDestination: LatLng? = null
    var ll_Chat: LinearLayout? = null
    var buttonSafty: LinearLayout? = null
    var scView: ScrollView? = null
    var tvLogs: TextView? = null
    var lottiChat: LottieAnimationView? = null

    var fromUpdatefare: Boolean = false
    var buttonInrideAudio: LinearLayout? = null
    var islocationUpdate: Boolean = false
    var nestedscroll: NestedScrollView? = null
    var pdLoadingAnimation: LottieAnimationView? = null
    var pdLoading: LottieAnimationView? = null
    var pdLoadingSafety: ProgressBar? = null

    var rr_emergencyAssist: RelativeLayout? = null
    var rr_shareDetailsRide: RelativeLayout? = null
    var btnPhoneEmergency: RelativeLayout? = null

    var txt_rideAddress: TextView? = null
    var car_details_txt: TextView? = null
    var imgChat: ImageView? = null

    var rr_card_one: RelativeLayout? = null
    var rr_card_two_looking: LinearLayout? = null
    var progressLine: ProgressBar? = null
    var tvCancelRide: TextView? = null
    var sessionid: String = ""
    var sessionTimer: Int = 40

    var relCustomerWarningMessage: RelativeLayout? = null
    var tvCustomerWarning: TextView? = null

    var relPaidWaitingTime: RelativeLayout? = null
    var tvPaidWaitingTime: TextView? = null
    var vvPaidTimer: View? = null

    var tvLblFreeTime: TextView? = null
    var tvLblPaidTime: TextView? = null

    var relWaitingTime: RelativeLayout? = null
    var tvFreeWaitingTime: TextView? = null
    var vvFreeTimer: View? = null

    var cardCompanyInfo: CardView? = null
    var tvTaxiCompany: TextView? = null
    var tvLicenseNo: TextView? = null
    var tvCompanyRating: TextView? = null


    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val displayMetrics = DisplayMetrics()
        windowManager.getDefaultDisplay().getMetrics(displayMetrics)
        setContentView(R.layout.activity_request_final)
        screenHeight = displayMetrics.heightPixels
        cancelRideHelper = CancelRideHelper(this)
        val _mLayoutManager = LinearLayoutManager(getApplicationContext())
        mapFragment = getSupportFragmentManager()
            .findFragmentById(R.id.googleMap) as SupportMapFragment?
        Log.e("BEEANIIIII", "dsdsds")

        FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener(object : OnCompleteListener<String?> {
                override fun onComplete(task: Task<String?>) {
                    if (task.isSuccessful()) {
                        if (task.isComplete()) {
                            Log.e(
                                "DeviceToken===",
                                "onComplete: new Token got: " + task.getResult()
                            )
                            Preferences.save(
                                mContext,
                                Preferences.KEY_DEVICE_TOKEN,
                                task.getResult()!!
                            )
                        }
                    }
                }
            })
        tvCompanyRating = findViewById<TextView>(R.id.tvCompanyRating)
        tvLicenseNo = findViewById<TextView>(R.id.tvLicenseNo)
        tvTaxiCompany = findViewById<TextView>(R.id.tvTaxiCompany)
        cardCompanyInfo = findViewById<CardView>(R.id.cardCompanyInfo)
        txt_rideAddress = findViewById<TextView?>(R.id.txt_rideAddress)
        car_details_txt = findViewById<TextView?>(R.id.car_details_txt)
        btnPhoneEmergency = findViewById<RelativeLayout>(R.id.btnPhoneEmergency)
        imgChat = findViewById<ImageView>(R.id.imgChat)
        lottiChat = findViewById<LottieAnimationView>(R.id.lottiChat)
        scView = findViewById<ScrollView>(R.id.scView)
        relCustomerWarningMessage = findViewById<RelativeLayout>(R.id.relCustomerWarningMessage)
        tvCustomerWarning = findViewById<TextView>(R.id.tvCustomerWarning)

        relPaidWaitingTime = findViewById<RelativeLayout>(R.id.relPaidWaitingTime)
        tvPaidWaitingTime = findViewById<TextView>(R.id.tvPaidWaitingTime)
        vvPaidTimer = findViewById<View>(R.id.vvPaidTimer)
        tvLblFreeTime = findViewById<TextView>(R.id.tvLblFreeTime)
        tvLblPaidTime = findViewById<TextView>(R.id.tvLblPaidTime)


        relWaitingTime = findViewById<RelativeLayout>(R.id.relWaitingTime)
        tvFreeWaitingTime = findViewById<TextView>(R.id.tvFreeWaitingTime)
        vvFreeTimer = findViewById<View>(R.id.vvFreeTimer)

        tvCallSafety = findViewById<TextView>(R.id.tvCallSafety)
        tvDisableSafety = findViewById<TextView>(R.id.tvDisableSafety)
        tvMesageSafety = findViewById<TextView>(R.id.tvMesageSafety)

        tvLogs = findViewById<TextView?>(R.id.tvLogs)
        tvCancelRide = findViewById<TextView>(R.id.tvCancelRide)
        rr_shareDetailsRide = findViewById<RelativeLayout>(R.id.rr_shareDetailsRide)
        rr_card_one = findViewById<RelativeLayout>(R.id.rr_card_one)
        rr_card_two_looking = findViewById<LinearLayout>(R.id.rr_card_two_looking)
        progressLine = findViewById<ProgressBar>(R.id.progressLine)
        buttonInrideAudio = findViewById<LinearLayout>(R.id.buttonInrideAudio)
        rr_emergencyAssist = findViewById<RelativeLayout>(R.id.rr_emergencyAssist)
        textViewPayAmount = findViewById<TextView>(R.id.tv_PayAmount)
        tvRemainingMessage = findViewById<TextView>(R.id.tvRemainingMessage)
        tvDropLoc = findViewById<TextView>(R.id.tvDropLoc)
        val typeface = ResourcesCompat.getFont(context, R.font.poppins_regular)
        tvDropLoc!!.setTypeface(typeface)
        tvPickup2 = findViewById<TextView>(R.id.tvPickup2)
        lblVehiclePlate = findViewById<TextView>(R.id.lblVehiclePlate)
        lblVehicle_Model = findViewById<TextView>(R.id.lblVehicle_Model)
        lblVehicleColor = findViewById<TextView>(R.id.lblVehicleColor)
        sos_pdLoadingDisable = findViewById<ProgressBar?>(R.id.sos_pdLoadingDisable)
        pdLoadingSafety = findViewById<ProgressBar>(R.id.pdLoadingSafety)
        txt_call_number = findViewById<TextView?>(R.id.txt_call_number)
        vvBaseLine2 = findViewById<View>(R.id.vvBaseLine2)
        buttonSafty = findViewById<LinearLayout>(R.id.buttonSafty)
        slidingLayoutAssigning = findViewById<ConstraintLayout>(R.id.slidingLayoutAssigning)
        slidingLayoutSafty = findViewById<ConstraintLayout>(R.id.slidingLayoutSafty)
        slidingLayoutEmegrency = findViewById<ConstraintLayout>(R.id.slidingLayoutEmegrency)
        bottomSheetBehaviorCallEmergency =
            BottomSheetBehavior.from<ConstraintLayout?>(slidingLayoutEmegrency!!)
        bottomSheetBehavior = BottomSheetBehavior.from<ConstraintLayout?>(slidingLayoutAssigning!!)
        btnCurrentPolyline = findViewById<ImageView>(R.id.btnCurrentPolyline)
        cancel_button = findViewById<ImageView>(R.id.cancel_button_safty)
        cancel_button_emergency = findViewById<ImageView>(R.id.cancel_button_emergency)
        vvCouponCode = findViewById<View>(R.id.vvCouponCode)
        relativeLayoutInRideCoupon = findViewById<RelativeLayout>(R.id.relativeLayoutInRideCoupon)
        llNoRegionFound = findViewById<RelativeLayout>(R.id.llNoRegionFound)
        messagge = findViewById<TextView>(R.id.messagge)
        textViewInRidePromoName = findViewById<TextView>(R.id.textViewInRidePromoName)
        tvTest = findViewById<TextView>(R.id.tvTest)
        textViewInRideState = findViewById<TextView>(R.id.textViewInRideState)
        textViewInRideDriverCarNumber = findViewById<TextView>(R.id.textViewInRideDriverCarNumber)
        textViewInRideDriverName = findViewById<TextView>(R.id.textViewInRideDriverName)
        buttonCallDriver = findViewById<RelativeLayout>(R.id.buttonCallDriver)
        llDriverImage = findViewById<LinearLayout?>(R.id.llDriverImage)
        llCancelRide = findViewById<RelativeLayout>(R.id.llCancelRide)
        backgroundTransparent = findViewById<RelativeLayout>(R.id.backgroundTransparent)
        backgroundTransparent_second =
            findViewById<RelativeLayout>(R.id.backgroundTransparent_second)
        // vvBaseLine4 = findViewById(R.id.vvBaseLine4);
        imageViewInRideDriver = findViewById<CircleImageView?>(R.id.imageViewInRideDriver)
        llPaymentMethod = findViewById<RelativeLayout>(R.id.llPaymentMethod)
        llDropLocationFinal = findViewById<RelativeLayout>(R.id.llDropLocationFinal)
        rrUpdateFare = findViewById<RelativeLayout>(R.id.rrUpdateFare)
        relDriverFinishAnother = findViewById<RelativeLayout>(R.id.relDriverFinishAnother)
        nestedscroll = findViewById<NestedScrollView>(R.id.nestedscroll)
        ll_Chat = findViewById<LinearLayout>(R.id.ll_Chat)
        nestedscroll = findViewById<NestedScrollView>(R.id.nestedscroll)
        pdLoadingAnimation = findViewById<LottieAnimationView>(R.id.pdLoadingAnimation)
        pdLoading = findViewById<LottieAnimationView>(R.id.pdLoading)

        if (get(mContext, Preferences.LAST_SESSION_DATA) != "") {
            callApiLoginAccessToken(mContext, "")
        }

        bottomSheetBehavior!!.setState(BottomSheetBehavior.STATE_EXPANDED)
        nestedscroll!!.setOnScrollChangeListener(object : NestedScrollView.OnScrollChangeListener {
            override fun onScrollChange(
                v: NestedScrollView,
                scrollX: Int,
                scrollY: Int,
                oldScrollX: Int,
                oldScrollY: Int
            ) {
                if (v.getChildAt(0).getBottom() <= (nestedscroll!!.getHeight() + scrollY)) {
                    pdLoadingAnimation!!.setVisibility(View.GONE)
                }
            }
        })


        rrUpdateFare!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                bottomSheetBehavior!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                nestedscroll!!.scrollTo(0, 0)
                openUpdateFareDialog()
            }
        })

        btnCurrentPolyline!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (driverLatitude != 0.0) {
                    val currentLocation = LatLng(driverLatitude, driverLongitude)

                    Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                        override fun run() {
                            mMap!!.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                    currentLocation,
                                    17.0f
                                ), 1000, null
                            )
                        }
                    }, 500)
                } else {
                    val currentLocation = LatLng(
                        get(mContext, Preferences.KEY_LATITUDE).toDouble(),
                        get(mContext, Preferences.KEY_LONGITUDE).toDouble()
                    )

                    Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                        override fun run() {
                            mMap!!.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                    currentLocation,
                                    17.0f
                                ), 1000, null
                            )
                        }
                    }, 500)

                    //mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation,17));
                }
            }
        })

        imgChat!!.setBackgroundResource(R.drawable.ic_chat_icon)

        buttonCallDriver!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                Utils.openCallIntent(this@ArrvingDriverActivityNew, driverNumber!!)
            }
        })
        btnPhoneEmergency!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                Utils.openCallIntent(this@ArrvingDriverActivityNew, driverNumber!!)
            }
        })

        llCancelRide!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (sessionid == "") {
                    val cancelTime = get(mContext, Preferences.CANCELATION_TIME)

                    if (!cancelTime.isEmpty() && (cancelTime != "null") && (cancelTime != "") && (cancelTime != "0")) {
                        val timeDifference =
                            getCurretDateAndTimeForRide(lastEngagementInfo!!.ride_accept_time!!)
                        val time = cancelTime.toInt()
                        if (difference_In_Days <= 0) {
                            if (timeDifference > time) {
                                dialogCancelRide(true)
                            } else {
                                dialogCancelRide(false)
                            }
                        } else {
                            dialogCancelRide(false)
                        }
                    } else {
                        dialogCancelRide(false)
                    }
                } else {
                    // Cancel Request
                    callCancelRequest("BUTTON_CLICK")
                }


                //  RideCancellationActivity
            }
        })

        Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
            override fun run() {
                vvBaseLine2!!.getViewTreeObserver()
                    .addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                        override fun onGlobalLayout() {
                            val locationInScreen = IntArray(2) // view's position in scrren
                            val _parentLocationInScreen =
                                IntArray(2) // parent view's position in screen

                            llPaymentMethod!!.getLocationOnScreen(locationInScreen)
                            llPaymentMethod!!.getViewTreeObserver()
                                .removeOnGlobalLayoutListener(this)
                            llPaymentMethod!!.getHeight()


                            Log.d("HomeBehaviour testest", llPaymentLayoutHgt.toString())
                        }
                    })
            }
        }, 400)

        llDropLocationFinal!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                islocationUpdate = false
                // Intent i = new Intentactivi(mContext, EditLocationSearchPickupPlaceActivity.class);
                val i = Intent(mContext, ChangeDropLocationActivityNew::class.java)
                i.putExtra("screen", "arrving")
                i.putExtra("engagement_id", engagementID)
                startActivityForResult(i, 101)
                // overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);
            }
        })

        bottomSheetBehaviorCallEmergency!!.setDraggable(false)
        bottomSheetBehaviorCallEmergency!!.setHideable(true)
        bottomSheetBehaviorCallEmergency!!.setState(BottomSheetBehavior.STATE_HIDDEN)
        slidingLayoutSafty!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
            }
        })

        buttonSafty!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                slidingLayoutAssigning!!.setVisibility(View.GONE)
                slidingLayoutSafty!!.setVisibility(View.VISIBLE)
            }
        })
        cancel_button!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                EmergencyAlertDisableAPI()
                slidingLayoutAssigning!!.setVisibility(View.VISIBLE)
                bottomSheetBehavior!!.setDraggable(true)
                slidingLayoutSafty!!.setVisibility(View.GONE)
                backgroundTransparent_second!!.setVisibility(View.GONE)
            }
        })

        rr_emergencyAssist!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                openCallIntent(this@ArrvingDriverActivityNew, "911")


                /* double lat = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                double longt = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
                Geocoder geocoder;
                geocoder = new Geocoder(mContext, Locale.getDefault());
                try {
                    List<Address> addresses;
                    addresses = geocoder.getFromLocation(lat, longt, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5
                    String address = addresses.get(0).getAddressLine(0);
                    txt_rideAddress.setText(address);

                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                car_details_txt.setText(lastEngagementInfo.getDriverCarNo()+"."+lastEngagementInfo.getVehicleName());
                slidingLayoutEmegrency.setVisibility(View.VISIBLE);
                bottomSheetBehaviorCallEmergency.setState(BottomSheetBehavior.STATE_EXPANDED);
                cancel_button_emergency.setVisibility(View.VISIBLE);*/
            }
        })
        slidingLayoutEmegrency!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
            }
        })
        rr_shareDetailsRide!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                try {
                    val url = get(mContext, Preferences.SharingUrl)
                    val shareIntent = Intent(Intent.ACTION_SEND)
                    shareIntent.setType("text/plain")
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "InRide")
                    shareIntent.putExtra(Intent.EXTRA_TEXT, url + shareEncyryptedId)
                    startActivity(Intent.createChooser(shareIntent, "choose one"))
                } catch (e: Exception) {
                    //e.toString();
                }
            }
        })

        tvCallSafety!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                EmergencyAlertAPI()
            }
        })

        tvDisableSafety!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                EmergencyAlertDisableAPI()
            }
        })


        cancel_button_emergency!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val KEY_EMERGENCY = get(mContext, Preferences.KEY_EMERGENCY)
                if (KEY_EMERGENCY == "0") {
                    bottomSheetBehaviorCallEmergency!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                    // slidingLayoutEmegrency.setVisibility(View.GONE);
                } else {
                    EmergencyAlertDisableAPI()
                }
            }
        })

        if (getIntent().getBooleanExtra("updateFare", false)) {
            try {
                val jObj = JSONObject(getIntent().getStringExtra("messageJson"))
                if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                        NotificationConstant.Companion.KEY_FLAG
                    ) == 304
                ) {
                    openUpdateFareDialog(
                        jObj.getString("message"),
                        jObj.getInt("ride_id"),
                        jObj.getString("fare")
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            try {
                if (getIntent().getStringExtra("messageJson") != null) {
                    val jObj = JSONObject(getIntent().getStringExtra("messageJson"))

                    if (get(mContext, Preferences.LAST_ENGAGEMENT_DATA) != "") {
                        val gson = GsonBuilder().create()
                        val lastEngagementInfo_forChat = gson.fromJson<LastEngagementInfo>(
                            get(
                                mContext,
                                Preferences.LAST_ENGAGEMENT_DATA
                            ), object : TypeToken<LastEngagementInfo?>() {
                            }.getType()
                        )

                        if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                                NotificationConstant.Companion.KEY_FLAG
                            ) == 600
                        ) {
                            lottiChat!!.setVisibility(View.VISIBLE)
                            Log.e("NIKHIL223", ": " + jObj.getString("rideId"))
                            Log.e("NIKHIL224", ": " + jObj.getString("receiverId"))
                            Log.e("NIKHIL225", ": " + jObj.getString("senderId"))

                            val `in` =
                                Intent(this@ArrvingDriverActivityNew, ChatActivity::class.java)
                            `in`.putExtra("engagementId", jObj.getString("rideId") + "")
                            `in`.putExtra("customerID", jObj.getString("receiverId") + "")
                            `in`.putExtra("DriverID", jObj.getString("senderId") + "")
                            `in`.putExtra("customerName", jObj.getString("sender_user_name") + "")
                            `in`.putExtra(
                                "vehicle_detail",
                                lastEngagementInfo_forChat.vehicleName + "." + lastEngagementInfo_forChat.driverCarNo
                            )
                            `in`.putExtra("userImage", lastEngagementInfo_forChat.userImage)
                            startActivity(`in`)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }


        slidingLayoutAssigning!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
            }
        })

        ll_Chat!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val `in` = Intent(this@ArrvingDriverActivityNew, ChatActivity::class.java)
                `in`.putExtra("engagementId", engagementID + "")
                `in`.putExtra("customerID", lastEngagementInfo!!.userId.toString() + "")
                `in`.putExtra("DriverID", lastEngagementInfo!!.driverId.toString() + "")
                `in`.putExtra("customerName", lastEngagementInfo!!.userName + "")
                `in`.putExtra(
                    "vehicle_detail",
                    lastEngagementInfo!!.vehicleName + "." + lastEngagementInfo!!.driverCarNo
                )
                `in`.putExtra("userImage", userimage)
                startActivity(`in`)
            }
        })


        if (bottomSheetBehavior!!.getState() == BottomSheetBehavior.STATE_EXPANDED) {
            backgroundTransparent!!.setAlpha(1f)
        } else if (bottomSheetBehavior!!.getState() == BottomSheetBehavior.STATE_COLLAPSED) {
            backgroundTransparent!!.animate().alpha(0f)
        }


        bottomSheetBehavior!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                if (slideOffset > 0.8) {
                } else if (slideOffset > 0.7) {
                    backgroundTransparent!!.setAlpha(1f)
                } else if (slideOffset > 0.6) {
                    backgroundTransparent!!.setAlpha(1f)

                    // backgroundTransparent.setAlpha(0.7f);
                } else if (slideOffset > 0.5) {
                    // backgroundTransparent.setAlpha(0.5f);
                } else if (slideOffset > 0.4) {
                    //  backgroundTransparent.setAlpha(0.3f);
                } else if (slideOffset > 0.2) {
                    //  backgroundTransparent.setAlpha(0.2f);
                } else if (slideOffset.toDouble() == 0.0) {
                    backgroundTransparent!!.animate().alpha(0f)
                }
            }
        })

        buttonInrideAudio!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (ContextCompat.checkSelfPermission(
                        this@ArrvingDriverActivityNew,
                        Manifest.permission.RECORD_AUDIO
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(
                        this@ArrvingDriverActivityNew, arrayOf<String>(
                            Manifest.permission.RECORD_AUDIO
                        ), 2
                    )
                } else {
                    val i = Intent(mContext, CallActivity::class.java)
                    driverName = lastEngagementInfo!!.userName
                    val driverImage = lastEngagementInfo!!.userImage
                    i.putExtra("callerName", driverName)
                    i.putExtra("callerImage", driverImage)
                    i.putExtra("callerID", driverID)
                    startActivity(i)
                }
            }
        })
    }

    fun getCurretDateAndTimeForRide(scheduleDate: String): Long {
        val currentdate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        val end_date: String = getFormattedCurrentDateTime(cdate)
        val start_date: String = getFormattedDateTime(scheduleDate)

        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        try {
            val d1 = sdf.parse(start_date)
            val d2 = sdf.parse(end_date)
            val difference_In_Time = d2!!.getTime() - d1!!.getTime()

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
            e.printStackTrace()
        }
        return 0
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101) {
            if (data != null) {
                islocationUpdate = true
                val sds = data.getStringExtra("loc")
                destinationLatitude = data.getStringExtra("drop_lat")!!.toDouble()
                destinationLongitude = data.getStringExtra("drop_long")!!.toDouble()
                tvDropLoc!!.setText(sds)
                callApiLoginAccessToken(this, "")
            }
        }
    }

    fun setPeekHeight() {
        Handler(Looper.getMainLooper()).postDelayed(Runnable {
            totalSlidinghgt = slidingLayoutAssigning!!.getMeasuredHeight()
            if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                llPaymentLayoutHgt =
                    llPaymentMethod!!.getMeasuredHeight() + llCancelRide!!.getMeasuredHeight() + (vvBaseLine2!!.getMeasuredHeight() * 16)
            } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                llPaymentLayoutHgt =
                    llPaymentMethod!!.getMeasuredHeight() + llCancelRide!!.getMeasuredHeight() + (vvBaseLine2!!.getMeasuredHeight() * 16)
            } else {
                llPaymentLayoutHgt =
                    llPaymentMethod!!.getMeasuredHeight() + llCancelRide!!.getMeasuredHeight() + (vvBaseLine2!!.getMeasuredHeight() * 14)
            }
            Log.d("HomeBehaviour FINAL", totalSlidinghgt.toString())
        }, 1000)
    }

    private val HOME_MARKER_ZINDEX = 2.0f

    fun generateImageToBitmap(markerUrl: String?) {
        Log.e("markerCreate", "2")
        if (!TextUtils.isEmpty(markerUrl)) {
            Log.e("markerCreate", "3")
            Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                override fun run() {
                    try {
                        Glide.with(mContext)
                            .asBitmap()
                            .load(markerUrl)
                            .into(object : CustomTarget<Bitmap?>(60, 114) {
                                override fun onResourceReady(
                                    resource11: Bitmap,
                                    transition: Transition<in Bitmap?>?
                                ) {
                                    Log.e("markerCreate", "310")
                                    carImageIcon = resource11
                                    Log.e("onResourceReady", "fsdfdsfds")
                                }

                                override fun onLoadCleared(placeholder: Drawable?) {
                                    Log.e("sdfdsfds", "fsdfdsfds")
                                    Log.e("markerCreate", "410")
                                }

                                override fun onLoadFailed(errorDrawable: Drawable?) {
                                    Log.e("sdfdsfds", "fsdfdsfds")
                                    Log.e("markerCreate", "EEEE")
                                    super.onLoadFailed(errorDrawable)
                                }
                            })
                    } catch (e: Exception) {
                        Log.e("markerCreate", "30")
                        Log.e("markerCreate", "6")
                        Log.v("asfwqeds", e.message!!)
                        e.printStackTrace()
                    }
                }
            }, 100)
        }
    }

    fun getAssignedDriverCarMarkerOptions(line: String, driverInfo: LatLng): Marker {
        Log.e("markerCreate", line)
        val markerOptions1 = MarkerOptions()

        markerOptions1.position(driverInfo)
        markerOptions1.anchor(0.5f, 0.5f)
        markerOptions1.zIndex(HOME_MARKER_ZINDEX)
        if (carImageIcon != null) {
            Log.e("markerCreateNew", "10777")
            markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(carImageIcon!!))
        } else {
            val bmp = BitmapFactory.decodeResource(
                mContext.getResources(),
                R.drawable.ic_car_marker
            )
            markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(bmp))
        }
        return mMap!!.addMarker(markerOptions1)!!
        // return driverInfo.addMarkerToMap(driverInfo.getMarkerUrl(), this, map, markerOptions1);
    }


    fun updateDriverCarMarkerOptions(b: Bitmap?) {
        Log.e("driverLatitude", driverLatitude.toString() + "")
        if (sourceLatitude != driverLatitude) {
            val markerOptions1 = MarkerOptions()
            val driverInfo = LatLng(driverLatitude, driverLongitude)
            markerOptions1.position(driverInfo)
            markerOptions1.anchor(0.5f, 0.5f)
            markerOptions1.zIndex(HOME_MARKER_ZINDEX)
            if (b != null) {
                Log.e("markerCreateNew", "updateDriverCarMarkerOptions2")
                markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(b))
            } else {
                val bmp = BitmapFactory.decodeResource(
                    mContext.getResources(),
                    R.drawable.ic_car_marker
                )
                markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(bmp))
            }

            Log.e("markerCreateSize", markersCustomers!!.size.toString() + "")

            if (markersCustomers.size > 0) {
                for (i in markersCustomers.indices) {
                    if (markersCustomers[i].getTag() != null && markersCustomers[i].getTag()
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
        mMap!!.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
        moveCarInitialSource = LatLng(sourceLatitude, sourceLongitude)
        moveCarDestination = LatLng(destinationLatitude, destinationLongitude)
        mMap!!.clear()



        mMap!!.setPadding(10, 0, 0, 200)
        mMap!!.getUiSettings().setRotateGesturesEnabled(false)

        val driverLatLng = LatLng(
            lastEngagementInfo!!.currentLocationLatitude ?: 0.0,
            lastEngagementInfo!!.currentLocationLongitude ?: 0.0
        )

        Log.e("markerCreateNew", currentStatus.toString() + "")

        if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
            filterPolylineData(
                "1",
                driverLatLng,
                moveCarInitialSource!!,
                moveCarDestination!!,
                true
            )
            //callApiOpenStreetPolyline("1",driverLatLng,moveCarInitialSource,moveCarDestination,true);
        } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
            moveCarInitialSource = LatLng(driverLatitude, driverLongitude)
            moveCarDestination = LatLng(sourceLatitude, sourceLongitude)
            filterPolylineData(
                "6",
                driverLatLng,
                moveCarInitialSource!!,
                moveCarDestination!!,
                true
            )
        } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
            clearCustomerMarkers()
            addCustomerMarker(
                addCustomerPointAArrived(mMap!!, moveCarInitialSource!!),
                "arrivedSource"
            )
            driverLocationMarker = getAssignedDriverCarMarkerOptions("1183", driverLatLng)
            addCustomerMarker(driverLocationMarker!!, "driverMarker")
            //callApiOpenStreetPolyline("2",driverLatLng,moveCarInitialSource,moveCarDestination,true);
        } else {
            filterPolylineData(
                "3",
                driverLatLng,
                moveCarInitialSource!!,
                moveCarDestination!!,
                true
            )
            //callApiOpenStreetPolyline("3",driverLatLng,moveCarInitialSource,moveCarDestination,true);
        }

        mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(moveCarInitialSource!!, 14f))


        mMap!!.setOnCameraIdleListener(object : OnCameraIdleListener {
            override fun onCameraIdle() {
                mMap!!.getUiSettings().setScrollGesturesEnabled(true)
                mMap!!.getUiSettings().setScrollGesturesEnabledDuringRotateOrZoom(true)

                val zoomLevel = mMap!!.getCameraPosition().zoom.toInt()
                Log.e("shubham-zoomLevel", zoomLevel.toString() + "")

                if (carImageIcon != null) {
                    /*if(zoomLevel  <= 12){
                                               Log.e("zoomLevel 120",zoomLevel+"");
                                                 Bitmap b = Bitmap.createScaledBitmap(carImageIcon, 35, 67, false);
                                                updateDriverCarMarkerOptions(b);
                                            }
                                           else if(zoomLevel <= 14){
                                               Log.e("zoomLevel14",zoomLevel+"");
                                                Bitmap b = Bitmap.createScaledBitmap(carImageIcon, 40, 76, false);
                                                updateDriverCarMarkerOptions(b);
                                           }
                                           else if(zoomLevel <= 16){
                                               Log.e("zoomLevel16",zoomLevel+"");
                                                Bitmap b = Bitmap.createScaledBitmap(carImageIcon, 50, 95, false);
                                                updateDriverCarMarkerOptions(b);
                                           }
                                           else if(zoomLevel  <= 21){
                                               Log.e("zoomLevel18",zoomLevel+"");
                                                Bitmap b = Bitmap.createScaledBitmap(carImageIcon, 60, 114, false);
                                                updateDriverCarMarkerOptions(b);
                                           }*/
                }
            }
        })

        // ─── ViewModel: Observe UI events for navigation/dialogs ────────
        observeViewModelEvents()

        // ─── ViewModel: Load initial ride state ─────────────────────────
        viewModel.loadRideState()

        // ─── Compose: Setup bottom sheet UI (incremental migration) ─────
        setupComposeBottomSheet()
    }

    /**
     * Sets up the ComposeView overlay that will replace the XML bottom sheet.
     * To activate, set composeBottomSheet visibility to VISIBLE and
     * slidingLayoutAssigning to GONE.
     */
    private fun setupComposeBottomSheet() {
        val composeView = findViewById<ComposeView>(R.id.composeBottomSheet)
        composeView?.setViewCompositionStrategy(
            androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        composeView?.setContent {
            androidx.compose.material3.MaterialTheme {
                com.inride.client.presentation.arriving.ui.ArrivingDriverScreen(
                    viewModel = viewModel,
                    onCallDriver = {
                        if (!driverNumber.isNullOrBlank()) {
                            Utils.openCallIntent(this@ArrvingDriverActivityNew, driverNumber!!)
                        }
                    },
                    onCancelRide = {
                        if (sessionid == "") {
                            val cancelTime = Preferences.get(mContext, Preferences.CANCELATION_TIME)
                            if (!cancelTime.isNullOrEmpty() && cancelTime != "null" && cancelTime != "0") {
                                val timeDifference = getCurretDateAndTimeForRide(lastEngagementInfo?.ride_accept_time ?: "")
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
                        ll_Chat?.performClick()
                    },
                    onShareRide = {
                        viewModel.onShareRideClicked()
                    },
                    onSafety = {
                        buttonSafty?.performClick()
                    },
                    onUpdateFare = {
                        bottomSheetBehavior?.setState(BottomSheetBehavior.STATE_COLLAPSED)
                        nestedscroll?.scrollTo(0, 0)
                        openUpdateFareDialog()
                    },
                    onEditDestination = {
                        llDropLocationFinal?.performClick()
                    },
                    onEmergencyAssist = {
                        rr_emergencyAssist?.performClick()
                    },
                    onShareTripDetails = {
                        rr_shareDetailsRide?.performClick()
                    },
                    onInRideSupport = {
                        tvCallSafety?.performClick()
                    },
                    onEmergencyCall = {
                        btnPhoneEmergency?.performClick()
                    },
                    onDismissSafety = {
                        cancel_button?.performClick()
                    },
                    onDismissEmergency = {
                        cancel_button_emergency?.performClick()
                    }
                )
            }
        }
    }

    /**
     * Observes one-shot UI events from ViewModel (navigation, toasts, dialogs).
     * These are consumed once and not replayed on configuration change.
     */
    private fun observeViewModelEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiEvents.collectLatest { event ->
                    when (event) {
                        is ArrivingUiEvent.ShowToast -> {
                            Toast.makeText(mContext, event.message, Toast.LENGTH_SHORT).show()
                        }
                        is ArrivingUiEvent.NavigateToHome -> {
                            val intent = Intent(mContext, com.inride.client.presentation.home.HomeActivityNew::class.java)
                            startActivity(intent)
                            finishAffinity()
                        }
                        is ArrivingUiEvent.NavigateToRating -> {
                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, event.lastRideJson)
                            ArrvingDriverActivityNew.cancelETATime()
                            startActivity(Intent(mContext, RatingScreenActivityNew::class.java))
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
                                Log.e("ArrivingDriver", "Failed to open dialer", e)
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
                            // Delegate to existing fare dialog logic
                        }
                        is ArrivingUiEvent.RefreshLoginSession -> {
                            callApiLoginAccessToken(mContext, "")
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
            if (serviceClass.getName() == service.service.getClassName()) {
                return true
            }
        }
        return false
    }

    protected override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION!!.getSocketManager()!!.connectSocket(this)
        MyApplication.REF_SMART_APPLICATION!!.getSocketRequestManager()!!.connectSocket(this)
        changeScreenAsPerRideStatus()
        callApiLoginAccessToken(mContext, "")
        if (getBool(mContext, Preferences.KEY_IS_SOCKET)) {
        } else {
            // getArrivingETA();
            //callApiLoginAccessToken(mContext);
        }
    }

    override fun onPause() {
        super.onPause()
        // MyApplication.REF_SMART_APPLICATION.getSocketManager().disconnectSocket();
        MyApplication.REF_SMART_APPLICATION!!.getSocketRequestManager()!!.disconnectSocket()
    }

    fun changeScreenAsPerRideStatus() {
        if (get(mContext, Preferences.LAST_ENGAGEMENT_DATA) != "") {
            val gson = GsonBuilder().create()
            lastEngagementInfo = gson.fromJson<LastEngagementInfo>(
                get(mContext, Preferences.LAST_ENGAGEMENT_DATA),
                object : TypeToken<LastEngagementInfo?>() {
                }.getType()
            )

            if (lastEngagementInfo!!.driverFleet != null && lastEngagementInfo!!.driverFleet!!.fleet_name != null) {
                cardCompanyInfo!!.setVisibility(View.VISIBLE)
                if (get(mContext, Preferences.KEY_LANGUAGE).equals("en", ignoreCase = true)) {
                    tvTaxiCompany!!.setText(lastEngagementInfo!!.driverFleet!!.fleet_name)
                } else {
                    tvTaxiCompany!!.setText(lastEngagementInfo!!.driverFleet!!.fleet_name_ar)
                }

                tvLicenseNo!!.setText(lastEngagementInfo!!.driverFleet!!.commercial_reg_no)
                tvCompanyRating!!.setText(lastEngagementInfo!!.driverFleet!!.company_rating)
            } else {
                cardCompanyInfo!!.setVisibility(View.GONE)
            }

            if (lastEngagementInfo!!.customer_ride_warning != null && lastEngagementInfo!!.customer_ride_warning != "") {
                relCustomerWarningMessage!!.setVisibility(View.VISIBLE)
                tvCustomerWarning!!.setText(lastEngagementInfo!!.customer_ride_warning)
            } else {
                relCustomerWarningMessage!!.setVisibility(View.GONE)
            }

            if (lastEngagementInfo!!.promotion != null && lastEngagementInfo!!.promotion != "") {
                relativeLayoutInRideCoupon!!.setVisibility(View.VISIBLE)
                vvCouponCode!!.setVisibility(View.VISIBLE)
                textViewInRidePromoName!!.setText(lastEngagementInfo!!.promotion)
            } else {
                relativeLayoutInRideCoupon!!.setVisibility(View.GONE)
                if (lastEngagementInfo!!.customer_ride_warning != null && lastEngagementInfo!!.customer_ride_warning != "") {
                    vvCouponCode!!.setVisibility(View.VISIBLE)
                } else {
                    vvCouponCode!!.setVisibility(View.INVISIBLE)
                }
            }
            if (lastEngagementInfo!!.total_messages != null && lastEngagementInfo!!.total_messages != 0) {
                lottiChat!!.setVisibility(View.VISIBLE)
            } else {
                lottiChat!!.setVisibility(View.GONE)
            }
            currentStatus = lastEngagementInfo!!.status ?: 0
            Log.e("onMessageReceivedStatus", currentStatus.toString() + "")
            if (bottomSheetBehavior != null) {
                if (bottomSheetBehaviorCallEmergency!!.getState() == BottomSheetBehavior.STATE_EXPANDED) {
                    bottomSheetBehavior!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                    backgroundTransparent!!.setAlpha(0f)
                    nestedscroll!!.scrollTo(0, 0)
                } else {
                    bottomSheetBehavior!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                    nestedscroll!!.scrollTo(0, 0)
                    backgroundTransparent!!.setAlpha(1f)
                }
            }

            if (timerDriver != null) {
                timerDriver!!.cancel()
                timerDriver!!.purge()
                timerDriver = null
            }

            if (currentStatus == 2) {
                if (lastEngagementInfo!!.slot_matched != null && lastEngagementInfo!!.slot_matched != 0) {
                    rrUpdateFare!!.setVisibility(View.GONE)
                } else {
                    rrUpdateFare!!.setVisibility(View.VISIBLE)
                }

                llCancelRide!!.setVisibility(View.GONE)
                relDriverFinishAnother!!.setVisibility(View.GONE)
                btnCurrentPolyline!!.setVisibility(View.VISIBLE)
            } else {
                if (currentStatus == 1) {
                    rr_card_one!!.setVisibility(View.VISIBLE)
                    rr_card_two_looking!!.setVisibility(View.GONE)
                    if (lastEngagementInfo!!.slot_matched != null && lastEngagementInfo!!.slot_matched != 0) {
                        rrUpdateFare!!.setVisibility(View.GONE)
                    } else {
                        rrUpdateFare!!.setVisibility(View.VISIBLE)
                    }
                    // Need comment
                    buttonInrideAudio!!.setVisibility(View.GONE)
                    buttonCallDriver!!.setVisibility(View.VISIBLE)
                    llDropLocationFinal!!.setVisibility(View.VISIBLE)
                }
                btnCurrentPolyline!!.setVisibility(View.VISIBLE)
                rrUpdateFare!!.setVisibility(View.GONE)
                llCancelRide!!.setVisibility(View.VISIBLE)
                relDriverFinishAnother!!.setVisibility(View.GONE)
                if (currentStatus == 20) {
                    btnCurrentPolyline!!.setVisibility(View.GONE)
                    relDriverFinishAnother!!.setVisibility(View.VISIBLE)
                    isRoR = true
                    if (lastEngagementInfo!!.ror_latitude != null) {
                        rorLatitude = lastEngagementInfo!!.ror_latitude ?: 0.0
                        rorLongitude = lastEngagementInfo!!.ror_longitude ?: 0.0
                    }
                }
            }


            if (lastEngagementInfo!!.driverId != null) {
                driverID = lastEngagementInfo!!.driverId.toString() + ""
            }

            if (lastEngagementInfo!!.engagementId != null) {
                engagementID = lastEngagementInfo!!.engagementId.toString() + ""
            }
            shareEncyryptedId = lastEngagementInfo!!.encrypted + ""
            driverNumber = lastEngagementInfo!!.phoneNo
            driverName = lastEngagementInfo!!.userName

            if (lastEngagementInfo!!.eta != null) {
                driverETA = ceil(lastEngagementInfo!!.eta as Double).toInt()
                Time_toReac = driverETA.toString()
            }

            if (currentStatus == 1) {
                val arrivingETA =
                    getString(R.string.arriving_in_time) + " " + driverETA + " " + getString(R.string.min)
                textViewInRideState!!.setText(arrivingETA)
            } else if (currentStatus == 20) {
                val arrivingETA =
                    getString(R.string.arriving_in_time) + " " + driverETA + " " + getString(R.string.min)
                textViewInRideState!!.setText(arrivingETA)
            } else if (currentStatus == 2) {
                val reachingETA =
                    getString(R.string.reaching_in_time) + " " + driverETA + " " + getString(R.string.min)
                textViewInRideState!!.setText(reachingETA)
            }


            driverCarPlate = lastEngagementInfo!!.driverCarNo

            textViewInRideDriverCarNumber!!.setText(lastEngagementInfo!!.driverCarNo)
            //   textViewFinalDropLocationClick.setText(lastEngagementInfo.getDropLocationAddress());
            textViewInRideDriverName!!.setText(lastEngagementInfo!!.userName)

            if (lastEngagementInfo!!.userImage != null && lastEngagementInfo!!.userImage != "") {
                userimage = lastEngagementInfo!!.userImage
                Picasso.get()
                    .load(lastEngagementInfo!!.userImage)
                    .error(R.drawable.ic_profile)
                    .placeholder(R.drawable.ic_profile)
                    .into(imageViewInRideDriver)
            }

            sourceLatitude = lastEngagementInfo!!.pickupLatitude ?: 0.0
            sourceLongitude = lastEngagementInfo!!.pickupLongitude ?: 0.0

            driverLatitude = lastEngagementInfo!!.currentLocationLatitude ?: 0.0

            driverLongitude = lastEngagementInfo!!.currentLocationLongitude ?: 0.0





            if (lastEngagementInfo!!.vehicle_brand != null && (lastEngagementInfo!!.vehicle_brand != "null") && (lastEngagementInfo!!.vehicle_brand != "")) {
                lblVehiclePlate!!.setText(lastEngagementInfo!!.vehicle_brand)
            }
            if (lastEngagementInfo!!.vehicle_model != null && (lastEngagementInfo!!.vehicle_model != "null") && (lastEngagementInfo!!.vehicle_model != "")) {
                lblVehicle_Model!!.setText(", " + lastEngagementInfo!!.vehicle_model)
            }
            if (lastEngagementInfo!!.vehicle_color != null && (lastEngagementInfo!!.vehicle_color != "null") && (lastEngagementInfo!!.vehicle_color != "")) {
                lblVehicleColor!!.setText(lastEngagementInfo!!.vehicle_color)
            }

            tvPickup2!!.setText(lastEngagementInfo!!.pickupLocationAddress)

            if (!islocationUpdate) {
                tvDropLoc!!.setText(lastEngagementInfo!!.dropLocationAddress)
                destinationLatitude = lastEngagementInfo!!.opDropLatitude ?: 0.0
                destinationLongitude = lastEngagementInfo!!.opDropLongitude ?: 0.0
            }

            if (!fromUpdatefare) {
                textViewPayAmount!!.setText(lastEngagementInfo!!.currency + "" + lastEngagementInfo!!.final_settled_fare)
                tvRemainingMessage!!.setText(lastEngagementInfo!!.payment_description)
            }

            generateImageToBitmap(lastEngagementInfo!!.markerIcon)

            Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                override fun run() {
                    mapFragment!!.getMapAsync(this@ArrvingDriverActivityNew)
                }
            }, 900)


            val KEY_EMERGENCY = get(mContext, Preferences.KEY_EMERGENCY)
            if (KEY_EMERGENCY == "1") {
            }

            if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo!!.status) {
                llCancelRide!!.setVisibility(View.VISIBLE)
                //  vvBaseLine4.setVisibility(View.VISIBLE);
                // COMMENTED
                if (getBool(mContext, Preferences.KEY_IS_SOCKET)) {
                    // Perform action if required
                } else {
                    startShowingETA()
                }

                /*Intent i = new Intent(mContext, ForegroundLocationService.class);
                i.putExtra("type","Arriving");
                i.putExtra("driverName",driverName);
                i.putExtra("driverETA",driverETA);
                try{
                    if(isMyServiceRunning(ForegroundLocationService.class)) {
                        Log.e("SERVICESTART","ALREADY RUNNING");
                    }else{
                        context.startService(i);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }*/
            } else if (EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo!!.status) {
                llCancelRide!!.setVisibility(View.VISIBLE)
                //  vvBaseLine4.setVisibility(View.VISIBLE);
                // COMMENTED
                if (getBool(mContext, Preferences.KEY_IS_SOCKET)) {
                    // Perform action if required
                } else {
                    startShowingETA()
                }

                /*Intent i = new Intent(mContext, ForegroundLocationService.class);
                i.putExtra("type","Arriving");
                i.putExtra("driverName",driverName);
                i.putExtra("driverETA",driverETA);
                try{
                    if(isMyServiceRunning(ForegroundLocationService.class)) {
                        Log.e("SERVICESTART","ALREADY RUNNING");
                    }else{
                        context.startService(i);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }*/
            } else if (EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo!!.status) {
                // COMMENTED
                if (getBool(mContext, Preferences.KEY_IS_SOCKET)) {
                    // Perform action if required
                } else {
                    startShowingETA()
                }
                llCancelRide!!.setVisibility(View.VISIBLE)
                //   vvBaseLine4.setVisibility(View.VISIBLE);
                textViewInRideState!!.setText(getResources().getString(R.string.arrived_at_pickup))

                val locationModel = LocationModel(mContext)
                if (locationModel.latLngArray.size > 0) {
                    val encodeddValue = PolyUtil.encode(locationModel.latLngArray)
                    Log.e("encodeddValue", encodeddValue)
                    callApiPolyLineUpdate(encodeddValue)
                }

                Preferences.save(
                    mContext,
                    Preferences.RIDE_ARRIVED_TIME,
                    lastEngagementInfo!!.arrived_at!!
                )
                val formatteDate = Utils.parseDateToyyyMMdd(lastEngagementInfo!!.arrived_at!!)

                val mTimeSec: Int = lastEngagementInfo!!.fareDetails!!.driverWaitTimeAfterArrival!!

                val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                var d: Date? = null
                try {
                    d = df.parse(formatteDate)
                } catch (e: ParseException) {
                    e.printStackTrace()
                }

                val cal = Calendar.getInstance()
                cal.setTime(d)
                cal.add(Calendar.MINUTE, mTimeSec)
                val timeAfter5Min = df.format(cal.getTime())

                save(mContext, Preferences.RIDE_ARRIVED_5_MINTIME, timeAfter5Min)
                Log.e("getTimeDifferencetime1", timeAfter5Min)

                relCustomerWarningMessage!!.setVisibility(View.GONE)
                vvCouponCode!!.setVisibility(View.GONE)
                checkCancelRequestTimer(lastEngagementInfo!!)
                initiateCancelTimer(lastEngagementInfo!!)
            } else if (EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo!!.status) {
                Preferences.save(
                    mContext,
                    Preferences.RIDE_START_TIME,
                    lastEngagementInfo!!.rideStartTime!!
                )


                if (lastEngagementInfo!!.customer_ride_warning != null && lastEngagementInfo!!.customer_ride_warning != "") {
                    relCustomerWarningMessage!!.setVisibility(View.VISIBLE)
                    vvCouponCode!!.setVisibility(View.VISIBLE)
                    tvCustomerWarning!!.setText(lastEngagementInfo!!.customer_ride_warning)
                } else {
                    relCustomerWarningMessage!!.setVisibility(View.GONE)
                    vvCouponCode!!.setVisibility(View.GONE)
                }



                relWaitingTime!!.setVisibility(View.GONE)
                relPaidWaitingTime!!.setVisibility(View.GONE)
                vvPaidTimer!!.setVisibility(View.GONE)
                vvFreeTimer!!.setVisibility(View.GONE)

                clearCancelHandler()

                // COMMENTED
                if (getBool(mContext, Preferences.KEY_IS_SOCKET)) {
                    // Perform action if required
                } else {
                    startShowingETA()
                }

                if (lastEngagementInfo!!.slot_matched != null && lastEngagementInfo!!.slot_matched != 0) {
                    val formatteDate =
                        Utils.parseDateToyyyMMdd(lastEngagementInfo!!.rideStartTime!!)
                    val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    var d: Date? = null
                    try {
                        d = df.parse(formatteDate)
                    } catch (e: ParseException) {
                        e.printStackTrace()
                    }

                    val mTimeSec = (lastEngagementInfo!!.slot_hour!! * 60).toInt()

                    val cal = Calendar.getInstance()
                    cal.setTime(d)
                    cal.add(Calendar.MINUTE, mTimeSec)
                    val timeAfter5Min = df.format(cal.getTime())

                    save(mContext, Preferences.RIDE_HOURLY_AFTER_COMPLETED, timeAfter5Min)

                    initiateHourlyTimer()
                }
            } else if (EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo!!.status) {
                clearCancelHandler()
                llCancelRide!!.setVisibility(View.VISIBLE)
            } else {
                llCancelRide!!.setVisibility(View.GONE)
                //  vvBaseLine4.setVisibility(View.GONE);
                // COMMENTED
                if (getBool(mContext, Preferences.KEY_IS_SOCKET)) {
                    // Perform action if required
                } else {
                    startShowingETA()
                }
            }
        }
    }

    var handlerCancelRefresh: Handler? = null
    var runnableCancelRefresh: Runnable? = null

    fun initiateCancelTimer(lastEngagementInfo: LastEngagementInfo) {
        handlerCancelRefresh = Handler(Looper.getMainLooper())
        runnableCancelRefresh = object : Runnable {
            override fun run() {
                if (handlerCancelRefresh != null) {
                    handlerCancelRefresh!!.postDelayed(runnableCancelRefresh!!, 1000)
                    checkCancelRequestTimer(lastEngagementInfo)
                }
            }
        }

        handlerCancelRefresh!!.postDelayed(runnableCancelRefresh!!, 1000)
    }


    var elapsedTime: Long = 0
    fun checkCancelRequestTimer(lastEngagementInfo: LastEngagementInfo) {
        tvLblPaidTime!!.setText(mContext.getString(R.string.paid_time))
        tvLblFreeTime!!.setText(mContext.getString(R.string.free_time))
        val currentDateandTime = getCurrentTime()

        val time1 = parseDateToyyyMMdd(get(mContext, Preferences.RIDE_ARRIVED_TIME))
        val time2 = currentDateandTime
        val mTimeSec: Int = lastEngagementInfo.fareDetails!!.driverWaitTimeAfterArrival!!

        val minute3ToMill = (mTimeSec * 60 * 1000).toLong()
        val totalTimeInMills = getTimeDifferenceInMillis(time1, time2)
        val finalRemainingTime = totalTimeInMills - minute3ToMill
        Log.e("TimingCalculation=1=", time2 + "")
        Log.e("TimingCalculation=2==", time1 + "")
        Log.e("TimingCalculation=3==", finalRemainingTime.toString() + "")


        if (finalRemainingTime > 0) {
            // For displaying paid time
            elapsedTime = finalRemainingTime
            runOnUiThread(object : Runnable {
                override fun run() {
                    elapsedTime += 1000 // Increase by 1 second
                    var seconds = elapsedTime / 1000
                    val minutes = seconds / 60
                    seconds = seconds % 60
                    tvPaidWaitingTime!!.setText(String.format("%02d:%02d", minutes, seconds))

                    relWaitingTime!!.setVisibility(View.GONE)
                    vvFreeTimer!!.setVisibility(View.GONE)
                    vvPaidTimer!!.setVisibility(View.VISIBLE)
                    relPaidWaitingTime!!.setVisibility(View.VISIBLE)
                }
            })
        } else {
            // For displaying free time
            relWaitingTime!!.setVisibility(View.VISIBLE)
            vvFreeTimer!!.setVisibility(View.VISIBLE)
            vvPaidTimer!!.setVisibility(View.GONE)
            relPaidWaitingTime!!.setVisibility(View.GONE)

            val millisUntilFinished = getTimeDifference(
                get(mContext, Preferences.RIDE_ARRIVED_5_MINTIME),
                currentDateandTime
            )

            //long timeDiffInSec = timeDiff / 1000;
            val text = String.format(
                Locale.getDefault(), "%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60,
                TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
            )

            tvFreeWaitingTime!!.setText(text)
            if (text == "00.00") {
                relPaidWaitingTime!!.setVisibility(View.VISIBLE)
                relWaitingTime!!.setVisibility(View.GONE)
                vvFreeTimer!!.setVisibility(View.GONE)
                vvPaidTimer!!.setVisibility(View.VISIBLE)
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
        runnableHourly = object : Runnable {
            override fun run() {
                if (handlerHourly != null) {
                    handlerHourly!!.postDelayed(runnableHourly!!, 1000)
                    checkHourlyTimer()
                }
            }
        }

        handlerHourly!!.postDelayed(runnableHourly!!, 1000)
    }


    var elapsedTimeHourly: Long = 0
    fun checkHourlyTimer() {
        tvLblPaidTime!!.setText(mContext.getString(R.string.extra_time))
        tvLblFreeTime!!.setText(mContext.getString(R.string.reserverd_time))

        val currentDateandTime = getCurrentTime()

        val time1 = parseDateToyyyMMdd(get(mContext, Preferences.RIDE_START_TIME))
        val time2 = currentDateandTime
        val mTimeSec = (lastEngagementInfo!!.slot_hour!! * 60).toInt()

        val minute3ToMill = (mTimeSec * 60 * 1000).toLong()
        val totalTimeInMills = getTimeDifferenceInMillis(time1, time2)
        val finalRemainingTime = totalTimeInMills - minute3ToMill
        Log.e("TimingCalculation=1=", time2 + "")
        Log.e("TimingCalculation=2==", time1 + "")
        Log.e("TimingCalculation=3==", finalRemainingTime.toString() + "")


        if (finalRemainingTime > 0) {
            // For displaying paid time
            elapsedTimeHourly = finalRemainingTime
            runOnUiThread(object : Runnable {
                override fun run() {
                    elapsedTimeHourly += 1000 // Increase by 1 second
                    var seconds = elapsedTimeHourly / 1000
                    val minutes = seconds / 60
                    seconds = seconds % 60
                    tvPaidWaitingTime!!.setText(String.format("%02d:%02d", minutes, seconds))

                    relWaitingTime!!.setVisibility(View.GONE)
                    vvFreeTimer!!.setVisibility(View.GONE)
                    vvPaidTimer!!.setVisibility(View.VISIBLE)
                    relPaidWaitingTime!!.setVisibility(View.VISIBLE)
                }
            })
        } else {
            // For displaying free time
            relWaitingTime!!.setVisibility(View.VISIBLE)
            vvFreeTimer!!.setVisibility(View.VISIBLE)
            vvPaidTimer!!.setVisibility(View.GONE)
            relPaidWaitingTime!!.setVisibility(View.GONE)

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

            tvFreeWaitingTime!!.setText(text)
            if (text == "00.00") {
                relPaidWaitingTime!!.setVisibility(View.VISIBLE)
                relWaitingTime!!.setVisibility(View.GONE)
                vvFreeTimer!!.setVisibility(View.GONE)
                vvPaidTimer!!.setVisibility(View.VISIBLE)
            }
        }
    }


    private fun dialogCancelRide(hasCharge: Boolean) {
        cancelETATime()
        val chargeMessage: String?
        if (hasCharge) {
            val cancelAmount = get(mContext, Preferences.CANCELATION_AMOUNT)
            val cancelTime = get(mContext, Preferences.CANCELATION_TIME)
            chargeMessage =
                "Cancellation charge of " + cancelAmount + " SAR will be applied, if you cancel after " + cancelTime + " minutes."
        } else {
            chargeMessage = getString(R.string.you_might_have_to_wait_longer_if_you_cancel)
        }
        cancelRideHelper!!.show(isRoR, chargeMessage)
    }


    fun logoutUser() {
        try {
            clearPreference(mContext)

            runOnUiThread(object : Runnable {
                override fun run() {
                    val intent = Intent(mContext, SessionExpiredActivityNew::class.java)
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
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
                                Log.i("excption logout",
                                        e.toString());
                            }
                        }
                    });

                    AlertDialog alertDialog = builder.create();
                    alertDialog.show();*/
                }
            })

            //TODO commented branch.io
//            Branch.getInstance(cont).logout();
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    var numberOfAttempts: Int = 0
    var pastLatLong: LatLng? = null
    var currentLatLong: LatLng? = null

    fun startShowingETA() {
        try {
            Thread.sleep(700)
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
        cancelETATime()
        try {
            timerForUpdateETA = Timer()
            timeTaskForUpdateEta = object : TimerTask() {
                override fun run() {
                    try {
                        if (engagementID == "") {
                            cancelETATime()
                        } else if (sessionid != "") {
                            cancelETATime()
                        } else {
                            runOnUiThread(object : Runnable {
                                override fun run() {
                                    tvTest!!.setText("Calling Api.." + numberOfAttempts)
                                }
                            })

                            val mRequestETAModel = RequestETAModel()
                            mRequestETAModel.engagementId = engagementID
                            if (getBool(mContext, Preferences.KEY_IS_SOCKET)) {
                                // Perform action if required
                            } else {
                                setCurrentLocation()
                                this@ArrvingDriverActivityNew.arrivingETA
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            timerForUpdateETA!!.scheduleAtFixedRate(timeTaskForUpdateEta, 10000, 10000)
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
        fusedLocationClient!!.getLastLocation().addOnSuccessListener(
            this@ArrvingDriverActivityNew,
            OnSuccessListener { location: Location? ->
                if (location != null) {
                    save(this, Preferences.KEY_LATITUDE, location.getLatitude().toString())
                    save(this, Preferences.KEY_LONGITUDE, location.getLongitude().toString())
                } else {
                    locationManager = getSystemService(LOCATION_SERVICE) as LocationManager?
                    if (locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.setAccuracy(Criteria.ACCURACY_COARSE)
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
                        criteria.setAccuracy(Criteria.ACCURACY_COARSE)
                        locationManager!!.requestSingleUpdate(criteria, this, null)
                    }
                }
            })
    }

    private fun animateCamera(latLng: LatLng) {
        val cameraPosition = CameraPosition.Builder().target(latLng).zoom(15f).build()
        Log.e("MapZoom-animate6", "20")
        mMap!!.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
    }

    fun EmergencyAlertAPI() {
        if (getInstance().isOnline()) {
            try {
                pdLoadingSafety!!.setVisibility(View.VISIBLE)
                tvCallSafety!!.setVisibility(View.GONE)

                val params = HashMap<String, String>()
                params.put(Constants.KEY_ACCESS_TOKEN, get(mContext, Preferences.ACCESS_TOKEN))
                params.put(Constants.KEY_ENGAGEMENT_ID, engagementID + "")
                params.put("product_type", "1")
                params.put("latitude", get(mContext, Preferences.KEY_LATITUDE) + "")
                params.put("longitude", "" + get(mContext, Preferences.KEY_LONGITUDE))
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                HomeUtil.addDefaultParams(params)

                Log.i("EmergencyAlert", "" + JSONObject(params as Map<*, *>))
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.emergencyAlert(params)

                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        pdLoadingSafety!!.setVisibility(View.GONE)
                        tvCallSafety!!.setVisibility(View.VISIBLE)
                        try {
                            val jObj = JSONObject(response.body().toString())

                            val gson = Gson()
                            val successResponse = gson.toJson(response.body())
                            Log.i("EmergencyAlertResponse", "" + successResponse)
                            if (jObj.has("flag")) {
                                val flag = jObj.getInt("flag")
                                val _msg = jObj.getString("message")
                                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                                    tvMesageSafety!!.setVisibility(View.VISIBLE)
                                    tvMesageSafety!!.setText(mContext.getString(R.string.operation_team_call))
                                    save(mContext, Preferences.KEY_EMERGENCY, "1")
                                    Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                                        override fun run() {
                                            tvMesageSafety!!.setText(mContext.getString(R.string.everything_is_ok_i_don_t_need_help))
                                            tvCallSafety!!.setVisibility(View.GONE)
                                            tvDisableSafety!!.setVisibility(View.VISIBLE)

                                            slidingLayoutAssigning!!.setVisibility(View.VISIBLE)
                                            bottomSheetBehavior!!.setDraggable(true)
                                            slidingLayoutSafty!!.setVisibility(View.GONE)
                                            backgroundTransparent_second!!.setVisibility(View.GONE)
                                        }
                                    }, 2000)
                                } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    logoutUser(mContext, this@ArrvingDriverActivityNew)
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        pdLoadingSafety!!.setVisibility(View.GONE)
                        tvCallSafety!!.setVisibility(View.VISIBLE)
                        t.printStackTrace()
                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            } catch (e: Exception) {
                pdLoadingSafety!!.setVisibility(View.GONE)
                tvCallSafety!!.setVisibility(View.VISIBLE)
                e.printStackTrace()
            }
        } else {
        }
    }

    fun EmergencyAlertDisableAPI() {
        if (getInstance().isOnline()) {
            try {
                pdLoadingSafety!!.setVisibility(View.VISIBLE)
                tvDisableSafety!!.setVisibility(View.GONE)

                val params = HashMap<String, String>()
                params.put(Constants.KEY_ACCESS_TOKEN, get(mContext, Preferences.ACCESS_TOKEN))
                params.put(Constants.KEY_ENGAGEMENT_ID, engagementID + "")
                params.put("product_type", "1")
                params.put("latitude", get(mContext, Preferences.KEY_LATITUDE) + "")
                params.put("longitude", "" + get(mContext, Preferences.KEY_LONGITUDE))
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                HomeUtil.addDefaultParams(params)
                Log.i("EmergencyAlert", "" + JSONObject(params as Map<*, *>))
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.emergencyAlertDisable(params)

                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        pdLoadingSafety!!.setVisibility(View.GONE)
                        tvDisableSafety!!.setVisibility(View.VISIBLE)
                        try {
                            val jObj = JSONObject(response.body().toString())

                            val gson = Gson()
                            val successResponse = gson.toJson(response.body())
                            Log.i("EmergencyAlertResponse", "" + successResponse)
                            if (jObj.has("flag")) {
                                val flag = jObj.getInt("flag")
                                val _msg = jObj.getString("message")
                                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                                    save(mContext, Preferences.KEY_EMERGENCY, "0")
                                    slidingLayoutAssigning!!.setVisibility(View.VISIBLE)
                                    bottomSheetBehavior!!.setDraggable(true)
                                    slidingLayoutSafty!!.setVisibility(View.GONE)
                                    backgroundTransparent_second!!.setVisibility(View.GONE)

                                    tvMesageSafety!!.setText("")
                                    tvCallSafety!!.setVisibility(View.VISIBLE)
                                    tvDisableSafety!!.setVisibility(View.GONE)
                                } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    logoutUser(mContext, this@ArrvingDriverActivityNew)
                                } else {
                                    pdLoading!!.setVisibility(View.GONE)
                                    cancel_button_emergency!!.setVisibility(View.VISIBLE)
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()

                            pdLoading!!.setVisibility(View.GONE)
                            cancel_button_emergency!!.setVisibility(View.VISIBLE)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        pdLoadingSafety!!.setVisibility(View.GONE)
                        tvDisableSafety!!.setVisibility(View.VISIBLE)
                        pdLoading!!.setVisibility(View.GONE)
                        cancel_button_emergency!!.setVisibility(View.VISIBLE)

                        Toast.makeText(
                            mContext,
                            mContext.getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            } catch (e: Exception) {
                pdLoadingSafety!!.setVisibility(View.GONE)
                tvDisableSafety!!.setVisibility(View.VISIBLE)
                e.printStackTrace()
            }
        } else {
        }
    }


    val arrivingETA: Unit
        get() {
            if (getInstance().isOnline()) {
                try {
                    val mRequestETAModel = RequestETAModel()
                    mRequestETAModel.engagementId = engagementID
                    mRequestETAModel.locale = get(
                        mContext,
                        Preferences.KEY_LANGUAGE
                    )
                    mRequestETAModel.latitude = get(
                        mContext,
                        Preferences.KEY_LATITUDE
                    )
                    mRequestETAModel.longitude = get(
                        mContext,
                        Preferences.KEY_LONGITUDE
                    )

                    val apiInterface =
                        ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                    val resultCall =
                        apiInterface.getDriverETA(mRequestETAModel)
                    resultCall.enqueue(object : Callback<JsonObject?> {
                        override fun onResponse(
                            call: Call<JsonObject?>,
                            response: Response<JsonObject?>
                        ) {
                            try {
                                val jObj = JSONObject(response.body().toString())

                                val flag = jObj.getInt("flag")
                                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                                    try {
                                        val mDataObj = jObj.getJSONObject("data")
                                        val total =
                                            ceil(mDataObj.getDouble("ride_time"))
                                                .toInt()
                                        Time_toReac = total.toString()
                                        if (currentStatus == 1) {
                                            val arrivingETA =
                                                getString(R.string.arriving_in_time) + " " + total + " " + getString(
                                                    R.string.min
                                                )
                                            textViewInRideState!!.setText(arrivingETA)
                                        } else if (currentStatus == 20) {
                                            val arrivingETA =
                                                getString(R.string.arriving_in_time) + " " + total + " " + getString(
                                                    R.string.min
                                                )
                                            textViewInRideState!!.setText(arrivingETA)
                                        } else if (currentStatus == 2) {
                                            val reachingETA =
                                                getString(R.string.reaching_in_time) + " " + total + " " + getString(
                                                    R.string.min
                                                )
                                            textViewInRideState!!.setText(reachingETA)
                                        }
                                        val lat =
                                            mDataObj.getDouble("start_latitude")
                                        val lngg =
                                            mDataObj.getDouble("start_longitude")

                                        driverLatitude = lat
                                        driverLongitude = lngg

                                        // Accepter
                                        Log.e(
                                            "CHECKStatus--",
                                            mDataObj.getInt("status")
                                                .toString() + "--" + currentStatus
                                        )
                                        if (mDataObj.getInt("status") != currentStatus) {
                                            callApiLoginAccessToken(mContext, "")
                                        }

                                        //tvTest.setText(mDataObj.toString());
                                        val updateLatLng =
                                            LatLng(lat, lngg)

                                        if (currentLatLong != null && pastLatLong != null) {
                                            pastLatLong = currentLatLong
                                            currentLatLong = updateLatLng
                                        } else {
                                            pastLatLong = updateLatLng
                                            currentLatLong = updateLatLng
                                        }

                                        if (currentLatLong!!.latitude == pastLatLong!!.latitude) {
                                            numberOfAttempts = numberOfAttempts + 1
                                        } else {
                                            numberOfAttempts = 0
                                        }
                                        if (numberOfAttempts == 6) {
                                            numberOfAttempts = 0
                                        }

                                        runOnUiThread(object : Runnable {
                                            override fun run() {
                                                //animateCamera(pastLatLong);
                                                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                                                    AnimationCarUtils.updateBusLocation(
                                                        pastLatLong!!,
                                                        currentLatLong!!,
                                                        driverLocationMarker!!
                                                    )
                                                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                                                    AnimationCarUtils.updateBusLocation(
                                                        pastLatLong!!,
                                                        currentLatLong!!,
                                                        driverLocationMarker!!
                                                    )
                                                } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                                                    AnimationCarUtils.updateBusLocation(
                                                        pastLatLong!!,
                                                        currentLatLong!!,
                                                        driverLocationMarker!!
                                                    )
                                                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                                                    AnimationCarUtils.updateBusLocation(
                                                        pastLatLong!!,
                                                        currentLatLong!!,
                                                        driverLocationMarker!!
                                                    )
                                                } else if (currentStatus == 3) {
                                                    AnimationCarUtils.updateBusLocation(
                                                        pastLatLong!!,
                                                        currentLatLong!!,
                                                        driverLocationMarker!!
                                                    )
                                                }
                                                Handler(Looper.getMainLooper())
                                                    .postDelayed(object : Runnable {
                                                        override fun run() {
                                                            moveCarCurrentSource = updateLatLng

                                                            if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                                                                AnimatefilterPolylineData(
                                                                    "4",
                                                                    pastLatLong,
                                                                    currentLatLong,
                                                                    moveCarCurrentSource!!,
                                                                    moveCarInitialSource!!,
                                                                    moveCarDestination!!,
                                                                    true
                                                                )
                                                                //callOpenStreetAnimatePolyline("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
                                                            } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                                                                AnimatefilterPolylineData(
                                                                    "4",
                                                                    pastLatLong,
                                                                    currentLatLong,
                                                                    moveCarCurrentSource!!,
                                                                    moveCarInitialSource!!,
                                                                    moveCarDestination!!,
                                                                    true
                                                                )
                                                            } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                                                                clearCustomerMarkers()
                                                                addCustomerMarker(
                                                                    addCustomerPointAArrived(
                                                                        mMap!!,
                                                                        moveCarInitialSource!!
                                                                    ),
                                                                    "arrivedSource"
                                                                )
                                                                driverLocationMarker =
                                                                    getAssignedDriverCarMarkerOptions(
                                                                        "1183",
                                                                        moveCarCurrentSource!!
                                                                    )
                                                                addCustomerMarker(
                                                                    driverLocationMarker!!,
                                                                    "driverMarker"
                                                                )
                                                                //callOpenStreetAnimatePolyline("5",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
                                                            } else {
                                                                AnimatefilterPolylineData(
                                                                    "4",
                                                                    pastLatLong,
                                                                    currentLatLong,
                                                                    moveCarCurrentSource!!,
                                                                    moveCarInitialSource!!,
                                                                    moveCarDestination!!,
                                                                    true
                                                                )
                                                                // callOpenStreetAnimatePolyline("6",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
                                                            }
                                                        }
                                                    }, 5000)
                                            }
                                        })
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    logoutUser(
                                        mContext,
                                        this@ArrvingDriverActivityNew
                                    )
                                } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                    if (!isDialodShow()) {
                                        somethingWentWrongDialog()
                                    }
                                } else {
                                    Log.e("cancelETATime", "cancelETATime")
                                    cancelETATime()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(
                            call: Call<JsonObject?>,
                            t: Throwable
                        ) {
                        }
                    })
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

    private fun callApiPolyLineUpdate(encoded_path: String?) {
        if (getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put("engagement_id", lastEngagementInfo!!.engagementId.toString() + "")
                params.put("action_type", "CLIENT")
                params.put("encoded_path", encoded_path ?: "")
                params.put("polygon_type", "ARRIVAL")

                HomeUtil().putDefaultParams(params)
                Log.i("UpdatePolyline-Prams", "" + JSONObject(params as Map<*, *>))


                addTextToTextView("API PARAMS PolylineUpdate -" + JSONObject(params as Map<*, *>))
                val resultCall = apiInterface.updatePolyLine(params)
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
                                logoutUser(mContext, this@ArrvingDriverActivityNew)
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
                                        Log.e("SERVICESTART","ALREADY RUNNING");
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
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        cancelETATime()
        MyApplication.REF_SMART_APPLICATION!!.getSocketManager()!!.disconnectSocket()
        // MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().disconnectSocket();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: MutableMap<*, *>?) {
        Log.e("DheerajJi-Arr-", "" + data)
        //GCMIntentService.clearNotifications(mContext);
        if (data != null) {
            val message = data[NotificationConstant.Companion.KEY_MESSAGE].toString()
            try {
                val jObj = JSONObject(message)
                if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                        NotificationConstant.Companion.KEY_FLAG
                    ) == 304
                ) {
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
                    lottiChat!!.setVisibility(View.VISIBLE)
                }
                if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                        NotificationConstant.Companion.KEY_FLAG
                    ) == 308
                ) {
                    if (jObj.has("fare")) {
                        fromUpdatefare = true
                        val fare = jObj.getString("fare")
                        textViewPayAmount!!.setText(lastEngagementInfo!!.currency + "" + fare)
                        tvRemainingMessage!!.setText(lastEngagementInfo!!.payment_description)
                    }
                }
                if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                        NotificationConstant.Companion.KEY_FLAG
                    ) == 317
                ) {
                    callApiLoginAccessToken(this, "")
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
                    callApiLoginAccessToken(this, "")
                }

                if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                        NotificationConstant.Companion.KEY_FLAG
                    ) == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal()
                ) {
                    val title = jObj.optString(
                        NotificationConstant.Companion.KEY_TITLE,
                        getResources().getString(R.string.app_name)
                    )
                    notificationManager(
                        this,
                        title,
                        "" + jObj.getString(NotificationConstant.Companion.KEY_MESSAGE)
                    )

                    Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                        override fun run() {
                            callApiLoginAccessToken(mContext, "7")
                        }
                    }, 500)
                }
                if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                        NotificationConstant.Companion.KEY_FLAG
                    ) == 321
                ) {
                    callApiLoginAccessToken(mContext, "")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        // homeTabAdapter.notifyDataSetChanged();
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(eventCurrentLocation: EventCurrentLocation) {
        addTextToTextView("Current location: " + eventCurrentLocation.currentLatitude + "," + eventCurrentLocation.currentLongitude)
    }

    //aman check
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: CustomerArrivedSocket) {
        Log.e("DheerajJi-ArrivingScreen", "" + data.message)
        try {
            val jObj = JSONObject(data.message)
            val flag = jObj.getInt(NotificationConstant.Companion.KEY_FLAG)
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 143
            ) {
                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                    try {
                        val mDataObj = jObj.getJSONObject("data")
                        val total = ceil(mDataObj.getDouble("ride_time")).toInt()
                        Time_toReac = total.toString()
                        if (currentStatus == 1) {
                            val arrivingETA =
                                getString(R.string.arriving_in_time) + " " + total + " " + getString(
                                    R.string.min
                                )
                            textViewInRideState!!.setText(arrivingETA)
                        } else if (currentStatus == 2) {
                            val reachingETA =
                                getString(R.string.reaching_in_time) + " " + total + " " + getString(
                                    R.string.min
                                )
                            textViewInRideState!!.setText(reachingETA)
                        }
                        val lat = mDataObj.getDouble("start_latitude")
                        val lngg = mDataObj.getDouble("start_longitude")

                        driverLatitude = lat
                        driverLongitude = lngg

                        // Accepter
                        Log.e(
                            "CHECKStatus--",
                            mDataObj.getInt("status").toString() + "--" + currentStatus
                        )
                        if (mDataObj.getInt("status") != currentStatus) {
                            callApiLoginAccessToken(mContext, "")
                        }

                        //tvTest.setText(mDataObj.toString());
                        val updateLatLng = LatLng(lat, lngg)

                        if (currentLatLong != null && pastLatLong != null) {
                            pastLatLong = currentLatLong
                            currentLatLong = updateLatLng
                        } else {
                            pastLatLong = updateLatLng
                            currentLatLong = updateLatLng
                        }

                        if (currentLatLong!!.latitude == pastLatLong!!.latitude) {
                            numberOfAttempts = numberOfAttempts + 1
                        } else {
                            numberOfAttempts = 0
                        }
                        if (numberOfAttempts == 6) {
                            numberOfAttempts = 0
                        }

                        runOnUiThread(object : Runnable {
                            override fun run() {
                                //animateCamera(pastLatLong);
                                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                                    AnimationCarUtils.updateBusLocation(
                                        pastLatLong!!,
                                        currentLatLong!!,
                                        driverLocationMarker!!
                                    )
                                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
                                    AnimationCarUtils.updateBusLocation(
                                        pastLatLong!!,
                                        currentLatLong!!,
                                        driverLocationMarker!!
                                    )
                                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                                    AnimationCarUtils.updateBusLocation(
                                        pastLatLong!!,
                                        currentLatLong!!,
                                        driverLocationMarker!!
                                    )
                                } else if (currentStatus == 3) {
                                    AnimationCarUtils.updateBusLocation(
                                        pastLatLong!!,
                                        currentLatLong!!,
                                        driverLocationMarker!!
                                    )
                                }
                                Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                                    override fun run() {
                                        moveCarCurrentSource = updateLatLng

                                        if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                                            AnimatefilterPolylineData(
                                                "4",
                                                pastLatLong,
                                                currentLatLong,
                                                moveCarCurrentSource!!,
                                                moveCarInitialSource!!,
                                                moveCarDestination!!,
                                                true
                                            )

                                            //  callOpenStreetAnimatePolyline("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
                                        } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                                            clearCustomerMarkers()
                                            addCustomerMarker(
                                                addCustomerPointAArrived(
                                                    mMap!!,
                                                    moveCarInitialSource!!
                                                ), "arrivedSource"
                                            )
                                            driverLocationMarker =
                                                getAssignedDriverCarMarkerOptions(
                                                    "1183",
                                                    moveCarCurrentSource!!
                                                )
                                            addCustomerMarker(
                                                driverLocationMarker!!,
                                                "driverMarker"
                                            )
                                            //callOpenStreetAnimatePolyline("5",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
                                        } else {
                                            AnimatefilterPolylineData(
                                                "4",
                                                pastLatLong,
                                                currentLatLong,
                                                moveCarCurrentSource!!,
                                                moveCarInitialSource!!,
                                                moveCarDestination!!,
                                                true
                                            )

                                            // callOpenStreetAnimatePolyline("6",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
                                        }
                                    }
                                }, 5000)
                            }
                        })
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                ) {
                    logoutUser(mContext, this@ArrvingDriverActivityNew)
                } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                    if (!isDialodShow()) {
                        somethingWentWrongDialog()
                    }
                } else {
                    Log.e("cancelETATime", "cancelETATime")
                    cancelETATime()
                }
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 5
            ) {
                callApiLoginAccessToken(this, "")
            }
            if (PushFlags.DRIVER_ARRIVED.getOrdinal() == flag) {
                Log.i("GCMIntentServices", "DRIVER_ARRIVED :")
                callApiLoginAccessToken(this, "")
            }
            if (PushFlags.RIDE_STARTED.getOrdinal() == flag) {
                Log.i("GCMIntentServices", "RIDE_STARTED :")
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 304
            ) {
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
                lottiChat!!.setVisibility(View.VISIBLE)
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 308
            ) {
                if (jObj.has("fare")) {
                    fromUpdatefare = true
                    val fare = jObj.getString("fare")
                    textViewPayAmount!!.setText(lastEngagementInfo!!.currency + "" + fare)
                    tvRemainingMessage!!.setText(lastEngagementInfo!!.payment_description)
                }
            }
            if (PushFlags.RIDE_ENDED.getOrdinal() == flag) {
                Log.i("GCMIntentServices", "RIDE_ENDED :" + jObj.get("total_fare"))
                save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                callApiLoginAccessToken(this, "")
            }

            if (PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() == flag) {
                callApiLoginAccessToken(mContext, "7")
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 19
            ) {
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 317
            ) {
                callApiLoginAccessToken(this, "")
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
                callApiLoginAccessToken(this, "")
            }
            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 321
            ) {
                callApiLoginAccessToken(mContext, "")
            }

            if (jObj.has(NotificationConstant.Companion.KEY_FLAG) && jObj.getInt(
                    NotificationConstant.Companion.KEY_FLAG
                ) == 1323
            ) {
                val breakJson =
                    JSONObject(jObj.getString(NotificationConstant.Companion.KEY_MESSAGE))
                val callerName = breakJson.getString("otherusername")
                //String callerImage = breakJson.getString("sender_image");
                val receiveCallAction = Intent(getApplicationContext(), CallActivity::class.java)
                receiveCallAction.putExtra("callerName", callerName)
                //receiveCallAction.putExtra("callerImage",callerImage);
                receiveCallAction.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(receiveCallAction)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    var dialogOffer: Dialog? = null
    fun openUpdateFareDialog(msg: String, ride_id: Int, fare: String?) {
        dialogOffer = showFareRequestDialogReturning(
            mContext,
            msg,
            object : Runnable {
                override fun run() {
                    callDeclinedUpdatedFareRide(ride_id.toLong(), fare, dialogOffer)
                }
            },
            object : Runnable {
                override fun run() {
                    callAcceptUpdatedFareRide(ride_id.toLong(), fare, dialogOffer)
                }
            }
        )
    }

    fun callAcceptUpdatedFareRide(ride_id: Long, fare: String?, mDialog: Dialog?) {
        if (getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put("login_type", "0")
                params.put("latitude", get(mContext, Preferences.KEY_LATITUDE) + "")
                params.put("longitude", get(mContext, Preferences.KEY_LONGITUDE) + "")
                params.put("current_latitude", get(mContext, Preferences.KEY_LATITUDE) + "")
                params.put("current_longitude", get(mContext, Preferences.KEY_LONGITUDE) + "")
                params.put("fare", fare ?: "")
                params.put("engagement_id", ride_id.toString() + "")

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams", "" + JSONObject(params as Map<*, *>))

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
                                    textViewPayAmount!!.setText(lastEngagementInfo!!.currency + "" + fare)
                                    tvRemainingMessage!!.setText(lastEngagementInfo!!.payment_description)
                                }
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                if (!isDialodShow()) {
                                    somethingWentWrongDialog()
                                }
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                logoutUser(mContext, this@ArrvingDriverActivityNew)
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
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put("login_type", "0")
                params.put("latitude", get(mContext, Preferences.KEY_LATITUDE) + "")
                params.put("longitude", get(mContext, Preferences.KEY_LONGITUDE) + "")
                params.put("current_latitude", get(mContext, Preferences.KEY_LATITUDE) + "")
                params.put("current_longitude", get(mContext, Preferences.KEY_LONGITUDE) + "")
                params.put("fare", fare ?: "")
                params.put("engagement_id", ride_id.toString() + "")

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams", "" + JSONObject(params as Map<*, *>))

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
                                logoutUser(mContext, this@ArrvingDriverActivityNew)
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
            lastEngagementInfo!!.currency!!,
            object : OfferFareCallback {
                override fun onConfirm(price: String) {
                    if (!price.isEmpty()) {
                        try {
                            val enteredFare = price.toDouble()
                            if (enteredFare != 0.0) {
                                var rideFare = lastEngagementInfo!!.final_settled_fare?.toDouble() ?: 0.0
                                if (lastEngagementInfo!!.final_settled_fare != null) {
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
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put("login_type", "0")
                params.put("latitude", get(mContext, Preferences.KEY_LATITUDE) + "")
                params.put("longitude", get(mContext, Preferences.KEY_LONGITUDE) + "")
                params.put("current_latitude", get(mContext, Preferences.KEY_LATITUDE) + "")
                params.put("current_longitude", get(mContext, Preferences.KEY_LONGITUDE) + "")
                params.put("fare", fare ?: "")
                params.put("engagement_id", engagementID + "")

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams", "" + JSONObject(params as Map<*, *>))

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
                                messagge!!.setText("" + jObj.getString("message"))
                                if (llNoRegionFound!!.getVisibility() != View.VISIBLE) {
                                    llNoRegionFound!!.setVisibility(View.VISIBLE)
                                    llNoRegionFound!!.postDelayed(object : Runnable {
                                        override fun run() {
                                            llNoRegionFound!!.setVisibility(View.GONE)
                                        }
                                    }, 3000)
                                }
                                if (bottomSheetDialog != null) {
                                    bottomSheetDialog!!.dismiss()
                                }
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                logoutUser(mContext, this@ArrvingDriverActivityNew)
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

    private val markersCustomers: ArrayList<Marker>? = ArrayList<Marker>()

    private fun clearCustomerMarkers() {
        Log.e("ClearMarker", "clear")
        for (marker in markersCustomers!!) {
            marker.remove()
        }
        markersCustomers.clear()
    }


    private fun clearOtherMarkers() {
        Log.e("ClearMarker", "clear")
        for (marker in markersCustomers!!) {
            if (marker.getTag() != null && marker.getTag()
                    .toString() != "driverMarker"
            ) marker.remove()
        }
        markersCustomers.clear()
    }

    private fun addCustomerMarker(marker: Marker, tag: String?) {
        marker.setTag(tag)
        markersCustomers!!.add(marker)
    }

    fun addCustomerPointB(map: GoogleMap, latLng: LatLng): Marker {
        val markerOptions = MarkerOptions()
        markerOptions.snippet("")
        markerOptions.position(latLng)
        markerOptions.anchor(0.5f, 0.5f)
        markerOptions.zIndex(2.0f)
        markerOptions.icon(
            BitmapDescriptorFactory.fromBitmap(
                getArriveTextBitmapSvg(
                    mContext,
                    mContext.getString(R.string.arriving_in_time) + " " + Time_toReac + mContext.getString(
                        R.string.mins
                    ),
                    15
                )
            )
        )
        // markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_destination_marler));
        return map.addMarker(markerOptions)!!
    }

    private fun getArriveTextBitmapSvg(context: Context?, text: String?, fontSize: Int): Bitmap {
        val markerLayout = getLayoutInflater().inflate(R.layout.arrived_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        val markerRating = markerLayout.findViewById<View?>(R.id.marker_text) as TextView
        markerImage.setImageResource(R.drawable.ic_arrived_marker)
        markerRating.setText(text)
        markerLayout.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight())
        val bitmap = Bitmap.createBitmap(
            markerLayout.getMeasuredWidth(),
            markerLayout.getMeasuredHeight(),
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
        textView.setText(textToWrite)
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (2 * fontSize.toFloat()).toInt().toFloat())
        val typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold)
        //textView.setGravity(Gravity.CENTER | Gravity.CENTER);
        textView.setTypeface(typeface)
        val boundsText = Rect()
        val width = (220.0f * 0.85 * 2).toInt()
        val height = (100.0f * 0.85 * 2).toInt()

        val conf = Bitmap.Config.ARGB_8888
        val bmpText = Bitmap.createBitmap(width, height, conf)

        val paint: Paint = textView.getPaint()
        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText)
        paint.setTextAlign(Paint.Align.CENTER)
        paint.setColor(Color.WHITE)
        paint.setStyle(Paint.Style.FILL)


        val canvasText = Canvas(bmpText)
        val shape = context.getResources().getDrawable(R.drawable.arrived_marker_ic)
        shape.setBounds(0, 0, bmpText.getWidth(), bmpText.getHeight())
        shape.draw(canvasText)
        if (text != null) {
            canvasText.drawText(
                textToWrite,
                (canvasText.getWidth() / 2).toFloat(),
                (25f * 2),
                paint
            )
        } else {
            canvasText.drawText(
                textToWrite,
                (canvasText.getWidth() / 2).toFloat(),
                (25f * 2),
                paint
            )
        }
        return bmpText
    }

    fun addCustomerPointA(map: GoogleMap, latLng: LatLng): Marker {
        val markerOptions = MarkerOptions()
        markerOptions.snippet("")
        markerOptions.position(latLng)
        markerOptions.anchor(0.5f, 0.5f)
        markerOptions.zIndex(2.0f)
        // markerOptions.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, Time_toReac, 16)));
        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(Time_toReac)))
        //  markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker));
        return map.addMarker(markerOptions)!!
    }

    private fun createStoreMarker(time: String?): Bitmap {
        return MarkerHelper().createStoreMarker(time, this)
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
        val markerLayout = getLayoutInflater().inflate(R.layout.pink_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        markerImage.setImageResource(R.drawable.source_new_pink_icon)
        markerLayout.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight())
        val bitmap = Bitmap.createBitmap(
            markerLayout.getMeasuredWidth(),
            markerLayout.getMeasuredHeight(),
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

    private fun createArrivedDestinationMarker(): Bitmap {
        val markerLayout = getLayoutInflater().inflate(R.layout.destination_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        markerImage.setImageResource(R.drawable.ic_setmap_destination)
        markerLayout.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight())
        val bitmap = Bitmap.createBitmap(
            markerLayout.getMeasuredWidth(),
            markerLayout.getMeasuredHeight(),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }


    fun getTextBitmap(context: Context, text: String?, fontSize: Int): Bitmap {
// ic_centre_pin_big
        val _scale = min(Xscale(), Yscale())
        val textView = TextView(context)
        val textToWrite = if (text == null) "--" else text
        textView.setText(textToWrite)

        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (2 * fontSize.toFloat()).toInt().toFloat())
        val typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold)
        textView.setTypeface(typeface)
        textView.setPadding(0, 5, 0, 0)
        val boundsText = Rect()
        val width = (57.0f * 0.85 * 2).toInt()
        val height = (95.0f * 0.85 * 2).toInt()

        val conf = Bitmap.Config.ARGB_8888
        val bmpText = Bitmap.createBitmap(width, height, conf)

        val paint: Paint = textView.getPaint()
        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText)
        paint.setTextAlign(Paint.Align.CENTER)
        paint.setColor(Color.WHITE)

        val canvasText = Canvas(bmpText)

        val shape = context.getResources().getDrawable(R.drawable.marker_pink)
        shape.setBounds(0, 5, bmpText.getWidth(), bmpText.getHeight())
        shape.draw(canvasText)
        if (text != null) {
            var minsText = context.getString(R.string.min).uppercase(Locale.getDefault())
            try {
                minsText =
                    if (Math.round(text.toDouble()) > 1) context.getString(R.string.mins).uppercase(
                        Locale.getDefault()
                    ) else context.getString(R.string.min).uppercase(Locale.getDefault())
            } catch (e: Exception) {
                e.printStackTrace()
            }
            val extraMargin = if (text.equals("-", ignoreCase = true)) (50f * 2).toInt() else 0
            canvasText.drawText(
                minsText,
                (canvasText.getWidth() / 2).toFloat(),
                ((23f * 2).toInt() + boundsText.height() + extraMargin).toFloat(),
                paint
            )
            canvasText.drawText(
                textToWrite,
                (canvasText.getWidth() / 2).toFloat(),
                (20f * 2),
                paint
            )
        } else {
            canvasText.drawText(
                textToWrite,
                (canvasText.getWidth() / 2).toFloat(),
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
        startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(startMain)
        finishAffinity()
    }

    fun addTextToTextView(strTemp: String?) {
        if (tvLogs != null) {
            runOnUiThread(object : Runnable {
                override fun run() {
                    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    val currentDateandTime = sdf.format(Date())

                    //append the new text to the bottom of the TextView
                    tvLogs!!.append(currentDateandTime + " ~ " + strTemp + "\n**********************\n")

                    //scroll chat all the way to the bottom of the text
                    //HOWEVER, this won't scroll all the way down !!!
                    //chat_ScrollView.fullScroll(View.FOCUS_DOWN);

                    //INSTEAD, scroll all the way down with:
                    scView!!.post(object : Runnable {
                        override fun run() {
                            scView!!.fullScroll(View.FOCUS_DOWN)
                        }
                    })
                }
            })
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
        val gson = Gson()
        val mapSequenceData = get(mContext, Preferences.KEY_MAP_SEQUANCE)
        if (!mapSequenceData.equals("", ignoreCase = true)) {
            //  String jsonResponse = "[{\"priorityOrder\": 2,\"mapName\": \"OPENSTREET\",\"info\": {\"URL\": \"https://nominatim.openstreetmap.org/reverse?\",\"paramList\": [\"lat\",\"lon\"]}},{\"priorityOrder\": 1,\"mapName\": \"SELFSERVER\",\"info\": {\"URL\": \"http://maps.in-ride.com:8080/ors/v2/directions/driving-car?\",\"paramList\": [\"start\",\"end\"]}},{\"priorityOrder\": 3,\"mapName\": \"GOOGLE\",\"info\": {\"URL\": \"https://maps.googleapis.com/maps/api/geocode/json?\",\"paramList\": [\"latlng\",\"key\"]}}]";
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority?>?>() {}.getType()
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
                    callGoogleDirection1(
                        linePosition,
                        modify,
                        type,
                        driverLatLng,
                        source,
                        destination,
                        isZoomPerform
                    )
                } else if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                    callApiOpenStreetPolyline(
                        linePosition,
                        modify,
                        type,
                        driverLatLng,
                        source,
                        destination,
                        isZoomPerform
                    )
                } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                    //Self_URL
                    callSelfDirection1(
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
    }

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
            println("Position is greater than the list size.")
        } else {
            val mapName = modify[updatePosition]!!.mapName

            if (mapName.equals("GOOGLE", ignoreCase = true)) {
                //aman line
                callGoogleDirection1(
                    updatePosition,
                    modify,
                    type,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            } else if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                callApiOpenStreetPolyline(
                    updatePosition,
                    modify,
                    type,
                    driverLatLng,
                    source,
                    destination,
                    isZoomPerform
                )
            } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                //Self_URL

                callSelfDirection1(
                    updatePosition,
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

    private fun callApiOpenStreetPolyline(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        type: String?,
        driverLatLng: LatLng,
        source: LatLng,
        destination: LatLng,
        isZoomPerform: Boolean
    ) {
        Log.e("typetypetype", isZoomPerform.toString() + "")
        if (getInstance().isOnline()) {
            try {
                clearCustomerMarkers()
                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "arrivedSource")
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "arrivedDestination")
                } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else {
                    // addCustomerMarker(addCustomerPointA(mMap,source));
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
                }
                if (!isZoomPerform) {
                    driverLocationMarker =
                        getAssignedDriverCarMarkerOptions("1183", moveCarCurrentSource!!)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                } else {
                    driverLocationMarker = getAssignedDriverCarMarkerOptions("1186", driverLatLng)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                }
                val prevLoc = Location("service Provider")
                prevLoc.setLatitude(destination.latitude)
                prevLoc.setLongitude(destination.longitude)
                Log.i("newDest", "" + prevLoc.toString())
                val newLoc = Location("service Provider")
                newLoc.setLatitude(source.latitude)
                newLoc.setLongitude(source.longitude)
                Log.i("newSource", "" + newLoc.toString())

                val rotation = prevLoc.bearingTo(newLoc)
                driverLocationMarker!!.setRotation(rotation)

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
                Log.i(
                    "polySourceLatlong",
                    "" + driverLatLng.latitude + "," + driverLatLng.longitude + "-" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
                Log.i(
                    "polyDestinationLatlong",
                    "" + polyDestinationLatitude + "," + polyDestinationLongitude
                )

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
                                    runOnUiThread(object : Runnable {
                                        override fun run() {
                                            try {
                                                if (pathToDropLocationPolyline != null) {
                                                    pathToDropLocationPolyline!!.remove()
                                                }
                                                pathToDropLocationPolylineOptions =
                                                    PolylineOptions()

                                                if (currentStatus == 2) {
                                                    pathToDropLocationPolylineOptions!!.color(
                                                        ContextCompat.getColor(
                                                            mContext,
                                                            R.color.dark_blue
                                                        )
                                                    )
                                                        .geodesic(true).zIndex(0f)
                                                } else {
                                                    pathToDropLocationPolylineOptions!!.color(
                                                        ContextCompat.getColor(
                                                            mContext,
                                                            R.color.blue_new
                                                        )
                                                    )
                                                        .geodesic(true).zIndex(0f)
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
                                                    Log.e("Google-Animater", "12")
                                                    mMap!!.animateCamera(
                                                        CameraUpdateFactory.newLatLngBounds(
                                                            builder.build(),
                                                            padding
                                                        ), 1000, null
                                                    )

                                                    //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
//                                                        int bottom = 650;
//                                                        mMap.setPadding(150, 150, 150, bottom);
//                                                        Log.e("Google-Animater", "11");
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
                                    })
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
                clearCustomerMarkers()
                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "arrivedSource")
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "arrivedDestination")
                } else {
                    // addCustomerMarker(addCustomerPointA(mMap,source));
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
                }
                if (!isZoomPerform) {
                    driverLocationMarker =
                        getAssignedDriverCarMarkerOptions("1183", moveCarCurrentSource!!)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                } else {
                    driverLocationMarker = getAssignedDriverCarMarkerOptions("1186", driverLatLng)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                }
                val prevLoc = Location("service Provider")
                prevLoc.setLatitude(destination.latitude)
                prevLoc.setLongitude(destination.longitude)
                Log.i("newDest", "" + prevLoc.toString())
                val newLoc = Location("service Provider")
                newLoc.setLatitude(source.latitude)
                newLoc.setLongitude(source.longitude)
                Log.i("newSource", "" + newLoc.toString())

                val rotation = prevLoc.bearingTo(newLoc)
                driverLocationMarker!!.setRotation(rotation)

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
                Log.i(
                    "polySourceLatlong",
                    "" + driverLatLng.latitude + "," + driverLatLng.longitude + "-" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
                Log.i(
                    "polyDestinationLatlong",
                    "" + polyDestinationLatitude + "," + polyDestinationLongitude
                )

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
                                            runOnUiThread(object : Runnable {
                                                override fun run() {
                                                    try {
                                                        if (pathToDropLocationPolyline != null) {
                                                            pathToDropLocationPolyline!!.remove()
                                                        }
                                                        pathToDropLocationPolylineOptions =
                                                            PolylineOptions()

                                                        if (currentStatus == 2) {
                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.dark_blue
                                                                )
                                                            )
                                                                .geodesic(true).zIndex(0f)
                                                        } else {
                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.blue_new
                                                                )
                                                            )
                                                                .geodesic(true).zIndex(0f)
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
                                                            Log.e("Google-Animater", "12")
                                                            mMap!!.animateCamera(
                                                                CameraUpdateFactory.newLatLngBounds(
                                                                    builder.build(),
                                                                    padding
                                                                ), 1000, null
                                                            )

                                                            //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
//                                                        int bottom = 650;
//                                                        mMap.setPadding(150, 150, 150, bottom);
//                                                        Log.e("Google-Animater", "11");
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
                                            })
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
                clearCustomerMarkers()
                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "arrivedSource")
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "arrivedDestination")
                } else {
                    // addCustomerMarker(addCustomerPointA(mMap,source));
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
                }
                if (!isZoomPerform) {
                    driverLocationMarker =
                        getAssignedDriverCarMarkerOptions("1183", moveCarCurrentSource!!)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                } else {
                    driverLocationMarker = getAssignedDriverCarMarkerOptions("1186", driverLatLng)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                }
                val prevLoc = Location("service Provider")
                prevLoc.setLatitude(destination.latitude)
                prevLoc.setLongitude(destination.longitude)
                Log.i("newDest", "" + prevLoc.toString())
                val newLoc = Location("service Provider")
                newLoc.setLatitude(source.latitude)
                newLoc.setLongitude(source.longitude)
                Log.i("newSource", "" + newLoc.toString())

                val rotation = prevLoc.bearingTo(newLoc)
                driverLocationMarker!!.setRotation(rotation)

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
                Log.i(
                    "polySourceLatlong",
                    "" + driverLatLng.latitude + "," + driverLatLng.longitude + "-" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
                Log.i(
                    "polyDestinationLatlong",
                    "" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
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
                            Log.e("SelfServer", successResponses)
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
                                                runOnUiThread(object : Runnable {
                                                    override fun run() {
                                                        try {
                                                            if (pathToDropLocationPolyline != null) {
                                                                pathToDropLocationPolyline!!.remove()
                                                            }
                                                            pathToDropLocationPolylineOptions =
                                                                PolylineOptions()

                                                            if (currentStatus == 2) {
                                                                pathToDropLocationPolylineOptions!!.color(
                                                                    ContextCompat.getColor(
                                                                        mContext,
                                                                        R.color.dark_blue
                                                                    )
                                                                )
                                                                    .geodesic(true).zIndex(0f)
                                                            } else {
                                                                pathToDropLocationPolylineOptions!!.color(
                                                                    ContextCompat.getColor(
                                                                        mContext,
                                                                        R.color.blue_new
                                                                    )
                                                                )
                                                                    .geodesic(true).zIndex(0f)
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
                                                                Log.e("Google-Animater", "12")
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
//                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
//                                                        int bottom = 650;
//                                                        mMap.setPadding(150, 150, 150, bottom);
//                                                        Log.e("Google-Animater", "11");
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
                                                })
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
        Log.e("AnimatefilterPolylineData", type)
        val gson = Gson()
        val mapSequenceData = get(mContext, Preferences.KEY_MAP_SEQUANCE)
        if (!mapSequenceData.equals("", ignoreCase = true)) {
            //  String jsonResponse = "[{\"priorityOrder\": 2,\"mapName\": \"OPENSTREET\",\"info\": {\"URL\": \"https://nominatim.openstreetmap.org/reverse?\",\"paramList\": [\"lat\",\"lon\"]}},{\"priorityOrder\": 1,\"mapName\": \"SELFSERVER\",\"info\": {\"URL\": \"http://maps.in-ride.com:8080/ors/v2/directions/driving-car?\",\"paramList\": [\"start\",\"end\"]}},{\"priorityOrder\": 3,\"mapName\": \"GOOGLE\",\"info\": {\"URL\": \"https://maps.googleapis.com/maps/api/geocode/json?\",\"paramList\": [\"latlng\",\"key\"]}}]";
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority?>?>() {}.getType()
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
        Log.e("typetypetype", driverLatLng.latitude.toString() + "")
        if (getInstance().isOnline()) {
            try {
                clearOtherMarkers()
                //clearCustomerMarkers();
                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointAArrived(mMap!!, source), "arrivedSource")
                    addCustomerMarker(
                        addCustomerPointBArrived(mMap!!, destination),
                        "arrivedDestination"
                    )
                } else {
                    // addCustomerMarker(addCustomerPointA(mMap,source));
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
                }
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
                Log.i(
                    "polySourceLatlong",
                    "" + driverLatLng.latitude + "," + driverLatLng.longitude + "-" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
                Log.i(
                    "polyDestinationLatlong",
                    "" + polyDestinationLatitude + "," + polyDestinationLongitude
                )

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
                                    runOnUiThread(object : Runnable {
                                        override fun run() {
                                            try {
                                                if (pathToDropLocationPolyline != null) {
                                                    pathToDropLocationPolyline!!.remove()
                                                }
                                                pathToDropLocationPolylineOptions =
                                                    PolylineOptions()

                                                if (currentStatus == 2) {
                                                    pathToDropLocationPolylineOptions!!.color(
                                                        ContextCompat.getColor(
                                                            mContext,
                                                            R.color.dark_blue
                                                        )
                                                    )
                                                        .geodesic(true).zIndex(0f)
                                                } else {
                                                    pathToDropLocationPolylineOptions!!.color(
                                                        ContextCompat.getColor(
                                                            mContext,
                                                            R.color.blue_new
                                                        )
                                                    )
                                                        .geodesic(true).zIndex(0f)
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
                                                    Log.e("Google-Animater", "15")
                                                    mMap!!.animateCamera(
                                                        CameraUpdateFactory.newLatLngBounds(
                                                            builder.build(),
                                                            padding
                                                        ), 800, null
                                                    )

                                                    //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
//                                                        int bottom = 650;
//                                                        mMap.setPadding(150, 150, 150, bottom);
//                                                        Log.e("Google-Animater", "11");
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
                                    })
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
                clearOtherMarkers()
                //clearCustomerMarkers();
                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointAArrived(mMap!!, source), "arrivedSource")
                    addCustomerMarker(
                        addCustomerPointBArrived(mMap!!, destination),
                        "arrivedDestination"
                    )
                } else {
                    // addCustomerMarker(addCustomerPointA(mMap,source));
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
                }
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
                Log.i(
                    "polySourceLatlong",
                    "" + driverLatLng.latitude + "," + driverLatLng.longitude + "-" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
                Log.i(
                    "polyDestinationLatlong",
                    "" + polyDestinationLatitude + "," + polyDestinationLongitude
                )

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
                                            runOnUiThread(object : Runnable {
                                                override fun run() {
                                                    try {
                                                        if (pathToDropLocationPolyline != null) {
                                                            pathToDropLocationPolyline!!.remove()
                                                        }
                                                        pathToDropLocationPolylineOptions =
                                                            PolylineOptions()

                                                        if (currentStatus == 2) {
                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.dark_blue
                                                                )
                                                            )
                                                                .geodesic(true).zIndex(0f)
                                                        } else {
                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.blue_new
                                                                )
                                                            )
                                                                .geodesic(true).zIndex(0f)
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
                                                            Log.e("Google-Animater", "15")
                                                            mMap!!.animateCamera(
                                                                CameraUpdateFactory.newLatLngBounds(
                                                                    builder.build(),
                                                                    padding
                                                                ), 800, null
                                                            )

                                                            //                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
//                                                        int bottom = 650;
//                                                        mMap.setPadding(150, 150, 150, bottom);
//                                                        Log.e("Google-Animater", "11");
//                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
                                                        }
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                    }
                                                }
                                            })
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
                clearOtherMarkers()
                //clearCustomerMarkers();
                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointAArrived(mMap!!, source), "arrivedSource")
                    addCustomerMarker(
                        addCustomerPointBArrived(mMap!!, destination),
                        "arrivedDestination"
                    )
                } else {
                    // addCustomerMarker(addCustomerPointA(mMap,source));
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
                }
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
                Log.i(
                    "polySourceLatlong",
                    "" + driverLatLng.latitude + "," + driverLatLng.longitude + "-" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
                Log.i(
                    "polyDestinationLatlong",
                    "" + polyDestinationLatitude + "," + polyDestinationLongitude
                )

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
                            Log.e("SelfServer", successResponses)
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
                                                runOnUiThread(object : Runnable {
                                                    override fun run() {
                                                        try {
                                                            if (pathToDropLocationPolyline != null) {
                                                                pathToDropLocationPolyline!!.remove()
                                                            }
                                                            pathToDropLocationPolylineOptions =
                                                                PolylineOptions()

                                                            if (currentStatus == 2) {
                                                                pathToDropLocationPolylineOptions!!.color(
                                                                    ContextCompat.getColor(
                                                                        mContext,
                                                                        R.color.dark_blue
                                                                    )
                                                                )
                                                                    .geodesic(true).zIndex(0f)
                                                            } else {
                                                                pathToDropLocationPolylineOptions!!.color(
                                                                    ContextCompat.getColor(
                                                                        mContext,
                                                                        R.color.blue_new
                                                                    )
                                                                )
                                                                    .geodesic(true).zIndex(0f)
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
                                                                Log.e("Google-Animater", "15")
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
//                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
//                                                        int bottom = 650;
//                                                        mMap.setPadding(150, 150, 150, bottom);
//                                                        Log.e("Google-Animater", "11");
//                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
                                                            }
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                })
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
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority?>?>() {}.getType()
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
        Log.e("typetypetype", isZoomPerform.toString() + "")
        if (getInstance().isOnline()) {
            try {
                clearCustomerMarkers()
                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "acceptedSource")
                } else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
                    addCustomerMarker(addCustomerPointA(mMap!!, source), "arrivedSource")
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "arrivedDestination")
                } else {
                    // addCustomerMarker(addCustomerPointA(mMap,source));
                    addCustomerMarker(addCustomerPointB(mMap!!, destination), "destination")
                }
                if (!isZoomPerform) {
                    driverLocationMarker =
                        getAssignedDriverCarMarkerOptions("1183", moveCarCurrentSource!!)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                } else {
                    driverLocationMarker = getAssignedDriverCarMarkerOptions("1186", driverLatLng)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                }
                val prevLoc = Location("service Provider")
                prevLoc.setLatitude(destination.latitude)
                prevLoc.setLongitude(destination.longitude)
                Log.i("newDest", "" + prevLoc.toString())
                val newLoc = Location("service Provider")
                newLoc.setLatitude(source.latitude)
                newLoc.setLongitude(source.longitude)
                Log.i("newSource", "" + newLoc.toString())

                val rotation = prevLoc.bearingTo(newLoc)
                driverLocationMarker!!.setRotation(rotation)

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
                    polySourceLatitude = driverLatLng.latitude.toString() + ""
                    polySourceLongitude = driverLatLng.longitude.toString() + ""
                    polyDestinationLatitude = destination.latitude.toString() + ""
                    polyDestinationLongitude = destination.longitude.toString() + ""
                }
                Log.i(
                    "polySourceLatlong",
                    "" + driverLatLng.latitude + "," + driverLatLng.longitude + "-" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
                Log.i(
                    "polyDestinationLatlong",
                    "" + polyDestinationLatitude + "," + polyDestinationLongitude
                )


                Log.i(
                    "polySourceLatlong",
                    "" + driverLatLng.latitude + "," + driverLatLng.longitude + "-" + polyDestinationLatitude + "," + polyDestinationLongitude
                )
                Log.i(
                    "polyDestinationLatlong",
                    "" + polyDestinationLatitude + "," + polyDestinationLongitude
                )


                Log.i("MULTICOLOR===1", "" + polySourceLatitude + "," + polySourceLongitude)
                Log.i(
                    "MULTICOLOR===1",
                    "" + polyDestinationLongitude + "," + polyDestinationLatitude
                )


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
                                    runOnUiThread(object : Runnable {
                                        override fun run() {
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

                                                Log.i(
                                                    "MULTICOLOR===2",
                                                    "" + destination.latitude + "," + destination.longitude
                                                )
                                                Log.i(
                                                    "MULTICOLOR===2",
                                                    "" + sourceLongitude + "," + sourceLatitude
                                                )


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
                                                                runOnUiThread(object : Runnable {
                                                                    override fun run() {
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
                                                                })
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
                                                    Log.e("Google-Animater", "12")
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
                                    })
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
    var timerDriver: Timer? = null
    fun startTimerForLookingDriver() {
        Log.e("startTimerForLookingDriver===", "calling")
        progressLine!!.setMax(40)
        timerDriver = Timer()
        driverTimerTaskETA = object : TimerTask() {
            override fun run() {
                val finalProgress = sessionTimer - 1
                sessionTimer = finalProgress
                progressLine!!.setProgress(sessionTimer)
                Log.e("ssddsfdfds", finalProgress.toString() + "")
                if (finalProgress < 0) {
                    callCancelRequest("TIMER_END")
                    cancelDriverTimer()
                    runOnUiThread(object : Runnable {
                        override fun run() {
                            if (!isFinishing()) dialogLookingDriverTimeout()
                        }
                    })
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
        showTimeoutDialog(this, object : Runnable {
            override fun run() {
                Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                    override fun run() {
                        val intent = Intent(mContext, HomeActivityNew::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                        finish()
                    }
                }, 2500)
            }
        })
    }

    fun callCancelRequest(mType: String) {
        if (getInstance().isOnline()) {
            try {
                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
                val params = HashMap<String, String>()
                val lat = get(this, Preferences.KEY_LATITUDE)
                val longt = get(this, Preferences.KEY_LONGITUDE)
                params.put("access_token", get(mContext, Preferences.ACCESS_TOKEN))
                params.put("os_version", getInstance().osVersion())
                params.put("latitude", "" + lat)
                params.put("longitude", "" + longt)
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put("login_type", "0")
                params.put("session_id", sessionid + "")
                params.put("cancellation_reasons", "changed the plan")

                HomeUtil().putDefaultParams(params)
                Log.i("OTPparams", "" + JSONObject(params as Map<*, *>))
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
                                    logoutUser(mContext, this@ArrvingDriverActivityNew)
                                } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                    if (!isDialodShow()) {
                                        somethingWentWrongDialog()
                                    }
                                } else {
                                    if (mType == "BUTTON_CLICK") {
                                        val intent = Intent(mContext, HomeActivityNew::class.java)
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
                params.put("access_token", get(mContext, Preferences.ACCESS_TOKEN))
                params.put("device_name", getInstance().deviceName())
                params.put("os_version", getInstance().osVersion())
                params.put("country", getInstance().country())
                params.put("latitude", "" + lat)
                params.put("longitude", "" + longt)
                // params.put("client_id", Config.getAutosClientId());
                params.put("login_type", "0")
                params.put("device_token", get(mContext, Preferences.KEY_DEVICE_TOKEN))

                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));
                HomeUtil().putDefaultParams(params)
                Log.i("OTPparams", "" + JSONObject(params as Map<*, *>))
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val resultCall = apiInterface.loginUsingAccessToken(params)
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
                                    bottomSheetBehavior!!.setDraggable(true)
                                    tvCancelRide!!.setText(
                                        mContext.getResources().getString(R.string.cancel_ride)
                                    )
                                    val gson = Gson()
                                    val successResponse = gson.toJson(response.body())
                                    Log.i("ResponseLogin - ", successResponse)

                                    if (get(
                                            mContext,
                                            Preferences.ENCRYPTION_URLS
                                        ).contains("login_using_access_token")
                                    ) {
                                        val decryptedData = decrypt(response.body()!!.encryptedData)
                                        val mDataResponse =
                                            gson.fromJson<Datum?>(decryptedData, Datum::class.java)
                                        response.body()!!.data = mDataResponse
                                    }


                                    if (response.body()!!.data!!.locale != null && response.body()!!.data!!.locale != "") {
                                        Preferences.save(
                                            mContext,
                                            Preferences.KEY_LANGUAGE,
                                            response.body()!!.data!!.locale!!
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

                                    if (response.body()!!.data!!.mapPriority != null) {
                                        var mapPriorities: ArrayList<MapPriority?>? =
                                            ArrayList<MapPriority?>()
                                        mapPriorities =
                                            response.body()!!.data!!.mapPriority as ArrayList<MapPriority?>?
                                        val gsonMap = Gson()
                                        val mapPrioritiesJson = gsonMap.toJson(mapPriorities)
                                        Log.i("mapPrioritiesJson-", mapPrioritiesJson)
                                        save(
                                            mContext,
                                            Preferences.KEY_MAP_SEQUANCE,
                                            mapPrioritiesJson
                                        )
                                    } else {
                                        save(mContext, Preferences.KEY_MAP_SEQUANCE, "")
                                    }


                                    if (response.body()!!.data!!.session_timer != null) {
                                        sessionTimer = response.body()!!.data!!.session_timer!!
                                    }

                                    save(mContext, Preferences.LAST_RIDE_DATA, "")
                                    save(mContext, Preferences.LAST_SESSION_DATA, "")
                                    save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")

                                    if (response.body()!!.data!!.userCurrentStatus != null &&
                                        response.body()!!.data!!.userCurrentStatus!!.flag == 132
                                    ) {
                                        val lastEngagementInfo =
                                            response.body()!!.data!!.userCurrentStatus!!.lastEngagementInfo!![0]
                                        val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                                        if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status || EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status) {
                                            save(
                                                mContext,
                                                Preferences.LAST_ENGAGEMENT_DATA,
                                                mLastEngagmentData
                                            )
                                            changeScreenAsPerRideStatus()
                                        } else {
                                            save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                            Handler(Looper.getMainLooper()).postDelayed(Runnable {
                                                if (response.body()!!.data!!.forceUpdate != null) {
                                                    if (response.body()!!.data!!.forceUpdate!!.cur_version != null) {
                                                        if (response.body()!!.data!!.forceUpdate!!.cur_version == getInstance().appVersion()) {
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
                                    } else if (response.body()!!.data!!.userCurrentStatus != null &&
                                        (response.body()!!.data!!.userCurrentStatus!!.flag == 402 ||
                                                response.body()!!.data!!.userCurrentStatus!!.flag == 105)
                                    ) {
                                        val userCurrentStatus =
                                            response.body()!!.data!!.userCurrentStatus
                                        sessionid = userCurrentStatus!!.sessionId.toString() + ""
                                        tvCancelRide!!.setText(
                                            mContext.getResources()
                                                .getString(R.string.cancel_request)
                                        )
                                        tvPickup2!!.setText(userCurrentStatus.pickupLocationAddress)
                                        tvDropLoc!!.setText(userCurrentStatus.dropLocationAddress)
                                        textViewPayAmount!!.setText(userCurrentStatus.currency + "" + userCurrentStatus.finalSettledFare)
                                        tvRemainingMessage!!.setText(userCurrentStatus.payment_description)

                                        if (userCurrentStatus.rebooked_after_cancel == 1) {
                                            rr_card_one!!.setVisibility(View.GONE)
                                            rr_card_two_looking!!.setVisibility(View.VISIBLE)
                                            bottomSheetBehavior!!.setDraggable(false)
                                            bottomSheetBehavior!!.setState(BottomSheetBehavior.STATE_EXPANDED)

                                            rrUpdateFare!!.setVisibility(View.GONE)
                                            buttonInrideAudio!!.setVisibility(View.GONE)
                                            buttonCallDriver!!.setVisibility(View.GONE)
                                            llDropLocationFinal!!.setVisibility(View.GONE)
                                            startTimerForLookingDriver()
                                        } else {
                                            callCancelRequest("BUTTON_CLICK")
                                        }
                                    } else if (response.body()!!.data!!.userCurrentStatus != null &&
                                        response.body()!!.data!!.userCurrentStatus!!.flag == 134
                                    ) {
                                        save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                        val lastRide =
                                            response.body()!!.data!!.userCurrentStatus!!.lastRide
                                        val mLastRideData = gson.toJson(lastRide)
                                        save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
                                        cancelETATime()
                                        val intent =
                                            Intent(mContext, RatingScreenActivityNew::class.java)
                                        startActivity(intent)
                                        finishAffinity()
                                    } else {
                                        save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                        Handler(Looper.getMainLooper()).postDelayed(Runnable {
                                            if (response.body()!!.data!!.forceUpdate != null) {
                                                if (response.body()!!.data!!.forceUpdate!!.cur_version != null) {
                                                    if (response.body()!!.data!!.forceUpdate!!.cur_version == getInstance().appVersion()) {
                                                        RedirectToHome("1")
                                                    }
                                                } else {
                                                    RedirectToHome("1")
                                                }
                                            } else {
                                                if (type == "7") {
                                                    val `in` = Intent(
                                                        mContext,
                                                        HomeActivityNew::class.java
                                                    )
                                                    `in`.putExtra("RideCancel", "Yes")
                                                    startActivity(`in`)
                                                    finishAffinity()
                                                } else {
                                                    RedirectToHome("1")
                                                }
                                            }
                                        }, 1000)
                                    }
                                } else if (response.body()!!.flag == 401) {
                                    logoutUser()
                                } else {
                                    if (response.body()!!.data!!.forceUpdate != null) {
                                        if (response.body()!!.data!!.forceUpdate!!.cur_version != null) {
                                            if (response.body()!!.data!!.forceUpdate!!.cur_version == getInstance().appVersion()) {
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
                val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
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
            val intent = Intent(mContext, HomeActivityNew::class.java)
            startActivity(intent)
            finishAffinity()
            overridePendingTransition(R.anim.left_in, R.anim.left_out)
        } else if (from.equals("2", ignoreCase = true)) {
            val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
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
                notificationIntent = Intent(context, SplashScreenActivityNew::class.java)
            } else {
                Log.i("NTS_NEW", "GCMIntentService : notificationManager :2")
                notificationIntent = Intent(context, ChooseLoginActivityNew::class.java)
            }
            notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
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
            builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.setPriority(Notification.COLOR_DEFAULT)
            }
            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
            val notification = builder.build()

            //hideSmallIcon(notification);
            if (MyApplication.appMinimized) {
                notificationManager.notify(2090, notification)
            } else {
                if (MyApplication.appActivity == "com.inride.client.activity.ArrvingDriverActivity") {
                } else {
                    Log.v("SHUBHAMmessage2222", "Inn")
                    notificationManager.notify(1, notification)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onLocationChanged(location: Location) {
        Log.e("GettingCurrentLocation", "" + location.getLatitude())
        Log.e("--", "shubhamjain" + location.getLatitude())
        if (location != null) {
            save(this, Preferences.KEY_LATITUDE, location.getLatitude().toString())
            save(this, Preferences.KEY_LONGITUDE, location.getLongitude().toString())
        }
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
            Log.e("cancelETATime", "cancelETATime")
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