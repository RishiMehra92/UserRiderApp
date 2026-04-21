package com.inride.client.presentation.home

import android.Manifest.permission
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.text.Editable
import android.text.TextWatcher
import android.util.DisplayMetrics
import com.inride.client.core.util.AppLogger
import android.view.Menu
import android.view.MotionEvent
import android.view.View
import android.view.View.OnFocusChangeListener
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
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
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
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
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.core.common.TopSheetBehavior
import com.inride.client.core.common.TouchableMapFragment
import com.inride.client.core.common.WhereToKeyboardMode
import com.inride.client.databinding.ActivityHomeBinding
import com.inride.client.core.location.IBaseLocationListener
import com.inride.client.presentation.wallet.AddDifferenceWalletActivity
import com.inride.client.presentation.wallet.WalletBalanceActivity
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.socket.CustomerRequestSocket
import com.makeramen.roundedimageview.RoundedImageView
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
import com.inride.client.presentation.home.ui.BottomPaymentBar
import com.inride.client.presentation.home.ui.PaymentUiState
import com.inride.client.presentation.home.ui.InAppStoryViewer
import com.inride.client.presentation.home.ui.StoryItem
import com.inride.client.presentation.home.ui.SearchResultItem
import com.inride.client.presentation.home.ui.RegionDetailBottomSheet
import com.inride.client.presentation.home.ui.PlacePickerOverlay
import com.inride.client.presentation.home.ui.PlacePickerState
import android.view.Gravity
import com.inride.client.presentation.theme.InRideTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import android.view.ViewGroup
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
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
import kotlinx.coroutines.launch
import com.inride.client.core.base.BaseResult
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.Utils
import com.inride.client.data.cache.ApiCacheManager
import com.inride.client.presentation.addplace.AddPlaceActivity
import com.inride.client.presentation.auth.account.AccountActivity
import com.inride.client.core.util.setOnSingleClickListener
import com.inride.client.core.util.setSafeOnClickListener
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.SocketDebugOverlay
import com.inride.client.core.network.socket.SocketConnectionStatusEvent
import com.inride.client.BuildConfig

@AndroidEntryPoint
class HomeActivity : BaseActivity(), OnMapReadyCallback, DrawerListener, IBaseLocationListener,
    OnMarkerClickListener {
    override val logger = AppLogger.create<HomeActivity>()

    // ── ViewModel (coroutine-based APIs) ──
    val homeViewModel: HomeViewModel by viewModels()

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
    val backButtonHelper = BackButtonHelper(this)
    val tabHelper = TabHelper(this)
    val permissionHelper = PermissionHelper(this)
    val locationDataHelper = LocationDataHelper(this)
    val userDataHelper = UserDataHelper(this)
    var binding: ActivityHomeBinding? = null
    // locationManager inherited from BaseActivity
    private var permissionsToRequest: ArrayList<String>? = null
    private val permissions: ArrayList<String> = ArrayList<String>()
    var mContext: Context = this
    var mMap: GoogleMap? = null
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
    var drawerMenuAdapter by mutableStateOf<com.inride.client.presentation.adapters.MenuListAdapter?>(null)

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
    var currentEditFocus: Boolean = true
    /** When true, the next text-change callback should NOT trigger search (programmatic setText). */
    private var skipNextSearchTrigger = false
    var isScheduleON by mutableStateOf(false)
    var isFromDriver = false
    /** When true, the next STATE_EXPANDED should keep destination instead of clearing it. */
    var isBackFromVehicleListing = false
    var isRegionFareLoading = false
    var isBackPress = false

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
    private var mapPlaceholder: ImageView? = null
    var mReciever: BroadcastReceiver? = null

    fun broadcastIntent() {
        notificationHelper.broadcastIntent()
    }

    // Find a Driver
    var isToLong: Boolean = false
    var sourceLatitude: Double = 0.0
    var destinationLatitude: Double = 0.0
    var sourceLongitude: Double = 0.0
    var destinationLongitude: Double = 0.0
    var rideTime: String = ""
    var rideDistance: String = ""

    @JvmField
    var fromDriver: Boolean = false
    var isPromoVisible: Boolean = false

    var pathToDropLocationPolylineOptions: PolylineOptions? = null
    var pathToDropLocationPolyline: Polyline? = null
    var selected_date: String? = null
    var mCurrency: String? = null

    private var composeVehicleList: androidx.compose.ui.platform.ComposeView? = null
    private var composeVehicleListSecond: androidx.compose.ui.platform.ComposeView? = null
    private var vehicleListVersion by mutableStateOf(0)
    var isVehicleSheetExpanded by mutableStateOf(false)

    // ─── busy Marker Watcher ──────────────────────────────
    // Periodically checks if any region's busy changed and auto-refreshes map markers
    private val markerWatcherHandler = Handler(android.os.Looper.getMainLooper())
    private var busyStateSnapshot: MutableMap<Int?, Boolean> = mutableMapOf()
    private var etaStateSnapshot: MutableMap<Int?, Int?> = mutableMapOf()
    private var markerWatcherRunning = false

    // State tracking for customer bubble refresh (source/dest)
    private var lastRefreshedRegionId: Int? = null
    private var lastRefreshedBusy: Boolean? = null
    private var lastRefreshedEta: Int? = null
    private var lastRefreshedSource: LatLng? = null
    private var lastRefreshedDest: LatLng? = null

    /** Reset marker tracking so next refreshDriverMarkers() always re-adds customer markers */
    fun resetLastRefreshedMarkerState() {
        lastRefreshedRegionId = null
        lastRefreshedBusy = null
        lastRefreshedEta = null
        lastRefreshedSource = null
        lastRefreshedDest = null
    }
    private val markerWatcherRunnable: Runnable = object : Runnable {
        override fun run() {
            if (!isFromDriver) {
                markerWatcherRunning = false
                return
            }
            try {
                var changed = false
                for (region in regions.filterNotNull()) {
                    val id = region.regionId
                    val oldBusy = busyStateSnapshot[id]
                    val oldEta = etaStateSnapshot[id]
                    if (oldBusy != null && (oldBusy != region.busy || oldEta != region.nearestDriverEta)) {
                        logger.d("MarkerDebug: Watcher detected change: region=${region.regionName}, isBusy: $oldBusy->${region.busy}, eta: $oldEta->${region.nearestDriverEta}")
                        changed = true
                    }
                    busyStateSnapshot[id] = region.busy
                    etaStateSnapshot[id] = region.nearestDriverEta
                }
                if (changed) {
                    logger.d("MarkerDebug Watcher triggering refreshDriverMarkers()")
                    refreshDriverMarkers()
                }
            } catch (e: Exception) {
                logger.e("MarkerDebug Watcher error", e)
            }
            markerWatcherHandler.postDelayed(this, 3000)
        }
    }

    fun startMarkerWatcher() {
        if (markerWatcherRunning) return
        markerWatcherRunning = true
        busyStateSnapshot.clear()
        etaStateSnapshot.clear()
        // Take initial snapshot
        for (region in regions.filterNotNull()) {
            busyStateSnapshot[region.regionId] = region.busy
            etaStateSnapshot[region.regionId] = region.nearestDriverEta
        }
        logger.d("MarkerDebug: Marker watcher started, initial snapshot: ${busyStateSnapshot.size} regions")
        markerWatcherHandler.postDelayed(markerWatcherRunnable, 3000)
    }

    fun stopMarkerWatcher() {
        markerWatcherRunning = false
        markerWatcherHandler.removeCallbacks(markerWatcherRunnable)
        busyStateSnapshot.clear()
        etaStateSnapshot.clear()
        logger.d("MarkerDebug: Marker watcher stopped")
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
    private var composePromoBanner: ComposeView? = null
    var promoBannerState by mutableStateOf(PromoBannerUiState())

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

    // ─── No Region Driver Helper (self-contained state + overlay) ──
    val noRegionDriverHelper by lazy {
        NoRegionDriverHelper(this) {
            // Reset route state so next destination search starts clean
            isToLong = false
            isFromDriver = false
            rideTime = ""
            rideDistance = ""
            appliedPromo = 0
            for (r in regions) r?.promo_applied = 0
            for (r in Oldregions) r?.promo_applied = 0
            for (r in Secondregions) r?.promo_applied = 0
            checkPromoAppliedStrip()
            binding!!.includeFindDriver.tvEnterCode.text = mContext.getString(R.string.enter_code)

            // Hide the find-driver screen so it doesn't re-trigger regionFare calls
            binding!!.includeFindDriver.relativeFindDriver.visibility = View.GONE

            WhereToHelper().whereToInitialScreen(
                fromDriver,
                appliedPromo,
                binding,
                pathToDropLocationPolyline,
                mMap,
                markersCustomers,
                mContext,
                currentLatitude,
                currentLongitude
            )
            pathToDropLocationPolyline = null
            behaviorInitial?.setState(BottomSheetBehavior.STATE_EXPANDED)
        }
    }

    // ─── Compose Place Picker Overlay State ─────────────────
    private var composePlacePicker: ComposeView? = null
    val placePickerState = PlacePickerState()

    // ─── Compose InApp Popup State ──────────────────────────
    private var composeInAppBanner: ComposeView? = null
    private var composeInAppStory: ComposeView? = null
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
    var paymentPrereference: String? = ""
    var isRideCancelByUser: String? = ""
    var isErrorShow: Boolean = true
    var firework_new: LottieAnimationView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val homeStart = System.currentTimeMillis()
        super.onCreate(savedInstanceState)
        logger.d("HomeTime: super.onCreate took ${System.currentTimeMillis() - homeStart}ms")
        // Start the service
        startService(Intent(this, AppKillService::class.java))
        if (Preferences.get(mContext, Preferences.LAST_SESSION_DATA) != "") {
            val i = Intent(mContext, StartBidActivity::class.java)
            startActivity(i)
        }

        // Early check for ride cancellation to suppress "Where To" animations/visibility
        isRideCancelByUser = intent.getStringExtra("RideCancel")
        if (isRideCancelByUser != null && !isRideCancelByUser.equals("", ignoreCase = true)) {
            isFromDriver = true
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

        // Setup Compose-based no-internet banner
        setupComposeNoInternetBanner()

        // Phase 1: Observe ViewModel coroutine results
        observeHomeViewModelStates()

        val policy = ThreadPolicy.Builder().permitAll().build()

        StrictMode.setThreadPolicy(policy)

        if (Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE) == "") {
            Preferences.save(mContext, Preferences.KEY_PAYMENT_PREFERENCE, "1")
            paymentPrereference = "1"
        } else {
            paymentPrereference = Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE)
        }

        notificationHelper.requestNotificationPermission()

        val mLocationRequest = LocationRequest.create()
        mLocationRequest.interval = 6000
        mLocationRequest.fastestInterval = 5000
        mLocationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        val mLocationCallback: LocationCallback = object : LocationCallback() {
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
        fusedLocationClient!!.requestLocationUpdates(mLocationRequest, mLocationCallback, null)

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
        binding!!.includeHomeInitial.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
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


        binding!!.includeHomeInitial.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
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


        binding!!.includeHomeInitial.tabsInside.setOnTabSelectedListener(object : OnTabSelectedListener {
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
        mapFragment = supportFragmentManager
            .findFragmentById(R.id.googleMap) as SupportMapFragment?
        mapFragment!!.getMapAsync(this)
        mapPlaceholder = findViewById(R.id.mapPlaceholder)
        startMapPlaceholderZoomOut()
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

        mapTouchFragment =
            supportFragmentManager.findFragmentById(R.id.googleMap) as TouchableMapFragment?

        logger.w("Promo: checkPromoAppliedStrip3")
        checkPromoAppliedStrip()

        val mLayoutManager2 = LinearLayoutManager(applicationContext)
        binding!!.includeHomeInitial.recyclerAutoCompleteSearch.setLayoutManager(mLayoutManager2)

        topBarAnimation = binding!!.includeHomeInitial.topBarAnimation
        behaviorInitial =
            BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeHomeInitial.slidingLayoutInital)
        topBehaviour = TopSheetBehavior.from<View>(topBarAnimation!!)

        // Bottom sheet slide-up animation (suppressed for ride-cancel to prevent UI flickering)
        if (isRideCancelByUser.isNullOrEmpty()) {
            animateWhereToBottomSheet()
        }
        binding!!.includeHomeInitial.shimmerViewHome.setShimmer(
            AlphaHighlightBuilder().setDuration(
                2000L
            ).build()
        )

        //****** Find a driver ********//
        composeDestSearchBar = binding!!.includeFindDriver.composeDestSearchBar

        setupDestSearchBarCompose()
        composeRideOptions = binding!!.includeFindDriver.composeRideOptions
        setupRideOptionsCompose()
        composePromoBanner = binding!!.includeFindDriver.composePromoBanner
        setupPromoBannerCompose()
        composeVehicleList = binding!!.includeFindDriver.composeVehicleList
        composeVehicleListSecond = binding!!.includeFindDriver.composeVehicleListSecond
        recyclerViewVehicle = composeVehicleList
        recyclerViewVehicleSecond = composeVehicleListSecond
        // Set shimmer content for vehicle list shimmer placeholder
        // Ensure lifecycle + saved-state owners are set so ComposeView can create a Recomposer
        binding!!.includeFindDriver.shimmerComposeCarList.setViewTreeLifecycleOwner(this@HomeActivity)
        binding!!.includeFindDriver.shimmerComposeCarList.setViewTreeSavedStateRegistryOwner(this@HomeActivity)
        binding!!.includeFindDriver.shimmerComposeCarList.setContent {
            InRideTheme {
                com.inride.client.presentation.shimmer.ShimmerCarList()
            }
        }
        // Set shimmer content for find driver confirm dialog shimmer
        binding!!.includeFindDriver.shimmerComposeFindDriver.setViewTreeLifecycleOwner(this@HomeActivity)
        binding!!.includeFindDriver.shimmerComposeFindDriver.setViewTreeSavedStateRegistryOwner(this@HomeActivity)
        binding!!.includeFindDriver.shimmerComposeFindDriver.setContent {
            InRideTheme {
                com.inride.client.presentation.shimmer.ShimmerFindDriverDialog()
            }
        }
        composePaymentSection = binding!!.includeFindDriver.composePaymentSection
        setupPaymentComposeSection()
        setupPromoCodeSheet()
        setupPlacePickerCompose()
        // ComposeViews don't need LayoutManager — handled by LazyColumn internally
        behaviorConfirm = BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeFindDriver.slidingLayoutConfirm)
        behaviorConfirmButton =
            BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeFindDriver.slidingLayoutBottomConfirm)
        try {
            binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_car_list).setShimmer(AlphaHighlightBuilder().setDuration(2000L).build())
            binding!!.includeFindDriver.shimmerViewContainerCarList.setShimmer(
                AlphaHighlightBuilder().setDuration(2000L).build()
            )
            binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_two).setShimmer(
                AlphaHighlightBuilder().setDuration(2000L).build()
            )
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
        // 2-state bottom sheet: collapsed (peek) → expanded (capped at 75% screen).
        // isFitToContents = true gives only collapsed + expanded (no half-expanded step).
        // maxHeight caps expansion so the sheet never goes beyond 75%.
        behaviorConfirm!!.isFitToContents = true
        behaviorConfirm!!.maxHeight = (screenHeight * 0.75f).toInt()

        val dp = resources.displayMetrics.density
        val paymentPeek = behaviorConfirmButton!!.peekHeight // from XML _170sdp
        val sdp5 = (5f * dp).toInt()

        // Content above payment bar: containerPad(8) + handle(4) + optionsGap(_5sdp) + rideOptions(~44dp) + listGap(_5sdp) + extraBuffer(2dp)
        val topStaticPx = (58 * dp).toInt() + (2 * sdp5)

        // 1 Item height = ~86dp to ensure no clipping bounds
        val singleItemPx = (86 * dp).toInt()

        val oneItemPx = topStaticPx + singleItemPx

        behaviorConfirm!!.peekHeight = paymentPeek + oneItemPx
        behaviorConfirmButton!!.maxHeight = 300 * 3
        behaviorConfirmButton!!.isDraggable = false
        // Set initial container style (no promo at startup)
        updateVehicleListContainerStyle(false)

        // Initialize shimmer variables
        shimmerLayout = binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_car_list)
        shimmer_view_container_two = binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_two)
        shimmer_view_dialog = binding!!.getRoot().findViewById<ConstraintLayout>(R.id.shimmer_view_dialog)
        shimmer_view_dialogFindDriverConfirm = binding!!.getRoot().findViewById<ConstraintLayout>(R.id.shimmer_view_dialogFindDriverConfirm)
        info_layout = binding!!.getRoot().findViewById<FrameLayout?>(R.id.info_layout)
        vvCouponCodeConfirm = binding!!.getRoot().findViewById<View?>(R.id.vvCouponCodeConfirm)
        tvCouponCode = binding!!.getRoot().findViewById<TextView?>(R.id.tvCouponCode)

        logger.d("HomeTime: before fetcurrentLocation took ${System.currentTimeMillis() - homeStart}ms")
        fetcurrentLocation()

        if (paymentPrereference == "1") {
            binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text = getString(R.string.cash_payment)
        } else {
            binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text = getString(R.string.wallet_payment)
        }
        updatePaymentState()

        if (Preferences.getInt(mContext, Preferences.KEY_IS_HOURLY_RIDE) == 1) {
            binding!!.includeFindDriver.llHourlyRide.visibility = View.VISIBLE
        } else {
            binding!!.includeFindDriver.llHourlyRide.visibility = View.GONE
        }

        sideDrawerHelper.setupDrawerClickListeners()

        binding!!.includeFindDriver.llHourlyBack.setSafeOnClickListener {
            if (isPromoVisible) {
                binding!!.includeFindDriver.swipeLayoutDriver.visibility = View.VISIBLE
                binding!!.includeFindDriver.llCashBackDriver.visibility = View.VISIBLE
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
            hidePromoBanner()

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
                mMap!!.clear()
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

        // Confirm and Back listeners now handled by Compose callbacks:
        // onPlacePickerConfirmClick() and onPlacePickerBackClick()

        binding!!.includeFindDriver.imgDestinationBack.setSafeOnClickListener {
            isFromDriver = false
            // Stop driver polling & marker watcher so they don't redraw polyline
            cancelFindDriverETATime()
            MarkerHelper().clearCustomerMarkers(markersCustomers)
            rideTime = ""
            rideDistance = ""
            if (mDriverList != null && mDriverList!!.size > 0) {
                for (driver in mDriverList!!) {
                    driver?.marker?.remove()
                }
                mDriverList!!.clear()
            }

            // Only reset source to current GPS if user hadn't selected a custom source.
            // If the user selected a specific pickup address, preserve it.
            val savedSourceName = Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) ?: ""
            if (savedSourceName.isEmpty() || savedSourceName == getString(R.string.current_location)) {
                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString())
                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString())
            }

            filterReverseGeoCodeData(false, false)
            noRegionDriverHelper.dismiss()
            appliedPromo = 0
            for (r in regions) r?.promo_applied = 0
            for (r in Oldregions) r?.promo_applied = 0
            for (r in Secondregions) r?.promo_applied = 0
            checkPromoAppliedStrip()
            binding!!.includeFindDriver.tvEnterCode.text = mContext.getString(R.string.enter_code)
            
            WhereToHelper().whereToInitialScreen(
                fromDriver,
                appliedPromo,
                binding,
                pathToDropLocationPolyline,
                mMap,
                markersCustomers,
                mContext,
                currentLatitude,
                currentLongitude
            )
            pathToDropLocationPolyline = null

            // Mark as coming back from vehicle listing so when user later expands
            // the sheet, destination is preserved instead of cleared
            isBackFromVehicleListing = true

            // Restore destination lat/lng from Preferences
            val savedDestLat = Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
            val savedDestLng = Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
            destinationLatitude = savedDestLat.toDoubleOrNull() ?: 0.0
            destinationLongitude = savedDestLng.toDoubleOrNull() ?: 0.0

            // Sync Compose state — keep destination from Preferences
            // (reuse savedSourceName from the guard check above)
            val savedDestName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
            val sourceText = if (savedSourceName.isNotEmpty()) savedSourceName
                else getString(R.string.current_location)
            whereToState = whereToState.copy(
                sourceText = sourceText,
                destinationText = savedDestName,
                isSearching = false,
                searchResults = emptyList()
            )

            // Restore tab data and sync Compose UI
            TabHelper(this).updateTabAddress()
            refreshWhereToTabs()

            // Reset bottom sheet to collapsed so it doesn't cover the menu icon
            behaviorInitial?.state = BottomSheetBehavior.STATE_COLLAPSED

            regions.clear()
            Oldregions.clear()
            Secondregions.clear()
            if (vehiclesRegionAdapter != null) {
                refreshVehicleLists()
            }
            shimmerLayout?.visibility = View.VISIBLE
            shimmerLayout?.startShimmer()
            binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.VISIBLE
            binding!!.includeFindDriver.shimmerViewContainerCarList.startShimmer()
            shimmer_view_dialogFindDriverConfirm?.visibility = View.VISIBLE
            mMap!!.clear()
            pathToDropLocationPolyline = null
            setupCurrentLocationButton()
        }
        // btnChangeRegion click is now handled by noRegionDriverHelper's onChangeDestination callback

        binding!!.includeFindDriver.imgDestinationRight.setSafeOnClickListener {
            // Stop driver polling & marker watcher so they don't redraw polyline
            cancelFindDriverETATime()
            rideTime = ""
            rideDistance = ""
            noRegionDriverHelper.dismiss()
            appliedPromo = 0
            for (r in regions) r?.promo_applied = 0
            for (r in Oldregions) r?.promo_applied = 0
            for (r in Secondregions) r?.promo_applied = 0
            checkPromoAppliedStrip()
            binding!!.includeFindDriver.tvEnterCode.text = mContext.getString(R.string.enter_code)
            
            WhereToHelper().whereToInitialScreen(
                fromDriver,
                appliedPromo,
                binding,
                pathToDropLocationPolyline,
                mMap,
                markersCustomers,
                mContext,
                currentLatitude,
                currentLongitude
            )
            pathToDropLocationPolyline = null

            // Mark as coming back from vehicle listing so openWhereToBotoomSheet()
            // preserves the selected destination instead of clearing it
            isBackFromVehicleListing = true

            // Read destination BEFORE openWhereToBotoomSheet in case the flag check
            // timing causes a race — belt-and-suspenders approach
            val destinationName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
            val sourceName = Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) ?: ""

            // Also restore destination lat/lng so handleWhereToItemClick knows dest is set
            val savedDestLat = Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
            val savedDestLng = Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
            destinationLatitude = savedDestLat.toDoubleOrNull() ?: 0.0
            destinationLongitude = savedDestLng.toDoubleOrNull() ?: 0.0

            // Open Where To sheet with destination focused since user clicked edit
            openWhereToBotoomSheet(focusDestination = true)

            fromDriver = true

            // Sync destination text in both XML and Compose state
            binding!!.includeHomeInitial.editTextSearchDestInitial.setText(destinationName)
            binding!!.includeHomeInitial.editTextSearchDestInitial.setSelection(binding!!.includeHomeInitial.editTextSearchDestInitial.text.length)
            binding!!.includeHomeInitial.editTextSearchDestInitial.selectAll()

            // Sync Compose state with both source and destination so UI is fully updated
            whereToState = whereToState.copy(
                sourceText = if (sourceName.isNotEmpty()) sourceName else getString(R.string.current_location),
                destinationText = destinationName,
                isSearching = false,
                searchResults = emptyList(),
                selectAllDestination = true,  // Select all so user can clear with one tap
                selectAllSource = false
            )

            // Hide search view since destination is already selected
            Handler(Looper.getMainLooper()).postDelayed({
                binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
            }, 500)

            //linearRecentView.setVisibility(View.VISIBLE);
            regions.clear()
            Oldregions.clear()
            Secondregions.clear()
            if (vehiclesRegionAdapter != null) {
                refreshVehicleLists()
            }

            shimmerLayout?.visibility = View.VISIBLE
            shimmerLayout?.startShimmer()
            binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.VISIBLE
            binding!!.includeFindDriver.shimmerViewContainerCarList.startShimmer()
            shimmer_view_dialogFindDriverConfirm?.visibility = View.VISIBLE
        }
        binding!!.includeFindDriver.buttonConfirmRequest.setOnSingleClickListener {
            // Find selected region from Compose-managed region lists
            @Suppress("UNCHECKED_CAST")
            val selectedRegion = (regions as? ArrayList<Region>)?.firstOrNull { it.isSelected }
            if (selectedRegion != null) {
                logger.e("Yaad marker step 2")
                val nearestDriverEta = selectedRegion.nearestDriverEta
                if (nearestDriverEta != null && nearestDriverEta == 0) {
                    val title = selectedRegion.regionName + " " + getString(R.string.cars_busy)
                    AppToast.showComposeToast(
                        activity = this@HomeActivity,
                        message = title,
                        backgroundColor = InRideColors.DarkBlue
                    )
                } else {
                    if (selectedRegion.promo_applied != 0) {
                        val walletBala = Preferences.getDouble(mContext, Preferences.WALLET_BALANCE)
                        val farePrice = selectedRegion.after_promo_fare

                        if (Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE)
                                .equals("2", ignoreCase = true)
                        ) {
                            if (walletBala >= (farePrice ?: 0.0)) {
                                logger.e("Yaad: Hourly=${selectedRegion.isHourly}")
                                if (selectedRegion.isHourly) {
                                    callApiStartBidHourly(selectedRegion, binding!!.includeFindDriver.buttonConfirmRequest)
                                } else {
                                    callApiStartBid(
                                        selectedRegion,
                                        selectedRegion.after_promo_fare,
                                        binding!!.includeFindDriver.buttonConfirmRequest
                                    )
                                }
                            } else {
                                logger.e("Yaad 22: Hourly=${selectedRegion.isHourly}")
                                if (selectedRegion.isHourly) {
                                    callApiStartBidHourly(selectedRegion, binding!!.includeFindDriver.buttonConfirmRequest)
                                } else {
                                    val amountToBeAdd = (farePrice ?: 0.0) - walletBala.toDouble()
                                    val mAmt = ceil(amountToBeAdd).toInt()
                                    val `in` =
                                        Intent(mContext, AddDifferenceWalletActivity::class.java)
                                    `in`.putExtra("amountAdd", mAmt.toString() + "")
                                    `in`.putExtra(
                                        "rideDistance",
                                        selectedRegion.rideDistance.toString() + ""
                                    )
                                    `in`.putExtra("sourceLatitude", sourceLatitude.toString() + "")
                                    `in`.putExtra(
                                        "sourceLongitude",
                                        sourceLongitude.toString() + ""
                                    )
                                    `in`.putExtra(
                                        "destinationLatitude",
                                        destinationLatitude.toString() + ""
                                    )
                                    `in`.putExtra(
                                        "destinationLongitude",
                                        destinationLongitude.toString() + ""
                                    )
                                    `in`.putExtra(
                                        "regionId",
                                        selectedRegion.regionId.toString() + ""
                                    )
                                    `in`.putExtra(
                                        "vehicleTax",
                                        selectedRegion.vehicleTax.toString() + ""
                                    )
                                    `in`.putExtra(
                                        "customerBaseFare",
                                        selectedRegion.fare.toString() + ""
                                    )
                                    `in`.putExtra(
                                        "fare",
                                        selectedRegion.after_promo_fare.toString() + ""
                                    )
                                    `in`.putExtra(
                                        "biddingStructure",
                                        selectedRegion.bidding_structure + ""
                                    )
                                    `in`.putExtra("nearestDriverEta", mAmt.toString() + "")
                                    `in`.putExtra("maxFare", selectedRegion.maxFare.toString() + "")
                                    `in`.putExtra("minFare", selectedRegion.minFare.toString() + "")
                                    `in`.putExtra(
                                        "slot_matched",
                                        selectedRegion.minFare.toString() + ""
                                    )
                                    `in`.putExtra(
                                        "slot_hour",
                                        selectedRegion.minFare.toString() + ""
                                    )
                                    `in`.putExtra("mCurrency", mCurrency + "")
                                    `in`.putExtra(
                                        "fareInterval",
                                        selectedRegion.fareInterval.toString() + ""
                                    )
                                    `in`.putExtra("appliedPromo", appliedPromo)
                                    startActivity(`in`)
                                }
                            }
                        } else {
                            if (selectedRegion.isHourly) {
                                callApiStartBidHourly(selectedRegion, binding!!.includeFindDriver.buttonConfirmRequest)
                            } else {
                                callApiStartBid(
                                    selectedRegion,
                                    selectedRegion.after_promo_fare,
                                    binding!!.includeFindDriver.buttonConfirmRequest
                                )
                            }
                        }
                    } else {
                        logger.e("Yaad 33: Hourly=${selectedRegion.isHourly}")
                        if (selectedRegion.isHourly) {
                            callApiStartBidHourly(selectedRegion, binding!!.includeFindDriver.buttonConfirmRequest)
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
        scheduleHelper.setupConfirmScheduleClickListener()

        binding!!.includeMapIcon.imgCurrentLocation.setOnSingleClickListener { //amn back
            if (mMap != null) {
                if (binding!!.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE) {
                    var _bottom = 30
                    if (promoBannerState.isVisible) {
                        _bottom = (screenHeight / 100.0f).toInt() * 48
                    } else {
                        _bottom = (screenHeight / 100.0f).toInt() * 38
                    }
                    val top = (screenHeight / 100.0f).toInt() * 11
                    val padding = (screenHeight / 100.0f).toInt() * 11
                    logger.e("MapPadding step 3")
                    mMap!!.setPadding(80, top, 80, _bottom)

                    logger.e("Google-Animater entry 12")
                    if (mMap != null) {
                        if (builder != null) {
                            mMap!!.animateCamera(
                                CameraUpdateFactory.newLatLngBounds(
                                    builder!!.build(),
                                    padding
                                ), 1000, null
                            )
                        }
                    }
                } else {
                    showCurrentLocationAndCenter()
                }
            }
        }

        bottomSheetHelper.setupBehaviorConfirmCallbacks()

        binding!!.includeHomeInitial.recyclerAutoCompleteSearch.setOnTouchListener { _: View?, _: MotionEvent? ->
            Utils.hideKeyboard(this@HomeActivity)
            false
        }

        binding!!.includeHomeInitial.imgSetOnMapDestination.setSafeOnClickListener { setOnMapDestinationClick() }

        binding!!.includeHomeInitial.imgSetOnMapSource.setSafeOnClickListener { _: View? -> setOnMapSourceClick() }

        binding!!.includeHomeInitial.editTextSearchDestInitial.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun afterTextChanged(s: Editable) {
                // Skip search when text was set programmatically (e.g. from search result selection)
                if (skipNextSearchTrigger) return
                if (s.toString() != "") {
                    Preferences.saveBool(mContext, Preferences.KEY_IS_DEST_LOCATION_EDIT, true)
                    if (topBehaviour?.getState() != TopSheetBehavior.STATE_EXPANDED) {
                        topBehaviour?.setState(TopSheetBehavior.STATE_EXPANDED)
                    }
                    this@HomeActivity.currentEditFocus = true // Sync focus state

                    if (s.toString() != "") {
                        binding!!.includeHomeInitial.imgCloseDestination.visibility = View.VISIBLE

                        if (s.toString().trim().length >= 3) {
                            logger.e("SearchView: Visible")
                            binding!!.includeHomeInitial.llSearchView.visibility = View.VISIBLE
                            binding!!.includeHomeInitial.linearRecentView.visibility = View.GONE
                            filterSearchAutocompleteApi(s.toString(), "destination")
                        } else {
                            binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                            binding!!.includeHomeInitial.linearRecentView.visibility = View.VISIBLE
                        }
                    } else {
                        binding!!.includeHomeInitial.imgCloseDestination.visibility = View.GONE
                        binding!!.includeHomeInitial.llSearchView.visibility = View.GONE

                    }
                } else {
                    binding!!.includeHomeInitial.imgCloseDestination.visibility = View.GONE
                    binding!!.includeHomeInitial.imgCloseDestination.visibility = View.GONE
                    binding!!.includeHomeInitial.llSearchView.visibility = View.GONE

                }
            }
        })

        binding!!.includeHomeInitial.editTextSearchInitial.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun afterTextChanged(s: Editable) {
                // Skip search when text was set programmatically (e.g. from search result selection)
                if (skipNextSearchTrigger) return
                if (s.toString() != "") {
                    if (s.toString() != "" && s.toString() != getString(R.string.current_location)) {
                        if (topBehaviour?.getState() != TopSheetBehavior.STATE_EXPANDED) {
                            topBehaviour?.setState(TopSheetBehavior.STATE_EXPANDED)
                        }
                        this@HomeActivity.currentEditFocus = false // Sync focus state

                        if (Preferences.get(mContext, Preferences.SELECTED_PLACE) != "" ||
                            Preferences.get(mContext, Preferences.SELECTED_PLACE) == "PLACE_CLICK"
                        ) {
                            if (binding!!.includeHomeInitial.editTextSearchInitial.text.length != Preferences.getInt(
                                    mContext,
                                    Preferences.SELECTED_PLACE_LENGTH
                                )
                            ) {
                                Preferences.save(mContext, Preferences.SELECTED_PLACE, "SEARCHING")
                                // Do NOT overwrite source lat/lng here — user is typing/searching
                                // Lat/lng will be set when user actually selects a place from results
                            }
                        } else {
                            Preferences.save(mContext, Preferences.SELECTED_PLACE, "SEARCHING")
                            // Do NOT overwrite source lat/lng during search
                        }


                        if (s.toString().trim().length >= 3) {
                            logger.e("SearchView: Visible 2")
                            if (binding!!.includeHomeInitial.editTextSearchInitial.text.length != Preferences.getInt(
                                    mContext,
                                    Preferences.SELECTED_PLACE_LENGTH
                                )
                            ) {
                                binding!!.includeHomeInitial.llSearchView.visibility = View.VISIBLE
                                binding!!.includeHomeInitial.linearRecentView.visibility = View.GONE

                                // callGoogleMapAutoCompleteApi(s.toString(), "source");
                                filterSearchAutocompleteApi(s.toString(), "source")
                            }
                        } else {
                            binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                            binding!!.includeHomeInitial.linearRecentView.visibility = View.VISIBLE
                        }

                        Preferences.saveBool(
                            mContext,
                            Preferences.KEY_IS_SOURCE_LOCATION_EDIT,
                            true
                        )
                        binding!!.includeHomeInitial.imgCloseSource.visibility = View.VISIBLE
                    } else {
                        binding!!.includeHomeInitial.imgCloseSource.visibility = View.GONE
                    }
                } else {
                    binding!!.includeHomeInitial.imgCloseSource.visibility = View.GONE
                    binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                }
            }
        })


        binding!!.includeHomeInitial.editTextSearchDestInitial.onFocusChangeListener =
            OnFocusChangeListener { view, b ->
                if (b) {
                    if (isScheduleON) {
                        binding!!.includeHomeInitial.textScheduleTimeDate.text = scheduleDateTime
                    } else {
                        binding!!.includeHomeInitial.textScheduleTimeDate.text =
                            getString(R.string.assigning_state_edit_text_hint)
                    }
                }

                if (!isBackButtonPress) {
                    this@HomeActivity.currentEditFocus = true  // Destination focused
                    binding!!.includeHomeInitial.textViewTitleWhere.text =
                        mContext.getString(R.string.assigning_state_edit_text_hint)

                    //relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                    binding!!.includeHomeInitial.relSourceWhereTo.background = getDrawable(R.drawable.bg_grey_corner)
                    binding!!.includeHomeInitial.relDestinationWhereTo.background =
                        getDrawable(R.drawable.bg_menu_item_color_black)

                    EventBus.getDefault().post(MessageEvent("DESTINATION"))

                    binding!!.includeHomeInitial.imgSetOnMapDestination.visibility = View.VISIBLE
                    binding!!.includeHomeInitial.imgSetOnMapSource.visibility = View.GONE
                    binding!!.includeHomeInitial.imageViewSearchGPSIcon.setImageResource(R.drawable.ic_source_front)
                    binding!!.includeHomeInitial.imageViewSearchInital.setImageResource(R.drawable.ic_search_black)

                    logger.e("setLocation D-2: ${binding!!.includeHomeInitial.editTextSearchInitial.text}")
                    if (binding!!.includeHomeInitial.editTextSearchInitial.text.toString() == "") {
                        binding!!.includeHomeInitial.editTextSearchInitial.setText(getString(R.string.current_location))
                    } else {
                        if (binding!!.includeHomeInitial.editTextSearchInitial.text.toString() == Preferences.get(
                                mContext,
                                Preferences.KEY_CURRENT_LOCATION
                            )
                        ) {
                            binding!!.includeHomeInitial.editTextSearchInitial.setText(getString(R.string.current_location))
                        } else if (binding!!.includeHomeInitial.editTextSearchInitial.text
                                .toString() == getString(R.string.current_location)
                        ) {
                            binding!!.includeHomeInitial.editTextSearchInitial.setText(getString(R.string.current_location))
                        } else {
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (Preferences.get(
                                        mContext,
                                        Preferences.SELECTED_PLACE
                                    ) == "SEARCHING"
                                ) {
                                    binding!!.includeHomeInitial.editTextSearchInitial.setText(getString(R.string.current_location))
                                }
                            }, 500)
                        }
                    }
                }
            }

        //AmanFocus
        binding!!.includeHomeInitial.editTextSearchInitial.onFocusChangeListener =
            OnFocusChangeListener { view, b ->
                if (b) {
                    if (isScheduleON) {
                        binding!!.includeHomeInitial.textScheduleTimeDate.text = scheduleDateTime
                    } else {
                        binding!!.includeHomeInitial.textScheduleTimeDate.text = getString(R.string.set_pickup_location)
                    }
                }
                EventBus.getDefault().post(MessageEvent("PICKUPPPP"))
                this@HomeActivity.currentEditFocus = false  // Source focused
                binding!!.includeHomeInitial.textViewTitleWhere.text = mContext.getString(R.string.set_pickup_location)
                //relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                binding!!.includeHomeInitial.relDestinationWhereTo.background = getDrawable(R.drawable.bg_grey_corner)
                binding!!.includeHomeInitial.relSourceWhereTo.background = getDrawable(R.drawable.bg_menu_item_color_black)

                binding!!.includeHomeInitial.imgSetOnMapDestination.visibility = View.GONE
                binding!!.includeHomeInitial.imgSetOnMapSource.visibility = View.VISIBLE
                binding!!.includeHomeInitial.imageViewSearchGPSIcon.setImageResource(R.drawable.ic_search_black)
                binding!!.includeHomeInitial.imageViewSearchInital.setImageResource(R.drawable.ic_destination_front)

                // Hide bottom search list when focus change
                if (b) {
                    // Only clear destination text when user GAINS focus on source field
                    // (i.e., user tapped source to edit it). Don't clear on focus loss
                    // which happens during sheet expand when dest gets requestFocus().
                    Handler().postDelayed({
                        binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")
                        binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                    }, 500)

                    // Clear "Current Location" placeholder only when user taps to type a new source
                    if (binding!!.includeHomeInitial.editTextSearchInitial.text
                            .toString() == getString(R.string.current_location)
                    ) {
                        binding!!.includeHomeInitial.editTextSearchInitial.setText("")
                    }
                }
            }

        binding!!.includeHomeInitial.imgCloseSource.setSafeOnClickListener {
            // Mirror the Compose onSourceClearClick: reset source to Current Location
            val currentLocLabel = getString(R.string.current_location)
            val displayName = AddressUtil.getCurrentLocationDisplayAddress(mContext, currentLocLabel)

            if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            }

            binding!!.includeHomeInitial.editTextSearchInitial.setText(displayName)
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, displayName)
            Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "false")
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString())
            sourceLatitude = currentLatitude
            sourceLongitude = currentLongitude
            whereToState = whereToState.copy(
                sourceText = displayName,
                isSearching = false,
                searchResults = emptyList(),
                showCurrentLocation = false,
                isSourceFocused = false,
                isDestinationFocused = true
            )
        }

        binding!!.includeHomeInitial.imgCloseDestination.setSafeOnClickListener { binding!!.includeHomeInitial.editTextSearchDestInitial.setText("") }

        binding!!.includeHomeInitial.llWhereTo.setOnSingleClickListener {
            manageState = ApiResponseFlags.OPEN_WHERE_TO
            openWhereToBotoomSheet(focusDestination = true)
        }

        binding!!.includeHomeInitial.imgCollepseSheet.setSafeOnClickListener {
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
                // Set current location as source
                val currentLocLabel = getString(R.string.current_location)
                val currentLocationAddress = AddressUtil.getCurrentLocationDisplayAddress(mContext, currentLocLabel)
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "SEARCHING")
                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString())
                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString())
                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, currentLocationAddress)
                Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "false")
                sourceLatitude = currentLatitude
                sourceLongitude = currentLongitude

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

                // Update WhereTo source field with "Current Location"
                whereToState = whereToState.copy(
                    sourceText = currentLocationAddress,
                    destinationText = "",
                    showCurrentLocation = false,
                    scheduleText = ""
                )
                binding?.includeHomeInitial?.editTextSearchInitial?.setText(currentLocationAddress)

                // Clear destination data
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, "")
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, "")
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, "")
                destinationLatitude = 0.0
                destinationLongitude = 0.0

                behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
            }
            fromDriver = false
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
        if (isRideCancelByUser != null && !isRideCancelByUser.equals("", ignoreCase = true)) {
            mMap?.clear()
            markersCustomers.clear()
            pathToDropLocationPolyline = null
            // Delay until map is ready before opening vehicle listing
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (mMap != null) {
                    openFindADriverScreen("RIDE_CANCEL")
                } else {
                    // Map not ready yet — wait a bit longer
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        if (mMap != null) openFindADriverScreen("RIDE_CANCEL")
                    }, 1000)
                }
            }, 500)
        }

        // Show whereToLayout after all view setup completes.
        // It starts as GONE in XML to prevent the old schedule/where-to text
        // from flashing before the correct data is loaded.
        if (isRideCancelByUser == null || isRideCancelByUser == "") {
            binding!!.includeHomeInitial.whereToLayout.visibility = View.VISIBLE
        }

        logger.d("HomeTime: before Compose setup took ${System.currentTimeMillis() - homeStart}ms")
        setupComposeHomeContent()
        setupInAppPopup()

        if (BuildConfig.DEBUG) {
            socketDebugOverlay = SocketDebugOverlay(this)
        }

        logger.d("HomeTime: onCreate DONE took ${System.currentTimeMillis() - homeStart}ms")
    }


    // ─── Compose No-Internet Banner ─────────────────────────────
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
                        startActivity(android.content.Intent(this@HomeActivity, AccountActivity::class.java))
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
            visibility = if (isFromDriver && !isRideCancelByUser.isNullOrEmpty()) View.GONE else View.VISIBLE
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
                bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
            }
            slidingLayout.addView(composeHomeInitial, lp)
        }

        // Set initial source text to the live current-location address so it's never empty when user
        // clicks a tab item right after app loads (prevents "Please enter start location" toast)
        val savedSrcName = Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) ?: ""
        val initialCurrentAddress = AddressUtil.getCurrentLocationDisplayAddress(
            mContext,
            getString(R.string.current_location)
        )
        whereToState = whereToState.copy(
            sourceText = if (savedSrcName.isNotEmpty()) savedSrcName else initialCurrentAddress
        )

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
                            onItemClick = { item, tabName ->
                                handleWhereToItemClick(item, tabName)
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
    private fun setupInAppPopup() {
        parseAndShowInAppPopup()
    }

    private fun parseAndShowInAppPopup() {
        val popupJson = Preferences.get(mContext, Preferences.KEY_INAPP_POPUP_DATA)
        if (popupJson.isNullOrEmpty()) return

        try {
            val gson = GsonBuilder().create()
            val popupData = gson.fromJson<com.inride.client.domain.models.verifyOTP.InAppPopupData>(popupJson, com.inride.client.domain.models.verifyOTP.InAppPopupData::class.java)
                ?: return

            // Parse background color
            val bgColor = try {
                val colorStr = popupData.popupColorCode ?: "#000000"
                val colorInt = android.graphics.Color.parseColor(colorStr)
                androidx.compose.ui.graphics.Color(colorInt)
            } catch (_: Exception) {
                androidx.compose.ui.graphics.Color.Black
            }

            // Parse story items from popup_data JSON string
            val storyItems = mutableListOf<StoryItem>()
            val storyDataJson = popupData.popupData
            if (!storyDataJson.isNullOrEmpty()) {
                try {
                    val jsonArray = org.json.JSONArray(storyDataJson)
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val storyType = obj.optString("story_type", "")
                        when (storyType) {
                            "TEXT" -> {
                                storyItems.add(
                                    StoryItem.TextItem(
                                        title = obj.optString("title", ""),
                                        titleAr = obj.optString("title_ar", "")
                                    )
                                )
                            }
                            "LINK" -> {
                                storyItems.add(
                                    StoryItem.LinkItem(
                                        linkText = obj.optString("linkText", ""),
                                        linkTextAr = obj.optString("linkText_ar", ""),
                                        linkUrl = obj.optString("linkURL", "")
                                    )
                                )
                            }
                        }
                    }
                } catch (e: Exception) {
                    logger.e("InAppPopup: Error parsing story data: ${e.message}")
                }
            }

            inAppPopupState = InAppPopupUiState(
                isVisible = true,
                isStoryOpen = false,
                popupType = popupData.popupType ?: "",
                backgroundColor = bgColor,
                title = popupData.title ?: "",
                descriptionEn = popupData.popupDescriptionEn ?: "",
                descriptionAr = popupData.popupDescriptionAr ?: "",
                storyItems = storyItems
            )

            // Only now add the banner to the view hierarchy
            showInAppBanner()
        } catch (e: Exception) {
            logger.e("InAppPopup: Error parsing inApp_popup_data: ${e.message}")
        }
    }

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
            val peekHeightPx = behaviorInitial?.peekHeight ?: (302 * resources.displayMetrics.density).toInt()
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
                        showInAppStoryViewer()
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
        view.viewTreeObserver.addOnGlobalLayoutListener(object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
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
     * Lazily creates and adds the story viewer ComposeView as a full-screen overlay.
     */
    private fun showInAppStoryViewer() {
        // Remove previous story viewer if any
        removeInAppStory()

        composeInAppStory = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@HomeActivity)
            setViewTreeSavedStateRegistryOwner(this@HomeActivity)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            id = View.generateViewId()
        }

        val mainContainer = (binding!!.root as? ViewGroup)?.getChildAt(0)
        if (mainContainer is ViewGroup) {
            val storyLp = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            mainContainer.addView(composeInAppStory, storyLp)
        }

        composeInAppStory?.setContent {
            InRideTheme {
                InAppStoryViewer(
                    state = inAppPopupState,
                    onClose = {
                        dismissInAppPopup()
                    }
                )
            }
        }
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
     * Remove the story viewer ComposeView from the view hierarchy entirely.
     */
    private fun removeInAppStory() {
        composeInAppStory?.let { story ->
            (story.parent as? ViewGroup)?.removeView(story)
        }
        composeInAppStory = null
    }

    /**
     * Dismiss the entire in-app popup (both banner and story), remove views,
     * and clear from preferences.
     */
    private fun dismissInAppPopup() {
        inAppPopupState = inAppPopupState.copy(isStoryOpen = false, isVisible = false)
        removeInAppStory()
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
        if (inAppPopupState.isVisible && !inAppPopupState.isStoryOpen && composeInAppBanner == null) {
            showInAppBanner()
        }
    }

    private fun createWhereToCallbacks(): HomeInitialCallbacks {
        return HomeInitialCallbacks(
            onWhereToClick = {
                // Expand the Where To sheet — the BottomSheetBehavior handles the slide
                hideInAppBanner()
                openWhereToBotoomSheet()
            },
            onScheduleClick = {
                openScheduleDialog()
            },
            onBackClick = {
                // Reset Book Again flag so it doesn't re-trigger on next expand/resume
                intent.putExtra("isFromBookAgain", false)

                // Close the Where-To experience — clear search state and collapse
                whereToState = whereToState.copy(
                    isSearching = false,
                    searchResults = emptyList(),
                    showCurrentLocation = false,
                    isSourceFocused = false,
                    isDestinationFocused = false
                )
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

                binding?.root?.postDelayed({
                    behaviorInitial?.state = BottomSheetBehavior.STATE_COLLAPSED
                }, 200)
            },
            onSourceFocused = {
                logger.v("WhereToCompose: onSourceFocused - currentEditFocus=false, slideOffset=${whereToState.slideOffset}")
                currentEditFocus = false  // Source focused

                // If user typed in destination but never picked an address (no valid lat/lng),
                // clear the destination — it's just unresolved typed text
                val destLat = Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
                val destLng = Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
                val destNotPicked = (destLat == "0.0" || destLat.isEmpty()) &&
                        (destLng == "0.0" || destLng.isEmpty())
                val destText = if (destNotPicked) "" else whereToState.destinationText

                if (destNotPicked && whereToState.destinationText.isNotEmpty()) {
                    // Clear destination since user never selected from list
                    binding?.includeHomeInitial?.editTextSearchDestInitial?.setText("")
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, "")
                    destinationLatitude = 0.0
                    destinationLongitude = 0.0
                }

                // Keep source text — select-all on tap lets user type to replace.
                // Always show Current Location option when source field is focused.
                whereToState = whereToState.copy(
                    destinationText = destText,
                    isSearching = false,
                    searchResults = emptyList(),
                    showCurrentLocation = true,
                    isSourceFocused = true,
                    isDestinationFocused = false,
                    selectAllSource = true
                )
            },
            onDestinationFocused = {
                // Only process focus when sheet is reasonably expanded — prevents
                // accidental state changes during slide gestures
                if (whereToState.slideOffset > 0.5f) {
                logger.v("WhereToCompose: onDestinationFocused - currentEditFocus=true")
                currentEditFocus = true  // Destination focused

                // If the user left the source empty, default it to Current Location
                if (whereToState.sourceText.trim().isEmpty()) {
                    val currentLocLabel = getString(R.string.current_location)
                    val currentLocationAddress = AddressUtil.getCurrentLocationDisplayAddress(mContext, currentLocLabel)
                    whereToState = whereToState.copy(
                        showCurrentLocation = false,
                        sourceText = currentLocationAddress,
                        isSourceFocused = false,
                        isDestinationFocused = true,
                        isSearching = false,
                        searchResults = emptyList()
                    )
                    binding?.includeHomeInitial?.editTextSearchInitial?.setText(currentLocationAddress)
                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, currentLocationAddress)
                    Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "false")

                    if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                        currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                        currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
                    }
                    Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString())
                    Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString())
                    sourceLatitude = currentLatitude
                    sourceLongitude = currentLongitude
                } else {
                    // Hide "Current Location" from list when Destination field is focused
                    // Clear any active search results so they don't show on mere focus
                    whereToState = whereToState.copy(
                        showCurrentLocation = false,
                        isSourceFocused = false,
                        isDestinationFocused = true,
                        isSearching = false,
                        searchResults = emptyList(),
                        selectAllDestination = true
                    )
                }
                } // end slideOffset guard
            },
            onSourceTextChanged = { text ->
                logger.v("WhereToCompose: onSourceTextChanged: '$text' len=${text.length}")
                whereToState = whereToState.copy(
                    sourceText = text,
                    showCurrentLocation = true,
                    isSourceFocused = true,
                    isDestinationFocused = false
                )
                currentEditFocus = false
                // Skip search if this was a programmatic text change (e.g. from search result click)
                if (skipNextSearchTrigger) {
                    // Don't reset flag here — XML TextWatcher also needs to see it
                } else if (text.trim().length >= 3) {
                    whereToState = whereToState.copy(isSearching = true)
                    Preferences.save(mContext, Preferences.SELECTED_PLACE, "SEARCHING")
                    Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, 0)
                    logger.v("WhereToCompose: Filtering source: '$text'")
                    filterSearchAutocompleteApi(text, "source")
                } else {
                    whereToState = whereToState.copy(isSearching = false, searchResults = emptyList())
                }
            },
            onDestinationTextChanged = { text ->
                logger.v("WhereToCompose: onDestinationTextChanged: '$text' len=${text.length}")
                whereToState = whereToState.copy(
                    destinationText = text,
                    isSourceFocused = false,
                    isDestinationFocused = true
                )
                currentEditFocus = true
                // Skip search if this was a programmatic text change (e.g. from search result click)
                if (skipNextSearchTrigger) {
                    // Don't reset flag here — XML TextWatcher also needs to see it
                } else if (text.trim().length >= 3) {
                    whereToState = whereToState.copy(isSearching = true)
                    Preferences.save(mContext, Preferences.SELECTED_PLACE, "SEARCHING")
                    Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, 0)
                    logger.v("WhereToCompose: Filtering destination: '$text'")
                    filterSearchAutocompleteApi(text, "destination")
                } else {
                    whereToState = whereToState.copy(isSearching = false, searchResults = emptyList())
                }
            },
            onSourceClearClick = {
                skipNextSearchTrigger = true

                // Completely clear source data
                whereToState = whereToState.copy(
                    sourceText = "",
                    isSearching = false,
                    searchResults = emptyList(),
                    showCurrentLocation = true, // Show "Current Location" option in the list below
                    isSourceFocused = true,
                    isDestinationFocused = false
                )
                currentEditFocus = false
                binding?.includeHomeInitial?.editTextSearchInitial?.setText("")
                binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE

                // Clear persisted source data
                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, "")
                Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "false")
                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, "0.0")
                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, "0.0")
                sourceLatitude = 0.0
                sourceLongitude = 0.0

                // Force recomposition so tab list updates
                whereToVersion++
                android.os.Handler(android.os.Looper.getMainLooper()).post { skipNextSearchTrigger = false }
            },
            onDestinationClearClick = {
                whereToState = whereToState.copy(destinationText = "", isSearching = false, searchResults = emptyList())
                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText("")
                binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, "")
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, "0.0")
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, "0.0")
                destinationLatitude = 0.0
                destinationLongitude = 0.0
            },
            onSwapClick = {
                // Read current values from BOTH Compose state and Preferences
                // Actually read directly from whereToState to get user's TYPED unselected text
                val srcName = whereToState.sourceText
                val dstName = whereToState.destinationText
                val srcLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT)
                val srcLng = Preferences.get(mContext, Preferences.KEY_SOURCE_LONG)
                val dstLat = Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT)
                val dstLng = Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG)

                // Swap in Compose state (also clear search so old results don't linger)
                whereToState = whereToState.copy(
                    sourceText = dstName,
                    destinationText = srcName,
                    isSearching = false,
                    searchResults = emptyList()
                )

                // Swap in XML EditTexts
                binding?.includeHomeInitial?.editTextSearchInitial?.setText(dstName)
                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(srcName)

                // Swap in Preferences
                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, dstLat)
                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, dstLng)
                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, dstName)
                // After swap, source is custom if it has a real address (not "Current Location")
                val isCustomAfterSwap = dstName.isNotEmpty() && dstName != getString(R.string.current_location)
                Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, isCustomAfterSwap.toString())
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, srcLat)
                Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, srcLng)
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, srcName)

                // Swap activity lat/longs
                val tempLat = sourceLatitude
                val tempLng = sourceLongitude
                sourceLatitude = destinationLatitude
                sourceLongitude = destinationLongitude
                destinationLatitude = tempLat
                destinationLongitude = tempLng
                
                // Swap edit focus
                currentEditFocus = !currentEditFocus
                // Mark that swap was clicked — keyboard done will navigate
                swapClicked = true
            },
            onKeyboardDone = {
                // Keyboard tick/done button pressed
                logger.d("KeyboardDone: swapClicked=$swapClicked, srcLat=$sourceLatitude, dstLat=$destinationLatitude")
                Utils.hideKeyboard(this@HomeActivity)

                // Only navigate to vehicle listing if swap button was clicked first
                if (swapClicked) {
                    swapClicked = false

                    // Use activity fields first, fallback to Preferences for lat/lng
                    val srcLat = if (sourceLatitude != 0.0) sourceLatitude
                        else Preferences.get(mContext, Preferences.KEY_SOURCE_LAT)?.toDoubleOrNull() ?: 0.0
                    val srcLng = if (sourceLongitude != 0.0) sourceLongitude
                        else Preferences.get(mContext, Preferences.KEY_SOURCE_LONG)?.toDoubleOrNull() ?: 0.0
                    val dstLat = if (destinationLatitude != 0.0) destinationLatitude
                        else Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT)?.toDoubleOrNull() ?: 0.0
                    val dstLng = if (destinationLongitude != 0.0) destinationLongitude
                        else Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG)?.toDoubleOrNull() ?: 0.0

                    logger.d("KeyboardDone: After fallback - srcLat=$srcLat, dstLat=$dstLat")

                    if (sourceLatitude == 0.0 && srcLat != 0.0) {
                        sourceLatitude = srcLat
                        sourceLongitude = srcLng
                    }
                    if (destinationLatitude == 0.0 && dstLat != 0.0) {
                        destinationLatitude = dstLat
                        destinationLongitude = dstLng
                    }

                    if (srcLat != 0.0 && dstLat != 0.0) {
                        logger.d("KeyboardDone: Opening find driver screen")
                        if (binding?.includeFindDriver?.relativeFindDriver?.visibility == View.VISIBLE) {
                            callApiGetRegionFare()
                        } else {
                            openFindADriverScreen("KEYBOARD_DONE")
                        }
                    } else {
                        logger.w("KeyboardDone: Coordinates missing - srcLat=$srcLat, dstLat=$dstLat, cannot navigate")
                    }
                } else {
                    logger.d("KeyboardDone: Swap not clicked - just hiding keyboard")
                }
            },
            onTabSelected = { index ->
                whereToState = whereToState.copy(selectedTabIndex = index)
            },
            onItemClick = { item, tabName ->
                handleWhereToItemClick(item, tabName)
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
                handleSearchResultSaveClick(searchResult)
            },
            onDestinationFocusConsumed = {
                whereToState = whereToState.copy(requestDestinationFocus = false)
                logger.v("WhereToCompose: onDestinationFocusConsumed - setting currentEditFocus=true")
                currentEditFocus = true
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

    private fun handleWhereToItemClick(item: com.inride.client.domain.models.hometab.List, tabName: String) {
        // Log current addresses before processing the click
        logger.d("WhereToItemClick: Current Source='${whereToState.sourceText}', Destination='${whereToState.destinationText}'")

        // Debounce: prevent rapid double-taps from triggering multiple openFindADriverScreen calls
        val now = System.currentTimeMillis()
        if (now - lastWhereToItemClickTime < 800) return
        lastWhereToItemClickTime = now

        // Skip search trigger — this is a programmatic text change from item selection
        skipNextSearchTrigger = true

        // Hide keyboard first before processing the item click
        Utils.hideKeyboard(this@HomeActivity)

        val latitude = item.latitude
        val longitude = item.longitude
        val displayName = item.addressName ?: ""
        // Use actual address (addressDes) for API, fall back to addressName (label)
        val actualAddress = if (!item.addressDes.isNullOrBlank()) item.addressDes!! else displayName
        logger.v("WhereToCompose: Item clicked! tabName=$tabName, displayName=$displayName, currentEditFocus=$currentEditFocus")

        if (currentEditFocus) {
            // Destination focus
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, latitude.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, longitude.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, actualAddress)
            destinationLatitude = latitude ?: 0.0
            destinationLongitude = longitude ?: 0.0
            whereToState = whereToState.copy(destinationText = actualAddress)
            binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(actualAddress)

            // Validate: if source is not set, try to default to Current Location with GPS
            val srcLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT) ?: "0.0"
            val srcName = whereToState.sourceText
            if (srcLat == "0.0" || srcLat.isEmpty() || srcName.isEmpty()) {
                if ((srcName == getString(R.string.current_location) || srcName.isEmpty()) && currentLatitude != 0.0) {
                    // "Current Location" or empty — use GPS coords as source
                    val resolvedSrc = Preferences.get(mContext, Preferences.KEY_CURRENT_LOCATION) ?: ""
                    val srcDisplayText = if (resolvedSrc.isNotEmpty()) resolvedSrc else getString(R.string.current_location)
                    Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString())
                    Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString())
                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, resolvedSrc.ifEmpty { getString(R.string.current_location) })
                    sourceLatitude = currentLatitude
                    sourceLongitude = currentLongitude
                    whereToState = whereToState.copy(sourceText = srcDisplayText)
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        openFindADriverScreen("COMPOSE_WHERE_TO")
                    }, 300)
                } else if (srcName.isNotEmpty()) {
                    // Source has a name but lat/lng = 0 — try GPS fallback before proceeding
                    if (currentLatitude != 0.0) {
                        Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString())
                        Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString())
                        sourceLatitude = currentLatitude
                        sourceLongitude = currentLongitude
                    }
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        openFindADriverScreen("COMPOSE_WHERE_TO")
                    }, 300)
                } else {
                    // Source truly empty AND no GPS — ask user
                    currentEditFocus = false
                    Toast.makeText(mContext, getString(R.string.please_enter_start_location), Toast.LENGTH_SHORT).show()
                }
            } else {
                // Source has valid lat/lng — proceed directly, do NOT overwrite with GPS
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    openFindADriverScreen("COMPOSE_WHERE_TO")
                }, 300)
            }
        } else {
            // Source focus
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latitude.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, longitude.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, actualAddress)
            Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "true")
            sourceLatitude = latitude ?: 0.0
            sourceLongitude = longitude ?: 0.0
            whereToState = whereToState.copy(sourceText = actualAddress, showCurrentLocation = false)
            binding?.includeHomeInitial?.editTextSearchInitial?.setText(actualAddress)

            // Always shift focus to destination after selecting a source item
            currentEditFocus = true
            whereToState = whereToState.copy(requestDestinationFocus = true)
            binding?.includeHomeInitial?.editTextSearchDestInitial?.requestFocus()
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

            if (lat != 0.0 && lng != 0.0) {
                openAddPlaceActivityNew(lat, lng, fullAddress)
            } else {
                Toast.makeText(mContext, getString(R.string.coordinates_missing), Toast.LENGTH_SHORT).show()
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
                app_version = com.inride.client.core.util.MyApplication.getInstance().appVersion().toString()
                login_type = "0"
                device_type = "0"
                latitude = currentLat
                longitude = currentLng
            }

            apiInterface.deleteAddress(request).enqueue(object : retrofit2.Callback<com.google.gson.JsonObject?> {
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

                override fun onFailure(call: retrofit2.Call<com.google.gson.JsonObject?>, t: Throwable) {
                    logger.e("Throwable occurred", t)
                }
            })
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
    }

    private fun handleCurrentLocationClick() {
        // Log current addresses before processing the current location click
        logger.d("CurrentLocationClick: Current Source='${whereToState.sourceText}', Destination='${whereToState.destinationText}'")
        skipNextSearchTrigger = true
        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
            currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
            currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
        }

        // Resolve actual geocoded address — never save literal "Current Location" to storage
        val displayText = AddressUtil.getCurrentLocationDisplayAddress(
            mContext,
            getString(R.string.current_location)
        )
        val actualAddress = if (displayText == getString(R.string.current_location)) "" else displayText
        val storageText = actualAddress // Save real address; empty triggers reverse geocode later

        if (currentEditFocus) {
            // Destination focus — set current location as destination
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, currentLatitude.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, currentLongitude.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, storageText)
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
                Toast.makeText(mContext, "Please enter start location", Toast.LENGTH_SHORT).show()
            } else {
                openFindADriverScreen("COMPOSE_CURRENT_LOCATION")
            }
        } else {
            // Source focus — set current location as source
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, storageText)
            Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "false")
            sourceLatitude = currentLatitude
            sourceLongitude = currentLongitude
            whereToState = whereToState.copy(sourceText = displayText)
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
        whereToState = whereToState.copy(isSearching = false, searchResults = emptyList())
        binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE

        if (result.placeId.isNotEmpty()) {
            // Google Places result — use the place_id to get details
            // Prefer full address (secondaryText) for API; primaryText is just the place name
            val addressForApi = if (result.secondaryText.isNotBlank()) result.secondaryText else result.primaryText
            val displayText = result.primaryText
            if (!currentEditFocus) {
                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, addressForApi)
                Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "true")
                // Mark as PLACE_CLICK with matching length so XML TextWatcher doesn't re-trigger search
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, displayText.length)
                whereToState = whereToState.copy(sourceText = displayText)
                binding?.includeHomeInitial?.editTextSearchInitial?.setText(displayText)

                // Always shift focus to destination after selecting a source result
                currentEditFocus = true
                whereToState = whereToState.copy(requestDestinationFocus = true)
                binding?.includeHomeInitial?.editTextSearchDestInitial?.requestFocus()
            } else {
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, addressForApi)
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, displayText.length)
                whereToState = whereToState.copy(destinationText = displayText)
                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(displayText)
                Utils.hideKeyboard(this@HomeActivity)
            }
            // Fetch place details using placeId via the existing adapter method
            apiHelper.callGooglePlaceDetailForCompose(result.placeId, result.sourceType)
        } else {
            // SelfServer/OpenPremises result — lat/lng already available
            val addressName = result.primaryText
            if (result.sourceType == "source" || !currentEditFocus) {
                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, addressName)
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, addressName.length)
                whereToState = whereToState.copy(sourceText = addressName)
                binding?.includeHomeInitial?.editTextSearchInitial?.setText(addressName)
                // Always shift focus to destination after selecting a source result
                currentEditFocus = true
                whereToState = whereToState.copy(requestDestinationFocus = true)
                binding?.includeHomeInitial?.editTextSearchDestInitial?.requestFocus()
            } else {
                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, addressName)
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, addressName.length)
                whereToState = whereToState.copy(destinationText = addressName)
                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(addressName)
                Utils.hideKeyboard(this@HomeActivity)

                // Validate source before proceeding to next screen
                val srcLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT) ?: "0.0"
                val srcName = whereToState.sourceText
                if ((srcLat == "0.0" || srcLat.isEmpty()) && srcName.isEmpty()) {
                    // Source not set — ask user for start address
                    currentEditFocus = false
                    binding?.includeHomeInitial?.editTextSearchInitial?.setText("")
                    binding?.includeHomeInitial?.editTextSearchInitial?.requestFocus()
                    Toast.makeText(mContext, getString(R.string.please_enter_start_location), Toast.LENGTH_SHORT).show()
                } else {
                    openFindADriverScreen("COMPOSE_SELF_SERVER")
                }
            }
        }

        // Reset flag after all synchronous callbacks (Compose + XML TextWatchers) have run
        android.os.Handler(android.os.Looper.getMainLooper()).post { skipNextSearchTrigger = false }
    }


    private fun handleSearchResultSaveClick(result: SearchResultItem) {
        logger.d("LocationResult: $result")
        val fullAddress = if (result.secondaryText.isNotEmpty()) {
            "${result.primaryText}, ${result.secondaryText}"
        } else {
            result.primaryText
        }

        // Provide feedback that we're processing the save request
        Toast.makeText(mContext, getString(R.string.resolving_location), Toast.LENGTH_SHORT).show()

        if (result.placeId.isEmpty()) {
            // Self-server result — lat/lng already resolved
            openAddPlaceActivityNew(result.lat, result.lng, fullAddress)
        } else {
            // Google result — resolve lat/lng first via Place Details API
            apiHelper.callGooglePlaceDetailForSave(result.placeId, fullAddress) { lat: Double, lng: Double ->
                openAddPlaceActivityNew(lat, lng, fullAddress)
            }
        }
    }

    /**
     * Launches AddPlaceActivity with the given coords + address.
     */
    private fun openAddPlaceActivityNew(lat: Double, lng: Double, fullAddress: String) {
        Utils.hideKeyboard(this@HomeActivity)
        val intent = Intent(this, AddPlaceActivity::class.java).apply {
            putExtra("latitude", lat)
            putExtra("longitude", lng)
            putExtra("fulladdress", fullAddress)
            putExtra("address_id", 0)
            putExtra("address_type", "")
            putExtra("isSavedLocation", false)
        }
        startActivity(intent)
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
        whereToState = whereToState.copy(searchResults = results, isSearching = true)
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
        whereToState = whereToState.copy(searchResults = results, isSearching = true)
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

    fun refreshWhereToTabs() {
        // If homeTabListModel is empty, try restoring from Preferences cache
        // (same pattern as TabHelper.updateTabAddress())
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

        val tabs = homeTabListModel?.filterNotNull() ?: emptyList()

        // Process Metro Station tabs (ID 13, 20, 22): load local data, calculate distance and sort
        tabs.forEach { datum ->
            if (datum.typeId == 13 || datum.typeId == 20 || datum.typeId == 22) {
                val metroJson = com.inride.client.core.util.HomeUtil.loadMetroStation(mContext)
                if (metroJson.isNotEmpty()) {
                    try {
                        val jsonArray = org.json.JSONArray(metroJson)
                        val metroList = mutableListOf<com.inride.client.domain.models.hometab.List>()
                        for (i in 0 until jsonArray.length()) {
                            val jsonObject = jsonArray.getJSONObject(i)
                            val item = com.inride.client.domain.models.hometab.List()
                            item.bg_color = jsonObject.optInt("bg_color")
                            if (Preferences.get(mContext, Preferences.KEY_LANGUAGE).equals("ar", ignoreCase = true)) {
                                item.addressName = jsonObject.optString("address_name_ar")
                                item.addressDes = jsonObject.optString("address_des_ar")
                            } else {
                                item.addressName = jsonObject.optString("address_name")
                                item.addressDes = jsonObject.optString("address_des")
                            }
                            item.latitude = jsonObject.optDouble("latitude")
                            item.longitude = jsonObject.optDouble("longitude")

                            // Calculate distance from current location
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
                                metroList[i].distanceBetween = String.format("%.2f", metroList[i].distanceBetweenInFlaot)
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

        logger.v("WhereToCompose: refreshWhereToTabs - ${tabs.size} tabs, items=${tabs.map { "${it.typeName}:${it.list?.size}" }}")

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
     * Called from BottomSheetHelper.onSlide() to update the Compose slide offset.
     * This drives the crossfade between collapsed ("Where To?") and expanded ("Set Destination").
     */
    fun updateWhereToSlideOffset(offset: Float) {
        val clamped = offset.coerceIn(0f, 1f)
        whereToState = whereToState.copy(slideOffset = clamped)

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
    @RequiresPermission(allOf = [permission.ACCESS_FINE_LOCATION, permission.ACCESS_COARSE_LOCATION])
    fun openFindADriverScreen(isFrom: String) {
        isFromDriver = true
        driverHelper.openFindADriverScreen(isFrom)
    }

    fun setupCurrentLocationButton() {
        mapHelper.setupCurrentLocationButton()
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

    fun openWhereToBotoomSheet(focusDestination: Boolean = false) {
        bottomSheetHelper.openWhereToBotoomSheet(focusDestination)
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


    fun findDriverETATimerStart() {
        driverHelper.findDriverETATimerStart()
    }

    fun cancelFindDriverETATime() {
        driverHelper.cancelFindDriverETATime()
        stopMarkerWatcher()
    }


    fun setProfileData() {
        sideDrawerHelper.setProfileData()
    }


    override fun onResume() {
        super.onResume()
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
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.connectSocket(this)
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()?.connectSocket(this)
        Preferences.get(mContext, Preferences.KEY_Reverse_SEQUANCE)
        filterReverseGeoCodeData(true, false)
        this.walletBalance
        setProfileData()

        // Force-reload homeTabListModel from Preferences cache so any changes
        // (address saved/deleted in another activity) are reflected immediately
        reloadHomeTabListFromCache()
        refreshWhereToTabs()

        // Re-read payment preference in case it was changed in WalletBalanceActivity
        val savedPayment = Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE)
        if (!savedPayment.isNullOrEmpty() && savedPayment != paymentPrereference) {
            paymentPrereference = savedPayment
            updatePaymentState()
        }

        // Recenter map on current location when returning to home screen (only if no destination is set)
        if (mMap != null && currentLatitude != 0.0 && destinationLatitude == 0.0) {
            mMap?.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(currentLatitude, currentLongitude),
                    16.0f
                ), 1000, null
            )
        }
    }

    /**
     * Phase 1A: Parallel fetch — fires fetch_user_address + city_address simultaneously.
     * Legacy sequential flow replaced with coroutine parallel execution.
     * Fallback: still calls legacy apiHelper if ViewModel not ready.
     */
    fun callFetchAddress(type: String) {
        val params = buildDefaultParams()
        logger.i("CallFetchAddress-Req: type=$type, parallel=true")

        // Phase 2B: Check if address was prefetched (from HomePrefetchManager)
        val cachedAddress = ApiCacheManager.get(
            mContext,
            ApiCacheManager.KEY_PREFETCH_ADDRESS_CACHE,
            ApiCacheManager.KEY_PREFETCH_ADDRESS_TIMESTAMP,
            ApiCacheManager.TTL_5_MINUTES
        )
        if (cachedAddress != null) {
            try {
                val cached = Gson().fromJson(cachedAddress, com.inride.client.domain.models.fetchaddress.FetchAddress::class.java)
                if (cached.flag == 200) {
                    logger.d("HomeActivity: Phase 2B - Using prefetched address data")
                    homeTabListModel!!.clear()
                    Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, "")
                    setupRecentLocationOnHome(cached.data?.savedAddress?.toMutableList() ?: mutableListOf(), cached.data?.recent?.toMutableList() ?: mutableListOf())
                    // Invalidate so we don't reuse stale prefetch data on next call
                    ApiCacheManager.invalidate(
                        mContext,
                        ApiCacheManager.KEY_PREFETCH_ADDRESS_CACHE,
                        ApiCacheManager.KEY_PREFETCH_ADDRESS_TIMESTAMP
                    )
                }
            } catch (e: Exception) {
                logger.e("HomeActivity: Prefetch address parse error", e)
            }
        }

        // Phase 2B: Check if city_address (tab list) is cached
        val cachedTabList = ApiCacheManager.get(
            mContext,
            ApiCacheManager.KEY_CITY_ADDRESS_CACHE,
            ApiCacheManager.KEY_CITY_ADDRESS_TIMESTAMP,
            ApiCacheManager.TTL_6_HOURS
        )
        if (cachedAddress != null && cachedTabList != null) {
            try {
                // Both cached — parse tab list and skip network entirely
                val cachedTabs = Gson().fromJson(
                    cachedTabList,
                    com.inride.client.domain.models.hometab.HomeTabListModel::class.java
                )
                if (cachedTabs != null && cachedTabs.flag == 200) {
                    logger.d("HomeActivity: Phase 2B - Using cached city_address + prefetched address, skipping network")
                    processHomeTabListResponse(cachedTabs)
                    return
                }
            } catch (e: Exception) {
                logger.e("HomeActivity: Cache tab list parse error", e)
            }
        }

        // Fallback: Fire BOTH APIs in parallel via ViewModel
        homeViewModel.fetchAddressAndTabsParallel(params, params)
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
                    is BaseResult.Loading -> { /* no-op */ }
                    is BaseResult.Success -> {
                        try {
                            val body = result.data
                            if (body.flag == 401 || body.flag == 101) {
                                logoutUser()
                            } else if (body.flag == 200) {
                                val sdf = java.text.SimpleDateFormat("dd/MM/yyyy")
                                val currentDate = sdf.format(java.util.Date())
                                Preferences.save(mContext, Preferences.KEY_LAST_SYNC_DATE, currentDate)
                                homeTabListModel!!.clear()
                                Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, "")
                                setupRecentLocationOnHome(body.data?.savedAddress?.toMutableList() ?: mutableListOf(), body.data?.recent?.toMutableList() ?: mutableListOf())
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
                    is BaseResult.Loading -> { /* non-blocking */ }
                    is BaseResult.Success -> processSettingsResponse(result.data)
                     is BaseResult.Error -> logger.e("HomeVM: error - ${result.message}")
                }
            }
        }

        // ── wallet balance result (Phase 1B) ──
        lifecycleScope.launch {
            homeViewModel.walletState.collect { result ->
                when (result) {
                    is BaseResult.Loading -> { /* non-blocking */ }
                    is BaseResult.Success -> processWalletResponse(result.data)
                     is BaseResult.Error -> logger.e("HomeVM: error - ${result.message}")
                }
            }
        }

        // ── region fare result (Phase 3) ──
        lifecycleScope.launch {
            homeViewModel.regionFareState.collect { result ->
                when (result) {
                    is BaseResult.Loading -> { /* no-op */ }
                    is BaseResult.Success -> {
                        // Initial near-me call result; minimal processing on home
                        logger.d("HomeVM: regionFare received: flag=${result.data.flag}")
                    }
                     is BaseResult.Error -> logger.e("HomeVM: error - ${result.message}")
                }
            }
        }
    }

    /**
     * Process city_address (HomeTabListModel) response.
     * Extracted from legacy ApiHelper.callHomeTabList() callback.
     */
    private fun processHomeTabListResponse(body: com.inride.client.domain.models.hometab.HomeTabListModel) {
        homeTabListModel!!.addAll(body.data ?: emptyList())

        if (homeTabListModel != null && homeTabListModel!!.size > 0) {
            for (i in homeTabListModel!!.indices) {
                val mHomeTabInside = homeTabListModel!![i]!!.list?.toMutableList() ?: mutableListOf()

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

        binding!!.includeHomeInitial.tabs.tabGravity = com.google.android.material.tabs.TabLayout.GRAVITY_FILL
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
                binding!!.includeHomeInitial.tabsInside.newTab().setText(homeTabListModel!![i]!!.typeName)
            )
        }
        binding!!.includeHomeInitial.tabsInside.tabGravity = com.google.android.material.tabs.TabLayout.GRAVITY_FILL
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
                val encryptionUrls = Preferences.get(mContext, Preferences.ENCRYPTION_URLS).orEmpty()
                if (encryptionUrls.contains("get_settings")) {
                    val decryptedData = com.inride.client.core.util.EncryptionUtils.decrypt(body.encryptData ?: "")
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
                        val decryptedData = com.inride.client.core.util.EncryptionUtils.decrypt(body.encryptData ?: "")
                        if (!decryptedData.isNullOrEmpty()) {
                            body.data = gson2.fromJson(
                                decryptedData,
                                com.inride.client.domain.models.settingModel.Data::class.java
                            )
                            logger.d("HomeActivity: processSettingsResponse fallback decryption succeeded")
                        }
                    } catch (e: Exception) {
                        logger.e("HomeActivity: processSettingsResponse fallback decryption failed", e)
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
                Preferences.save(mContext, Preferences.CURRENCY, body.data?.cityData?.currency ?: "")
                Preferences.save(mContext, Preferences.SharingUrl, body.data?.sharingUrl ?: "")

                val gson = Gson()
                Preferences.save(mContext, Preferences.BID_MESAGE, gson.toJson(body.data?.biddingText))
                Preferences.save(mContext, Preferences.CANCELATION_REASON, gson.toJson(body.data?.cancellation))

                regionHourlyRate = body.data?.cityHourlyRateList as? ArrayList<com.inride.client.domain.models.settingModel.CityHourlyRate?>?
                Preferences.save(mContext, Preferences.HOURLY_LIST, GsonBuilder().create().toJson(body.data?.cityHourlyRateList))

                if (body.data?.cityData != null) {
                    Preferences.save(mContext, Preferences.CusetomerSupportNumber, body.data?.cityData?.customer_support_number ?: "")
                    Preferences.save(mContext, Preferences.Support_Chat, body.data?.cityData?.whatApp_chat_number ?: "")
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
                val walletBalance = data.getString("wallet_balance")
                Preferences.save(mContext, Preferences.WALLET_BALANCE, walletBalance)
                logger.d("HomeVM: Wallet balance - $walletBalance")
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
        ArrayList<Datum?>()

        if (mSavedAddress.isNotEmpty()) {
            val mSavedAddressModel = Datum()
            mSavedAddressModel.typeId = -2
            mSavedAddressModel.typeName = getString(R.string.saved)
            val mHomeList = ArrayList<com.inride.client.domain.models.hometab.List>()

            for (i in mSavedAddress.indices) {
                val mList = com.inride.client.domain.models.hometab.List()
                mList.addressDes = mSavedAddress[i]!!.instr
                mList.addressName = mSavedAddress[i]!!.addr
                mList.latitude = mSavedAddress[i]!!.lat
                mList.longitude = mSavedAddress[i]!!.lng
                mList.addressID = mSavedAddress[i]!!.id ?: 0
                mList.isFavorite = true
                mHomeList.add(mList)
            }
            mSavedAddressModel.list = mHomeList
            homeTabListModel!!.add(0, mSavedAddressModel)
        }

        if (mRecentUsed.isNotEmpty()) {
            val recentSearchModel = Datum()
            recentSearchModel.typeId = -1
            recentSearchModel.typeName = getString(R.string.recent)

            val mHomeList = ArrayList<com.inride.client.domain.models.hometab.List>()
            for (i in mRecentUsed.indices) {
                val mList = com.inride.client.domain.models.hometab.List()
                mList.addressDes = mRecentUsed[i]!!.instr
                mList.addressName = mRecentUsed[i]!!.addr
                mList.latitude = mRecentUsed[i]!!.lat
                mList.longitude = mRecentUsed[i]!!.lng
                mList.addressID = mRecentUsed[i]!!.id ?: 0
                mHomeList.add(mList)
            }

            recentSearchModel.list = mHomeList
            if (mSavedAddress.size == 0) {
                homeTabListModel!!.add(0, recentSearchModel)
            } else {
                homeTabListModel!!.add(1, recentSearchModel)
            }
        }
        // Sync local address updates to Compose UI immediately
        refreshWhereToTabs()
        // Note: city_address already running in parallel, no need to call again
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
        // use cached data and only fetch wallet + region fare from network.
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
                logger.d("HomeActivity: Phase 2B - Using cached settings, fetching wallet+region only")
                homeViewModel.fetchWalletAndRegion(walletParams, params)
                return
            } catch (e: Exception) {
                logger.e("HomeActivity: Cache parse error, falling back to full fetch", e)
            }
        }

        // No valid cache — fetch all from network
        homeViewModel.prefetchBackgroundData(params, walletParams, params)
    }

    fun logoutUser() {
        userDataHelper.logoutUser()
    }

    fun setSourceTextFromAdapter(source: String?, sourceType: String) {
        // Hide search results after selection
        binding?.includeHomeInitial?.llSearchView?.visibility = View.GONE
        whereToState = whereToState.copy(isSearching = false, searchResults = emptyList())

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
                backgroundColor = InRideColors.DarkBlue
            )
        } else if (resultCode != 0 && requestCode == 1011) {
            paymentPrereference = data!!.getStringExtra("paymentPreference")
            Preferences.save(mContext, Preferences.KEY_PAYMENT_PREFERENCE, paymentPrereference ?: "")
            updatePaymentState()
            if (paymentPrereference == "1") {
                binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text = getString(R.string.cash_payment)
            } else {
                binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text = getString(R.string.wallet_payment)
            }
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

    fun showCurrentLocationAndCenter() {
        mapHelper.showCurrentLocationAndCenter()
    }

    override fun onLocationChanged(location: Location) {
        locationDataHelper.onLocationChanged(location)
    }

    override fun onProviderDisabled() {
    }

    override fun onProviderEnabled() {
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
        EventBus.getDefault().register(this)
        findDriverETATimerStart()
        val blackListApi = Preferences.get(mContext, Preferences.KEY_BLACKLIST_API)
        if (blackListApi.contains("isIn_ride")) {
            checkDriveStatusTimerStart()
        }
    }

    public override fun onStop() {
        super.onStop()
        EventBus.getDefault().unregister(this)
        cancelFindDriverETATime()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onSocketConnectionStatus(event: SocketConnectionStatusEvent) {
        socketDebugOverlay?.updateStatus(event)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: CustomerRequestSocket) {
        notificationHelper.handleSocketEvent(data)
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

    @JvmOverloads
    fun callApiGetRegionFare(showShimmer: Boolean = true) {
        apiHelper.callApiGetRegionFare(showShimmer)
    }


    fun callGetDriverLookUpLoop() {
        apiHelper.callGetDriverLookUpLoop()
    }


    fun addCurrentLocationMarker(map: GoogleMap, latLng: LatLng): Marker? {
        return mapHelper.addCurrentLocationMarker(map, latLng)
    }

    val markersCustomers: ArrayList<Marker> = ArrayList<Marker>()


    @Suppress("UNCHECKED_CAST")
    fun changeTimeInMarkerRegion(
        type: String,
        regions: ArrayList<Region?>?,
        pos: Int
    ) {
        mapHelper.changeTimeInMarkerRegion(type, regions, pos)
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
    fun refreshDriverMarkers() {
        try {
            val selectedRegion = getSelectedRegion()

            logger.d("MarkerDebug: refreshDriverMarkers called - selectedRegion=${selectedRegion?.regionName}, busy=${selectedRegion?.busy}, nearestDriverEta=${selectedRegion?.nearestDriverEta}, driverListSize=${mDriverList?.size}")

            if (mMap == null) {
                logger.w("MarkerDebug: refreshDriverMarkers skipped — mMap is null")
                return
            }

            // Update driver car markers
            MarkerHelper().updateDriverMarkerForRegion(
                mMap, selectedRegion, mDriverList, mContext, pastLatLngRide,
                newLatLngRide, binding?.tvLogs
            )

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
                        currentSource != lastRefreshedSource ||
                        currentDest != lastRefreshedDest

                if (stateChanged) {
                    logger.d("MarkerDebug: changeTimeInMarkerRegion - index=$selectedIndex, busy=${region?.busy}, eta=${region?.nearestDriverEta}")
                    changeTimeInMarkerRegion("1", regions, selectedIndex)
                    
                    lastRefreshedRegionId = region?.regionId
                    lastRefreshedBusy = region?.busy
                    lastRefreshedEta = region?.nearestDriverEta
                    lastRefreshedSource = currentSource
                    lastRefreshedDest = currentDest
                } else {
                    logger.d("MarkerDebug: refreshDriverMarkers - skipping changeTimeInMarkerRegion (no state change)")
                }
            }
        } catch (e: Exception) {
            logger.e("MarkerDebug: refreshDriverMarkers error", e)
        }
    }

    fun changeConfirmButtonName(name: String?) {
        selectedVehicleNameState = name ?: ""
        if (!isScheduleON) {
            binding!!.includeFindDriver.buttonConfirmRequest.text = getResources().getString(R.string.select) + " " + name
            binding!!.includeFindDriver.llPaymentDialog.visibility = View.VISIBLE
            binding!!.includeFindDriver.llPromoCode.visibility = View.VISIBLE
            logger.w("checkPromoAppliedStrip: checkPromoAppliedStrip2")
            checkPromoAppliedStrip()
            setupCurrentLocationButton()
            refreshDriverMarkers()
        } else {
            binding!!.includeFindDriver.buttonConfirmSchedule.text = getResources().getString(R.string.Now) + " " + name
            binding!!.includeFindDriver.llPaymentDialog.visibility = View.VISIBLE
            binding!!.includeFindDriver.llPromoCode.visibility = View.GONE
            binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
            hidePromoBanner()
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

    private fun filterSearchAutocompleteApi(searchKey: String, sourceType: String) {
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

    fun decryptedDataGetCurrentUserStatus(mDataResponse: RideStatusResponse) {
        rideStatusHelper.decryptedDataGetCurrentUserStatus(mDataResponse)
    }

    val walletBalance: Unit
        get() {
            userDataHelper.fetchWalletBalance()
        }

    /** Timestamp when placeholder animation started — ensures minimum display time. */
    private var placeholderStartTime = 0L
    private val PLACEHOLDER_MIN_DISPLAY_MS = 1500L // minimum 1.5 seconds visible

    override fun onMapReady(p0: GoogleMap) {
        logger.d("HomeTime: ⏱ onMapReady called")
        mapHelper.onMapReady(p0)

        // Wait for map tiles to fully render before fading out placeholder
        p0.setOnMapLoadedCallback {
            logger.d("HomeTime: ⏱ onMapLoaded — tiles rendered")
            fadeOutMapPlaceholderSafe()
        }

        // Safety fallback: if tiles take too long, fade out after 4 seconds
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (mapPlaceholder?.visibility == android.view.View.VISIBLE) {
                logger.d("HomeTime: ⏱ fallback fade-out triggered")
                fadeOutMapPlaceholder()
            }
        }, 4000)
    }

    /**
     * Starts zoom-out animation on the map placeholder.
     * Records start time so fade-out respects minimum display duration.
     */
    private fun startMapPlaceholderZoomOut() {
        mapPlaceholder?.let { placeholder ->
            placeholderStartTime = System.currentTimeMillis()
            placeholder.scaleX = 3.0f
            placeholder.scaleY = 3.0f
            placeholder.alpha = 1f
            placeholder.visibility = android.view.View.VISIBLE
            // Single fast zoom-out from 3.0x → 1.0x over 3 seconds.
            placeholder.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(3000)
                .setInterpolator(android.view.animation.LinearInterpolator())
                .start()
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
                    placeholder.visibility = android.view.View.GONE
                }
                .start()
        }
    }

    /**
     * Animates the "Where To" bottom sheet sliding up from below the screen.
     * Starts off-screen, then slides up after a short delay for a polished entrance.
     */
    private fun animateWhereToBottomSheet() {
        val whereToLayout = binding?.includeHomeInitial?.whereToLayout ?: return
        // Hide immediately before first layout draw — INVISIBLE keeps layout space
        whereToLayout.visibility = android.view.View.INVISIBLE
        // After layout is measured, push off-screen then animate up
        whereToLayout.viewTreeObserver.addOnGlobalLayoutListener(object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                whereToLayout.viewTreeObserver.removeOnGlobalLayoutListener(this)
                // Push fully below the screen
                whereToLayout.translationY = whereToLayout.height.toFloat()
                // Now make visible (won't flash — it's off-screen due to translationY)
                whereToLayout.visibility = android.view.View.VISIBLE
                // Slide up smoothly, then reveal the current location button
                whereToLayout.animate()
                    .translationY(0f)
                    .setDuration(600)
                    .setStartDelay(300)
                    .setInterpolator(android.view.animation.DecelerateInterpolator(1.5f))
                    .withEndAction {
                        // Show current location button only after sheet is fully visible
                        binding?.includeMapIcon?.imgCurrentLocation?.visibility = android.view.View.VISIBLE
                    }
                    .start()
            }
        })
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
                        // Same logic as imgDestinationBack click
                        binding!!.includeFindDriver.imgDestinationBack.performClick()
                    },
                    onEditClick = {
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
                    isHourlyEnabled = Preferences.getInt(mContext, Preferences.KEY_IS_HOURLY_RIDE) == 1
                )
            }
        }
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
                        }
                    )
                }
            }
        }
    }

    /**
     * Updates the vehicle list container: corner radius + handle bar padding
     * depending on promo visibility.
     */
    private fun updateVehicleListContainerStyle(isPromoVisible: Boolean) {
        try {
            val container = binding!!.includeFindDriver.rlVehicleListContainer
            val density = resources.displayMetrics.density
            // More rounded corners when promo is applied (28dp), normal 20dp otherwise
            if (isPromoVisible) {
                container.setBackgroundResource(R.drawable.bg_bottom_sheet_rounded_promo)
                container.setPadding(
                    container.paddingLeft,
                    (4 * density).toInt(),   // Reduced from 8dp
                    container.paddingRight,
                    container.paddingBottom
                )
            } else {
                container.setBackgroundResource(R.drawable.bg_bottom_sheet_rounded)
                container.setPadding(
                    container.paddingLeft,
                    (10 * density).toInt(),  // Reduced from 22dp to fix excess space
                    container.paddingRight,
                    container.paddingBottom
                )
            }
        } catch (_: Exception) {}
    }

    fun showPromoBanner(state: PromoBannerUiState) {
        promoBannerState = state
        composePromoBanner?.visibility = if (state.isVisible) View.VISIBLE else View.GONE
        composePromoBanner?.alpha = 1f
        binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
        // Keep slidingLayoutConfirm transparent so promo rounded top corners show against map
        // Set green only on llConfirmScreen — green peeks behind listing's rounded white corners
        if (state.isVisible) {
            try {
                val hex = state.backgroundColorHex.ifEmpty { "#8B9F1C" }
                binding!!.includeFindDriver.llConfirmScreen.setBackgroundColor(
                    android.graphics.Color.parseColor(hex)
                )
            } catch (_: Exception) {
                binding!!.includeFindDriver.llConfirmScreen.setBackgroundColor(
                    android.graphics.Color.parseColor("#8B9F1C")
                )
            }
        } else {
            binding!!.includeFindDriver.llConfirmScreen.setBackgroundResource(
                R.drawable.bg_bottom_sheet_rounded
            )
        }
        // Update corners and handle padding for promo state
        updateVehicleListContainerStyle(state.isVisible)
    }

    fun hidePromoBanner() {
        promoBannerState = promoBannerState.copy(isVisible = false)
        composePromoBanner?.visibility = View.GONE
        // Use the same rounded white drawable so the corner areas behind rlVehicleListContainer
        // are white instead of transparent (which would show the map through the gaps)
        binding!!.includeFindDriver.llConfirmScreen.setBackgroundResource(
            R.drawable.bg_bottom_sheet_rounded
        )
        // Update corners and handle padding for no-promo state
        updateVehicleListContainerStyle(false)
    }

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
                        currentState == BottomSheetBehavior.STATE_HALF_EXPANDED) {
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
                    maxItems = 3,
                    isSecondList = true,
                    isBottomSheetExpanded = false, // collapsed list never scrolls internally
                    callbacks = vehicleSelectionHelper.createVehicleListCallbacks(isSecondList = true),
                    modifier = Modifier
                )
            }
        }
    }

    fun handleRegionSelected(index: Int, isSecondList: Boolean) {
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
                    isConfirmEnabled = true,
                    isLoading = false,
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
            val coordinator = mainSheet?.parent as? androidx.coordinatorlayout.widget.CoordinatorLayout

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
        val contentLayout = (binding!!.drawerLayout as android.view.ViewGroup).getChildAt(0) as? android.view.ViewGroup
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
                    onBackClick = { onPlacePickerBackClick() },
                    onMyLocationClick = { onPlacePickerMyLocationClick() },
                    onConfirmClick = { onPlacePickerConfirmClick() },
                    onNoRegionConfirmClick = { onPlacePickerNoRegionConfirmClick() }
                )
            }
        }
    }

    private fun onPlacePickerMyLocationClick() {
        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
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

    private fun onPlacePickerConfirmClick() {
        // Hide compose overlay and clear place text
        placePickerState.isVisible = false
        binding!!.composePlacePicker.visibility = View.GONE

        // ── ALWAYS use current camera position as the definitive lat/lng ──
        // The user sees a pin at the map center — that IS the selected location.
        // selectedLatSetOnMap may be stale if the user dragged the map and confirmed
        // before onCameraIdle could fire and update the cached values.
        if (mMap != null) {
            val cameraTarget = mMap!!.cameraPosition.target
            selectedLatSetOnMap = cameraTarget.latitude
            selectedLongSetOnMap = cameraTarget.longitude
            logger.d("SetOnMap: Confirm - using camera lat=${cameraTarget.latitude}, lng=${cameraTarget.longitude}")
        }
        // If async geocode hasn't set the address yet, do a synchronous reverse geocode
        // from the CURRENT camera position (REVERSE_GEOCODE_URL → Nominatim fallback).
        // We do NOT read from Preferences here because they may contain a stale address
        // from a previous set-on-map session.
        if (selectedPlaceSetOnMap.isEmpty() && selectedLatSetOnMap != 0.0 && selectedLongSetOnMap != 0.0) {
            logger.d("SetOnMap: Confirm - address empty, doing sync geocode for lat=$selectedLatSetOnMap, lng=$selectedLongSetOnMap")
            val syncAddress = AddressUtil.fetchAddressSync(selectedLatSetOnMap, selectedLongSetOnMap)
            if (syncAddress.isNotEmpty()) {
                selectedPlaceSetOnMap = syncAddress
                // Also save to preferences so downstream code can read it
                if (currentEditFocus) {
                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, syncAddress)
                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME_SHORT, syncAddress)
                } else {
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, syncAddress)
                    Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_SHORT, syncAddress)
                }
                logger.d("SetOnMap: Confirm - got address from sync geocode '$syncAddress'")
            }
        }

        placePickerState.placeName = ""
        placePickerState.placeAddress = ""

        // Prevent setText from triggering search
        skipNextSearchTrigger = true

        // Restore the Compose Where-To card
        showComposeWhereToSheet(true)
        forceComposeReLayout()

            logger.d("SetOnMap: Confirm - manageState=$manageState, lat=$selectedLatSetOnMap, lng=$selectedLongSetOnMap, place='$selectedPlaceSetOnMap'")

        if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.VISIBLE)
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, selectedLatSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, selectedLongSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, selectedPlaceSetOnMap)
            Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "true")

            sourceLatitude = selectedLatSetOnMap
            sourceLongitude = selectedLongSetOnMap
            logger.d("SetOnMap: OPEN_PLACE_SOURCE - srcLat=$sourceLatitude, srcLng=$sourceLongitude, name='$selectedPlaceSetOnMap'")

            Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
            Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, selectedPlaceSetOnMap.length)
            binding!!.includeHomeInitial.editTextSearchInitial.setText(selectedPlaceSetOnMap)
            whereToState = whereToState.copy(
                sourceText = selectedPlaceSetOnMap,
                showCurrentLocation = false,
                isSearching = false,
                searchResults = emptyList(),
                requestDestinationFocus = true
            )
        } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST) {
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.VISIBLE)
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, selectedLatSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, selectedLongSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, selectedPlaceSetOnMap)
            logger.d("SetOnMap: OPEN_PLACE_DEST - destLat=$selectedLatSetOnMap, destLng=$selectedLongSetOnMap, srcLat=$sourceLatitude, srcLng=$sourceLongitude")

            Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
            Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, selectedPlaceSetOnMap.length)
            binding!!.includeHomeInitial.editTextSearchDestInitial.setText(selectedPlaceSetOnMap)
            whereToState = whereToState.copy(
                destinationText = selectedPlaceSetOnMap,
                showCurrentLocation = false,
                isSearching = false,
                searchResults = emptyList()
            )
            destinationLatitude = selectedLatSetOnMap
            destinationLongitude = selectedLongSetOnMap

            // Set destination search text immediately so it's ready when vehicle listing shows
            destinationSearchText = selectedPlaceSetOnMap
            logger.d("SetOnMap: OPEN_PLACE_DEST - destinationSearchText='$destinationSearchText', selectedPlaceSetOnMap='$selectedPlaceSetOnMap'")

            // Ensure source has valid coordinates before opening vehicle listing
            val srcLat = Preferences.get(mContext, Preferences.KEY_SOURCE_LAT) ?: "0.0"
            if (srcLat == "0.0" || srcLat.isEmpty()) {
                if (currentLatitude != 0.0) {
                    val resolvedAddr = Preferences.get(mContext, Preferences.KEY_CURRENT_LOCATION) ?: ""
                    Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString())
                    Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString())
                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, resolvedAddr)
                    sourceLatitude = currentLatitude
                    sourceLongitude = currentLongitude
                }
            }

            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                openFindADriverScreen("OPEN_PLACE_DEST")
            }, 300)
        } else if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER) {
            binding!!.includeFindDriver.relativeFindDriver.visibility = View.VISIBLE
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
            Preferences.save(mContext, Preferences.KEY_SOURCE_IS_CUSTOM, "true")

            Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
            Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, selectedPlaceSetOnMap.length)
            binding!!.includeHomeInitial.editTextSearchInitial.setText(selectedPlaceSetOnMap)
            whereToState = whereToState.copy(sourceText = selectedPlaceSetOnMap)
            sourceLatitude = selectedLatSetOnMap
            sourceLongitude = selectedLongSetOnMap

            openFindADriverScreen("OPEN_PLACE_SOURCE_MAPMARKER")
        } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
            binding!!.includeFindDriver.relativeFindDriver.visibility = View.VISIBLE
            binding!!.includeFindDriver.relativeFindDriver.isEnabled = true
            binding!!.menuImgView.visibility = View.GONE
            binding!!.txtMainHeading.visibility = View.GONE
            binding!!.includeHomeInitial.whereToLayout.setVisibility(View.GONE)
            MarkerHelper().clearCustomerMarkers(markersCustomers)
            if (pathToDropLocationPolyline != null) {
                pathToDropLocationPolyline!!.remove()
            }
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, selectedLatSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, selectedLongSetOnMap.toString())
            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, selectedPlaceSetOnMap)

            Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
            Preferences.saveInt(mContext, Preferences.SELECTED_PLACE_LENGTH, selectedPlaceSetOnMap.length)
            binding!!.includeHomeInitial.editTextSearchDestInitial.setText(selectedPlaceSetOnMap)
            whereToState = whereToState.copy(destinationText = selectedPlaceSetOnMap)
            destinationLatitude = selectedLatSetOnMap
            destinationLongitude = selectedLongSetOnMap

            // Set destination search text immediately so it's ready when vehicle listing shows
            destinationSearchText = selectedPlaceSetOnMap
            logger.d("SetOnMap: OPEN_PLACE_DEST_MAPMARKER - destinationSearchText='$destinationSearchText'")

            openFindADriverScreen("OPEN_PLACE_DEST_MAPMARKER")
        }

        // Reset search trigger flag after all synchronous callbacks complete
        android.os.Handler(android.os.Looper.getMainLooper()).post { skipNextSearchTrigger = false }
    }


    private fun onPlacePickerNoRegionConfirmClick() {
        // Same as confirm click for no-region case
        onPlacePickerConfirmClick()
    }

    private fun onPlacePickerBackClick() {
        // Hide compose overlay
        placePickerState.isVisible = false
        binding!!.composePlacePicker.visibility = View.GONE

        binding!!.drawerLayout.fitsSystemWindows = true
        binding!!.includeMapIcon.imgCurrentLocation.visibility = View.VISIBLE
        binding!!.includeMapIcon.googleLogo.visibility = View.GONE
        binding!!.rrBlurToolbar.visibility = View.VISIBLE

        // Restore the Compose Where-To card that was hidden when place picker opened
        showComposeWhereToSheet(true)
        forceComposeReLayout()

        if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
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
            binding!!.includeFindDriver.relativeFindDriver.visibility = View.VISIBLE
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

                val destinationLat = Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT).toDouble()
                val destinationLong = Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG).toDouble()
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
            binding!!.includeFindDriver.relativeFindDriver.visibility = View.VISIBLE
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

                val destinationLat = Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT).toDouble()
                val destinationLong = Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG).toDouble()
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
    }

    /** Check if the Compose place picker overlay is visible */
    fun isComposePlacePickerVisible(): Boolean = placePickerState.isVisible

    /** Update Compose place picker with geocode data (called from OpenStreetGeoCodeHelper).
     *  Always shows "Confirm Pickup/Drop Location" label as per user request. */
    fun updatePlacePickerComposeData(placeName: String, placeAddress: String) {
        if (isComposePlacePickerVisible()) {
            placePickerState.isLoading = false
            placePickerState.isNoRegion = false
            placePickerState.isSource = currentEditFocus

            // Always set the confirm label text as per user request
            placePickerState.placeName = if (currentEditFocus)
                getString(R.string.conf_pickup_loc)
            else getString(R.string.cnf_drop)

            placePickerState.placeAddress = if (currentEditFocus)
                getString(R.string.pick_uploc)
            else getString(R.string.destination)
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

    companion object {
        private val ALL_PERMISSIONS_RESULT = 101
        var behaviorInitial: BottomSheetBehavior<*>? = null
        var whereToKeyboardMode: WhereToKeyboardMode? = null

    }
}
