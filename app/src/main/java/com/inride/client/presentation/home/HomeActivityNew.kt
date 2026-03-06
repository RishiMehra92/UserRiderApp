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
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.text.Editable
import android.text.TextWatcher
import android.util.DisplayMetrics
import android.util.Log
import android.view.Menu
import android.view.MotionEvent
import android.view.View
import android.view.View.OnFocusChangeListener
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.drawerlayout.widget.DrawerLayout.DrawerListener
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.airbnb.lottie.LottieAnimationView
import com.facebook.shimmer.Shimmer.AlphaHighlightBuilder
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.common.api.Status
import com.google.android.gms.location.FusedLocationProviderClient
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
import com.google.gson.reflect.TypeToken
import com.inride.client.Models.EngagementStatus
import com.inride.client.Models.RideResponse.RideStatusResponse
import com.inride.client.Models.fetchaddress.Recent
import com.inride.client.Models.fetchaddress.SavedAddress
import com.inride.client.Models.hometab.Datum
import com.inride.client.Models.hometab.List
import com.inride.client.Models.hometab.MessageEvent
import com.inride.client.Models.regionfare.Driver
import com.inride.client.Models.regionfare.Region
import com.inride.client.Models.settingModel.CityHourlyRate
import com.inride.client.Models.settingModel.RegionImage
import com.inride.client.Models.settingModel.SideMenu
import com.inride.client.Models.verifyOTP.MapPriority
import com.inride.client.Models.verifyOTP.ReverseApiPriority
import com.inride.client.NewSchedule.ScheduleNewModel
import com.inride.client.R
import com.inride.client.Utils.AppKillService
import com.inride.client.adapters.VehiclesRegionAdapter
import com.inride.client.adapters.VehiclesSecondRegionAdapter
import com.inride.client.adapters.ViewPager2Adapter
import com.inride.client.common.Preferences
import com.inride.client.common.TopSheetBehavior
import com.inride.client.common.TouchableMapFragment
import com.inride.client.common.Utils
import com.inride.client.common.WhereToKeyboardMode
import com.inride.client.databinding.ActivityHomeBinding
import com.inride.client.location.IBaseLocationListener
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.wallet.AddDifferenceWalletActivityNew
import com.inride.client.presentation.wallet.WalletBalanceActivityNew
import com.inride.client.receiver.MyReceiver
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.socketcode.CustomerRequestSocket
import com.makeramen.roundedimageview.RoundedImageView
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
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
import com.inride.client.activity.BaseActivity
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.startbid.StartBidActivityNew
import com.inride.client.activity.OfferYourFareActivity
import com.inride.client.activity.SessionExpiredActivity
import com.inride.client.activity.ArrvingDriverActivity
import com.inride.client.presentation.rating.RatingScreenActivityNew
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
import com.inride.client.presentation.home.ui.VehicleRegionListCallbacks
import com.inride.client.presentation.home.ui.VehicleRegionHelper
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.common.MyBottomSheetDialog
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.inride.client.presentation.home.helper.RefrralHelper

@AndroidEntryPoint
class HomeActivityNew : BaseActivity(), OnMapReadyCallback, DrawerListener, IBaseLocationListener,
    OnMarkerClickListener {
    val apiHelper = ApiHelper(this)
    val sideDrawerHelper = SideDrawerHelper(this)
    val mapHelper = MapHelper(this)
    val scheduleHelper = ScheduleHelper(this)
    val refrralHelper = RefrralHelper(this)
    val notificationHelper = NotificationHelper(this)
    val driverHelper = DriverHelper(this)
    val bottomSheetHelper = BottomSheetHelper(this)
    val openStreetGeoCodeHelper = OpenStreetGeoCodeHelper(this)
    var binding: ActivityHomeBinding? = null
    var locationManager: LocationManager? = null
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
    var scheduleDateTime: String = ""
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

    private var isBackButtonPress = false
    var currentEditFocus: Boolean = true
    var isScheduleON = false
    var isFromDriver = false
    private var isBackPress = false

    var mUserMenu: MutableList<SideMenu?>? = ArrayList<SideMenu?>()
    var regionImages: MutableList<RegionImage?>? = ArrayList<RegionImage?>()
    var newMenu: MutableList<SideMenu?> = ArrayList<SideMenu?>()


    var bottomCurrentLocation: Int = 0
    var bottomGoogleLogo: Int = 0


    var gofromfindDriver: Int = 0
    var isSingleclick: Boolean = false

    //  ViewPagerAdapter viewPagerAdapter;
    var viewPagerAdapter: ViewPager2Adapter? = null
    var viewPagerAdapterInside: ViewPager2Adapter? = null
    var homeTabListModel: MutableList<Datum?>? = ArrayList<Datum?>()
    var fusedLocationClient: FusedLocationProviderClient? = null

    var mapFragment: SupportMapFragment? = null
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


    var vehiclesRegionAdapter: VehiclesRegionAdapter? = null
    var vehiclesSecondRegionAdapter: VehiclesSecondRegionAdapter? = null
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
        super.onCreate(savedInstanceState)
        // Start the service
        startService(Intent(this, AppKillService::class.java))
        if (Preferences.get(mContext, Preferences.LAST_SESSION_DATA) != "") {
            val i = Intent(mContext, StartBidActivityNew::class.java)
            startActivity(i)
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
        setContentView(binding!!.getRoot())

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
                        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                            currentLatitude =
                                Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                            currentLongitude =
                                Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
                        }
                        LatLng(currentLatitude, currentLongitude)

                        MarkerHelper().clearCurrentLocationMarker(markersCurrentLocation)

                        if (mMap != null) {
                            // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
                        }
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
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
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
                Log.e("Selected_Page", position.toString())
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
                Log.e("Selected_Page", position.toString())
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

        if (Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE) == "") {
            callFetchAddress("1")
        } else {
            try {
                val lastDate = Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE)
                Log.d("rajuuuuu11", Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE))

                val myDate = Date()
                val sdf = SimpleDateFormat("dd/MM/yyyy")
                val currentDate = sdf.format(myDate)
                Log.d("rajuuuuu22", currentDate)
                if (currentDate == lastDate) {
                    Log.d("rajuuuuu", "111")
                } else {
                    Log.d("rajuuuuu", "2222")
                    Preferences.save(mContext, Preferences.KEY_LAST_SYNC_DATE, currentDate)
                    Log.d("rajuuuuu", currentDate)
                    callFetchAddress("2")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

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
            if (permissionsToRequest!!.size > 0) requestPermissions(
                permissionsToRequest!!.toTypedArray() as Array<String?>,
                ALL_PERMISSIONS_RESULT
            )
        }

        mapFragment = supportFragmentManager
            .findFragmentById(R.id.googleMap) as SupportMapFragment?
        mapFragment!!.getMapAsync(this)

        val defaultParamsCurrent =
            binding!!.includeMapIcon.imgCurrentLocation.layoutParams as RelativeLayout.LayoutParams

        bottomCurrentLocation = defaultParamsCurrent.bottomMargin

        val defaultParamsGoogle =
            binding!!.includeMapIcon.googleLogo.layoutParams as RelativeLayout.LayoutParams

        bottomGoogleLogo = defaultParamsGoogle.bottomMargin


        firework_new = binding!!.includeFindDriver.fireworkNew
        sideDrawerHelper.setupDrawer()

        mapTouchFragment =
            supportFragmentManager.findFragmentById(R.id.googleMap) as TouchableMapFragment?

        Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip3")
        checkPromoAppliedStrip()

        val mLayoutManager2 = LinearLayoutManager(applicationContext)
        binding!!.includeHomeInitial.recyclerAutoCompleteSearch.setLayoutManager(mLayoutManager2)

        topBarAnimation = binding!!.includeHomeInitial.topBarAnimation
        behaviorInitial =
            BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeHomeInitial.slidingLayoutInital!!)
        topBehaviour = TopSheetBehavior.from<ConstraintLayout?>(topBarAnimation!!)

        binding!!.includeHomeInitial.shimmerViewHome.setShimmer(
            AlphaHighlightBuilder().setDuration(
                2000L
            ).build()
        )

        //****** Find a driver ********//
        composeVehicleList = binding!!.includeFindDriver.composeVehicleList
        composeVehicleListSecond = binding!!.includeFindDriver.composeVehicleListSecond
        recyclerViewVehicle = composeVehicleList
        recyclerViewVehicleSecond = composeVehicleListSecond
        // ComposeViews don't need LayoutManager — handled by LazyColumn internally
        behaviorConfirm = BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeFindDriver.slidingLayoutConfirm!!)
        behaviorConfirmButton =
            BottomSheetBehavior.from<ConstraintLayout?>(binding!!.includeFindDriver.slidingLayoutBottomConfirm!!)
        try {
            binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container).setShimmer(AlphaHighlightBuilder().setDuration(2000L).build())
            binding!!.includeFindDriver.shimmerViewContainerCarList.setShimmer(
                AlphaHighlightBuilder().setDuration(2000L).build()
            )
            binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_two).setShimmer(
                AlphaHighlightBuilder().setDuration(2000L).build()
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
        behaviorConfirm!!.maxHeight = 600 * 3
        behaviorConfirmButton!!.maxHeight = 300 * 3

        // Initialize shimmer variables
        shimmerLayout = binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container)
        shimmer_view_container_two = binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_two)
        shimmer_view_dialog = binding!!.getRoot().findViewById<ConstraintLayout>(R.id.shimmer_view_dialog)
        shimmer_view_dialogFindDriverConfirm = binding!!.getRoot().findViewById<ConstraintLayout>(R.id.shimmer_view_dialogFindDriverConfirm)
        info_layout = binding!!.getRoot().findViewById<FrameLayout?>(R.id.info_layout)
        vvCouponCodeConfirm = binding!!.getRoot().findViewById<View?>(R.id.vvCouponCodeConfirm)
        tvCouponCode = binding!!.getRoot().findViewById<TextView?>(R.id.tvCouponCode)

        fetcurrentLocation()

        if (paymentPrereference == "1") {
            binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text = getString(R.string.cash_payment)
        } else {
            binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text = getString(R.string.wallet_payment)
        }

        if (Preferences.getInt(mContext, Preferences.KEY_IS_HOURLY_RIDE) == 1) {
            binding!!.includeFindDriver.llHourlyRide.visibility = View.VISIBLE
        } else {
            binding!!.includeFindDriver.llHourlyRide.visibility = View.VISIBLE
        }

        sideDrawerHelper.setupDrawerClickListeners()

        binding!!.includeFindDriver.llHourlyBack.setOnClickListener {
            if (isPromoVisible) {
                binding!!.includeFindDriver.swipeLayoutDriver.visibility = View.VISIBLE
                binding!!.includeFindDriver.llCashBackDriver.visibility = View.VISIBLE
            } else {
                Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip4")
                checkPromoAppliedStrip()
            }

            //callApiGetRegionFare();
            binding!!.includeFindDriver.llHourlyBack.visibility = View.GONE
            binding!!.includeFindDriver.llHourlyRide.visibility = View.VISIBLE
            binding!!.includeFindDriver.llFinddriverScheduleride.visibility = View.VISIBLE

            if (regions != null) {
                for (i in regions.indices) {
                    regions[i]!!.isHourly = false
                }
            }

            if (Oldregions != null) {
                for (i in Oldregions.indices) {
                    Oldregions[i]!!.isHourly = false
                }
            }

            if (Secondregions != null) {
                for (i in Secondregions.indices) {
                    Secondregions[i]!!.isHourly = false
                }
            }

            refreshVehicleLists()
        }

        binding!!.includeFindDriver.llHourlyRide.setOnClickListener {
            if (binding!!.includeHomeInitial.swipeLayout.visibility == View.VISIBLE) {
                binding!!.includeFindDriver.swipeLayoutDriver.visibility = View.GONE
                binding!!.includeFindDriver.llCashBackDriver.visibility = View.GONE
            }
            binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE

            if (vehiclesRegionAdapter != null) {
                binding!!.includeFindDriver.llHourlyBack.visibility = View.VISIBLE
                binding!!.includeFindDriver.llHourlyRide.visibility = View.GONE
                binding!!.includeFindDriver.llFinddriverScheduleride.visibility = View.GONE
                if (regions != null) {
                    for (i in regions.indices) {
                        regions[i]!!.isHourly = true
                    }
                }

                if (Oldregions != null) {
                    for (i in Oldregions.indices) {
                        Oldregions[i]!!.isHourly = true
                    }
                }

                if (Secondregions != null) {
                    for (i in Secondregions.indices) {
                        Secondregions[i]!!.isHourly = true
                    }
                }

                refreshVehicleLists()
            }
        }

        refrralHelper.setupPromoClickListeners()

        binding!!.includePlacePicker.btnMyLocationOnSetOnMap.setOnClickListener {
            if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                currentLongitude =
                    Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            }
            val currentLocation = LatLng(currentLatitude, currentLongitude)
            mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f),
                800,
                null
            )
        }

        binding!!.includeFindDriver.noRegionDriverInfoLayout.setOnClickListener { }

        binding!!.includeFindDriver.llPaymentDialog.setOnClickListener {
            val i = Intent(mContext, WalletBalanceActivityNew::class.java)
            i.putExtra("isFromWhereTo", true)
            //startActivity(i);
            startActivityForResult(i, 1011)
        }

        placeAutocomplete =
            supportFragmentManager.findFragmentById(R.id.place_autocomplete) as AutocompleteSupportFragment?
        placeAutocomplete!!.setPlaceFields(
            mutableListOf<Field?>(
                Field.ID,
                Field.NAME,
                Field.LAT_LNG,
                Field.ADDRESS,
                Field.ADDRESS_COMPONENTS
            )
        )


        placeAutocomplete!!.setOnPlaceSelectedListener(object : PlaceSelectionListener {
            override fun onError(status: Status) {
            }

            override fun onPlaceSelected(place: Place) {
                val latitude = place.latLng.latitude
                val longitude = place.latLng.longitude
                mMap!!.clear()
                mMap!!.setOnMapLoadedCallback {
                    callGetCityApiOnSetOnMap(latitude, longitude)
                    if (this@HomeActivityNew.currentEditFocus) mMap!!.moveCamera(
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

        binding!!.includePlacePicker.btnConfirmDestinationOnSetOnMap.setOnClickListener {
            binding!!.includePlacePicker.tvPlaceNameOnSetOnMap.text = ""
            binding!!.includePlacePicker.tvPlaceAddressOnSetOnMapText.text = ""

            if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
                binding!!.includePlacePicker.llPlacePickerMain.visibility = View.GONE
                binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.VISIBLE)
                Preferences.save(
                    mContext,
                    Preferences.KEY_SOURCE_LAT,
                    selectedLatSetOnMap.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_SOURCE_LONG,
                    selectedLongSetOnMap.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_SOURCE_NAME,
                    selectedPlaceSetOnMap + ""
                )

                if (!isFromMarkerClick) {
                    Preferences.save(mContext, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                    Preferences.saveInt(
                        mContext,
                        Preferences.SELECTED_PLACE_LENGTH,
                        selectedPlaceSetOnMap.length
                    )
                    binding!!.includeHomeInitial.editTextSearchInitial.setText(selectedPlaceSetOnMap)

                    binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
                }
            } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST) {
                binding!!.includePlacePicker.llPlacePickerMain.visibility = View.GONE
                binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.VISIBLE)
                Preferences.save(
                    mContext,
                    Preferences.KEY_DESTINATION_LAT,
                    selectedLatSetOnMap.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_DESTINATION_LONG,
                    selectedLongSetOnMap.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_DESTINATION_NAME,
                    selectedPlaceSetOnMap + ""
                )

                openFindADriverScreen("OPEN_PLACE_DEST")
            } else if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER) {
                binding!!.includePlacePicker.llPlacePickerMain.visibility = View.GONE
                binding!!.includeFindDriver.relativeFindDriver.visibility = View.VISIBLE
                binding!!.menuImgView.visibility = View.GONE
                binding!!.txtMainHeading.visibility = View.GONE
                binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.GONE)
                MarkerHelper().clearCustomerMarkers(markersCustomers)
                if (pathToDropLocationPolyline != null) {
                    pathToDropLocationPolyline!!.remove()
                }

                Preferences.save(
                    mContext,
                    Preferences.KEY_SOURCE_LAT,
                    selectedLatSetOnMap.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_SOURCE_LONG,
                    selectedLongSetOnMap.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_SOURCE_NAME,
                    selectedPlaceSetOnMap + ""
                )

                if (!isFromMarkerClick) {
                    binding!!.includeHomeInitial.editTextSearchInitial.setText(selectedPlaceSetOnMap)
                }
                openFindADriverScreen("OPEN_PLACE_SOURCE_MAPMARKER")
            } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
                binding!!.includePlacePicker.llPlacePickerMain.visibility = View.GONE
                binding!!.includeFindDriver.relativeFindDriver.visibility = View.VISIBLE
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
                    selectedLatSetOnMap.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_DESTINATION_LONG,
                    selectedLongSetOnMap.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_DESTINATION_NAME,
                    selectedPlaceSetOnMap + ""
                )
                openFindADriverScreen("OPEN_PLACE_DEST_MAPMARKER")
            }
        }

        binding!!.includePlacePicker.btnBackSetOnMap.setOnClickListener {
            binding!!.drawerLayout.fitsSystemWindows = true

            binding!!.includeMapIcon.imgCurrentLocation.visibility = View.VISIBLE
            binding!!.includeMapIcon.googleLogo.visibility = View.VISIBLE
            binding!!.rrBlurToolbar.visibility = View.VISIBLE
            if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
                binding!!.includePlacePicker.llPlacePickerMain.visibility = View.GONE
                binding!!.includeHomeInitial.whereToLayout.setVisibility(View.VISIBLE)
                binding!!.menuImgView.visibility = View.VISIBLE
                binding!!.txtMainHeading.visibility = View.VISIBLE


                if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                    currentLatitude =
                        Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                    currentLongitude =
                        Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
                }
                val currentLocation = LatLng(currentLatitude, currentLongitude)
                val padding = (screenHeight / 100.0f).toInt() * 42
                mMap!!.setPadding(0, 0, 150, padding)
                mMap!!.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f),
                    800,
                    null
                )
            } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST) {
                binding!!.includePlacePicker.llPlacePickerMain.visibility = View.GONE
                binding!!.includeHomeInitial.whereToLayout.setVisibility(View.VISIBLE)
                binding!!.menuImgView.visibility = View.VISIBLE
                binding!!.txtMainHeading.visibility = View.VISIBLE

                if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                    currentLatitude =
                        Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                    currentLongitude =
                        Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
                }
                val currentLocation = LatLng(currentLatitude, currentLongitude)
                val padding = (screenHeight / 100.0f).toInt() * 42

                mMap!!.setPadding(0, 0, 150, padding)
                mMap!!.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f),
                    800,
                    null
                )
            } else if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER) {
                binding!!.includePlacePicker.llPlacePickerMain.visibility = View.GONE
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

                Handler().postDelayed({
                    val sourceLat =
                        Preferences.get(mContext, Preferences.KEY_SOURCE_LAT).toDouble()
                    val sourceLong =
                        Preferences.get(mContext, Preferences.KEY_SOURCE_LONG).toDouble()
                    val sourceLocation = LatLng(sourceLat, sourceLong)

                    val destinationLat =
                        Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT)
                            .toDouble()
                    val destinationLong =
                        Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG)
                            .toDouble()
                    val destinationLocation = LatLng(destinationLat, destinationLong)

                    val builder = LatLngBounds.Builder()
                    builder.include(sourceLocation).include(destinationLocation)

                    val bottom = (screenHeight / 100.0f).toInt() * 45

                    val top = (screenHeight / 100.0f).toInt() * 10

                    val padding = (screenHeight / 100.0f).toInt() * 12

                    mMap!!.setPadding(150, top, 150, bottom)
                    mMap!!.animateCamera(
                        CameraUpdateFactory.newLatLngBounds(
                            builder.build(),
                            padding
                        ), 1000, null
                    )
                }, 1000)
            } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
                binding!!.includePlacePicker.llPlacePickerMain.visibility = View.GONE
                binding!!.includeFindDriver.relativeFindDriver.visibility = View.VISIBLE
                binding!!.includeFindDriver.relativeFindDriver.isEnabled = true
                binding!!.menuImgView.visibility = View.GONE
                binding!!.txtMainHeading.visibility = View.GONE
                binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.GONE)
                if (markersCustomers != null && markersCustomers.size > 0) {
                    markersCustomers[0].isVisible = true
                    markersCustomers[1].isVisible = true
                }
                if (pathToDropLocationPolyline != null) {
                    pathToDropLocationPolyline!!.isVisible = true
                }

                Handler().postDelayed({
                    val sourceLat =
                        Preferences.get(mContext, Preferences.KEY_SOURCE_LAT).toDouble()
                    val sourceLong =
                        Preferences.get(mContext, Preferences.KEY_SOURCE_LONG).toDouble()
                    val sourceLocation = LatLng(sourceLat, sourceLong)

                    val destinationLat =
                        Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT)
                            .toDouble()
                    val destinationLong =
                        Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG)
                            .toDouble()
                    val destinationLocation = LatLng(destinationLat, destinationLong)

                    val builder = LatLngBounds.Builder()
                    builder.include(sourceLocation).include(destinationLocation)

                    val bottom = (screenHeight / 100.0f).toInt() * 45

                    val top = (screenHeight / 100.0f).toInt() * 10

                    val padding = (screenHeight / 100.0f).toInt() * 12

                    mMap!!.setPadding(150, top, 150, bottom)
                    mMap!!.animateCamera(
                        CameraUpdateFactory.newLatLngBounds(
                            builder.build(),
                            padding
                        ), 1000, null
                    )
                }, 1000)
            }
        }

        binding!!.includeFindDriver.imgDestinationBack.setOnClickListener {
            isFromDriver = false
            MarkerHelper().clearCustomerMarkers(markersCustomers)
            rideTime = ""
            rideDistance = ""
            if (mDriverList != null && mDriverList!!.size > 0) {
                mDriverList!!.clear()
            }
            Preferences.save(
                mContext,
                Preferences.KEY_SOURCE_LAT,
                currentLatitude.toString() + ""
            )
            Preferences.save(
                mContext,
                Preferences.KEY_SOURCE_LONG,
                currentLongitude.toString() + ""
            )

            filterReverseGeoCodeData(false, false)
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

            regions!!.clear()
            Oldregions!!.clear()
            Secondregions!!.clear()
            if (vehiclesRegionAdapter != null) {
                refreshVehicleLists()
            }
            shimmerLayout!!.visibility = View.VISIBLE
            binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.VISIBLE
            shimmer_view_dialogFindDriverConfirm!!.visibility = View.VISIBLE
            mMap!!.clear()
            setupCurrentLocationButton()
        }
        binding!!.includeFindDriver.btnChangeRegion.setOnClickListener {
            rideTime = ""
            rideDistance = ""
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

            behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)
        }

        binding!!.includeFindDriver.imgDestinationRight.setOnClickListener {
            rideTime = ""
            rideDistance = ""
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

            openWhereToBotoomSheet()

            Handler().postDelayed(object : Runnable {
                override fun run() {
                    val start = binding!!.includeHomeInitial.editTextSearchDestInitial.selectionStart
                    val end = binding!!.includeHomeInitial.editTextSearchDestInitial.selectionEnd
                    if (start != end) {
                        val selectedText = binding!!.includeHomeInitial.editTextSearchDestInitial.text.toString()
                            .substring(start, end)
                        Log.d("SelectedText", selectedText)
                        binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                    }
                }
            }, 1000)

            fromDriver = true
            val destinationName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME)
            binding!!.includeHomeInitial.editTextSearchDestInitial.setText(destinationName)
            binding!!.includeHomeInitial.editTextSearchDestInitial.setSelection(binding!!.includeHomeInitial.editTextSearchDestInitial.text.length)
            binding!!.includeHomeInitial.editTextSearchDestInitial.selectAll()

            //linearRecentView.setVisibility(View.VISIBLE);
            regions!!.clear()
            Oldregions!!.clear()
            Secondregions!!.clear()
            if (vehiclesRegionAdapter != null) {
                refreshVehicleLists()
            }

            shimmerLayout!!.visibility = View.VISIBLE
            binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.VISIBLE
            shimmer_view_dialogFindDriverConfirm!!.visibility = View.VISIBLE
        }
        binding!!.includeFindDriver.buttonConfirmRequest.setOnClickListener {
            // Find selected region from Compose-managed region lists
            @Suppress("UNCHECKED_CAST")
            val selectedRegion = (regions as? ArrayList<Region>)?.firstOrNull { it.isSelected }
            if (selectedRegion != null) {
                Log.e("Yaad", "2")
                val nearestDriverEta = selectedRegion.nearestDriverEta
                if (nearestDriverEta != null && nearestDriverEta == 0) {
                    val title = selectedRegion.regionName + " " + getString(R.string.cars_busy)
                    binding!!.includeFindDriver.tvNoRegionTitle.text = title
                    binding!!.includeFindDriver.llNoRegionFound.visibility = View.VISIBLE
                    binding!!.includeFindDriver.llNoRegionFound.postDelayed({
                        binding!!.includeFindDriver.llNoRegionFound.visibility = View.GONE
                    }, 3000)
                } else {
                    if (selectedRegion.promo_applied != 0) {
                        val walletBala = Preferences.getDouble(mContext, Preferences.WALLET_BALANCE)
                        val farePrice = selectedRegion.after_promo_fare

                        if (Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE)
                                .equals("2", ignoreCase = true)
                        ) {
                            if (walletBala >= farePrice) {
                                Log.e("Yaad", "Hourly==" + selectedRegion.isHourly)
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
                                Log.e("Yaad", "Hourly22==" + selectedRegion.isHourly)
                                if (selectedRegion.isHourly) {
                                    callApiStartBidHourly(selectedRegion, binding!!.includeFindDriver.buttonConfirmRequest)
                                } else {
                                    val amountToBeAdd = farePrice - walletBala
                                    val mAmt = ceil(amountToBeAdd).toInt()
                                    val `in` =
                                        Intent(mContext, AddDifferenceWalletActivityNew::class.java)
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
                        Log.e("Yaad", "Hourly33==" + selectedRegion.isHourly)
                        if (selectedRegion.isHourly) {
                            callApiStartBidHourly(selectedRegion, binding!!.includeFindDriver.buttonConfirmRequest)
                        } else {
                            isOfferFareShow = true
                            gofromfindDriver = 1
                            binding!!.includeFindDriver.llNoRegionFound.visibility = View.GONE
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

        binding!!.includeMapIcon.imgCurrentLocation.setOnClickListener { //amn back
            if (mMap != null) {
                if (binding!!.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE) {
                    var bottom = 30
                    if (binding!!.includeFindDriver.relPromoCodeView.visibility == View.VISIBLE) {
                        bottom = (screenHeight / 100.0f).toInt() * 48
                    } else {
                        bottom = (screenHeight / 100.0f).toInt() * 38
                    }
                    val top = (screenHeight / 100.0f).toInt() * 11
                    val padding = (screenHeight / 100.0f).toInt() * 11
                    Log.e("MapPadding", "3")
                    mMap!!.setPadding(80, top, 80, bottom)

                    Log.e("Google-Animater", "12")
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

        binding!!.includeHomeInitial.recyclerAutoCompleteSearch.setOnTouchListener { view: View?, motionEvent: MotionEvent? ->
            Utils.hideKeyboard(this@HomeActivityNew)
            false
        }

        binding!!.includeHomeInitial.imgSetOnMapDestination.setOnClickListener { setOnMapDestinationClick() }

        binding!!.includeHomeInitial.imgSetOnMapSource.setOnClickListener { view: View? -> setOnMapSourceClick() }

        binding!!.includeHomeInitial.editTextSearchDestInitial.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun afterTextChanged(s: Editable) {
                if (s.toString() != "") {
                    Preferences.saveBool(mContext, Preferences.KEY_IS_DEST_LOCATION_EDIT, true)
                    topBehaviour!!.setState(TopSheetBehavior.STATE_EXPANDED)
                    if (s.toString() != "") {
                        binding!!.includeHomeInitial.imgCloseDestination.visibility = View.VISIBLE

                        if (s.toString().length > 3) {
                            Log.e("SearchView", "Visibile")
                            binding!!.includeHomeInitial.llSearchView.visibility = View.VISIBLE
                            binding!!.includeHomeInitial.linearRecentView.visibility = View.GONE
                            if (s.toString().length % 2 == 0) {
                                filterSearchAutocompleteApi(s.toString(), "destination")
                            }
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
                if (s.toString() != "") {
                    if (s.toString() != "" && s.toString() != getString(R.string.current_location)) {
                        if (Preferences.get(mContext, Preferences.SELECTED_PLACE) != "" ||
                            Preferences.get(mContext, Preferences.SELECTED_PLACE) == "PLACE_CLICK"
                        ) {
                            if (binding!!.includeHomeInitial.editTextSearchInitial.text.length != Preferences.getInt(
                                    mContext,
                                    Preferences.SELECTED_PLACE_LENGTH
                                )
                            ) {
                                Preferences.save(mContext, Preferences.SELECTED_PLACE, "SEARCHING")
                                Preferences.save(
                                    mContext,
                                    Preferences.KEY_SOURCE_LAT,
                                    currentLatitude.toString() + ""
                                )
                                Preferences.save(
                                    mContext,
                                    Preferences.KEY_SOURCE_LONG,
                                    currentLongitude.toString() + ""
                                )
                            }
                        } else {
                            Preferences.save(mContext, Preferences.SELECTED_PLACE, "SEARCHING")
                            Preferences.save(
                                mContext,
                                Preferences.KEY_SOURCE_LAT,
                                currentLatitude.toString() + ""
                            )
                            Preferences.save(
                                mContext,
                                Preferences.KEY_SOURCE_LONG,
                                currentLongitude.toString() + ""
                            )
                        }


                        if (s.toString().length > 3) {
                            Log.e("SearchView", "Visibile2")
                            if (binding!!.includeHomeInitial.editTextSearchInitial.text.length != Preferences.getInt(
                                    mContext,
                                    Preferences.SELECTED_PLACE_LENGTH
                                )
                            ) {
                                binding!!.includeHomeInitial.llSearchView.visibility = View.VISIBLE
                                binding!!.includeHomeInitial.linearRecentView.visibility = View.GONE

                                if (s.toString().length % 2 == 0) {
                                    // callGoogleMapAutoCompleteApi(s.toString(), "source");
                                    filterSearchAutocompleteApi(s.toString(), "source")
                                }
                            }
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


        binding!!.includeHomeInitial.editTextSearchDestInitial.onFocusChangeListener = object : OnFocusChangeListener {
            override fun onFocusChange(view: View?, b: Boolean) {
                if (b) {
                    if (isScheduleON) {
                        binding!!.includeHomeInitial.textScheduleTimeDate.text = scheduleDateTime
                    } else {
                        binding!!.includeHomeInitial.textScheduleTimeDate.text =
                            getString(R.string.assigning_state_edit_text_hint)
                    }
                }

                if (!isBackButtonPress) {
                    this@HomeActivityNew.currentEditFocus = false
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

                    Log.e("setLocation", "D-2-" + binding!!.includeHomeInitial.editTextSearchInitial.text.toString())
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
                            Handler().postDelayed(object : Runnable {
                                override fun run() {
                                    if (Preferences.get(
                                            mContext,
                                            Preferences.SELECTED_PLACE
                                        ) == "SEARCHING"
                                    ) {
                                        binding!!.includeHomeInitial.editTextSearchInitial.setText(getString(R.string.current_location))
                                    }
                                }
                            }, 500)
                        }
                    }
                }
            }
        }

        //AmanFocus
        binding!!.includeHomeInitial.editTextSearchInitial.onFocusChangeListener = object : OnFocusChangeListener {
            override fun onFocusChange(view: View?, b: Boolean) {
                if (b) {
                    if (isScheduleON) {
                        binding!!.includeHomeInitial.textScheduleTimeDate.text = scheduleDateTime
                    } else {
                        binding!!.includeHomeInitial.textScheduleTimeDate.text = getString(R.string.set_pickup_location)
                    }
                }
                EventBus.getDefault().post(MessageEvent("PICKUPPPP"))
                this@HomeActivityNew.currentEditFocus = true
                binding!!.includeHomeInitial.textViewTitleWhere.text = mContext.getString(R.string.set_pickup_location)
                //relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                binding!!.includeHomeInitial.relDestinationWhereTo.background = getDrawable(R.drawable.bg_grey_corner)
                binding!!.includeHomeInitial.relSourceWhereTo.background = getDrawable(R.drawable.bg_menu_item_color_black)

                binding!!.includeHomeInitial.imgSetOnMapDestination.visibility = View.GONE
                binding!!.includeHomeInitial.imgSetOnMapSource.visibility = View.VISIBLE
                binding!!.includeHomeInitial.imageViewSearchGPSIcon.setImageResource(R.drawable.ic_search_black)
                binding!!.includeHomeInitial.imageViewSearchInital.setImageResource(R.drawable.ic_destination_front)

                // Hide bottom search list when focus change
                Handler().postDelayed({
                    binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")
                    //editTextSearchDestInitial.clearFocus();
                    binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                }, 500)

                //llSearchView.setVisibility(View.GONE);
                if (binding!!.includeHomeInitial.editTextSearchInitial.text.toString() == "") {
                    binding!!.includeHomeInitial.editTextSearchInitial.setText("")
                } else {
                    if (binding!!.includeHomeInitial.editTextSearchInitial.text
                            .toString() == getString(R.string.current_location)
                    ) {
                        binding!!.includeHomeInitial.editTextSearchInitial.setText("")
                    }
                }
            }
        }

        binding!!.includeHomeInitial.imgCloseSource.setOnClickListener { binding!!.includeHomeInitial.editTextSearchInitial.setText("") }

        binding!!.includeHomeInitial.imgCloseDestination.setOnClickListener { binding!!.includeHomeInitial.editTextSearchDestInitial.setText("") }

        binding!!.includeHomeInitial.llWhereTo.setOnClickListener(View.OnClickListener { v: View? ->
            manageState = ApiResponseFlags.OPEN_WHERE_TO
            // openWhereToBotoomSheet();
            behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)
        })

        binding!!.includeHomeInitial.imgCollepseSheet.setOnClickListener {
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
                Preferences.save(mContext, Preferences.SELECTED_PLACE, "SEARCHING")
                Preferences.save(
                    mContext,
                    Preferences.KEY_SOURCE_LAT,
                    currentLatitude.toString() + ""
                )
                Preferences.save(
                    mContext,
                    Preferences.KEY_SOURCE_LONG,
                    currentLongitude.toString() + ""
                )

                behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
            }
            fromDriver = false
        }

        bottomSheetHelper.setupBehaviorInitialCallbacks()

        binding!!.includeHomeInitial.imageViewBackSearch.setOnClickListener {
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
        //Ride Cancel
        isRideCancelByUser = intent.getStringExtra("RideCancel")
        if (isRideCancelByUser != null && !isRideCancelByUser.equals("", ignoreCase = true)) {
            openFindADriverScreen("isRideCancelByUser")
            binding!!.includeFindDriver.relativeFindDriver.visibility = View.VISIBLE
            binding!!.includeFindDriver.relativeFindDriver.postDelayed(object : Runnable {
                override fun run() {
                    binding!!.includeFindDriver.relativeFindDriver.visibility = View.GONE
                }
            }, 3000)
        }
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
                val rawX = ev.rawX.toInt()
                val rawY = ev.rawY.toInt()
            }

            bottomSheetHelper.handleDispatchTouchEvent(ev)
        }
        return super.dispatchTouchEvent(ev)
    }


    private fun callHandler() {
        Handler().postDelayed(object : Runnable {
            override fun run() {
                showLocation(false)
                callHandler()
            }
        }, 5000)
    }

    fun backFromSearchToInitial() {
        try {
            setUpTopAndBottomBehaviourPeekHght()
            Handler().postDelayed({
                binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                binding!!.includeHomeInitial.linearRecentView.visibility = View.GONE
            }, 100)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun setUpTopAndBottomBehaviourPeekHght() {
        bottomSheetHelper.setUpTopAndBottomBehaviourPeekHght()
    }

    private fun findUnAskedPermissions(wanted: ArrayList<String>): ArrayList<String> {
        val result = ArrayList<String>()

        for (perm in wanted) {
            if (!hasPermission(perm)) {
                result.add(perm)
            }
        }

        return result
    }

    private fun hasPermission(permission: String?): Boolean {
        if (canMakeSmores()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return (checkSelfPermission(permission!!) == PackageManager.PERMISSION_GRANTED)
            }
        }
        return true
    }

    private fun canMakeSmores(): Boolean {
        return (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1)
    }

    // Open Find a Driver Layout
    @RequiresPermission(allOf = [permission.ACCESS_FINE_LOCATION, permission.ACCESS_COARSE_LOCATION])
    fun openFindADriverScreen(isFrom: String) {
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

    fun openWhereToBotoomSheet() {
        bottomSheetHelper.openWhereToBotoomSheet()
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
        Preferences.get(mContext, Preferences.KEY_Reverse_SEQUANCE)
        filterReverseGeoCodeData(true, false)
        this.walletBalance
        setProfileData()
    }

    fun callFetchAddress(type: String) {
        apiHelper.callFetchAddress(type)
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
            val mHomeList = ArrayList<List?>()

            for (i in mSavedAddress.indices) {
                val mList = List()
                mList.addressDes = mSavedAddress[i]!!.instr
                mList.addressName = mSavedAddress[i]!!.addr
                mList.latitude = mSavedAddress[i]!!.lat
                mList.longitude = mSavedAddress[i]!!.lng
                mList.addressID = mSavedAddress[i]!!.id
                mList.favorite = true
                mHomeList.add(mList)
            }
            mSavedAddressModel.list = mHomeList
            homeTabListModel!!.add(0, mSavedAddressModel)
        }

        if (mRecentUsed.isNotEmpty()) {
            val recentSearchModel = Datum()
            recentSearchModel.typeId = -1
            recentSearchModel.typeName = getString(R.string.recent)

            val mHomeList = ArrayList<List?>()
            for (i in mRecentUsed.indices) {
                val mList = List()
                mList.addressDes = mRecentUsed[i]!!.instr
                mList.addressName = mRecentUsed[i]!!.addr
                mList.latitude = mRecentUsed[i]!!.lat
                mList.longitude = mRecentUsed[i]!!.lng
                mList.addressID = mRecentUsed[i]!!.id
                mHomeList.add(mList)
            }

            recentSearchModel.list = mHomeList
            if (mSavedAddress.size == 0) {
                homeTabListModel!!.add(0, recentSearchModel)
            } else {
                homeTabListModel!!.add(1, recentSearchModel)
            }
        }
        callHomeTabList()
    }

    fun callHomeTabList() {
        apiHelper.callHomeTabList()
    }

    fun callGetSetting() {
        apiHelper.callGetSetting()
    }

    fun logoutUser() {
        try {
            Preferences.clearPreference(mContext)

            runOnUiThread(object : Runnable {
                override fun run() {
                    val intent = Intent(mContext, SessionExpiredActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    mContext.startActivity(intent)
                    finish()
                    overridePendingTransition(
                        R.anim.left_in,
                        R.anim.left_out
                    )
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setSourceTextFromAdapter(source: String?, sourceType: String) {
        if (sourceType == "source") {
            //Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,source);
            Log.e("setLocation", "3")
            binding!!.includeHomeInitial.editTextSearchInitial.setText(source)

            Log.e("", "3")
            binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
        } else {
            binding!!.includeHomeInitial.editTextSearchDestInitial.setText(source)
            Utils.hideKeyboard(this@HomeActivityNew)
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
            Log.e("setLocation", "4")
            binding!!.includeHomeInitial.editTextSearchInitial.setText(fullAddress)
            binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
        } else if (resultCode != 0 && requestCode == 1001) {
            binding!!.includeFindDriver.tvNoRegionTitle.text = data!!.getStringExtra("msg")
            binding!!.includeFindDriver.llNoRegionFound.visibility = View.VISIBLE
            binding!!.includeFindDriver.llNoRegionFound.postDelayed(object : Runnable {
                override fun run() {
                    binding!!.includeFindDriver.llNoRegionFound.visibility = View.GONE
                }
            }, 3000)
        } else if (resultCode != 0 && requestCode == 1011) {
            paymentPrereference = data!!.getStringExtra("paymentPreference")
            Preferences.save(mContext, Preferences.KEY_PAYMENT_PREFERENCE, paymentPrereference)
            if (paymentPrereference == "1") {
                binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text = getString(R.string.cash_payment)
            } else {
                binding!!.includeFindDriver.textViewPaymentModeValueConfirm.text = getString(R.string.wallet_payment)
            }
        }
    }

    override fun onBackPressed() {
        if (isOfferFareShow) {
            //dialogOffer.dismiss();
            if (bottomSheetDialog != null) {
                bottomSheetDialog!!.dismiss()
            }
            isOfferFareShow = false
        }
        if (binding!!.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE) {
            isFromDriver = false
            MarkerHelper().clearCustomerMarkers(markersCustomers)

            rideTime = ""
            rideDistance = ""
            // For avoiding double car image for single location
            if (mDriverList != null && mDriverList!!.size > 0) {
                mDriverList!!.clear()
            }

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
            behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString() + "")
            Preferences.save(
                mContext,
                Preferences.KEY_SOURCE_LONG,
                currentLongitude.toString() + ""
            )
            filterReverseGeoCodeData(false, false)
        } else {
            isBackButtonPress = true
            Handler().postDelayed(object : Runnable {
                override fun run() {
                    isBackPress = false
                    isBackButtonPress = false
                }
            }, 300)
            Utils.hideKeyboard(this@HomeActivityNew)
            binding!!.includeHomeInitial.editTextSearchDestInitial.clearFocus()

            if (binding!!.includePlacePicker.llPlacePickerMain.visibility == View.VISIBLE) {
                binding!!.includeMapIcon.imgCurrentLocation.visibility = View.GONE
                binding!!.includeMapIcon.googleLogo.visibility = View.GONE

                val padding = (screenHeight / 100.0f).toInt() * 40
                mMap!!.setPadding(0, 0, 0, padding)
            } else {
                binding!!.includeMapIcon.imgCurrentLocation.visibility = View.VISIBLE
                binding!!.includeMapIcon.googleLogo.visibility = View.VISIBLE
            }

            Log.e("editTextSearchDestInitial3 KeyboardFocus", "clear")
            if (behaviorInitial!!.getState() == BottomSheetBehavior.STATE_EXPANDED || topBehaviour!!.state == TopSheetBehavior.STATE_EXPANDED) {
                backFromSearchToInitial()
            } else {
                super.onBackPressed()
            }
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
        Log.e("--", "lll" + location.latitude)
        if (location != null) {
            Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
            Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
            filterReverseGeoCodeData(false, false)

            if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            }
            LatLng(currentLatitude, currentLongitude)

            MarkerHelper().clearCurrentLocationMarker(markersCurrentLocation)
        }
    }

    override fun onProviderDisabled() {
    }

    override fun onProviderEnabled() {
    }

    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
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
    fun onEvent(data: CustomerRequestSocket) {
        notificationHelper.handleSocketEvent(data)
    }

    fun updateTabAddress() {
        if (Preferences.get(mContext, Preferences.KEY_HOME_TAB_LIST) != "") {
            val gson = GsonBuilder().create()
            homeTabListModel = gson.fromJson<MutableList<Datum?>?>(
                Preferences.get(
                    mContext,
                    Preferences.KEY_HOME_TAB_LIST
                ), object : TypeToken<MutableList<Datum?>?>() {
                }.type
            )
            binding!!.includeHomeInitial.shimmerViewHome!!.visibility = View.GONE

            if (viewPagerAdapter == null) {
                viewPagerAdapter = ViewPager2Adapter(
                    mContext, supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    homeTabListModel!!.size, homeTabListModel, "1", lifecycle
                )

                for (i in 0..<viewPagerAdapter!!.itemCount) {
                    binding!!.includeHomeInitial.tabs.addTab(
                        binding!!.includeHomeInitial.tabs.newTab().setText(homeTabListModel!![i]!!.typeName)
                    )
                }
                binding!!.includeHomeInitial.tabs.setTabGravity(TabLayout.GRAVITY_FILL)
                binding!!.includeHomeInitial.viewPager.setAdapter(viewPagerAdapter)
                if (homeTabListModel!!.size > 0) {
                    binding!!.includeHomeInitial.viewPager.setOffscreenPageLimit(homeTabListModel!!.size)
                }
            } else {
                binding!!.includeHomeInitial.viewPager.isSaveFromParentEnabled = false
                viewPagerAdapter = null
                binding!!.includeHomeInitial.tabs.removeAllTabs()

                viewPagerAdapter = ViewPager2Adapter(
                    mContext, supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    homeTabListModel!!.size, homeTabListModel, "1", lifecycle
                )


                for (i in 0..<viewPagerAdapter!!.itemCount) {
                    binding!!.includeHomeInitial.tabs.addTab(
                        binding!!.includeHomeInitial.tabs.newTab().setText(homeTabListModel!![i]!!.typeName)
                    )
                }
                binding!!.includeHomeInitial.viewPager.setAdapter(viewPagerAdapter)
                binding!!.includeHomeInitial.viewPager.setOffscreenPageLimit(homeTabListModel!!.size)
            }


            if (viewPagerAdapterInside == null) {
                viewPagerAdapterInside = ViewPager2Adapter(
                    mContext, supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    homeTabListModel!!.size, homeTabListModel, "2", lifecycle
                )

                for (i in 0..<viewPagerAdapterInside!!.itemCount) {
                    binding!!.includeHomeInitial.tabsInside.addTab(
                        binding!!.includeHomeInitial.tabsInside.newTab().setText(homeTabListModel!![i]!!.typeName)
                    )
                }
                binding!!.includeHomeInitial.tabsInside.setTabGravity(TabLayout.GRAVITY_FILL)
                binding!!.includeHomeInitial.viewPagerInside.setAdapter(viewPagerAdapterInside)
                binding!!.includeHomeInitial.viewPagerInside.setOffscreenPageLimit(homeTabListModel!!.size)
            } else {
                binding!!.includeHomeInitial.viewPagerInside.isSaveFromParentEnabled = false
                viewPagerAdapterInside = null
                binding!!.includeHomeInitial.tabsInside.removeAllTabs()

                viewPagerAdapterInside = ViewPager2Adapter(
                    mContext, supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    homeTabListModel!!.size, homeTabListModel, "2", lifecycle
                )


                for (i in 0..<viewPagerAdapterInside!!.itemCount) {
                    binding!!.includeHomeInitial.tabsInside.addTab(
                        binding!!.includeHomeInitial.tabsInside.newTab().setText(homeTabListModel!![i]!!.typeName)
                    )
                }
                binding!!.includeHomeInitial.viewPagerInside.setAdapter(viewPagerAdapterInside)
                binding!!.includeHomeInitial.viewPagerInside.setOffscreenPageLimit(homeTabListModel!!.size)
            }
        }
    }

    fun showCurvedPolyline(p1: LatLng, p2: LatLng, k: Double) {
        mapHelper.showCurvedPolyline(p1, p2, k)
    }


    fun callApiWhereToNearMe() {
        apiHelper.callApiWhereToNearMe()
    }

    fun callApiGetRegionFare() {
        apiHelper.callApiGetRegionFare()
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
        regions: ArrayList<Region>?,
        pos: Int
    ) {
        mapHelper.changeTimeInMarkerRegion(type, regions, pos)
    }

    val markersCurrentLocation = ArrayList<Marker>()


    fun getTextBitmap(context: Context, text: String?, fontSize: Int): Bitmap {
        return mapHelper.getTextBitmap(context, text, fontSize)
    }

    fun changeConfirmButtonName(name: String?) {
        if (!isScheduleON) {
            binding!!.includeFindDriver.buttonConfirmRequest.text = getResources().getString(R.string.select) + " " + name
            binding!!.includeFindDriver.llPaymentDialog.visibility = View.VISIBLE
            binding!!.includeFindDriver.llPromoCode.visibility = View.VISIBLE
            Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip2")
            checkPromoAppliedStrip()
            setupCurrentLocationButton()
            MarkerHelper().updateDriverMarker(
                mMap,
                vehiclesRegionAdapter, mDriverList, mContext, pastLatLngRide,
                newLatLngRide,
                binding!!.tvLogs
            )
        } else {
            binding!!.includeFindDriver.buttonConfirmSchedule.text = getResources().getString(R.string.Now) + " " + name
            binding!!.includeFindDriver.llPaymentDialog.visibility = View.VISIBLE
            binding!!.includeFindDriver.llPromoCode.visibility = View.GONE
            binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
            MarkerHelper().updateDriverMarker(
                mMap,
                vehiclesRegionAdapter, mDriverList, mContext, pastLatLngRide,
                newLatLngRide,
                binding!!.tvLogs
            )
        }
    }

    private fun checkPromoAppliedStrip() {
        refrralHelper.checkPromoAppliedStrip()
    }

    /** ////// ************** Place Picker ******************////////////// */
    fun callGetCityApiOnSetOnMap(selectedLat: Double, selectLong: Double) {
        selectedLatSetOnMap = selectedLat
        selectedLongSetOnMap = selectLong
        filterReverseGeoCodeData(false, true)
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
        val seqData = Preferences.get(this, Preferences.KEY_SEARCH_SEQUANCE)
        if (seqData.isEmpty()) return

        try {
            val type: java.lang.reflect.Type =
                object : TypeToken<ArrayList<ReverseApiPriority?>>() {}.type
            val priorities = Gson().fromJson<ArrayList<ReverseApiPriority?>>(seqData, type)
            if (priorities.isNullOrEmpty()) return

            val mapName = priorities[0]?.mapName
            val baseUrl = priorities[0]?.info?.url

            when {
                mapName.equals("ONPREMISES", true) ->
                    callSearchOpenPremises(0, priorities, baseUrl + searchKey, sourceType)

                mapName.equals("GOOGLE", true) -> {
                    val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                    val lng = Preferences.get(this, Preferences.KEY_LONGITUDE)
                    val lang = Preferences.get(this, Preferences.KEY_LANGUAGE)
                    val key = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                    callGoogleMapAutoComplete(
                        0, priorities,
                        "${baseUrl}input=$searchKey&location=$lat,$lng&radius=100&language=$lang&key=$key",
                        sourceType
                    )
                }

                mapName.equals("SELFSERVER", true) ->
                    callSearchSelfServer(0, priorities, baseUrl + searchKey, sourceType)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callSearchOpenPremises(
        position: Int, modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?, sourceType: String?
    ) {
        apiHelper.callSearchOpenPremises(position, modify, urlToCall, sourceType)
    }

    private fun callSearchSelfServer(
        position: Int, modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?, sourceType: String?
    ) {
        apiHelper.callSearchSelfServer(position, modify, urlToCall, sourceType)
    }


    private fun callGoogleMapAutoComplete(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?
    ) {
        apiHelper.callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType)
    }


    fun showFireAnimation() {
        firework_new!!.visibility = View.VISIBLE
        Handler().postDelayed({ firework_new!!.visibility = View.GONE }, 1500)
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
        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.flag) {
            val gson = Gson()
            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
            if (mDataResponse.lastEngagementInfo != null &&
                (mDataResponse.flag == 132 || mDataResponse.flag == 105)
            ) {
                val lastEngagementInfo = mDataResponse.lastEngagementInfo[0]
                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status || EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status) {
                    cancelFindDriverETATime()
                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                    val i = Intent(mContext, ArrvingDriverActivity::class.java)
                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(i)
                } else {
                    cancelFindDriverETATime()
                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                    Handler().postDelayed(Runnable {
                        val intent = Intent(mContext, HomeActivityNew::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                    }, 1000)
                }
            } else if (mDataResponse != null &&
                mDataResponse.flag == 134
            ) {
                cancelFindDriverETATime()
                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRide = mDataResponse.lastRide
                val mLastRideData = gson.toJson(lastRide)
                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

                ArrvingDriverActivity.cancelETATime()
                val intent = Intent(mContext, RatingScreenActivityNew::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } else {
                cancelFindDriverETATime()
                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                Handler().postDelayed(Runnable {
                    val intent = Intent(mContext, HomeActivityNew::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }, 1000)
            }
        } else if (mDataResponse != null && mDataResponse.flag == 134) {
            cancelFindDriverETATime()
            val gson = Gson()
            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
            val lastRide = mDataResponse.lastRide
            val mLastRideData = gson.toJson(lastRide)
            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
            ArrvingDriverActivity.cancelETATime()
            val intent = Intent(mContext, RatingScreenActivityNew::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } else if (mDataResponse.flag == 101 || mDataResponse.flag == 401) {
            cancelFindDriverETATime()
            Toast.makeText(mContext, mDataResponse.error, Toast.LENGTH_SHORT).show()
            val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
            intent.putExtra("no_anim", "yes")
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            mContext.startActivity(intent)
        }
    }

    val walletBalance: Unit
        get() {
            apiHelper.fetchWalletBalance()
        }

    override fun onMapReady(p0: GoogleMap) {
        mapHelper.onMapReady(p0)
    }

    fun setupVehicleComposeLists() {
        composeVehicleList?.setContent {
            InRideTheme {
                val version = vehicleListVersion // observe recomposition trigger
                val displayRegions =
                    if (behaviorConfirm?.state == BottomSheetBehavior.STATE_EXPANDED) {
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
                    callbacks = createVehicleListCallbacks(isSecondList = false),
                    modifier = Modifier
                )
            }
        }
        composeVehicleListSecond?.setContent {
            InRideTheme {
                val version = vehicleListVersion

                @Suppress("UNCHECKED_CAST")
                val secondDisplayRegions = (Secondregions as? ArrayList<Region>) ?: emptyList()
                VehicleRegionList(
                    regions = secondDisplayRegions,
                    currency = mCurrency ?: "",
                    isScheduleOn = isScheduleON,
                    maxItems = 3,
                    isSecondList = true,
                    callbacks = createVehicleListCallbacks(isSecondList = true),
                    modifier = Modifier
                )
            }
        }
    }

    fun createVehicleListCallbacks(isSecondList: Boolean): VehicleRegionListCallbacks {
        return VehicleRegionListCallbacks(
            onRegionSelected = { index -> handleRegionSelected(index, isSecondList) },
            onInfoClick = { region, isHourly ->
                val dialog = MyBottomSheetDialog.newInstance(region, isHourly)
                dialog.show(supportFragmentManager, "RegionInfoDialog")
            },
            onFareAdjustClick = { region ->
                gotoOfferFareActivity(region)
            },
            onHourlyIncrement = { index -> handleHourlyIncrement(index, isSecondList) },
            onHourlyDecrement = { index -> handleHourlyDecrement(index, isSecondList) },
            onExpandBottomSheet = {
                behaviorConfirm?.state = BottomSheetBehavior.STATE_EXPANDED
            }
        )
    }

    fun handleRegionSelected(index: Int, isSecondList: Boolean) {
        val targetList = if (isSecondList) {
            @Suppress("UNCHECKED_CAST")
            (Secondregions as? ArrayList<Region>) ?: return
        } else {
            if (behaviorConfirm?.state == BottomSheetBehavior.STATE_EXPANDED) {
                @Suppress("UNCHECKED_CAST")
                (Oldregions as? ArrayList<Region>) ?: return
            } else {
                @Suppress("UNCHECKED_CAST")
                (regions as? ArrayList<Region>) ?: return
            }
        }

        // Deselect all in all lists
        regions.filterNotNull().forEach { it.isSelected = false }
        Oldregions.filterNotNull().forEach { it.isSelected = false }
        Secondregions.filterNotNull().forEach { it.isSelected = false }

        if (index in targetList.indices) {
            targetList[index].isSelected = true

            // Update UI elements
            changeConfirmButtonName(targetList[index].regionName)
            MarkerHelper().changeTimeInMarkerRegion(
                "1",
                @Suppress("UNCHECKED_CAST")
                (regions as? MutableList<Region?>),
                index,
                sourceLatitude,
                sourceLongitude,
                destinationLatitude,
                destinationLongitude,
                isScheduleON,
                mMap,
                this@HomeActivityNew,
                markersCustomers,
                layoutInflater
            )
        }
        refreshVehicleLists()
    }

    private fun handleHourlyIncrement(index: Int, isSecondList: Boolean) {
        val targetList = if (isSecondList) Secondregions else regions
        val region = targetList.getOrNull(index) ?: return
        if (region.hourlyPos < VehicleRegionHelper.getHourlyRateSize(this, region) - 1) {
            region.hourlyPos = region.hourlyPos + 1
            VehicleRegionHelper.computeHourlyDisplayData(this, region, mCurrency ?: "")
            refreshVehicleLists()
        }
    }

    private fun handleHourlyDecrement(index: Int, isSecondList: Boolean) {
        val targetList = if (isSecondList) Secondregions else regions
        val region = targetList.getOrNull(index) ?: return
        if (region.hourlyPos > 0) {
            region.hourlyPos = region.hourlyPos - 1
            VehicleRegionHelper.computeHourlyDisplayData(this, region, mCurrency ?: "")
            refreshVehicleLists()
        }
    }

    fun refreshVehicleLists() {
        vehicleListVersion++
    }

    companion object {
        private val ALL_PERMISSIONS_RESULT = 101
        var behaviorInitial: BottomSheetBehavior<*>? = null
        var whereToKeyboardMode: WhereToKeyboardMode? = null

    }
}