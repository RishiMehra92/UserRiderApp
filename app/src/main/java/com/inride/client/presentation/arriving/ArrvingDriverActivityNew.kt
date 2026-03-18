package com.inride.client.presentation.arriving

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import android.Manifest
import android.graphics.drawable.ColorDrawable
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.messaging.FirebaseMessaging
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import android.graphics.drawable.Drawable
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.app.Notification
import android.app.PendingIntent
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.*
import com.inride.client.R
import com.inride.client.domain.models.*
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.verifyOTP.*
import com.inride.client.core.util.DateOperations
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.activity.*
import com.inride.client.core.common.*
import com.inride.client.core.fcm.*
import com.inride.client.home.movecar.AnimationCarUtils
import com.inride.client.core.location.IBaseLocationListener
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.changelocation.ChangeDropLocationActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.home.helper.CancelRideHelper
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.*
import com.inride.client.core.network.socket.CustomerArrivedSocket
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
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.ceil
import com.inride.client.core.base.BaseActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class ArrvingDriverActivityNew :
    BaseActivity(),
    OnMapReadyCallback,
    IBaseLocationListener {

    private val viewModel: ArrvingDriverViewModel by viewModels()

    // Map
    internal var mMap: GoogleMap? = null
    private var mapFragment: SupportMapFragment? = null
    internal var driverLocationMarker: Marker? = null
    private var carImageIcon: Bitmap? = null

    // Polyline
    private var pathToDropLocationPolylineOptions: PolylineOptions? = null
    private var pathToDropLocationPolyline: Polyline? = null

    // Car animation
    private var moveCarInitialSource: LatLng? = null
    internal var moveCarCurrentSource: LatLng? = null
    private var moveCarDestination: LatLng? = null
    private var pastLatLong: LatLng? = null
    private var currentLatLong: LatLng? = null
    private var numberOfAttempts = 0

    // Markers
    private val markersCustomers = ArrayList<Marker>()
    internal var screenHeight = 0

    // Timers
    private var timerDriver: Timer? = null
    private var driverTimerTaskETA: TimerTask? = null
    private var handlerCancelRefresh: Handler? = null
    private var runnableCancelRefresh: Runnable? = null
    private var handlerHourly: Handler? = null
    private var runnableHourly: Runnable? = null

    // Local state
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
    private var differenceInDays = 0L

    // Engagement data
    private var lastEngagementInfo: LastEngagementInfo? = null
    private var engagementID = ""
    private var driverID = ""
    private var driverNumber = ""
    private var driverName = ""
    private var driverCarPlate = ""
    private var shareEncryptedId = ""
    private var userimage = ""

    // Location
    private var sourceLatitude = 0.0
    private var sourceLongitude = 0.0
    private var destinationLatitude = 0.0
    private var destinationLongitude = 0.0
    private var driverLatitude = 0.0
    private var driverLongitude = 0.0
    private var rorLatitude = 0.0
    private var rorLongitude = 0.0

    // Dialogs
    private var bottomSheetDialog: BottomSheetDialog? = null
    private var dialogOffer: Dialog? = null
    private lateinit var cancelRideHelper: CancelRideHelper

    // Compose state
    private val showSafetyPanel = mutableStateOf(false)
    private val showRebookLooking = mutableStateOf(false)
    private val safetyMessage = mutableStateOf("")
    private val sessionProgress = mutableStateOf(0)

    companion object {
        const val HOME_MARKER_ZINDEX = 2.0f
        private var timerForUpdateETA: Timer? = null
        private var timeTaskForUpdateEta: TimerTask? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_arriving_driver_compose)

        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        screenHeight = displayMetrics.heightPixels

        cancelRideHelper = CancelRideHelper(this)
        mapFragment =
            supportFragmentManager.findFragmentById(R.id.googleMap) as? SupportMapFragment

        // Firebase token
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful && task.isComplete) {
                Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, task.result)
            }
        }

        // Setup ComposeView
        val composeView = findViewById<ComposeView>(R.id.composeView)
        composeView.setContent {
            InRideTheme {
                ArrvingDriverComposeScreen()
            }
        }

        // Collect events
        collectEvents()

        // Initial API call
        val lastSessionData = Preferences.get(this, Preferences.LAST_SESSION_DATA)
        if (!lastSessionData.isNullOrEmpty()) {
            callApiLoginAccessToken(this, "")
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun ArrvingDriverComposeScreen() {
        val uiState by viewModel.uiState.collectAsState()
        val scaffoldState = rememberBottomSheetScaffoldState()
        val showSafety by remember { showSafetyPanel }
        val rebookLooking by remember { showRebookLooking }
        val safetyMsg by remember { safetyMessage }
        val progress by remember { sessionProgress }

        Box(modifier = Modifier.fillMaxSize()) {
            androidx.compose.material3.BottomSheetScaffold(
                scaffoldState = scaffoldState,
                sheetContent = {
                    ArrvingDriverBottomSheetContent(
                        uiState = uiState,
                        showRebookLooking = rebookLooking,
                        sessionProgress = progress,
                        sessionMax = 40,
                        onCallDriverClick = { callDriver() },
                        onChatClick = { openChat() },
                        onAudioCallClick = { openAudioCall() },
                        onCancelRideClick = { handleCancelRideClick() },
                        onUpdateFareClick = { openUpdateFareDialog() },
                        onDropLocationClick = { openDropLocationChange() },
                        onSafetyClick = { showSafetyPanel.value = true },
                        onCurrentPolylineClick = { animateToCurrent() },
                        onShareRideClick = { shareRideDetails() }
                    )
                },
                sheetPeekHeight = 280.dp,
                containerColor = ComposeColor.Transparent,
                sheetContainerColor = InRideColors.White,
                sheetShape = androidx.compose.foundation.shape.RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CurrentPolylineFab(
                        visible = uiState.showCurrentPolylineBtn,
                        onClick = { animateToCurrent() }
                    )
                }
            }

            if (showSafety) {
                SafetyPanel(
                    isEmergencyActive = uiState.isEmergencyActive,
                    isSafetyLoading = uiState.isSafetyLoading,
                    safetyMessage = safetyMsg,
                    onCallEmergencyClick = { com.inride.client.core.common.Utils.openCallIntent(this@ArrvingDriverActivityNew, "911") },
                    onActivateSafetyClick = { EmergencyAlertAPI() },
                    onDeactivateSafetyClick = { EmergencyAlertDisableAPI() },
                    onShareRideClick = { shareRideDetails() },
                    onCloseClick = { showSafetyPanel.value = false }
                )
            }
        }
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            viewModel.events.filterNotNull().collect { event ->
                handleEvent(event)
            }
        }
    }

    private fun handleEvent(event: ArrvingDriverEvent) {
        when (event) {
            is ArrvingDriverEvent.ShowToast -> {
                Toast.makeText(this, event.message, Toast.LENGTH_SHORT).show()
            }
            is ArrvingDriverEvent.NavigateToHome -> {
                val intent = Intent(this, HomeActivityNew::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
                finishAffinity()
            }
            ArrvingDriverEvent.NavigateToRating -> {
                cancelETATime()
                startActivity(Intent(this, RatingScreenActivityNew::class.java))
                finishAffinity()
            }
            ArrvingDriverEvent.NavigateToLogin -> {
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
                fromUpdatefare = true
            }
            ArrvingDriverEvent.ShowSomethingWentWrong -> {
                if (!isDialodShow()) somethingWentWrongDialog()
            }
            is ArrvingDriverEvent.ShowError -> {
                Toast.makeText(this, event.message, Toast.LENGTH_SHORT).show()
            }
            is ArrvingDriverEvent.StartLookingDriverTimer -> {
                sessionTimer = event.sessionTimer
                startTimerForLookingDriver()
            }
            ArrvingDriverEvent.RefreshLoginData -> {
                callApiLoginAccessToken(this, "")
            }
        }
    }

    private fun changeScreenAsPerRideStatus() {
        val engData = Preferences.get(this, Preferences.LAST_ENGAGEMENT_DATA)
        if (engData.isNullOrEmpty()) {
            redirectToHome("false")
            return
        }

        val gson = GsonBuilder().create()
        lastEngagementInfo = gson.fromJson(engData, object : TypeToken<LastEngagementInfo>() {}.type)
        val engagement = lastEngagementInfo ?: return

        // Load into ViewModel
        viewModel.loadEngagementData()

        // Extract local variables for map operations
        engagement.driverId?.let { driverID = "$it" }
        engagement.engagementId?.let { engagementID = "$it" }
        engagement.phoneNo?.let { driverNumber = it }
        engagement.userName?.let { driverName = it }
        engagement.driverCarNo?.let { driverCarPlate = it }
        engagement.encrypted?.let { shareEncryptedId = it }
        engagement.userImage?.let { userimage = it }
        currentStatus = engagement.status ?: 0
        isRoR = (currentStatus == EngagementStatus.RIDE_ON_RIDE.ordinal)

        sourceLatitude = engagement.pickupLatitude ?: 0.0
        sourceLongitude = engagement.pickupLongitude ?: 0.0
        driverLatitude = engagement.currentLocationLatitude ?: 0.0
        driverLongitude = engagement.currentLocationLongitude ?: 0.0
        destinationLatitude = engagement.opDropLatitude ?: 0.0
        destinationLongitude = engagement.opDropLongitude ?: 0.0
        rorLatitude = engagement.ror_latitude ?: 0.0
        rorLongitude = engagement.ror_longitude ?: 0.0

        // Load map after delay
        Handler(Looper.getMainLooper()).postDelayed({
            mapFragment?.getMapAsync(this)
        }, 900)

        // Status-specific timers
        when (currentStatus) {
            EngagementStatus.ACCEPTED.ordinal -> {
                startShowingETA()
            }
            EngagementStatus.RIDE_ON_RIDE.ordinal -> {
                startShowingETA()
            }
            EngagementStatus.ARRIVED.ordinal -> {
                initiateCancelTimer(engagement)
                startShowingETA()
            }
            EngagementStatus.STARTED.ordinal -> {
                startShowingETA()
                if (engagement.slot_matched != null && engagement.slot_matched != 0) {
                    initiateHourlyTimer()
                }
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap?.apply {
            setMapStyle(MapStyleOptions.loadRawResourceStyle(this@ArrvingDriverActivityNew, R.raw.map_style))
            moveCarInitialSource = LatLng(sourceLatitude, sourceLongitude)
            moveCarDestination = LatLng(destinationLatitude, destinationLongitude)
            clear()
            setPadding(10, 0, 0, 200)
            uiSettings.isRotateGesturesEnabled = false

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
                    addCustomerMarker(addCustomerPointAArrived(this, moveCarInitialSource!!), "arrivedSource")
                    driverLocationMarker = getAssignedDriverCarMarkerOptions("1183", driverLatLng)
                    addCustomerMarker(driverLocationMarker!!, "driverMarker")
                }
                else -> {
                    filterPolylineData("3", driverLatLng, moveCarInitialSource!!, moveCarDestination!!, true)
                }
            }

            moveCamera(CameraUpdateFactory.newLatLngZoom(moveCarInitialSource!!, 14f))

            setOnCameraIdleListener {
                uiSettings.isScrollGesturesEnabled = true
                uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = true
            }
        }
    }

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
                getArriveTextBitmapSvg(this@ArrvingDriverActivityNew, "${getString(R.string.arriving_in_time)} $timeToReach${getString(R.string.mins)}", 15)))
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
        if (!MyApplication.getInstance().isOnline()) return
        try {
            clearCustomerMarkers()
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

            val prevLoc = Location("service Provider").apply { latitude = destination.latitude; longitude = destination.longitude }
            val newLoc = Location("service Provider").apply { latitude = source.latitude; longitude = source.longitude }
            driverLocationMarker?.rotation = prevLoc.bearingTo(newLoc)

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
                                            color(ContextCompat.getColor(this@ArrvingDriverActivityNew,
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
        if (!MyApplication.getInstance().isOnline()) return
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
                                    color(ContextCompat.getColor(this@ArrvingDriverActivityNew,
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
        if (!MyApplication.getInstance().isOnline()) return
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
                                    color(ContextCompat.getColor(this@ArrvingDriverActivityNew,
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

    private fun AnimatefilterPolylineData(type: String, pastLL: LatLng, currentLL: LatLng, moveCurrent: LatLng, moveInitial: LatLng, moveDest: LatLng, isZoom: Boolean) {
        val driverLatLng = LatLng(driverLatitude, driverLongitude)
        filterPolylineData(type, driverLatLng, moveInitial, moveDest, false)
    }

    private fun updateDriverMarkerPosition(position: LatLng) {
        driverLocationMarker?.position = position
        driverLatitude = position.latitude
        driverLongitude = position.longitude
    }

    @SuppressLint("MissingPermission")
    private fun callApiLoginAccessToken(mContext: Context, type: String) {
        val lastSessionData = Preferences.get(mContext, Preferences.LAST_SESSION_DATA)
        if (lastSessionData.isNullOrEmpty()) {
            redirectToHome("false")
            return
        }

        if (!MyApplication.getInstance().isOnline()) return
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
                            val gson = Gson()
                            Log.i("ResponseLogin - ", gson.toJson(body))

                            val encryptionUrls = Preferences.get(mContext, Preferences.ENCRYPTION_URLS) ?: ""
                            if (encryptionUrls.contains("login_using_access_token")) {
                                val decryptedData = EncryptionUtils.decrypt(body.encryptedData)
                                val mDataResponse = gson.fromJson(decryptedData, Datum::class.java)
                                body.data = mDataResponse
                            }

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

                            val mapPriorities = body.data?.mapPriority
                            if (mapPriorities != null) {
                                val mapJson = Gson().toJson(mapPriorities)
                                Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, mapJson)
                            } else {
                                Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, "")
                            }

                            body.data?.session_timer?.let { sessionTimer = it }

                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
                            Preferences.save(mContext, Preferences.LAST_SESSION_DATA, "")
                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")

                            val userStatus = body.data?.userCurrentStatus
                            when {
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
                                userStatus != null && (userStatus.flag == 402 || userStatus.flag == 105) -> {
                                    sessionid = "${userStatus.sessionId}"

                                    if (userStatus.rebooked_after_cancel == 1) {
                                        showRebookLooking.value = true
                                        startTimerForLookingDriver()
                                    } else {
                                        callCancelRequest("BUTTON_CLICK")
                                    }
                                }
                                userStatus != null && userStatus.flag == 134 -> {
                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                    val lastRide = userStatus.lastRide
                                    Preferences.save(mContext, Preferences.LAST_RIDE_DATA, gson.toJson(lastRide))
                                    cancelETATime()
                                    startActivity(Intent(mContext, RatingScreenActivityNew::class.java))
                                    finishAffinity()
                                }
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

    private fun callCancelRequest(mType: String) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
            val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
            val params = HashMap<String, String>().apply {
                put("access_token", Preferences.get(this@ArrvingDriverActivityNew, Preferences.ACCESS_TOKEN))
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
                    Preferences.save(this@ArrvingDriverActivityNew, Preferences.LAST_SESSION_DATA, "")
                    try {
                        if (response?.body() != null) {
                            val jObj = JSONObject(response.body().toString())
                            val flag = jObj.getInt("flag")
                            if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                                Utils.logoutUser(this@ArrvingDriverActivityNew, this@ArrvingDriverActivityNew)
                            } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal) {
                                if (!isDialodShow()) somethingWentWrongDialog()
                            } else {
                                if (mType == "BUTTON_CLICK") {
                                    val intent = Intent(this@ArrvingDriverActivityNew, HomeActivityNew::class.java).apply {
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

    private fun callAcceptUpdatedFareRide(rideId: Long, fare: String, mDialog: Dialog) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@ArrvingDriverActivityNew, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("login_type", "0")
                put("latitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE))
                put("current_latitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE))
                put("current_longitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE))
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
                        } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal) {
                            if (!isDialodShow()) somethingWentWrongDialog()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                            Utils.logoutUser(this@ArrvingDriverActivityNew, this@ArrvingDriverActivityNew)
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

    private fun callDeclinedUpdatedFareRide(rideId: Long, fare: String, mDialog: Dialog) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@ArrvingDriverActivityNew, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("login_type", "0")
                put("latitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE))
                put("current_latitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE))
                put("current_longitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE))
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
                            Utils.logoutUser(this@ArrvingDriverActivityNew, this@ArrvingDriverActivityNew)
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

    private fun updateOfferFareByCustomer(fare: String) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@ArrvingDriverActivityNew, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("login_type", "0")
                put("latitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE))
                put("current_latitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE))
                put("current_longitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE))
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
                            bottomSheetDialog?.dismiss()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                            Utils.logoutUser(this@ArrvingDriverActivityNew, this@ArrvingDriverActivityNew)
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

    private fun EmergencyAlertAPI() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val params = HashMap<String, String>().apply {
                put(Constants.KEY_ACCESS_TOKEN, Preferences.get(this@ArrvingDriverActivityNew, Preferences.ACCESS_TOKEN))
                put(Constants.KEY_ENGAGEMENT_ID, engagementID)
                put("product_type", "1")
                put("latitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE))
                put("client_id", "EEBUOvQq7RRJBxJm")
            }
            HomeUtil.addDefaultParams(params)

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.emergencyAlert(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        if (jObj.has("flag")) {
                            val flag = jObj.getInt("flag")
                            if (ApiResponseFlags.ACTION_RIDE.ordinal == flag) {
                                safetyMessage.value = getString(R.string.operation_team_call)
                                Preferences.save(this@ArrvingDriverActivityNew, Preferences.KEY_EMERGENCY, "1")
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                                Utils.logoutUser(this@ArrvingDriverActivityNew, this@ArrvingDriverActivityNew)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(this@ArrvingDriverActivityNew, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun EmergencyAlertDisableAPI() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val params = HashMap<String, String>().apply {
                put(Constants.KEY_ACCESS_TOKEN, Preferences.get(this@ArrvingDriverActivityNew, Preferences.ACCESS_TOKEN))
                put(Constants.KEY_ENGAGEMENT_ID, engagementID)
                put("product_type", "1")
                put("latitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE))
                put("client_id", "EEBUOvQq7RRJBxJm")
            }
            HomeUtil.addDefaultParams(params)

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.emergencyAlertDisable(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        if (jObj.has("flag")) {
                            val flag = jObj.getInt("flag")
                            if (ApiResponseFlags.ACTION_RIDE.ordinal == flag) {
                                Preferences.save(this@ArrvingDriverActivityNew, Preferences.KEY_EMERGENCY, "0")
                                showSafetyPanel.value = false
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal || flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal) {
                                Utils.logoutUser(this@ArrvingDriverActivityNew, this@ArrvingDriverActivityNew)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(this@ArrvingDriverActivityNew, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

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

    private fun openUpdateFareDialog(message: String = "", rideId: Int = 0, fare: String = "") {
        if (rideId != 0) {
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
        } else {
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
            val etOfferPrice = bottomSheetDialog!!.findViewById<EditText>(R.id.etOfferPrice)
            etOfferPrice?.requestFocus()
            val txtfare = bottomSheetDialog!!.findViewById<TextView>(R.id.txtfare)
            txtfare?.text = getString(R.string.update_fare)
            val tvCurrency = bottomSheetDialog!!.findViewById<TextView>(R.id.tvCurrency)
            tvCurrency?.text = lastEngagementInfo?.currency

            bottomSheetDialog?.show()
            bottomSheetDialog?.behavior?.isDraggable = false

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
                            if (!Preferences.getBool(this@ArrvingDriverActivityNew, Preferences.KEY_IS_SOCKET)) {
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

    @SuppressLint("MissingPermission")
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
                val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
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
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val mRequestETAModel = RequestETAModel().apply {
                engagementId = engagementID
                locale = Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LANGUAGE)
                latitude = Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LATITUDE)
                longitude = Preferences.get(this@ArrvingDriverActivityNew, Preferences.KEY_LONGITUDE)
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

                            val lat = mDataObj.getDouble("start_latitude")
                            val lngg = mDataObj.getDouble("start_longitude")
                            driverLatitude = lat
                            driverLongitude = lngg

                            if (mDataObj.getInt("status") != currentStatus) {
                                callApiLoginAccessToken(this@ArrvingDriverActivityNew, "")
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
            }
        } else {
            val millisUntilFinished = DateOperations.getTimeDifference(
                Preferences.get(this, Preferences.RIDE_ARRIVED_5_MINTIME), currentDateandTime
            )
            if (millisUntilFinished <= 0) {
                elapsedTime = 0L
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
            }
        } else {
            val millisUntilFinished = DateOperations.getTimeDifference(
                Preferences.get(this, Preferences.RIDE_HOURLY_AFTER_COMPLETED), currentDateandTime
            )
            if (millisUntilFinished <= 0) {
                elapsedTimeHourly = 0L
            }
        }
    }

    fun startTimerForLookingDriver() {
        Log.e("startTimerForLookingDriver===", "calling")
        elapsedTime = 0L
        sessionProgress.value = 0

        handlerCancelRefresh = Handler(Looper.getMainLooper())
        runnableCancelRefresh = object : Runnable {
            override fun run() {
                sessionProgress.value = (elapsedTime / 1000).toInt()
                if (sessionProgress.value >= sessionTimer) {
                    handlerCancelRefresh?.removeCallbacks(this)
                    showRebookLooking.value = false
                    redirectToHome("false")
                } else {
                    elapsedTime += 1000
                    handlerCancelRefresh?.postDelayed(this, 1000)
                }
            }
        }
        handlerCancelRefresh?.postDelayed(runnableCancelRefresh!!, 1000)
    }

    fun cancelDriverTimer() {
        timerDriver?.cancel()
        timerDriver?.purge()
        timerDriver = null
        driverTimerTaskETA?.cancel()
        driverTimerTaskETA = null
    }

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
                Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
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
                if (MyApplication.appActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivity") {
                    notificationManager?.notify(1, notification)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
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

    private fun getFormattedDateTime(scheduleDateTime: String): String {
        val date = DateOperations.parseDateChange(scheduleDateTime)
        return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
    }

    private fun getFormattedCurrentDateTime(scheduleDateTime: String): String {
        val date = DateOperations.CurrentDateChange(scheduleDateTime)
        return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
    }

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
                // Chat badge
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 308) {
                if (jObj.has("fare")) {
                    fromUpdatefare = true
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
                // Chat badge
            }
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 308) {
                if (jObj.has("fare")) {
                    fromUpdatefare = true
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

    private fun callDriver() {
        com.inride.client.core.common.Utils.openCallIntent(this, driverNumber)
    }

    private fun openChat() {
        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra("engagementID", engagementID)
            putExtra("customerID", "")
            putExtra("DriverID", driverID)
            putExtra("customerName", driverName)
            putExtra("vehicle_detail", driverCarPlate)
            putExtra("userImage", userimage)
        }
        startActivity(intent)
    }

    private fun openAudioCall() {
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

    private fun handleCancelRideClick() {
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
    }

    private fun openDropLocationChange() {
        islocationUpdate = false
        val i = Intent(this, ChangeDropLocationActivityNew::class.java).apply {
            putExtra("screen", "arrving")
            putExtra("engagement_id", engagementID)
        }
        startActivityForResult(i, 101)
    }

    private fun animateToCurrent() {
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

    private fun shareRideDetails() {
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

    override fun onStart() {
        super.onStart()
        EventBus.getDefault().register(this)
    }

    override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()?.connectSocket(this)
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.connectSocket(this)
        changeScreenAsPerRideStatus()
        callApiLoginAccessToken(this, "")
    }

    override fun onPause() {
        super.onPause()
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.disconnectSocket()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        cancelETATime()
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()?.disconnectSocket()
    }

    override fun onBackPressed() {
        val startMain = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(startMain)
        finishAffinity()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101) {
            if (data != null) {
                islocationUpdate = true
                destinationLatitude = data.getStringExtra("drop_lat")?.toDoubleOrNull() ?: 0.0
                destinationLongitude = data.getStringExtra("drop_long")?.toDoubleOrNull() ?: 0.0
                callApiLoginAccessToken(this, "")
            }
        }
    }

    override fun onLocationChanged(location: Location) {
        Log.e("GettingCurrentLocation", "${location.latitude}")
        Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
        Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
    }

    override fun onProviderDisabled() {}

    override fun onProviderEnabled() {}

    override fun onGpsStatusChanged(event: Int) {}
}
