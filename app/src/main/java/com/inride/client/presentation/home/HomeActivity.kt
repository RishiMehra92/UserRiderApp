package com.inride.client.presentation.home

import android.Manifest
import android.Manifest.permission
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.location.Location
import android.location.LocationManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.os.SystemClock
import android.text.Editable
import android.text.TextWatcher
import android.util.DisplayMetrics
import android.util.Log
import com.inride.client.core.util.AppLogger
import android.view.Menu
import android.view.MotionEvent
import android.view.View
import android.view.View.OnFocusChangeListener
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.drawerlayout.widget.DrawerLayout.DrawerListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.airbnb.lottie.LottieAnimationView
import com.facebook.shimmer.Shimmer.AlphaHighlightBuilder
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.common.api.Status
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.OnMarkerClickListener
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.AutocompleteSupportFragment
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.fetchaddress.Recent
import com.inride.client.domain.models.fetchaddress.SavedAddress
import com.inride.client.domain.models.hometab.Datum
import com.inride.client.domain.models.hometab.List
import com.inride.client.domain.models.hometab.MessageEvent
import com.inride.client.domain.models.regionfare.Driver
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.settingModel.CityHourlyRate
import com.inride.client.domain.models.settingModel.RegionImage
import com.inride.client.domain.models.settingModel.SideMenu
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.presentation.schedule.ScheduleNewModel
import com.inride.client.R
import com.inride.client.core.util.AppKillService
import com.inride.client.presentation.adapters.VehiclesRegionAdapterHelper
import com.inride.client.presentation.adapters.VehiclesSecondRegionAdapterHelper
import com.inride.client.presentation.adapters.ViewPager2Adapter
import com.inride.client.core.util.AppToast
import com.inride.client.core.common.Preferences
import androidx.lifecycle.repeatOnLifecycle
import com.inride.client.core.common.PushFlags
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.core.common.TopSheetBehavior
import com.inride.client.core.common.TouchableMapFragment
import com.inride.client.core.common.WhereToKeyboardMode
import com.inride.client.databinding.ActivityHomeBinding
import com.inride.client.core.location.IBaseLocationListener
import com.inride.client.presentation.wallet.AddDifferenceWalletActivity
import com.inride.client.presentation.wallet.WalletBalanceActivity
import com.inride.client.presentation.wallet.RechargeWalletActivity
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.socket.CustomerRequestSocket
import com.inride.client.presentation.home.helper.RideStateManager
import com.inride.client.presentation.home.helper.HomeRidePanel
import com.inride.client.presentation.home.helper.ActiveRideMapHelper
import com.makeramen.roundedimageview.RoundedImageView
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.hometab.AddressUpdateEvent
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import retrofit2.Response
import kotlin.Array
import kotlin.Boolean
import kotlin.CharSequence
import kotlin.Double
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.arrayOf
import kotlin.math.ceil
import kotlin.plus
import com.google.android.libraries.places.api.model.Place.Field
import com.inride.client.core.base.BaseActivity
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.startbid.StartBidActivity
import com.inride.client.presentation.offeryourfare.OfferYourFareActivity
import com.inride.client.presentation.home.helper.ApiHelper
import com.inride.client.presentation.home.helper.MapHelper
import com.inride.client.presentation.home.helper.BottomSheetHelper
import com.inride.client.presentation.home.helper.DriverHelper
import com.inride.client.presentation.home.helper.OpenStreetGeoCodeHelper
import com.inride.client.presentation.home.helper.NotificationHelper
import com.inride.client.presentation.home.helper.ScheduleHelper
import com.inride.client.presentation.home.helper.SideDrawerHelper
import com.inride.client.presentation.home.helper.MarkeetingHelper
import com.inride.client.presentation.home.helper.MarkerHelper
import com.inride.client.presentation.home.helper.WhereToHelper
import com.inride.client.presentation.home.ui.VehicleRegionList
import com.inride.client.presentation.home.ui.WhereToCard
import com.inride.client.presentation.home.ui.WhereToUiState
import com.inride.client.presentation.home.ui.HomeInitialCallbacks
import com.inride.client.presentation.home.ui.HomeTabListContent
import com.inride.client.presentation.home.ui.InAppPopupBanner
import com.inride.client.presentation.home.ui.InAppPopupUiState
import com.inride.client.presentation.home.ui.DestinationSearchBar
import com.inride.client.presentation.home.ui.ActionRow
import com.inride.client.presentation.home.ui.PromoBanner
import com.inride.client.presentation.home.ui.PromoBannerUiState
import com.inride.client.presentation.home.ui.PromoCodeBottomSheet
import com.inride.client.presentation.home.ui.PromoCodeSheetState
import com.inride.client.presentation.home.helper.CancelRideHelper
import com.inride.client.presentation.home.helper.NoRegionDriverHelper
import com.inride.client.presentation.home.ui.NotificationPermissionDialog
import com.inride.client.presentation.home.ui.OutstandingBalanceDialog
import com.inride.client.presentation.home.ui.BottomPaymentBar
import com.inride.client.presentation.home.ui.PaymentUiState
import com.inride.client.presentation.home.ui.SearchResultItem
import com.inride.client.presentation.home.ui.RegionDetailBottomSheet
import com.inride.client.presentation.home.ui.PlacePickerOverlay
import com.inride.client.presentation.home.ui.PlacePickerState
import android.view.Gravity
import com.inride.client.presentation.theme.InRideTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.inride.client.presentation.home.helper.RefrralHelper
import com.inride.client.presentation.home.helper.VehicleSelectionHelper
import com.inride.client.presentation.home.helper.RideStatusHelper
import com.inride.client.presentation.home.helper.SearchAutocompleteHelper
import com.inride.client.presentation.home.helper.BackButtonHelper
import com.inride.client.presentation.home.helper.TabHelper
import com.inride.client.presentation.home.helper.PermissionHelper
import com.inride.client.presentation.home.helper.LocationDataHelper
import com.inride.client.presentation.home.helper.UserDataHelper
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.inride.client.core.base.BaseResult
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.Utils
import com.inride.client.data.cache.ApiCacheManager
import com.inride.client.presentation.auth.account.AccountActivity
import com.inride.client.core.util.setOnSingleClickListener
import com.inride.client.core.util.setSafeOnClickListener
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.SocketDebugOverlay
import com.inride.client.core.network.socket.SocketConnectionStatusEvent
import com.inride.client.presentation.call.ui.IncomingCallActivity
import com.inride.client.BuildConfig
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.BiddingTextHelper
import com.inride.client.presentation.home.helper.PromoHelper
import com.inride.client.presentation.home.helper.SearchHelper
import com.inride.client.domain.models.LocationModel
import com.inride.client.domain.models.LocationSource

data class DriverLookupState(
    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,
    val driverListCount: Int = -1, // -1 means UNKNOWN
    val isDriverAvailable: Boolean = false,
    val timestamp: Long = 0L,
    val requestId: Long = 0L,
    val drivers: kotlin.collections.List<com.inride.client.data.remote.response.driverLook.Driver> = emptyList()
)

@AndroidEntryPoint
class HomeActivity : BaseActivity(), OnMapReadyCallback, DrawerListener, IBaseLocationListener,
    OnMarkerClickListener {
    override val logger = AppLogger.create<HomeActivity>()

    // ── ViewModel (coroutine-based APIs) ──
    val homeViewModel: HomeViewModel by viewModels()
    val arrivingViewModel: com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel by viewModels()


    val apiHelper = ApiHelper(this)
    val sideDrawerHelper = SideDrawerHelper(this)
    val mapHelper = MapHelper(this)
    val scheduleHelper = ScheduleHelper(this)
    val refrralHelper = RefrralHelper(this)
    val notificationHelper = NotificationHelper(this)
    val driverHelper = DriverHelper(this)
    val bottomSheetHelper = BottomSheetHelper(this)
    val openStreetGeoCodeHelper = OpenStreetGeoCodeHelper(this)
    val vehicleSelectionHelper = VehicleSelectionHelper(this)
    val rideStatusHelper = RideStatusHelper(this)
    val searchAutocompleteHelper = SearchAutocompleteHelper(this)
    val searchHelper = SearchHelper(this)
    val promoHelper = PromoHelper(this)
    val backButtonHelper = BackButtonHelper(this)
    val tabHelper = TabHelper(this)
    val permissionHelper = PermissionHelper(this)
    val locationDataHelper = LocationDataHelper(this)

    // Map camera fitting debounce (Requirement Task 3)
    internal val cameraDebounceHandler = Handler(Looper.getMainLooper())
    internal val cameraDebounceRunnable = Runnable {
        logger.d("Executing debounced triggerMapRecenter")
        triggerMapRecenter("DebouncedUI")
    }
    val userDataHelper = UserDataHelper(this)
    val rideStateManager = RideStateManager(this)
    val activeRideMapHelper = ActiveRideMapHelper(this)


    var binding: ActivityHomeBinding? = null

    // locationManager inherited from BaseActivity
    private var permissionsToRequest: ArrayList<String>? = null
    private val permissions: ArrayList<String> = ArrayList<String>()
    var mContext: Context = this
    var mMap: GoogleMap? = null
    private var hasAutoRecentered = false
    var previousZoomLevel: Int = 16
    var mapTouchFragment: TouchableMapFragment? = null
    var isFromMarkerClick: Boolean = false

    var currentLatitude: Double = 0.0
    var currentLongitude: Double = 0.0
    var isOfferFareShow: Boolean = false
    var screenHeight: Int = 0
    var bottomSheetOffset: Double = 0.0
    var isBottomSheetSlide = true

    var topBarAnimation: ConstraintLayout? = null
    var topBehaviour: TopSheetBehavior<*>? = null
    var singleClickScheduleRIde: Boolean = true
    var pastLatLngRide: LatLng? = null
    var newLatLngRide: LatLng? = null

    // ── Ripple animation (native Circle-based) ──
    private val rippleCircles = mutableListOf<com.google.android.gms.maps.model.Circle>()
    private val rippleAnimators = mutableListOf<android.animation.ValueAnimator>()
    private var rippleCustomerMarker: com.google.android.gms.maps.model.Marker? = null

    private fun rippleRadiusForCurrentZoom(): Double {
        val zoom = mMap?.cameraPosition?.zoom ?: 16f
        val lat = Math.toRadians(currentLatitude)
        // metres-per-pixel at this zoom & latitude
        val metersPerPx = 156543.03392 * kotlin.math.cos(lat) / Math.pow(2.0, zoom.toDouble())
        val screenWidth = resources.displayMetrics.widthPixels
        return metersPerPx * screenWidth * 0.35   // 35 % of visible width
    }

    private fun createRipple(lat: Double, lng: Double) {
        try {
            stopMapRippleAnimation()

            val map = mMap ?: return
            
            // Clear map to remove existing polylines and other markers
            map.clear()
            pathToDropLocationPolyline = null
            
            val currentLocation = com.google.android.gms.maps.model.LatLng(lat, lng)
            
            // Center the map camera to the pickup location
            map.animateCamera(com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(currentLocation, 16f))

            // Add the same marker as StartBidActivity
            rippleCustomerMarker = map.addMarker(
                com.google.android.gms.maps.model.MarkerOptions()
                    .title(getString(R.string.pickup_location))
                    .position(currentLocation)
                    .zIndex(2.0f)
                    .icon(com.inride.client.presentation.home.helper.ArriveHelper().bitmapDescriptorFromVector(this, R.drawable.ic_bid_marker))
            )
            
            val baseColor = androidx.core.content.ContextCompat.getColor(this, R.color.light_blue)

            for (i in 0 until 3) {
                val circle = map.addCircle(
                    com.google.android.gms.maps.model.CircleOptions()
                        .center(currentLocation)
                        .radius(0.0)
                        .fillColor(androidx.core.graphics.ColorUtils.setAlphaComponent(baseColor, 40))
                        .strokeColor(androidx.core.graphics.ColorUtils.setAlphaComponent(baseColor, 60))
                        .strokeWidth(2f)
                )
                rippleCircles.add(circle)

                val animator = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
                    duration = 3500L
                    startDelay = (i * 3500L / 3)
                    repeatCount = android.animation.ValueAnimator.INFINITE
                    repeatMode = android.animation.ValueAnimator.RESTART
                    addUpdateListener { anim ->
                        val fraction = anim.animatedFraction
                        val maxRadius = rippleRadiusForCurrentZoom()
                        circle.radius = maxRadius * fraction
                        val alpha = ((1f - fraction) * 40).toInt().coerceIn(0, 255)
                        val strokeAlpha = ((1f - fraction) * 60).toInt().coerceIn(0, 255)
                        circle.fillColor = androidx.core.graphics.ColorUtils.setAlphaComponent(baseColor, alpha)
                        circle.strokeColor = androidx.core.graphics.ColorUtils.setAlphaComponent(baseColor, strokeAlpha)
                    }
                    start()
                }
                rippleAnimators.add(animator)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopMapRippleAnimation() {
        try {
                        rippleAnimators.forEach { it.cancel() }
            rippleAnimators.clear()
            rippleCircles.forEach { it.remove() }
            rippleCircles.clear()
                        rippleCustomerMarker?.remove()
            rippleCustomerMarker = null
                                } catch (_: Exception) {
        }
    }
    var builder: LatLngBounds.Builder? = null
    var navigationMenu: Menu? = null
    var scheduleDateTime: String by mutableStateOf("")
    var scheduleDateTimeFormate: String = ""
    var recyclerViewVehicle: View? = null
    var recyclerViewVehicleSecond: View? = null

    // Place Picker Layout
    var placeAutocomplete: AutocompleteSupportFragment? = null

    // Variables assigned from SideDrawerHelper
    var drawerLayout: DrawerLayout? = null
    var menuImgView: ImageView? = null
    var menuImgViewForNoInternet: ImageView? = null
    var txt_TextUserName: TextView? = null
    var RIUserImage: RoundedImageView? = null
    var rr_becomeDriverView: RelativeLayout? = null
    var recyclerMenuList: RecyclerView? = null

    // ─── Compose Drawer State ────────────────────────────────────
    var drawerUserName by mutableStateOf("Guest")
    var drawerUserRating by mutableStateOf("0.0")
    var drawerProfileImageUrl by mutableStateOf<String?>(null)
    var drawerMenuAdapter by mutableStateOf<com.inride.client.presentation.adapters.MenuListAdapter?>(
        null
    )

    var cancelTxtView: TextView? = null
    var buttonScheduleTime: TextView? = null

    // Special shimmer variables (findViewById-based)
    var shimmerLayout: ShimmerFrameLayout? = null
    var shimmer_view_container_two: ShimmerFrameLayout? = null
    var shimmer_view_dialog: ConstraintLayout? = null
    var shimmer_view_dialogFindDriverConfirm: ConstraintLayout? = null
    var info_layout: FrameLayout? = null
    var vvCouponCodeConfirm: View? = null
    var tvCouponCode: TextView? = null
    var llRideCancelledStatus: RelativeLayout? = null

    var isBackButtonPress = false
    var isPickupManuallySelected: Boolean = false
    private var pendingRideCreationAction: (() -> Unit)? = null
    private var showNotificationPermissionDialog by mutableStateOf(false)
    private var suppressDrawerOpenUntilMs: Long = 0L

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingRideCreationAction?.invoke()
        } else {
            val canAskAgain = ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (canAskAgain) {
                Toast.makeText(
                    this,
                    getString(R.string.notification_permission_required_for_ride),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // Denied permanently / disabled from settings.
                Toast.makeText(
                    this,
                    getString(R.string.notification_permission_required_for_ride),
                    Toast.LENGTH_SHORT
                ).show()
                openAppNotificationSettings()
            }
        }
        pendingRideCreationAction = null
    }
    var currentEditFocus: Boolean = true
    private var lastPauseTime: Long = 0

    /** When true, the next text-change callback should NOT trigger search (programmatic setText). */
    private var skipNextSearchTrigger = false
    fun getSkipNextSearchTrigger() = skipNextSearchTrigger
    fun setSkipNextSearchTrigger(skip: Boolean) {
        skipNextSearchTrigger = skip
    }

    fun suppressDrawerOpenFor(ms: Long) {
        val duration = ms.coerceAtLeast(0L)
        suppressDrawerOpenUntilMs = SystemClock.elapsedRealtime() + duration
        Handler(Looper.getMainLooper()).postDelayed({
            updateHamburgerVisibilityForCurrentScreen()
        }, duration + 50)
    }

    fun isDrawerOpenSuppressed(): Boolean {
        val now = SystemClock.elapsedRealtime()
        val suppressed = now < suppressDrawerOpenUntilMs
        if (suppressed) {
        }
        return suppressed
    }

    fun suppressHamburgerTapFor(ms: Long) {
        val duration = ms.coerceAtLeast(0L)
        binding?.menuImgView?.isEnabled = false
        binding?.menuImgViewForNoInternet?.isEnabled = false
        Handler(Looper.getMainLooper()).postDelayed({
            binding?.menuImgView?.isEnabled = true
            binding?.menuImgViewForNoInternet?.isEnabled = true
        }, duration)
    }

    fun hideHamburgerTemporarily(ms: Long) {
        val duration = ms.coerceAtLeast(0L)
        val menu = binding?.menuImgView
        val menuNoInternet = binding?.menuImgViewForNoInternet

        menu?.isEnabled = false
        menuNoInternet?.isEnabled = false
        menu?.visibility = View.INVISIBLE
        menuNoInternet?.visibility = View.INVISIBLE

        Handler(Looper.getMainLooper()).postDelayed({
            val isFindDriverVisible =
                binding?.includeFindDriver?.relativeFindDriver?.visibility == View.VISIBLE

            // Restore based on current screen, not previous transient state.
            menu?.visibility = if (isFindDriverVisible) View.GONE else View.VISIBLE
            // Keep no-internet menu hidden by default; existing connectivity flow controls it.
            menuNoInternet?.visibility = View.GONE
            menu?.isEnabled = true
            menuNoInternet?.isEnabled = true
        }, duration)
    }

    fun updateHamburgerVisibilityForCurrentScreen() {
        val findDriverVisible =
            binding?.includeFindDriver?.relativeFindDriver?.visibility == View.VISIBLE
        val placePickerVisible =
            placePickerState.isVisible || binding?.composePlacePicker?.visibility == View.VISIBLE
        val whereToVisible = behaviorInitial?.state == BottomSheetBehavior.STATE_EXPANDED ||
                topBehaviour?.getState() == TopSheetBehavior.STATE_EXPANDED ||
                whereToState.slideOffset > 0.8f
        val isRidePanelVisible = binding?.composeRidePanel?.visibility == View.VISIBLE

        val shouldShow =
            !findDriverVisible && !placePickerVisible && !whereToVisible && !isRidePanelVisible
        val noInternetVisible = binding?.menuImgViewForNoInternet?.visibility == View.VISIBLE
        val isSuppressed = isDrawerOpenSuppressed()

        if (shouldShow) {
            // Restore visibility of top-level Home UI if not explicitly hidden by FindDriver mode
            if (!isFromDriver) {
                binding?.rrBlurToolbar?.visibility = View.VISIBLE
                binding?.txtMainHeading?.visibility = View.VISIBLE
                binding?.menuImgView?.visibility =
                    if (!noInternetVisible) View.VISIBLE else View.GONE
            }
        } else {
            // Ensure hamburger is hidden if any overlay is active
            binding?.menuImgView?.visibility = View.GONE
            // Headings should be hidden if any overlay is active
            binding?.txtMainHeading?.visibility = View.GONE
        }

        binding?.menuImgView?.visibility =
            if (shouldShow && !noInternetVisible) View.VISIBLE else View.GONE
        if (!shouldShow) {
            binding?.menuImgViewForNoInternet?.visibility = View.GONE
        }

        // Disable the icon during the suppression period (e.g. after back-press)
        // to prevent accidental side-menu opening, while keeping it visible.
        binding?.menuImgView?.isEnabled = shouldShow && !isSuppressed
        binding?.menuImgViewForNoInternet?.isEnabled = shouldShow && !isSuppressed
    }

    fun updateStoryIconPadding(panel: com.inride.client.presentation.home.helper.HomeRidePanel) {
        val storyComposeView = findViewById<androidx.compose.ui.platform.ComposeView>(R.id.story_icon_compose)
        val lp = storyComposeView?.layoutParams as? androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
        if (lp != null) {
            val density = resources.displayMetrics.density
            if (panel == com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVING || panel == com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVED || panel == com.inride.client.presentation.home.helper.HomeRidePanel.STARTED) {
                lp.goneTopMargin = (35 * density).toInt()
            } else {
                lp.goneTopMargin = (60 * density).toInt()
            }
            storyComposeView.layoutParams = lp
        }
    }

    fun updatePickupManualSelection(isManual: Boolean) {
        isPickupManuallySelected = isManual
        Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, isManual.toString())
    }

    fun isPickupProtectedFromGpsOverwrite(): Boolean {
        // Manual selection flag (memory + disk)
        val manualFlag = isPickupManuallySelected || (Preferences.get(
            mContext,
            Preferences.KEY_SOURCE_IS_CUSTOM
        ) == "true")
        // Special flows that must not be interrupted by GPS drift
        val flowFlag =
            (openFindDriverFrom == "BOOK_AGAIN") || intent.getBooleanExtra("isFromBookAgain", false)

        return manualFlag || flowFlag
    }

    /**
     * Centralized logic to restore pickup/destination state from Preferences.
     * Prevents stale in-memory variables after app kill/reopen.
     */
    fun syncStateFromPreferences() {
        val context = this

        // 1. Restore manual selection flag (Memory priority)
        val savedManual = Preferences.get(context, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
        if (savedManual) isPickupManuallySelected = true

        // 2. Restore pickup coordinates (Only if memory is empty)
        if (sourceLatitude == 0.0) {
            val prefSrcLat =
                Preferences.get(context, Preferences.KEY_SOURCE_LAT).toDoubleOrNull() ?: 0.0
            val prefSrcLng =
                Preferences.get(context, Preferences.KEY_SOURCE_LONG).toDoubleOrNull() ?: 0.0
            if (prefSrcLat != 0.0) {
                sourceLatitude = prefSrcLat
                sourceLongitude = prefSrcLng
            }
        }

        // 3. Restore destination coordinates (Only if memory is empty)
        if (destinationLatitude == 0.0) {
            destinationLatitude =
                Preferences.get(context, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
            destinationLongitude =
                Preferences.get(context, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0
        }

        // 4. Restore selectedSourceLocation object for API Helper (Only if memory is empty)
        val memSrcName = selectedSourceLocation?.address ?: ""
        if (memSrcName.isEmpty() || AddressUtil.isPlaceHolderLabel(memSrcName, context)) {
            val srcName = Preferences.get(context, Preferences.KEY_SOURCE_NAME)
            if (srcName.isNotEmpty() && !AddressUtil.isPlaceHolderLabel(
                    srcName,
                    context
                ) && sourceLatitude != 0.0
            ) {
                selectedSourceLocation = com.inride.client.domain.models.LocationModel(
                    address = srcName,
                    lat = sourceLatitude,
                    lng = sourceLongitude,
                    source = com.inride.client.domain.models.LocationSource.SEARCH
                )
                whereToState = whereToState.copy(sourceText = srcName)
            }
        }

        // 5. Restore selectedDestinationLocation object for API Helper (Only if memory is empty)
        val memDestName = selectedDestinationLocation?.address ?: ""
        if (memDestName.isEmpty() || AddressUtil.isPlaceHolderLabel(memDestName, context)) {
            val destName = Preferences.get(context, Preferences.KEY_DESTINATION_NAME)
            if (destName.isNotEmpty() && !AddressUtil.isPlaceHolderLabel(
                    destName,
                    context
                ) && destinationLatitude != 0.0
            ) {
                selectedDestinationLocation = com.inride.client.domain.models.LocationModel(
                    address = destName,
                    lat = destinationLatitude,
                    lng = destinationLongitude,
                    source = com.inride.client.domain.models.LocationSource.SEARCH
                )
                whereToState = whereToState.copy(destinationText = destName)
            }
        }

        logger.d("LocationSync: state restoration checked. isManual=$isPickupManuallySelected, src=($sourceLatitude, $sourceLongitude), dest=($destinationLatitude, $destinationLongitude)")
    }

    var isScheduleON by mutableStateOf(false)
    private var isUpdatingCashbackLayout = false
    var isFromDriver = false
    var openFindDriverFrom: String = ""
    var wasSheetExpanded: Boolean = false

    /** When true, the next STATE_EXPANDED should keep destination instead of clearing it. */
    var isBackFromVehicleListing = false
    var isRegionFareLoading = false
    var isBackPress = false
    
    enum class FareValidationState { LOADING, VALID, INVALID }
    var fareValidationState by mutableStateOf(FareValidationState.LOADING)

    fun resetFareValidationState() {
        android.util.Log.d("FIND_DRIVER_CTA", "location_changed_cta_reset_loading")
        fareValidationState = FareValidationState.LOADING
    }

    var mUserMenu: MutableList<SideMenu?>? = ArrayList<SideMenu?>()
    var regionImages: MutableList<RegionImage?>? = ArrayList<RegionImage?>()
    var newMenu: MutableList<SideMenu?> = ArrayList<SideMenu?>()


    var bottomCurrentLocation: Int = 0
    var bottomGoogleLogo: Int = 0


    var gofromfindDriver: Int = 0
    var isSingleclick: Boolean = false

    var viewPagerAdapter: ViewPager2Adapter? = null
    var viewPagerAdapterInside: ViewPager2Adapter? = null

    private var socketDebugOverlay: SocketDebugOverlay? = null
    var homeTabListModel: MutableList<Datum?>? = ArrayList<Datum?>()
    // fusedLocationClient inherited from BaseActivity

    var mapFragment: SupportMapFragment? = null
    private var isMapInitRequested = false
    private var mapPlaceholder: ImageView? = null
    var mReciever: BroadcastReceiver? = null
    private var homeLocationRequest: LocationRequest? = null
    private var homeLocationCallback: LocationCallback? = null
    private var isHomeLocationUpdatesActive = false
    private var lastHomeRecenterAtMs = 0L
    private var lastHomeRecenterTarget: LatLng? = null

    fun broadcastIntent() {
        notificationHelper.broadcastIntent()
    }

    // Find a Driver
    var isToLong: Boolean = false
    var sourceLatitude: Double = 0.0
    var destinationLatitude: Double = 0.0
    var sourceLongitude: Double = 0.0
    var destinationLongitude: Double = 0.0
    var isEditRouteFlow: Boolean = false
    var cameFromFindDriver: Boolean = false
    var rideTime: String = ""
    var rideDistance: String = ""

    // --- Set On Map Tracking ---
    enum class EditMapTarget { SOURCE, DESTINATION, NONE }

    var editMapTarget = EditMapTarget.NONE

    /**
     * Single source of truth for the selected locations. 
     * Persists even across focus switches and "Edit" navigations.
     */
    var selectedSourceLocation by mutableStateOf<LocationModel?>(null)
    var selectedDestinationLocation by mutableStateOf<LocationModel?>(null)

    // API-fetched Saved and Recent addresses (Phase 1A)
    var apiSavedAddresses by mutableStateOf<kotlin.collections.List<SavedAddress>>(emptyList())
    var apiRecentAddresses by mutableStateOf<kotlin.collections.List<Recent>>(emptyList())

    @JvmField
    var fromDriver: Boolean = false
    var isPromoVisible: Boolean = false
    var showOutstandingBalanceDialog by mutableStateOf(false)

    var pathToDropLocationPolylineOptions: PolylineOptions? = null
    var pathToDropLocationPolyline: Polyline? = null
    var selected_date: String? = null
    var mCurrency: String? = null

    private var composeVehicleList: androidx.compose.ui.platform.ComposeView? = null
    private var composeVehicleListSecond: androidx.compose.ui.platform.ComposeView? = null
    private var vehicleListVersion by mutableStateOf(0)
    var isVehicleSheetExpanded by mutableStateOf(false)

    // ─── busy Marker Watcher ──────────────────────────────
    // Periodically checks if any region's busy changed and auto-refreshes map markers.
    // Uses a coroutine job instead of Handler/Runnable so it auto-cancels on destroy
    // with no risk of leaking the activity or accumulating runnables.
    private var busyStateSnapshot: MutableMap<Int?, Boolean> = mutableMapOf()
    private var mapUpdateJob: kotlinx.coroutines.Job? = null
    var pendingRideCancelIntent: Intent? = null
    private var etaStateSnapshot: MutableMap<Int?, Int?> = mutableMapOf()
    private var markerWatcherJob: kotlinx.coroutines.Job? = null

    // State tracking for customer bubble refresh (source/dest)
    private var lastRefreshedRegionId: Int? = null
    private var lastRefreshedBusy: Boolean? = null
    private var lastRefreshedEta: Int? = null
    private var lastRefreshedSource: LatLng? = null
    private var lastRefreshedDest: LatLng? = null
    private var lastRefreshedIsSchedule: Boolean? = null
    private var lastRefreshedRideTime: Int? = null
    private var lastRefreshedScheduleDateTime: String? = null

    // Driver lookup caching metadata
    var lastDriverLookupTimestamp: Long = 0L
    var lastLookupLatitude: Double = 0.0
    var lastLookupLongitude: Double = 0.0

    /** Reset marker tracking so next refreshDriverMarkers() always re-adds customer markers */
    fun resetLastRefreshedMarkerState() {
        lastRefreshedRegionId = null
        lastRefreshedBusy = null
        lastRefreshedEta = null
        lastRefreshedSource = null
        lastRefreshedDest = null
        lastRefreshedIsSchedule = null
        lastRefreshedRideTime = null
        lastRefreshedScheduleDateTime = null
    }

    /** Persistent caching for vehicle categories to improve screen transition speed */
    fun saveRegionCache() {
        try {
            if (regions.isNotEmpty()) {
                val json = com.google.gson.Gson().toJson(regions)
                com.inride.client.core.common.Preferences.save(this, "KEY_REGIONS_CACHE", json)
                com.inride.client.core.common.Preferences.save(
                    this,
                    "KEY_REGIONS_CACHE_LAT",
                    sourceLatitude.toString()
                )
                com.inride.client.core.common.Preferences.save(
                    this,
                    "KEY_REGIONS_CACHE_LNG",
                    sourceLongitude.toString()
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadRegionCache() {
        try {
            if (regions.isEmpty()) {
                val cachedLat =
                    com.inride.client.core.common.Preferences.get(this, "KEY_REGIONS_CACHE_LAT")
                        .toDoubleOrNull() ?: 0.0
                val cachedLng =
                    com.inride.client.core.common.Preferences.get(this, "KEY_REGIONS_CACHE_LNG")
                        .toDoubleOrNull() ?: 0.0

                // Only load cache if location matches (within 1km approx)
                // Note: distanceFrom_in_Km returns meters
                val distance = com.inride.client.core.util.Utils.distanceFrom_in_Km(
                    sourceLatitude,
                    sourceLongitude,
                    cachedLat,
                    cachedLng
                )
                if (distance > 1000.0) {
                    return // Location changed significantly, don't use stale cache
                }

                val json = com.inride.client.core.common.Preferences.get(this, "KEY_REGIONS_CACHE")
                if (!json.isNullOrEmpty()) {
                    val type = object :
                        com.google.gson.reflect.TypeToken<ArrayList<com.inride.client.domain.models.regionfare.Region?>>() {}.type
                    val cached: ArrayList<com.inride.client.domain.models.regionfare.Region?> =
                        com.google.gson.Gson().fromJson(json, type) ?: ArrayList()
                    if (cached.isNotEmpty()) {
                        regions.clear()
                        regions.addAll(cached)
                        Oldregions.clear()
                        Oldregions.addAll(cached)
                        Secondregions.clear()
                        val slice = if (cached.size > 3) cached.subList(0, 3) else cached
                        Secondregions.addAll(slice)
                        refreshVehicleLists()
                        // Pre-calculate busy snapshots for watcher
                        for (region in regions.filterNotNull()) {
                            busyStateSnapshot[region.regionId] = region.busy
                            etaStateSnapshot[region.regionId] = region.nearestDriverEta
                        }
                        // Restore selectedVehicleNameState so the Compose BottomPaymentBar
                        // renders the confirm button as active (not grey). Without this,
                        // selectedVehicleNameState stays "" after a cache restore and the
                        // button appears disabled even though the vehicle list is visible.
                        // Note: we set only the state var here (not the full changeConfirmButtonName())
                        // because the map/promo/markers may not be ready yet at this point in
                        // Activity startup. The full changeConfirmButtonName() call happens later
                        // when the API responds or applyCachedRegionFare() runs.
                        val selectedRegion = regions.firstOrNull { it?.isSelected == true }
                            ?: regions.firstOrNull()
                        selectedVehicleNameState = selectedRegion?.regionName ?: ""
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearRegionsForNewLocation() {
        regions.clear()
        Oldregions.clear()
        Secondregions.clear()
        Preferences.save(this, "KEY_REGIONS_CACHE", "")
        Preferences.save(this, "KEY_REGIONS_CACHE_LAT", "0")
        Preferences.save(this, "KEY_REGIONS_CACHE_LNG", "0")
        refreshVehicleLists()
        // Force a fresh reverse geocode to update top bar address
        filterReverseGeoCodeData(false, false)
    }

    fun isSingleMapRidePanelActive(): Boolean {
        val panel = rideStateManager.currentPanel
        return panel == com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVING ||
                panel == com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVED ||
                panel == com.inride.client.presentation.home.helper.HomeRidePanel.STARTED ||
                panel == com.inride.client.presentation.home.helper.HomeRidePanel.ENDED
    }

    /**
     * Updates the native re-center button visibility, ensuring it remains hidden
     * during active rides where the Compose re-center button is used instead.
     */
    fun updateNativeRecenterVisibility(visible: Boolean) {
        val isRideActive = rideStateManager.currentPanel == HomeRidePanel.ARRIVING ||
                rideStateManager.currentPanel == HomeRidePanel.ARRIVED ||
                rideStateManager.currentPanel == HomeRidePanel.STARTED ||
                rideStateManager.currentPanel == HomeRidePanel.SEARCHING
        val shouldShow = visible && !isRideActive
        binding?.includeMapIcon?.imgCurrentLocation?.visibility =
            if (shouldShow) View.VISIBLE else View.GONE
    }

    fun recenterActiveRideMap() {
        if (!isSingleMapRidePanelActive()) return
        val state = arrivingViewModel.uiState.value
        activeRideMapHelper.fitBoundsForActiveRide(
            driverLocation = state.driverLocation,
            pickupLocation = state.pickupLocation,
            dropLocation = state.dropLocation,
            status = state.currentStatus
        )
    }

    fun startMarkerWatcher() {
        if (markerWatcherJob?.isActive == true) return
        busyStateSnapshot.clear()
        etaStateSnapshot.clear()
        // Take initial snapshot
        for (region in regions.filterNotNull()) {
            busyStateSnapshot[region.regionId] = region.busy
            etaStateSnapshot[region.regionId] = region.nearestDriverEta
        }
        markerWatcherJob = lifecycleScope.launch {
            while (isActive && isFromDriver) {
                delay(3000)
                if (!isFromDriver) break
                try {
                    var changed = false
                    for (region in regions.filterNotNull()) {
                        val id = region.regionId
                        val oldBusy = busyStateSnapshot[id]
                        val oldEta = etaStateSnapshot[id]
                        if (oldBusy != null && (oldBusy != region.busy || oldEta != region.nearestDriverEta)) {
                            changed = true
                        }
                        busyStateSnapshot[id] = region.busy
                        etaStateSnapshot[id] = region.nearestDriverEta
                    }
                    if (changed) {
                        refreshDriverMarkers()
                    }
                } catch (e: Exception) {
                }
            }
        }
    }

    fun stopMarkerWatcher() {
        markerWatcherJob?.cancel()
        markerWatcherJob = null
        busyStateSnapshot.clear()
        etaStateSnapshot.clear()
    }

    // ─── Compose Where-To State ─────────────────────────────
    private var composeHomeInitial: ComposeView? = null
    var whereToState by mutableStateOf(WhereToUiState())
    private var whereToVersion by mutableStateOf(0)

    /** Tracks whether swap button was clicked — keyboard done navigates only after swap */
    private var swapClicked = false

    /** Returns true when the Compose Where-To UI has been set up (covers XML views).
     *  We check non-null instead of visibility so that BottomSheetHelper hides XML
     *  views even before the first API response makes the ComposeView VISIBLE. */
    fun isComposeWhereToActive(): Boolean = composeHomeInitial != null

    // ─── Compose Destination Search Bar ─────────────────────
    private var composeDestSearchBar: ComposeView? = null
    var destinationSearchText by mutableStateOf("")

    // ─── Compose Ride Options Row ────────────────────────────
    private var composeRideOptions: ComposeView? = null

    // ─── Compose Promo Banner State ─────────────────────────
    var composePromoBanner: ComposeView? = null
    var composeOutstandingTopBanner: ComposeView? = null
    var composeChasingPromoBanner: ComposeView? = null
    var composeHomeInitialChasingPromoBanner: ComposeView? = null
    var promoBannerState by mutableStateOf(PromoBannerUiState())
    var outstandingTopBannerState by mutableStateOf(PromoBannerUiState())
    var chasingPromoBannerState by mutableStateOf(com.inride.client.presentation.home.ui.ChasingPromoBannerUiState())

    // ─── Compose Payment Section State ───────────────────────
    private var composePaymentSection: ComposeView? = null
    var paymentUiState by mutableStateOf(PaymentUiState())
    var selectedVehicleNameState by mutableStateOf("")

    // ─── Compose Promo Code Sheet State ─────────────────────
    var promoCodeSheetState by mutableStateOf(PromoCodeSheetState())

    // ─── Compose Region Detail Bottom Sheet State ──────────
    var regionDetailSheetRegion by mutableStateOf<Region?>(null)
    var regionDetailSheetIsHourly by mutableStateOf(false)

    // ─── Cancel Ride Helper (self-contained state + overlay) ──
    val cancelRideHelper by lazy { CancelRideHelper(this) }

    // ─── Edit Destination Helper (search popup + update_locationV8 DESTINATION) ──
    val editDestinationHelper by lazy {
        com.inride.client.presentation.arriving.helper.EditDestinationHelper(this) { loc, lat, lng, newFare ->
            val oldDest = arrivingViewModel.uiState.value.dropAddress
            val oldFare = arrivingViewModel.uiState.value.fareAmount
            android.util.Log.d(
                "UPDATE_DESTINATION_CONFIRM_CLICKED",
                "oldDestination='$oldDest', newDestination='$loc', previousFare='$oldFare', newFare='$newFare'"
            )

            // API was already called inside the helper; just sync ViewModel state with immediate UI reflection.
            arrivingViewModel.updateDestination(lat.toDouble(), lng.toDouble(), loc, newFare)

            // Trigger background refresh to get updated polyline/server state (without overwriting the new fare)
            refreshActiveRideStatus()
        }
    }

    // ─── No Region Driver Helper (self-contained state + overlay) ──
    val noRegionDriverHelper by lazy {
        NoRegionDriverHelper(this) {
            android.util.Log.d(
                "CHANGE_DESTINATION_CLICKED_FROM_DISTANCE_TOO_LONG",
                "⚠️ sourceName='${whereToState.sourceText}', sourceLatLng=($sourceLatitude,$sourceLongitude), destinationName='${whereToState.destinationText}', destinationLatLng=($destinationLatitude,$destinationLongitude)"
            )

            // Open "Where To" in Edit mode focusing on Destination
            isEditRouteFlow = true
            cameFromFindDriver = true
            openFindDriverFrom = "LONG_DISTANCE"

            android.util.Log.d(
                "OPEN_SET_DESTINATION_FOCUS_DESTINATION",
                "📍 activeField=DESTINATION, sourceName='${whereToState.sourceText}', destinationName='${whereToState.destinationText}'"
            )

            // Trigger centralized back navigation logic in BackButtonHelper
            onBackPressed()
        }
    }

    // ─── Compose Place Picker Overlay State ─────────────────
    private var composePlacePicker: ComposeView? = null
    val placePickerState = PlacePickerState()
    private var isRidePlacePickerSession = false

    // ─── Geofence (Update Current Location) ─────────────────────
    /** The circle overlay drawn on the map for the 120 m geofence. Null when picker is closed. */
    private var geofenceCircleOverlay: com.google.android.gms.maps.model.Circle? = null

    /** Centre of the active geofence — pickup location when "Update Current Location" was opened. */
    var geofenceCenter: LatLng? = null

    // ─── Compose InApp Popup State ──────────────────────────
    private var composeInAppBanner: ComposeView? = null
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        
        android.util.Log.d("FARE_UPDATE_JOURNEY", "[2.1] HomeActivity.onNewIntent: RestoreActiveRide=${intent.getBooleanExtra("RestoreActiveRide", false)}")

        if (intent.getBooleanExtra("PlayRideStartSound", false)) {
            com.inride.client.core.fcm.GCMIntentService.playRideStart(this)
            intent.removeExtra("PlayRideStartSound")
        }

        if (intent.getBooleanExtra("CallSetupComposeRidePanel", false)) {
            logger.i("HomeActivity: onNewIntent - calling setupComposeRidePanel from ChatActivity back navigation")
            setupComposeRidePanel()
            intent.removeExtra("CallSetupComposeRidePanel")
        }

        // Handle Ride Cancel from StartBidActivity or Notifications
        val rideCancel = intent.getStringExtra("RideCancel")
        logger.w("RideCancelLaunch: onCreate received intent with RideCancel=$rideCancel, is_reallocation_push=${intent.getBooleanExtra("is_reallocation_push", false)}")
        
        if (!rideCancel.isNullOrEmpty() || intent.getBooleanExtra("is_reallocation_push", false)) {
            isRideCancelByUser = rideCancel
            
            // ALWAYS call API to get source of truth. The push payload is often missing rebooked_after_cancel!
            MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.disconnectSocket()
            activeRideMapHelper.clearActiveRideMapData()
            clearDriverMarkers()
            clearHomeDriverMarkersOnly()
            
            // Store the original intent so ApiHelper can pass it to handleRideCancelIntent if it's a normal cancel
            pendingRideCancelIntent = intent
            
            apiHelper.callApiLoginAccessToken()
        }

        // Handle Book Again
        val isFromBookAgain = intent.getBooleanExtra("isFromBookAgain", false)
        if (isFromBookAgain) {

            android.util.Log.i(
                "BOOK_AGAIN_PERF",
                "home_activity_started (onNewIntent): ${System.currentTimeMillis()}"
            )
            android.util.Log.i(
                "BOOK_AGAIN_PERF",
                "find_driver_ui_requested (onNewIntent): ${System.currentTimeMillis()}"
            )
            openFindADriverScreen("BOOK_AGAIN")
        }

        if (intent.getBooleanExtra("isFromRatingScreen", false)) {
            logger.d("RideEndSync: Returning from rating screen (onNewIntent), syncing user profile")
            apiHelper.syncUserProfile()
        }

        val restoreRideFromIntent = intent.getBooleanExtra("RestoreActiveRide", false)
        if (restoreRideFromIntent) {
            isRideCancelByUser = ""
        }
        val engagementJsonFromIntent =
            Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA)
        if (restoreRideFromIntent && engagementJsonFromIntent.isNotEmpty()) {
            try {
                val lastEngagementInfo = com.google.gson.Gson().fromJson(
                    engagementJsonFromIntent,
                    com.inride.client.domain.models.LoginOtp.LastEngagementInfo::class.java
                )
                rideStateManager.restoreFromEngagement(lastEngagementInfo.status)
                setupComposeRidePanel()
            } catch (e: Exception) {
                logger.e("Failed to restore engagement data onNewIntent", e)
            }
        }

        // Clear the ride notification from the tray when the user taps it and opens the app.
        // This prevents stale "Arriving" / "Ride Started" notifications lingering after the
        // ride has already progressed to the next state.
        val notifFlag = intent.getIntExtra("notification_flag", -1)
        clearRideNotificationForFlag(notifFlag)

        // DRIVER_REQUEST_TIMER: Handle notification-based deep links (e.g. Fare Update flag 304)
        handleNotificationIntent(intent)
    }

    private fun handleRideCancelIntent(intent: Intent) {
        val source = intent.getStringExtra("RideCancelSource") ?: "UNKNOWN"
        logger.w("RideCancelRestore: preparing clean FindDriver state, source='$source'")

        // Ensure stale edit/search UI from restored sessions does not leak into back flow.
        isBackFromVehicleListing = false
        currentEditFocus = true
        destinationSearchText = ""
        searchHelper.resetState()
        whereToState = whereToState.copy(
            isSearching = false,
            sourceSearchResults = emptyList(),
            destinationSearchResults = emptyList(),
            sourceHasTyped = false,
            destinationHasTyped = false,
            isStartSearchActive = false,
            isDestinationSearchActive = false,
            isStartSearchInProgress = false,
            isDestinationSearchInProgress = false
        )
        markersCustomers.forEach { it.remove() }
        markersCustomers.clear()
        pathToDropLocationPolyline?.remove()
        pathToDropLocationPolyline = null
        activeRideMapHelper.clearActiveRideMapData()

        android.util.Log.d("FIND_DRIVER_CTA", "reset_loading_after_cancel")
        fareValidationState = FareValidationState.INVALID
        isRegionFareLoading = false
        binding!!.includeFindDriver.buttonConfirmRequest.isClickable = false
        binding!!.includeFindDriver.buttonConfirmRequest.isEnabled = false
        binding!!.includeFindDriver.buttonConfirmRequest.alpha = 0.5f
        binding!!.includeFindDriver.buttonConfirmRequest.text = getString(R.string.select)

        // Open FindDriver immediately
        logger.w("RideCancelRestore: navigation target=FindDriverScreen (immediate)")
        openFindADriverScreen("RIDE_CANCEL")

        android.util.Log.d("FIND_DRIVER_CTA", "state_after_cancel_return")
        android.util.Log.d("FIND_DRIVER_CTA", "get_region_fare_restarted_after_cancel")
        // The call to openFindADriverScreen above will trigger get_region_fare 
        // if isSingleMapRidePanelActive is false. But let's guarantee it doesn't get stuck.
        callApiGetRegionFare()
    }

    fun fallbackToNormalRideCancel() {
        logger.w("RideCancelLaunch: API confirmed normal cancel (no reallocation). Executing handleRideCancelIntent fallback.")
        val intentToUse = pendingRideCancelIntent ?: Intent().apply {
            putExtra("RideCancel", "Yes")
            putExtra("RideCancelSource", "API_FALLBACK")
        }
        handleRideCancelIntent(intentToUse)
        
        // Also animate Where To if it hasn't been done
        lifecycleScope.launch {
            kotlinx.coroutines.delay(300)
            if (isRideCancelByUser.isNullOrEmpty()) {
                animateWhereToBottomSheet()
            }
        }
    }
    fun handleDriverCancelledRide(
        message: String,
        engagementId: String,
        source: String,
        userReallocation: Int = 0,
        flag: Int = 0,
        pickupAddress: String? = null,
        dropAddress: String? = null,
        pickupLat: Double? = null,
        pickupLng: Double? = null,
        dropLat: Double? = null,
        dropLng: Double? = null,
        fare: Double? = null,
        currency: String? = null,
        paymentDesc: String? = null,
        warning: String? = null,
        timerDuration: Int? = null,
        sessionId: String? = null,
        showTimeoutImmediately: Boolean = false,
        sessionStarted: Int? = null,
        rebookedAfterCancel: Boolean = false
    ) {
        // Dismiss any pending or currently showing fare update dialogs
        clearPendingFareUpdate()

        val logTag = "CUSTOMER_RIDE_CANCEL_FLOW"
        val dedupeKey = engagementId.ifEmpty { "unknown" }

        // Use Activity-local dedup — NOT GCMIntentService.isDriverCancelDuplicate.
        // GCMIntentService sets its own dedup timestamp when it processes the FCM push in the
        // background thread. If we shared that map here, the timestamp would already be set by
        // the time onEvent(FCMEvent) runs on the main thread, causing startReallocation to be
        // skipped entirely and the Reallocating UI (with its cancel button) to never appear.
        val isDuplicate = isLocalCancelDuplicate(dedupeKey, flag)
        if (isDuplicate) {
            logger.d("$logTag: duplicate_ignored=true (local dedup), source=$source, engagement_id=$engagementId")
            
            // If the duplicate comes from the API refresh, it will contain the REAL timerDuration and sessionStarted.
            // We should pass this to startReallocation so it can correct the fallback timer (e.g. 30s -> 60s)
            // without re-triggering the UI side effects like recreating the map ripple.
            if (source == "RIDE_STATUS_STATE_COLLECT" && timerDuration != null) {
                logger.d("$logTag: Duplicate but has real timer data from API. Bypassing dedup to update timer.")
                arrivingViewModel.startReallocation(
                    engagementId = engagementId,
                    pickupAddress = pickupAddress,
                    dropAddress = dropAddress,
                    pickupLat = pickupLat,
                    pickupLng = pickupLng,
                    dropLat = dropLat,
                    dropLng = dropLng,
                    fare = fare,
                    currency = currency,
                    paymentDesc = paymentDesc,
                    warning = warning,
                    timerDuration = timerDuration,
                    sessionId = sessionId,
                    showTimeoutImmediately = showTimeoutImmediately || (flag == 402),
                    sessionStarted = sessionStarted,
                    rebookedAfterCancel = rebookedAfterCancel
                )
            }
            return
        }
        
        if (userReallocation == 1) {
            // Disconnect old socket
            MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.disconnectSocket()
            
            // Stop ETA polling
            arrivingViewModel.stopEtaPolling()
            
            // Clear old driver marker
            activeRideMapHelper.removeDriverMarker()
            clearDriverMarkers()
            clearHomeDriverMarkersOnly()
            
            // Hide cancel bottom sheet if open
            cancelRideHelper.dismiss()

            val cancelMsg = message.ifBlank { getString(R.string.driver_cancelled_ride) }
            
            // Always show the system tray notification and play sound (even in foreground)
            // Skip if the user literally just tapped the notification to open the app
            if (source != "NOTIFICATION_TAP") {
                com.inride.client.core.fcm.GCMIntentService.notificationForDriverCancelledRide(
                    this, cancelMsg, engagementId, flag
                )
            }
            
            // Set panel to ARRIVING and start reallocation in ViewModel
            rideStateManager.setPanel(com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVING)
            
            // Start ripple animation for reallocation at the pickup location
            val pLat = pickupLat ?: arrivingViewModel.uiState.value.pickupLocation?.latitude ?: currentLatitude
            val pLng = pickupLng ?: arrivingViewModel.uiState.value.pickupLocation?.longitude ?: currentLongitude
            createRipple(pLat, pLng)

            arrivingViewModel.startReallocation(
                engagementId = engagementId,
                pickupAddress = pickupAddress,
                dropAddress = dropAddress,
                pickupLat = pickupLat,
                pickupLng = pickupLng,
                dropLat = dropLat,
                dropLng = dropLng,
                fare = fare,
                currency = currency,
                paymentDesc = paymentDesc,
                warning = warning,
                timerDuration = timerDuration,
                sessionId = sessionId,
                showTimeoutImmediately = showTimeoutImmediately || (flag == 402),
                sessionStarted = sessionStarted,
                rebookedAfterCancel = rebookedAfterCancel
            )

            // If sessionStarted is missing for reallocation, trigger API refresh
            if (sessionStarted == null) {
                logger.d("$logTag: sessionStarted is missing. Fetching via API.")
                apiHelper.callApiLoginAccessToken()
            }
            return
        }


        logger.w(
            "$logTag: flag=${com.inride.client.core.common.PushFlags.RIDE_REJECTED_BY_DRIVER.value}\n" +
            "source=$source\n" +
            "app_state=FOREGROUND\n" +
            "engagement_id=$engagementId\n" +
            "message=$message\n" +
            "duplicate_ignored=false"
        )

        val cancelMsg = message.ifBlank { getString(R.string.driver_cancelled_ride) }
        
        // Stop any reallocation ripple animation when the ride is fully cancelled without reallocation
        stopMapRippleAnimation()

        if (source != "NOTIFICATION_TAP") {
            com.inride.client.core.fcm.GCMIntentService.notificationForDriverCancelledRide(
                this, cancelMsg, engagementId, flag
            )
            logger.i("CUSTOMER_RIDE_CANCEL_SOUND: source=FOREGROUND, sound_file=cancel_ride.mp3, triggered=true via notification helper")
        }

            // 2. Show cancellation message as a red Toast (shown in foreground)
            try {
                runOnUiThread {
                    android.widget.Toast.makeText(this, cancelMsg, android.widget.Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                logger.e("$logTag: Toast error", e)
            }

        // 3. Clear pending-cancel Preference keys and stale engagement
        com.inride.client.core.common.Preferences.save(
            this, com.inride.client.core.common.Preferences.KEY_PENDING_DRIVER_CANCEL, ""
        )
        com.inride.client.core.common.Preferences.save(
            this, com.inride.client.core.common.Preferences.LAST_ENGAGEMENT_DATA, ""
        )
        com.inride.client.core.common.Preferences.save(
            this, com.inride.client.core.common.Preferences.LAST_SESSION_DATA, ""
        )
        // Clear vehicle info cache so it doesn't leak into the next ride
        com.inride.client.core.util.MyApplication.currentRideCarModel = ""
        com.inride.client.core.util.MyApplication.currentRideCarColor = ""
        com.inride.client.core.util.MyApplication.currentRideLicensePlate = ""
        com.inride.client.core.util.MyApplication.currentRideDriverName = ""
        com.inride.client.core.util.MyApplication.currentRideDriverImage = ""
        clearPendingFareUpdate()
        
        // 4. Update UI to CANCELLED state
        runOnUiThread {
            cancelRideHelper.dismiss()
            rideStateManager.setPanel(com.inride.client.presentation.home.helper.HomeRidePanel.CANCELLED)
        }
    }

    var inAppPopupState by mutableStateOf(InAppPopupUiState())


    var vehiclesRegionAdapter: VehiclesRegionAdapterHelper? = null
    var vehiclesSecondRegionAdapter: VehiclesSecondRegionAdapterHelper? = null
    val Oldregions: ArrayList<Region?> = ArrayList<Region?>()
    val regions: ArrayList<Region?> = ArrayList<Region?>()
    val Secondregions: ArrayList<Region?> = ArrayList<Region?>()

    var regionHourlyRate: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()

    var behaviorConfirm: BottomSheetBehavior<*>? = null
    var isupDonw: Boolean = false
    var behaviorConfirmButton: BottomSheetBehavior<*>? = null

    var mDriverList: ArrayList<Driver?>? = ArrayList<Driver?>()
    private val homeDriverMarkers = ArrayList<Marker>()

    internal fun clearHomeDriverMarkersOnly(reason: String = "NO_DRIVERS") {
        android.util.Log.d("DRIVER_LOOKUP_MARKER", "home_driver_markers_cleared_no_driver")
        val removedCount = homeDriverMarkers.size
        homeDriverMarkers.forEach { it.remove() }
        homeDriverMarkers.clear()

        android.util.Log.d(
            "HOME_DRIVER_MARKER_FLOW",
            "screen=HOME\nclear_called=true\nreason=$reason\nmarkers_removed=$removedCount"
        )
    }

    internal fun updateHomeDriverMarkers(
        drivers: kotlin.collections.List<com.inride.client.data.remote.response.driverLook.Driver>,
        filterVehicleType: Int? = null
    ) {
        if (mMap == null) {
            android.util.Log.d("DRIVER_LOOKUP_MARKER", "map_not_ready_skip_driver_markers")
            return
        }

        // 1. Clear old markers immediately to prevent staled state
        android.util.Log.d("DRIVER_LOOKUP_MARKER", "clearing_old_home_driver_markers")
        homeDriverMarkers.forEach { it.remove() }
        homeDriverMarkers.clear()

        // 2. Filter drivers if a specific category is selected (Find Driver screen)
        val filteredDrivers = if (filterVehicleType != null) {
            drivers.filter { it.vehicleType == filterVehicleType }
        } else {
            drivers
        }

        val isDriverAvailable = filteredDrivers.isNotEmpty()
        val selectedRegion = getSelectedRegion()
        val categoryId = selectedRegion?.regionId ?: 0

        // FIND_DRIVER_MARKER_STATE log as per requirement
        android.util.Log.d(
            "FIND_DRIVER_MARKER_STATE",
            "selectedCategoryId=$categoryId, isDriverAvailable=$isDriverAvailable, driversCount=${filteredDrivers.size}, action=${if (isDriverAvailable) "SHOW_MARKER" else "REMOVE_MARKER"}"
        )

        // 3. Plot filtered markers
        filteredDrivers.forEach { driver ->
            val lat = driver.latitude ?: 0.0
            val lng = driver.longitude ?: 0.0

            if (lat != 0.0 && lng != 0.0 && lat in -90.0..90.0 && lng in -180.0..180.0) {
                val pos = LatLng(lat, lng)

                // Use the standard car descriptor from MapUtils for consistency initially
                val bitmapDescriptor =
                    com.inride.client.domain.models.driveNearby.MapUtils.getCarDescriptor(this@HomeActivity)

                val markerOptions = com.google.android.gms.maps.model.MarkerOptions()
                    .position(pos)
                    .flat(true)
                    .rotation(driver.bearing?.toFloat() ?: 0f)
                    .icon(bitmapDescriptor)

                val marker = mMap?.addMarker(markerOptions)
                if (marker != null) {
                    homeDriverMarkers.add(marker)

                    val historyIconUrl = driver.historyIcon
                    if (!historyIconUrl.isNullOrEmpty()) {
                        com.bumptech.glide.Glide.with(this@HomeActivity)
                            .asBitmap()
                            .load(historyIconUrl)
                            .into(object : com.bumptech.glide.request.target.CustomTarget<android.graphics.Bitmap>() {
                                override fun onResourceReady(
                                    resource: android.graphics.Bitmap,
                                    transition: com.bumptech.glide.request.transition.Transition<in android.graphics.Bitmap>?
                                ) {
                                    try {
                                        // Ensure the marker is still part of the map before updating it
                                        if (homeDriverMarkers.contains(marker)) {
                                            val aspectRatio = resource.width.toFloat() / resource.height.toFloat()
                                            val targetHeight = 100
                                            val targetWidth = (targetHeight * aspectRatio).toInt().takeIf { it > 0 } ?: 50
                                            val scaled = android.graphics.Bitmap.createScaledBitmap(resource, targetWidth, targetHeight, false)
                                            marker.setIcon(com.google.android.gms.maps.model.BitmapDescriptorFactory.fromBitmap(scaled))
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("DRIVER_MARKER", "Failed to set history_icon", e)
                                    }
                                }

                                override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {}
                            })
                    }
                }
            }
        }
        android.util.Log.d(
            "DRIVER_LOOKUP_MARKER",
            "home_driver_markers_applied: count=${homeDriverMarkers.size}, filter=$filterVehicleType"
        )

        val isScreenFromDriver = isFromDriver
        val driverCount = drivers.size
        val addedCount = homeDriverMarkers.size
        val markersVisible = addedCount > 0

        if (isScreenFromDriver) {
            android.util.Log.d(
                "HOME_DRIVER_MARKER_FLOW",
                "screen=FIND_DRIVER\nexisting_logic_reused=true\ndriver_count=$driverCount\nmarkers_visible=$markersVisible"
            )
        } else {
            android.util.Log.d(
                "HOME_DRIVER_MARKER_FLOW",
                "screen=HOME\ndriver_lookup_received=true\ndriver_count=$driverCount\nmarkers_added=$addedCount\nmarkers_visible=$markersVisible\nclear_called=false"
            )
        }
    }

    var dialogOffer: Dialog? = null
    var bottomSheetDialog: BottomSheetDialog? = null

    var SchedulebottomSheetDialog: BottomSheetDialog? = null
    var ConfirmSchedulebottomSheetDialog: BottomSheetDialog? = null
    var dialogSchedule: Dialog? = null
    var sessionId: Int = 0
    var selectedLatSetOnMap: Double = 0.0
    var selectedLongSetOnMap: Double = 0.0
    var selectedPlaceSetOnMap: String = ""
    var manageState: ApiResponseFlags = ApiResponseFlags.HOME_INITIAL
    var appliedPromo: Int = 0
    var isPromoApplied: Boolean = false
    var appliedPromoId: Int? = null
    var paymentPrereference: String? = ""
    var isRideCancelByUser: String? = ""
    var isErrorShow: Boolean = true
    var firework_new: LottieAnimationView? = null
    var driverLookupState = DriverLookupState()
    var shouldRestoreRide: Boolean = false

    @SuppressLint("WrongConstant")
    override fun onCreate(savedInstanceState: Bundle?) {
        logger.i("UI_DIAGNOSTIC: HomeActivity.onCreate started")
        val homeStart = System.currentTimeMillis()
        super.onCreate(savedInstanceState)

        val currentUserId = com.inride.client.core.common.Preferences.get(this, com.inride.client.core.common.Preferences.KEY_USER_ID)
        android.util.Log.e("CURRENT_USER_ID", "The currently logged in User ID is: $currentUserId")
        logger.i("UI_DIAGNOSTIC: Current User ID is: $currentUserId")

        val intent = intent
        val restoreRideOnCreate = intent.getBooleanExtra("RestoreActiveRide", false)
        logger.i("UI_DIAGNOSTIC: restoreRideOnCreate=$restoreRideOnCreate")
        android.util.Log.d("FARE_UPDATE_JOURNEY", "[2] HomeActivity.onCreate: RestoreActiveRide=$restoreRideOnCreate")
        if (restoreRideOnCreate) {
            shouldRestoreRide = true
        }

        if (intent.getBooleanExtra("PlayRideStartSound", false)) {
            com.inride.client.core.fcm.GCMIntentService.playRideStart(this)
            intent.removeExtra("PlayRideStartSound")
        }

        val isRtl = resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
        if (isRtl) {
            android.util.Log.i("RTL_DEBUG", "rtl_mode_detected")
            android.util.Log.i("RTL_DEBUG", "rtl_layout_applied")
        }

        logger.d("HomeTime: super.onCreate took ${System.currentTimeMillis() - homeStart}ms")
        // Start the service
        startService(Intent(this, AppKillService::class.java))

        // Early check for ride restoration/cancellation to suppress "Where To" animations/visibility
        isRideCancelByUser = intent.getStringExtra("RideCancel")
        val rideCancelSource = intent.getStringExtra("RideCancelSource").orEmpty()

        if ((isRideCancelByUser != null && !isRideCancelByUser.equals(
                "",
                ignoreCase = true
            )) || restoreRideOnCreate
        ) {
            logger.w("RideRestore: onCreate restoreRide=$restoreRideOnCreate, rideCancel='$isRideCancelByUser'")
            // The app theme uses dark_blue as windowBackground, which flashes briefly
            // between super.onCreate() and setContentView() — override it to white
            // here so the transition looks clean (matches the root layout color).
            window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE))
        }

        if (intent.getBooleanExtra("isFromBookAgain", false)) {
            android.util.Log.i(
                "BOOK_AGAIN_PERF",
                "home_activity_started (onCreate): ${System.currentTimeMillis()}"
            )
        }

        if (intent.getBooleanExtra("isFromRatingScreen", false)) {
            logger.d("RideEndSync: Returning from rating screen (onCreate), syncing user profile")
            apiHelper.syncUserProfile()
        }
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        screenHeight = displayMetrics.heightPixels


        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        //getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE


        binding = ActivityHomeBinding.inflate(layoutInflater)
        val root = binding!!.root
        root.setViewTreeLifecycleOwner(this)
        root.setViewTreeSavedStateRegistryOwner(this)
        setContentView(root)
        logger.d("HomeTime: setContentView took ${System.currentTimeMillis() - homeStart}ms")

        val storyComposeView = findViewById<androidx.compose.ui.platform.ComposeView>(R.id.story_icon_compose)
        storyComposeView?.setContent {
            com.inride.client.presentation.theme.InRideTheme {
                com.inride.client.presentation.home.ui.SmartStoryIconComponent()
            }
        }
        // Give EditDestinationHelper a direct reference so it can hide/show the icon
        editDestinationHelper.storyIconView = storyComposeView

        // Phase 0: Immediate Ride State Restoration (Minimize "blue screen" duration)
        if (restoreRideOnCreate) {
            isRideCancelByUser = "" // Clear it, we are restoring an active ride!
            val engagementJsonOnCreate =
                Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA) ?: ""
            if (engagementJsonOnCreate.isNotEmpty()) {
                try {
                    val lastEngagementInfo = com.google.gson.Gson().fromJson(
                        engagementJsonOnCreate,
                        com.inride.client.domain.models.LoginOtp.LastEngagementInfo::class.java
                    )
                    logger.i("UI_DIAGNOSTIC: Restoring ride state from engagement. Status=${lastEngagementInfo.status}")
                    rideStateManager.restoreFromEngagement(lastEngagementInfo.status)
                } catch (e: Exception) {
                    logger.e("Failed to fast restore engagement data", e)
                }
            } else {
                val sessionJsonOnCreate = Preferences.get(mContext, Preferences.LAST_SESSION_DATA) ?: ""
                if (sessionJsonOnCreate.isNotEmpty()) {
                    try {
                        val sessionData = com.google.gson.Gson().fromJson(
                            sessionJsonOnCreate,
                            com.inride.client.domain.models.verifyOTP.UserCurrentStatus::class.java
                        )
                        if (sessionData.rebooked_after_cancel == 1 && (sessionData.flag == 105 || sessionData.flag == 402)) {
                            logger.i("UI_DIAGNOSTIC: Restoring reallocation from session data")
                            rideStateManager.setPanel(com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVING)
                            
                            val sessionStarted = sessionData.sessionStarted ?: 0
                            val lastEngagement = sessionData.lastEngagementInfo?.firstOrNull()
                            val engagementId = lastEngagement?.engagementId?.toString() ?: sessionData.sessionId?.toString() ?: ""
                            
                            arrivingViewModel.startReallocation(
                                engagementId = engagementId,
                                pickupAddress = sessionData.pickupLocationAddress,
                                dropAddress = sessionData.dropLocationAddress,
                                pickupLat = sessionData.pickupLatitude,
                                pickupLng = sessionData.pickupLongitude,
                                dropLat = sessionData.opDropLatitude,
                                dropLng = sessionData.opDropLongitude,
                                fare = sessionData.finalSettledFare,
                                currency = sessionData.currency,
                                paymentDesc = sessionData.payment_description,
                                warning = sessionData.customer_ride_warning,
                                timerDuration = sessionData.sessionRequestTime ?: sessionData.sessionTimer ?: 60,
                                sessionId = sessionData.sessionId?.toString(),
                                showTimeoutImmediately = (sessionData.flag == 402),
                                sessionStarted = sessionStarted,
                                rebookedAfterCancel = true
                            )
                        }
                    } catch (e: Exception) {
                        logger.e("Failed to fast restore session data", e)
                    }
                }
            }
        }
        
        mapTouchFragment =
            supportFragmentManager.findFragmentById(R.id.googleMap) as TouchableMapFragment?
            
        initializeMapEarlyIfNeeded(homeStart)

        // Setup Compose-based no-internet banner
        setupComposeNoInternetBanner()

        // Phase 1: Observe ViewModel coroutine results
        observeHomeViewModelStates()
        observeArrivingViewModelStates()
        setupUniversalDialogs()

        // StrictMode: detect main-thread disk/network violations in debug builds only.
        // Never disable StrictMode in release — violations must be fixed, not silenced.
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .build()
            )
        }

        if (Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE) == "") {
            Preferences.save(mContext, Preferences.KEY_PAYMENT_PREFERENCE, "1")
            paymentPrereference = "1"
        } else {
            paymentPrereference = Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE)
        }

        mCurrency = Preferences.get(this, Preferences.CURRENCY)

        notificationHelper.requestNotificationPermission()

        homeLocationRequest = LocationRequest.create().apply {
            interval = 8000
            fastestInterval = 5000
            priority = LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
        }
        homeLocationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                for (location in locationResult.locations) {
                    if (location != null) {
                        logger.d("LocationUpdate: Received new location from FusedProvider: ${location.latitude}, ${location.longitude}")
                        // Correct logic: Use the NEW location instead of reading stale Preferences
                        locationDataHelper.onLocationChanged(location)
                    }
                }
            }
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        if (ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling

            return
        }
        if (!isHomeLocationUpdatesActive) {
            fusedLocationClient!!.requestLocationUpdates(
                homeLocationRequest!!,
                homeLocationCallback!!,
                Looper.getMainLooper()
            )
            isHomeLocationUpdatesActive = true
        }

        binding!!.includeHomeInitial.tabs.setOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                binding!!.includeHomeInitial.viewPager.currentItem = tab.position
                binding!!.includeHomeInitial.tabs.getTabAt(tab.position)!!.select()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })
        binding!!.includeHomeInitial.viewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                binding!!.includeHomeInitial.viewPager.currentItem = position
                binding!!.includeHomeInitial.tabs.getTabAt(position)!!.select()
                logger.e("Selected_Page position: $position")
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })


        binding!!.includeHomeInitial.viewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                binding!!.includeHomeInitial.viewPagerInside.currentItem = position
                binding!!.includeHomeInitial.tabsInside.getTabAt(position)!!.select()
                logger.e("Selected_Page position: $position")
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })


        binding!!.includeHomeInitial.tabsInside.setOnTabSelectedListener(object :
            OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                binding!!.includeHomeInitial.viewPagerInside.currentItem = tab.position
                binding!!.includeHomeInitial.tabsInside.getTabAt(tab.position)!!.select()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })

        refrralHelper.checkReferralFromSignup()
        loadRegionCache()

        // Stop Service if start
        if (Preferences.get(mContext, Preferences.KEY_LAST_SYNC_TIME) == "") {
            MarkeetingHelper().ShowMarketingPopup(mContext)
        } else {

            if (!Preferences.getBool(mContext, Preferences.KEY_DISPLAY_POPUP_IMAGE)) {
                Preferences.saveBool(mContext, Preferences.KEY_DISPLAY_POPUP_IMAGE, true)
                MarkeetingHelper().ShowMarketingPopup(mContext)
            }
        }

        // Phase 1: Fire initial network requests with a small safety delay
        // to ensure Hilt/Constants synchronization after Splash domain changes.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!isRideCancelByUser.isNullOrEmpty()) {
                logger.d("callFetchAddress skipped during RideCancel redirect")
                return@postDelayed
            }
            if (Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE) == "") {
                callFetchAddress("1")
            } else {
                try {
                    val lastDate = Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE)
                    val myDate = java.util.Date()
                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.ENGLISH)
                    val currentDate = sdf.format(myDate)
                    if (currentDate != lastDate) {
                        Preferences.save(mContext, Preferences.KEY_LAST_SYNC_DATE, currentDate)
                        callFetchAddress("2")
                    }
                } catch (e: Exception) {
                    logger.e("Exception occurred", e)
                }
            }
        }, 200)

        mReciever = MyReceiver(this)
        broadcastIntent()


        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
            currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
            currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
        }
        isPickupManuallySelected =
            Preferences.get(mContext, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"

        permissions.add(permission.ACCESS_FINE_LOCATION)
        permissions.add(permission.ACCESS_COARSE_LOCATION)
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        permissionsToRequest = findUnAskedPermissions(permissions)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (permissionsToRequest!!.isNotEmpty()) requestPermissions(
                permissionsToRequest!!.toTypedArray() as Array<String?>,
                ALL_PERMISSIONS_RESULT
            )
        }

        logger.d("HomeTime: before map setup took ${System.currentTimeMillis() - homeStart}ms")
        initializeMapEarlyIfNeeded(homeStart)
        logger.d("HomeTime: after getMapAsync took ${System.currentTimeMillis() - homeStart}ms")

        val defaultParamsCurrent =
            binding!!.includeMapIcon.imgCurrentLocation.layoutParams as RelativeLayout.LayoutParams

        bottomCurrentLocation = defaultParamsCurrent.bottomMargin

        val defaultParamsGoogle =
            binding!!.includeMapIcon.googleLogo.layoutParams as RelativeLayout.LayoutParams

        bottomGoogleLogo = defaultParamsGoogle.bottomMargin


        firework_new = binding!!.includeFindDriver.fireworkNew
        sideDrawerHelper.setupDrawer()
        setupComposeDrawer()

        // UI_FIX: Guard early promo checks to prevent "ghost" banners on app relaunch
        if (!rideStateManager.isRideActive()) {
            logger.i("UI_DIAGNOSTIC: checkPromoAppliedStrip3 proceeding (no active ride)")
            checkPromoAppliedStrip()
        } else {
            logger.i("UI_DIAGNOSTIC: checkPromoAppliedStrip3 SUPPRESSED (ride active)")
        }

        val mLayoutManager2 = LinearLayoutManager(applicationContext)
        binding!!.includeHomeInitial.recyclerAutoCompleteSearch.setLayoutManager(mLayoutManager2)

        topBarAnimation = binding!!.includeHomeInitial.topBarAnimation
        behaviorInitial =
            BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeHomeInitial.slidingLayoutInital)

        behaviorInitial?.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                updateMapOverlayPositions()
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                updateMapOverlayPositions()
            }
        })

        topBehaviour = TopSheetBehavior.from<View>(topBarAnimation!!)

        val isRideCancelIntent = !intent.getStringExtra("RideCancel").isNullOrEmpty() || intent.getBooleanExtra("is_reallocation_push", false)

        if (Preferences.get(
                mContext,
                Preferences.LAST_SESSION_DATA
            ) != "" && !restoreRideOnCreate && !isRideCancelIntent
        ) {
            val i = Intent(mContext, StartBidActivity::class.java)
            startActivity(i)
        }
        // UI_FIX: Handle Book Again EARLY to set correct ride state and suppress home animations
        if (intent.getBooleanExtra("isFromBookAgain", false)) {
            logger.i("UI_FIX: Book Again detected in onCreate, triggering early")
            openFindADriverScreen("BOOK_AGAIN")
        }


        // Shimmer deferred to avoid lag during startup animation
        lifecycleScope.launch {
            delay(500)
            binding?.includeHomeInitial?.shimmerViewHome?.setShimmer(
                AlphaHighlightBuilder().setDuration(2000L).build()
            )
        }

        //****** Find a driver ********//
        composeDestSearchBar = binding!!.includeFindDriver.composeDestSearchBar

        // Defer heavy Compose initializations to keep main thread free for entrance animation
        composeRideOptions = binding!!.includeFindDriver.composeRideOptions
        composePromoBanner = binding!!.includeFindDriver.composePromoBanner
        composeChasingPromoBanner = binding!!.includeFindDriver.composeChasingPromoBanner
        composeHomeInitialChasingPromoBanner = binding!!.includeHomeInitial.composeHomeInitialChasingPromoBanner
        composeOutstandingTopBanner = binding!!.includeFindDriver.composeOutstandingTopBanner
        composeVehicleList = binding!!.includeFindDriver.composeVehicleList
        composeVehicleListSecond = binding!!.includeFindDriver.composeVehicleListSecond
        recyclerViewVehicle = composeVehicleList
        recyclerViewVehicleSecond = composeVehicleListSecond
        composePaymentSection = binding!!.includeFindDriver.composePaymentSection

        // Ensure map overlays (recenter, google logo) and camera bounds update when promo banner height changes
        composePromoBanner?.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            logger.d("PromoBanner: onLayoutChange triggered, visibility=${composePromoBanner?.visibility}")
            updateMapOverlayPositions()
            updateBusyBannerPosition("PROMO_STRIP_LAYOUT_CHANGED")
        }

        composeChasingPromoBanner?.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            updateBusyBannerPosition("PROMO_PROGRESS_LAYOUT_CHANGED")
        }

        binding!!.includeFindDriver.swipeLayoutDriver.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            updateBusyBannerPosition("CASHBACK_STRIP_LAYOUT_CHANGED")
        }

        binding!!.includeFindDriver.slidingLayoutConfirm.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            updateBusyBannerPosition("BOTTOM_SHEET_LAYOUT_CHANGED")
        }

        lifecycleScope.launch {
            delay(150)
            setupDestSearchBarCompose()
            setupRideOptionsCompose()
            // Chasing promo banner is now safe to set up alongside other 150ms Compose views.
            // The double-animation was fixed by deferring animateWhereToBottomSheet() to 300ms
            // (after Compose layout stabilises), so we no longer need a separate 600ms delay here.
            setupChasingPromoBannerCompose()
            setupPromoBannerCompose()
            setupOutstandingTopBannerCompose()
            setupPaymentComposeSection()
            setupPromoCodeSheet()
            setupPlacePickerCompose()

            // Set shimmer content for vehicle list shimmer placeholder
            binding?.includeFindDriver?.shimmerComposeCarList?.apply {
                setViewTreeLifecycleOwner(this@HomeActivity)
                setViewTreeSavedStateRegistryOwner(this@HomeActivity)
                setContent {
                    InRideTheme {
                        com.inride.client.presentation.shimmer.ShimmerCarList()
                    }
                }
            }
            // Set shimmer content for find driver confirm dialog shimmer
            binding?.includeFindDriver?.shimmerComposeFindDriver?.apply {
                setViewTreeLifecycleOwner(this@HomeActivity)
                setViewTreeSavedStateRegistryOwner(this@HomeActivity)
                setContent {
                    InRideTheme {
                        com.inride.client.presentation.shimmer.ShimmerFindDriverDialog()
                    }
                }
            }

            try {
                binding?.getRoot()
                    ?.findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_car_list)
                    ?.setShimmer(AlphaHighlightBuilder().setDuration(2000L).build())
                binding?.includeFindDriver?.shimmerViewContainerCarList?.setShimmer(
                    AlphaHighlightBuilder().setDuration(2000L).build()
                )
                binding?.getRoot()
                    ?.findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_two)
                    ?.setShimmer(
                        AlphaHighlightBuilder().setDuration(2000L).build()
                    )
            } catch (e: Exception) {
                logger.e("Exception occurred in deferred shimmer setup", e)
            }
        }
        // ComposeViews don't need LayoutManager — handled by LazyColumn internally
        behaviorConfirm =
            BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeFindDriver.slidingLayoutConfirm)
        behaviorConfirmButton =
            BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeFindDriver.slidingLayoutBottomConfirm)

        // 2-state bottom sheet: collapsed (peek) → expanded (capped at 75% screen).
        // isFitToContents = true gives only collapsed + expanded (no half-expanded step).
        // maxHeight caps expansion so the sheet never goes beyond 75%.
        behaviorConfirm!!.isFitToContents = true
        behaviorConfirm!!.maxHeight = (screenHeight * 0.75f).toInt()

        val dp = resources.displayMetrics.density

        // --- DEBOUNCED CAMERA UPDATES FOR FIND DRIVER SHEET ---
        var lastSheetTopForCamera = -1

        behaviorConfirm!!.addBottomSheetCallback(object :
            BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED || newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    cameraDebounceHandler.removeCallbacks(cameraDebounceRunnable)
                    cameraDebounceHandler.postDelayed(cameraDebounceRunnable, 500)
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                val currentTop = bottomSheet.top
                // Only recenter on meaningful height change (>15dp)
                if (lastSheetTopForCamera == -1 || Math.abs(lastSheetTopForCamera - currentTop) > (15 * dp)) {
                    lastSheetTopForCamera = currentTop
                    cameraDebounceHandler.removeCallbacks(cameraDebounceRunnable)
                    cameraDebounceHandler.postDelayed(cameraDebounceRunnable, 500)
                }
            }
        })
        // Step 6 Fix: Avoid large blank space by wrapping content and tightening vertical alignment.
        // Make the XML containers wrap their content so they don't reserve extra white space.
        val llParams =
            binding!!.includeFindDriver.llConfirmScreen.layoutParams as ConstraintLayout.LayoutParams
        llParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        // Remove bottom constraint to prevent the container from centering vertically in the sheet.
        llParams.bottomToBottom = ConstraintLayout.LayoutParams.UNSET
        binding!!.includeFindDriver.llConfirmScreen.layoutParams = llParams

        binding!!.includeFindDriver.rlVehicleListContainer.layoutParams.height =
            ViewGroup.LayoutParams.WRAP_CONTENT
        binding!!.includeFindDriver.composeVehicleListSecond.layoutParams.height =
            ViewGroup.LayoutParams.WRAP_CONTENT

        val paymentPeek = behaviorConfirmButton!!.peekHeight // from XML _170sdp
        val sdp5 = (5f * dp).toInt()

        // Content above payment bar: containerPad(8) + handle(4) + optionsGap(_5sdp) + rideOptions(~44dp) + listGap(_5sdp)
        // Reduced from 54dp to 46dp for a tighter fit.
        val topStaticPx = (46 * dp).toInt() + (2 * sdp5)

        // 1.5 items height = ~110dp (tighter than 117dp to ensure no gap)
        val itemHintPx = (110 * dp).toInt()

        val totalVehicleContentPx = topStaticPx + itemHintPx

        // Total peek = PaymentPeek + VehicleContent.
        // Significant reduction to ensure the vehicle list and payment section are compact.
        behaviorConfirm!!.peekHeight = paymentPeek + totalVehicleContentPx
        behaviorConfirmButton!!.maxHeight = 300 * 3
        behaviorConfirmButton!!.isDraggable = false
        // Set initial container style (no promo at startup)
        promoHelper.updateVehicleListContainerStyle(false)

        // Initialize shimmer variables
        shimmerLayout = binding!!.getRoot()
            .findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_car_list)
        shimmer_view_container_two =
            binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_two)
        shimmer_view_dialog =
            binding!!.getRoot().findViewById<ConstraintLayout>(R.id.shimmer_view_dialog)
        shimmer_view_dialogFindDriverConfirm = binding!!.getRoot()
            .findViewById<ConstraintLayout>(R.id.shimmer_view_dialogFindDriverConfirm)
        info_layout = binding!!.getRoot().findViewById<FrameLayout?>(R.id.info_layout)
        vvCouponCodeConfirm = binding!!.getRoot().findViewById<View?>(R.id.vvCouponCodeConfirm)
        tvCouponCode = binding!!.getRoot().findViewById<TextView?>(R.id.tvCouponCode)

        logger.d("HomeTime: before fetcurrentLocation took ${System.currentTimeMillis() - homeStart}ms")
        syncStateFromPreferences()
        fetcurrentLocation()

        if (paymentPrereference == "1") {
            binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text =
                getString(R.string.cash_payment)
        } else {
            binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text =
                getString(R.string.wallet_payment)
        }
        updatePaymentState()

        // UI_FIX: Guard hourly ride visibility to prevent UI leakage during active rides
        if (Preferences.getInt(
                mContext,
                Preferences.KEY_IS_HOURLY_RIDE
            ) == 1 && !rideStateManager.isRideActive()
        ) {
            logger.i("UI_DIAGNOSTIC: Showing llHourlyRide")
            binding!!.includeFindDriver.llHourlyRide.visibility = View.VISIBLE
        } else {
            logger.i("UI_DIAGNOSTIC: Hiding llHourlyRide (either disabled or ride active)")
            binding!!.includeFindDriver.llHourlyRide.visibility = View.GONE
        }

        sideDrawerHelper.setupDrawerClickListeners()

        binding!!.includeFindDriver.llHourlyBack.setSafeOnClickListener {
            if (isPromoVisible) {
                setCashbackVisibility(true)

                // UI_FIX: Only show cashback if we are NOT in an active ride
                if (rideStateManager.currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.IDLE ||
                    rideStateManager.currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.FIND_DRIVER
                ) {
                    setCashbackVisibility(true)
                } else {
                    binding!!.includeFindDriver.llCashBackDriver.visibility = View.GONE
                }
            } else {
                logger.w("Promo: checkPromoAppliedStrip4")
                checkPromoAppliedStrip()
            }

            //callApiGetRegionFare();
            binding!!.includeFindDriver.llHourlyBack.visibility = View.GONE
            binding!!.includeFindDriver.llHourlyRide.visibility = View.VISIBLE
            binding!!.includeFindDriver.llFinddriverScheduleride.visibility = View.VISIBLE

            for (i in regions.indices) {
                regions[i]!!.isHourly = false
            }

            for (i in Oldregions.indices) {
                Oldregions[i]!!.isHourly = false
            }

            for (i in Secondregions.indices) {
                Secondregions[i]!!.isHourly = false
            }

            refreshVehicleLists()
        }

        binding!!.includeFindDriver.llHourlyRide.setSafeOnClickListener {
            if (binding!!.includeHomeInitial.swipeLayout.visibility == View.VISIBLE) {
                binding!!.includeFindDriver.swipeLayoutDriver.visibility = View.GONE
                binding!!.includeFindDriver.llCashBackDriver.visibility = View.GONE
            }
            binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
            promoHelper.hidePromoBanner()

            if (vehiclesRegionAdapter != null) {
                binding!!.includeFindDriver.llHourlyBack.visibility = View.VISIBLE
                binding!!.includeFindDriver.llHourlyRide.visibility = View.GONE
                binding!!.includeFindDriver.llFinddriverScheduleride.visibility = View.GONE
                for (i in regions.indices) {
                    regions[i]!!.isHourly = true
                }

                for (i in Oldregions.indices) {
                    Oldregions[i]!!.isHourly = true
                }

                for (i in Secondregions.indices) {
                    Secondregions[i]!!.isHourly = true
                }

                refreshVehicleLists()
            }
        }

        refrralHelper.setupPromoClickListeners()

        // onMyLocationClick() callback now handles this via compose

        binding!!.includeFindDriver.llPaymentDialog.setSafeOnClickListener {
            val i = Intent(mContext, WalletBalanceActivity::class.java)
            i.putExtra("isFromWhereTo", true)
            //startActivity(i);
            startActivityForResult(i, 1011)
        }

        placeAutocomplete =
            supportFragmentManager.findFragmentById(R.id.place_autocomplete) as? AutocompleteSupportFragment
        placeAutocomplete?.setPlaceFields(
            mutableListOf<Field?>(
                Field.ID,
                Field.NAME,
                Field.LAT_LNG,
                Field.ADDRESS,
                Field.ADDRESS_COMPONENTS
            )
        )

        placeAutocomplete?.setOnPlaceSelectedListener(object : PlaceSelectionListener {
            override fun onError(status: Status) {
            }

            override fun onPlaceSelected(place: Place) {
                val latitude = place.latLng.latitude
                val longitude = place.latLng.longitude
                if (!isSingleMapRidePanelActive()) {
                    mMap!!.clear()
                    activeRideMapHelper.resetMarkerReferences()
                }
                mMap!!.setOnMapLoadedCallback {
                    callGetCityApiOnSetOnMap(latitude, longitude)
                    if (this@HomeActivity.currentEditFocus) mMap!!.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(latitude, longitude), 17f
                        )
                    )
                    else mMap!!.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(
                                latitude,
                                longitude
                            ), 15f
                        )
                    )
                }
            }
        })

        binding!!.includeFindDriver.imgDestinationBack.setOnSingleClickListener(1200L) {
            onBackPressed()
        }

        binding!!.includeFindDriver.imgDestinationRight.setSafeOnClickListener {
            val currentDestName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
            val currentDestLat = Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
            val currentDestLng = Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "edit_clicked - current_destination_name: $currentDestName, current_destination_lat: $currentDestLat, current_destination_lng: $currentDestLng"
            )
            logger.d("EDIT_ROUTE_STATE_ON_EDIT_CLICK: isEditRouteFlow=$isEditRouteFlow, cameFromFindDriver=$cameFromFindDriver, currentScreen=${rideStateManager.currentPanel}, sourceName='${selectedSourceLocation?.address}', destinationName='${selectedDestinationLocation?.address}'")
            logger.d("EDIT_ROUTE_CLICKED: transitioning from Find Driver to Set Destination")
            isEditRouteFlow = true
            cameFromFindDriver = true
            onBackPressed()
        }


        binding!!.includeFindDriver.buttonConfirmRequest.setOnSingleClickListener {
            val balanceFloat = Preferences.getDouble(mContext, Preferences.WALLET_BALANCE)
            if (balanceFloat < 0) {
                showOutstandingBalanceDialog = true
                return@setOnSingleClickListener
            }
            ensureNotificationPermissionBeforeRide {
                // Find selected region from Compose-managed region lists
                @Suppress("UNCHECKED_CAST")
                val selectedRegion = (regions as? ArrayList<Region>)?.firstOrNull { it.isSelected }
                if (selectedRegion != null) {
                    logger.e("Yaad marker step 2")
                    val nearestDriverEta = selectedRegion.nearestDriverEta
                    // Busy validation applies to "Now" rides only.
                    if (!isScheduleON && nearestDriverEta != null && nearestDriverEta == 0) {
                        val title = selectedRegion.regionName + " " + getString(R.string.cars_busy)
                        showBusyBanner(title)
                    } else {
                        if (selectedRegion.promo_applied != 0) {
                            val walletBala =
                                Preferences.getDouble(mContext, Preferences.WALLET_BALANCE)
                            val farePrice = selectedRegion.after_promo_fare

                            if (selectedRegion.isHourly) {
                                callApiStartBidHourly(
                                    selectedRegion,
                                    binding!!.includeFindDriver.buttonConfirmRequest
                                )
                            } else {
                                callApiStartBid(
                                    selectedRegion,
                                    selectedRegion.after_promo_fare,
                                    binding!!.includeFindDriver.buttonConfirmRequest
                                )
                            }
                        } else {
                            logger.e("Yaad 33: Hourly=${selectedRegion.isHourly}")
                            if (selectedRegion.isHourly) {
                                callApiStartBidHourly(
                                    selectedRegion,
                                    binding!!.includeFindDriver.buttonConfirmRequest
                                )
                            } else {
                                isOfferFareShow = true
                                gofromfindDriver = 1
                                val gson = Gson()
                                val selectedRegionData = gson.toJson(selectedRegion)
                                val i = Intent(mContext, OfferYourFareActivity::class.java)
                                i.putExtra("latitude", sourceLatitude)
                                i.putExtra("longitude", sourceLongitude)
                                i.putExtra("op_drop_latitude", destinationLatitude)
                                i.putExtra("op_drop_longitude", destinationLongitude)
                                i.putExtra("currency", mCurrency)
                                i.putExtra("selectedRegionData", selectedRegionData)
                                startActivityForResult(i, 1001)
                            }
                        }
                    }
                }
            }
        }
        scheduleHelper.setupConfirmScheduleClickListener()

        binding!!.includeMapIcon.imgCurrentLocation.setOnSingleClickListener { //amn back
            logger.d("Manual Recenter Button Clicked")
            triggerMapRecenter("ManualButton")
        }

        bottomSheetHelper.setupBehaviorConfirmCallbacks()

        binding!!.includeHomeInitial.recyclerAutoCompleteSearch.setOnTouchListener { _: View?, _: MotionEvent? ->
            Utils.hideKeyboard(this@HomeActivity)
            false
        }

        binding!!.includeHomeInitial.imgSetOnMapDestination.setSafeOnClickListener { setOnMapDestinationClick() }

        binding!!.includeHomeInitial.imgSetOnMapSource.setSafeOnClickListener { _: View? -> setOnMapSourceClick() }

        searchHelper.setupSearchListeners()




        binding!!.includeHomeInitial.llWhereTo.setOnSingleClickListener {
            manageState = ApiResponseFlags.OPEN_WHERE_TO
            openWhereToBotoomSheet(focusDestination = true)
        }

        binding!!.includeHomeInitial.imgCollepseSheet.setSafeOnClickListener {
            android.util.Log.i(
                "RideCancelRestore",
                "Cross button clicked: returning to Home from WhereTo"
            )
            try {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(
                    binding!!.includeHomeInitial.imgCollepseSheet.windowToken,
                    InputMethodManager.RESULT_UNCHANGED_SHOWN
                )
            } catch (e: Exception) {
            }

            if (fromDriver) {
                openFindADriverScreen("fromDriver")
            } else {
                // Cross (X) button — returning from vehicle listing or searching to Home initial state.
                if (openFindDriverFrom == "NORMAL" || openFindDriverFrom == "BOOK_AGAIN") {
                    resetPickupToCurrentLocation("CROSS_CLICK_HOME_RETURN")
                    updatePickupManualSelection(false)

                    // Cancel schedule if active — reset to initial schedule icon
                    if (isScheduleON) {
                        isScheduleON = false
                        scheduleDateTime = ""
                        scheduleDateTimeFormate = ""
                        singleClickScheduleRIde = true
                        binding?.includeHomeInitial?.txtNewScheduleView?.visibility = View.VISIBLE
                        binding?.includeHomeInitial?.txtScheduleTimeView?.visibility = View.GONE
                    }

                    // Clear custom markers and polyline from the map
                    MarkerHelper().clearCustomerMarkers(markersCustomers)
                    if (pathToDropLocationPolyline != null) {
                        pathToDropLocationPolyline!!.remove()
                        pathToDropLocationPolyline = null
                    }

                    whereToState = whereToState.copy(
                        destinationText = "",
                        showCurrentLocation = false,
                        scheduleText = ""
                    )

                    // Clear destination data
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, "")
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, "")
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, "")
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY, "")
                    Preferences.save(mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", "")
                    destinationLatitude = 0.0
                    destinationLongitude = 0.0

                    behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                    android.util.Log.i("RideCancelRestore", "Home page restored (Collapsed state)")
                }
                fromDriver = false
            }
        }

        bottomSheetHelper.setupBehaviorInitialCallbacks()

        binding!!.includeHomeInitial.imageViewBackSearch.setSafeOnClickListener {
            if (isBackPress) {
            } else {
                isBackPress = true
                onBackPressed()
            }
        }

        //aman schedule
        scheduleHelper.setupScheduleClickListeners()

        callHandler()

        sideDrawerHelper.setupSocialLinks()

        llRideCancelledStatus = binding!!.includeFindDriver.relativeFindDriver
        //Ride Cancel — go straight to vehicle listing so user can rebook quickly
        if (!isRideCancelByUser.isNullOrEmpty() || intent.getBooleanExtra("is_reallocation_push", false)) {
            // ALWAYS call API to get source of truth. The push payload is often missing rebooked_after_cancel!
            MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.disconnectSocket()
            activeRideMapHelper.clearActiveRideMapData()
            clearDriverMarkers()
            clearHomeDriverMarkersOnly()
            
            // Store the original intent so ApiHelper can pass it to handleRideCancelIntent if it's a normal cancel
            pendingRideCancelIntent = intent
            
            apiHelper.callApiLoginAccessToken()
        }

        // Handle Book Again on creation (Already handled early in onCreate for UI state sync)
        val isFromBookAgain = intent.getBooleanExtra("isFromBookAgain", false)

        // Keep whereToLayout invisible until the entrance animation is ready to fire.
        // Setting VISIBLE here caused a one-frame flash (sheet visible at position 0)
        // before the OnGlobalLayoutListener pushed it off-screen — appearing as a
        // second slide-up. INVISIBLE keeps layout space so CoordinatorLayout positions
        // children correctly; animateWhereToBottomSheet() will set VISIBLE when ready.
        if (!isFromDriver && !isFromBookAgain && !intent.hasExtra("pickupLatitude")) {
            binding!!.includeHomeInitial.whereToLayout.visibility = View.INVISIBLE
        } else {
            binding!!.includeHomeInitial.whereToLayout.visibility = View.GONE
        }

        logger.d("HomeTime: before Compose setup took ${System.currentTimeMillis() - homeStart}ms")
        setupComposeHomeContent()
        setupComposeRidePanel()

        // Defer entrance animation until AFTER Compose has completed its first layout pass.
        // animateWhereToBottomSheet() was previously called early (before setupComposeHomeContent),
        // causing two issues:
        //   1. behaviorInitial.peekHeight changed by LaunchedEffect inside composeHomeInitial,
        //      repositioning the sheet mid-animation → visible double-animation.
        //   2. The VISIBLE override at line above reset INVISIBLE, causing a one-frame flash.
        // 300ms gives Compose two full layout passes to stabilise before the sheet slides in.
        lifecycleScope.launch {
            delay(300)
            if (isRideCancelByUser.isNullOrEmpty()) {
                animateWhereToBottomSheet()
            }
        }
        //setupInAppPopup()

        if (BuildConfig.DEBUG) {
            socketDebugOverlay = SocketDebugOverlay(this)
        }

        // Register EventBus once per activity instance (paired with onDestroy unregister).
        // Using onCreate/onDestroy instead of onStart/onStop prevents double-registration
        // when the activity is temporarily stopped and restarted (e.g. back navigation).
        try {
            if (!EventBus.getDefault().isRegistered(this)) {
                EventBus.getDefault().register(this)
            }
        } catch (e: Exception) {
            logger.e("HomeActivity EventBus register error", e)
        }

        // Restore API addresses from cache if memory state is empty (Phase 1A restoration)
        if (apiSavedAddresses.isEmpty() && apiRecentAddresses.isEmpty()) {
            reloadApiAddressesFromCache()
            if (apiSavedAddresses.isNotEmpty() || apiRecentAddresses.isNotEmpty()) {
                refreshWhereToTabs()
            }
        }

        logger.d("HomeTime: onCreate DONE took ${System.currentTimeMillis() - homeStart}ms")

        if (intent.getBooleanExtra("isFromBookAgain", false)) {
            android.util.Log.i(
                "BOOK_AGAIN_PERF",
                "find_driver_ui_requested (onCreate): ${System.currentTimeMillis()}"
            )
            openFindADriverScreen("BOOK_AGAIN")
        }

        // DRIVER_REQUEST_TIMER: Handle notification-based deep links on fresh start (e.g. Fare Update flag 304)
        handleNotificationIntent(intent)
    }

    /**
     * Clears the ride-state notification from the system tray when the user taps it
     * (so it doesn't stay visible after being actioned) OR when a superseding state
     * notification replaces the previous one.
     *
     * Notification ID map:
     *   2090 — all ride-state notifications (ACCEPTED / ARRIVING / STARTED)
     *   RATING_NOTIFICATION_ID (1001) — RIDE_ENDED
     *   DRIVER_CANCEL_NOTIFICATION_ID (3007) — driver cancelled
     */
    fun clearRideNotificationForFlag(flag: Int) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        when (flag) {
            com.inride.client.core.common.PushFlags.RIDE_ACCEPTED.getOrdinal(),
            com.inride.client.core.common.PushFlags.DRIVER_ARRIVED.getOrdinal(),
            com.inride.client.core.common.PushFlags.RIDE_STARTED.getOrdinal(),
            com.inride.client.core.common.PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() -> {
                // Clear both the generic ride notification AND any leftover rating notif
                nm.cancel(2090)
                nm.cancel(com.inride.client.core.fcm.NotificationConstant.RATING_NOTIFICATION_ID)
            }
            com.inride.client.core.common.PushFlags.RIDE_ENDED.getOrdinal() -> {
                // Clear generic ride notification, rating notification stays until rating is submitted
                nm.cancel(2090)
            }
            com.inride.client.core.common.PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal(),
            com.inride.client.core.common.PushFlags.CHANGE_STATE.getOrdinal() -> {
                nm.cancel(2090)
                nm.cancel(com.inride.client.core.fcm.NotificationConstant.DRIVER_CANCEL_NOTIFICATION_ID)
            }
            -1 -> {
                // Flag not set — clear the common ride notification defensively
                nm.cancel(2090)
            }
        }
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        val messageJson = intent.getStringExtra("messageJson")
        val isUpdateFare = intent.getBooleanExtra("updateFare", false)
        if (isUpdateFare) {
             android.util.Log.d("UPDATED_FARE_PUSH", "notification_clicked")
        }
        if (!messageJson.isNullOrEmpty()) {
            android.util.Log.d("UPDATED_FARE_PUSH", "payload_received")
            logger.d("handleNotificationIntent: processing messageJson - $messageJson")
            try {
                val jObj = org.json.JSONObject(messageJson)
                val flag = jObj.optInt("flag", 0)
                if (flag == 304) {
                    val fare = jObj.optString("fare", "")
                    // Try to get currency from field, or extract from message string
                    var currency = jObj.optString("currency", "")
                    if (currency.isEmpty()) {
                        val message = jObj.optString("message", "")
                        currency = when {
                            message.contains("₹") -> "₹"
                            message.contains("SAR") -> "SAR"
                            message.contains("$") -> "$"
                            else -> Preferences.get(this, Preferences.CURRENCY) ?: "SAR"
                        }
                    }

                    android.util.Log.d("FARE_UPDATE_JOURNEY", "[3] handleNotificationIntent: parsed flag 304. currency=$currency, fare=$fare")

                    if (fare.isNotEmpty()) {
                        if (rideStateManager.currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVING ||
                            rideStateManager.currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVED ||
                            rideStateManager.currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.STARTED) {
                            android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_detected")
                            android.util.Log.d("UPDATED_FARE_PUSH", "popup_shown_on_active_ride")
                            runOnUiThread {
                                android.util.Log.d("FARE_UPDATE_JOURNEY", "[4] handleNotificationIntent: Calling showFareUpdatePremiumDialog")
                                showFareUpdatePremiumDialog(currency, fare)
                            }
                        } else {
                            android.util.Log.d("UPDATED_FARE_PUSH", "blocked_popup_on_home")
                            android.util.Log.d("UPDATED_FARE_PUSH", "navigating_to_active_ride")
                            android.util.Log.d("UPDATED_FARE_PUSH", "pending_popup_saved")
                            android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_started")
                            com.inride.client.core.common.Preferences.save(this@HomeActivity, "PENDING_FARE_UPDATE_AMOUNT", fare)
                            com.inride.client.core.common.Preferences.save(this@HomeActivity, "PENDING_FARE_UPDATE_CURRENCY", currency)
                            apiHelper.callApiLoginAccessToken()
                        }
                    }
                }
            } catch (e: Exception) {
                logger.e("handleNotificationIntent: error parsing JSON", e)
            }
        }
    }
    // ─── Compose No-Internet Banner ─────────────────────────────
    private fun setupComposeRidePanel() {
        binding!!.composeRidePanel.setViewTreeLifecycleOwner(this)
        binding!!.composeRidePanel.setViewTreeSavedStateRegistryOwner(this)
        binding!!.composeRidePanel.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

        binding!!.composeRidePanel.setContent {
            val arrivingState by arrivingViewModel.uiState.collectAsState()
            InRideTheme {
                com.inride.client.presentation.arriving.ui.ArrivingDriverScreen(
                    viewModel = arrivingViewModel,
                    onCallDriver = { arrivingViewModel.onCallDriverClicked() },
                    onCancelRide = { arrivingViewModel.requestCancelRide() },
                    onChat = { arrivingViewModel.onChatClicked() },
                    onWhatsApp = {
                        val driverPhone = arrivingState.driverInfo.phoneNumber
                        if (driverPhone.isNotBlank()) {
                            openWhatsApp(driverPhone)
                        }
                    },
                    onShareRide = { arrivingViewModel.onShareRideClicked() },
                    onSafety = { arrivingViewModel.showSafetySheet() },
                    onUpdateFare = { arrivingViewModel.showUpdateFareSheet() },
                    onEditDestination = {
                        // Open the Edit Destination search popup instead of the map picker.
                        editDestinationHelper.show(
                            pickupAddress = arrivingState.pickupAddress,
                            dropAddress = arrivingState.dropAddress,
                            engagementId = arrivingState.engagementId,
                            dropLat = arrivingState.dropLocation?.latitude ?: 0.0,
                            dropLng = arrivingState.dropLocation?.longitude ?: 0.0
                        )
                    },
                    onUpdateCurrentLocation = {
                        // Calculate padding for bottom sheet to align pin with map target
                        val density = resources.displayMetrics.density
                        val paddingPx = (230 * density).toInt()
                        mMap?.setPadding(0, 0, 0, paddingPx)
                        currentEditFocus = false
                        isRidePlacePickerSession = true
                        showComposeWhereToSheet(false)
                        binding?.includeHomeInitial?.whereToLayout?.visibility = View.GONE
                        placePickerState.isVisible = true
                        placePickerState.isSource = true
                        placePickerState.buttonText = getString(R.string.confirm_location)
                        placePickerState.placeName = getString(R.string.set_pickup_loc)
                        placePickerState.placeAddress = getString(R.string.confirm_pickup_loc)
                        placePickerState.isLoading = true
                        placePickerState.skipInitialShimmer = false
                        // Confirm is enabled at the start — marker begins at the geofence centre.
                        placePickerState.isConfirmEnabled = true
                        activeRideMapHelper.removePickupMarker()
                        activeRideMapHelper.removeActiveRidePolyline()
                        binding?.composeRidePanel?.visibility = View.GONE
                        binding?.composePlacePicker?.visibility = View.VISIBLE

                        val currentPickup = LatLng(
                            arrivingState.initialPickupLocation?.latitude ?: arrivingState.pickupLocation?.latitude ?: currentLatitude,
                            arrivingState.initialPickupLocation?.longitude ?: arrivingState.pickupLocation?.longitude ?: currentLongitude
                        )
                        mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentPickup, 17f))

                        // Draw 120 m geofence circle centred at the original pickup location.
                        geofenceCircleOverlay?.remove()
                        geofenceCenter = currentPickup
                        geofenceCircleOverlay = mMap?.addCircle(
                            CircleOptions()
                                .center(currentPickup)
                                .radius(com.inride.client.presentation.home.helper.MapHelper.GEOFENCE_RADIUS_METERS)
                                .strokeColor(android.graphics.Color.parseColor("#FF1976D2"))   // solid blue stroke
                                .fillColor(android.graphics.Color.parseColor("#261976D2"))      // 15% opaque blue fill
                                .strokeWidth(3f)
                        )

                        // Immediately validate the initial confirm-enabled state against the
                        // current camera position. The camera was just moved to currentPickup,
                        // so distance ≈ 0 and the button should always be enabled at open time.
                        // This prevents stale isConfirmEnabled=false from a previous session
                        // from leaking into the new session (belt-and-suspenders safety check).
                        val camTarget = mMap?.cameraPosition?.target
                        if (camTarget != null) {
                            val initialDist = com.google.maps.android.SphericalUtil.computeDistanceBetween(currentPickup, camTarget)
                            placePickerState.isConfirmEnabled = initialDist <= com.inride.client.presentation.home.helper.MapHelper.GEOFENCE_RADIUS_METERS
                            android.util.Log.d(
                                "GEOFENCE",
                                "initial_geofence_check: dist=${initialDist.toInt()}m, enabled=${placePickerState.isConfirmEnabled}"
                            )
                        } else {
                            // Camera not ready — default to enabled since marker starts at center
                            placePickerState.isConfirmEnabled = true
                        }

                        android.util.Log.d(
                            "GEOFENCE",
                            "geofence_circle_drawn: center=$currentPickup radius=${com.inride.client.presentation.home.helper.MapHelper.GEOFENCE_RADIUS_METERS}m"
                        )
                    },
                    onBackClick = {
                        if (arrivingState.ridePhase != com.inride.client.presentation.arriving.model.RidePhase.STARTED) {
                            arrivingViewModel.requestCancelRide()
                        }
                    },
                    onEmergencyAssist = {
                        arrivingViewModel.dismissSafetySheet()
                        Utils.openCallIntent(this@HomeActivity, "911")
                    },
                    onShareTripDetails = { arrivingViewModel.onShareRideClicked() },
                    onInRideSupport = {
                        arrivingViewModel.sendEmergencyAlert()
                        arrivingViewModel.requestCallback()
                    },
                    onEmergencyCall = {
                        Utils.openCallIntent(this@HomeActivity, "911")
                    },
                    onDismissSafety = { arrivingViewModel.dismissSafetySheet() },
                    onDismissEmergency = { arrivingViewModel.dismissEmergencySheet() },
                    onMyLocationClick = {
                        // Explicit user intent to recenter — reset gesture cooldown so it
                        // always fires immediately regardless of recent map interaction.
                        activeRideMapHelper.resetGestureCooldown()
                        recenterActiveRideMap()
                    },
                    onDismissUpdateFare = { arrivingViewModel.dismissUpdateFareSheet() },
                    onConfirmUpdateFare = { newFare -> arrivingViewModel.updateFinalFare(newFare) },
                    onBottomSheetHeightChanged = { height ->
                        // Optional: update map padding based on sheet height
                    }
                )
            }
        }
    }

    private fun setupUniversalDialogs() {
        val composeUniversalDialog = findViewById<ComposeView>(R.id.composeUniversalDialog)
        composeUniversalDialog.setViewTreeLifecycleOwner(this)
        composeUniversalDialog.setViewTreeSavedStateRegistryOwner(this)
        composeUniversalDialog.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeUniversalDialog.setContent {
            InRideTheme {
                if (showOutstandingBalanceDialog) {
                    val balanceFloat = Preferences.getDouble(mContext, Preferences.WALLET_BALANCE)
                    val rawBalance = kotlin.math.abs(balanceFloat).toInt().toString()
                    OutstandingBalanceDialog(
                        amount = rawBalance,
                        currency = mCurrency ?: "",
                        onPayNow = {
                            showOutstandingBalanceDialog = false
                            val intent = Intent(mContext, RechargeWalletActivity::class.java)
                            intent.putExtra("amountAdd", rawBalance)
                            intent.putExtra("isRequiredAmountFlow", true)
                            startActivity(intent)
                        },
                        onCancel = {
                            showOutstandingBalanceDialog = false
                        }
                    )
                }

                if (showNotificationPermissionDialog) {
                    NotificationPermissionDialog(
                        onSettings = {
                            openAppNotificationSettings()
                        },
                        onCancel = {
                            showNotificationPermissionDialog = false
                            pendingRideCreationAction = null
                        }
                    )
                }
            }
        }
    }

    fun clearHomeMapMarkers() {
        if (mMap == null) return
        val currentPanelVal = rideStateManager.currentPanel
        val isIdleOrFindDriver = currentPanelVal == com.inride.client.presentation.home.helper.HomeRidePanel.IDLE || 
                                 currentPanelVal == com.inride.client.presentation.home.helper.HomeRidePanel.FIND_DRIVER


        if (isIdleOrFindDriver) {
            // Only clear route polylines and customer markers
            pathToDropLocationPolyline?.remove()
            pathToDropLocationPolyline = null
            pathToDropLocationPolylineOptions = null
            
            MarkerHelper().clearCustomerMarkers(markersCustomers, currentPanelVal.name)
            MarkerHelper().clearCurrentLocationMarker(markersCurrentLocation)
        } else {
            // Aggressive map clear to remove all untracked markers and polylines
            mMap?.clear()

            // Clear tracked lists to keep state in sync
            MarkerHelper().clearCustomerMarkers(markersCustomers, currentPanelVal.name)
            MarkerHelper().clearCurrentLocationMarker(markersCurrentLocation)

            // Explicitly remove and clear nearby drivers
            clearHomeDriverMarkersOnly("ACTIVE_RIDE")
            if (mDriverList != null) {
                for (driver in mDriverList!!) {
                    driver?.marker?.remove()
                    driver?.marker = null
                }
                mDriverList!!.clear()
            }
        }

        // Reset polyline references (safety fallback)
        pathToDropLocationPolyline = null
        pathToDropLocationPolylineOptions = null

        // Reset ActiveRideMapHelper internal references
        activeRideMapHelper.clearActiveRideMapData()

        // Restore blue dot current location
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mMap?.isMyLocationEnabled = true
        }

        // 7. Reset coordinates and preferences if in IDLE state (but not if editing the current route)
        if (rideStateManager.currentPanel == HomeRidePanel.IDLE && !isEditRouteFlow && !cameFromFindDriver) {
            destinationLatitude = 0.0
            destinationLongitude = 0.0

            // Clear the saved destination preferences so next expansion starts fresh
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, "0.0")
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, "0.0")
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, "")
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY, "")
            Preferences.save(mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", "")

            // Reset marker refresh state so transition back to search flow is fresh
            resetLastRefreshedMarkerState()
        }
    }

    private fun setupComposeNoInternetBanner() {
        binding!!.composeNoInternetBanner.apply {
            setViewTreeLifecycleOwner(this@HomeActivity)
            setViewTreeSavedStateRegistryOwner(this@HomeActivity)
            setViewCompositionStrategy(
                androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )
            setContent {
                com.inride.client.presentation.theme.InRideTheme {
                    com.inride.client.presentation.compose.NoInternetBannerOnly()
                }
            }
        }
    }

    // ─── Compose Drawer Setup ────────────────────────────────────

    private fun setupComposeDrawer() {
        val composeDrawer = binding!!.composeDrawerContent
        composeDrawer.setViewTreeLifecycleOwner(this)
        composeDrawer.setViewTreeSavedStateRegistryOwner(this)
        composeDrawer.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeDrawer.setContent {
            com.inride.client.presentation.theme.InRideTheme {
                com.inride.client.presentation.composables.DrawerContent(
                    userName = drawerUserName,
                    ratingText = drawerUserRating,
                    profileImageUrl = drawerProfileImageUrl,
                    onProfileClick = {
                        drawerLayout?.closeDrawers()
                        startActivity(
                            android.content.Intent(
                                this@HomeActivity,
                                AccountActivity::class.java
                            )
                        )
                    },
                    menuContent = {
                        drawerMenuAdapter?.ComposeAdapter()
                    },
                    onInstagramClick = { sideDrawerHelper.openInstagram() },
                    onTwitterClick = { sideDrawerHelper.openTwitter() },
                    onFacebookClick = { sideDrawerHelper.openFacebook() },
                    onBecomeDriverClick = { sideDrawerHelper.openBecomeDriver() }
                )
            }
        }
    }

    // ─── Compose Home Initial Content Setup ────────────────────

    @Suppress("UNCHECKED_CAST")
    private fun setupComposeHomeContent() {
        // Create ComposeView and embed it INSIDE the bottom sheet container (slidingLayoutInital)
        // This way the existing BottomSheetBehavior handles the 3-step sliding natively.
        composeHomeInitial = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@HomeActivity)
            setViewTreeSavedStateRegistryOwner(this@HomeActivity)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            id = View.generateViewId()
            // Respect ride cancel state: Hide if show-vehicles is already requested
            // UI_FIX: Ensure it is HIDDEN if we are in Find Driver mode (e.g. BOOK_AGAIN)
            visibility = if (isFromDriver) View.GONE else View.VISIBLE
        }

        // Add ComposeView inside slidingLayoutInital (the bottom sheet ConstraintLayout)
        val slidingLayout = binding!!.includeHomeInitial.slidingLayoutInital

        // Ensure ViewTreeLifecycleOwner is set so ComposeView can find it
        // (fixes IllegalStateException: ViewTreeLifecycleOwner not found)
        slidingLayout.setViewTreeLifecycleOwner(this)
        slidingLayout.setViewTreeSavedStateRegistryOwner(this)

        // Disable clipping so Compose can draw the "Set Destination" header above the bottom sheet
        slidingLayout.clipChildren = false
        slidingLayout.clipToPadding = false

        val coordinatorLayout = binding!!.includeHomeInitial.whereToLayout
        coordinatorLayout.clipChildren = false
        coordinatorLayout.clipToPadding = false

        if (slidingLayout is androidx.constraintlayout.widget.ConstraintLayout) {
            // Use MATCH_CONSTRAINT (0dp) with edge constraints instead of MATCH_PARENT
            // to ensure ConstraintLayout always provides bounded height to the ComposeView.
            // MATCH_PARENT in ConstraintLayout can yield unbounded constraints, which
            // crashes LazyColumn with "infinity maximum height" error.
            val lp = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(
                0, 0
            ).apply {
                topToTop = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                bottomToBottom =
                    androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                startToStart =
                    androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
            }
            slidingLayout.addView(composeHomeInitial, lp)
        }

        // Set initial source text to the live current-location address so it's never empty when user
        // clicks a tab item right after app loads (prevents "Please enter start location" toast)
        val savedSrcName = Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) ?: ""
        val isProtected = isPickupProtectedFromGpsOverwrite()

        val initialCurrentAddress = AddressUtil.getCurrentLocationDisplayAddress(
            mContext,
            getString(R.string.current_location)
        )

        whereToState = whereToState.copy(
            sourceText = if (savedSrcName.isNotEmpty()) savedSrcName else initialCurrentAddress
        )

        // Only update memory coordinates if not protected
        if (!isProtected && currentLatitude != 0.0 && currentLongitude != 0.0) {
            sourceLatitude = currentLatitude
            sourceLongitude = currentLongitude
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, sourceLatitude.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, sourceLongitude.toString())
        }

        // Hide old XML content immediately so it doesn't flash before Compose UI loads
        binding?.includeHomeInitial?.ggg?.visibility = View.GONE
        binding?.includeHomeInitial?.llWhereTo?.visibility = View.GONE
        binding?.includeHomeInitial?.vvLineinitial12?.visibility = View.GONE
        binding?.includeHomeInitial?.llWhereDestinationForBottoms?.visibility = View.GONE
        binding?.includeHomeInitial?.llWhereSourceForBottoms?.visibility = View.GONE
        binding?.includeHomeInitial?.imgCollepseSheet?.visibility = View.GONE
        binding?.includeHomeInitial?.textScheduleTimeDate?.visibility = View.GONE

        composeHomeInitial?.setContent {
            val _version = whereToVersion  // observe version changes
            // Cache callbacks to avoid creating new instances on every recomposition
            val callbacks = remember { createWhereToCallbacks() }
            val density = androidx.compose.ui.platform.LocalDensity.current
            
            androidx.compose.runtime.LaunchedEffect(whereToState.tabs, whereToState.isLoading) {
                val hasTabs = whereToState.tabs.isNotEmpty()
                val isLoading = whereToState.isLoading
                
                val newPeekHeight = if (!hasTabs && !isLoading) {
                    (85 * density.density).toInt()
                } else {
                    (302 * density.density).toInt()
                }
                
                if (behaviorInitial?.peekHeight != newPeekHeight) {
                    behaviorInitial?.peekHeight = newPeekHeight
                    
                    composeInAppBanner?.let { banner ->
                        val lp = banner.layoutParams as? androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams
                        if (lp != null) {
                            lp.bottomMargin = newPeekHeight
                            banner.layoutParams = lp
                        }
                    }
                }
            }

            InRideTheme {
                WhereToCard(
                    state = whereToState,
                    callbacks = callbacks,
                    tabContent = { _: Int, datum ->
                        val items = datum.list?.filterNotNull() ?: emptyList()
                        HomeTabListContent(
                            items = items,
                            tabName = datum.typeName ?: "",
                            typeId = datum.typeId ?: 0,
                            listType = if (whereToState.slideOffset > 0.5f) "2" else "1",
                            currentEditFocus = currentEditFocus,
                            slideOffset = whereToState.slideOffset,
                            showCurrentLocation = whereToState.showCurrentLocation,
                            isSourceFocused = whereToState.isSourceFocused,
                            isDestinationFocused = whereToState.isDestinationFocused,
                            onItemClick = { item, tabName, index ->
                                handleWhereToItemClick(item, tabName, index)
                            },
                            onFavoriteClick = { item ->
                                handleWhereToFavoriteClick(item)
                            },
                            onSetOnMapClick = {
                                if (currentEditFocus) {
                                    setOnMapDestinationClick()
                                } else {
                                    setOnMapSourceClick()
                                }
                            },
                            onCurrentLocationClick = {
                                handleCurrentLocationClick()
                            }
                        )
                    }
                )
            }
        }
    }

    // ─── InApp Popup Setup ──────────────────────────────────────

    /**
     * Only parses popup data from preferences. Views are added lazily
     * when data exists — never pre-added to the hierarchy so they
     * cannot intercept touches or interfere with other views.
     */

    /**
     * Lazily creates and adds the banner ComposeView into the CoordinatorLayout,
     * positioned just above the bottom sheet.
     */
    private fun showInAppBanner() {
        // Remove previous banner if any
        removeInAppBanner()

        composeInAppBanner = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@HomeActivity)
            setViewTreeSavedStateRegistryOwner(this@HomeActivity)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            id = View.generateViewId()
        }

        val coordinatorLayout = binding!!.includeHomeInitial.whereToLayout
        if (coordinatorLayout is androidx.coordinatorlayout.widget.CoordinatorLayout) {
            val peekHeightPx =
                behaviorInitial?.peekHeight ?: (302 * resources.displayMetrics.density).toInt()
            val bannerLp = androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams(
                androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams.MATCH_PARENT,
                androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
                bottomMargin = peekHeightPx
            }
            coordinatorLayout.addView(composeInAppBanner, bannerLp)
        }

        composeInAppBanner?.setContent {
            InRideTheme {
                InAppPopupBanner(
                    state = inAppPopupState,
                    onBannerClick = {
                        inAppPopupState = inAppPopupState.copy(isStoryOpen = true)
                        removeInAppBanner()
                    }
                )
            }
        }

        animateInAppBanner(composeInAppBanner)
    }

    /**
     * Animates the banner sliding from bottom to top, exactly like WhereToBottomSheet.
     */
    private fun animateInAppBanner(view: View?) {
        if (view == null) return
        view.visibility = android.view.View.INVISIBLE
        view.viewTreeObserver.addOnGlobalLayoutListener(object :
            android.view.ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                view.viewTreeObserver.removeOnGlobalLayoutListener(this)
                view.translationY = 500f // Push down enough below the screen
                view.visibility = android.view.View.VISIBLE
                view.animate()
                    .translationY(0f)
                    .setDuration(600)
                    .setStartDelay(300)
                    .setInterpolator(android.view.animation.DecelerateInterpolator(1.5f))
                    .start()
            }
        })
    }



    /**
     * Remove the banner ComposeView from the view hierarchy entirely.
     */
    private fun removeInAppBanner() {
        composeInAppBanner?.let { banner ->
            (banner.parent as? ViewGroup)?.removeView(banner)
        }
        composeInAppBanner = null
    }


    /**
     * Dismiss the entire in-app popup (both banner and story), remove views,
     * and clear from preferences.
     */
    private fun dismissInAppPopup() {
        inAppPopupState = inAppPopupState.copy(isStoryOpen = false, isVisible = false)
        removeInAppBanner()
        Preferences.save(mContext, Preferences.KEY_INAPP_POPUP_DATA, "")
    }

    fun hideInAppBanner() {
        if (inAppPopupState.isVisible && !inAppPopupState.isStoryOpen) {
            removeInAppBanner()
        }
    }

    /**
     * Re-show the banner when the bottom sheet collapses back down,
     * only if popup data is still active (not yet dismissed by user).
     */
    fun showInAppBannerIfNeeded() {
        if (rideStateManager.isRideActive()) return
        if (inAppPopupState.isVisible && !inAppPopupState.isStoryOpen && composeInAppBanner == null) {
            showInAppBanner()
        }
    }

    private fun createWhereToCallbacks(): HomeInitialCallbacks {
        return HomeInitialCallbacks(
            onWhereToClick = {
                // Expand the Where To sheet — focus on destination (user tapped "Where To?")
                hideInAppBanner()
                searchHelper.resetState()
                resetPickupToCurrentLocation("WHERE_TO_CLICK_FRESH_SEARCH")
                openWhereToBotoomSheet(focusDestination = true)
            },
            onScheduleClick = {
                openScheduleDialog()
            },
            onBackClick = {
                // Reset Book Again flag so it doesn't re-trigger on next expand/resume
                intent.putExtra("isFromBookAgain", false)
                openFindDriverFrom = ""
                Preferences.save(mContext, Preferences.KEY_IS_BOOK_AGAIN_ACTIVE, "false")
                // User explicitly closed the sheet — next open must be a fresh search, not a restore
                isBackFromVehicleListing = false

                // Close the Where-To experience — clear search state and collapse
                searchHelper.resetState()
                resetPickupToCurrentLocation("BACK_CLICK_CLOSE_SHEET")

                // Returning to Home default state: remove all route visuals and reset map.
                clearHomeMapMarkers()

                whereToState = whereToState.copy(
                    destinationText = "",
                    isSearching = false,
                    isLoading = false,
                    isStartSearchActive = false,
                    isStartSearchInProgress = false,
                    isDestinationSearchActive = false,
                    isDestinationSearchInProgress = false,
                    sourceSearchResults = emptyList(),
                    destinationSearchResults = emptyList(),
                    sourceHasTyped = false,
                    destinationHasTyped = false,
                    showCurrentLocation = false,
                    isSourceFocused = false,
                    isDestinationFocused = false
                )
                // Ensure tab list renders correctly (isLoading=false) after search sheet closes.
                refreshWhereToTabs()
                binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE
                Utils.hideKeyboard(this@HomeActivity)

                // Clear schedule if active
                if (isScheduleON) {
                    isScheduleON = false
                    scheduleDateTime = ""
                    scheduleDateTimeFormate = ""
                    singleClickScheduleRIde = true
                    whereToState = whereToState.copy(scheduleText = "")
                    binding?.includeHomeInitial?.txtNewScheduleView?.visibility = View.VISIBLE
                    binding?.includeHomeInitial?.txtScheduleTimeView?.visibility = View.GONE
                }
                // Final state reset to Home/IDLE
                rideStateManager.setPanel(HomeRidePanel.IDLE)

                binding?.root?.postDelayed({
                    behaviorInitial?.state = BottomSheetBehavior.STATE_COLLAPSED
                    showCurrentLocationAndCenter()
                    // UI_FIX: Ensure Home UI is restored when Where-To is closed
                    showHomeUiAfterFindDriver()
                }, 200)
            },
            onSourceFocused = {
                val beforeSourceText = whereToState.sourceText
                val beforeDestinationText = whereToState.destinationText
                logger.v("FIELD_FOCUS_CHANGED: focusedField=SOURCE, beforeSourceText='$beforeSourceText', beforeDestinationText='$beforeDestinationText', slideOffset=${whereToState.slideOffset}")

                currentEditFocus = false  // Source focused

                // If pickup is currently the default "Current Location" label, clear the field
                // so the user can type immediately without manually deleting it first.
                // Otherwise keep the existing text and select-all so the user can replace it.
                val isUsingCurrentLocation = whereToState.isPickupUsingCurrentLocation
                val currentSourceText = if (isUsingCurrentLocation) "" else whereToState.sourceText
                if (isUsingCurrentLocation) {
                    logger.d("WhereToCompose: onSourceFocused — clearing Current Location label for typing")
                    skipNextSearchTrigger = true
                    binding?.includeHomeInitial?.editTextSearchInitial?.setText("")
                    android.os.Handler(android.os.Looper.getMainLooper())
                        .post { skipNextSearchTrigger = false }
                }

                val shouldShowSearch = currentSourceText.trim().length >= 3
                val hasCachedSourceResults = whereToState.sourceSearchResults.isNotEmpty()

                whereToState = whereToState.copy(
                    sourceText = currentSourceText,
                    // DO NOT clear destinationText here. Even if it's unresolved, keep what user typed.
                    isSearching = shouldShowSearch,
                    isLoading = shouldShowSearch,
                    requestDestinationFocus = false,
                    showCurrentLocation = true,
                    isSourceFocused = true,
                    isDestinationFocused = false,
                    // Select-all only when keeping existing custom text, not when we just cleared it
                    selectAllSource = !isUsingCurrentLocation,
                    sourceHasTyped = if (isUsingCurrentLocation) false else whereToState.sourceHasTyped,
                    isStartSearchActive = true,
                    isStartSearchInProgress = shouldShowSearch &&
                            (whereToState.sourceHasTyped || hasCachedSourceResults)
                )

                logger.v("FIELD_CLEAR_APPLIED: targetField=SOURCE, afterSourceText='${whereToState.sourceText}', afterDestinationText='${whereToState.destinationText}'")

                if (shouldShowSearch) {
                    if (hasCachedSourceResults) {
                        logger.v("WhereToCompose: Using cached source results for '$currentSourceText'")
                    } else {
                        logger.v("WhereToCompose: Re-triggering search for source: '$currentSourceText'")
                        filterSearchAutocompleteApi(currentSourceText, "source")
                    }
                }
            },
            onDestinationFocused = {
                // Only process focus when sheet is reasonably expanded — prevents
                // accidental state changes during slide gestures
                if (whereToState.slideOffset > 0.5f) {
                    val beforeSourceText = whereToState.sourceText
                    val beforeDestinationText = whereToState.destinationText
                    logger.v("FIELD_FOCUS_CHANGED: focusedField=DESTINATION, beforeSourceText='$beforeSourceText', beforeDestinationText='$beforeDestinationText'")

                    currentEditFocus = true  // Destination focused

                    // If the user left the source completely empty, default it to Current Location.
                    // DO NOT clear partially typed source text.
                    if (whereToState.sourceText.trim().isEmpty()) {
                        val currentLocLabel = getString(R.string.current_location)
                        whereToState = whereToState.copy(
                            showCurrentLocation = false,
                            sourceText = currentLocLabel,
                            isSourceFocused = false,
                            isDestinationFocused = true,
                            isSearching = false,
                            sourceSearchResults = emptyList(),
                            destinationSearchResults = emptyList(),
                            sourceHasTyped = false,
                            isPickupUsingCurrentLocation = true
                        )
                        binding?.includeHomeInitial?.editTextSearchInitial?.setText(currentLocLabel)
                        Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, currentLocLabel)
                        updatePickupManualSelection(false)

                        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                            currentLatitude =
                                Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                            currentLongitude =
                                Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
                        }
                        Preferences.save(
                            mContext,
                            Preferences.KEY_SOURCE_LAT,
                            currentLatitude.toString()
                        )
                        Preferences.save(
                            mContext,
                            Preferences.KEY_SOURCE_LONG,
                            currentLongitude.toString()
                        )
                        sourceLatitude = currentLatitude
                        sourceLongitude = currentLongitude

                        logger.v("FIELD_CLEAR_APPLIED: targetField=DESTINATION_DEFAULTED_SOURCE, afterSourceText='${whereToState.sourceText}', afterDestinationText='${whereToState.destinationText}'")
                    } else {
                        // If there's already a search query (3+ chars), ensure searching state is active
                        // and trigger a fresh search to show results immediately on focus.
                        val currentDestText = whereToState.destinationText
                        val shouldShowSearch = currentDestText.trim().length >= 3
                        val hasCachedDestinationResults =
                            whereToState.destinationSearchResults.isNotEmpty()

                        whereToState = whereToState.copy(
                            showCurrentLocation = false,
                            isSourceFocused = false,
                            isDestinationFocused = true,
                            isSearching = shouldShowSearch,
                            isLoading = shouldShowSearch,
                            isDestinationSearchActive = true,
                            isDestinationSearchInProgress = shouldShowSearch &&
                                    (whereToState.destinationHasTyped || hasCachedDestinationResults),
                            selectAllDestination = true
                        )

                        logger.v("FIELD_CLEAR_APPLIED: targetField=DESTINATION, afterSourceText='${whereToState.sourceText}', afterDestinationText='${whereToState.destinationText}'")

                        if (shouldShowSearch) {
                            if (hasCachedDestinationResults) {
                                logger.v("WhereToCompose: Using cached destination results for '$currentDestText'")
                            } else {
                                logger.v("WhereToCompose: Re-triggering search for destination: '$currentDestText'")
                                filterSearchAutocompleteApi(currentDestText, "destination")
                            }
                        }
                    }
                } // end slideOffset guard
            },
            onSourceTextChanged = { text ->
                logger.v("WhereToCompose: onSourceTextChanged: '$text' len=${text.length}")
                searchHelper.handleSourceTextChanged(text)
            },
            onDestinationTextChanged = { text ->
                logger.v("WhereToCompose: onDestinationTextChanged: '$text' len=${text.length}")
                searchHelper.handleDestinationTextChanged(text)
            },
            onSourceClearClick = {
                logger.d("WhereToCompose: onSourceClearClick - Resetting to Current Location as requested")
                skipNextSearchTrigger = true
                if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                    currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                    currentLongitude =
                        Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
                }
                sourceLatitude = currentLatitude
                sourceLongitude = currentLongitude
                val currentLocLabel = getString(R.string.current_location)
                val currentLocationAddress =
                    AddressUtil.getCurrentLocationDisplayAddress(mContext, currentLocLabel)
                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, sourceLatitude.toString())
                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, sourceLongitude.toString())
                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, currentLocationAddress)
                updatePickupManualSelection(false)
                whereToState = whereToState.copy(
                    sourceText = currentLocationAddress,
                    isSearching = false,
                    sourceSearchResults = emptyList(),
                    destinationSearchResults = emptyList(),
                    sourceHasTyped = false,
                    destinationHasTyped = false,
                    showCurrentLocation = false,
                    isSourceFocused = true,
                    isDestinationFocused = false,
                    isPickupUsingCurrentLocation = true
                )
                currentEditFocus = false
                binding?.includeHomeInitial?.editTextSearchInitial?.setText(currentLocationAddress)
                binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE

                // Force recomposition so tab list updates
                whereToVersion++
                android.os.Handler(android.os.Looper.getMainLooper())
                    .post { skipNextSearchTrigger = false }
            },
            onSourceFocusLost = {
                // Restore "Current Location" label if user tapped pickup, cleared it,
                // then moved focus away without typing anything.
                if (whereToState.sourceText.isBlank() && whereToState.isPickupUsingCurrentLocation) {
                    val currentLocLabel = getString(R.string.current_location)
                    logger.d("WhereToCompose: onSourceFocusLost — source is blank, restoring Current Location label")
                    skipNextSearchTrigger = true
                    whereToState = whereToState.copy(
                        sourceText = currentLocLabel,
                        showCurrentLocation = false,
                        isPickupUsingCurrentLocation = true,
                        sourceHasTyped = false,
                        isSearching = false,
                        sourceSearchResults = emptyList()
                    )
                    binding?.includeHomeInitial?.editTextSearchInitial?.setText(currentLocLabel)
                    android.os.Handler(android.os.Looper.getMainLooper())
                        .post { skipNextSearchTrigger = false }
                }
            },
            onDestinationClearClick = {
                whereToState = whereToState.copy(
                    destinationText = "",
                    isSearching = false,
                    sourceSearchResults = emptyList(),
                    destinationSearchResults = emptyList(),
                    sourceHasTyped = false,
                    destinationHasTyped = false,
                    isStartSearchActive = false,
                    isDestinationSearchActive = false,
                    isStartSearchInProgress = false,
                    isDestinationSearchInProgress = false
                )
                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText("")
                binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, "")
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY, "")
                Preferences.save(mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", "")
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, "0.0")
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, "0.0")
                destinationLatitude = 0.0
                destinationLongitude = 0.0
            },
            onSwapClick = {
                val tempSrcModel = selectedSourceLocation
                val tempDstModel = selectedDestinationLocation

                // 1. Capture current values in temp variables (Before Swap)
                val tempSrcName = tempSrcModel?.address?.takeIf { it.isNotBlank() } ?: whereToState.sourceText
                val tempDstName = tempDstModel?.address?.takeIf { it.isNotBlank() } ?: whereToState.destinationText

                val tempSrcLat = tempSrcModel?.lat?.toString() ?: Preferences.get(mContext, Preferences.KEY_SOURCE_LAT) ?: "0.0"
                val tempSrcLng = tempSrcModel?.lng?.toString() ?: Preferences.get(mContext, Preferences.KEY_SOURCE_LONG) ?: "0.0"
                val tempDstLat = tempDstModel?.lat?.toString() ?: Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
                val tempDstLng = tempDstModel?.lng?.toString() ?: Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG) ?: "0.0"

                logger.d("ADDRESS_SWAP_BEFORE: src='$tempSrcName' ($tempSrcLat,$tempSrcLng), dst='$tempDstName' ($tempDstLat,$tempDstLng)")

                // 2. Perform direct assignment (The Swap)
                val newSrcName = tempDstName
                val newSrcLat = tempDstLat
                val newSrcLng = tempDstLng

                val newDstName = tempSrcName
                val newDstLat = tempSrcLat
                val newDstLng = tempSrcLng

                // Labels for identifying "Current Location"
                val currentLocLabel = getString(R.string.current_location)
                val currentLocGeocoded =
                    AddressUtil.getCurrentLocationDisplayAddress(mContext, currentLocLabel)

                val isNewSrcCurrentLoc =
                    newSrcName == currentLocLabel || newSrcName == currentLocGeocoded
                val isNewDstCurrentLoc =
                    newDstName == currentLocLabel || newDstName == currentLocGeocoded

                // 3. Ensure complete Model Swap (with fallbacks for Current Location)
                val newSrcModel = if (tempDstModel == null && isNewSrcCurrentLoc) {
                    com.inride.client.domain.models.LocationModel(
                        address = if (newSrcName.isBlank()) currentLocLabel else newSrcName,
                        lat = newSrcLat.toDoubleOrNull() ?: 0.0,
                        lng = newSrcLng.toDoubleOrNull() ?: 0.0,
                        source = com.inride.client.domain.models.LocationSource.CURRENT
                    )
                } else {
                    tempDstModel
                }

                val newDstModel = if (tempSrcModel == null && isNewDstCurrentLoc) {
                    com.inride.client.domain.models.LocationModel(
                        address = if (newDstName.isBlank()) currentLocLabel else newDstName,
                        lat = newDstLat.toDoubleOrNull() ?: 0.0,
                        lng = newDstLng.toDoubleOrNull() ?: 0.0,
                        source = com.inride.client.domain.models.LocationSource.CURRENT
                    )
                } else {
                    tempSrcModel
                }

                val isCustomAfterSwap = !isNewSrcCurrentLoc && newSrcName.isNotEmpty()

                // REQUIREMENT: Focus follows the highlighted field.
                val highlightSource = !isNewSrcCurrentLoc && newSrcName.isNotEmpty()
                val highlightDest = !isNewDstCurrentLoc && newDstName.isNotEmpty()

                // If both are custom, prioritize destination highlight as it's the usual target for edits.
                val finalSelectSource = highlightSource && !highlightDest
                val finalSelectDest = highlightDest

                // 5. Update Activity member variables (Real-time tracking)
                sourceLatitude = newSrcLat.toDoubleOrNull() ?: 0.0
                sourceLongitude = newSrcLng.toDoubleOrNull() ?: 0.0
                destinationLatitude = newDstLat.toDoubleOrNull() ?: 0.0
                destinationLongitude = newDstLng.toDoubleOrNull() ?: 0.0

                // GUARD: Prevent programmatic text change from triggering search or clearing models
                skipNextSearchTrigger = true

                // 4. Update Compose State & Activity Models
                whereToState = whereToState.copy(
                    sourceText = newSrcName,
                    destinationText = newDstName,
                    isSearching = false,
                    sourceSearchResults = emptyList(),
                    destinationSearchResults = emptyList(),
                    sourceHasTyped = false,
                    destinationHasTyped = false,
                    requestSourceFocus = finalSelectSource,
                    requestDestinationFocus = finalSelectDest,
                    isSourceFocused = finalSelectSource,
                    isDestinationFocused = finalSelectDest,
                    isStartSearchActive = false,
                    isDestinationSearchActive = false,
                    isPickupUsingCurrentLocation = !isCustomAfterSwap,
                    selectAllSource = finalSelectSource,
                    selectAllDestination = finalSelectDest,
                    isProgrammaticSwapUpdate = true
                )
                selectedSourceLocation = newSrcModel
                selectedDestinationLocation = newDstModel

                // 6. Update XML EditTexts (Legacy sync)
                binding?.includeHomeInitial?.editTextSearchInitial?.setText(newSrcName)
                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(newDstName)

                // 7. Persist to Preferences
                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, newSrcLat)
                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, newSrcLng)
                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, newSrcName)
                updatePickupManualSelection(isCustomAfterSwap)

                Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, newDstLat)
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, newDstLng)
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, newDstName)
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY, newDstName)
                Preferences.save(mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", newDstName)

                val isNewDstSearchResult = newDstModel != null && (
                    newDstModel.source == com.inride.client.domain.models.LocationSource.SEARCH ||
                    newDstModel.source == com.inride.client.domain.models.LocationSource.HISTORY ||
                    newDstModel.source == com.inride.client.domain.models.LocationSource.FAVORITE ||
                    newDstModel.source == com.inride.client.domain.models.LocationSource.SAVED
                )
                if (isNewDstSearchResult) {
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_SOURCE, "SEARCH_RESULT")
                    Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME, newDstName)
                    Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS, newDstName)
                    Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LAT, newDstLat)
                    Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LNG, newDstLng)
                    
                    android.util.Log.d(
                        "DESTINATION_SELECTION_FLOW",
                        "source=SEARCH_RESULT\n" +
                        "place_name=$newDstName\n" +
                        "selected_destination_address=$newDstName\n" +
                        "lat=$newDstLat\n" +
                        "lng=$newDstLng\n" +
                        "reverse_geocode_allowed=false"
                    )
                } else {
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_SOURCE, "SET_ON_MAP")
                    Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME, newDstName)
                    Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS, newDstName)
                    Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LAT, newDstLat)
                    Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LNG, newDstLng)

                    android.util.Log.d(
                        "DESTINATION_SELECTION_FLOW",
                        "source=SET_ON_MAP\n" +
                        "place_name=$newDstName\n" +
                        "selected_destination_address=$newDstName\n" +
                        "lat=$newDstLat\n" +
                        "lng=$newDstLng\n" +
                        "reverse_geocode_allowed=true"
                    )
                }

                // Sync legacy focus flag
                currentEditFocus = finalSelectDest

                logger.d("ADDRESS_SWAP_AFTER: isEditRouteFlow=$isEditRouteFlow, cameFromFindDriver=$cameFromFindDriver, source='${newSrcName}', destination='${newDstName}', activeField='${if (currentEditFocus) "DESTINATION" else "SOURCE"}'")

                // 8. Trigger UI/Map side effects
                resetDriverLookupState("WHERE_TO_SWAP_CLICKED")
                swapClicked = true

                // Reset guards after UI has a chance to stabilize
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    whereToState = whereToState.copy(isProgrammaticSwapUpdate = false)
                    skipNextSearchTrigger = false
                }, 100L)
            },

            onKeyboardDone = onKeyboardDone@{
                // Keyboard tick/done button pressed
                val isEdit = isEditRouteFlow
                val srcModel = selectedSourceLocation
                val dstModel = selectedDestinationLocation

                logger.d(
                    "KEYBOARD_DONE_CALLBACK: isEditRouteFlow=$isEdit, cameFromFindDriver=$cameFromFindDriver, " +
                            "sourceText='${whereToState.sourceText}', sourceModel='${srcModel?.address}', sourceLatLng=(${srcModel?.lat},${srcModel?.lng}), " +
                            "destinationText='${whereToState.destinationText}', destinationModel='${dstModel?.address}', destinationLatLng=(${dstModel?.lat},${dstModel?.lng})"
                )

                Utils.hideKeyboard(this@HomeActivity)

                // Use latest in-memory models first, then fall back to session variables, then Preferences.
                val srcLat = srcModel?.lat ?: if (sourceLatitude != 0.0) sourceLatitude
                else Preferences.get(mContext, Preferences.KEY_SOURCE_LAT)?.toDoubleOrNull() ?: 0.0
                val srcLng = srcModel?.lng ?: if (sourceLongitude != 0.0) sourceLongitude
                else Preferences.get(mContext, Preferences.KEY_SOURCE_LONG)?.toDoubleOrNull() ?: 0.0

                val dstLat = dstModel?.lat ?: if (destinationLatitude != 0.0) destinationLatitude
                else Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT)?.toDoubleOrNull()
                    ?: 0.0
                val dstLng = dstModel?.lng ?: if (destinationLongitude != 0.0) destinationLongitude
                else Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG)?.toDoubleOrNull()
                    ?: 0.0

                val canNavigate = srcLat != 0.0 && dstLat != 0.0
                logger.d("KEYBOARD_DONE_EVALUATION: canNavigateToFindDriver=$canNavigate (src=$srcLat, dst=$dstLat)")

                if (canNavigate) {
                    logger.d("KEYBOARD_DONE_PROCEEDING: Navigating to Find Driver screen")
                    swapClicked = false

                    sourceLatitude = srcLat
                    sourceLongitude = srcLng
                    destinationLatitude = dstLat
                    destinationLongitude = dstLng

                    if (binding?.includeFindDriver?.relativeFindDriver?.visibility == View.VISIBLE) {
                        logger.d("KEYBOARD_DONE_NAVIGATE: Find Driver already visible, refreshing fare")
                        callApiGetRegionFare()
                    } else {
                        val trigger =
                            if (isEdit || cameFromFindDriver) "EDIT_DONE" else "KEYBOARD_DONE"
                        logger.d("KEYBOARD_DONE_NAVIGATE: Opening Find Driver screen (trigger=$trigger)")
                        openFindADriverScreen(trigger)
                    }

                    isEditRouteFlow = false
                    cameFromFindDriver = false
                } else {
                    // AUTO-PICK LOGIC: If we have text but no coordinates, try to pick the first search result automatically.
                    if (dstLat == 0.0 && whereToState.destinationText.isNotEmpty() && whereToState.destinationSearchResults.isNotEmpty()) {
                        logger.d("KEYBOARD_DONE_AUTOPICK: Auto-picking first destination result for '${whereToState.destinationText}'")
                        val firstResult = whereToState.destinationSearchResults.first()
                        handleSearchResultClick(firstResult)
                        return@onKeyboardDone
                    }

                    if (srcLat == 0.0 && whereToState.sourceText.isNotEmpty() && whereToState.sourceSearchResults.isNotEmpty()) {
                        logger.d("KEYBOARD_DONE_AUTOPICK: Auto-picking first source result for '${whereToState.sourceText}'")
                        val firstResult = whereToState.sourceSearchResults.first()
                        handleSearchResultClick(firstResult)
                        return@onKeyboardDone
                    }

                    logger.d("KEYBOARD_DONE_BLOCKED: Incomplete address mapping (and no results to autopick), requesting focus")
                    swapClicked = false

                    if (srcLat == 0.0) {
                        whereToState = whereToState.copy(
                            requestSourceFocus = true,
                            requestDestinationFocus = false,
                            selectAllSource = true
                        )
                    } else if (dstLat == 0.0) {
                        whereToState = whereToState.copy(
                            requestDestinationFocus = true,
                            requestSourceFocus = false,
                            selectAllDestination = true
                        )
                    }
                }
            },
            onTabSelected = { index ->
                whereToState = whereToState.copy(selectedTabIndex = index)
            },
            onItemClick = { item, tabName, index ->
                handleWhereToItemClick(item, tabName, index)
            },
            onItemFavoriteClick = { item ->
                handleWhereToFavoriteClick(item)
            },
            onSetOnMapClick = {
                if (currentEditFocus) {
                    setOnMapDestinationClick()
                } else {
                    setOnMapSourceClick()
                }
            },
            onCurrentLocationClick = {
                handleCurrentLocationClick()
            },
            onSearchResultClick = { searchResult ->
                handleSearchResultClick(searchResult)
            },
            onSearchResultSaveClick = { searchResult ->
                searchHelper.handleSearchResultSaveClick(searchResult)
            },
            onDestinationFocusConsumed = {
                whereToState = whereToState.copy(requestDestinationFocus = false)
                logger.v("WhereToCompose: onDestinationFocusConsumed - setting currentEditFocus=true")
                currentEditFocus = true
            },
            onSourceFocusConsumed = {
                whereToState = whereToState.copy(requestSourceFocus = false)
                logger.v("WhereToCompose: onSourceFocusConsumed - setting currentEditFocus=false")
                currentEditFocus = false
            },

            onSelectAllDestinationConsumed = {
                whereToState = whereToState.copy(selectAllDestination = false)
            },
            onSelectAllSourceConsumed = {
                whereToState = whereToState.copy(selectAllSource = false)
            }
        )
    }

    private var lastWhereToItemClickTime = 0L

    private fun handleWhereToItemClick(
        item: com.inride.client.domain.models.hometab.List,
        tabName: String,
        index: Int
    ) {
        val itemName = item.addressName ?: ""
        if (index == 0 && (AddressUtil.isPlaceHolderLabel(
                itemName,
                mContext
            ) || item.latitude == 0.0)
        ) {
            handleCurrentLocationClick()
            return
        }

        val now = System.currentTimeMillis()
        if (now - lastWhereToItemClickTime < 800) return
        lastWhereToItemClickTime = now

        skipNextSearchTrigger = true
        Utils.hideKeyboard(this@HomeActivity)

        val latitude = item.latitude ?: 0.0
        val longitude = item.longitude ?: 0.0
        
        val uiDisplayName = if (!item.addressName.isNullOrBlank()) item.addressName!! else (item.addressDes ?: "")
        val apiAddress = if (!item.addressDes.isNullOrBlank()) item.addressDes!! else (item.addressName ?: "")

        logger.d("RECENT_LOCATION_SELECTED_BEFORE: clickedUi='$uiDisplayName', clickedApi='$apiAddress', activeField='${if (currentEditFocus) "DESTINATION" else "SOURCE"}', source='${whereToState.sourceText}', destination='${whereToState.destinationText}'")

        if (currentEditFocus) {
            // Destination update
            val location = com.inride.client.domain.models.LocationModel(
                address = uiDisplayName,
                lat = latitude,
                lng = longitude,
                source = if (tabName == "Saved") com.inride.client.domain.models.LocationSource.SAVED else com.inride.client.domain.models.LocationSource.HISTORY
            )

            // PROTECT SOURCE: If we are updating destination, DO NOT touch selectedSourceLocation
            val previousSource = selectedSourceLocation

            selectedDestinationLocation = location
            destinationLatitude = latitude
            destinationLongitude = longitude

            Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, latitude.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, longitude.toString())
            
            // Sync destination saves to both NAME and NAME_DISPLAY. We will override NAME_DISPLAY immediately after.
            AddressUtil.syncDestinationAddress(mContext, apiAddress)
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY, uiDisplayName)
            Preferences.save(mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", apiAddress)

            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "home_recent_selected - destination_name: $uiDisplayName, lat: $latitude, lng: $longitude"
            )

            val fullAddress = if (tabName == "Saved") {
                apiAddress
            } else if (!item.addressDes.isNullOrBlank()) {
                "${item.addressName}, ${item.addressDes}"
            } else {
                apiAddress
            }
            Preferences.save(mContext, Preferences.KEY_DESTINATION_SOURCE, "SEARCH_RESULT")
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME, uiDisplayName)
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS, fullAddress)
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LAT, latitude.toString())
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LNG, longitude.toString())

            android.util.Log.d(
                "DESTINATION_SELECTION_FLOW",
                "source=SEARCH_RESULT\n" +
                "place_name=$uiDisplayName\n" +
                "selected_destination_address=$fullAddress\n" +
                "lat=$latitude\n" +
                "lng=$longitude\n" +
                "reverse_geocode_allowed=false"
            )

            whereToState = whereToState.copy(
                destinationText = uiDisplayName,
                isStartSearchActive = false,
                isDestinationSearchActive = false,
                sourceSearchResults = emptyList(),
                destinationSearchResults = emptyList()
            )
            binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(uiDisplayName)

            // Verify if source was corrupted
            if (previousSource != null && selectedSourceLocation != previousSource) {
                val stack = Thread.currentThread().stackTrace.take(10).joinToString("\n")
                logger.e("SOURCE_RESET_BUG: Pickup was reset from '${previousSource.address}' to '${selectedSourceLocation?.address}' during destination update!\nStack: $stack")
                // Force restoration
                selectedSourceLocation = previousSource
            }

            logger.d("RECENT_LOCATION_SELECTED_AFTER: source='${whereToState.sourceText}', destination='${whereToState.destinationText}'")

            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                openFindADriverScreen("COMPOSE_WHERE_TO")
                skipNextSearchTrigger = false
            }, 300)

        } else {
            // Source focus
            val location = com.inride.client.domain.models.LocationModel(
                address = uiDisplayName,
                lat = latitude,
                lng = longitude,
                source = if (tabName == "Saved") com.inride.client.domain.models.LocationSource.SAVED else com.inride.client.domain.models.LocationSource.HISTORY
            )
            selectedSourceLocation = location
            sourceLatitude = latitude
            sourceLongitude = longitude

            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latitude.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, longitude.toString())
            
            val fullAddress = if (tabName == "Saved") {
                apiAddress
            } else if (!item.addressDes.isNullOrBlank()) {
                "${item.addressName}, ${item.addressDes}"
            } else {
                apiAddress
            }
            Preferences.save(mContext, Preferences.KEY_SOURCE_SOURCE, "SEARCH_RESULT")
            Preferences.save(mContext, Preferences.KEY_SELECTED_SOURCE_DISPLAY_NAME, uiDisplayName)
            Preferences.save(mContext, Preferences.KEY_SELECTED_SOURCE_FULL_ADDRESS, fullAddress)

            // For source, we only have KEY_SOURCE_NAME. Let's save the uiDisplayName so the UI looks nice.
            // The API will receive uiDisplayName if we do this. But wait, if we want the backend to get the real address,
            // we probably need a KEY_SOURCE_NAME_DISPLAY too, or we accept that pickup address shows as "H" in API.
            // Since the bug specifically mentions drop destination, we will use apiAddress for the source API for now, 
            // but wait, if we use apiAddress, the text field will show the full address instead of "H".
            // Let's use uiDisplayName for UI, and we'll save apiAddress to KEY_SOURCE_NAME.
            AddressUtil.syncPickupAddress(mContext, apiAddress)
            updatePickupManualSelection(true)

            whereToState = whereToState.copy(
                sourceText = uiDisplayName,
                isStartSearchActive = false,
                isDestinationSearchActive = false,
                sourceSearchResults = emptyList(),
                destinationSearchResults = emptyList()
            )
            binding?.includeHomeInitial?.editTextSearchInitial?.setText(uiDisplayName)


            // After picking source, move focus to destination
            currentEditFocus = true
            whereToState = whereToState.copy(requestDestinationFocus = true)
            binding?.includeHomeInitial?.editTextSearchDestInitial?.requestFocus()
            skipNextSearchTrigger = false
        }
        // Reset flag after all synchronous callbacks have run
        android.os.Handler(android.os.Looper.getMainLooper()).post { skipNextSearchTrigger = false }
    }


    private fun handleWhereToFavoriteClick(item: List) {
        if (item.isFavorite) {
            // Already saved — show delete confirmation dialog
            showDeleteSavedPlaceDialog(item)
        } else {
            val address = item.addressName ?: ""
            val description = item.addressDes ?: ""
            val fullAddress = if (description.isNotEmpty()) {
                "$address, $description"
            } else {
                address
            }

            val lat = item.latitude ?: 0.0
            val lng = item.longitude ?: 0.0

            Log.d("fullAddress== ","$fullAddress")
            if (lat != 0.0 && lng != 0.0) {
                searchHelper.openAddPlaceActivityNew(lat, lng, fullAddress)
            } else {
                Toast.makeText(
                    mContext,
                    getString(R.string.coordinates_missing),
                    Toast.LENGTH_SHORT
                ).show()
            }

        }
    }


    private fun showDeleteSavedPlaceDialog(item: List) {
        val dialog = android.app.Dialog(this).apply {
            requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
            setCancelable(false)
            window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        }
        val composeView = androidx.compose.ui.platform.ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@HomeActivity)
            setViewTreeSavedStateRegistryOwner(this@HomeActivity)
            setViewCompositionStrategy(androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                com.inride.client.presentation.composables.DeleteAddressDialogContent(
                    onNoClick = { dialog.dismiss() },
                    onYesClick = {
                        dialog.dismiss()
                        callDeleteSavedAddress(item)
                    }
                )
            }
        }
        dialog.setContentView(composeView)
        dialog.show()
    }

    private fun showLocationUpdateSuccessDialog(message: String) {
        val dialog = android.app.Dialog(this).apply {
            requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
            setCancelable(false)
            window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        }
        val composeView = androidx.compose.ui.platform.ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@HomeActivity)
            setViewTreeSavedStateRegistryOwner(this@HomeActivity)
            setViewCompositionStrategy(androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                com.inride.client.presentation.composables.LocationUpdateSuccessDialog(
                    message = message,
                    onOkClick = { dialog.dismiss() }
                )
            }
        }
        dialog.setContentView(composeView)
        dialog.show()
    }

    var fareUpdateDialog: android.app.Dialog? = null

    fun dismissFareUpdatePremiumDialog() {
        if (fareUpdateDialog?.isShowing == true) {
            fareUpdateDialog?.dismiss()
        }
    }
    
    fun clearPendingFareUpdate() {
        dismissFareUpdatePremiumDialog()
        Preferences.save(this, "PENDING_FARE_UPDATE_AMOUNT", "")
        Preferences.save(this, "PENDING_FARE_UPDATE_CURRENCY", "")
    }

    fun showFareUpdatePremiumDialog(currency: String, newFare: String) {
        val currentPanel = rideStateManager.currentPanel
        if (currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.IDLE || 
            currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.FIND_DRIVER) {
            
            android.util.Log.d("UPDATED_FARE_PUSH", "popup_show_blocked_home_panel")
            android.util.Log.d("UPDATED_FARE_PUSH", "waiting_for_active_ride_panel")
            
            // Re-queue it (just in case API call fails or doesn't have it)
            Preferences.save(this, "PENDING_FARE_UPDATE_AMOUNT", newFare)
            Preferences.save(this, "PENDING_FARE_UPDATE_CURRENCY", currency)
            return
        }
        
        android.util.Log.d("UPDATED_FARE_PUSH", "popup_show_allowed_panel")
        android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_panel_applied")
        android.util.Log.d("UPDATED_FARE_PUSH", "pending_popup_shown_after_active_ride")
        android.util.Log.d("UPDATED_FARE_PUSH", "pending_popup_cleared")
        Preferences.save(this, "PENDING_FARE_UPDATE_AMOUNT", "")
        Preferences.save(this, "PENDING_FARE_UPDATE_CURRENCY", "")

        android.util.Log.d("FARE_UPDATE_JOURNEY", "[5] showFareUpdatePremiumDialog called. currency=$currency, newFare=$newFare")
        if (fareUpdateDialog?.isShowing == true) {
            android.util.Log.d("FARE_UPDATE_JOURNEY", "[5.1] Dialog already showing, returning")
            return
        }
        
        android.util.Log.d("UPDATED_FARE_PUSH", "notification_cancelled_popup_shown")
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
        notificationManager?.cancel(com.inride.client.core.fcm.GCMIntentService.NOTIFICATION_ID)
        
        fareUpdateDialog?.dismiss()
        val dialog = android.app.Dialog(this).apply {
            requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
            setCancelable(false)
            window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        }
        fareUpdateDialog = dialog
        val composeView = androidx.compose.ui.platform.ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@HomeActivity)
            setViewTreeSavedStateRegistryOwner(this@HomeActivity)
            setViewCompositionStrategy(androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                com.inride.client.presentation.composables.FareUpdatePremiumDialog(
                    currency = currency,
                    newFare = newFare,
                    onDeclineClick = {
                        arrivingViewModel.declineFareUpdate(newFare)
                        dialog.dismiss()
                    },
                    onAcceptClick = {
                        arrivingViewModel.acceptFareUpdate(newFare)
                        dialog.dismiss()
                    }
                )
            }
        }
        dialog.setContentView(composeView)
        dialog.show()
    }

    private fun callDeleteSavedAddress(item: List) {
        try {
            val apiInterface = com.inride.client.core.network.retrofit.ApiClient.client
                .create(ApiInterface::class.java)

            val currentLat = Preferences.get(mContext, Preferences.KEY_LATITUDE)
            val currentLng = Preferences.get(mContext, Preferences.KEY_LONGITUDE)
            val localeLang = com.inride.client.core.util.LocaleHelper.getLanguage(
                com.inride.client.core.util.MyApplication.getInstance()
            )

            val request = com.inride.client.data.remote.request.RequestDeleteAddress().apply {
                access_token = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
                address_id = item.addressID.toString()
                operator_token = getString(R.string.operator_token)
                client_id = "EEBUOvQq7RRJBxJm"
                locale = localeLang
                app_version =
                    com.inride.client.core.util.MyApplication.getInstance().appVersion().toString()
                login_type = "0"
                device_type = "0"
                latitude = currentLat
                longitude = currentLng
            }

            apiInterface.deleteAddress(request)
                .enqueue(object : retrofit2.Callback<com.google.gson.JsonObject?> {
                    override fun onResponse(
                        call: retrofit2.Call<com.google.gson.JsonObject?>,
                        response: retrofit2.Response<com.google.gson.JsonObject?>
                    ) {
                        try {
                            if (response.code() == 200) {
                                item.isFavorite = false
                                com.inride.client.core.util.Utils.deleteSavedAddres(
                                    mContext, item.addressID, "Saved"
                                )
                                refreshWhereToTabs()
                                android.widget.Toast.makeText(
                                    mContext,
                                    getString(R.string.delete_address),
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(
                        call: retrofit2.Call<com.google.gson.JsonObject?>,
                        t: Throwable
                    ) {
                        logger.e("Throwable occurred", t)
                    }
                })
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
    }

    private fun handleCurrentLocationClick() {
        logger.d("CurrentLocationClick: Requested fresh location")

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                123
            )
            return
        }

        // Show a brief toast or loading state if needed, but for now just fetch
        fusedLocationClient?.lastLocation?.addOnSuccessListener { location ->
            if (location != null && location.latitude != 0.0 && location.longitude != 0.0) {
                currentLatitude = location.latitude
                currentLongitude = location.longitude

                // Save to preferences immediately for consistency
                Preferences.save(mContext, Preferences.KEY_LATITUDE, currentLatitude.toString())
                Preferences.save(mContext, Preferences.KEY_LONGITUDE, currentLongitude.toString())

                processCurrentLocationWithCoords(currentLatitude, currentLongitude)
            } else {
                // Fallback to existing logic if lastLocation is null
                processCurrentLocationWithCoords(
                    Preferences.get(mContext, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0,
                    Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0
                )
            }
        }
    }

    private fun processCurrentLocationWithCoords(lat: Double, lng: Double) {
        if (lat == 0.0 || lng == 0.0) {
            Toast.makeText(
                mContext,
                getString(R.string.unable_to_fetch_location),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        skipNextSearchTrigger = true
        currentLatitude = lat
        currentLongitude = lng

        // Resolve actual geocoded address
        val displayText = AddressUtil.getCurrentLocationDisplayAddress(
            mContext,
            getString(R.string.current_location)
        )
        val actualAddress =
            if (displayText == getString(R.string.current_location)) "" else displayText

        if (currentEditFocus) {
            // Destination focus — set current location as destination
            selectedDestinationLocation = com.inride.client.domain.models.LocationModel(
                address = displayText,
                lat = lat,
                lng = lng,
                source = com.inride.client.domain.models.LocationSource.CURRENT
            )
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, lat.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, lng.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, actualAddress)
            Preferences.save(mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", displayText)
            whereToState = whereToState.copy(destinationText = displayText)
            binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(displayText)

            // Validate source address before proceeding
            val srcLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT) ?: "0.0"
            val srcName = whereToState.sourceText
            if (srcLat == "0.0" || srcLat.isEmpty() || srcName.isEmpty()) {
                // Source not set — ask user to enter start address
                currentEditFocus = false
                whereToState = whereToState.copy(requestDestinationFocus = false)
                binding?.includeHomeInitial?.editTextSearchInitial?.requestFocus()
                Toast.makeText(
                    mContext,
                    getString(R.string.please_enter_start_location),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // If everything is set, we can either trigger search results or vehicle lookup
                // Requirements: On selecting current location, refresh fare lookup if both points are set.
                openFindADriverScreen("COMPOSE_CURRENT_LOCATION")
            }
        } else {
            // Source focus — set current location as source
            selectedSourceLocation = com.inride.client.domain.models.LocationModel(
                address = displayText,
                lat = lat,
                lng = lng,
                source = com.inride.client.domain.models.LocationSource.CURRENT
            )
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, lat.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, lng.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, actualAddress)
            updatePickupManualSelection(false)

            sourceLatitude = lat
            sourceLongitude = lng
            resetDriverLookupState("BOOK_AGAIN_LOCATION_SET")

            whereToState = whereToState.copy(
                sourceText = displayText,
                isPickupUsingCurrentLocation = true
            )
            binding?.includeHomeInitial?.editTextSearchInitial?.setText(displayText)

            // Move focus to destination
            currentEditFocus = true
            whereToState = whereToState.copy(requestDestinationFocus = true)
            binding?.includeHomeInitial?.editTextSearchDestInitial?.requestFocus()
        }
        // Reset flag after all synchronous callbacks have run
        android.os.Handler(android.os.Looper.getMainLooper()).post { skipNextSearchTrigger = false }
    }

    private fun handleSearchResultClick(result: SearchResultItem) {
        // Log current addresses before processing the search result click
        logger.d("SearchResultClick: Current Source='${whereToState.sourceText}', Destination='${whereToState.destinationText}'")

        // Skip search trigger on programmatic text changes caused by setting the selected address
        skipNextSearchTrigger = true

        // Clear search state
        whereToState = whereToState.copy(
            isSearching = false,
            sourceSearchResults = emptyList(),
            destinationSearchResults = emptyList(),
            sourceHasTyped = false,
            destinationHasTyped = false,
            isStartSearchActive = false,
            isDestinationSearchActive = false,
            isStartSearchInProgress = false,
            isDestinationSearchInProgress = false
        )
        binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE

        if (result.placeId.isNotEmpty()) {
            val addressForApi =
                if (result.primaryText.isNotBlank()) result.primaryText else result.primaryText
            val displayText = result.primaryText
            val isSourceSelection = when {
                // Strongest signal: explicit sourceType attached to clicked result item.
                result.sourceType.equals("source", ignoreCase = true) -> true
                result.sourceType.equals("destination", ignoreCase = true) -> false
                // Next signal: which input is currently focused in UI
                whereToState.isSourceFocused -> true
                whereToState.isDestinationFocused -> false
                // Final fallback: legacy currentEditFocus
                else -> !currentEditFocus
            }
            Log.d(
                "WhereToSelection",
                "placeId=${result.placeId}, sourceType=${result.sourceType}, " +
                        "isSourceFocused=${whereToState.isSourceFocused}, isDestinationFocused=${whereToState.isDestinationFocused}, " +
                        "currentEditFocus=$currentEditFocus, isSourceSelection=$isSourceSelection"
            )
            logger.d(
                "SearchResultClick(placeId): sourceType='${result.sourceType}', " +
                        "isSourceFocused=${whereToState.isSourceFocused}, " +
                        "isDestinationFocused=${whereToState.isDestinationFocused}, " +
                        "currentEditFocus=$currentEditFocus -> isSourceSelection=$isSourceSelection"
            )

            val location = com.inride.client.domain.models.LocationModel(
                address = displayText,
                placeId = result.placeId,
                source = com.inride.client.domain.models.LocationSource.SEARCH
            )

            if (isSourceSelection) {
                selectedSourceLocation = location
                // Sync across all pickup keys (CURRENT_LOCATION, SHORT, etc.) to prevent stale API values
                val fullAddress = if (result.secondaryText.isNotBlank()) "${result.primaryText}, ${result.secondaryText}" else result.primaryText
                Preferences.save(mContext, Preferences.KEY_SOURCE_SOURCE, "SEARCH_RESULT")
                Preferences.save(mContext, Preferences.KEY_SELECTED_SOURCE_DISPLAY_NAME, result.primaryText)
                Preferences.save(mContext, Preferences.KEY_SELECTED_SOURCE_FULL_ADDRESS, fullAddress)
                AddressUtil.syncPickupAddress(mContext, addressForApi)
                updatePickupManualSelection(true)
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, displayText.length)
                whereToState = whereToState.copy(
                    sourceText = displayText,
                    isPickupUsingCurrentLocation = false
                )
                binding?.includeHomeInitial?.editTextSearchInitial?.setText(displayText)
            } else {
                selectedDestinationLocation = location
                // Sync across all destination keys (DISPLAY, SHORT, etc.) to prevent stale API values
                AddressUtil.syncDestinationAddress(mContext, addressForApi)
                Preferences.save(mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", displayText)
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, displayText.length)
                whereToState = whereToState.copy(destinationText = displayText)
                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(displayText)
                Utils.hideKeyboard(this@HomeActivity)

                val fullAddress = if (result.secondaryText.isNotBlank()) "${result.primaryText}, ${result.secondaryText}" else result.primaryText
                Preferences.save(mContext, Preferences.KEY_DESTINATION_SOURCE, "SEARCH_RESULT")
                Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME, result.primaryText)
                Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS, fullAddress)
            }
            apiHelper.callGooglePlaceDetailForCompose(
                result.placeId,
                if (isSourceSelection) "source" else "destination"
            )
        } else {
            // SelfServer/OpenPremises result — lat/lng already available
            val addressName = result.primaryText
            val isSourceSelection = when {
                // Strongest signal: explicit sourceType attached to clicked result item.
                result.sourceType.equals("source", ignoreCase = true) -> true
                result.sourceType.equals("destination", ignoreCase = true) -> false
                // Next signal: which input is currently focused in UI
                whereToState.isSourceFocused -> true
                whereToState.isDestinationFocused -> false
                // Final fallback: legacy currentEditFocus
                else -> !currentEditFocus
            }
            Log.d(
                "WhereToSelection",
                "placeId=SELF, sourceType=${result.sourceType}, " +
                        "isSourceFocused=${whereToState.isSourceFocused}, isDestinationFocused=${whereToState.isDestinationFocused}, " +
                        "currentEditFocus=$currentEditFocus, isSourceSelection=$isSourceSelection"
            )
            logger.d(
                "SearchResultClick(noPlaceId): sourceType='${result.sourceType}', " +
                        "isSourceFocused=${whereToState.isSourceFocused}, " +
                        "isDestinationFocused=${whereToState.isDestinationFocused}, " +
                        "currentEditFocus=$currentEditFocus -> isSourceSelection=$isSourceSelection"
            )
            val location = com.inride.client.domain.models.LocationModel(
                address = addressName,
                lat = result.lat,
                lng = result.lng,
                source = com.inride.client.domain.models.LocationSource.SEARCH
            )

            if (isSourceSelection) {
                selectedSourceLocation = location
                val fullAddress = if (result.secondaryText.isNotBlank()) "${result.primaryText}, ${result.secondaryText}" else result.primaryText
                Preferences.save(mContext, Preferences.KEY_SOURCE_SOURCE, "SEARCH_RESULT")
                Preferences.save(mContext, Preferences.KEY_SELECTED_SOURCE_DISPLAY_NAME, result.primaryText)
                Preferences.save(mContext, Preferences.KEY_SELECTED_SOURCE_FULL_ADDRESS, fullAddress)
                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, addressName)
                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, result.lat.toString())
                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, result.lng.toString())
                updatePickupManualSelection(true)
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, addressName.length)
                whereToState = whereToState.copy(
                    sourceText = addressName,
                    isPickupUsingCurrentLocation = false
                )
                binding?.includeHomeInitial?.editTextSearchInitial?.setText(addressName)
                if (!tryProceedAfterSourceSelection("COMPOSE_SEARCH_RESULT_SOURCE")) {
                    // Destination not ready yet — move focus there
                    currentEditFocus = true
                    whereToState = whereToState.copy(requestDestinationFocus = true)
                    binding?.includeHomeInitial?.editTextSearchDestInitial?.requestFocus()
                }
            } else {
                selectedDestinationLocation = location
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, addressName)
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY, addressName)
                Preferences.save(mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", addressName)
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, result.lat.toString())
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, result.lng.toString())
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, addressName.length)
                whereToState = whereToState.copy(destinationText = addressName)
                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(addressName)
                Utils.hideKeyboard(this@HomeActivity)

                val fullAddress = if (result.secondaryText.isNotBlank()) "${result.primaryText}, ${result.secondaryText}" else result.primaryText
                Preferences.save(mContext, Preferences.KEY_DESTINATION_SOURCE, "SEARCH_RESULT")
                Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME, result.primaryText)
                Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS, fullAddress)
                Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LAT, result.lat.toString())
                Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LNG, result.lng.toString())

                android.util.Log.d(
                    "DESTINATION_SELECTION_FLOW",
                    "source=SEARCH_RESULT\n" +
                    "place_name=${result.primaryText}\n" +
                    "selected_destination_address=$fullAddress\n" +
                    "lat=${result.lat}\n" +
                    "lng=${result.lng}\n" +
                    "reverse_geocode_allowed=false"
                )

                // Validate source before proceeding to next screen
                val srcLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT) ?: "0.0"
                val srcName = whereToState.sourceText
                if ((srcLat == "0.0" || srcLat.isEmpty()) && srcName.isEmpty()) {
                    // Source not set — ask user for start address
                    currentEditFocus = false
                    binding?.includeHomeInitial?.editTextSearchInitial?.setText("")
                    binding?.includeHomeInitial?.editTextSearchInitial?.requestFocus()
                    Toast.makeText(
                        mContext,
                        getString(R.string.please_enter_start_location),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    openFindADriverScreen("COMPOSE_SELF_SERVER")
                }
            }
        }

        // Reset flag after all synchronous callbacks (Compose + XML TextWatchers) have run
        android.os.Handler(android.os.Looper.getMainLooper()).post { skipNextSearchTrigger = false }
    }

    /**
     * After source is selected (especially after swap), proceed directly if destination is already valid.
     * Returns true when navigation to the next screen is triggered.
     */
    fun tryProceedAfterSourceSelection(trigger: String): Boolean {
        val destLat =
            (Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT) ?: "0.0").toDoubleOrNull()
                ?: destinationLatitude
        val destLng =
            (Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG) ?: "0.0").toDoubleOrNull()
                ?: destinationLongitude
        val destDisplay = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY) ?: ""
        val destName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
        val destinationText = when {
            destDisplay.isNotBlank() -> destDisplay
            whereToState.destinationText.isNotBlank() -> whereToState.destinationText
            else -> destName
        }
        val hasValidDestination = destLat != 0.0 && destLng != 0.0 && destinationText.isNotBlank()
        logger.d(
            "tryProceedAfterSourceSelection: trigger=$trigger, hasValidDestination=$hasValidDestination, " +
                    "destText='$destinationText', destLat=$destLat, destLng=$destLng"
        )
        if (hasValidDestination) {
            Utils.hideKeyboard(this@HomeActivity)
            openFindADriverScreen(trigger)
            return true
        }
        return false
    }


    /**
     * Called from ApiHelper when Google autocomplete returns predictions.
     * Converts predictions to SearchResultItem list for inline Compose display.
     */
    fun updateComposeSearchResults(
        predictions: ArrayList<com.inride.client.data.remote.response.autocompleteResponse.Prediction?>?,
        sourceType: String
    ) {
        val results = predictions?.filterNotNull()?.map { prediction ->
            val desc = prediction.description ?: ""
            val parts = desc.split(",", limit = 2)
            SearchResultItem(
                placeId = prediction.placeId ?: "",
                primaryText = parts.getOrElse(0) { desc }.trim(),
                secondaryText = parts.getOrElse(1) { "" }.trim(),
                sourceType = sourceType
            )
        } ?: emptyList()
        logger.v("WhereToCompose: updateComposeSearchResults: ${results.size} results, sourceType=$sourceType")

        whereToState = if (currentEditFocus) {
            whereToState.copy(
                destinationSearchResults = results,
                isSearching = true,
                isLoading = false
            )
        } else {
            whereToState.copy(sourceSearchResults = results, isSearching = true, isLoading = false)
        }
    }

    /**
     * Called from ApiHelper when SelfServer/OpenPremises search returns results.
     */
    fun updateComposeSearchResultsFromSelf(
        selfResults: ArrayList<com.inride.client.domain.models.searchSelf.SelfServerSearchModel?>?,
        sourceType: String
    ) {
        val results = selfResults?.filterNotNull()?.map { model ->
            val desc = model.address_name
            val parts = desc.split(",", limit = 2)
            SearchResultItem(
                placeId = "",
                primaryText = parts.getOrElse(0) { desc }.trim(),
                secondaryText = parts.getOrElse(1) { "" }.trim(),
                sourceType = sourceType,
                lat = model.lat?.toDoubleOrNull() ?: 0.0,
                lng = model.lon?.toDoubleOrNull() ?: 0.0
            )
        } ?: emptyList()
        logger.v("WhereToCompose: updateComposeSearchResultsFromSelf: ${results.size} results, sourceType=$sourceType")

        whereToState = if (currentEditFocus) {
            whereToState.copy(
                destinationSearchResults = results,
                isSearching = true,
                isLoading = false
            )
        } else {
            whereToState.copy(sourceSearchResults = results, isSearching = true, isLoading = false)
        }
    }

    /**
     * Sync homeTabListModel data to Compose WhereToUiState.
     * Call this whenever tab data changes (after API response, saved/recent address update).
     */
    /**
     * Re-reads homeTabListModel from SharedPreferences cache.
     * Call this in onResume so that any external changes (add/delete address
     * in another activity) are picked up before refreshWhereToTabs().
     */
    private fun reloadHomeTabListFromCache() {
        val cachedJson = Preferences.get(mContext, Preferences.KEY_HOME_TAB_LIST)
        if (cachedJson.isNotEmpty()) {
            try {
                val gson = com.google.gson.GsonBuilder().create()
                val restored = gson.fromJson<MutableList<Datum?>?>(
                    cachedJson,
                    object : com.google.gson.reflect.TypeToken<MutableList<Datum?>?>() {}.type
                )
                if (!restored.isNullOrEmpty()) {
                    homeTabListModel = restored
                }
            } catch (e: Exception) {
                logger.e("WhereToCompose: reloadHomeTabListFromCache failed", e)
            }
        }
    }

    private fun reloadApiAddressesFromCache() {
        val gson = Gson()
        val savedJson = Preferences.get(mContext, "KEY_API_SAVED_ADDRESSES")
        val recentJson = Preferences.get(mContext, "KEY_API_RECENT_ADDRESSES")

        if (!savedJson.isNullOrEmpty()) {
            try {
                val listType = object : TypeToken<ArrayList<SavedAddress>>() {}.type

                @Suppress("UNCHECKED_CAST")
                val raw = (gson.fromJson<Any>(savedJson, listType) as? ArrayList<SavedAddress>)
                    ?: ArrayList<SavedAddress>()
                // Deduplicate by (lat, lng) in case the cache was written before this fix
                val seen = mutableSetOf<Pair<Double, Double>>()
                apiSavedAddresses = raw.filter { item ->
                    val lat = item.lat ?: return@filter true
                    val lng = item.lng ?: return@filter true
                    seen.add(Pair(lat, lng))
                }
            } catch (e: Exception) {
                logger.e("Restore saved cache failed", e)
            }
        } else {
            apiSavedAddresses = emptyList()
        }

        if (!recentJson.isNullOrEmpty()) {
            try {
                val listType = object : TypeToken<kotlin.collections.List<Recent>>() {}.type
                apiRecentAddresses = gson.fromJson(recentJson, listType) ?: emptyList()
            } catch (e: Exception) {
                logger.e("Restore recent cache failed", e)
            }
        } else {
            apiRecentAddresses = emptyList()
        }
    }

    fun refreshWhereToTabs() {
        // 1. Start with city_address tabs (if homeTabListModel is empty, try restoring from cache)
        if (homeTabListModel.isNullOrEmpty()) {
            val cachedJson = Preferences.get(mContext, Preferences.KEY_HOME_TAB_LIST)
            if (cachedJson.isNotEmpty()) {
                try {
                    val gson = com.google.gson.GsonBuilder().create()
                    val restored = gson.fromJson<MutableList<Datum?>?>(
                        cachedJson,
                        object : com.google.common.reflect.TypeToken<MutableList<Datum?>?>() {}.type
                    )
                    if (!restored.isNullOrEmpty()) {
                        homeTabListModel = restored
                        logger.d("WhereToCompose: refreshWhereToTabs restored ${restored.size} tabs from Preferences cache")
                    }
                } catch (e: Exception) {
                    logger.e("WhereToCompose: refreshWhereToTabs failed to restore from cache", e)
                }
            }
        }

        // Filter out existing "Saved" or "Recent" tabs from city_address to avoid duplicates
        val filteredCityTabs = (homeTabListModel?.filterNotNull() ?: emptyList()).filter { datum ->
            val typeName = datum.typeName?.trim() ?: ""
            !typeName.equals("Saved", ignoreCase = true) &&
                    !typeName.equals("Recent", ignoreCase = true) &&
                    !typeName.equals(getString(R.string.saved), ignoreCase = true) &&
                    !typeName.equals(getString(R.string.recent), ignoreCase = true) &&
                    datum.typeId != -1 && datum.typeId != -2
        }

        val tabs = mutableListOf<Datum>()

        // 2. Inject "Saved" tab from API (Requirement: first tab)
        if (apiSavedAddresses.isNotEmpty()) {
            val savedDatum = Datum().apply {
                typeName = getString(R.string.saved)
                typeId = -2 // Internal ID for Saved
                list = apiSavedAddresses.map { apiItem: SavedAddress ->
                    com.inride.client.domain.models.hometab.List().apply {
                        addressName = apiItem.instr // Short name (e.g. "Home")
                        addressDes = apiItem.addr  // Full address
                        latitude = apiItem.lat
                        longitude = apiItem.lng
                        addressID = apiItem.id ?: 0
                        isFavorite = true
                    }
                }
            }
            tabs.add(savedDatum)
        }

        // 3. Inject "Recent" tab from API (Requirement: second tab)
        if (apiRecentAddresses.isNotEmpty()) {
            val recentDatum = Datum().apply {
                typeName = getString(R.string.recent)
                typeId = -1 // Internal ID for Recent
                list = apiRecentAddresses.map { apiItem: Recent ->
                    com.inride.client.domain.models.hometab.List().apply {
                        addressName = apiItem.instr // Short name
                        addressDes = apiItem.addr  // Full address
                        latitude = apiItem.lat
                        longitude = apiItem.lng
                        addressID = apiItem.id ?: 0
                        isFavorite = false
                    }
                }
            }
            tabs.add(recentDatum)
        } else {
            // Fallback to local preferences if API Recent is empty
            val recentSearchJson = Preferences.get(mContext, Preferences.KEY_RECENT_SEARCH)
            if (recentSearchJson.isNotEmpty()) {
                try {
                    val gson = com.google.gson.GsonBuilder().create()
                    val recentArray: ArrayList<com.inride.client.data.remote.response.RecentSearchModel> =
                        gson.fromJson(
                            recentSearchJson,
                            object :
                                com.google.common.reflect.TypeToken<ArrayList<com.inride.client.data.remote.response.RecentSearchModel>>() {}.type
                        )

                    if (recentArray.isNotEmpty()) {
                        val recentDatum = Datum().apply {
                            typeName = getString(R.string.recent)
                            typeId = -1
                            list = recentArray.map { model ->
                                com.inride.client.domain.models.hometab.List().apply {
                                    addressName = model.name
                                    addressDes = model.address
                                    latitude = model.latitude
                                    longitude = model.longitude
                                    isFavorite = false
                                }
                            }
                        }
                        tabs.add(recentDatum)
                    }
                } catch (e: Exception) {
                    logger.e("WhereToCompose: Failed to inject local Recent tab", e)
                }
            }
        }

        // 4. Add the rest of the city tabs
        tabs.addAll(filteredCityTabs)

        // Process Metro Station tabs (ID 13, 20, 22): load local data, calculate distance and sort
        tabs.forEach { datum ->
            if (datum.typeId == 13 || datum.typeId == 20 || datum.typeId == 22) {
                val metroJson = com.inride.client.core.util.HomeUtil.loadMetroStation(mContext)
                if (metroJson.isNotEmpty()) {
                    try {
                        val jsonArray = org.json.JSONArray(metroJson)
                        val metroList =
                            mutableListOf<com.inride.client.domain.models.hometab.List>()
                        for (i in 0 until jsonArray.length()) {
                            val jsonObject = jsonArray.getJSONObject(i)
                            val item = com.inride.client.domain.models.hometab.List()
                            item.bg_color = jsonObject.optInt("bg_color")
                            if (Preferences.get(mContext, Preferences.KEY_LANGUAGE)
                                    .equals("ar", ignoreCase = true)
                            ) {
                                item.addressName = jsonObject.optString("address_name_ar")
                                item.addressDes = jsonObject.optString("address_des_ar")
                            } else {
                                item.addressName = jsonObject.optString("address_name")
                                item.addressDes = jsonObject.optString("address_des")
                            }
                            item.latitude = jsonObject.optDouble("latitude")
                            item.longitude = jsonObject.optDouble("longitude")

                            val dist = com.inride.client.core.util.HomeUtil.calculateDistance(
                                currentLatitude, currentLongitude,
                                item.latitude, item.longitude
                            )
                            item.distanceBetweenInFlaot = dist
                            metroList.add(item)
                        }

                        // Sort by proximity (nearest first)
                        metroList.sortBy { it.distanceBetweenInFlaot }

                        // Per user request: only show "km" for the first 2 items (index 0 and 1)
                        for (i in 0 until metroList.size) {
                            if (i < 2) {
                                metroList[i].distanceBetween =
                                    String.format("%.2f", metroList[i].distanceBetweenInFlaot)
                            } else {
                                metroList[i].distanceBetween = null
                            }
                        }

                        datum.list = metroList
                    } catch (e: Exception) {
                        logger.e("Exception occurred", e)
                    }
                }
            }
        }

        logger.v("WhereToCompose: refreshWhereToTabs - ${tabs.size} tabs")

        val currentLocation = AddressUtil.getCurrentLocationDisplayAddress(
            mContext,
            getString(R.string.current_location)
        )
        whereToState = whereToState.copy(
            tabs = tabs,
            isLoading = false,
            currentLocationLabel = currentLocation
        )
        whereToVersion++

        // Show the Compose view and hide existing XML content inside bottom sheet
        composeHomeInitial?.visibility = View.VISIBLE
        binding?.includeHomeInitial?.ggg?.visibility = View.GONE
        // Hide XML Where-To views so they don't overlap with Compose UI
        binding?.includeHomeInitial?.llWhereTo?.visibility = View.GONE
        binding?.includeHomeInitial?.vvLineinitial12?.visibility = View.GONE
        binding?.includeHomeInitial?.llWhereDestinationForBottoms?.visibility = View.GONE
        binding?.includeHomeInitial?.llWhereSourceForBottoms?.visibility = View.GONE
        binding?.includeHomeInitial?.imgCollepseSheet?.visibility = View.GONE
        binding?.includeHomeInitial?.textScheduleTimeDate?.visibility = View.GONE

        // Force re-measure/re-layout in case the parent went from GONE→VISIBLE
        composeHomeInitial?.requestLayout()
    }

    /**
     * Show/hide the Compose Where-To sheet.
     */
    fun showComposeWhereToSheet(visible: Boolean) {
        logger.i("WhereTo: showComposeWhereToSheet($visible)")
        if (visible) {
            binding?.includeHomeInitial?.whereToLayout?.visibility = View.VISIBLE
        }
        composeHomeInitial?.visibility = if (visible) View.VISIBLE else View.GONE
    }


    /**
     * Force the ComposeView to re-measure and re-render.
     * Needed after parent view goes GONE→VISIBLE (e.g. back from vehicle listing).
     */
    fun forceComposeReLayout() {
        composeHomeInitial?.let { view ->
            view.visibility = View.VISIBLE
            view.requestLayout()
            view.invalidate()
        }
        // Also ensure the XML wrapper is GONE so it doesn't cover Compose
        binding?.includeHomeInitial?.ggg?.visibility = View.GONE
        // Bump version to force Compose recomposition
        whereToVersion++
    }

    /**
     * Shows the hamburger icon only after the Compose WhereTO card has completed
     * its first draw cycle following a GONE→VISIBLE transition.
     *
     * After forceComposeReLayout() triggers recomposition (via whereToVersion++),
     * Compose schedules composition on the next Choreographer frame. The view tree then
     * gets a layout + draw call. Two nested post() calls fire after 2 consecutive frame
     * draws — by which point the WhereTO card content is visible on screen.
     *
     * Falls back to immediate show if composeHomeInitial is not available.
     */
    /**
     * Reveals the toolbar (rrBlurToolbar + hamburger) only after the Compose WhereTO card
     * has completed its first draw cycle following a GONE→VISIBLE transition.
     *
     * Called from BackButtonHelper when returning from the vehicle list screen.
     * The toolbar and hamburger are kept hidden during the whole transition so the user
     * never sees a partially-rendered home screen. Everything appears together at once.
     *
     * Two nested post() calls fire after 2 consecutive Choreographer frames — by which
     * point Compose has finished composing, measuring, laying out, and drawing the WhereTO card.
     */
    fun showHamburgerAfterComposeRender() {
        val compose = composeHomeInitial
        if (compose != null) {
            compose.post {
                compose.post {
                    // Reveal toolbar + hamburger together with the WhereTO card
                    binding?.rrBlurToolbar?.visibility = View.VISIBLE
                    binding?.txtMainHeading?.visibility = View.VISIBLE
                    updateHamburgerVisibilityForCurrentScreen()
                }
            }
        } else {
            binding?.rrBlurToolbar?.visibility = View.VISIBLE
            binding?.txtMainHeading?.visibility = View.VISIBLE
            updateHamburgerVisibilityForCurrentScreen()
        }
    }

    /**
     * Called from BottomSheetHelper.onSlide() to update the Compose slide offset.
     * This drives the crossfade between collapsed ("Where To?") and expanded ("Set Destination").
     */
    fun updateWhereToSlideOffset(offset: Float) {
        val clamped = offset.coerceIn(0f, 1f)
        whereToState = whereToState.copy(slideOffset = clamped)
        updateWhereToCashbackLayout("BOTTOM_SHEET_SLIDE")

        // No separate overlay — Set Destination is rendered inside WhereToCard
    }

    fun openScheduleDialog() {
        scheduleHelper.openScheduleDialog()
    }


    fun openScheduleDialogFromFindDriver() {
        scheduleHelper.openScheduleDialogFromFindDriver()
    }

    //new Schedule aman
    fun ConfirmScheduleDialog(response: Response<ScheduleNewModel?>) {
        scheduleHelper.ConfirmScheduleDialog(response)
    }

    fun gotoOfferFareActivity(mRegionFromFare: Region?) {
        scheduleHelper.gotoOfferFareActivity(mRegionFromFare)
    }

    fun getCurretDateAndTimeForRide(scheduleDate: String?): Long {
        return scheduleHelper.getCurretDateAndTimeForRide(scheduleDate)
    }


    //aman
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        try {
            if (ev.action == MotionEvent.ACTION_DOWN) {
                val view = currentFocus
                if (view != null && view is EditText) {
                    val r = Rect()
                    view.getGlobalVisibleRect(r)
                    val _rawX = ev.rawX.toInt()
                    val _rawY = ev.rawY.toInt()
                }

                bottomSheetHelper.handleDispatchTouchEvent(ev)
            }
            return super.dispatchTouchEvent(ev)
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
            return false
        }
    }


    private fun callHandler() {
        Handler(Looper.getMainLooper()).postDelayed({
            showLocation(false)
            callHandler()
        }, 5000)
    }

    fun backFromSearchToInitial() {
        isFromDriver = false
        backButtonHelper.backFromSearchToInitial()
    }


    fun setUpTopAndBottomBehaviourPeekHght() {
        bottomSheetHelper.setUpTopAndBottomBehaviourPeekHght()
    }

    private fun findUnAskedPermissions(wanted: ArrayList<String>): ArrayList<String> {
        return permissionHelper.findUnAskedPermissions(wanted)
    }

    private fun hasPermission(permission: String?): Boolean {
        return permissionHelper.hasPermission(permission)
    }

    private fun canMakeSmores(): Boolean {
        return permissionHelper.canMakeSmores()
    }

    // Open Find a Driver Layout
    @JvmOverloads
    fun openFindADriverScreen(isFrom: String, source: String = "GET_REGION_FARE/ETA_API/SOCKET") {
        logger.d("JOURNEY_LOG: openFindADriverScreen(isFrom='$isFrom') started")

        if (isFrom == "EDIT_DONE") {
            logger.i("FIND_DRIVER_OPEN_FROM_EDIT_DONE: pickupName='${selectedSourceLocation?.address}', pickupLatLng=(${selectedSourceLocation?.lat},${selectedSourceLocation?.lng}), destinationName='${selectedDestinationLocation?.address}', destinationLatLng=(${selectedDestinationLocation?.lat},${selectedDestinationLocation?.lng})")
        }

        val isCancellation = isFrom == "RIDE_CANCEL" || isFrom == "RIDE_CANCEL_SOCKET" || isFrom == "RIDE_CANCEL_SILENT"
        if (rideStateManager.isRideActive() && !isCancellation) {
            val stackTrace = Thread.currentThread().stackTrace
                .drop(2).take(8)
                .joinToString(" ← ") { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
            logger.w("JOURNEY_LOG: openFindADriverScreen ABORTED - cannot open Find Driver while ride is active (state=${rideStateManager.currentPanel}) isFrom=$isFrom\n  CALLER: $stackTrace")
            return
        }

        logger.d("JOURNEY_LOG: openFindADriverScreen continuing (isRideActive=false or isCancellation)")

        // Disable confirm buttons by default until region/fare API responds
        binding!!.includeFindDriver.buttonConfirmRequest.isClickable = false
        binding!!.includeFindDriver.buttonConfirmRequest.isEnabled = false
        binding!!.includeFindDriver.buttonConfirmRequest.alpha = 0.5f
        binding!!.includeFindDriver.buttonConfirmSchedule.isClickable = false
        binding!!.includeFindDriver.buttonConfirmSchedule.isEnabled = false
        binding!!.includeFindDriver.buttonConfirmSchedule.alpha = 0.5f

        // Save current destination to Recent search (local + backend)
        val destName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
        val destDisplay = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY) ?: ""
        val destLat =
            (Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT) ?: "0.0").toDoubleOrNull()
                ?: 0.0
        val destLng =
            (Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG) ?: "0.0").toDoubleOrNull()
                ?: 0.0

        if (destLat != 0.0 && destName.isNotEmpty()) {
            Utils.addRecentSearch(
                mContext,
                destDisplay.ifEmpty { destName },
                destName,
                destLat,
                destLng
            )
            prependRecentAddress(destName, destLat, destLng)
            // Fire-and-forget: save to backend as RECENT so it appears in the user's recent list
            saveDestinationAsRecent(destDisplay.ifEmpty { destName }, destLat, destLng)
        }

        openFindDriverFrom = isFrom
        wasSheetExpanded =
            behaviorInitial?.state == com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
        rideStateManager.setPanel(
            com.inride.client.presentation.home.helper.HomeRidePanel.FIND_DRIVER,
            force = isCancellation
        )
        if (isCancellation) {
            activeRideMapHelper.clearActiveRideMapData()
        }
        isFromDriver = true

        // Log the final route state before proceeding
        val finalSrc = selectedSourceLocation?.address ?: Preferences.get(
            mContext,
            Preferences.KEY_SOURCE_NAME
        )
        val finalDst = selectedDestinationLocation?.address ?: Preferences.get(
            mContext,
            Preferences.KEY_DESTINATION_NAME
        )
        logger.d("CREATE_RIDE_REQUEST: pickup='$finalSrc' (${selectedSourceLocation?.lat},${selectedSourceLocation?.lng}), destination='$finalDst' (${selectedDestinationLocation?.lat},${selectedDestinationLocation?.lng})")

        // UI_FIX: Explicitly hide home UI components to prevent overlap
        hideHomeUiForFindDriver()

        driverHelper.openFindADriverScreen(isFrom, source)

        // Heart of the application: ensure driver lookup polling is active on this screen
        startDriverLookupPolling()

        // Requirement Task 3: Automatically recenter/fit camera to show route when screen opens
        triggerMapRecenter(isFrom)

        // Reset edit flow flag after navigation state is attached
        isEditRouteFlow = false
        cameFromFindDriver = false
    }

    /**
     * Centralized visibility control for the Find Driver panel.
     * strictly gates visibility based on the active ride state to prevent UI leakage.
     */
    fun setFindDriverPanelVisibility(visible: Boolean) {
        logger.d("JOURNEY_LOG: setFindDriverPanelVisibility(visible=$visible) current state=${rideStateManager.currentPanel}")
        if (visible) {
            resetFareValidationState()
        }
        if (visible && rideStateManager.isRideActive()) {
            logger.w("JOURNEY_LOG: setFindDriverPanelVisibility FORCE_HIDDEN - suppression active for state=${rideStateManager.currentPanel}")
            binding?.includeFindDriver?.relativeFindDriver?.visibility = View.GONE
            removeInAppBanner()
            setCashbackVisibility(false)
            return
        }

        binding?.includeFindDriver?.relativeFindDriver?.visibility =
            if (visible) View.VISIBLE else View.GONE

        // If hiding the entire panel, also ensure the cashback child is hidden
        if (!visible) {
            setCashbackVisibility(false)
        }
    }

    /**
     * Centralized visibility control for the Cashback UI card.
     * Strictly gates visibility based on the active ride state.
     */
    fun setCashbackVisibility(visible: Boolean) {
        if (visible && rideStateManager.isRideActive()) {
            logger.i("UI_DIAGNOSTIC: setCashbackVisibility FORCE_HIDDEN - suppression active for state=${rideStateManager.currentPanel}")
            binding?.includeFindDriver?.swipeLayoutDriver?.visibility = View.GONE
            binding?.includeFindDriver?.llCashBackDriver?.visibility = View.GONE
            binding?.includeFindDriver?.composePromoBanner?.visibility = View.GONE
            binding?.includeFindDriver?.composeChasingPromoBanner?.visibility = View.GONE
            binding?.includeHomeInitial?.composeHomeInitialChasingPromoBanner?.visibility = View.GONE
            removeInAppBanner()
            updateBusyBannerPosition("CASHBACK_STRIP_FORCE_HIDDEN")
            updateWhereToCashbackLayout("CASHBACK_VISIBILITY_CHANGED")
            return
        }

        val visibility = if (visible) View.VISIBLE else View.GONE
        binding?.includeFindDriver?.swipeLayoutDriver?.visibility = visibility

        // UI_FIX: Temporarily hide the cashback strip ("2-3 ride") as per request.
        // This ensures the promo banner remains visible but the cashback banner is removed from layout.
        binding?.includeFindDriver?.llCashBackDriver?.visibility = View.GONE

        binding?.includeFindDriver?.composePromoBanner?.visibility = visibility
        updateBusyBannerPosition(
            if (visible) "PROMO_STRIP_VISIBILITY_VISIBLE" else "PROMO_STRIP_VISIBILITY_GONE"
        )
        updateWhereToCashbackLayout("CASHBACK_VISIBILITY_CHANGED")
    }

    /**
     * Fire-and-forget backend call to persist the selected destination as a RECENT address.
     * Called every time the user proceeds to Find a Driver so the backend recent list stays in sync.
     */
    private fun saveDestinationAsRecent(address: String, lat: Double, lng: Double) {
        if (!MyApplication.getInstance().isOnline()) return
        if (address.isBlank() || lat == 0.0 || lng == 0.0) return
        val params = HashMap<String, String>().apply {
            put("address", address)
            put("instructions", address)
            put("latitude", lat.toString())
            put("longitude", lng.toString())
            put("type", "RECENT")
            put("google_place_id", "")
            put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN) ?: "")
            HomeUtil().putDefaultParams(this)
        }
        Utils.saveAddress(mContext, params)
    }

    fun cancelFindDriverETATime() {
        driverHelper.cancelFindDriverETATime()
        arrivingViewModel.stopEtaPolling() // Ensure Compose-based polling also stops
        stopDriverLookupPolling()
        stopMarkerWatcher()
    }


    fun setupCurrentLocationButton() {
        updateMapOverlayPositions()
    }

    fun setupGoogleMap(durationMS: Int) {
        mapHelper.setupGoogleMap(durationMS)
    }

    fun filterPolylineData() {
        mapHelper.filterPolylineData()
    }

    fun callPolylineAterFail(linePosition: Int, modify: ArrayList<MapPriority?>) {
        mapHelper.callPolylineAterFail(linePosition, modify)
    }

    /**
     * Resets the source (pickup) state completely to "Current Location" mode.
     * Clears all manual protection flags, memory models, and preferences to prevent
     * stale custom addresses (like 'Malwa Mill') from being reused in fresh search flows.
     */
    fun resetPickupToCurrentLocation(reason: String = "FRESH_START") {
        val currentLocLabel = getString(R.string.current_location)
        val currentLocationAddress =
            AddressUtil.getCurrentLocationDisplayAddress(mContext, currentLocLabel)

        // 1. Reset memory coordinates (Priority: Live GPS > Cached Preference)
        val latStr = Preferences.get(mContext, Preferences.KEY_LATITUDE)
        val lngStr = Preferences.get(mContext, Preferences.KEY_LONGITUDE)
        val lat = if (currentLatitude != 0.0) currentLatitude else (latStr.toDoubleOrNull() ?: 0.0)
        val lng =
            if (currentLongitude != 0.0) currentLongitude else (lngStr.toDoubleOrNull() ?: 0.0)

        sourceLatitude = lat
        sourceLongitude = lng

        // 2. Clear manual selection / protection flags
        updatePickupManualSelection(false)
        isPickupManuallySelected = false

        // 3. Clear memory location model to force fresh resolution in API Helper
        selectedSourceLocation = null

        // 4. Reset Preferences to Current Location state
        Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, currentLocationAddress)
        if (lat != 0.0) {
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, lat.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, lng.toString())
        }

        // 5. Update UI state (Compose)
        whereToState = whereToState.copy(
            sourceText = currentLocationAddress,
            isPickupUsingCurrentLocation = true,
            showCurrentLocation = false,
            sourceSearchResults = emptyList(),
            sourceHasTyped = false
        )
        binding?.includeHomeInitial?.editTextSearchInitial?.setText(currentLocLabel)

        logger.d("PICKUP_SYNC: reset_pickup_to_current_location reason=$reason address=$currentLocationAddress lat=$lat lng=$lng")
    }

    fun openWhereToBotoomSheet(focusDestination: Boolean = false) {
        AppToast.dismissComposeToast(this)
        bottomSheetHelper.openWhereToBotoomSheet(focusDestination)
        window.decorView.post { updateHamburgerVisibilityForCurrentScreen() }

        if (openFindDriverFrom == "BOOK_AGAIN") {
            binding?.root?.postDelayed({

            }, 500)
        }
    }

    // Open Place Picket Layout
    fun openPlacePicker() {
        mapHelper.openPlacePicker()
    }

    fun setOnMapSourceClick() {
        mapHelper.setOnMapSourceClick()
    }

    fun setOnMapDestinationClick() {
        mapHelper.setOnMapDestinationClick()
    }


    fun setProfileData() {
        sideDrawerHelper.setProfileData()
    }


    override fun onResume() {
        super.onResume()

        // Restore incoming call screen if the user killed the app mid-ring and relaunched
        checkAndRestorePendingIncomingCall()
        // Restore active call screen if the user killed the app while on a call
        checkAndRestoreActiveCall()

        // Clear any stale notifications from the system tray when the app is foregrounded
        androidx.core.app.NotificationManagerCompat.from(this).cancelAll()
        
        val now = System.currentTimeMillis()
        if (lastPauseTime != 0L && (now - lastPauseTime) > 2000) {
            if (rideStateManager.isRideActive()) {
                android.util.Log.d("LIFECYCLE", "🔄 App Resume - refreshing active ride status")
                refreshActiveRideStatus()
                // Do NOT call setupComposeRidePanel() here. It forces a complete teardown and
                // rebuild of the Compose hierarchy, causing severe navigation lag.
                // The Compose view is reactive to arrivingViewModel's state and updates automatically.
            }
        }
        
        // Handle pending fare updates (e.g. pushed while app killed or chat was open)
        val pendingFare = Preferences.get(this, "PENDING_FARE_UPDATE_AMOUNT")
        if (!pendingFare.isNullOrEmpty()) {
            val pendingCurrency = Preferences.get(this, "PENDING_FARE_UPDATE_CURRENCY") ?: "SAR"
            Preferences.save(this, "PENDING_FARE_UPDATE_AMOUNT", "")
            Preferences.save(this, "PENDING_FARE_UPDATE_CURRENCY", "")
            runOnUiThread {
                android.util.Log.d("UPDATED_FARE_PUSH", "pending_popup_shown_on_back_to_ride")
                showFareUpdatePremiumDialog(pendingCurrency, pendingFare)
            }
        }
        android.util.Log.d("LIFECYCLE", "▶️ App Foreground - reconnect socket")
        updateHamburgerVisibilityForCurrentScreen()
        window.decorView.post {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
            currentFocus?.let { imm?.hideSoftInputFromWindow(it.windowToken, 0) }
            imm?.hideSoftInputFromWindow(window.decorView.windowToken, 0)
            // Force root layout to grab focus away from any EditText
            findViewById<View>(android.R.id.content)?.apply {
                isFocusable = true
                isFocusableInTouchMode = true
                requestFocus()
            }
        }

        showLocation(false)

        // Re-check notification permission if user returns from settings
        if (showNotificationPermissionDialog && NotificationManagerCompat.from(this)
                .areNotificationsEnabled()
        ) {
            showNotificationPermissionDialog = false
        }
        if (!isHomeLocationUpdatesActive &&
            homeLocationRequest != null &&
            homeLocationCallback != null &&
            (ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(
                        this,
                        permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED)
        ) {
            fusedLocationClient?.requestLocationUpdates(
                homeLocationRequest!!,
                homeLocationCallback!!,
                Looper.getMainLooper()
            )
            isHomeLocationUpdatesActive = true
        }
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.connectSocket(this)
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()?.connectSocket(this)
        Preferences.get(mContext, Preferences.KEY_Reverse_SEQUANCE)
        filterReverseGeoCodeData(true, false)
        setProfileData()

        // Force-reload homeTabListModel and API addresses from Preferences cache so any changes
        // (address saved/deleted in another activity) are reflected immediately
        reloadHomeTabListFromCache()
        reloadApiAddressesFromCache()
        refreshWhereToTabs()

        // Safety cleanup: Ensure no stale route overlays persist on Home screen (IDLE state)
        if (rideStateManager.currentPanel == HomeRidePanel.IDLE) {
            clearHomeMapMarkers()
            refreshDriverMarkers("RESUME")
            startDriverLookupPolling("RESUME")
        }

        // Re-read payment preference in case it was changed in WalletBalanceActivity
        val savedPayment = Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE)
        if (!savedPayment.isNullOrEmpty() && savedPayment != paymentPrereference) {
            paymentPrereference = savedPayment
            updatePaymentState()
        }

        // Recenter map on current location when returning to home screen (only if no destination is set)
        if (mMap != null && currentLatitude != 0.0 && destinationLatitude == 0.0) {
            val now = SystemClock.elapsedRealtime()
            val target = LatLng(currentLatitude, currentLongitude)
            val lastTarget = lastHomeRecenterTarget
            val movedEnough = lastTarget == null ||
                    Utils.distanceFrom_in_Km(
                        lastTarget.latitude,
                        lastTarget.longitude,
                        target.latitude,
                        target.longitude
                    ) > 0.05
            if (movedEnough && now - lastHomeRecenterAtMs > 15_000L) {
                mMap?.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(target, 16.0f),
                    450,
                    null
                )
                lastHomeRecenterTarget = target
                lastHomeRecenterAtMs = now
            }
        }

    }

    override fun onPause() {
        super.onPause()
        lastPauseTime = System.currentTimeMillis()
        android.util.Log.d("LIFECYCLE", "⏸️ App Background - disconnect socket")
    }

    /**
     * If the user killed the app while an incoming WebRTC call was ringing, the call data was
     * persisted to SharedPreferences (by IncomingCallActivity.onCreate / GCMIntentService).
     * On relaunch, HomeActivity restores the call screen so the user doesn't miss the call.
     *
     * Guard conditions:
     *  - Call data must be ≤ 90 seconds old (typical ring timeout is ~60–90s).
     *  - No active call already in progress (isCallActive flag).
     *  - The pending data is cleared BEFORE startActivity to prevent re-entry loops.
     */
    private fun checkAndRestorePendingIncomingCall() {
        val pendingJson = Preferences.get(this, Preferences.KEY_PENDING_INCOMING_CALL)
        if (pendingJson.isNullOrEmpty()) return
        try {
            val callData  = org.json.JSONObject(pendingJson)
            val timestamp = callData.optLong("timestamp", 0L)
            val age       = System.currentTimeMillis() - timestamp
            if (age > 90_000L || MyApplication.isCallActive) {
                Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
                return
            }
            // Clear first to prevent loop when IncomingCallActivity finishes and we resume
            Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
            val intent = Intent(this, IncomingCallActivity::class.java).apply {
                putExtra("EXTRA_ENGAGEMENT_ID", callData.optString("engagement_id"))
                putExtra("EXTRA_CALL_ID",       callData.optString("call_id"))
                putExtra("EXTRA_CALLER_NAME",   callData.optString("caller_name", "Driver"))
                putExtra("EXTRA_CALLER_ROLE",   callData.optString("caller_role", "driver"))
                putExtra("EXTRA_CALLER_IMAGE",  callData.optString("caller_image", ""))
                putExtra("EXTRA_CAR_MODEL",     callData.optString("car_model", ""))
                putExtra("EXTRA_CAR_COLOR",     callData.optString("car_color", ""))
                putExtra("EXTRA_LICENSE_PLATE", callData.optString("license_plate", ""))
            }
            startActivity(intent)
        } catch (e: Exception) {
            Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
        }
    }

    /**
     * If the user killed the app while on an active WebRTC call, the call data was
     * persisted to SharedPreferences. On relaunch, HomeActivity restores the call screen.
     */
    private fun checkAndRestoreActiveCall() {
        val activeJson = Preferences.get(this, Preferences.KEY_ACTIVE_CALL_DATA)
        if (activeJson.isNullOrEmpty()) return
        try {
            val callData = org.json.JSONObject(activeJson)
            val timestamp = callData.optLong("timestamp", 0L)
            val age = System.currentTimeMillis() - timestamp
            
            // Allow restoration if the call data is less than 30 minutes old
            // (Assuming a call won't last longer than 30 mins after app kill)
            if (age > 1800_000L || MyApplication.isCallActive) {
                Preferences.save(this, Preferences.KEY_ACTIVE_CALL_DATA, "")
                return
            }

            val intent = Intent(this, com.inride.client.presentation.call.ui.ActiveCallActivity::class.java).apply {
                putExtra("engagementId",      callData.optString("engagementId"))
                putExtra("callId",            callData.optString("callId"))
                putExtra("callerName",        callData.optString("callerName"))
                putExtra("callerImage",       callData.optString("callerImage"))
                putExtra("callerRole",        callData.optString("callerRole"))
                putExtra("carModel",          callData.optString("carModel"))
                putExtra("carColor",          callData.optString("carColor"))
                putExtra("licensePlate",      callData.optString("licensePlate"))
                val isOutgoing = callData.optBoolean("isOutgoing", false)
                putExtra("isOutgoing",        isOutgoing)
                if (isOutgoing) {
                    putExtra("calleeId",          callData.optString("calleeId"))
                    putExtra("calleeRole",        callData.optString("callerRole")) // Role on server is callerRole
                    putExtra("calleeDisplayName", callData.optString("callerName"))
                    putExtra("callerRole",        callData.optString("callerRoleSent"))
                    putExtra("callerName",        callData.optString("callerNameSent"))
                }
            }
            // Clear BEFORE launching so HomeActivity.onResume() doesn't re-launch on
            // subsequent resumes (e.g. after user presses back). bindCallData() in
            // ActiveCallActivity will re-save it immediately if the call is still live.
            Preferences.save(this, Preferences.KEY_ACTIVE_CALL_DATA, "")
            startActivity(intent)
        } catch (e: Exception) {
            Preferences.save(this, Preferences.KEY_ACTIVE_CALL_DATA, "")
        }
    }

    /**
     * Home bootstrap fetch:
     * - Uses cached city_address for 24h when available
     * - Falls back to network fetch when cache is missing/expired
     */
    fun callFetchAddress(type: String) {
        val params = buildDefaultParams()
        logger.i("CallFetchAddress-Req: type=$type, parallel=true")

        // Check if city_address (tab list) is cached for 24h
        val cachedTabList = ApiCacheManager.get(
            mContext,
            ApiCacheManager.KEY_CITY_ADDRESS_CACHE,
            ApiCacheManager.KEY_CITY_ADDRESS_TIMESTAMP,
            ApiCacheManager.TTL_24_HOURS
        )
        if (cachedTabList != null) {
            try {
                // Cache hit — parse tab list and skip network entirely
                val cachedTabs = Gson().fromJson(
                    cachedTabList,
                    com.inride.client.domain.models.hometab.HomeTabListModel::class.java
                )
                if (cachedTabs != null && cachedTabs.flag == 200) {
                    logger.d("HomeActivity: Using cached city_address (24h), skipping network")
                    processHomeTabListResponse(cachedTabs)
                    return
                }
            } catch (e: Exception) {
                logger.e("HomeActivity: Cache tab list parse error", e)
            }
        }

        // Fallback: Fire both APIs via ViewModel (fetch_user_address remains network-only, uncached)
        homeViewModel.fetchAddressAndTabsParallel(params, params)
    }

    private fun openWhatsApp(number: String) {
        try {
            val url = "https://api.whatsapp.com/send?phone=$number"
            val i = Intent(Intent.ACTION_VIEW)
            i.data = Uri.parse(url)
            startActivity(i)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.whatsapp_not_installed), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun observeArrivingViewModelStates() {
        lifecycleScope.launch {
            this@HomeActivity.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                arrivingViewModel.uiEvents.collect { event ->
                    when (event) {
                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.NavigateToHome -> {
                            fareUpdateDialog?.dismiss()
                            if (event.type == "RIDE_CANCEL_SILENT") {
                                activeRideMapHelper.clearActiveRideMapData()
                                
                                mMap?.clear()
                                homeDriverMarkers.clear()
                                markersCurrentLocation.clear()
                                
                                // Clean up all customer markers and path
                                markersCustomers.forEach { it.remove() }
                                markersCustomers.clear()
                                pathToDropLocationPolyline?.remove()
                                pathToDropLocationPolyline = null
                                
                                // Reset to Home Initial panel
                                rideStateManager.setPanel(com.inride.client.presentation.home.helper.HomeRidePanel.IDLE)
                                binding?.includeFindDriver?.relativeFindDriver?.visibility = android.view.View.GONE
                                
                                // Render initial Where To UI
                                com.inride.client.presentation.home.helper.WhereToHelper().whereToInitialScreen(
                                    this@HomeActivity,
                                    fromDriver,
                                    appliedPromo,
                                    binding,
                                    pathToDropLocationPolyline,
                                    mMap,
                                    markersCustomers,
                                    mContext,
                                    currentLatitude,
                                    currentLongitude,
                                    cameraAnimDurationMs = 0,
                                    showToolbar = false
                                )
                                
                                HomeActivity.behaviorInitial?.isHideable = false
                                HomeActivity.behaviorInitial?.setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_COLLAPSED)
                                
                                // Clear destination search state
                                destinationSearchText = ""
                                searchHelper.resetState()
                                whereToState = whereToState.copy(
                                    destinationText = "",
                                    isSearching = false,
                                    sourceSearchResults = emptyList(),
                                    destinationSearchResults = emptyList(),
                                    sourceHasTyped = false,
                                    destinationHasTyped = false,
                                    isStartSearchActive = false,
                                    isDestinationSearchActive = false,
                                    isStartSearchInProgress = false,
                                    isDestinationSearchInProgress = false
                                )
                                
                                com.inride.client.core.common.Preferences.save(mContext, com.inride.client.core.common.Preferences.KEY_DESTINATION_NAME, "")
                                com.inride.client.core.common.Preferences.save(mContext, com.inride.client.core.common.Preferences.KEY_DESTINATION_LAT, "0.0")
                                com.inride.client.core.common.Preferences.save(mContext, com.inride.client.core.common.Preferences.KEY_DESTINATION_LONG, "0.0")
                                
                                // Post-delay to ensure UI layout happens before centering
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    showCurrentLocationAndCenter()
                                    binding?.rrBlurToolbar?.visibility = android.view.View.VISIBLE
                                    updateHamburgerVisibilityForCurrentScreen()
                                    forceComposeReLayout()
                                }, 100)
                            } else {
                                rideStateManager.setPanel(com.inride.client.presentation.home.helper.HomeRidePanel.CANCELLED)
                            }
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.NavigateToRating -> {
                            fareUpdateDialog?.dismiss()
                            val intent = Intent(
                                mContext,
                                com.inride.client.presentation.rating.RatingScreenActivity::class.java
                            ).apply {
                                putExtra("LastRideJson", event.lastRideJson)
                            }
                            startActivity(intent)
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.NavigateToChat -> {
                            val info = arrivingViewModel.uiState.value.lastEngagementInfo
                            val driverInfo = arrivingViewModel.uiState.value.driverInfo
                            val intent = Intent(
                                mContext,
                                com.inride.client.presentation.activity.ChatActivity::class.java
                            ).apply {
                                putExtra("engagementId", event.engagementId)
                                putExtra("customerID", info?.userId?.toString().orEmpty())
                                putExtra("customerName", info?.userName.orEmpty())
                                putExtra("DriverID", info?.driverId?.toString().orEmpty())
                                putExtra("userImage", info?.userImage ?: driverInfo.imageUrl)
                                val brandInfo = buildString {
                                    if (driverInfo.vehicleBrand.isNotBlank()) append(driverInfo.vehicleBrand)
                                    if (driverInfo.vehicleModel.isNotBlank()) {
                                        if (isNotBlank()) append(" ")
                                        append(driverInfo.vehicleModel)
                                    }
                                }
                                val carName = if (brandInfo.isNotBlank()) brandInfo else info?.vehicleName.orEmpty()
                                
                                putExtra(
                                    "vehicle_detail",
                                    if (driverInfo.vehiclePlate.isNotBlank()) "$carName · ${driverInfo.vehiclePlate}" else carName
                                )
                            }
                            startActivity(intent)
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.OpenPhoneDialer -> {
                            Utils.openCallIntent(this@HomeActivity, event.phoneNumber)
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.LaunchWebRtcCall -> {
                            val customerName = com.inride.client.core.common.Preferences.get(
                                this@HomeActivity,
                                com.inride.client.core.common.Preferences.KEY_NAME
                            ).ifBlank { "Customer" }
                            val callIntent = android.content.Intent(
                                this@HomeActivity,
                                com.inride.client.presentation.call.ui.ActiveCallActivity::class.java
                            ).apply {
                                putExtra("engagementId", event.engagementId)
                                putExtra("isOutgoing", true)
                                putExtra("calleeId", event.driverId)
                                putExtra("calleeRole", "driver")
                                putExtra("calleeDisplayName", event.driverName) // shown in UI
                                putExtra("callerRole", "customer")
                                putExtra("callerName", customerName)            // sent to server via call:initiate
                                putExtra("carModel", event.carModel)
                                putExtra("carColor", event.carColor)
                                putExtra("licensePlate", event.licensePlate)
                                putExtra("driverProfileUrl", event.driverProfileUrl)
                            }
                            startActivity(callIntent)
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.ShareRideDetails -> {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "inRide App")
                                putExtra(Intent.EXTRA_TEXT, event.shareText)
                            }
                            startActivity(Intent.createChooser(shareIntent, "Share via"))
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.ShowCancellationDialog -> {
                            val eng = arrivingViewModel.uiState.value.lastEngagementInfo
                            val isRoR = arrivingViewModel.uiState.value.isRideOnRide
                            val chargeMessage = arrivingViewModel.uiState.value.cancellationCharge

                            android.util.Log.d("CancelTimerDebug", "=== ShowCancellationDialog ===")
                            android.util.Log.d("CancelTimerDebug", "ride_accept_time       = '${eng?.ride_accept_time}'")
                            android.util.Log.d("CancelTimerDebug", "cancel_threshold_time  = ${eng?.cancelThresholdTime ?: eng?.fareDetails?.cancelThresholdTime}")
                            android.util.Log.d("CancelTimerDebug", "cancellationCharge     = ${eng?.cancellationCharge}")

                            cancelRideHelper?.show(
                                isROR = isRoR,
                                chargeMessage = chargeMessage,
                                rideAcceptTimeOverride = eng?.ride_accept_time,
                                // cancel_ride_threshold_time is intentionally excluded — unreliable.
                                // Only cancel_threshold_time (Int minutes) is the source of truth.
                                fareThresholdMinutesOverride = eng?.cancelThresholdTime
                                    ?: eng?.fareDetails?.cancelThresholdTime,
                                cancelChargeOverride = eng?.cancellationCharge,
                                currencyOverride = eng?.currency
                            )
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.RefreshLoginSession -> {
                            apiHelper.callApiLoginAccessToken()
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.PickupLocationConfirmed -> {
                            // Map update delegated to helper (Phase 4)
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.ShowLocationUpdateSuccessPopup -> {
                            android.util.Log.d(
                                "UPDATE_LOCATION",
                                "ShowLocationUpdateSuccessPopup received: ${event.message}"
                            )
                            runOnUiThread {
                                showLocationUpdateSuccessDialog(event.message)
                            }
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.ShowFareUpdateDialog -> {
                            runOnUiThread {
                                showFareUpdatePremiumDialog(event.currency, event.newFare)
                            }
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.ShowToast -> {
                            // Compose side effects might already handle this, but if we need a View toast:
                        }

                        is com.inride.client.presentation.arriving.model.ArrivingUiEvent.ShowError -> {
                            android.util.Log.e(
                                "UPDATE_LOCATION",
                                "ShowError received: ${event.message}"
                            )
                            runOnUiThread {
                                val errorDialog = android.app.AlertDialog.Builder(
                                    this@HomeActivity,
                                    android.R.style.Theme_Material_Light_Dialog_Alert
                                )
                                    .setTitle(getString(android.R.string.dialog_alert_title))
                                    .setMessage(event.message)
                                    .setPositiveButton(android.R.string.ok) { d, _ -> d.dismiss() }
                                    .create()
                                errorDialog.show()
                                errorDialog.window?.setBackgroundDrawableResource(android.R.color.white)
                                errorDialog.findViewById<android.widget.TextView>(android.R.id.message)
                                    ?.setTextColor(android.graphics.Color.BLACK)
                                errorDialog.findViewById<android.widget.TextView>(android.R.id.title)
                                    ?.setTextColor(android.graphics.Color.BLACK)
                            }
                        }

                        else -> {
                            // Exhaustive branch
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            this@HomeActivity.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                arrivingViewModel.uiState.collect { state ->
                    logger.d("RideMapCollect: received state phase=${state.ridePhase} status=${state.currentStatus}")
                    renderActiveRideMapState(state)
                }
            }
        }
    }

    private fun renderActiveRideMapState(
        state: com.inride.client.presentation.arriving.model.ArrivingUiState,
        recenter: Boolean = false
    ) {
        if (state.engagementId.isNotBlank()) {
            stopDriverLookupPolling()
        }

        if (!isSingleMapRidePanelActive()) {
            logger.d("RideMapRender skipped: ride panel inactive")
            return
        }
        if (mMap == null) {
            logger.d("RideMapRender skipped: map not ready")
            return
        }

        val isArrivingOrActive = state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.ACCEPTED ||
                                 state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.STARTED ||
                                 state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.RIDE_ON_RIDE ||
                                 state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.ARRIVED

        if (isArrivingOrActive) {
                        stopMapRippleAnimation()
        }

        if (state.isReallocating) {
            logger.d("RideMapRender: Reallocating mode active. Keeping map clean for ripple animation.")
            activeRideMapHelper.removeDriverMarker()
            activeRideMapHelper.removePickupMarker()
            activeRideMapHelper.removeDropMarker()
            activeRideMapHelper.removeActiveRidePolyline()
            pathToDropLocationPolyline?.remove()
            pathToDropLocationPolyline = null
            // Camera is managed by createRipple(). Do not fit bounds.
            return
        }

        val driverLocation = state.driverLocation
        val driverLat = driverLocation?.latitude ?: 0.0
        val driverLng = driverLocation?.longitude ?: 0.0
        val hasDriverLocation = driverLocation != null && (driverLat != 0.0 || driverLng != 0.0)
        logger.d(
            "RideMapRender phase=${state.ridePhase} status=${state.currentStatus} " +
                    "driver=$driverLat,$driverLng hasDriver=$hasDriverLocation " +
                    "pickup=${state.pickupLocation?.latitude},${state.pickupLocation?.longitude} " +
                    "drop=${state.dropLocation?.latitude},${state.dropLocation?.longitude} " +
                    "eta=${state.etaMinutes} recenter=$recenter"
        )
        if (hasDriverLocation) {
            android.util.Log.d(
                "DRIVER_MARKER_ANIMATION",
                "📍 DRIVER_MARKER_ANIMATION: state_received lat=$driverLat lng=$driverLng phase=${state.ridePhase} source=${state.etaSource}"
            )
        }

        val targetLocation =
            if (state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.STARTED) {
                state.dropLocation
            } else {
                state.pickupLocation
            }

        val isRorRide = state.isRor == 1 && state.activeTargetLocation != null && state.dropLocation != null

        if (isRorRide) {
            // Draw marker for active target (pickupMarker is reused for target, dropMarker for dropLocation)
            activeRideMapHelper.updatePickupMarker(
                location = state.activeTargetLocation,
                etaText = null
            )
            activeRideMapHelper.updateDropMarker(
                location = state.dropLocation
            )
        } else {
            if (state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.ACCEPTED ||
                state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.ARRIVED ||
                state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.RIDE_ON_RIDE ||
                state.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.STARTED
            ) {
                activeRideMapHelper.updatePickupMarker(
                    location = targetLocation,
                    etaText = state.etaMinutes
                )
            } else {
                activeRideMapHelper.removePickupMarker()
            }
        }

        if (hasDriverLocation) {
            // rotation is now computed inside ActiveRideMapHelper from the marker's current
            // animated position → new target, so we no longer pre-compute it here.
            // The param is kept for API compatibility but the helper ignores it for smooth updates.
            android.util.Log.d(
                "DRIVER_MARKER_ANIMATION",
                "🏎️ DRIVER_MARKER_ANIMATION: updating_marker lat=$driverLat lng=$driverLng"
            )
            activeRideMapHelper.updateDriverMarker(
                lat = driverLat,
                lng = driverLng,
                iconUrl = state.driverInfo.markerIcon,
                isSocketSource = state.etaSource == "SOCKET"
            )

            if (state.currentStatus == 1 || state.currentStatus == 14) {
                logger.d("ROR_POLYLINE_RETRY: retry_accept_received (or first_accept_received)")
            }

            if (isRorRide) {
                logger.d("ROR_POLYLINE_RETRY: is_ror_detected")
                // Draw 2 distinct polylines for ROR ride:
                // 1. Driver -> First Customer Drop (activeTargetLocation)
                // 2. Pickup -> Drop
                val activeTarget = state.activeTargetLocation
                if (activeTarget != null && state.pickupLocation != null && state.dropLocation != null) {
                    val driverStartLoc = activeRideMapHelper.getDriverMarkerPosition()
                        ?: com.google.android.gms.maps.model.LatLng(driverLat, driverLng)
                        
                    logger.d("ROR_POLYLINE_RETRY: driver_to_active_target_route_requested")
                    logger.d("ROR_POLYLINE_RETRY: pickup_to_drop_route_requested")
                    activeRideMapHelper.updateRorPolylines(
                        src1 = driverStartLoc,
                        dst1 = activeTarget,
                        src2 = state.pickupLocation,
                        dst2 = state.dropLocation
                    )
                    logger.d("ROR_POLYLINE_RETRY: driver_to_active_target_polyline_drawn")
                    logger.d("ROR_POLYLINE_RETRY: pickup_to_drop_polyline_drawn")
                    logger.d("ROR_POLYLINE_RETRY: rebuilt_both_ror_polylines_after_retry")
                } else {
                    logger.d("ROR_POLYLINE_RETRY: pickup_to_drop_skipped_reason")
                    if (state.pickupLocation == null) {
                        logger.d("ROR_POLYLINE_RETRY: missing_pickup_lat_lng")
                    }
                    if (state.dropLocation == null) {
                        logger.d("ROR_POLYLINE_RETRY: missing_drop_lat_lng")
                    }
                    if (activeTarget == null) {
                        logger.d("ROR_POLYLINE_RETRY: missing_active_target_lat_lng")
                    }
                }
            } else {
                logger.d("ROR_POLYLINE: isRorRide is FALSE! status=${state.currentStatus}, isRor=${state.isRor}, activeTarget=${state.activeTargetLocation}, drop=${state.dropLocation}")
                if (targetLocation != null) {
                    // Use the marker's current animated position as the polyline source so the
                    // route line always originates from where the car icon is visually shown on
                    // screen, not from the raw GPS coordinate in state which can lag behind animation.
                    val polylineSrc = activeRideMapHelper.getDriverMarkerPosition()
                        ?: com.google.android.gms.maps.model.LatLng(driverLat, driverLng)
                    activeRideMapHelper.updateRidePolyline(
                        src = polylineSrc,
                        dst = targetLocation
                    )
                }
            }
        } else {
            logger.w("RideMapRender: driver location unavailable, marker/polyline deferred")
        }

        if (recenter) {
            if (isRorRide) {
                activeRideMapHelper.fitBoundsForActiveRideWithRor(
                    driverLocation = if (hasDriverLocation) driverLocation else null,
                    pickupLocation = state.pickupLocation,
                    dropLocation = state.dropLocation,
                    status = state.currentStatus,
                    isRor = 1,
                    activeTargetLocation = state.activeTargetLocation
                )
            } else {
                activeRideMapHelper.fitBoundsForActiveRide(
                    driverLocation = if (hasDriverLocation) driverLocation else null,
                    pickupLocation = state.pickupLocation,
                    dropLocation = state.dropLocation,
                    status = state.currentStatus
                )
            }
        }
    }

    private fun refreshActiveRideStatus() {
                if (!MyApplication.getInstance().isOnline()) return

        val params = HashMap<String, String>()
        params["access_token"] = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["country"] = MyApplication.getInstance().country()
        params["login_type"] = "0"
        params["pickup_location_address"] = AddressUtil.getActualPickupAddress(mContext)

        val currentLoc = locationDataHelper.getCurrentLocation()
        if (currentLoc != null) {
            params["latitude"] = currentLoc.latitude.toString()
            params["longitude"] = currentLoc.longitude.toString()
        } else {
            params["latitude"] = Preferences.get(mContext, Preferences.KEY_LATITUDE)
            params["longitude"] = Preferences.get(mContext, Preferences.KEY_LONGITUDE)
        }

        HomeUtil().putDefaultParams(params)
        homeViewModel.refreshRideStatus(params)

    }

    /**
     * Observe ViewModel results for fetch_user_address + city_address.
     * Called once in onCreate after ViewModel is initialized.
     */
    private fun observeHomeViewModelStates() {
        // ── fetch_user_address result ──
        lifecycleScope.launch {
            homeViewModel.fetchAddressState.collect { result ->
                when (result) {
                    is BaseResult.Loading -> { /* no-op */
                    }

                    is BaseResult.Success -> {
                        try {
                            val body = result.data
                            if (body.flag == 401 || body.flag == 101) {
                                logoutUser()
                            } else if (body.flag == 200) {
                                val sdf = java.text.SimpleDateFormat("dd/MM/yyyy")
                                val currentDate = sdf.format(java.util.Date())
                                Preferences.save(
                                    mContext,
                                    Preferences.KEY_LAST_SYNC_DATE,
                                    currentDate
                                )
                                homeTabListModel!!.clear()
                                Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, "")
                                setupRecentLocationOnHome(
                                    body.data?.savedAddress?.toMutableList() ?: mutableListOf(),
                                    body.data?.recent?.toMutableList() ?: mutableListOf()
                                )
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    is BaseResult.Error -> {
                        // Network error on fetch_user_address — log silently, don't block user with dialog
                        logger.w("HomeVM: fetchAddress network error - ${result.message} (will use cached data if available)")
                    }
                }
            }
        }

        // ── city_address (tab list) result ──
        lifecycleScope.launch {
            homeViewModel.homeTabListState.collect { result ->
                when (result) {
                    is BaseResult.Loading -> {
                        // Show shimmer only if tabs are empty (first load) — keep existing
                        // items visible during subsequent reloads so they don't flicker
                        if (whereToState.tabs.isEmpty()) {
                            whereToState = whereToState.copy(isLoading = true)
                        }
                        // Legacy XML shimmer (hidden behind Compose, kept for safety)
                        binding?.includeHomeInitial?.shimmerViewHome?.startShimmer()
                        binding?.includeHomeInitial?.shimmerViewHome?.visibility = View.VISIBLE
                    }

                    is BaseResult.Success -> {
                        try {
                            val body = result.data
                            if (body.flag == 401) {
                                logoutUser()
                            } else if (body.flag == 200) {
                                // Keep city_address cache fresh for 24h reuse.
                                ApiCacheManager.put(
                                    mContext,
                                    ApiCacheManager.KEY_CITY_ADDRESS_CACHE,
                                    ApiCacheManager.KEY_CITY_ADDRESS_TIMESTAMP,
                                    Gson().toJson(body)
                                )
                                binding?.includeHomeInitial?.shimmerViewHome?.stopShimmer()
                                binding?.includeHomeInitial?.shimmerViewHome?.visibility = View.GONE
                                processHomeTabListResponse(body)
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    is BaseResult.Error -> {
                        // Network error on city_address — log silently, don't block user with dialog
                        logger.w("HomeVM: homeTabList network error: ${result.message} (will use cached tabs if available)")
                    }
                }
            }
        }

        // ── get_settings result (Phase 1B) ──
        lifecycleScope.launch {
            homeViewModel.settingsState.collect { result ->
                when (result) {
                    is BaseResult.Loading -> { /* non-blocking */
                    }

                    is BaseResult.Success -> processSettingsResponse(result.data)
                    is BaseResult.Error -> logger.e("HomeVM: error - ${result.message}")
                }
            }
        }

        // ── wallet balance result (Phase 1B) ──
        lifecycleScope.launch {
            homeViewModel.walletState.collect { result ->
                when (result) {
                    is BaseResult.Loading -> { /* non-blocking */
                    }

                    is BaseResult.Success -> processWalletResponse(result.data)
                    is BaseResult.Error -> logger.e("HomeVM: error - ${result.message}")
                }
            }
        }

        // ── driver lookup result (Polling) ──
        lifecycleScope.launch {
            homeViewModel.driverLookupState.collect { result ->
                when (result) {
                    is BaseResult.Loading -> { /* no-op */
                    }

                    is BaseResult.Success -> {
                        processDriverLookupResponse(result.data, result.timestamp)
                    }

                    is BaseResult.Error -> {
                        logger.e("HomeVM: driverLookup error - ${result.message}")
                    }
                }
            }
        }

        // ── ride status refresh result (on resume) ──
        lifecycleScope.launch {
            homeViewModel.rideStatusState.collect { result ->
                if (result is BaseResult.Success) {
                    val body = result.data
                    val flag = body.flag ?: 0
                    val gson = Gson()
                    
                    // Handle restored updated_fare popup after app kill
                    val updatedFare = body.lastEngagementInfo?.firstOrNull()?.updatedFare
                    android.util.Log.d("FARE_UPDATE_DEBUG", "HomeActivity rideStatusState. Flag: $flag, updatedFare obj present: ${updatedFare != null}, fare value: ${updatedFare?.fare}, message: ${updatedFare?.message}")
                    
                    if ((flag == 132 || flag == 105 || flag == 304 || flag == 131) && updatedFare != null && !updatedFare.fare.isNullOrBlank()) {
                        val currency = body.currency ?: ""
                        android.util.Log.d("FARE_UPDATE_DEBUG", "Triggering showFareUpdatePremiumDialog from HomeActivity with currency: $currency, fare: ${updatedFare.fare}")
                        showFareUpdatePremiumDialog(currency, updatedFare.fare!!)
                    } else {
                        android.util.Log.d("FARE_UPDATE_DEBUG", "Dismissing fare update dialog from HomeActivity")
                        dismissFareUpdatePremiumDialog()
                    }
                    
                    val engagementInfo = body.lastEngagementInfo
                    val rebookedAfterCancel = body.rebooked_after_cancel ?: engagementInfo?.firstOrNull()?.rebooked_after_cancel ?: 0
                    val sessionStarted = body.sessionStarted ?: 0
                    
                    if (rebookedAfterCancel == 1) {
                        if (flag == 105 || flag == 402) {
                            // If reallocation is already active (timer running, UI showing),
                            // skip calling handleDriverCancelledRide again — doing so on every
                            // poll (every 3s) resets the timer and replays the cancel sound.
                            // The ViewModel's own startReallocationPolling loop already handles
                            // ongoing reallocation updates via handleLoginResponse with proper
                            // idempotency guards.
                            if (arrivingViewModel.uiState.value.isReallocating) {
                                android.util.Log.d("HomeActivity", "RIDE_REALLOCATION_LOG rideStatusState: already reallocating, skipping handleDriverCancelledRide (flag=$flag)")
                                return@collect
                            }

                            val pickupAddress = body.pickupLocationAddress
                            val dropAddress = body.dropLocationAddress
                            val pickupLat = body.pickupLatitude
                            val pickupLng = body.pickupLongitude
                            val dropLat = body.opDropLatitude
                            val dropLng = body.opDropLongitude
                            val fare = body.finalSettledFare
                            val currency = body.currency
                            val paymentDesc = body.payment_description
                            val warning = body.customer_ride_warning
                            android.util.Log.d("ROR_TIMER_DEBUG", "HomeActivity ROR: sessionRequestTime=${body.sessionRequestTime}, sessionTimer=${body.sessionTimer} from backend.")
                            val timerDuration = body.sessionRequestTime ?: body.sessionTimer ?: 60
                            val sessionId = body.sessionId?.toString() ?: ""
                            val engagementId = engagementInfo?.firstOrNull()?.engagementId?.toString() ?: body.sessionId?.toString() ?: ""

                            android.util.Log.d("HomeActivity", "RIDE_REALLOCATION_LOG rideStatusState: Reallocation active (flag=$flag, sessionStarted=$sessionStarted, rebookedAfterCancel=1) with engagementId=$engagementId")
                            handleDriverCancelledRide(
                                message = "Looking for driver...",
                                engagementId = engagementId,
                                source = "RIDE_STATUS_STATE_COLLECT",
                                userReallocation = 1,
                                flag = flag,
                                pickupAddress = pickupAddress,
                                dropAddress = dropAddress,
                                pickupLat = pickupLat,
                                pickupLng = pickupLng,
                                dropLat = dropLat,
                                dropLng = dropLng,
                                fare = fare,
                                currency = currency,
                                paymentDesc = paymentDesc,
                                warning = warning,
                                timerDuration = timerDuration,
                                sessionId = sessionId,
                                showTimeoutImmediately = (flag == 402),
                                sessionStarted = sessionStarted,
                                rebookedAfterCancel = true
                            )
                            return@collect
                        }
                    }

                    if (flag == 132 || flag == 105 || flag == 304) { // Active engagement
                        if (engagementInfo != null && engagementInfo.isNotEmpty()) {
                            val lastEngagementInfo = engagementInfo[0]
                            val lastEngagementData = gson.toJson(lastEngagementInfo)

                            val status = lastEngagementInfo.status
                            if (status == com.inride.client.domain.models.EngagementStatus.ACCEPTED.getOrdinal() ||
                                status == com.inride.client.domain.models.EngagementStatus.STARTED.getOrdinal() ||
                                status == com.inride.client.domain.models.EngagementStatus.RIDE_ON_RIDE.getOrdinal() ||
                                status == com.inride.client.domain.models.EngagementStatus.ARRIVED.getOrdinal()
                            ) {
                                val isReallocating = arrivingViewModel.uiState.value.isReallocating
                                val oldEngagementId = arrivingViewModel.uiState.value.engagementId
                                val newEngagementId = lastEngagementInfo.engagementId?.toString()
                                val isNewEngagement = newEngagementId != null && newEngagementId != oldEngagementId && newEngagementId.isNotBlank() && newEngagementId != "null"
                                val driverAvailable = lastEngagementInfo.driverId != null && lastEngagementInfo.driverId != 0
                                
                                if (isReallocating && !isNewEngagement && !driverAvailable) {
                                    android.util.Log.d("HomeActivity", "RIDE_REALLOCATION_LOG: Reallocating active, ignoring old status reconnect for engagementId=$newEngagementId")
                                    return@collect
                                }

                                android.util.Log.d(
                                    "LIFECYCLE",
                                    "🔄 Ride status sync: restoring engagement with status $status"
                                )
                                Preferences.save(
                                    mContext,
                                    Preferences.LAST_ENGAGEMENT_DATA,
                                    lastEngagementData
                                )
                                rideStateManager.restoreFromEngagement(status)

                                // Re-sync socket engagement room
                                val engagementId = lastEngagementInfo.engagementId
                                if (engagementId != null) {
                                    MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()
                                        ?.setupDriverEtaSocket(engagementId)
                                }
                            } else {
                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                clearPendingFareUpdate()
                                rideStateManager.setPanel(com.inride.client.presentation.home.helper.HomeRidePanel.IDLE)
                            }
                        }
                    } else if (flag == 134) { // Ride completed, move to rating
                        val lastRide = body.lastRide
                        if (lastRide != null) {
                            val lastRideData = gson.toJson(lastRide)
                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, lastRideData)
                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                            clearPendingFareUpdate()

                            val intent = Intent(
                                mContext,
                                com.inride.client.presentation.rating.RatingScreenActivity::class.java
                            ).apply {
                                putExtra("LastRideJson", lastRideData)
                                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(intent)
                        }
                    } else if (flag == 401 || flag == 101) {
                        logoutUser()
                    }
                }
            }
        }
    }

    /**
     * Process city_address (HomeTabListModel) response.
     * Extracted from legacy ApiHelper.callHomeTabList() callback.
     */
    private fun processHomeTabListResponse(body: com.inride.client.domain.models.hometab.HomeTabListModel) {
        homeTabListModel!!.clear()
        binding!!.includeHomeInitial.tabs.removeAllTabs()
        binding!!.includeHomeInitial.tabsInside.removeAllTabs()
        homeTabListModel!!.addAll(body.data ?: emptyList())

        if (homeTabListModel != null && homeTabListModel!!.size > 0) {
            for (i in homeTabListModel!!.indices) {
                val mHomeTabInside =
                    homeTabListModel!![i]!!.list?.toMutableList() ?: mutableListOf()
                mHomeTabInside.removeAll {
                    it.addressName == getString(R.string.current_location) || it.addressName == "Set On Map"
                }

                // Add "Current Location" and "Set On Map" at the END of each tab list
                // Order: saved/recent/hospital items first, then current location, then set on map
                val mTabList = com.inride.client.domain.models.hometab.List()
                mTabList.addressName = getString(R.string.current_location)
                mTabList.addressDes = "Set your current location"
                mHomeTabInside.add(mTabList)

                val mTabList1 = com.inride.client.domain.models.hometab.List()
                mTabList1.addressName = "Set On Map"
                mTabList1.addressDes = "Set location on map"
                mHomeTabInside.add(mTabList1)

                homeTabListModel!![i]!!.list = mHomeTabInside
                logger.d("WhereToCompose: processHomeTabListResponse tab[$i] items=${mHomeTabInside.size}, names=${mHomeTabInside.map { it.addressName }}")
            }
        }

        // Refresh Compose UI tabs to include city_address result
        refreshWhereToTabs()

        val gson = GsonBuilder().create()
        val myJson = gson.toJson(homeTabListModel)
        Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, myJson)

        // Note: city_address cache is managed by HomePrefetchManager (raw response format).
        // Don't overwrite here since homeTabListModel is already processed (has "Current Location" items).

        @Suppress("DEPRECATION")
        val adapter1 = com.inride.client.presentation.adapters.ViewPager2Adapter(
            mContext,
            supportFragmentManager,
            androidx.fragment.app.FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
            homeTabListModel!!.size,
            homeTabListModel,
            "1",
            lifecycle
        )
        viewPagerAdapter = adapter1

        for (i in 0..<viewPagerAdapter!!.itemCount) {
            binding!!.includeHomeInitial.tabs.addTab(
                binding!!.includeHomeInitial.tabs.newTab().setText(homeTabListModel!![i]!!.typeName)
            )
        }

        binding!!.includeHomeInitial.tabs.tabGravity =
            com.google.android.material.tabs.TabLayout.GRAVITY_FILL
        binding!!.includeHomeInitial.viewPager.adapter = viewPagerAdapter

        @Suppress("DEPRECATION")
        val adapter2 = com.inride.client.presentation.adapters.ViewPager2Adapter(
            mContext,
            supportFragmentManager,
            androidx.fragment.app.FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
            homeTabListModel!!.size,
            homeTabListModel,
            "2",
            lifecycle
        )
        viewPagerAdapterInside = adapter2

        for (i in 0..<viewPagerAdapterInside!!.itemCount) {
            binding!!.includeHomeInitial.tabsInside.addTab(
                binding!!.includeHomeInitial.tabsInside.newTab()
                    .setText(homeTabListModel!![i]!!.typeName)
            )
        }
        binding!!.includeHomeInitial.tabsInside.tabGravity =
            com.google.android.material.tabs.TabLayout.GRAVITY_FILL
        binding!!.includeHomeInitial.viewPagerInside.adapter = viewPagerAdapterInside

        // Sync tab data to Compose Where-To UI
        refreshWhereToTabs()
    }

    /**
     * Process get_settings response. Extracted from legacy ApiHelper.callGetSetting().
     * Phase 1B: runs in background, non-blocking.
     */
    private fun processSettingsResponse(body: com.inride.client.domain.models.settingModel.SettingResponse) {
        try {
            if (body.flag == 200) {
                val gson2 = Gson()
                val encryptionUrls =
                    Preferences.get(mContext, Preferences.ENCRYPTION_URLS).orEmpty()
                if (encryptionUrls.contains("get_settings")) {
                    val decryptedData =
                        com.inride.client.core.util.EncryptionUtils.decrypt(body.encryptData ?: "")
                    if (!decryptedData.isNullOrEmpty()) {
                        val settingData = gson2.fromJson(
                            decryptedData,
                            com.inride.client.domain.models.settingModel.Data::class.java
                        )
                        body.data = settingData
                    }
                } else if (body.data == null && !body.encryptData.isNullOrEmpty()) {
                    // Fallback: server sent encrypted data but ENCRYPTION_URLS doesn't list get_settings
                    try {
                        val decryptedData = com.inride.client.core.util.EncryptionUtils.decrypt(
                            body.encryptData ?: ""
                        )
                        if (!decryptedData.isNullOrEmpty()) {
                            body.data = gson2.fromJson(
                                decryptedData,
                                com.inride.client.domain.models.settingModel.Data::class.java
                            )
                            logger.d("HomeActivity: processSettingsResponse fallback decryption succeeded")
                        }
                    } catch (e: Exception) {
                        logger.e(
                            "HomeActivity: processSettingsResponse fallback decryption failed",
                            e
                        )
                    }
                }
                logger.d("HomeActivity: processSettingsResponse - data=${body.data != null}, sideMenus=${body.data?.sideMenus?.size}")

                Preferences.save(mContext, Preferences.KEY_GOOGLE_MAP_KEY, body.data?.mapKey ?: "")
                regionImages = body.data?.regionImages?.toMutableList() ?: mutableListOf()

                var lastMessage: String? = ""
                var unReadMessageCount = ""
                if (body.data?.last_message != null) lastMessage = body.data?.last_message
                val unReadCount = body.data?.un_read_message_count
                if (unReadCount != null) unReadMessageCount = unReadCount

                Preferences.save(mContext, Preferences.LAST_MESSAGE, lastMessage ?: "")

                val sideMenus = body.data?.sideMenus
                if (sideMenus != null) {
                    sideDrawerHelper.setupMenuList(sideMenus, unReadMessageCount)
                }
                val curr = body.data?.cityData?.currency ?: ""
                Preferences.save(mContext, Preferences.CURRENCY, curr)
                mCurrency = curr
                Preferences.save(mContext, Preferences.SharingUrl, body.data?.sharingUrl ?: "")

                val gson = Gson()
                BiddingTextHelper.saveBiddingText(
                    context = mContext,
                    biddingText = body.data?.biddingText,
                    source = "get_settings",
                    locale = com.inride.client.core.util.LocaleHelper.getLanguage(mContext) ?: "en"
                )
                Preferences.save(
                    mContext,
                    Preferences.CANCELATION_REASON,
                    gson.toJson(body.data?.cancellation)
                )

                regionHourlyRate =
                    body.data?.cityHourlyRateList as? ArrayList<com.inride.client.domain.models.settingModel.CityHourlyRate?>?
                Preferences.save(
                    mContext,
                    Preferences.HOURLY_LIST,
                    GsonBuilder().create().toJson(body.data?.cityHourlyRateList)
                )

                if (body.data?.cityData != null) {
                    Preferences.save(
                        mContext,
                        Preferences.CusetomerSupportNumber,
                        body.data?.cityData?.customer_support_number ?: ""
                    )
                    Preferences.save(
                        mContext,
                        Preferences.Support_Chat,
                        body.data?.cityData?.whatApp_chat_number ?: ""
                    )
                }

                // Cache settings (Phase 2)
                ApiCacheManager.put(
                    mContext,
                    ApiCacheManager.KEY_SETTINGS_CACHE,
                    ApiCacheManager.KEY_SETTINGS_TIMESTAMP,
                    GsonBuilder().create().toJson(body)
                )
            }
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
    }

    /**
     * Process wallet balance response.
     * Phase 1B: runs in background, non-blocking.
     */
    private fun processWalletResponse(body: com.google.gson.JsonObject) {
        try {
            val jObj = org.json.JSONObject(Gson().toJson(body))
            val flag = jObj.getInt("flag")
            if (flag == com.inride.client.core.network.retrofit.ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                val data = jObj.getJSONObject("data")
                // Backend has returned both keys across environments:
                // - wallet_balance
                // - wallet_balace (legacy typo)
                val walletBalance = when {
                    data.has("wallet_balance") && !data.isNull("wallet_balance") ->
                        data.optString("wallet_balance", "0")

                    data.has("wallet_balace") && !data.isNull("wallet_balace") ->
                        data.optString("wallet_balace", "0")

                    else -> "0"
                }
                Preferences.save(mContext, Preferences.WALLET_BALANCE, walletBalance)
                logger.d("HomeVM: Wallet balance - $walletBalance")
                promoHelper.refreshBanners()
            }
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
    }

    /**
     * Build default API params (access_token, client_id, lat, lng + HomeUtil defaults).
     */
    fun buildDefaultParams(): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
        params["latitude"] = Preferences.get(mContext, Preferences.KEY_LATITUDE)
        params["longitude"] = Preferences.get(mContext, Preferences.KEY_LONGITUDE)
        com.inride.client.core.util.HomeUtil().putDefaultParams(params)
        return params
    }

    fun setupRecentLocationOnHome(
        mSavedAddress: MutableList<SavedAddress?>,
        mRecentUsed: MutableList<Recent?>
    ) {
        // Store API addresses for refreshWhereToTabs to use.
        // Deduplicate saved addresses by (lat, lng) — the API may return the same physical
        // location multiple times (e.g. user saved "Home" repeatedly). Keep only the first
        // occurrence so the list shows each distinct place exactly once.
        val seenLatLng = mutableSetOf<Pair<Double, Double>>()
        apiSavedAddresses = mSavedAddress.filterNotNull().filter { item ->
            val lat = item.lat ?: return@filter true   // keep if no lat (can't deduplicate)
            val lng = item.lng ?: return@filter true
            seenLatLng.add(Pair(lat, lng))             // add() returns false when already present
        }
        apiRecentAddresses = mRecentUsed.filterNotNull()

        Log.d(
            "SAVED_DEBUG",
            "setupRecentLocationOnHome: API savedAddress count = ${mSavedAddress.filterNotNull().size} → deduplicated to ${apiSavedAddresses.size}"
        )
        Log.d(
            "SAVED_DEBUG",
            "setupRecentLocationOnHome: API recentUsed count = ${apiRecentAddresses.size}"
        )
        logger.d("WhereToCompose: setupRecentLocationOnHome saved=${apiSavedAddresses.size}, recent=${apiRecentAddresses.size}")

        // Persist to cache (Phase 1A restoration)
        saveAddressCache()

        // Build/Refresh the tabs list in Compose UI
        refreshWhereToTabs()
    }

    /**
     * Persists current Saved and Recent API addresses to SharedPreferences.
     */
    private fun saveAddressCache() {
        val gson = Gson()
        Preferences.save(mContext, "KEY_API_SAVED_ADDRESSES", gson.toJson(apiSavedAddresses))
        Preferences.save(mContext, "KEY_API_RECENT_ADDRESSES", gson.toJson(apiRecentAddresses))
        Log.d(
            "SAVED_DEBUG",
            "saveAddressCache: Saved ${apiSavedAddresses.size} addresses to KEY_API_SAVED_ADDRESSES"
        )
    }

    /**
     * Adds a newly searched address to the top of the Recent list.
     */
    fun prependRecentAddress(address: String, lat: Double, lng: Double, placeId: String = "") {
        val newRecent = Recent().apply {
            this.addr = address
            this.instr = if (address.contains(",")) address.split(",")[0] else address
            this.lat = lat
            this.lng = lng
            this.googlePlaceId = placeId
            this.type = "RECENT"
        }

        val currentList = apiRecentAddresses.toMutableList()
        // Remove existing to avoid duplicates, then add at top
        currentList.removeAll { (it.lat == lat && it.lng == lng) || it.addr == address }
        currentList.add(0, newRecent)

        if (currentList.size > 10) {
            currentList.removeAt(currentList.size - 1)
        }

        apiRecentAddresses = currentList
        saveAddressCache()
        refreshWhereToTabs()
    }

    /**
     * Adds a newly saved address to the top of the Saved list.
     */
    fun prependSavedAddress(saved: SavedAddress) {
        val currentList = apiSavedAddresses.toMutableList()
        // Remove existing to avoid duplicates, then add at top
        currentList.removeAll { (it.lat == saved.lat && it.lng == saved.lng) || it.id == saved.id }
        currentList.add(0, saved)

        apiSavedAddresses = currentList
        saveAddressCache()
        refreshWhereToTabs()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onAddressUpdateEvent(event: AddressUpdateEvent) {
        logger.d("onAddressUpdateEvent: type=${event.type}")
        if (event.type == "SAVED" && event.savedAddress != null) {
            prependSavedAddress(event.savedAddress)
        } else if (event.type == "RECENT" && event.recent != null) {
            val r = event.recent
            prependRecentAddress(r.addr ?: "", r.lat ?: 0.0, r.lng ?: 0.0, r.googlePlaceId ?: "")
        } else if (event.type == "REFRESH") {
            reloadHomeTabListFromCache()
            reloadApiAddressesFromCache()
            refreshWhereToTabs()
            callHomeTabList()
        }
    }

    fun callHomeTabList() {
        apiHelper.callHomeTabList()
    }

    /**
     * Phase 1B + Phase 4: Background prefetch — settings + wallet + near-me region fare.
     * Replaces sequential callGetSetting() + fetchWalletBalance().
     * All three fire in parallel, UI updates asynchronously.
     */
    fun callGetSetting() {
        val params = buildDefaultParams()
        val walletParams = HashMap<String, String>().apply {
            put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
            put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE))
            put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE))
            com.inride.client.core.util.HomeUtil().putDefaultParams(this)
        }

        // Phase 2B: If settings are cached (from HomePrefetchManager or previous call),
        // use cached data and fetch only wallet from network.
        // Region fare is fetched by callApiWhereToNearMe startup path (single source).
        val cachedSettings = ApiCacheManager.get(
            mContext,
            ApiCacheManager.KEY_SETTINGS_CACHE,
            ApiCacheManager.KEY_SETTINGS_TIMESTAMP,
            ApiCacheManager.TTL_1_HOUR
        )
        if (cachedSettings != null) {
            try {
                val cached = Gson().fromJson(
                    cachedSettings,
                    com.inride.client.domain.models.settingModel.SettingResponse::class.java
                )
                processSettingsResponse(cached)
                logger.d("HomeActivity: Phase 2B - Using cached settings, fetching wallet only")
                homeViewModel.fetchWalletOnly(walletParams)
                return
            } catch (e: Exception) {
                logger.e("HomeActivity: Cache parse error, falling back to full fetch", e)
            }
        }

        // No valid cache — fetch settings + wallet from network
        // Region fare remains in callApiWhereToNearMe path.
        homeViewModel.prefetchSettingsAndWallet(params, walletParams)
    }

    fun logoutUser() {
        userDataHelper.logoutUser()
    }

    fun setSourceTextFromAdapter(source: String?, sourceType: String) {
        // Hide search results after selection
        binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE
        whereToState = whereToState.copy(
            isSearching = false,
            sourceSearchResults = emptyList(),
            destinationSearchResults = emptyList(),
            sourceHasTyped = false,
            destinationHasTyped = false,
            isStartSearchActive = false,
            isDestinationSearchActive = false,
            isStartSearchInProgress = false,
            isDestinationSearchInProgress = false
        )

        if (sourceType == "source") {
            logger.e("setLocation: 3")
            binding!!.includeHomeInitial.editTextSearchInitial.setText(source)
            // Update Compose state
            whereToState = whereToState.copy(sourceText = source ?: "")
            currentEditFocus = true  // Switch focus to destination
            binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
        } else {
            binding!!.includeHomeInitial.editTextSearchDestInitial.setText(source)
            // Update Compose state
            whereToState = whereToState.copy(destinationText = source ?: "")
            Utils.hideKeyboard(this@HomeActivity)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == 2022) {
            val latitude = data!!.getDoubleExtra(
                "sourceLatitude",
                Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
            )
            val longitude = data!!.getDoubleExtra(
                "sourceLongitude",
                Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            )
            val fullAddress = data.getStringExtra("fullAddress")

            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "find_driver_received_updated_destination - lat: $latitude, lng: $longitude"
            )

            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latitude.toString() + "")
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, longitude.toString() + "")
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, fullAddress + "")
            logger.e("setLocation: 4")
            binding!!.includeHomeInitial.editTextSearchInitial.setText(fullAddress)
            // Sync Compose state after Set On Map returns
            whereToState = whereToState.copy(sourceText = fullAddress ?: "")
            binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
        } else if (resultCode != 0 && requestCode == 1001) {
            val msg = data!!.getStringExtra("msg") ?: ""
            AppToast.showComposeToast(
                activity = this@HomeActivity,
                message = msg,
                backgroundColor = InRideColors.DarkBlue,
                showInCenter = true
            )
        } else if (resultCode != 0 && requestCode == 1011) {
            paymentPrereference = data!!.getStringExtra("paymentPreference")
            Preferences.save(
                mContext,
                Preferences.KEY_PAYMENT_PREFERENCE,
                paymentPrereference ?: ""
            )
            updatePaymentState()
            if (paymentPrereference == "1") {
                binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text =
                    getString(R.string.cash_payment)
            } else {
                binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text =
                    getString(R.string.wallet_payment)
            }
        } else if (resultCode == RESULT_OK &&
            requestCode == com.inride.client.presentation.arriving.helper.EditDestinationHelper.PLACE_PICKER_REQUEST_CODE
        ) {
            // User picked a drop location via the map picker launched from Edit Destination popup.
            val fullAddress = data?.getStringExtra("fullAddress") ?: ""
            val dropLat = data?.getDoubleExtra("sourceLatitude", 0.0) ?: 0.0
            val dropLng = data?.getDoubleExtra("sourceLongitude", 0.0) ?: 0.0
            editDestinationHelper.handlePlacePickerResult(fullAddress, dropLat, dropLng)
        }
    }

    override fun onBackPressed() {
        if (backButtonHelper.handleBackPressedWithResult()) {
            super.onBackPressed()
        }
    }


    fun filterReverseGeoCodeData(fromOnResume: Boolean, isFromSetOnMap: Boolean) {
        openStreetGeoCodeHelper.filterReverseGeoCodeData(fromOnResume, isFromSetOnMap)
    }

    fun showLocation(isApiCall: Boolean) {
        mapHelper.showLocation(isApiCall)
    }

    /**
     * Centralized recenter logic with state detection (Requirement Task 6).
     * Branches between Home Idle (current location) and Find Driver (route fitting).
     */
    fun triggerMapRecenter(reason: String = "Manual") {
        logger.d("recenter_state_detected: reason=$reason, mMap=${if (mMap == null) "NULL" else "Ready"}")

        if (mMap == null) {
            logger.d("recenter_skipped_reason: Map not ready")
            return
        }

        // 1. Detect Active Ride State
        if (isSingleMapRidePanelActive()) {
            logger.d("recenter_mode_active_ride")
            recenterActiveRideMap()
            return
        }

        // 2. Detect Find Driver / Route Preview State
        val isFindDriverActive =
            binding?.includeFindDriver?.relativeFindDriver?.visibility == View.VISIBLE || isFromDriver

        if (isFindDriverActive) {
            logger.d("recenter_mode_find_driver_route: reason=$reason")

            if (openFindDriverFrom == "EDIT_DONE") {
                val polyCount = pathToDropLocationPolyline?.points?.size ?: 0
                logger.i("FIND_DRIVER_MAP_RECENTER_FROM_EDIT_DONE: pickupName='${selectedSourceLocation?.address}', pickupLatLng=(${selectedSourceLocation?.lat},${selectedSourceLocation?.lng}), destinationName='${selectedDestinationLocation?.address}', destinationLatLng=(${selectedDestinationLocation?.lat},${selectedDestinationLocation?.lng}), polylinePointsCount=$polyCount")
            }

            // Delegate to MapHelper which includes polyline points and handles dynamic padding
            mapHelper.updateFindDriverCameraBounds(reason)
            return
        } else {
            // 3. Home Idle State
            logger.d("recenter_mode_home_idle")
            logger.d("home_recenter_triggered")
            executeHomeRecenter()
        }
    }

    /**
     * Executes recenter logic for Home idle state (Requirement Task 8).
     * Calculates visible map area between top toolbar and bottom sheet top.
     */
    private fun executeHomeRecenter() {
        val binding = binding ?: return
        if (mMap == null) return

        logger.d("home_recenter_waiting_for_stable_bottom_sheet")

        // Use root.post to wait for the next layout frame
        binding.root.post {
            val bottomSheet = binding.includeHomeInitial.slidingLayoutInital
            val toolbar = binding.rrBlurToolbar

            // Measure current frame
            val initialTop = bottomSheet.top
            logger.d("home_bottom_sheet_layout_frame: first_frame_top=$initialTop")

            // Wait one more frame to ensure stability
            bottomSheet.postDelayed({
                val stableTop = bottomSheet.top
                val sheetHeight = bottomSheet.height

                logger.d("home_bottom_sheet_layout_frame: stable_frame_top=$stableTop")
                logger.d("home_bottom_sheet_top: $stableTop")
                logger.d("home_bottom_sheet_height: $sheetHeight")

                if (stableTop <= 0 || sheetHeight <= 0) {
                    logger.d("home_recenter_skipped_reason: bottom sheet not laid out")
                    return@postDelayed
                }

                logger.d("home_layout_stable")

                // Calculate visible area
                val safeMargin = (16 * resources.displayMetrics.density).toInt()
                val visibleTop = toolbar.height + safeMargin
                val visibleBottom = stableTop - safeMargin
                val visibleCenterY = (visibleTop + visibleBottom) / 2

                logger.d("home_visible_top: $visibleTop")
                logger.d("home_visible_bottom: $visibleBottom")
                logger.d("home_visible_center_y: $visibleCenterY")

                // Apply padding to center the map content in the visible area
                // Left/Right: 80px, Top: toolbar.height, Bottom: ScreenHeight - stableTop
                val topPadding = toolbar.height
                val bottomPadding = screenHeight - stableTop

                logger.d("HOME_MAP_RECENTER: applying_home_padding - top=$topPadding, bottom=$bottomPadding")
                mMap!!.setPadding(80, topPadding, 80, bottomPadding)

                val zoomBefore = mMap!!.cameraPosition.zoom
                logger.d("camera_zoom_before: $zoomBefore")

                showCurrentLocationAndCenter()

                logger.d("home_recenter_success")

                Handler(Looper.getMainLooper()).postDelayed({
                    logger.d("camera_zoom_after: ${mMap?.cameraPosition?.zoom}")
                }, 1200)
            }, 100) // Small delay to catch any ongoing sheet animation
        }
    }

    /**
     * Calculates the bottom margin required for map overlays (recenter, google logo)
     * to stay above the current blocking UI (bottom sheet + promo banner).
     */
    private fun calculateCurrentOverlayMargin(): Int {
        val binding = binding ?: return 0
        var blockingHeight = 0

        val rootLocation = IntArray(2)
        binding.root.getLocationOnScreen(rootLocation)
        val rootBottomOnScreen = rootLocation[1] + binding.root.height

        // Find Driver mode active
        if (binding.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE) {
            val floatingOverlays = binding.includeFindDriver.llFloatingOverlays
            val location = IntArray(2)
            floatingOverlays.getLocationOnScreen(location)
            val overlaysTopOnScreen = location[1]

            // Use the top of the floating overlays (promo banner etc.) relative to root bottom
            if (overlaysTopOnScreen > 0 && overlaysTopOnScreen < rootBottomOnScreen) {
                blockingHeight = (rootBottomOnScreen - overlaysTopOnScreen).coerceAtLeast(0)
            } else {
                // Fallback to bottom sheet top
                val bottomSheet = binding.includeFindDriver.slidingLayoutConfirm
                bottomSheet.getLocationOnScreen(location)
                val sheetTopOnScreen = location[1]
                if (sheetTopOnScreen > 0 && sheetTopOnScreen < rootBottomOnScreen) {
                    blockingHeight = (rootBottomOnScreen - sheetTopOnScreen).coerceAtLeast(0)
                }
            }
        } else if (binding.includeHomeInitial.whereToLayout.visibility == View.VISIBLE) {
            // IDLE state - handle Home Initial bottom sheet (Where To card)
            val initialSheet = binding.includeHomeInitial.slidingLayoutInital
            if (initialSheet.visibility == View.VISIBLE) {
                val location = IntArray(2)
                initialSheet.getLocationOnScreen(location)
                val sheetTopOnScreen = location[1]
                if (sheetTopOnScreen > 0 && sheetTopOnScreen < rootBottomOnScreen) {
                    var sheetVisibleHeight = (rootBottomOnScreen - sheetTopOnScreen).coerceAtLeast(0)
                    val cashbackView = binding.includeHomeInitial.composeHomeInitialChasingPromoBanner
                    if (cashbackView.visibility == View.VISIBLE) {
                        val dp = resources.displayMetrics.density
                        val cashbackHeight = if (cashbackView.height > 0) cashbackView.height else (70 * dp).toInt()
                        sheetVisibleHeight += cashbackHeight
                    }
                    blockingHeight = sheetVisibleHeight
                }
            }
        }
        return blockingHeight
    }

    /**
     * Dynamically updates the position of map overlays to ensure they are visible
     * and correctly layered above the bottom UI components.
     */
    fun updateMapOverlayPositions() {
        val binding = binding ?: return

        val blockingHeight = calculateCurrentOverlayMargin()
        val promoHeight =
            if (promoBannerState.isVisible) binding.includeFindDriver.composePromoBanner.height else 0

        val dp = resources.displayMetrics.density
        val safetyMargin = (16 * dp).toInt() // Increased safety margin to avoid overlap
        val totalMargin = blockingHeight + safetyMargin

        logger.d("HOME_OVERLAY_LAYOUT: find_driver_overlay_layout_updated - promo_bar_height=$promoHeight, bottom_sheet_visible_height=$blockingHeight, total_margin=$totalMargin")

        // Update Recentering Icon
        val params =
            binding.includeMapIcon.imgCurrentLocation.layoutParams as? RelativeLayout.LayoutParams
        if (params != null) {
            params.bottomMargin = totalMargin
            binding.includeMapIcon.imgCurrentLocation.layoutParams = params
            logger.d("HOME_OVERLAY_LAYOUT: recenter_position_updated - bottom_margin=$totalMargin")
        }

        // Hide XML Google Logo - we rely on mMap.setPadding to move the native logo correctly
        binding.includeMapIcon.googleLogo.visibility = View.GONE

        // Update Map Padding for native Google Logo visibility
        if (mMap != null && (binding.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE || isFromDriver)) {
            val top = (screenHeight / 100.0f).toInt() * 11
            // Use totalMargin (which is above promo bar) for the native logo padding
            mMap!!.setPadding(80, top, 80, totalMargin)
            logger.d("HOME_OVERLAY_LAYOUT: map_padding_updated - bottom_padding=$totalMargin")
        }

        logger.d("HOME_OVERLAY_LAYOUT: google_logo_xml_hidden_to_avoid_duplication")
    }

    private fun isChasingPromoAvailable(): Boolean {
        if (isScheduleON) return false
        val json = com.inride.client.core.common.Preferences.get(mContext, com.inride.client.core.common.Preferences.KEY_CHASING_PROMOTION)
        if (json.isNullOrBlank()) return false
        try {
            val type = object : com.google.gson.reflect.TypeToken<kotlin.collections.List<com.inride.client.domain.models.verifyOTP.ChasingPromotion>>() {}.type
            val tiers: kotlin.collections.List<com.inride.client.domain.models.verifyOTP.ChasingPromotion> = com.google.gson.GsonBuilder().create().fromJson(json, type) ?: emptyList()
            return tiers.isNotEmpty()
        } catch (e: Exception) {
            return false
        }
    }

    fun updateWhereToCashbackLayout(reason: String) {
        if (isUpdatingCashbackLayout) return
        val binding = binding ?: return
        isUpdatingCashbackLayout = true
        try {
            // 1. Check visibility states
            val initialSheet = binding.includeHomeInitial.slidingLayoutInital
            val isBottomSheetVisible = initialSheet.visibility == View.VISIBLE
            val isExpanded = behaviorInitial?.state == com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
            
            // Set Destination screen is open when bottom sheet is expanded or sliding up
            val isSetDestinationVisible = if (reason == "SET_DESTINATION_OPEN") true else (isExpanded || whereToState.slideOffset > 0.05f)
            val isWhereToVisible = if (reason == "SET_DESTINATION_OPEN") false else (isBottomSheetVisible && !isSetDestinationVisible)
            
            // Check if cashback/promo data is available using PromoHelper without side effects
            val cashbackAvailable = isChasingPromoAvailable()
            
            // Find Driver screen visible
            val isFindDriverVisible = binding.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE
            // Ride panel visible
            val isRidePanelVisible = binding.composeRidePanel.visibility == View.VISIBLE
            // Place picker visible
            val isPlacePickerVisible = placePickerState.isVisible || binding.composePlacePicker.visibility == View.VISIBLE
            
            // 3. Visibility rules
            val shouldShowCashbackStrip = isWhereToVisible && cashbackAvailable && isBottomSheetVisible && 
                    !isFindDriverVisible && !isRidePanelVisible && !isPlacePickerVisible && 
                    rideStateManager.currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.IDLE
            
            val cashbackView = binding.includeHomeInitial.composeHomeInitialChasingPromoBanner
            val newVisibility = if (shouldShowCashbackStrip) View.VISIBLE else View.GONE
            
            if (cashbackView.visibility != newVisibility) {
                cashbackView.visibility = newVisibility
            }
            
            // 4. Update location button and map overlay margins
            updateMapOverlayPositions()
            
            // 5. Output logs
            val dp = resources.displayMetrics.density
            val stripHeight = if (shouldShowCashbackStrip) {
                if (cashbackView.height > 0) cashbackView.height else (70 * dp).toInt()
            } else {
                0
            }
            
            when (reason) {
                "BOTTOM_SHEET_SLIDE" -> {
                    val location = IntArray(2)
                    initialSheet.getLocationOnScreen(location)
                    val sheetTopOnScreen = location[1]
                    android.util.Log.d("WHERE_TO_CASHBACK_LAYOUT", 
                        "reason=BOTTOM_SHEET_SLIDE " +
                        "bottom_sheet_top=$sheetTopOnScreen " +
                        "cashback_strip_height=$stripHeight " +
                        "current_location_margin_updated=true " +
                        "overlap_prevented=true"
                    )
                }
                "SET_DESTINATION_OPEN" -> {
                    android.util.Log.d("WHERE_TO_CASHBACK_LAYOUT",
                        "reason=SET_DESTINATION_OPEN " +
                        "where_to_visible=false " +
                        "set_destination_visible=true " +
                        "cashback_strip_visible=false"
                    )
                }
                else -> {
                    android.util.Log.d("WHERE_TO_CASHBACK_LAYOUT",
                        "reason=$reason " +
                        "where_to_visible=$isWhereToVisible " +
                        "set_destination_visible=$isSetDestinationVisible " +
                        "cashback_available=$cashbackAvailable " +
                        "cashback_strip_visible=$shouldShowCashbackStrip " +
                        "attached_to_bottom_sheet=true " +
                        "current_location_repositioned=true"
                    )
                }
            }
            
            // Request layout update to apply changes
            binding.root.requestLayout()
        } finally {
            isUpdatingCashbackLayout = false
        }
    }

    /**
     * Automatically recenters the map on current location if the app is in an idle state.
     * This is intended to run once per HomeActivity initial load.
     */
    private var autoRecenterAttempts = 0
    private val MAX_RECENTER_ATTEMPTS = 3

    /**
     * Automatically recenters the map on current location if the app is in an idle state.
     * This is intended to run once per HomeActivity initial load after layout is stable (Requirement Task 7).
     */
    private fun performAutoRecenter() {
        if (hasAutoRecentered) {
            logger.d("home_auto_recenter_skipped_reason: Already succeeded")
            return
        }

        autoRecenterAttempts++
        logger.d("home_auto_recenter_attempt: #$autoRecenterAttempts")

        val binding = binding
        if (binding == null) {
            logger.d("home_auto_recenter_skipped_reason: Binding is null")
            return
        }

        logger.d("home_auto_recenter_waiting_for_layout")

        binding.root.post {
            // 1. Check Map Readiness
            if (mMap == null) {
                logger.d("home_auto_recenter_skipped_reason: Map not ready")
                retryAutoRecenter()
                return@post
            }
            logger.d("home_map_ready")

            // 2. Check Location Readiness
            val lastLoc = Preferences.get(mContext, Preferences.KEY_LATITUDE)
            if (lastLoc.isEmpty() || lastLoc == "0.0") {
                logger.d("home_auto_recenter_skipped_reason: Location not available yet")
                retryAutoRecenter()
                return@post
            }
            logger.d("home_location_ready")

            // 3. Check UI Measurements
            val sheetHeight = binding.includeHomeInitial.slidingLayoutInital.height
            if (sheetHeight <= 0) {
                logger.d("home_auto_recenter_skipped_reason: Layout not measured")
                retryAutoRecenter()
                return@post
            }
            logger.d("home_bottom_sheet_measured: height=$sheetHeight")
            logger.d("home_top_overlay_measured: toolbar_visible=${binding.rrBlurToolbar.visibility == View.VISIBLE}")

            // 4. Validate State (Must be Home Idle)
            val isFindDriverActive =
                binding.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE || isFromDriver
            if (isFindDriverActive || isSingleMapRidePanelActive()) {
                logger.d("home_auto_recenter_skipped_reason: Not in Home Idle state")
                return@post
            }

            // 5. Calculate and Execute
            logger.d("home_visible_map_area_calculated: full_screen_mode")

            val zoomBefore = mMap!!.cameraPosition.zoom
            logger.d("camera_zoom_before: $zoomBefore")

            // Re-use the existing state-aware trigger
            triggerMapRecenter("AutoInitialSuccess")

            hasAutoRecentered = true
            logger.d("home_auto_recenter_success")

            Handler(Looper.getMainLooper()).postDelayed({
                logger.d("camera_zoom_after: ${mMap?.cameraPosition?.zoom}")
            }, 1200)
        }
    }

    private fun retryAutoRecenter() {
        if (autoRecenterAttempts < MAX_RECENTER_ATTEMPTS) {
            logger.d("home_auto_recenter_retry: #$autoRecenterAttempts")
            Handler(Looper.getMainLooper()).postDelayed({
                performAutoRecenter()
            }, 1500) // Progressive delay for retries
        } else {
            logger.d("home_auto_recenter_skipped_reason: Max retries exhausted")
        }
    }

    fun showCurrentLocationAndCenter() {
        mapHelper.showCurrentLocationAndCenter()
    }

    override fun onLocationChanged(location: Location) {
        locationDataHelper.onLocationChanged(location)
    }

    override fun onGpsStatusChanged(event: Int) {
    }


    override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
        sideDrawerHelper.onDrawerSlide(drawerView, slideOffset)
    }

    override fun onDrawerOpened(drawerView: View) {
        sideDrawerHelper.onDrawerOpened(drawerView)
    }

    override fun onDrawerClosed(drawerView: View) {
        sideDrawerHelper.onDrawerClosed(drawerView)
    }

    override fun onDrawerStateChanged(newState: Int) {
        sideDrawerHelper.onDrawerStateChanged(newState)
    }

    public override fun onStart() {
        super.onStart()
        // EventBus is now registered in onCreate / unregistered in onDestroy.
        startDriverLookupPolling()
        val blackListApi = Preferences.get(mContext, Preferences.KEY_BLACKLIST_API)
        if (blackListApi.contains("isIn_ride")) {
            checkDriveStatusTimerStart()
        }
    }

    /**
     * Centralized method to hide all Home screen specific UI containers.
     * Called when transitioning to Find Driver, Active Ride, or other overlay screens.
     */
    fun hideHomeUiForFindDriver() {
        logger.i("UI_FIX: hideHomeUiForFindDriver called")
        binding?.includeHomeInitial?.whereToLayout?.visibility = View.GONE
        binding?.includeHomeInitial?.slidingLayoutInital?.visibility = View.GONE
        composeHomeInitial?.visibility = View.GONE

        // Hide hamburger and home toolbar ONLY when transitioning to FindDriver
        // to prevent overlapping with the FindDriver's own address/toolbar.
        menuImgView?.visibility = View.GONE
        binding?.rrBlurToolbar?.visibility = View.GONE

        // Hide map icons that belong to home
        binding?.includeMapIcon?.imgCurrentLocation?.visibility = View.GONE

        // Suppress any pending home animations
        behaviorInitial?.state = BottomSheetBehavior.STATE_HIDDEN
    }

    /**
     * Restores Home screen UI components after exiting Find Driver or other screens.
     */
    fun showHomeUiAfterFindDriver() {
        logger.i("UI_FIX: showHomeUiAfterFindDriver called")
        isFromDriver = false

        // Reset flags
        isBackFromVehicleListing = false
        openFindDriverFrom = ""

        // Restore primary containers
        binding?.includeHomeInitial?.whereToLayout?.visibility = View.VISIBLE
        binding?.includeHomeInitial?.slidingLayoutInital?.visibility = View.VISIBLE

        // Show map icons belonging to home
        updateNativeRecenterVisibility(true)

        // Sync toolbar and hamburger visibility based on current state
        updateHamburgerVisibilityForCurrentScreen()

        // Trigger Compose render for the WhereTo card
        showComposeWhereToSheet(true)
    }


    public override fun onStop() {
        super.onStop()

        if (isHomeLocationUpdatesActive) {
            homeLocationCallback?.let { fusedLocationClient?.removeLocationUpdates(it) }
            isHomeLocationUpdatesActive = false
        }
        cancelFindDriverETATime()
        // Clear typeface cache to avoid holding a stale Context reference after Activity stops.
        MapHelper.clearTypefaceCache()
        // Release cached car bitmap/descriptor to avoid memory leak across restarts.
        com.inride.client.domain.models.driveNearby.MapUtils.clearCarCache()
    }

    override fun onDestroy() {
        stopMapRippleAnimation()
        cameraDebounceHandler.removeCallbacks(cameraDebounceRunnable)
        super.onDestroy()
        // Unregister EventBus here (paired with onCreate) to guarantee exactly one
        // register/unregister per activity instance and prevent memory leaks.
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        // Cancel the marker watcher coroutine if still running.
        stopMarkerWatcher()
        // Release cached marker bitmaps (ETA labels, vector icons, schedule markers).
        MarkerHelper.clearCaches()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onSocketConnectionStatus(event: SocketConnectionStatusEvent) {
        socketDebugOverlay?.updateStatus(event)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: CustomerRequestSocket) {
        notificationHelper.handleSocketEvent(data)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: com.inride.client.core.fcm.FCMEvent) {
        val data = event.data
        android.util.Log.d("PUSH_EVENT_TRACE", "onEvent FCMEvent data: $data")
        if (data != null) {
            val message =
                data[com.inride.client.core.fcm.NotificationConstant.KEY_MESSAGE].toString()
            try {
                val jObj = org.json.JSONObject(message)
                val flag = jObj.optInt(com.inride.client.core.fcm.NotificationConstant.KEY_FLAG)

                if (flag == com.inride.client.core.common.PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() || flag == 20 || flag == 402 || flag == 328) {
                    val cancelMsg = jObj.optString("message", getString(R.string.driver_cancelled_ride))
                    val engagementId = jObj.optString("engagement_id", "")
                    val userRealloc = if (flag == com.inride.client.core.common.PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() || flag == 7) 0 else jObj.optInt("user_reallocation", if (flag == 402 || flag == 328) 1 else 0)
                    val rebookedAfterCancelVal = (flag == 328) || (jObj.optInt("rebooked_after_cancel", 0) == 1)
                    
                    // session_started is NOT read from push payload.
                    // handleDriverCancelledRide will trigger API call to get the real value.
                    handleDriverCancelledRide(
                        message = cancelMsg,
                        engagementId = engagementId,
                        source = "PUSH_MAP_EVENT",
                        userReallocation = userRealloc,
                        flag = flag,
                        rebookedAfterCancel = rebookedAfterCancelVal
                    )
                    return
                }

                // Delegate to ViewModel for state updates
                val dataMap = mutableMapOf<String, Any>()
                jObj.keys().forEach { key -> dataMap[key] = jObj.get(key) }
                arrivingViewModel.handlePushEvent(flag, dataMap)

                // Activity-specific side effects that aren't fully in ViewModel yet
                when (flag) {
                    PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal(),
                    PushFlags.DRIVER_ARRIVED.getOrdinal(),
                    PushFlags.RIDE_STARTED.getOrdinal(),
                    PushFlags.RIDE_ENDED.getOrdinal(),
                    PushFlags.UPDATE_FARE_REQUEST.getOrdinal(),
                    PushFlags.WALLET_BALANCE_UPDATE.getOrdinal(),
                    PushFlags.CHAT_MSG.getOrdinal(),
                    PushFlags.CHAT_MESSAGE.getOrdinal(),
                    PushFlags.Nitifi.getOrdinal(),
                    304 -> {
                        if (flag == PushFlags.DRIVER_ARRIVED.getOrdinal()) {
                            // Mark arrival time locally if not already set
                            if (Preferences.get(this@HomeActivity, Preferences.RIDE_ARRIVED_TIME)
                                    .isEmpty()
                            ) {
                                val sdf = java.text.SimpleDateFormat(
                                    "yyyy-MM-dd HH:mm:ss",
                                    java.util.Locale.ENGLISH
                                )
                                val nowStr = sdf.format(java.util.Date())
                                Preferences.save(
                                    this@HomeActivity,
                                    Preferences.RIDE_ARRIVED_TIME,
                                    nowStr
                                )
                                logger.d("onEvent: Saved local arrival time via socket/push: $nowStr")
                            }
                        }
                        com.inride.client.core.fcm.GCMIntentService.startRing(this@HomeActivity, 1)

                        // Ensure foreground notification is displayed for chat and wallet updates
                        if (flag == PushFlags.CHAT_MSG.getOrdinal() || flag == PushFlags.WALLET_BALANCE_UPDATE.getOrdinal() || flag == PushFlags.Nitifi.getOrdinal() || flag == 304) {
                            val title = jObj.optString(
                                com.inride.client.core.fcm.NotificationConstant.KEY_TITLE,
                                resources.getString(R.string.app_name)
                            )
                            var msg = jObj.optString(
                                com.inride.client.core.fcm.NotificationConstant.KEY_MESSAGE,
                                ""
                            )

                            // UI_FIX: Extract text from JSON if the message is stringified (common for chat flag 21)
                            try {
                                if (msg.trim().startsWith("{")) {
                                    val inner = org.json.JSONObject(msg)
                                    val msgNode =
                                        if (inner.has("msg")) inner.optJSONObject("msg") else inner
                                    if (msgNode != null && msgNode.has("message")) {
                                        msg = msgNode.optString("message")
                                    }
                                }
                            } catch (e: Exception) {
                            }

                            if (flag != 304) {
                                notificationHelper.displayNotification(this, title, msg, flag, jObj)
                            }

                            // FARE_POPUP: Trigger fare update dialog for flag 304
                            if (flag == 304) {
                                val fare = jObj.optString("fare", "")
                                if (fare.isNotEmpty()) {
                                    arrivingViewModel.triggerFareUpdateDialog(fare)
                                }
                            }
                        }

                        if (flag == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal()) {
                            val title = jObj.optString(
                                com.inride.client.core.fcm.NotificationConstant.KEY_TITLE,
                                resources.getString(R.string.app_name)
                            )
                            notificationHelper.displayNotification(
                                this,
                                title,
                                jObj.optString(com.inride.client.core.fcm.NotificationConstant.KEY_MESSAGE),
                                flag,
                                jObj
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
    fun onEvent(data: com.inride.client.core.network.socket.CustomerArrivedSocket) {
        android.util.Log.d(
            "SOCKET_TRACE",
            "📥 SOCKET_TRACE: get_driver_eta_response received on 5013 msg=${data.message.take(200)}"
        )
        logger.d("onEvent CustomerArrivedSocket: ${data.message}")
        try {
            val jObj = org.json.JSONObject(data.message)
            val flag = jObj.optInt(com.inride.client.core.fcm.NotificationConstant.KEY_FLAG, 0)

            // Short-circuit cancel flow
            if (flag == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() || flag == 20 || flag == 402 || flag == 328) {
                val cancelMsg = jObj.optString("message", getString(R.string.driver_cancelled_ride))
                val engagementId = try {
                    val dataObj = jObj.optJSONObject("data")
                    dataObj?.optString("engagement_id", "") ?: jObj.optString("engagement_id", "")
                } catch (e: Exception) { "" }
                val userRealloc = if (flag == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() || flag == 7) 0 else jObj.optInt("user_reallocation", if (flag == 402 || flag == 328) 1 else 0)
                val rebookedAfterCancelVal = (flag == 328) || (jObj.optInt("rebooked_after_cancel", 0) == 1)

                // session_started is NOT read from socket payload.
                // handleDriverCancelledRide will trigger API call to get the real value.
                handleDriverCancelledRide(
                    message = cancelMsg,
                    engagementId = engagementId,
                    source = "SOCKET",
                    userReallocation = userRealloc,
                    flag = flag,
                    rebookedAfterCancel = rebookedAfterCancelVal
                )
                return
            }

            // 1. Centralized parsing via ViewModel
            val jsonObject = com.google.gson.JsonParser.parseString(data.message).asJsonObject
            val driverLat = try {
                jsonObject.getAsJsonObject("data")?.get("start_latitude")?.asDouble
                    ?: jsonObject.get("start_latitude")?.asDouble
            } catch (e: Exception) {
                null
            }
            val driverLng = try {
                jsonObject.getAsJsonObject("data")?.get("start_longitude")?.asDouble
                    ?: jsonObject.get("start_longitude")?.asDouble
            } catch (e: Exception) {
                null
            }
            android.util.Log.d(
                "SOCKET_TRACE",
                "SOCKET_TRACE: parsed driver location lat=$driverLat lng=$driverLng flag=$flag"
            )
            arrivingViewModel.parseEtaResponse(jsonObject, isFromSocket = true)

            // 2. Delegate to ViewModel for state/navigation updates
            val dataMap = mutableMapOf<String, Any>()
            jObj.keys().forEach { key -> dataMap[key] = jObj.get(key) }
            arrivingViewModel.handlePushEvent(flag, dataMap)

            // Legacy flag handling
            if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
            ) {
                Utils.logoutUser(mContext, this@HomeActivity)
            } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                // somethingWentWrongDialog()
            }
            if (PushFlags.DRIVER_ARRIVED.getOrdinal() == flag) {
                // Mark arrival time locally if not already set
                if (Preferences.get(this@HomeActivity, Preferences.RIDE_ARRIVED_TIME).isEmpty()) {
                    val sdf =
                        java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ENGLISH)
                    val nowStr = sdf.format(java.util.Date())
                    Preferences.save(this@HomeActivity, Preferences.RIDE_ARRIVED_TIME, nowStr)
                    logger.d("onEvent CustomerArrivedSocket: Saved local arrival time: $nowStr")
                }
                com.inride.client.core.fcm.GCMIntentService.startRing(this@HomeActivity, 1)
            }
            if (PushFlags.RIDE_STARTED.getOrdinal() == flag) {
                com.inride.client.core.fcm.GCMIntentService.startRing(this@HomeActivity, 1)
            }
            if (PushFlags.RIDE_ENDED.getOrdinal() == flag) {
                com.inride.client.core.fcm.GCMIntentService.startRing(this@HomeActivity, 1)
                clearPendingFareUpdate()
            }
            if (PushFlags.STATUS_CHANGED.getOrdinal() == flag) {
                com.inride.client.core.fcm.GCMIntentService.startRing(this@HomeActivity, 1)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateTabAddress() {
        tabHelper.updateTabAddress()
    }


    fun showCurvedPolyline(p1: LatLng, p2: LatLng, k: Double) {
        mapHelper.showCurvedPolyline(p1, p2, k)
    }


    fun callApiWhereToNearMe() {
        apiHelper.callApiWhereToNearMe()
    }

    /**
     * Starts the 10-second polling for driver lookup / ETA updates.
     * Uses HomeViewModel for the polling loop.
     */
    @JvmOverloads
    fun startDriverLookupPolling(source: String = "DEFAULT") {
        val isRideActive = rideStateManager.isRideActive()
        android.util.Log.d(
            "DRIVER_LOOKUP_POLL",
            "source=$source\nlat=$sourceLatitude\nlng=$sourceLongitude\npolling_started=${!isRideActive}\nblocked_by_active_ride=$isRideActive"
        )
        if (isRideActive) {
            android.util.Log.d(
                "DRIVER_LOOKUP_POLL",
                "startDriverLookupPolling: Skipping because an active ride is being displayed."
            )
            return
        }

        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val params = HashMap<String, String>()
            params["client_id"] = "EEBUOvQq7RRJBxJm"
            params["access_token"] = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
            params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
            val currentDestName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
            params["drop_location_address"] =
                if (currentDestName.isNotBlank() &&
                    !AddressUtil.isServerPlaceholder(currentDestName) &&
                    !AddressUtil.isCoordinateString(currentDestName)
                ) {
                    currentDestName
                } else {
                    AddressUtil.getActualDropAddress(mContext)
                }
            params["ride_distance"] = rideDistance
            val currentSourceName = Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) ?: ""
            params["pickup_location_address"] =
                if (openFindDriverFrom == "BOOK_AGAIN" && currentSourceName.isNotBlank() && !AddressUtil.isServerPlaceholder(
                        currentSourceName
                    )
                ) {
                    currentSourceName
                } else {
                    AddressUtil.getActualPickupAddress(mContext)
                }
            params["ride_time"] = rideTime
            params["requestType"] = "LOOP"

            android.util.Log.d(
                "RideCancelRestore",
                "Polling started: pickup='${params["pickup_location_address"]}', drop='${params["drop_location_address"]}'"
            )

            if (sourceLatitude != 0.0 && sourceLongitude != 0.0) {
                params["latitude"] = sourceLatitude.toString()
                params["longitude"] = sourceLongitude.toString()
            }
            if (!isFromDriver) {
                // On Home/Where-To, prefer current live coordinates.
                // Fallback to source/persisted source if current is not ready yet.
                val savedSourceLat =
                    Preferences.get(mContext, Preferences.KEY_SOURCE_LAT)?.toDoubleOrNull() ?: 0.0
                val savedSourceLng =
                    Preferences.get(mContext, Preferences.KEY_SOURCE_LONG)?.toDoubleOrNull() ?: 0.0
                val effectiveLat = when {
                    currentLatitude != 0.0 -> currentLatitude
                    sourceLatitude != 0.0 -> sourceLatitude
                    else -> savedSourceLat
                }
                val effectiveLng = when {
                    currentLongitude != 0.0 -> currentLongitude
                    sourceLongitude != 0.0 -> sourceLongitude
                    else -> savedSourceLng
                }
                if (effectiveLat != 0.0 && effectiveLng != 0.0) {
                    params["latitude"] = effectiveLat.toString()
                    params["longitude"] = effectiveLng.toString()
                }
            }
            if (destinationLatitude != 0.0 && destinationLongitude != 0.0) {
                params["op_drop_latitude"] = destinationLatitude.toString()
                params["op_drop_longitude"] = destinationLongitude.toString()
            }

            if (isScheduleON) {
                params["start_date"] = scheduleDateTimeFormate
                params["promo_to_apply"] = "-1"
                params["promo_applied"] = "0"
            } else {
                if (appliedPromo != 0) {
                    params["promo_to_apply"] = appliedPromo.toString()
                    params["promo_applied"] = "1"
                } else {
                    params["promo_to_apply"] = "-1"
                    params["promo_applied"] = "0"
                }
            }

            // Add common device params
            val helper = HomeUtil()
            helper.putDefaultParams(params)

            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                homeViewModel.startDriverLookupPolling(params)
            }
        }
    }

    fun stopDriverLookupPolling() {
        homeViewModel.stopDriverLookupPolling()
    }

    private fun processDriverLookupResponse(
        responseBody: com.inride.client.data.remote.response.driverLook.DriverLookUpModel,
        responseTimestamp: Long = 0L
    ) {
        if (isSingleMapRidePanelActive()) {
            return
        }
        try {
            // DRIVER_LOOKUP_STATE: response_received
            android.util.Log.d(
                "DRIVER_LOOKUP_STATE",
                "response_received: flag=${responseBody.flag}"
            )
            // DRIVER_LOOKUP_MARKER: driver_lookup_response_received
            android.util.Log.d(
                "DRIVER_LOOKUP_MARKER",
                "driver_lookup_response_received: flag=${responseBody.flag}"
            )

            // Request Guard: Only apply if this response is newer than the current state's response timestamp
            // (prevents late socket messages from overwriting a newer lookup)
            if (responseTimestamp != 0L && responseTimestamp < driverLookupState.timestamp) {
                // DRIVER_LOOKUP_STATE: api_busy_ignored_waiting_for_latest_response
                android.util.Log.d(
                    "DRIVER_LOOKUP_STATE",
                    "api_busy_ignored_waiting_for_latest_response: responseTime=$responseTimestamp, currentStateTime=${driverLookupState.timestamp}"
                )
                return
            }

            // Pickup location guard: skip if current pickup has moved significantly since the
            // state was last saved — this response may be for a stale pickup location.
            val cachedPickupLat = driverLookupState.pickupLat
            val cachedPickupLng = driverLookupState.pickupLng
            val hasValidCachedPickup = cachedPickupLat != 0.0 && cachedPickupLng != 0.0
            val hasValidCurrentPickup = sourceLatitude != 0.0 && sourceLongitude != 0.0
            if (hasValidCachedPickup && hasValidCurrentPickup) {
                val latDiff = Math.abs(sourceLatitude - cachedPickupLat)
                val lngDiff = Math.abs(sourceLongitude - cachedPickupLng)
                if (latDiff > 0.001 || lngDiff > 0.001) {
                    // DRIVER_LOOKUP_STATE: ignored_stale_pickup_response
                    android.util.Log.d(
                        "DRIVER_LOOKUP_STATE",
                        "ignored_stale_pickup_response: cachedLat=$cachedPickupLat, cachedLng=$cachedPickupLng, currentLat=$sourceLatitude, currentLng=$sourceLongitude, latDiff=$latDiff, lngDiff=$lngDiff"
                    )
                    return
                }
            }

            if (responseBody.flag == 200) {
                val data = responseBody.data
                val driverList = data?.drivers.orEmpty()

                // DRIVER_LOOKUP_MARKER: driver_list_received
                android.util.Log.d(
                    "DRIVER_LOOKUP_MARKER",
                    "driver_list_received: count=${driverList.size}"
                )

                // Location Validation: Never save 0.0, 0.0 to cache
                val isValidPickup = sourceLatitude != 0.0 && sourceLongitude != 0.0 &&
                        sourceLatitude in -90.0..90.0 && sourceLongitude in -180.0..180.0

                if (!isValidPickup) {
                    // DRIVER_LOOKUP_STATE: skip_cache_save_invalid_pickup_location
                    android.util.Log.d(
                        "DRIVER_LOOKUP_STATE",
                        "skip_cache_save_invalid_pickup_location: lat=$sourceLatitude, lng=$sourceLongitude"
                    )
                }

                // Update shared state
                val isAvailable = driverList.isNotEmpty()
                driverLookupState = DriverLookupState(
                    pickupLat = if (isValidPickup) sourceLatitude else driverLookupState.pickupLat,
                    pickupLng = if (isValidPickup) sourceLongitude else driverLookupState.pickupLng,
                    driverListCount = driverList.size,
                    isDriverAvailable = isAvailable,
                    timestamp = if (responseTimestamp != 0L) responseTimestamp else System.currentTimeMillis(),
                    requestId = driverLookupState.requestId, // Keep track of the active request chain
                    drivers = driverList
                )
                // DRIVER_LOOKUP_STATE: cache_save_pickup_source
                android.util.Log.d(
                    "DRIVER_LOOKUP_STATE",
                    "cache_save_pickup_source: source=${if (isValidPickup) "active_source_location" else "preserved_previous_location"}"
                )

                if (isAvailable) {
                    // DRIVER_LOOKUP_STATE: is_driver_available_true
                    android.util.Log.d(
                        "DRIVER_LOOKUP_STATE",
                        "is_driver_available_true: count=${driverList.size}"
                    )
                } else {
                    // DRIVER_LOOKUP_STATE: api_confirmed_no_driver_latest_only
                    android.util.Log.d("DRIVER_LOOKUP_STATE", "api_confirmed_no_driver_latest_only")
                }

                // Update cache metadata
                lastDriverLookupTimestamp = System.currentTimeMillis()
                lastLookupLatitude = sourceLatitude
                lastLookupLongitude = sourceLongitude

                val activeRegionsList = data?.activeRegions
                val availableVehicleTypes = driverList.mapNotNull { it.vehicleType }.toSet()

                val updateList: (String, ArrayList<Region?>) -> Unit = { label, list ->
                    if (list.isNotEmpty()) {
                        for (region in list.filterNotNull()) {
                            val active = activeRegionsList?.find { it.regionId == region.regionId }
                            if (active != null) {
                                region.nearestDriverDistance = active.nearestDriverDistance
                                region.nearestDriverEta = active.nearestDriverEta
                                // Use socket availability as source of truth
                                region.busy = !isAvailable || active.nearestDriverEta == 0
                            } else if (region.vehicleType != null && availableVehicleTypes.contains(
                                    region.vehicleType
                                )
                            ) {
                                region.busy = !isAvailable
                                if ((region.nearestDriverEta ?: 0) <= 0) {
                                    region.nearestDriverEta = 1
                                }
                            } else {
                                region.busy = true
                                region.nearestDriverEta = 0
                                region.nearestDriverDistance = "0"
                            }
                        }
                    }
                }

                if (!activeRegionsList.isNullOrEmpty() || availableVehicleTypes.isNotEmpty()) {
                    updateList("regions", regions)
                    updateList("old", Oldregions)
                    updateList("second", Secondregions)
                    refreshVehicleLists()
                    // DRIVER_LOOKUP_STATE: applied_to_find_driver_card
                    android.util.Log.d(
                        "DRIVER_LOOKUP_STATE",
                        "applied_to_find_driver_card: isAvailable=$isAvailable"
                    )
                    saveRegionCache()
                } else if (isFromDriver) {
                    resetRegionsToBusy()
                }

                // Update driver markers (System A) and region availability
                refreshDriverMarkers("SOCKET")

                if (data?.drivers != null) {
                    if (mDriverList != null) {
                        for (driver in mDriverList!!) {
                            driver?.marker?.remove()
                        }
                        mDriverList!!.clear()
                    } else {
                        mDriverList = ArrayList()
                    }

                    data.drivers.forEach { remoteDriver ->
                        val mRegionDriver = Driver()
                        mRegionDriver.bearing = remoteDriver.bearing
                        mRegionDriver.driverId = remoteDriver.driverId
                        mRegionDriver.distance = remoteDriver.distance
                        mRegionDriver.region_id = remoteDriver.regionId
                        mRegionDriver.historyIcon = remoteDriver.historyIcon
                        mRegionDriver.latitude = remoteDriver.latitude
                        mRegionDriver.longitude = remoteDriver.longitude
                        mRegionDriver.vehicleType = remoteDriver.vehicleType
                        mDriverList!!.add(mRegionDriver)
                    }
                } else {
                    clearDriverMarkers()
                    clearHomeDriverMarkersOnly()
                }

                if (isFromDriver) {
                    // Draw route only in select-vehicle/driver flow.
                    if (pathToDropLocationPolyline == null) {
                        filterPolylineData()
                    }
                } else {
                    // Home/Where-To should show only driver icons, never a route polyline.
                    if (pathToDropLocationPolyline != null) {
                        pathToDropLocationPolyline?.remove()
                        pathToDropLocationPolyline = null
                    }
                }
            } else if (responseBody.flag == 201) {
                // 201 typically means "Checking..." or "Busy"
                if (driverLookupState.isDriverAvailable) {
                    // DRIVER_LOOKUP_STATE: blocked_busy_due_to_cached_driver
                    android.util.Log.d(
                        "DRIVER_LOOKUP_STATE",
                        "blocked_busy_due_to_cached_driver: currentCount=${driverLookupState.driverListCount}"
                    )
                    return
                }
                if (isFromDriver) {
                    resetRegionsToBusy()
                    refreshDriverMarkers("SOCKET")
                }
            } else {
                if (isFromDriver) {
                    resetRegionsToBusy()
                }
                clearDriverMarkers()
                clearHomeDriverMarkersOnly()
                refreshDriverMarkers("SOCKET")
                if (isFromDriver) {
                    refreshVehicleLists()
                }
            }
        } catch (e: Exception) {
            logger.e("Error processing driver lookup response", e)
        }
    }

    private fun resetRegionsToBusy() {
        listOf(regions, Oldregions, Secondregions).forEach { list ->
            if (list.isNotEmpty()) {
                list.filterNotNull().forEach { region ->
                    region.nearestDriverEta = 0
                    region.nearestDriverDistance = "0"
                    region.busy = true
                }
            }
        }
        refreshVehicleLists()
    }

    private fun clearDriverMarkers() {
        if (mDriverList != null) {
            for (driver in mDriverList!!) {
                driver?.marker?.remove()
            }
            mDriverList!!.clear()
        }
    }

    @JvmOverloads
    fun callApiGetRegionFare(showShimmer: Boolean = true) {
        apiHelper.callApiGetRegionFare(showShimmer)
    }


    fun addCurrentLocationMarker(map: GoogleMap, latLng: LatLng): Marker? {
        return mapHelper.addCurrentLocationMarker(map, latLng)
    }

    val markersCustomers: ArrayList<Marker> = ArrayList<Marker>()


    @Suppress("UNCHECKED_CAST")
    @JvmOverloads
    fun changeTimeInMarkerRegion(
        type: String,
        regions: ArrayList<Region?>?,
        pos: Int,
        source: String = "GET_REGION_FARE/ETA_API/SOCKET"
    ) {
        mapHelper.changeTimeInMarkerRegion(type, regions, pos, source)
    }

    val markersCurrentLocation = ArrayList<Marker>()


    fun getTextBitmap(context: Context, text: String?, fontSize: Int): Bitmap {
        return mapHelper.getTextBitmap(context, text, fontSize)
    }

    /** Returns the currently selected region from the regions list, or null. */
    fun getSelectedRegion(): Region? = regions.firstOrNull { it?.isSelected == true }

    /**
     * Refreshes driver markers AND customer markers (source/destination) on the map
     * using the currently selected region. This ensures that when isBusy changes,
     * the source marker updates from ic_source_no_driver to the ETA marker (and vice-versa).
     */
    @JvmOverloads
    fun refreshDriverMarkers(source: String = "GET_REGION_FARE/ETA_API/SOCKET") {
        try {
            if (isSingleMapRidePanelActive()) {
                return
            }
            // While Set-On-Map picker is open, keep map clean:
            // show only the moving center pin from place picker (no old route/customer/driver markers).
            if (isComposePlacePickerVisible()) {
                return
            }

            // On Home / Where-To (non-driver screen), we intentionally show all drivers.
            val selectedRegion = if (isFromDriver) getSelectedRegion() else null


            if (mMap == null) {
                return
            }

            // Update driver car markers (Using System A for consistency across all screens)
            // If in Find Driver mode, filter by the selected category's vehicle type.
            val filterVehicleType = if (isFromDriver) getSelectedRegion()?.vehicleType else null
            updateHomeDriverMarkers(
                driverLookupState.drivers,
                filterVehicleType = filterVehicleType
            )

            // Requirement: On Home screen (IDLE state), do NOT add customer source/destination markers.
            // These markers (ic_source_no_driver, etc.) should only appear during search or ride flows.
            if (rideStateManager.currentPanel == HomeRidePanel.IDLE) {
                MarkerHelper().clearCustomerMarkers(markersCustomers, "IDLE_REFRESH")
                return
            }

            // Update customer source/destination markers to reflect busy status change
            // (ic_source_no_driver ↔ ETA marker)
            var selectedIndex = regions.indexOfFirst { it?.isSelected == true }
            if (selectedIndex < 0 && regions.isNotEmpty()) {
                selectedIndex = 0 // Fallback to first vehicle to ensure map ETA markers update
            }

            if (selectedIndex >= 0) {
                val region = regions[selectedIndex]
                val currentSource = LatLng(sourceLatitude, sourceLongitude)
                val currentDest = LatLng(destinationLatitude, destinationLongitude)

                val stateChanged = region?.regionId != lastRefreshedRegionId ||
                        region?.busy != lastRefreshedBusy ||
                        region?.nearestDriverEta != lastRefreshedEta ||
                        region?.rideTime != lastRefreshedRideTime ||
                        scheduleDateTime != lastRefreshedScheduleDateTime ||
                        currentSource != lastRefreshedSource ||
                        currentDest != lastRefreshedDest ||
                        isScheduleON != lastRefreshedIsSchedule // Entering/leaving schedule mode must refresh markers

                if (stateChanged) {
                    changeTimeInMarkerRegion("1", regions, selectedIndex, source)

                    lastRefreshedRegionId = region?.regionId
                    lastRefreshedBusy = region?.busy
                    lastRefreshedEta = region?.nearestDriverEta
                    lastRefreshedRideTime = region?.rideTime
                    lastRefreshedScheduleDateTime = scheduleDateTime
                    lastRefreshedSource = currentSource
                    lastRefreshedDest = currentDest
                    lastRefreshedIsSchedule = isScheduleON

                    android.util.Log.d(
                        "FIND_DRIVER_MARKER_REFRESH",
                        "region_id=${region?.regionId}\nnearest_driver_eta=${region?.nearestDriverEta}\nride_time=${region?.rideTime}\nschedule_date_time=$scheduleDateTime\nstate_changed=true\nmarker_redrawn=true"
                    )
                } else {
                    // DRIVER_LOOKUP_STATE: marker_update_skipped_same_state
                    android.util.Log.d(
                        "DRIVER_LOOKUP_STATE",
                        "marker_update_skipped_same_state: regionId=${region?.regionId}, busy=${region?.busy}, eta=${region?.nearestDriverEta}"
                    )
                    android.util.Log.d(
                        "FIND_DRIVER_MARKER_REFRESH",
                        "state_changed=false\nreason=no_marker_value_changed"
                    )
                }
            }
        } catch (e: Exception) {
        }
    }

    fun changeConfirmButtonName(name: String?) {
        selectedVehicleNameState = name ?: ""
        
        // Enable confirm buttons when region data is populated
        binding!!.includeFindDriver.buttonConfirmRequest.isClickable = true
        binding!!.includeFindDriver.buttonConfirmRequest.isEnabled = true
        binding!!.includeFindDriver.buttonConfirmRequest.alpha = 1.0f
        binding!!.includeFindDriver.buttonConfirmSchedule.isClickable = true
        binding!!.includeFindDriver.buttonConfirmSchedule.isEnabled = true
        binding!!.includeFindDriver.buttonConfirmSchedule.alpha = 1.0f

        if (!isScheduleON) {
            binding!!.includeFindDriver.buttonConfirmRequest.text =
                getResources().getString(R.string.select) + " " + name
            binding!!.includeFindDriver.llPaymentDialog.visibility = View.VISIBLE
            binding!!.includeFindDriver.llPromoCode.visibility = View.VISIBLE
            logger.w("checkPromoAppliedStrip: checkPromoAppliedStrip2")
            checkPromoAppliedStrip()
            setupCurrentLocationButton()
            refreshDriverMarkers()
        } else {
            binding!!.includeFindDriver.buttonConfirmSchedule.text =
                getResources().getString(R.string.Now) + " " + name
            binding!!.includeFindDriver.llPaymentDialog.visibility = View.VISIBLE
            binding!!.includeFindDriver.llPromoCode.visibility = View.GONE
            binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
            promoHelper.hidePromoBanner()
            refreshDriverMarkers()
        }
    }

    fun checkPromoAppliedStrip() {
        refrralHelper.checkPromoAppliedStrip()
    }

    /** ////// ************** Place Picker ******************////////////// */
    fun callGetCityApiOnSetOnMap(selectedLat: Double, selectLong: Double) {
        locationDataHelper.callGetCityApiOnSetOnMap(selectedLat, selectLong)
    }

    fun getValidPickupCoordinates(): Pair<Double, Double>? {
        // Priority 1: selected pickup/source location from Find Driver request
        if (com.inride.client.core.util.LocationGuard.isValidCoordinates(
                sourceLatitude,
                sourceLongitude
            )
        ) {
            android.util.Log.d(
                "DRIVER_LOOKUP_STATE",
                "driver_lookup_pickup_source_selected: lat=$sourceLatitude, lng=$sourceLongitude"
            )
            return Pair(sourceLatitude, sourceLongitude)
        }

        // Priority 2: current home/request source marker location
        val markerPos = markersCustomers.firstOrNull()?.position
        if (markerPos != null && com.inride.client.core.util.LocationGuard.isValidCoordinates(
                markerPos.latitude,
                markerPos.longitude
            )
        ) {
            android.util.Log.d(
                "DRIVER_LOOKUP_STATE",
                "driver_lookup_pickup_source_current_marker: lat=${markerPos.latitude}, lng=${markerPos.longitude}"
            )
            return Pair(markerPos.latitude, markerPos.longitude)
        }

        // Priority 3: last valid selected pickup location
        val prefLat = com.inride.client.core.common.Preferences.get(
            this,
            com.inride.client.core.common.Preferences.KEY_SOURCE_LAT
        ).toDoubleOrNull() ?: 0.0
        val prefLng = com.inride.client.core.common.Preferences.get(
            this,
            com.inride.client.core.common.Preferences.KEY_SOURCE_LONG
        ).toDoubleOrNull() ?: 0.0
        if (com.inride.client.core.util.LocationGuard.isValidCoordinates(prefLat, prefLng)) {
            android.util.Log.d(
                "DRIVER_LOOKUP_STATE",
                "driver_lookup_pickup_source_last_valid: lat=$prefLat, lng=$prefLng"
            )
            return Pair(prefLat, prefLng)
        }

        return null
    }

    fun resetDriverLookupState(reason: String) {
        val lastDriverCount = driverLookupState.driverListCount
        val lastAvailable = driverLookupState.isDriverAvailable
        val lastLat = driverLookupState.pickupLat
        val lastLng = driverLookupState.pickupLng

        // Validation: If pickup location actually changed significantly (threshold 0.0001 ~ 10m)
        val cacheLocationValid = lastLat != 0.0 && lastLng != 0.0
        val isSameLocation = !cacheLocationValid || (Math.abs(sourceLatitude - lastLat) < 0.0001 &&
                Math.abs(sourceLongitude - lastLng) < 0.0001)

        if (lastDriverCount > 0 || lastAvailable) {
            // DRIVER_LOOKUP_STATE: skip_unknown_previous_or_cached_driver_exists
            android.util.Log.d(
                "DRIVER_LOOKUP_STATE",
                "skip_unknown_previous_or_cached_driver_exists: reason=$reason, count=$lastDriverCount"
            )
            // Update timestamp to indicate we are still "fresh" while waiting for new response
            driverLookupState = driverLookupState.copy(timestamp = System.currentTimeMillis())
            return
        }

        if (reason == "FIND_DRIVER_OPEN_STALE_CACHE") {
            if (lastDriverCount > 0 && isSameLocation) {
                // DRIVER_LOOKUP_STATE: stale_cache_refresh_keep_available
                android.util.Log.d(
                    "DRIVER_LOOKUP_STATE",
                    "stale_cache_refresh_keep_available: count=$lastDriverCount"
                )
                // Keep existing state but mark it for refresh (by updating timestamp)
                driverLookupState = driverLookupState.copy(timestamp = System.currentTimeMillis())
                return
            }
        }

        if (lastAvailable && isSameLocation && reason != "FIND_DRIVER_OPEN_STALE_CACHE") {
            // DRIVER_LOOKUP_STATE: refresh_started_keep_previous_state
            android.util.Log.d(
                "DRIVER_LOOKUP_STATE",
                "refresh_started_keep_previous_state: reason=$reason, count=$lastDriverCount"
            )
            // Update timestamp to indicate we are still "fresh" while waiting for new response
            driverLookupState = driverLookupState.copy(timestamp = System.currentTimeMillis())
            return
        }

        driverLookupState = DriverLookupState(
            pickupLat = sourceLatitude,
            pickupLng = sourceLongitude,
            driverListCount = -1,
            isDriverAvailable = false,
            timestamp = System.currentTimeMillis(),
            requestId = System.currentTimeMillis() // New request track
        )
        // DRIVER_LOOKUP_STATE: pickup_changed_set_unknown
        android.util.Log.d(
            "DRIVER_LOOKUP_STATE",
            "pickup_changed_set_unknown: reason=$reason, lat=$sourceLatitude, lng=$sourceLongitude"
        )

        // Update regions to reflect unknown state (clearing stale ETAs/busy status)
        for (region in regions.filterNotNull()) {
            region.busy = false // Show as available/loading, not busy
            region.nearestDriverEta = 0 // "0" triggers "..." loading in marker
        }
        refreshVehicleLists()
        refreshDriverMarkers()
    }

    fun addSetOnMapMarker(latLng: LatLng): Marker? {
        return mapHelper.addSetOnMapMarker(latLng)
    }

    fun openSourcePickerFroFindDriverScreen() {
        mapHelper.openSourcePickerFroFindDriverScreen()
    }

    fun openDestinationPickerFroFindDriverScreen() {
        mapHelper.openDestinationPickerFroFindDriverScreen()
    }

    override fun onMarkerClick(marker: Marker): Boolean {
        return mapHelper.onMarkerClick(marker)
    }


    fun checkDriveStatusTimerStart() {
        driverHelper.checkDriveStatusTimerStart()
    }

    fun cancelDriveStatusETATime() {
        driverHelper.cancelDriveStatusETATime()
    }

    fun filterSearchAutocompleteApi(searchKey: String, sourceType: String) {
        searchAutocompleteHelper.filterSearchAutocompleteApi(searchKey, sourceType)
    }


    fun showFireAnimation() {
        firework_new?.let { lottie ->
            // Size the lottie to 75% of screen height, centred
            val screenH = resources.displayMetrics.heightPixels
            val targetH = (screenH * 0.75).toInt()
            lottie.layoutParams = lottie.layoutParams.apply {
                height = targetH
                width = android.view.ViewGroup.LayoutParams.MATCH_PARENT
            }
            lottie.requestLayout()
            // No bringToFront() — firework plays behind the bottom sheet
            lottie.visibility = View.VISIBLE
            lottie.playAnimation()
            Handler(android.os.Looper.getMainLooper()).postDelayed({
                lottie.visibility = View.GONE
                lottie.cancelAnimation()
            }, 1500)
        }
    }


    private fun callApiStartBid(
        mRegionObj: Region,
        enteredAmount: Double?,
        buttonConfirmRequest: TextView
    ) {
        apiHelper.callApiStartBid(mRegionObj, enteredAmount, buttonConfirmRequest)
    }


    private fun callApiStartBidHourly(mRegionObj: Region, buttonConfirmRequest: TextView) {
        apiHelper.callApiStartBidHourly(mRegionObj, buttonConfirmRequest)
    }

    fun ensureNotificationPermissionBeforeRide(onGranted: () -> Unit) {
        // Core check for notifications (covers all Android versions)
        if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            pendingRideCreationAction = onGranted
            showNotificationPermissionDialog = true
            return
        }

        // Android 13+ runtime permission check
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                pendingRideCreationAction = onGranted
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }

        // Already granted or legacy version where areNotificationsEnabled() is enough
        onGranted()
    }

    private fun openAppNotificationSettings() {
        try {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                putExtra("android.provider.extra.APP_PACKAGE", packageName)
            }
            startActivity(intent)
        } catch (e: Exception) {
            val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.parse("package:$packageName")
            }
            startActivity(fallbackIntent)
        }
    }

    fun decryptedDataGetCurrentUserStatus(mDataResponse: RideStatusResponse) {
        rideStatusHelper.decryptedDataGetCurrentUserStatus(mDataResponse)
    }

    val walletBalance: Unit
        get() {
            userDataHelper.fetchWalletBalance()
        }

    /** Timestamp when placeholder animation started — ensures minimum display time. */
    private var placeholderStartTime = 0L

    // Show placeholder for at least 1s so the transition to the real map is smooth.
    private val PLACEHOLDER_MIN_DISPLAY_MS = 1000L

    /** Guard flag: ensures callGetSetting/callApiWhereToNearMe are called exactly once
     *  regardless of whether onMapLoadedCallback or the 1500ms fallback fires first. */
    private var mapStartupApisCalled = false

    override fun onMapReady(p0: GoogleMap) {
        logger.d("HomeTime: ⏱ onMapReady called")
        mapHelper.onMapReady(p0)
        updateMapOverlayPositions()
        if (isSingleMapRidePanelActive()) {
            logger.d("HomeTime: onMapReady active ride replay + immediate ETA refresh")
            renderActiveRideMapState(arrivingViewModel.uiState.value, recenter = true)
            arrivingViewModel.refreshEtaNow("map_ready_active_ride")
        }

        logger.d("HOME_MAP_AUTORECENTER: home_map_ready")
        // Trigger auto-recenter after a short delay to ensure everything is settled
        Handler(Looper.getMainLooper()).postDelayed({
            performAutoRecenter()
        }, 1000)

        // Hide the placeholder as soon as the map is interactive (onMapReady).
        // Previously we waited for onMapLoadedCallback (all tiles downloaded), which
        // kept the placeholder visible for up to 1500ms on first login when tiles are
        // not yet cached. Now we fade out immediately so the user sees the live map
        // (possibly with a brief grey-tile load) instead of the static placeholder.
        fadeOutMapPlaceholderSafe()

        // API calls still wait for onMapLoadedCallback so they don't compete with
        // tile downloads on first launch.
        p0.setOnMapLoadedCallback {
            logger.d("HomeTime: ⏱ onMapLoaded — tiles rendered")
            if (!mapStartupApisCalled) {
                mapStartupApisCalled = true
                if (!isRideCancelByUser.isNullOrEmpty()) {
                    logger.d("HomeTime: RideCancel path — skipping startup settings/near-me API prefetch")
                } else {
                    callGetSetting()
                    callApiWhereToNearMe()
                }
            }
        }

        // Safety fallback: if onMapLoadedCallback never fires (edge case on some
        // devices), ensure API calls still happen within 1500ms.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!mapStartupApisCalled) {
                logger.d("HomeTime: ⏱ fallback API calls triggered")
                mapStartupApisCalled = true
                if (!isRideCancelByUser.isNullOrEmpty()) {
                    logger.d("HomeTime: RideCancel fallback — skipping startup settings/near-me API prefetch")
                } else {
                    callGetSetting()
                    callApiWhereToNearMe()
                }
            }
        }, 1500)
    }

    /**
     * Starts zoom-out animation on the map placeholder.
     * Records start time so fade-out respects minimum display duration.
     */
    private fun startMapPlaceholderZoomOut() {
        mapPlaceholder?.let { placeholder ->
            placeholderStartTime = System.currentTimeMillis()
            // No zoom animation — placeholder hides almost immediately on onMapReady,
            // so any entry animation would just compete with the fade-out.
            placeholder.scaleX = 1.0f
            placeholder.scaleY = 1.0f
            placeholder.alpha = 1f
            placeholder.visibility = android.view.View.VISIBLE
        }
    }

    private fun prewarmMapRenderer() {
        try {
            MapsInitializer.initialize(
                applicationContext,
                MapsInitializer.Renderer.LATEST
            ) { renderer ->
                logger.d("HomeTime: map renderer warmed: $renderer")
            }
        } catch (e: Exception) {
            logger.w("HomeTime: map renderer warm-up failed", e)
        }
    }

    private fun initializeMapEarlyIfNeeded(homeStart: Long) {
        if (isMapInitRequested) return
        prewarmMapRenderer()
        val fragment =
            supportFragmentManager.findFragmentById(R.id.googleMap) as? SupportMapFragment
        if (fragment == null) {
            logger.w("HomeTime: googleMap fragment not found for early init")
            return
        }
        mapFragment = fragment
        isMapInitRequested = true
        mapFragment?.getMapAsync(this)
        mapPlaceholder = findViewById(R.id.mapPlaceholder)
        startMapPlaceholderZoomOut()
        logger.d("HomeTime: early getMapAsync triggered at ${System.currentTimeMillis() - homeStart}ms")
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
                .setDuration(120)
                .withEndAction {
                    placeholder.visibility = android.view.View.GONE
                }
                .start()
        }
    }

    /**
     * Animates the "Where To" bottom sheet sliding up from below the screen.
     * Called with a 300ms delay so Compose has already completed its initial layout pass
     * (including any peekHeight changes from LaunchedEffect inside composeHomeInitial).
     * whereToLayout.visibility is INVISIBLE when this is called; we push it off-screen
     * then set VISIBLE before the animation so there is no visible flash.
     */
    private fun animateWhereToBottomSheet() {
        // Do not animate if we are already in Find Driver or Active Ride mode
        if (isFromDriver || rideStateManager.currentPanel != com.inride.client.presentation.home.helper.HomeRidePanel.IDLE) {
            logger.i("UI_FIX: Skipping animateWhereToBottomSheet - not in IDLE state")
            return
        }

        val whereToLayout = binding?.includeHomeInitial?.whereToLayout ?: return

        // Called at 300ms — view is already measured. Use height directly; no layout listener needed.
        val h = whereToLayout.height
        if (h == 0) {
            // Extremely unlikely at 300ms, but guard against it.
            logger.w("animateWhereToBottomSheet: height==0, skipping")
            return
        }

        // Push off-screen, then reveal and slide up in one smooth motion.
        whereToLayout.translationY = h.toFloat()
        whereToLayout.visibility = android.view.View.VISIBLE
        whereToLayout.animate()
            .translationY(0f)
            .setDuration(350)
            .setStartDelay(100)
            .setInterpolator(android.view.animation.DecelerateInterpolator(1.5f))
            .withEndAction {
                updateNativeRecenterVisibility(true)
            }
            .start()
    }

    fun setupDestSearchBarCompose() {
        composeDestSearchBar?.setViewTreeLifecycleOwner(this)
        composeDestSearchBar?.setViewTreeSavedStateRegistryOwner(this)
        composeDestSearchBar?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeDestSearchBar?.setContent {
            InRideTheme {
                DestinationSearchBar(
                    destinationText = destinationSearchText,
                    onBackClick = {
                        hideBusyBanner()
                        suppressDrawerOpenFor(2500L)
                        // Same logic as imgDestinationBack click
                        binding!!.includeFindDriver.imgDestinationBack.performClick()
                    },
                    onEditClick = {
                        hideBusyBanner()
                        // Same logic as imgDestinationRight click
                        binding!!.includeFindDriver.imgDestinationRight.performClick()
                    }
                )
            }
        }
    }

    fun setupRideOptionsCompose() {
        composeRideOptions?.setViewTreeLifecycleOwner(this)
        composeRideOptions?.setViewTreeSavedStateRegistryOwner(this)
        composeRideOptions?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeRideOptions?.setContent {
            InRideTheme {
                ActionRow(
                    isScheduleOn = isScheduleON,
                    scheduleDateTime = scheduleDateTime,
                    onHourlyRidesClick = {
                        binding!!.includeFindDriver.llHourlyRide.performClick()
                    },
                    onScheduleClick = {
                        binding!!.includeFindDriver.llFinddriverScheduleride.performClick()
                    },
                    isHourlyEnabled = Preferences.getInt(
                        mContext,
                        Preferences.KEY_IS_HOURLY_RIDE
                    ) == 1
                )
            }
        }
    }

    fun setupChasingPromoBannerCompose() {
        composeChasingPromoBanner?.setViewTreeLifecycleOwner(this)
        composeChasingPromoBanner?.setViewTreeSavedStateRegistryOwner(this)
        composeChasingPromoBanner?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeChasingPromoBanner?.setContent {
            com.inride.client.presentation.theme.InRideTheme {
                val state by com.inride.client.presentation.home.helper.ChasingPromotionManager.bannerUiState.collectAsState()
                com.inride.client.presentation.home.ui.ChasingPromoBanner(
                    state = state,
                    source = "FIND_DRIVER_SCREEN",
                    onClick = {
                        startActivity(
                            android.content.Intent(
                                this@HomeActivity,
                                com.inride.client.presentation.promotion.PromotionActivity::class.java
                            )
                        )
                    }
                )
                // Side-effect to set visibility in the layout:
                androidx.compose.runtime.LaunchedEffect(state.isVisible) {
                    setChasingBannerVisibility(state.isVisible)
                }
            }
        }

        composeHomeInitialChasingPromoBanner?.setViewTreeLifecycleOwner(this)
        composeHomeInitialChasingPromoBanner?.setViewTreeSavedStateRegistryOwner(this)
        composeHomeInitialChasingPromoBanner?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeHomeInitialChasingPromoBanner?.setContent {
            com.inride.client.presentation.theme.InRideTheme {
                val state by com.inride.client.presentation.home.helper.ChasingPromotionManager.bannerUiState.collectAsState()
                com.inride.client.presentation.home.ui.ChasingPromoBanner(
                    state = state,
                    source = "WHERE_TO_SCREEN",
                    onClick = {
                        startActivity(
                            android.content.Intent(
                                this@HomeActivity,
                                com.inride.client.presentation.promotion.PromotionActivity::class.java
                            )
                        )
                    }
                )
            }
        }
    }

    fun setChasingBannerVisibility(visible: Boolean) {
        binding?.includeFindDriver?.composeChasingPromoBanner?.visibility =
            if (visible) android.view.View.VISIBLE else android.view.View.GONE
        updateBusyBannerPosition(
            if (visible) "PROMO_PROGRESS_VISIBLE" else "PROMO_PROGRESS_HIDDEN"
        )
        updateWhereToCashbackLayout("CASHBACK_VISIBILITY_CHANGED")
    }

    fun setupPromoBannerCompose() {
        composePromoBanner?.setViewTreeLifecycleOwner(this)
        composePromoBanner?.setViewTreeSavedStateRegistryOwner(this)
        composePromoBanner?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composePromoBanner?.setContent {
            InRideTheme {
                val state = promoBannerState
                if (state.isVisible) {
                    PromoBanner(
                        state = state,
                        onApplyClick = {
                            refrralHelper.applyPromoBanner()
                        },
                        onClick = {
                            if (state.isOutstanding) {
                                showOutstandingBalanceDialog = true
                            }
                        }
                    )
                }
            }
        }
        // UI_FIX: Use centralized visibility control to sync initial state
        setCashbackVisibility(promoBannerState.isVisible)
        binding?.includeFindDriver?.composePromoBanner?.alpha = 1f

        if (promoBannerState.isVisible) {
            binding?.includeFindDriver?.composePromoBanner?.post {
                mapHelper.updateFindDriverCameraBounds("PromoBannerShown")
            }
        }
        updateBannerStacking()
    }

    private fun setupOutstandingTopBannerCompose() {
        composeOutstandingTopBanner?.setViewTreeLifecycleOwner(this)
        composeOutstandingTopBanner?.setViewTreeSavedStateRegistryOwner(this)
        composeOutstandingTopBanner?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeOutstandingTopBanner?.setContent {
            InRideTheme {
                val state = outstandingTopBannerState
                if (state.isVisible) {
                    PromoBanner(
                        state = state,
                        onApplyClick = {},
                        onClick = {
                            if (state.isOutstanding) {
                                showOutstandingBalanceDialog = true
                            }
                        }
                    )
                }
            }
        }
        binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility =
            if (outstandingTopBannerState.isVisible) View.VISIBLE else View.GONE

        if (outstandingTopBannerState.isVisible) {
            binding?.includeFindDriver?.composeOutstandingTopBanner?.post {
                mapHelper.updateFindDriverCameraBounds("OutstandingBannerShown")
            }
        }
    }

    /**
     * Updates the vehicle list container: corner radius + handle bar padding
     * depending on promo visibility.
     */

    fun setupVehicleComposeLists() {
        composeVehicleList?.setViewTreeLifecycleOwner(this)
        composeVehicleList?.setViewTreeSavedStateRegistryOwner(this)
        composeVehicleList?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

        composeVehicleListSecond?.setViewTreeLifecycleOwner(this)
        composeVehicleListSecond?.setViewTreeSavedStateRegistryOwner(this)
        composeVehicleListSecond?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

        composeVehicleList?.setContent {
            InRideTheme {
                val version = vehicleListVersion // observe recomposition trigger
                val currentState = behaviorConfirm?.state
                val displayRegions =
                    if (currentState == BottomSheetBehavior.STATE_EXPANDED ||
                        currentState == BottomSheetBehavior.STATE_HALF_EXPANDED
                    ) {
                        @Suppress("UNCHECKED_CAST")
                        (Oldregions as? ArrayList<Region>) ?: emptyList()
                    } else {
                        @Suppress("UNCHECKED_CAST")
                        (regions as? ArrayList<Region>) ?: emptyList()
                    }
                VehicleRegionList(
                    regions = displayRegions,
                    currency = mCurrency ?: "",
                    isScheduleOn = isScheduleON,
                    isPromoApplied = isPromoApplied,
                    isSecondList = false,
                    isBottomSheetExpanded = isVehicleSheetExpanded,
                    callbacks = vehicleSelectionHelper.createVehicleListCallbacks(isSecondList = false),
                    modifier = Modifier
                )

                // Region detail bottom sheet (Compose)
                val detailRegion = regionDetailSheetRegion
                if (detailRegion != null) {
                    RegionDetailBottomSheet(
                        region = detailRegion,
                        isHourly = regionDetailSheetIsHourly,
                        onDismiss = { regionDetailSheetRegion = null }
                    )
                }
            }
        }
        composeVehicleListSecond?.setContent {
            InRideTheme {
                val _version = vehicleListVersion

                @Suppress("UNCHECKED_CAST")
                val secondDisplayRegions = (Secondregions as? ArrayList<Region>) ?: emptyList()
                VehicleRegionList(
                    regions = secondDisplayRegions,
                    currency = mCurrency ?: "",
                    isScheduleOn = isScheduleON,
                    isPromoApplied = isPromoApplied,
                    maxItems = 2,
                    isSecondList = true,
                    isBottomSheetExpanded = false, // collapsed list never scrolls internally
                    callbacks = vehicleSelectionHelper.createVehicleListCallbacks(isSecondList = true),
                    modifier = Modifier
                )
            }
        }
    }

    fun handleRegionSelected(index: Int, isSecondList: Boolean) {
        hideBusyBanner()
        vehicleSelectionHelper.handleRegionSelected(index, isSecondList)
    }

    fun refreshVehicleLists() {
        vehicleListVersion++
    }

    fun setupPaymentComposeSection() {
        composePaymentSection?.setViewTreeLifecycleOwner(this)
        composePaymentSection?.setViewTreeSavedStateRegistryOwner(this)
        composePaymentSection?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composePaymentSection?.setContent {
            InRideTheme {
                val payment = paymentUiState
                val vehicleName = selectedVehicleNameState
                BottomPaymentBar(
                    payment = payment,
                    selectedVehicleName = vehicleName,
                    isScheduleOn = isScheduleON,
                    isConfirmEnabled = fareValidationState == FareValidationState.VALID,
                    isLoading = fareValidationState == FareValidationState.LOADING,
                    onPaymentMethodClick = {
                        val i = Intent(mContext, WalletBalanceActivity::class.java)
                        i.putExtra("isFromWhereTo", true)
                        startActivityForResult(i, 1011)
                    },
                    onDiscountsClick = {
                        // Open promo code entry bottom sheet
                        refrralHelper.showPromoCode()
                    },
                    onConfirmClick = {
                        if (fareValidationState != FareValidationState.VALID) {
                            android.util.Log.d("FIND_DRIVER_CTA", "cta_click_blocked_invalid_state")
                            return@BottomPaymentBar
                        }
                        if (isScheduleON) {
                            binding!!.includeFindDriver.buttonConfirmSchedule.performClick()
                        } else {
                            binding!!.includeFindDriver.buttonConfirmRequest.performClick()
                        }
                    }
                )
            }
        }

        var initialY = 0f
        var isDragging = false
        val touchSlop = android.view.ViewConfiguration.get(this).scaledTouchSlop

        composePaymentSection?.setOnTouchListener { view, event ->
            val mainSheet = binding?.includeFindDriver?.slidingLayoutConfirm
            val coordinator =
                mainSheet?.parent as? androidx.coordinatorlayout.widget.CoordinatorLayout

            if (coordinator != null && mainSheet != null) {
                val forwardedEvent = android.view.MotionEvent.obtain(event)
                val locParent = IntArray(2)
                coordinator.getLocationOnScreen(locParent)
                val locMain = IntArray(2)
                mainSheet.getLocationOnScreen(locMain)

                // Set the touch perfectly horizontally centered, exactly near the top inside the main sheet bounds
                val targetX = (locMain[0] - locParent[0]) + mainSheet.width / 2f
                val baseY = (locMain[1] - locParent[1]) + 20f

                when (event.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        initialY = event.rawY
                        isDragging = false

                        forwardedEvent.setLocation(targetX, baseY)
                        coordinator.dispatchTouchEvent(forwardedEvent)
                        forwardedEvent.recycle()
                        return@setOnTouchListener false
                    }

                    android.view.MotionEvent.ACTION_MOVE -> {
                        val dy = event.rawY - initialY
                        val absDy = Math.abs(dy)

                        if (!isDragging && absDy > touchSlop) {
                            isDragging = true
                            // Cancel Compose click ripple
                            val cancelEvent = android.view.MotionEvent.obtain(event)
                            cancelEvent.action = android.view.MotionEvent.ACTION_CANCEL
                            view.onTouchEvent(cancelEvent)
                            cancelEvent.recycle()
                        }

                        if (isDragging) {
                            forwardedEvent.setLocation(targetX, baseY + dy)
                            coordinator.dispatchTouchEvent(forwardedEvent)
                            forwardedEvent.recycle()
                            return@setOnTouchListener true
                        }
                    }

                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                        if (isDragging) {
                            val dy = event.rawY - initialY
                            forwardedEvent.setLocation(targetX, baseY + dy)
                            coordinator.dispatchTouchEvent(forwardedEvent)
                            isDragging = false
                            forwardedEvent.recycle()
                            return@setOnTouchListener true
                        }
                    }
                }
                forwardedEvent.recycle()
            }
            false
        }
    }

    fun setupPromoCodeSheet() {
        // Add ComposeView overlay inside the ConstraintLayout (first child of DrawerLayout).
        // - NOT binding.root (DrawerLayout) → breaks DrawerLayout's 2-child structure
        // - NOT android.R.id.content → sits above DrawerLayout, blocks drawer item clicks
        // Inside ConstraintLayout: drawer renders ON TOP of overlay → items clickable,
        // and overlay is on top of other content → ModalBottomSheet displays correctly.
        val promoCodeOverlay = ComposeView(this).apply {
            layoutParams = android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        val contentLayout =
            (binding!!.drawerLayout as android.view.ViewGroup).getChildAt(0) as? android.view.ViewGroup
        contentLayout?.addView(promoCodeOverlay)

        promoCodeOverlay.setViewTreeLifecycleOwner(this)
        promoCodeOverlay.setViewTreeSavedStateRegistryOwner(this)
        promoCodeOverlay.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

        promoCodeOverlay.setContent {
            InRideTheme {
                val sheetState = promoCodeSheetState
                PromoCodeBottomSheet(
                    state = sheetState,
                    onApplyCode = { code ->
                        refrralHelper.applyPromoCode(code)
                    },
                    onDismiss = {
                        refrralHelper.dismissPromoCode()
                    }
                )
            }
        }
    }

    fun setupPlacePickerCompose() {
        composePlacePicker = binding!!.composePlacePicker
        composePlacePicker?.setViewTreeLifecycleOwner(this)
        composePlacePicker?.setViewTreeSavedStateRegistryOwner(this)
        composePlacePicker?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composePlacePicker?.visibility = View.GONE

        composePlacePicker?.setContent {
            InRideTheme {
                PlacePickerOverlay(
                    state = placePickerState,
                    onBackClick = {
                        if (isRidePlacePickerSession) onRidePlacePickerBackClick() else onPlacePickerBackClick()
                    },
                    onMyLocationClick = { onPlacePickerMyLocationClick() },
                    onConfirmClick = {
                        if (isRidePlacePickerSession) onRidePlacePickerConfirmClick() else onPlacePickerConfirmClick()
                    },
                    onNoRegionConfirmClick = {
                        if (isRidePlacePickerSession) onRidePlacePickerConfirmClick() else onPlacePickerNoRegionConfirmClick()
                    }
                )
            }
        }
    }

    private fun onRidePlacePickerBackClick() {
        placePickerState.isVisible = false
        placePickerState.isLoading = false
        binding?.composePlacePicker?.visibility = View.GONE
        isRidePlacePickerSession = false
        showComposeWhereToSheet(false)
        binding?.includeHomeInitial?.whereToLayout?.visibility = View.GONE
        clearGeofenceOverlay()
        if (isSingleMapRidePanelActive()) {
            binding?.composeRidePanel?.visibility = View.VISIBLE
            renderActiveRideMapState(arrivingViewModel.uiState.value)
            recenterActiveRideMap()
        }
    }

    /** Removes the geofence circle from the map and clears tracked state. */
    private fun clearGeofenceOverlay() {
        geofenceCircleOverlay?.remove()
        geofenceCircleOverlay = null
        geofenceCenter = null
        placePickerState.isConfirmEnabled = true
    }

    private fun onRidePlacePickerConfirmClick() {
        val cameraTarget = mMap?.cameraPosition?.target
        val lat = cameraTarget?.latitude ?: 0.0
        val lng = cameraTarget?.longitude ?: 0.0
        val addressFromState = placePickerState.placeAddress
        val isSource = placePickerState.isSource
        android.util.Log.d(
            "UPDATE_LOCATION",
            "onRidePlacePickerConfirmClick: lat=$lat lng=$lng address='$addressFromState' isSource=$isSource isRideSession=$isRidePlacePickerSession"
        )

        // Close UI immediately so user doesn't wait
        placePickerState.isVisible = false
        placePickerState.isLoading = false
        binding?.composePlacePicker?.visibility = View.GONE
        isRidePlacePickerSession = false
        showComposeWhereToSheet(false)
        binding?.includeHomeInitial?.whereToLayout?.visibility = View.GONE
        clearGeofenceOverlay()
        if (isSingleMapRidePanelActive()) {
            binding?.composeRidePanel?.visibility = View.VISIBLE
            renderActiveRideMapState(arrivingViewModel.uiState.value)
            recenterActiveRideMap()
        }

        lifecycleScope.launch {
            var address = addressFromState
            if (address.isBlank() && lat != 0.0 && lng != 0.0) {
                // Fetch address in background
                address = AddressUtil.fetchAddressAsync(lat, lng)
            }

            // Fallback if network fails
            if (address.isBlank() && lat != 0.0 && lng != 0.0) {
                address = "($lat, $lng)"
            }

            // ArrivingViewModel handles its own dispatcher/UI updates safely
            if (isSource) {
                arrivingViewModel.updatePickupLocation(lat, lng, address)
            } else {
                arrivingViewModel.updateDestination(lat, lng, address)
            }
        }
    }

    private fun onPlacePickerMyLocationClick() {
        if (currentLatitude == 0.0 && Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
            currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
            currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
        }
        val currentLocation = LatLng(currentLatitude, currentLongitude)
        mMap!!.animateCamera(
            CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f),
            800,
            null
        )
    }

    @RequiresPermission(allOf = [permission.ACCESS_FINE_LOCATION, permission.ACCESS_COARSE_LOCATION])
    private fun onPlacePickerConfirmClick() {
        // Hide compose overlay and clear place text
        placePickerState.isVisible = false
        binding!!.composePlacePicker.visibility = View.GONE

        // Disable blue dot when exiting Set on map
        mMap?.isMyLocationEnabled = false

        if (mMap != null) {
            val cameraTarget = mMap!!.cameraPosition.target
            selectedLatSetOnMap = cameraTarget.latitude
            selectedLongSetOnMap = cameraTarget.longitude
            logger.d("SetOnMap: Confirm - using camera lat=${cameraTarget.latitude}, lng=${cameraTarget.longitude}")
        }

        placePickerState.placeName = ""
        placePickerState.placeAddress = ""

        // Prevent setText from triggering search
        skipNextSearchTrigger = true

        // Restore the Compose Where-To card
        showComposeWhereToSheet(true)
        forceComposeReLayout()

        val capturedFocus = currentEditFocus
        val capturedTarget = editMapTarget

        lifecycleScope.launch {
            if (selectedPlaceSetOnMap.isEmpty() && selectedLatSetOnMap != 0.0 && selectedLongSetOnMap != 0.0) {
                logger.d("SetOnMap: Confirm - address empty, doing async geocode for lat=$selectedLatSetOnMap, lng=$selectedLongSetOnMap")
                val fallbackAddr = getString(R.string.selected_location)
                withContext(Dispatchers.Main) {
                    selectedPlaceSetOnMap = fallbackAddr
                    proceedWithPlacePickerConfirmation()
                }

                val asyncAddress =
                    AddressUtil.fetchAddressAsync(selectedLatSetOnMap, selectedLongSetOnMap)
                if (asyncAddress.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        selectedPlaceSetOnMap = asyncAddress
                        // Use explicit target if available (from marker click), otherwise fallback to focus (from typing flow)
                        val isSourceUpdate =
                            capturedTarget == EditMapTarget.SOURCE || (capturedTarget == EditMapTarget.NONE && !capturedFocus)

                        if (isSourceUpdate) {
                            // Source/pickup was being edited — update source only
                            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, asyncAddress)
                            Preferences.save(
                                mContext,
                                Preferences.KEY_SOURCE_NAME_SHORT,
                                asyncAddress
                            )
                            Preferences.save(mContext, Preferences.KEY_SOURCE_SOURCE, "SET_ON_MAP")
                            Preferences.save(mContext, Preferences.KEY_SELECTED_SOURCE_DISPLAY_NAME, asyncAddress)
                            Preferences.save(mContext, Preferences.KEY_SELECTED_SOURCE_FULL_ADDRESS, asyncAddress)
                            whereToState = whereToState.copy(sourceText = asyncAddress)
                            skipNextSearchTrigger = true
                            binding!!.includeHomeInitial.editTextSearchInitial.setText(asyncAddress)
                        } else {
                            // Destination was being edited — update destination only
                            Preferences.save(
                                mContext,
                                Preferences.KEY_DESTINATION_NAME,
                                asyncAddress
                            )
                            Preferences.save(
                                mContext,
                                Preferences.KEY_DESTINATION_NAME_SHORT,
                                asyncAddress
                            )
                            whereToState = whereToState.copy(destinationText = asyncAddress)
                            skipNextSearchTrigger = true
                            binding!!.includeHomeInitial.editTextSearchDestInitial.setText(
                                asyncAddress
                            )
                            destinationSearchText = asyncAddress
                            if (binding?.includeFindDriver?.relativeFindDriver?.visibility == View.VISIBLE) {
                                binding?.includeFindDriver?.textViewDestSearchNew?.text =
                                    asyncAddress
                            }
                        }
                        logger.d("SetOnMap: Confirm - got address from async geocode '$asyncAddress' (capturedFocus=$capturedFocus)")
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    proceedWithPlacePickerConfirmation()
                }
            }
            withContext(Dispatchers.Main) { skipNextSearchTrigger = false }
        }
    }

    private fun proceedWithPlacePickerConfirmation() {
        android.util.Log.d(
            "SET_ON_MAP_APPLY_BEFORE",
            "🗺️ sourceName='${whereToState.sourceText}', sourceLatLng=($sourceLatitude,$sourceLongitude), destinationName='${whereToState.destinationText}', destinationLatLng=($destinationLatitude,$destinationLongitude)"
        )
        logger.d("SetOnMap: Confirm - manageState=$manageState, lat=$selectedLatSetOnMap, lng=$selectedLongSetOnMap, place='$selectedPlaceSetOnMap'")

        if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.VISIBLE)
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, selectedLatSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, selectedLongSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, selectedPlaceSetOnMap)
            updatePickupManualSelection(true)

            sourceLatitude = selectedLatSetOnMap
            sourceLongitude = selectedLongSetOnMap
            logger.d("SetOnMap: OPEN_PLACE_SOURCE - srcLat=$sourceLatitude, srcLng=$sourceLongitude, name='$selectedPlaceSetOnMap'")

            // Clear destination — user only picked a pickup, destination must be chosen separately
            destinationLatitude = 0.0
            destinationLongitude = 0.0
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, "0.0")
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, "0.0")
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, "")
            AddressUtil.syncDestinationAddress(mContext, "")
            binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")

            Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
            Preferences.saveInt(
                mContext,
                Preferences.SELECTED_PLACE_LENGTH,
                selectedPlaceSetOnMap.length
            )
            binding!!.includeHomeInitial.editTextSearchInitial.setText(selectedPlaceSetOnMap)
            currentEditFocus = true  // Move active context to destination
            whereToState = whereToState.copy(
                sourceText = selectedPlaceSetOnMap,
                destinationText = "",
                showCurrentLocation = false,
                isSearching = false,
                sourceSearchResults = emptyList(),
                destinationSearchResults = emptyList(),
                sourceHasTyped = false,
                destinationHasTyped = false,
                isPickupUsingCurrentLocation = false,
                requestDestinationFocus = true
            )

            selectedSourceLocation = com.inride.client.domain.models.LocationModel(
                address = selectedPlaceSetOnMap,
                lat = selectedLatSetOnMap,
                lng = selectedLongSetOnMap
            )

            android.util.Log.d(
                "SET_ON_MAP_CONFIRMED",
                "✅ target=SOURCE, confirmedAddress='$selectedPlaceSetOnMap', confirmedLatLng=($selectedLatSetOnMap,$selectedLongSetOnMap)"
            )
        } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST) {
            Preferences.save(
                mContext,
                Preferences.KEY_DESTINATION_LAT,
                selectedLatSetOnMap.toString()
            )
            Preferences.save(
                mContext,
                Preferences.KEY_DESTINATION_LONG,
                selectedLongSetOnMap.toString()
            )
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, selectedPlaceSetOnMap)

            Preferences.save(mContext, Preferences.KEY_DESTINATION_SOURCE, "SET_ON_MAP")
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME, selectedPlaceSetOnMap)
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS, selectedPlaceSetOnMap)
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LAT, selectedLatSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LNG, selectedLongSetOnMap.toString())

            android.util.Log.d(
                "DESTINATION_SELECTION_FLOW",
                "source=SET_ON_MAP\n" +
                "place_name=$selectedPlaceSetOnMap\n" +
                "selected_destination_address=$selectedPlaceSetOnMap\n" +
                "lat=$selectedLatSetOnMap\n" +
                "lng=$selectedLongSetOnMap\n" +
                "reverse_geocode_allowed=true"
            )

            logger.d("SetOnMap: OPEN_PLACE_DEST - destLat=$selectedLatSetOnMap, destLng=$selectedLongSetOnMap, srcLat=$sourceLatitude, srcLng=$sourceLongitude")

            Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
            Preferences.saveInt(
                mContext,
                Preferences.SELECTED_PLACE_LENGTH,
                selectedPlaceSetOnMap.length
            )
            destinationLatitude = selectedLatSetOnMap
            destinationLongitude = selectedLongSetOnMap

            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "find_driver_received_updated_destination - lat: $selectedLatSetOnMap, lng: $selectedLongSetOnMap"
            )

            // Set destination search text immediately so it's ready when vehicle listing shows
            destinationSearchText = selectedPlaceSetOnMap
            logger.d("SetOnMap: OPEN_PLACE_DEST - destinationSearchText='$destinationSearchText', selectedPlaceSetOnMap='$selectedPlaceSetOnMap'")
            hideBusyBanner()
            setFindDriverPanelVisibility(true)

            // Ensure source has valid coordinates before opening vehicle listing
            val srcLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT) ?: "0.0"
            if (srcLat == "0.0" || srcLat.isEmpty()) {
                if (currentLatitude != 0.0) {
                    val resolvedAddr =
                        Preferences.get(mContext, Preferences.KEY_CURRENT_LOCATION) ?: ""
                    Preferences.save(
                        mContext,
                        Preferences.KEY_SOURCE_LAT,
                        currentLatitude.toString()
                    )
                    Preferences.save(
                        mContext,
                        Preferences.KEY_SOURCE_LONG,
                        currentLongitude.toString()
                    )
                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, resolvedAddr)
                    sourceLatitude = currentLatitude
                    sourceLongitude = currentLongitude
                }
            }

            selectedDestinationLocation = com.inride.client.domain.models.LocationModel(
                address = selectedPlaceSetOnMap,
                lat = selectedLatSetOnMap,
                lng = selectedLongSetOnMap
            )

            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "destination_confirmed - confirmed_address: $selectedPlaceSetOnMap, confirmed_lat: $selectedLatSetOnMap, confirmed_lng: $selectedLongSetOnMap"
            )

            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "returning_to_find_driver - lat: $selectedLatSetOnMap, lng: $selectedLongSetOnMap"
            )

            // Transition directly to Find Driver screen instead of showing WhereTo briefly (Requirement)
            openFindADriverScreen("OPEN_PLACE_DEST")

            android.util.Log.d(
                "SET_ON_MAP_CONFIRMED",
                "✅ target=DESTINATION, confirmedAddress='$selectedPlaceSetOnMap', confirmedLatLng=($selectedLatSetOnMap,$selectedLongSetOnMap)"
            )

        } else if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER) {
            val oldPickupLat = sourceLatitude
            val oldPickupLng = sourceLongitude
            val isPickupChanged = oldPickupLat != selectedLatSetOnMap || oldPickupLng != selectedLongSetOnMap

            if (isPickupChanged) {
                // Clear driverLookupState
                driverLookupState = com.inride.client.presentation.home.DriverLookupState(
                    pickupLat = 0.0,
                    pickupLng = 0.0,
                    driverListCount = -1,
                    isDriverAvailable = false,
                    timestamp = 0L,
                    requestId = driverLookupState.requestId,
                    drivers = emptyList()
                )
                // Clear lastDriverLookupTimestamp
                lastDriverLookupTimestamp = 0L
                // Clear lastLookupLatitude and lastLookupLongitude
                lastLookupLatitude = 0.0
                lastLookupLongitude = 0.0

                // Clear SharedPreferences region cache
                Preferences.save(mContext, "KEY_REGIONS_CACHE", "")
                Preferences.save(mContext, "KEY_REGIONS_CACHE_LAT", "0.0")
                Preferences.save(mContext, "KEY_REGIONS_CACHE_LNG", "0.0")

                // Clear memory region lists
                regions.clear()
                Oldregions.clear()
                Secondregions.clear()
            }

            setFindDriverPanelVisibility(true)
            binding!!.menuImgView.visibility = View.GONE
            binding!!.txtMainHeading.visibility = View.GONE
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.GONE)
            MarkerHelper().clearCustomerMarkers(markersCustomers)
            if (pathToDropLocationPolyline != null) {
                pathToDropLocationPolyline!!.remove()
            }

            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, selectedLatSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, selectedLongSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, selectedPlaceSetOnMap)
            updatePickupManualSelection(true)

            Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
            Preferences.saveInt(
                mContext,
                Preferences.SELECTED_PLACE_LENGTH,
                selectedPlaceSetOnMap.length
            )
            binding!!.includeHomeInitial.editTextSearchInitial.setText(selectedPlaceSetOnMap)
            whereToState = whereToState.copy(sourceText = selectedPlaceSetOnMap)
            sourceLatitude = selectedLatSetOnMap
            sourceLongitude = selectedLongSetOnMap

            selectedSourceLocation = com.inride.client.domain.models.LocationModel(
                address = selectedPlaceSetOnMap,
                lat = selectedLatSetOnMap,
                lng = selectedLongSetOnMap
            )

            // Log PICKUP_SET_ON_MAP_FLOW
            android.util.Log.d(
                "PICKUP_SET_ON_MAP_FLOW",
                "confirm_clicked=true\nnew_pickup_lat=$selectedLatSetOnMap\nnew_pickup_lng=$selectedLongSetOnMap\nnew_pickup_address=$selectedPlaceSetOnMap\nresult_returned_to_find_driver=true"
            )

            // Log FIND_DRIVER_PICKUP_UPDATE
            android.util.Log.d(
                "FIND_DRIVER_PICKUP_UPDATE",
                "old_pickup_lat=$oldPickupLat\nold_pickup_lng=$oldPickupLng\nnew_pickup_lat=$selectedLatSetOnMap\nnew_pickup_lng=$selectedLongSetOnMap\npickup_changed=$isPickupChanged\npickup_marker_updated=true\nold_eta_cache_cleared=$isPickupChanged\nget_region_fare_called=true"
            )

            openFindADriverScreen("OPEN_PLACE_SOURCE_MAPMARKER", "SET_ON_MAP_PICKUP_CHANGE")

            android.util.Log.d(
                "SET_ON_MAP_CONFIRMED",
                "✅ target=SOURCE, confirmedAddress='$selectedPlaceSetOnMap', confirmedLatLng=($selectedLatSetOnMap,$selectedLongSetOnMap)"
            )

            android.util.Log.d(
                "ROUTE_UPDATED_AFTER_SET_ON_MAP",
                "🗺️ sourceName='${selectedSourceLocation?.address}', sourceLatLng=(${selectedSourceLocation?.lat},${selectedSourceLocation?.lng}), destinationName='${selectedDestinationLocation?.address}', destinationLatLng=(${selectedDestinationLocation?.lat},${selectedDestinationLocation?.lng})"
            )

        } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
            setFindDriverPanelVisibility(true)
            binding!!.includeFindDriver.relativeFindDriver.isEnabled = true
            binding!!.menuImgView.visibility = View.GONE
            binding!!.txtMainHeading.visibility = View.GONE
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.GONE)
            MarkerHelper().clearCustomerMarkers(markersCustomers)
            if (pathToDropLocationPolyline != null) {
                pathToDropLocationPolyline!!.remove()
            }
            Preferences.save(
                mContext,
                Preferences.KEY_DESTINATION_LAT,
                selectedLatSetOnMap.toString()
            )
            Preferences.save(
                mContext,
                Preferences.KEY_DESTINATION_LONG,
                selectedLongSetOnMap.toString()
            )
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, selectedPlaceSetOnMap)

            Preferences.save(mContext, Preferences.KEY_DESTINATION_SOURCE, "SET_ON_MAP")
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME, selectedPlaceSetOnMap)
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS, selectedPlaceSetOnMap)
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LAT, selectedLatSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_SELECTED_DEST_LNG, selectedLongSetOnMap.toString())

            android.util.Log.d(
                "DESTINATION_SELECTION_FLOW",
                "source=SET_ON_MAP\n" +
                "place_name=$selectedPlaceSetOnMap\n" +
                "selected_destination_address=$selectedPlaceSetOnMap\n" +
                "lat=$selectedLatSetOnMap\n" +
                "lng=$selectedLongSetOnMap\n" +
                "reverse_geocode_allowed=true"
            )

            Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
            Preferences.saveInt(
                mContext,
                Preferences.SELECTED_PLACE_LENGTH,
                selectedPlaceSetOnMap.length
            )
            binding!!.includeHomeInitial.editTextSearchDestInitial.setText(selectedPlaceSetOnMap)
            whereToState = whereToState.copy(destinationText = selectedPlaceSetOnMap)
            destinationLatitude = selectedLatSetOnMap
            destinationLongitude = selectedLongSetOnMap

            // Set destination search text immediately so it's ready when vehicle listing shows
            destinationSearchText = selectedPlaceSetOnMap
            logger.d("SetOnMap: OPEN_PLACE_DEST_MAPMARKER - destinationSearchText='$destinationSearchText'")

            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "find_driver_received_updated_destination - lat: $selectedLatSetOnMap, lng: $selectedLongSetOnMap"
            )

            selectedDestinationLocation = com.inride.client.domain.models.LocationModel(
                address = selectedPlaceSetOnMap,
                lat = selectedLatSetOnMap,
                lng = selectedLongSetOnMap
            )

            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "destination_confirmed - confirmed_address: $selectedPlaceSetOnMap, confirmed_lat: $selectedLatSetOnMap, confirmed_lng: $selectedLongSetOnMap"
            )

            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "returning_to_find_driver - lat: $selectedLatSetOnMap, lng: $selectedLongSetOnMap"
            )

            openFindADriverScreen("OPEN_PLACE_DEST_MAPMARKER")

            android.util.Log.d(
                "SET_ON_MAP_CONFIRMED",
                "✅ target=DESTINATION, confirmedAddress='$selectedPlaceSetOnMap', confirmedLatLng=($selectedLatSetOnMap,$selectedLongSetOnMap)"
            )

            android.util.Log.d(
                "ROUTE_UPDATED_AFTER_SET_ON_MAP",
                "🗺️ sourceName='${selectedSourceLocation?.address}', sourceLatLng=(${selectedSourceLocation?.lat},${selectedSourceLocation?.lng}), destinationName='${selectedDestinationLocation?.address}', destinationLatLng=(${selectedDestinationLocation?.lat},${selectedDestinationLocation?.lng})"
            )
        }

        editMapTarget = EditMapTarget.NONE
        android.util.Log.d(
            "SET_ON_MAP_APPLY_AFTER",
            "🗺️ sourceName='${whereToState.sourceText}', sourceLatLng=($sourceLatitude,$sourceLongitude), destinationName='${whereToState.destinationText}', destinationLatLng=($destinationLatitude,$destinationLongitude)"
        )

        // Reset search trigger flag handled in coroutine
    }


    private fun onPlacePickerNoRegionConfirmClick() {
        // Same as confirm click for no-region case
        onPlacePickerConfirmClick()
    }

    private fun onPlacePickerBackClick() {
        // Hide compose overlay
        placePickerState.isVisible = false
        binding!!.composePlacePicker.visibility = View.GONE

        // Disable blue dot when exiting Set on map
        mMap?.isMyLocationEnabled = false

        binding!!.drawerLayout.fitsSystemWindows = true
        updateNativeRecenterVisibility(true)
        binding!!.includeMapIcon.googleLogo.visibility = View.GONE
        binding!!.rrBlurToolbar.visibility = View.VISIBLE

        // Restore the Compose Where-To card that was hidden when place picker opened
        showComposeWhereToSheet(true)
        forceComposeReLayout()

        binding!!.menuImgView.visibility = View.VISIBLE
        binding!!.txtMainHeading.visibility = View.VISIBLE
        updateHamburgerVisibilityForCurrentScreen()

        // Restore blue dot state — set to false to ensure it ONLY appears in Set on map screen (Requirement)
        mMap?.isMyLocationEnabled = false


        if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.VISIBLE)

            if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            }
            val currentLocation = LatLng(currentLatitude, currentLongitude)
            val padding = (screenHeight / 100.0f).toInt() * 42
            mMap!!.setPadding(0, 0, 150, padding)
            mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null
            )
        } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST) {
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.VISIBLE)
            binding!!.menuImgView.visibility = View.VISIBLE
            binding!!.txtMainHeading.visibility = View.VISIBLE

            if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            }
            val currentLocation = LatLng(currentLatitude, currentLongitude)
            val padding = (screenHeight / 100.0f).toInt() * 42
            mMap!!.setPadding(0, 0, 150, padding)
            mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null
            )
        } else if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER) {
            setFindDriverPanelVisibility(true)
            binding!!.includeFindDriver.relativeFindDriver.isEnabled = true
            binding!!.menuImgView.visibility = View.GONE
            binding!!.txtMainHeading.visibility = View.GONE
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.GONE)
            if (markersCustomers.isNotEmpty()) {
                markersCustomers[0].isVisible = true
                markersCustomers[1].isVisible = true
            }
            if (pathToDropLocationPolyline != null) {
                pathToDropLocationPolyline!!.isVisible = true
            }
            // Restore nearby driver markers
            if (mDriverList != null && mDriverList!!.isNotEmpty()) {
                for (driver in mDriverList!!) {
                    driver?.marker?.isVisible = true
                }
            }

            Handler(Looper.getMainLooper()).postDelayed({
                val sourceLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT).toDouble()
                val sourceLong = Preferences.get(mContext, Preferences.KEY_SOURCE_LONG).toDouble()
                val sourceLocation = LatLng(sourceLat, sourceLong)

                val destinationLat =
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT).toDouble()
                val destinationLong =
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG).toDouble()
                val destinationLocation = LatLng(destinationLat, destinationLong)

                val builder = LatLngBounds.Builder()
                builder.include(sourceLocation).include(destinationLocation)

                val bottom = (screenHeight / 100.0f).toInt() * 35
                val top = (screenHeight / 100.0f).toInt() * 20
                val padding = (screenHeight / 100.0f).toInt() * 12

                mMap!!.setPadding(150, top, 150, bottom)
                mMap!!.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null
                )
            }, 1000)
        } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
            setFindDriverPanelVisibility(true)
            binding!!.includeFindDriver.relativeFindDriver.isEnabled = true
            binding!!.menuImgView.visibility = View.GONE
            binding!!.txtMainHeading.visibility = View.GONE
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.GONE)
            if (markersCustomers.size > 0) {
                markersCustomers[0].isVisible = true
                markersCustomers[1].isVisible = true
            }
            if (pathToDropLocationPolyline != null) {
                pathToDropLocationPolyline!!.isVisible = true
            }
            // Restore nearby driver markers
            if (mDriverList != null && mDriverList!!.isNotEmpty()) {
                for (driver in mDriverList!!) {
                    driver?.marker?.isVisible = true
                }
            }

            Handler(Looper.getMainLooper()).postDelayed({
                val sourceLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT).toDouble()
                val sourceLong = Preferences.get(mContext, Preferences.KEY_SOURCE_LONG).toDouble()
                val sourceLocation = LatLng(sourceLat, sourceLong)

                val destinationLat =
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT).toDouble()
                val destinationLong =
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG).toDouble()
                val destinationLocation = LatLng(destinationLat, destinationLong)

                val builder = LatLngBounds.Builder()
                builder.include(sourceLocation).include(destinationLocation)

                val bottom = (screenHeight / 100.0f).toInt() * 45
                val top = (screenHeight / 100.0f).toInt() * 20
                val padding = (screenHeight / 100.0f).toInt() * 12

                mMap!!.setPadding(150, top, 150, bottom)
                mMap!!.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null
                )
            }, 1000)
        }
        updateHamburgerVisibilityForCurrentScreen()
    }

    /**
     * Public bridge for helper classes to trigger Set On Map back behavior.
     */
    fun handlePlacePickerBackPress() {
        if (isRidePlacePickerSession) {
            onRidePlacePickerBackClick()
        } else {
            onPlacePickerBackClick()
        }
    }

    /** Check if the Compose place picker overlay is visible */
    fun isComposePlacePickerVisible(): Boolean = placePickerState.isVisible


    /** Update Compose place picker with geocode data (called from OpenStreetGeoCodeHelper). */
    fun updatePlacePickerComposeData(placeName: String, placeAddress: String) {
        if (isComposePlacePickerVisible()) {
            placePickerState.isLoading = false
            placePickerState.isNoRegion = false
            // In ride-picker sessions (e.g. Update Current Location), isSource is already
            // set correctly by the caller. Don't let the geocode callback overwrite it with
            // currentEditFocus, which is unrelated in the arriving flow.
            if (!isRidePlacePickerSession) {
                placePickerState.isSource = manageState == ApiResponseFlags.OPEN_PLACE_SOURCE
            }
            placePickerState.placeName = placeName
            placePickerState.placeAddress = placeAddress
        }
    }

    /** Show no-region state on Compose place picker */
    fun updatePlacePickerComposeNoRegion(title: String, subtitle: String) {
        if (isComposePlacePickerVisible()) {
            placePickerState.isLoading = false
            placePickerState.isNoRegion = true
            placePickerState.noRegionTitle = title
            placePickerState.noRegionSubTitle = subtitle
            placePickerState.isSource = currentEditFocus
        }
    }

    fun updatePaymentState() {
        val paymentMode = if (paymentPrereference == "1") {
            getString(R.string.cash_payment)
        } else {
            getString(R.string.wallet_payment)
        }
        val iconRes = if (paymentPrereference == "1") {
            R.drawable.ic_cash_new
        } else {
            R.drawable.ic_cash_new // wallet icon - use same for now
        }
        paymentUiState = paymentUiState.copy(
            paymentMode = paymentMode,
            paymentIconRes = iconRes
        )
    }

    fun showBusyBanner(title: String) {
        binding?.includeFindDriver?.let { include ->
            include.tvNoRegionTitle.text = title
            include.llNoRegionFound.visibility = View.VISIBLE

            include.llNoRegionFound.post {
                updateBusyBannerPosition("VEHICLE_BUSY")
                mapHelper.updateFindDriverCameraBounds("BusyBannerShown")
            }

            // Auto-hide after 4.5 seconds
            include.llNoRegionFound.removeCallbacks(hideBusyBannerRunnable)
            include.llNoRegionFound.postDelayed(hideBusyBannerRunnable, 4500L)
        }
    }

    private data class FindDriverSpacingSnapshot(
        val promoStripVisible: Boolean,
        val cashbackStripVisible: Boolean,
        val promoProgressVisible: Boolean,
        val bottomSheetTop: Int,
        val anchor: String,
        val anchorTop: Int,
        val busyBannerBottomMargin: Int,
        val resolvedBannerTop: Int,
        val bannerHeight: Int,
        val bannerMarginUpdated: Boolean = false
    )

    private fun buildFindDriverSpacingSnapshot(): FindDriverSpacingSnapshot? {
        val include = binding?.includeFindDriver ?: return null
        val bannerParent = include.llNoRegionFound.parent as? View ?: return null
        if (bannerParent.height <= 0 || include.slidingLayoutConfirm.height <= 0) return null

        val density = resources.displayMetrics.density
        val gap = (8 * density).toInt()
        val bannerHeight = include.llNoRegionFound.height.takeIf { it > 0 }
            ?: (44 * density).toInt()

        val parentLoc = IntArray(2)
        bannerParent.getLocationOnScreen(parentLoc)
        val sheetLoc = IntArray(2)
        include.slidingLayoutConfirm.getLocationOnScreen(sheetLoc)

        val sheetTopInParent = (sheetLoc[1] - parentLoc[1]).coerceIn(0, bannerParent.height)
        val promoStripVisible = include.composePromoBanner.visibility == View.VISIBLE &&
            include.composePromoBanner.height > 0
        val cashbackStripVisible = include.swipeLayoutDriver.visibility == View.VISIBLE &&
            include.llCashBackDriver.visibility == View.VISIBLE &&
            include.swipeLayoutDriver.height > 0
        val promoProgressVisible = promoStripVisible && promoBannerState.showProgress

        data class AnchorCandidate(val anchor: String, val topInParent: Int)
        val anchorCandidates = mutableListOf<AnchorCandidate>()

        if (promoStripVisible) {
            val promoLoc = IntArray(2)
            include.composePromoBanner.getLocationOnScreen(promoLoc)
            anchorCandidates += AnchorCandidate(
                anchor = "ABOVE_PROMO_STRIP",
                topInParent = (promoLoc[1] - parentLoc[1]).coerceIn(0, bannerParent.height)
            )
        }

        if (cashbackStripVisible) {
            val cashbackLoc = IntArray(2)
            include.swipeLayoutDriver.getLocationOnScreen(cashbackLoc)
            anchorCandidates += AnchorCandidate(
                anchor = "ABOVE_PROMO_STRIP",
                topInParent = (cashbackLoc[1] - parentLoc[1]).coerceIn(0, bannerParent.height)
            )
        }

        if (include.composeChasingPromoBanner.visibility == View.VISIBLE &&
            include.composeChasingPromoBanner.height > 0
        ) {
            val chasingLoc = IntArray(2)
            include.composeChasingPromoBanner.getLocationOnScreen(chasingLoc)
            anchorCandidates += AnchorCandidate(
                anchor = "ABOVE_PROMO_STRIP",
                topInParent = (chasingLoc[1] - parentLoc[1]).coerceIn(0, bannerParent.height)
            )
        }

        val selectedAnchor = anchorCandidates.minByOrNull { it.topInParent }
        val anchorTop = selectedAnchor?.topInParent ?: sheetTopInParent
        val anchorName = selectedAnchor?.anchor ?: "ABOVE_BOTTOM_SHEET"
        val bottomMargin = (bannerParent.height - anchorTop + gap).coerceAtLeast(gap)
        val bannerTop = (anchorTop - gap - bannerHeight).coerceAtLeast(0)

        return FindDriverSpacingSnapshot(
            promoStripVisible = promoStripVisible,
            cashbackStripVisible = cashbackStripVisible,
            promoProgressVisible = promoProgressVisible,
            bottomSheetTop = sheetTopInParent,
            anchor = anchorName,
            anchorTop = anchorTop,
            busyBannerBottomMargin = bottomMargin,
            resolvedBannerTop = bannerTop,
            bannerHeight = bannerHeight
        )
    }

    private val hideBusyBannerRunnable = Runnable {
        hideBusyBanner()
    }

    fun hideBusyBanner() {
        binding?.includeFindDriver?.let { include ->
            if (include.llNoRegionFound.visibility == View.VISIBLE) {
                include.llNoRegionFound.visibility = View.GONE
                include.llNoRegionFound.removeCallbacks(hideBusyBannerRunnable)
                mapHelper.updateFindDriverCameraBounds("BusyBannerHidden")
                updateBusyBannerPosition("BUSY_BANNER_HIDDEN")
            }
        }
    }

    fun updateBannerStacking() {
        // No-op: llNoRegionFound is now a standalone view independent of llFloatingOverlays.
        // Spacer and stacking logic are no longer needed.
    }

    fun updateBusyBannerPosition(reason: String) {
        val include = binding?.includeFindDriver ?: return
        var spacing = buildFindDriverSpacingSnapshot()
        var busyBannerMarginUpdated = false

        if (include.llNoRegionFound.visibility == View.VISIBLE && spacing != null) {
            val params = include.llNoRegionFound.layoutParams as? RelativeLayout.LayoutParams
            if (params != null && params.bottomMargin != spacing.busyBannerBottomMargin) {
                params.bottomMargin = spacing.busyBannerBottomMargin
                include.llNoRegionFound.layoutParams = params
                busyBannerMarginUpdated = true
            }
            if (include.llNoRegionFound.translationY != 0f) {
                include.llNoRegionFound.translationY = 0f
                busyBannerMarginUpdated = true
            }
        }

        if (busyBannerMarginUpdated) {
            include.llNoRegionFound.requestLayout()
        }
        spacing = spacing?.copy(bannerMarginUpdated = busyBannerMarginUpdated)

        android.util.Log.d(
            "FIND_DRIVER_LAYOUT_FLOW",
            "reason=$reason\n" +
            "promo_strip_visible=${spacing?.promoStripVisible ?: (include.composePromoBanner.visibility == View.VISIBLE)}\n" +
            "bottom_sheet_recalculated=true\n" +
            "busy_banner_margin_updated=$busyBannerMarginUpdated"
        )

        if (include.llNoRegionFound.visibility == View.VISIBLE && spacing != null) {
            val fullTitle = include.tvNoRegionTitle.text?.toString().orEmpty()
            val categoryName = fullTitle.substringBefore(" ${getString(R.string.cars_busy)}").ifBlank {
                fullTitle
            }
            android.util.Log.d(
                "FIND_DRIVER_BUSY_BANNER",
                "reason=$reason\n" +
                "category=$categoryName\n" +
                "promo_strip_visible=${spacing.promoStripVisible}\n" +
                "cashback_strip_visible=${spacing.cashbackStripVisible}\n" +
                "promo_progress_visible=${spacing.promoProgressVisible}\n" +
                "anchor=${spacing.anchor}\n" +
                "banner_margin_updated=${spacing.bannerMarginUpdated}\n" +
                "overlap_prevented=true\n" +
                "top_margin=${spacing.resolvedBannerTop}\n" +
                "bottom_margin=${spacing.busyBannerBottomMargin}\n" +
                "bottom_sheet_top=${spacing.bottomSheetTop}"
            )
        }
    }

    fun updateFindDriverDynamicSpacing(reason: String) {
        updateBusyBannerPosition(reason)
    }


    companion object {
        private const val ALL_PERMISSIONS_RESULT = 101
        var behaviorInitial: BottomSheetBehavior<*>? = null
        var whereToKeyboardMode: WhereToKeyboardMode? = null

        // Local dedup for handleDriverCancelledRide — intentionally separate from
        // GCMIntentService.driverCancelDedupeMap so that GCMIntentService processing the FCM
        // push never pre-marks the key and blocks HomeActivity from calling startReallocation.
        private val localCancelDedupeMap = mutableMapOf<String, Long>()
        private const val LOCAL_CANCEL_DEDUP_WINDOW_MS = 8_000L

        fun isLocalCancelDuplicate(engagementId: String, flag: Int): Boolean {
            val key = "$engagementId:$flag"
            val now = System.currentTimeMillis()
            val last = localCancelDedupeMap[key] ?: 0L
            return if (now - last < LOCAL_CANCEL_DEDUP_WINDOW_MS) {
                true
            } else {
                localCancelDedupeMap[key] = now
                false
            }
        }
    }
}
