package com.inride.client.presentation.home

import android.Manifest.permission
import android.animation.Animator
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.animation.ValueAnimator.AnimatorUpdateListener
import android.annotation.SuppressLint
import android.app.Dialog
import android.app.Notification
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.os.SystemClock
import android.provider.Settings
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.util.DisplayMetrics
import android.util.Log
import android.util.TypedValue
import android.view.DragEvent
import android.view.Menu
import android.view.MotionEvent
import android.view.View
import android.view.View.OnDragListener
import android.view.View.OnFocusChangeListener
import android.view.Window
import android.view.WindowManager
import android.view.animation.BounceInterpolator
import android.view.animation.Interpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.drawerlayout.widget.DrawerLayout.DrawerListener
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.airbnb.lottie.LottieAnimationView
import com.facebook.shimmer.Shimmer.AlphaHighlightBuilder
import com.facebook.shimmer.ShimmerFrameLayout
import com.github.florent37.singledateandtimepicker.SingleDateAndTimePicker
import com.google.android.gms.common.api.Status
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.OnCameraIdleListener
import com.google.android.gms.maps.GoogleMap.OnCameraMoveListener
import com.google.android.gms.maps.GoogleMap.OnMapLoadedCallback
import com.google.android.gms.maps.GoogleMap.OnMarkerClickListener
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PatternItem
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.AutocompleteSupportFragment
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.google.maps.android.SphericalUtil
import com.inride.client.HomeUtil
import com.inride.client.LocaleHelper
import com.inride.client.Models.EngagementStatus
import com.inride.client.Models.RideResponse.RideStatusResponse
import com.inride.client.Models.driveNearby.AnimationCarUtils.carAnimator
import com.inride.client.Models.driveNearby.MapUtils.getCarBitmap
import com.inride.client.Models.fetchaddress.FetchAddress
import com.inride.client.Models.fetchaddress.Recent
import com.inride.client.Models.fetchaddress.SavedAddress
import com.inride.client.Models.hometab.Datum
import com.inride.client.Models.hometab.HomeTabListModel
import com.inride.client.Models.hometab.List
import com.inride.client.Models.hometab.MessageEvent
import com.inride.client.Models.isInRide.IsInRideModel
import com.inride.client.Models.regionfare.Driver
import com.inride.client.Models.regionfare.Region
import com.inride.client.Models.regionfare.RegionFareModel
import com.inride.client.Models.searchSelf.SelfServerSearchModel
import com.inride.client.Models.settingModel.CityHourlyRate
import com.inride.client.Models.settingModel.Data
import com.inride.client.Models.settingModel.RegionImage
import com.inride.client.Models.settingModel.SettingResponse
import com.inride.client.Models.settingModel.SideMenu
import com.inride.client.Models.verifyOTP.MapPriority
import com.inride.client.Models.verifyOTP.PromoSetting
import com.inride.client.Models.verifyOTP.ReverseApiPriority
import com.inride.client.NewSchedule.ScheduleNewModel
import com.inride.client.R
import com.inride.client.Utils.ASSL
import com.inride.client.Utils.AppKillService
import com.inride.client.Utils.DateOperations
import com.inride.client.Utils.EncryptionUtils
import com.inride.client.Utils.MyApplication
import com.inride.client.adapters.GoogleMapAutocompleteAdapter
import com.inride.client.adapters.MenuListAdapter
import com.inride.client.adapters.SelfSearchAutocompleteAdapter
import com.inride.client.adapters.VehiclesRegionAdapter
import com.inride.client.adapters.VehiclesSecondRegionAdapter
import com.inride.client.adapters.ViewPager2Adapter
import com.inride.client.common.MapStateListener
import com.inride.client.common.Preferences
import com.inride.client.common.TopSheetBehavior
import com.inride.client.common.TopSheetBehavior.TopSheetCallback
import com.inride.client.common.TouchableMapFragment
import com.inride.client.common.Utils
import com.inride.client.common.WhereToKeyboardMode
import com.inride.client.common.ZoomIcon
import com.inride.client.databinding.ActivityHomeBinding
import com.inride.client.fcm.GCMIntentService
import com.inride.client.fcm.NotificationConstant
import com.inride.client.location.IBaseLocationListener
import com.inride.client.presentation.account.AccountActivityNew
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.promotion.PromotionActivityNew
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew
import com.inride.client.presentation.wallet.AddDifferenceWalletActivityNew
import com.inride.client.presentation.wallet.WalletBalanceActivityNew
import com.inride.client.receiver.MyReceiver
import com.inride.client.responseModel.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.responseModel.autocompleteResponse.Prediction
import com.inride.client.responseModel.driverLook.DriverLookUpModel
import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import com.inride.client.socketcode.CustomerRequestSocket
import com.makeramen.roundedimageview.RoundedImageView
import com.squareup.picasso.Picasso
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
import java.util.Arrays
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.Timer
import java.util.TimerTask
import kotlin.Any
import kotlin.Array
import kotlin.Boolean
import kotlin.CharSequence
import kotlin.Double
import kotlin.Exception
import kotlin.FloatArray
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.arrayOf
import kotlin.jvm.internal.Intrinsics
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.plus
import kotlin.toString
import androidx.activity.viewModels
import com.inride.client.activity.BaseActivity
import com.inride.client.presentation.home.viewmodel.HomeViewModel
import com.inride.client.presentation.home.viewmodel.RideViewModel
import com.inride.client.presentation.home.viewmodel.MapLocationViewModel
import com.inride.client.presentation.home.viewmodel.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.activity.StartBidActivity
import com.inride.client.activity.OfferYourFareActivity
import com.inride.client.activity.SessionExpiredActivity
import com.inride.client.activity.ArrvingDriverActivity
import com.inride.client.activity.RatingScreenActivity

@AndroidEntryPoint
class HomeActivity : BaseActivity(), OnMapReadyCallback, DrawerListener, IBaseLocationListener,
    OnMarkerClickListener {

    // ── ViewModels (Hilt-injected) ──
    private val homeViewModel: HomeViewModel by viewModels()
    private val rideViewModel: RideViewModel by viewModels()
    private val mapLocationViewModel: MapLocationViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()

    private var binding: ActivityHomeBinding? = null
    var shimmer_view_home: ShimmerFrameLayout? = null
    protected var locationManager: LocationManager? = null
    private var permissionsToRequest: ArrayList<String>? = null
    private val permissions: ArrayList<String> = ArrayList<String>()
    var mContext: Context = this
    private var mMap: GoogleMap? = null
    var previousZoomLevel: Int = 16
    var mapTouchFragment: TouchableMapFragment? = null
    var isFromMarkerClick: Boolean = false

    var currentLatitude: Double = 0.0
    var currentLongitude: Double = 0.0
    var isOfferFareShow: Boolean = false
    var slidingLayoutInital: ConstraintLayout? = null
    var topBarAnimation: ConstraintLayout? = null
    var topBehaviour: TopSheetBehavior<*>? = null
    var rr_whereTOBackground: RelativeLayout? = null
    var whereToLayout: CoordinatorLayout? = null
    var cancelTxtView: TextView? = null
    var llSearchView: LinearLayout? = null
    var ll_schedule: LinearLayout? = null
    var ll_finddriver_scheduleride: LinearLayout? = null
    var singleClickScheduleRIde: Boolean = true
    var imgSetOnMapDestination: LinearLayout? = null
    var imgSetOnMapSource: LinearLayout? = null
    var imageViewSearchGPSIcon: ImageView? = null
    var imageViewSearchInital: ImageView? = null
    var tabLayout: TabLayout? = null
    var tabsInside: TabLayout? = null
    var pastLatLngRide: LatLng? = null
    var newLatLngRide: LatLng? = null
    var builder: LatLngBounds.Builder? = null
    var vvLineinitial12: View? = null
    var tvLogs: TextView? = null
    var scView: ScrollView? = null
    var relDestinationWhereTo: RelativeLayout? = null
    var relSourceWhereTo: RelativeLayout? = null
    var llWhereTo: RelativeLayout? = null
    var textScheduleTimeDate: TextView? = null
    var txt_main_heading: TextView? = null
    var editTextSearchDestInitial: EditText? = null
    var editTextSearchInitial: EditText? = null
    var ll_instagram: LinearLayout? = null
    var ll_twitter: LinearLayout? = null
    var ll_facebook: LinearLayout? = null
    var screenHeight: Int = 0
    var bottomSheetOffset: Double = 0.0
    var imageViewBackSearch: RelativeLayout? = null
    private var isBottomSheetSlide = true
    private var isBackButtonPress = false
    var currentEditFocus: Boolean = true
        private set
    var linearRecentView: LinearLayout? = null
    var llTabs: LinearLayout? = null
    private var isScheduleON = false
    private var isFromDriver = false
    private var isBackPress = false
    var txt_TextUserName: TextView? = null
    var imgCloseDestination: ImageView? = null
    var imgCloseSource: ImageView? = null
    var recyclerAutoCompleteSearch: RecyclerView? = null
    var recyclerMenuList: RecyclerView? = null
    var textViewTitleWhere: TextView? = null
    var mUserMenu: MutableList<SideMenu?>? = ArrayList<SideMenu?>()
    var regionImages: MutableList<RegionImage?>? = ArrayList<RegionImage?>()
    var newMenu: MutableList<SideMenu?> = ArrayList<SideMenu?>()
    var imgCurrentLocation: ImageView? = null
    var google_logo: ImageView? = null

    var bottomCurrentLocation: Int = 0
    var bottomGoogleLogo: Int = 0

    var navigationMenu: Menu? = null
    var viewPager: ViewPager2? = null
    var viewPagerInside: ViewPager2? = null
    var RIUserImage: RoundedImageView? = null
    var rr_becomeDriverView: RelativeLayout? = null
    var scheduleDateTime: String = ""
    var scheduleDateTimeFormate: String = ""
    var ll_hourly_ride: LinearLayout? = null
    var ll_hourly_back: LinearLayout? = null
    var tvRideDetail: TextView? = null

    var buttonScheduleTime: TextView? = null
    var txt_newScheduleView: TextView? = null
    var txt_scheduleTimeView: TextView? = null
    var txtfindDriverScheduleTime: TextView? = null
    var inner: LinearLayout? = null
    var ll_now_findD_schedule: LinearLayout? = null
    var drawerLayout: DrawerLayout? = null
    var menuImgView: ImageView? = null
    var menuImgViewForNoInternet: ImageView? = null
    var gofromfindDriver: Int = 0
    var isSingleclick: Boolean = false

    //  ViewPagerAdapter viewPagerAdapter;
    var viewPagerAdapter: ViewPager2Adapter? = null
    var viewPagerAdapterInside: ViewPager2Adapter? = null
    var homeTabListModel: MutableList<Datum?>? = ArrayList<Datum?>()
    private var fusedLocationClient: FusedLocationProviderClient? = null

    var mapFragment: SupportMapFragment? = null
    private var mReciever: BroadcastReceiver? = null

    fun broadcastIntent() {
        registerReceiver(mReciever, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    // Find a Driver
    var isToLong: Boolean = false
    var sourceLatitude: Double = 0.0
    var destinationLatitude: Double = 0.0
    var sourceLongitude: Double = 0.0
    var destinationLongitude: Double = 0.0
    var rideTime: String = ""
    var rideDistance: String = ""
    var fromDriver: Boolean = false
    var isPromoVisible: Boolean = false

    var relativeFindDriver: RelativeLayout? = null
    var pathToDropLocationPolylineOptions: PolylineOptions? = null
    var pathToDropLocationPolyline: Polyline? = null
    var selected_date: String? = null
    var mCurrency: String? = null
    var selectedDateTxtv: TextView? = null
    var recyclerViewVehicle: RecyclerView? = null
    var recyclerViewVehicleSecond: RecyclerView? = null
    var buttonConfirmRequest: TextView? = null
    var buttonConfirmSchedule: TextView? = null
    var tvBeePayment: TextView? = null
    var textViewOffersConfirm: TextView? = null
    var btnConfirmRequestDisabled: TextView? = null
    var llNoRegionFound: RelativeLayout? = null
    var relBottomConfirm: RelativeLayout? = null
    var tvNoRegionTitle: TextView? = null
    var vehiclesRegionAdapter: VehiclesRegionAdapter? = null
    var vehiclesSecondRegionAdapter: VehiclesSecondRegionAdapter? = null
    private val Oldregions: ArrayList<Region?> = ArrayList<Region?>()
    private val regions: ArrayList<Region?> = ArrayList<Region?>()
    private val Secondregions: ArrayList<Region?> = ArrayList<Region?>()


    private var regionHourlyRate: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()


    var slidingLayoutConfirm: ConstraintLayout? = null
    var slidingLayoutBottomConfirm: ConstraintLayout? = null
    var behaviorConfirm: BottomSheetBehavior<*>? = null
    var isupDonw: Boolean = false
    var behaviorConfirmButton: BottomSheetBehavior<*>? = null
    var textViewDestSearchNew: TextView? = null
    var imgDestinationBack: RelativeLayout? = null
    var imgDestinationRight: RelativeLayout? = null
    var llPaymentDialog: LinearLayout? = null
    var llPromoCode: LinearLayout? = null
    var vvCouponCodeConfirm: View? = null
    var tvCouponCode: TextView? = null
    var mDriverList: ArrayList<Driver?>? = ArrayList<Driver?>()
    var dialogOffer: Dialog? = null
    var bottomSheetDialog: BottomSheetDialog? = null

    //Cashback view
    var llCashBack: RelativeLayout? = null
    var swipe_layout: RelativeLayout? = null
    var txt_description: TextView? = null
    var txt_cashbackTitle: TextView? = null
    var txt_ride_left: TextView? = null
    var relPromoCodeView: RelativeLayout? = null

    var swipe_layout_driver: RelativeLayout? = null
    var llCashBackDriver: RelativeLayout? = null
    var rr_backimg_driver: RelativeLayout? = null
    var txt_cashbackTitle_driver: TextView? = null
    var txt_description_driver: TextView? = null
    var txt_ride_left_driver: TextView? = null
    var img_back_driver: ImageView? = null


    var SchedulebottomSheetDialog: BottomSheetDialog? = null
    var ConfirmSchedulebottomSheetDialog: BottomSheetDialog? = null
    var dialogSchedule: Dialog? = null
    var imgDimmer: ImageView? = null
    var shimmerLayout: ShimmerFrameLayout? = null
    var shimmer_view_container_car_list: ShimmerFrameLayout? = null
    var shimmer_view_container_two: ShimmerFrameLayout? = null
    var rr_paymentView: RelativeLayout? = null
    var sessionId: Int = 0
    var llWhereSourceForBottom: LinearLayout? = null
    var llWhereDestinationForBottom: LinearLayout? = null
    var imgCollepseSheet: ImageView? = null
    var llConfirmScreen: LinearLayout? = null

    // Place Picker Layout
    var llPlacePickerMain: ConstraintLayout? = null
    var placeAutocomplete: AutocompleteSupportFragment? = null
    var shimmer_view_dialogFindDriverConfirm: ConstraintLayout? = null
    var shimmer_view_dialog: ConstraintLayout? = null
    var no_regionDriver_info_layout: FrameLayout? = null
    var info_layout: FrameLayout? = null
    var tvNodriver_Title: TextView? = null
    var btnChangeRegion: TextView? = null
    var tvPlaceNameOnSetOnMap: TextView? = null
    var tvPlaceAddressOnSetOnMapText: TextView? = null
    var btnConfirmDestinationOnSetOnMap: TextView? = null
    var btnConfirmNoRegionOnSetOnMap: TextView? = null
    var llDataFounOnSetOnMap: RelativeLayout? = null
    var llNoLocationOnSetOnMap: RelativeLayout? = null
    var rr_blur_toolbar: RelativeLayout? = null
    var llRideCancelledStatus: RelativeLayout? = null
    var btnMyLocationOnSetOnMap: ImageView? = null
    var btnBackOnSetOnMap: RelativeLayout? = null
    var tvNoPlaceFoundTitle: TextView? = null
    var tvNoPlaceFoundSubTitle: TextView? = null
    var markerSadowImageView: ImageView? = null
    var markerImage: ImageView? = null
    var selectedLatSetOnMap: Double = 0.0
    var selectedLongSetOnMap: Double = 0.0
    var selectedPlaceSetOnMap: String = ""
    var RR_Loader: RelativeLayout? = null
    var manageState: ApiResponseFlags = ApiResponseFlags.HOME_INITIAL
    var appliedPromo: Int = 0
    var tvEnterCode: TextView? = null

    var btnApplyPromoCodeTop: TextView? = null
    var tvCouponCodeDesc: TextView? = null
    var tvCouponCodeTitle: TextView? = null
    var imgPromoIcon: ImageView? = null

    var paymentPrereference: String? = ""
    var textViewPaymentModeValueConfirm: TextView? = null

    var isRideCancelByUser: String? = ""

    var isErrorShow: Boolean = true

    val statusBarHeight: Int
        get() {
            var result = 0
            val resourceId =
                getResources().getIdentifier("status_bar_height", "dimen", "android")
            if (resourceId > 0) {
                result = getResources().getDimensionPixelSize(resourceId)
            }
            return result
        }

    var firework_new: LottieAnimationView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Start the service
        startService(Intent(this, AppKillService::class.java))
        if (Preferences.get(mContext, Preferences.LAST_SESSION_DATA) != "") {
            val i = Intent(mContext, StartBidActivity::class.java)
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf<String>(permission.POST_NOTIFICATIONS), 100)
            }
        }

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

                        clearCurrentLocationMarker()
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

        tabLayout = binding!!.includeHomeInitial.tabs
        tabsInside = binding!!.includeHomeInitial.tabsInside
        viewPager = binding!!.includeHomeInitial.viewPager
        viewPagerInside = binding!!.includeHomeInitial.viewPagerInside
        linearRecentView = binding!!.includeHomeInitial.linearRecentView
        llTabs = binding!!.includeHomeInitial.llTabs

        tabLayout!!.setOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewPager!!.currentItem = tab.position
                tabLayout!!.getTabAt(tab.position)!!.select()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })
        viewPager!!.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                viewPager!!.currentItem = position
                tabLayout!!.getTabAt(position)!!.select()
                Log.e("Selected_Page", position.toString())
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })


        viewPager!!.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                viewPagerInside!!.currentItem = position
                tabsInside!!.getTabAt(position)!!.select()
                Log.e("Selected_Page", position.toString())
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })


        tabsInside!!.setOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewPagerInside!!.currentItem = tab.position
                tabsInside!!.getTabAt(tab.position)!!.select()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })

        if (intent.getBooleanExtra("isFromSignup", false)) {
            if (this.intent.extras != null && this.intent.extras!!
                    .containsKey("referralCode")
            ) {
                val referralCode = intent.getStringExtra("referralCode")
                if (!referralCode.equals("", ignoreCase = true)) {
                    val title = intent.getStringExtra("referralTitle")
                    val description = intent.getStringExtra("referralDescription")
                    referralDialog(title, description)
                }
            }
        }

        // Stop Service if start
        if (Preferences.get(mContext, Preferences.KEY_LAST_SYNC_TIME) == "") {
            ShowMarketingPopup()
        } else {
//            String lastTimeDiff = Preferences.get(mContext, Preferences.KEY_LAST_SYNC_TIME);
//            long timeDiff = getTimeDiffForMarketing(lastTimeDiff);
//            long dayDiff = getDayDiffForMarketing(lastTimeDiff);
//            if (dayDiff>0){
//                ShowMarketingPopup();
//            }else if (timeDiff>=2){
//                ShowMarketingPopup();
//            }
            if (!Preferences.getBool(mContext, Preferences.KEY_DISPLAY_POPUP_IMAGE)) {
                Preferences.saveBool(mContext, Preferences.KEY_DISPLAY_POPUP_IMAGE, true)
                ShowMarketingPopup()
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

        imgCurrentLocation = binding!!.includeMapIcon.imgCurrentLocation
        google_logo = binding!!.includeMapIcon.googleLogo

        val defaultParamsCurrent =
            imgCurrentLocation!!.layoutParams as RelativeLayout.LayoutParams

        bottomCurrentLocation = defaultParamsCurrent.bottomMargin

        val defaultParamsGoogle =
            google_logo!!.layoutParams as RelativeLayout.LayoutParams

        bottomGoogleLogo = defaultParamsGoogle.bottomMargin


        drawerLayout = binding!!.drawerLayout
        menuImgView = binding!!.menuImgView
        firework_new = binding!!.includeFindDriver.fireworkNew
        menuImgView!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                drawerLayout!!.openDrawer(GravityCompat.START)
            }
        })

        menuImgViewForNoInternet = binding!!.menuImgViewForNoInternet
        menuImgViewForNoInternet!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                drawerLayout!!.openDrawer(GravityCompat.START)
            }
        })
        drawerLayout!!.setDrawerListener(this)
        val navigationView = binding!!.navigationView
        navigationView.itemIconTintList = null

        val width = 0.75f * resources.displayMetrics.widthPixels
        val params = navigationView.layoutParams as DrawerLayout.LayoutParams
        params.width = width.toInt()
        navigationView.layoutParams = params
        navigationMenu = navigationView.menu

        //final MenuItem navigationFirstMenuItem = navigationMenu.getItem(0);
        RIUserImage = binding!!.includeNavHeader.navImageProfile
        rr_becomeDriverView = binding!!.rrBecomeDriverView
        val profile_headerView = binding!!.includeNavHeader.profileHeaderView
        txt_TextUserName = binding!!.includeNavHeader.txtTextUserName

        txt_TextUserName!!.text = "Guest"

        mapTouchFragment =
            supportFragmentManager.findFragmentById(R.id.googleMap) as TouchableMapFragment?

        textViewTitleWhere = binding!!.includeHomeInitial.textViewTitleWhere
        relSourceWhereTo = binding!!.includeHomeInitial.relSourceWhereTo
        imgSetOnMapSource = binding!!.includeHomeInitial.imgSetOnMapSource
        imageViewSearchInital = binding!!.includeHomeInitial.imageViewSearchInital
        imageViewSearchGPSIcon = binding!!.includeHomeInitial.imageViewSearchGPSIcon
        imgSetOnMapDestination = binding!!.includeHomeInitial.imgSetOnMapDestination
        imgCloseSource = binding!!.includeHomeInitial.imgCloseSource
        imgCloseDestination = binding!!.includeHomeInitial.imgCloseDestination
        imageViewBackSearch = binding!!.includeHomeInitial.imageViewBackSearch
        editTextSearchDestInitial = binding!!.includeHomeInitial.editTextSearchDestInitial
        editTextSearchInitial = binding!!.includeHomeInitial.editTextSearchInitial
        llWhereTo = binding!!.includeHomeInitial.llWhereTo
        vvLineinitial12 = binding!!.includeHomeInitial.vvLineinitial12
        txt_main_heading = binding!!.txtMainHeading
        textScheduleTimeDate = binding!!.includeHomeInitial.textScheduleTimeDate
        RR_Loader = binding!!.includeFindDriver.RRLoader
        tvEnterCode = binding!!.includeFindDriver.tvEnterCode
        textViewPaymentModeValueConfirm =
            binding!!.includeFindDriver.textViewPaymentModeValueConfirm

        btnApplyPromoCodeTop = binding!!.includeFindDriver.btnApplyPromoCodeTop
        tvCouponCodeDesc = binding!!.includeFindDriver.tvCouponCodeDesc
        tvCouponCodeTitle = binding!!.includeFindDriver.tvCouponCodeTitle
        imgPromoIcon = binding!!.includeFindDriver.imgPromoIcon
        relPromoCodeView = binding!!.includeFindDriver.relPromoCodeView

        swipe_layout_driver = binding!!.includeFindDriver.swipeLayoutDriver
        llCashBackDriver = binding!!.includeFindDriver.llCashBackDriver
        txt_cashbackTitle_driver = binding!!.includeFindDriver.txtCashbackTitleDriver
        txt_description_driver = binding!!.includeFindDriver.txtDescriptionDriver
        rr_backimg_driver = binding!!.includeFindDriver.rrBackimgDriver
        txt_ride_left_driver = binding!!.includeFindDriver.txtRideLeftDriver
        img_back_driver = binding!!.includeFindDriver.imgBackDriver
        ll_hourly_ride = binding!!.includeFindDriver.llHourlyRide
        ll_hourly_back = binding!!.includeFindDriver.llHourlyBack
        tvRideDetail = binding!!.includeFindDriver.tvRideDetail
        Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip3")
        checkPromoAppliedStrip()

        ll_instagram = binding!!.llInstagram
        ll_twitter = binding!!.llTwitter
        ll_facebook = binding!!.llFacebook

        ll_schedule = binding!!.includeHomeInitial.llSchedule
        ll_finddriver_scheduleride = binding!!.includeFindDriver.llFinddriverScheduleride

        ll_now_findD_schedule = binding!!.includeFindDriver.llNowFindDSchedule
        txt_newScheduleView = binding!!.includeHomeInitial.txtNewScheduleView
        txt_scheduleTimeView = binding!!.includeHomeInitial.txtScheduleTimeView
        txtfindDriverScheduleTime = binding!!.includeFindDriver.txtfindDriverScheduleTime

        tvLogs = binding!!.tvLogs
        scView = binding!!.scView
        relDestinationWhereTo = binding!!.includeHomeInitial.relDestinationWhereTo
        llSearchView = binding!!.includeHomeInitial.llSearchView
        recyclerAutoCompleteSearch = binding!!.includeHomeInitial.recyclerAutoCompleteSearch
        recyclerMenuList = binding!!.recyclerMenuList

        val mLayoutManager2 = LinearLayoutManager(applicationContext)
        val mLayoutManager5 = LinearLayoutManager(applicationContext)
        recyclerAutoCompleteSearch!!.setLayoutManager(mLayoutManager2)
        recyclerMenuList!!.setLayoutManager(mLayoutManager5)

        topBarAnimation = binding!!.includeHomeInitial.topBarAnimation
        slidingLayoutInital = binding!!.includeHomeInitial.slidingLayoutInital
        behaviorInitial = BottomSheetBehavior.from<ConstraintLayout?>(slidingLayoutInital!!)
        inner = binding!!.includeHomeInitial.ggg
        whereToLayout = binding!!.includeHomeInitial.whereToLayout
        llWhereSourceForBottom = binding!!.includeHomeInitial.llWhereSourceForBottoms
        llWhereDestinationForBottom = binding!!.includeHomeInitial.llWhereDestinationForBottoms
        imgCollepseSheet = binding!!.includeHomeInitial.imgCollepseSheet
        llConfirmScreen = binding!!.includeFindDriver.llConfirmScreen
        rr_whereTOBackground = binding!!.includeHomeInitial.rrWhereTOBackground
        topBehaviour = TopSheetBehavior.from<ConstraintLayout?>(topBarAnimation!!)

        shimmer_view_home = binding!!.includeHomeInitial.shimmerViewHome
        shimmer_view_home!!.setShimmer(AlphaHighlightBuilder().setDuration(2000L).build())

        //****** Find a driver ********//
        relativeFindDriver = binding!!.includeFindDriver.relativeFindDriver
        vvCouponCodeConfirm = binding!!.getRoot().findViewById<View?>(R.id.vvCouponCodeConfirm)
        imgDestinationBack = binding!!.includeFindDriver.imgDestinationBack
        imgDestinationRight = binding!!.includeFindDriver.imgDestinationRight
        slidingLayoutConfirm = binding!!.includeFindDriver.slidingLayoutConfirm
        slidingLayoutBottomConfirm = binding!!.includeFindDriver.slidingLayoutBottomConfirm
        llNoRegionFound = binding!!.includeFindDriver.llNoRegionFound
        tvNoRegionTitle = binding!!.includeFindDriver.tvNoRegionTitle
        relBottomConfirm = binding!!.includeFindDriver.relBottomConfirm
        buttonConfirmRequest = binding!!.includeFindDriver.buttonConfirmRequest
        buttonConfirmSchedule = binding!!.includeFindDriver.buttonConfirmSchedule
        btnConfirmRequestDisabled = binding!!.includeFindDriver.btnConfirmRequestDisabled
        textViewDestSearchNew = binding!!.includeFindDriver.textViewDestSearchNew
        recyclerViewVehicle = binding!!.includeFindDriver.recyclerViewVehicle
        recyclerViewVehicleSecond = binding!!.includeFindDriver.recyclerViewVehicleSecond
        imgDimmer = binding!!.includeFindDriver.imgDimmer
        tvCouponCode = binding!!.getRoot().findViewById<TextView?>(R.id.tvCouponCode)
        //cashback view
        llCashBack = binding!!.includeHomeInitial.llCashBack
        swipe_layout = binding!!.includeHomeInitial.swipeLayout
        txt_cashbackTitle = binding!!.includeHomeInitial.txtCashbackTitle
        txt_description = binding!!.includeHomeInitial.txtDescription
        txt_ride_left = binding!!.includeHomeInitial.txtRideLeft

        val mLayoutManager = LinearLayoutManager(applicationContext)
        val mLayoutManagerSec = LinearLayoutManager(applicationContext)
        recyclerViewVehicle!!.setLayoutManager(mLayoutManager)
        recyclerViewVehicleSecond!!.setLayoutManager(mLayoutManagerSec)
        behaviorConfirm = BottomSheetBehavior.from<ConstraintLayout?>(slidingLayoutConfirm!!)
        behaviorConfirmButton =
            BottomSheetBehavior.from<ConstraintLayout?>(slidingLayoutBottomConfirm!!)
        tvBeePayment = binding!!.includeFindDriver.tvBeePayment
        textViewOffersConfirm = binding!!.includeFindDriver.textViewOffersConfirm
        llPaymentDialog = binding!!.includeFindDriver.llPaymentDialog
        llPromoCode = binding!!.includeFindDriver.llPromoCode
        selectedDateTxtv = binding!!.includeFindDriver.selectedDate
        shimmerLayout =
            binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container)
        shimmer_view_container_two =
            binding!!.getRoot().findViewById<ShimmerFrameLayout>(R.id.shimmer_view_container_two)
        shimmer_view_container_car_list = binding!!.includeFindDriver.shimmerViewContainerCarList
        rr_paymentView = binding!!.includeFindDriver.rrPaymentView
        try {
            shimmerLayout!!.setShimmer(AlphaHighlightBuilder().setDuration(2000L).build())
            shimmer_view_container_car_list!!.setShimmer(
                AlphaHighlightBuilder().setDuration(2000L).build()
            )
            shimmer_view_container_two!!.setShimmer(
                AlphaHighlightBuilder().setDuration(2000L).build()
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
        // behaviorConfirm.setPeekHeight(400 * 3);
        behaviorConfirm!!.maxHeight = 600 * 3
        behaviorConfirmButton!!.maxHeight = 300 * 3

        //****** Place Picker ********//
        llPlacePickerMain = binding!!.includePlacePicker.llPlacePickerMain
        no_regionDriver_info_layout = binding!!.includeFindDriver.noRegionDriverInfoLayout
        info_layout = binding!!.getRoot().findViewById<FrameLayout?>(R.id.info_layout)
        tvNodriver_Title = binding!!.includeFindDriver.tvNodriverTitle
        btnChangeRegion = binding!!.includeFindDriver.btnChangeRegion
        shimmer_view_dialog =
            binding!!.getRoot().findViewById<ConstraintLayout>(R.id.shimmer_view_dialog)
        shimmer_view_dialogFindDriverConfirm = binding!!.getRoot()
            .findViewById<ConstraintLayout>(R.id.shimmer_view_dialogFindDriverConfirm)
        tvPlaceNameOnSetOnMap = binding!!.includePlacePicker.tvPlaceNameOnSetOnMap
        tvPlaceAddressOnSetOnMapText = binding!!.includePlacePicker.tvPlaceAddressOnSetOnMapText
        btnConfirmDestinationOnSetOnMap =
            binding!!.includePlacePicker.btnConfirmDestinationOnSetOnMap
        btnConfirmNoRegionOnSetOnMap = binding!!.includePlacePicker.btnConfirmNoRegionOnSetOnMap
        llDataFounOnSetOnMap = binding!!.includePlacePicker.llDataFounOnSetOnMap
        llNoLocationOnSetOnMap = binding!!.includePlacePicker.llNoLocationOnSetOnMap
        btnMyLocationOnSetOnMap = binding!!.includePlacePicker.btnMyLocationOnSetOnMap
        rr_blur_toolbar = binding!!.rrBlurToolbar


        btnBackOnSetOnMap = binding!!.includePlacePicker.btnBackSetOnMap
        tvNoPlaceFoundTitle = binding!!.includePlacePicker.tvNoPlaceFoundTitle
        tvNoPlaceFoundSubTitle = binding!!.includePlacePicker.tvNoPlaceFoundSubTitle
        markerSadowImageView = binding!!.includePlacePicker.markerSadowImageView
        markerImage = binding!!.includePlacePicker.markerImage

        fetcurrentLocation()

        if (paymentPrereference == "1") {
            textViewPaymentModeValueConfirm!!.text = getString(R.string.cash_payment)
        } else {
            textViewPaymentModeValueConfirm!!.text = getString(R.string.wallet_payment)
        }

        if (Preferences.getInt(mContext, Preferences.KEY_IS_HOURLY_RIDE) == 1) {
            ll_hourly_ride!!.visibility = View.VISIBLE
        } else {
            ll_hourly_ride!!.visibility = View.VISIBLE
        }

        profile_headerView.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                drawerLayout!!.closeDrawers()
                val `in` = Intent(this@HomeActivity, AccountActivityNew::class.java)
                startActivity(`in`)
            }
        })

        rr_becomeDriverView!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val browserIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://inride-driver.onelink.me/0wDs/1qgxifc9")
                )
                startActivity(browserIntent)
            }
        })

        ll_hourly_back!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (isPromoVisible) {
                    swipe_layout_driver!!.visibility = View.VISIBLE
                    llCashBackDriver!!.visibility = View.VISIBLE
                } else {
                    Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip4")
                    checkPromoAppliedStrip()
                }

                //callApiGetRegionFare();
                ll_hourly_back!!.visibility = View.GONE
                ll_hourly_ride!!.visibility = View.VISIBLE
                ll_finddriver_scheduleride!!.visibility = View.VISIBLE

                if (regions != null) {
                    for (i in regions.indices) {
                        regions.get(i)!!.isHourly = false
                    }
                }

                if (Oldregions != null) {
                    for (i in Oldregions.indices) {
                        Oldregions.get(i)!!.isHourly = false
                    }
                }

                if (Secondregions != null) {
                    for (i in Secondregions.indices) {
                        Secondregions.get(i)!!.isHourly = false
                    }
                }

                vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                vehiclesRegionAdapter!!.notifyDataSetChanged()
            }
        })

        ll_hourly_ride!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (swipe_layout!!.visibility == View.VISIBLE) {
                    swipe_layout_driver!!.visibility = View.GONE
                    llCashBackDriver!!.visibility = View.GONE
                }
                relPromoCodeView!!.visibility = View.GONE

                if (vehiclesRegionAdapter != null) {
                    ll_hourly_back!!.visibility = View.VISIBLE
                    ll_hourly_ride!!.visibility = View.GONE
                    ll_finddriver_scheduleride!!.visibility = View.GONE
                    if (regions != null) {
                        for (i in regions.indices) {
                            regions.get(i)!!.isHourly = true
                        }
                    }

                    if (Oldregions != null) {
                        for (i in Oldregions.indices) {
                            Oldregions.get(i)!!.isHourly = true
                        }
                    }

                    if (Secondregions != null) {
                        for (i in Secondregions.indices) {
                            Secondregions.get(i)!!.isHourly = true
                        }
                    }

                    vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                    vehiclesRegionAdapter!!.notifyDataSetChanged()
                }
            }
        })

        btnApplyPromoCodeTop!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (Preferences.get(mContext, Preferences.KEY_PROMO_SETTING) != "") {
                    val gsonpromo = GsonBuilder().create()
                    val promoSetting = gsonpromo.fromJson<PromoSetting>(
                        Preferences.get(
                            mContext,
                            Preferences.KEY_PROMO_SETTING
                        ), object : TypeToken<PromoSetting?>() {
                        }.type
                    )
                    appliedPromo = promoSetting.promo_id
                    showFireAnimation()
                    callApiGetRegionFare()
                    Log.e("dsffs", appliedPromo.toString() + "")
                    Handler().postDelayed(object : Runnable {
                        override fun run() {
                            relPromoCodeView!!.visibility = View.GONE
                            tvEnterCode!!.text = mContext.getString(R.string.coupon_applied_new)
                            setupGoogleMap(200)
                            setupCurrentLocationButton()
                        }
                    }, 500)
                }
            }
        })

        llCashBack!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val i = Intent(mContext, PromotionActivityNew::class.java)
                startActivity(i)
            }
        })

        llCashBackDriver!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val i = Intent(mContext, PromotionActivityNew::class.java)
                startActivity(i)
            }
        })

        llPromoCode!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                showPromoCode()
            }
        })

        btnMyLocationOnSetOnMap!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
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
        })

        no_regionDriver_info_layout!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
            }
        })

        llPaymentDialog!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val i = Intent(mContext, WalletBalanceActivityNew::class.java)
                i.putExtra("isFromWhereTo", true)
                //startActivity(i);
                startActivityForResult(i, 1011)
            }
        })

        placeAutocomplete =
            supportFragmentManager.findFragmentById(R.id.place_autocomplete) as AutocompleteSupportFragment?
        placeAutocomplete!!.setPlaceFields(
            Arrays.asList<Place.Field?>(
                Place.Field.ID,
                Place.Field.NAME,
                Place.Field.LAT_LNG,
                Place.Field.ADDRESS,
                Place.Field.ADDRESS_COMPONENTS
            )
        )


        placeAutocomplete!!.setOnPlaceSelectedListener(object : PlaceSelectionListener {
            override fun onError(status: Status) {
            }

            override fun onPlaceSelected(place: Place) {
                val latitude = place.latLng.latitude
                val longitude = place.latLng.longitude
                mMap!!.clear()
                mMap!!.setOnMapLoadedCallback(object : OnMapLoadedCallback {
                    override fun onMapLoaded() {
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
                })
            }
        })

        btnConfirmDestinationOnSetOnMap!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                tvPlaceNameOnSetOnMap!!.text = ""
                tvPlaceAddressOnSetOnMapText!!.text = ""

                if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
                    llPlacePickerMain!!.visibility = View.GONE
                    whereToLayout!!.setVisibility(View.VISIBLE)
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
                        editTextSearchInitial!!.setText(selectedPlaceSetOnMap)

                        editTextSearchDestInitial!!.requestFocus()
                    }
                } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST) {
                    llPlacePickerMain!!.visibility = View.GONE
                    whereToLayout!!.setVisibility(View.VISIBLE)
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
                    llPlacePickerMain!!.visibility = View.GONE
                    relativeFindDriver!!.visibility = View.VISIBLE
                    menuImgView!!.visibility = View.GONE
                    txt_main_heading!!.visibility = View.GONE
                    whereToLayout!!.setVisibility(View.GONE)
                    clearCustomerMarkers()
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
                        editTextSearchInitial!!.setText(selectedPlaceSetOnMap)
                    }
                    openFindADriverScreen("OPEN_PLACE_SOURCE_MAPMARKER")
                } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
                    llPlacePickerMain!!.visibility = View.GONE
                    relativeFindDriver!!.visibility = View.VISIBLE
                    relativeFindDriver!!.isEnabled = true
                    menuImgView!!.visibility = View.GONE
                    txt_main_heading!!.visibility = View.GONE
                    whereToLayout!!.setVisibility(View.GONE)
                    clearCustomerMarkers()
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
        })

        btnBackOnSetOnMap!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                drawerLayout!!.fitsSystemWindows = true

                imgCurrentLocation!!.visibility = View.VISIBLE
                google_logo!!.visibility = View.VISIBLE
                rr_blur_toolbar!!.visibility = View.VISIBLE
                if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
                    llPlacePickerMain!!.visibility = View.GONE
                    whereToLayout!!.setVisibility(View.VISIBLE)
                    menuImgView!!.visibility = View.VISIBLE
                    txt_main_heading!!.visibility = View.VISIBLE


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
                    llPlacePickerMain!!.visibility = View.GONE
                    whereToLayout!!.setVisibility(View.VISIBLE)
                    menuImgView!!.visibility = View.VISIBLE
                    txt_main_heading!!.visibility = View.VISIBLE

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
                    llPlacePickerMain!!.visibility = View.GONE
                    relativeFindDriver!!.visibility = View.VISIBLE
                    relativeFindDriver!!.isEnabled = true
                    menuImgView!!.visibility = View.GONE
                    txt_main_heading!!.visibility = View.GONE
                    whereToLayout!!.setVisibility(View.GONE)
                    if (markersCustomers != null && markersCustomers.size > 0) {
                        markersCustomers.get(0).isVisible = true
                        markersCustomers.get(1).isVisible = true
                    }
                    if (pathToDropLocationPolyline != null) {
                        pathToDropLocationPolyline!!.isVisible = true
                    }

                    Handler().postDelayed(object : Runnable {
                        override fun run() {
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
                            Log.e("MapPadding", "1")


                            Log.e("Google-Animater", "11")
                            mMap!!.animateCamera(
                                CameraUpdateFactory.newLatLngBounds(
                                    builder.build(),
                                    padding
                                ), 1000, null
                            )
                        }
                    }, 1000)
                } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
                    llPlacePickerMain!!.visibility = View.GONE
                    relativeFindDriver!!.visibility = View.VISIBLE
                    relativeFindDriver!!.isEnabled = true
                    menuImgView!!.visibility = View.GONE
                    txt_main_heading!!.visibility = View.GONE
                    whereToLayout!!.setVisibility(View.GONE)
                    if (markersCustomers != null && markersCustomers.size > 0) {
                        markersCustomers.get(0).isVisible = true
                        markersCustomers.get(1).isVisible = true
                    }
                    if (pathToDropLocationPolyline != null) {
                        pathToDropLocationPolyline!!.isVisible = true
                    }

                    Handler().postDelayed(object : Runnable {
                        override fun run() {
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
                            Log.e("MapPadding", "2")

                            Log.e("Google-Animater", "11")
                            mMap!!.animateCamera(
                                CameraUpdateFactory.newLatLngBounds(
                                    builder.build(),
                                    padding
                                ), 1000, null
                            )
                        }
                    }, 1000)
                }
            }
        })

        imgDestinationBack!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                isFromDriver = false
                clearCustomerMarkers()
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
                // callCurrentLocation();
                // callCurrentLocationFromSelfServer();
                filterReverseGeoCodeData(false, false)
                whereToInitialScreen()
                regions!!.clear()
                Oldregions!!.clear()
                Secondregions!!.clear()
                if (vehiclesRegionAdapter != null) {
                    vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                    vehiclesRegionAdapter!!.notifyDataSetChanged()
                }
                shimmerLayout!!.visibility = View.VISIBLE
                shimmer_view_container_car_list!!.visibility = View.VISIBLE
                shimmer_view_dialogFindDriverConfirm!!.visibility = View.VISIBLE
                mMap!!.clear()
                setupCurrentLocationButton()
            }
        })
        btnChangeRegion!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                rideTime = ""
                rideDistance = ""
                whereToInitialScreen()
                behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)
            }
        })

        imgDestinationRight!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                rideTime = ""
                rideDistance = ""
                whereToInitialScreen()
                openWhereToBotoomSheet()

                Handler().postDelayed(object : Runnable {
                    override fun run() {
                        val start = editTextSearchDestInitial!!.selectionStart
                        val end = editTextSearchDestInitial!!.selectionEnd
                        if (start != end) {
                            val selectedText = editTextSearchDestInitial!!.text.toString()
                                .substring(start, end)
                            Log.d("SelectedText", selectedText)
                            llSearchView!!.visibility = View.GONE
                        }
                    }
                }, 1000)

                fromDriver = true
                val destinationName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME)
                editTextSearchDestInitial!!.setText(destinationName)
                editTextSearchDestInitial!!.setSelection(editTextSearchDestInitial!!.text.length)
                editTextSearchDestInitial!!.selectAll()

                //linearRecentView.setVisibility(View.VISIBLE);
                regions!!.clear()
                Oldregions!!.clear()
                Secondregions!!.clear()
                if (vehiclesRegionAdapter != null) {
                    vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                    vehiclesRegionAdapter!!.notifyDataSetChanged()
                }

                shimmerLayout!!.visibility = View.VISIBLE
                shimmer_view_container_car_list!!.visibility = View.VISIBLE
                shimmer_view_dialogFindDriverConfirm!!.visibility = View.VISIBLE
            }
        })
        buttonConfirmRequest!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                // Note that this is not the Android LatLng
                //setConfirmPickupScreenOpen();
                if (vehiclesRegionAdapter != null) {
                    if (vehiclesRegionAdapter!!.selectedRegion != null) {
                        Log.e("Yaad", "2")
                        val nearestDriverEta =
                            vehiclesRegionAdapter!!.selectedRegion.nearestDriverEta
                        if (nearestDriverEta != null && nearestDriverEta == 0) {
                            val title = vehiclesRegionAdapter!!.selectedRegion
                                .regionName + " " + getString(R.string.cars_busy)
                            tvNoRegionTitle!!.text = title

                            llNoRegionFound!!.visibility = View.VISIBLE
                            llNoRegionFound!!.postDelayed(object : Runnable {
                                override fun run() {
                                    llNoRegionFound!!.visibility = View.GONE
                                }
                            }, 3000)
                        } else {
                            if (vehiclesRegionAdapter!!.selectedRegion
                                    .promo_applied != 0
                            ) {
                                val walletBala =
                                    Preferences.getDouble(mContext, Preferences.WALLET_BALANCE)
                                val farePrice = vehiclesRegionAdapter!!.selectedRegion
                                    .after_promo_fare

                                if (Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE)
                                        .equals("2", ignoreCase = true)
                                ) {
                                    if (walletBala >= farePrice) {
                                        Log.e(
                                            "Yaad",
                                            "Hourly==" + vehiclesRegionAdapter!!.selectedRegion
                                                .isHourly
                                        )

                                        if (vehiclesRegionAdapter!!.selectedRegion
                                                .isHourly
                                        ) {
                                            callApiStartBidHourly(
                                                vehiclesRegionAdapter!!.selectedRegion,
                                                buttonConfirmRequest!!
                                            )
                                        } else {
                                            callApiStartBid(
                                                vehiclesRegionAdapter!!.selectedRegion,
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .after_promo_fare, buttonConfirmRequest!!
                                            )
                                        }
                                    } else {
                                        Log.e(
                                            "Yaad",
                                            "Hourly22==" + vehiclesRegionAdapter!!.selectedRegion
                                                .isHourly
                                        )

                                        if (vehiclesRegionAdapter!!.selectedRegion
                                                .isHourly
                                        ) {
                                            callApiStartBidHourly(
                                                vehiclesRegionAdapter!!.selectedRegion,
                                                buttonConfirmRequest!!
                                            )
                                        } else {
                                            val amountToBeAdd = farePrice - walletBala
                                            val mAmt = ceil(amountToBeAdd).toInt()
                                            val `in` = Intent(
                                                mContext,
                                                AddDifferenceWalletActivityNew::class.java
                                            )
                                            `in`.putExtra("amountAdd", mAmt.toString() + "")

                                            `in`.putExtra(
                                                "rideDistance",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .rideDistance.toString() + ""
                                            )
                                            `in`.putExtra(
                                                "sourceLatitude",
                                                sourceLatitude.toString() + ""
                                            )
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
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .regionId.toString() + ""
                                            )
                                            `in`.putExtra(
                                                "vehicleTax",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .vehicleTax.toString() + ""
                                            )
                                            `in`.putExtra(
                                                "customerBaseFare",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .fare.toString() + ""
                                            )
                                            `in`.putExtra(
                                                "fare",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .after_promo_fare.toString() + ""
                                            )
                                            `in`.putExtra(
                                                "biddingStructure",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .bidding_structure + ""
                                            )
                                            `in`.putExtra("nearestDriverEta", mAmt.toString() + "")
                                            `in`.putExtra(
                                                "maxFare",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .maxFare.toString() + ""
                                            )
                                            `in`.putExtra(
                                                "minFare",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .minFare.toString() + ""
                                            )

                                            `in`.putExtra(
                                                "slot_matched",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .minFare.toString() + ""
                                            )
                                            `in`.putExtra(
                                                "slot_hour",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .minFare.toString() + ""
                                            )

                                            `in`.putExtra("mCurrency", mCurrency + "")
                                            `in`.putExtra(
                                                "fareInterval",
                                                vehiclesRegionAdapter!!.selectedRegion
                                                    .fareInterval.toString() + ""
                                            )
                                            `in`.putExtra("appliedPromo", appliedPromo)

                                            startActivity(`in`)
                                        }
                                    }
                                } else {
                                    if (vehiclesRegionAdapter!!.selectedRegion.isHourly) {
                                        callApiStartBidHourly(
                                            vehiclesRegionAdapter!!.selectedRegion,
                                            buttonConfirmRequest!!
                                        )
                                    } else {
                                        callApiStartBid(
                                            vehiclesRegionAdapter!!.selectedRegion,
                                            vehiclesRegionAdapter!!.selectedRegion
                                                .after_promo_fare, buttonConfirmRequest!!
                                        )
                                    }
                                }
                            } else {
                                Log.e(
                                    "Yaad",
                                    "Hourly33==" + vehiclesRegionAdapter!!.selectedRegion
                                        .isHourly
                                )


                                if (vehiclesRegionAdapter!!.selectedRegion.isHourly) {
                                    callApiStartBidHourly(
                                        vehiclesRegionAdapter!!.selectedRegion,
                                        buttonConfirmRequest!!
                                    )
                                } else {
                                    isOfferFareShow = true
                                    gofromfindDriver = 1
                                    llNoRegionFound!!.visibility = View.GONE
                                    val gson = Gson()
                                    val selectedRegionData =
                                        gson.toJson(vehiclesRegionAdapter!!.selectedRegion)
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
                    } else {
                        //  if (!isOfferFareShow){

                        isOfferFareShow = true
                        gofromfindDriver = 1
                        llNoRegionFound!!.visibility = View.GONE
                        val gson = Gson()
                        val selectedRegionData =
                            gson.toJson(vehiclesRegionAdapter!!.selectedRegion)
                        val i = Intent(mContext, OfferYourFareActivity::class.java)
                        i.putExtra("latitude", sourceLatitude)
                        i.putExtra("longitude", sourceLongitude)
                        i.putExtra("op_drop_latitude", destinationLatitude)
                        i.putExtra("op_drop_longitude", destinationLongitude)
                        i.putExtra("currency", mCurrency)
                        i.putExtra("selectedRegionData", selectedRegionData)
                        startActivityForResult(i, 1001)
                        // }
                    }
                }
            }
        })
        buttonConfirmSchedule!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (vehiclesRegionAdapter != null) {
                    callScheduleRideApi(vehiclesRegionAdapter!!)
                }
            }
        })

        imgCurrentLocation!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                //amn back
                if (mMap != null) {
                    if (relativeFindDriver!!.visibility == View.VISIBLE) {
                        var bottom = 30
                        if (relPromoCodeView!!.visibility == View.VISIBLE) {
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
        })

        behaviorConfirm!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    behaviorConfirmButton!!.isHideable = true
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                    vehiclesRegionAdapter!!.notifyDataSetChanged()

                    //fade from here
                    recyclerViewVehicleSecond!!.alpha = 0f
                    recyclerViewVehicle!!.animate().alpha(1f).start()
                } else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    behaviorConfirmButton!!.isHideable = false
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                    if (vehiclesRegionAdapter != null) vehiclesRegionAdapter!!.notifyDataSetChanged()

                    //fade from here
                    recyclerViewVehicleSecond!!.animate().alpha(1f)
                    recyclerViewVehicle!!.animate().alpha(0f).start()
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                imgDimmer!!.alpha = slideOffset
                //  behaviorConfirmButton.setDraggable(true);
                bottomSheet.requestLayout()
                bottomSheet.invalidate()
                if (slideOffset > 0.8) {
                    isupDonw = true
                    recyclerViewVehicleSecond!!.alpha = 0f
                    // recyclerViewVehicle.animate().alpha(1f).start();
                    recyclerViewVehicle!!.animate().alpha(slideOffset).start()
                    recyclerViewVehicleSecond!!.visibility = View.GONE
                    recyclerViewVehicle!!.visibility = View.VISIBLE
                    behaviorConfirmButton!!.isHideable = true
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                } else if (slideOffset > 0.7) {
                    isupDonw = true
                    recyclerViewVehicleSecond!!.alpha = 0f
                    // recyclerViewVehicle.animate().alpha(0.3f).start();
                    recyclerViewVehicle!!.animate().alpha(slideOffset).start()
                    behaviorConfirmButton!!.isHideable = true
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)

                    isupDonw = true
                } else if (slideOffset > 0.6) {
                    /* llWhereTo.setVisibility(View.GONE);
                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);*/
                    recyclerViewVehicleSecond!!.alpha = 0.0f
                    behaviorConfirmButton!!.isHideable = true
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                    //recyclerViewVehicle.animate().alpha(0.5f).start();
                    recyclerViewVehicle!!.animate().alpha(slideOffset).start()
                } else if (slideOffset > 0.5) {
                    if (isupDonw) {
                    } else {
                    }


                    recyclerViewVehicleSecond!!.alpha = 0.0f
                    //  recyclerViewVehicle.animate().alpha(0.6f).start();
                    recyclerViewVehicle!!.animate().alpha(slideOffset).start()
                    behaviorConfirmButton!!.isHideable = true
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                } else if (slideOffset > 0.3) {
                    recyclerViewVehicleSecond!!.alpha = 0.6f
                    //  recyclerViewVehicle.animate().alpha(0.4f).start();
                    recyclerViewVehicle!!.animate().alpha(slideOffset).start()
                    behaviorConfirmButton!!.isHideable = true
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                } else if (slideOffset > 0.2) {
                    recyclerViewVehicleSecond!!.alpha = 0.8f
                    // recyclerViewVehicle.animate().alpha(0f).start();
                    recyclerViewVehicle!!.animate().alpha(slideOffset).start()
                    behaviorConfirmButton!!.isHideable = true
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                } else if (slideOffset.toDouble() == 0.0) {
                    recyclerViewVehicleSecond!!.animate().alpha(1f)
                    recyclerViewVehicle!!.animate().alpha(slideOffset).start()
                    // recyclerViewVehicle.animate().alpha(0f).start();
                    recyclerViewVehicle!!.visibility = View.GONE
                    recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                    behaviorConfirmButton!!.isHideable = false
                    behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                    isupDonw = false
                }
            }
        })
        behaviorConfirmButton!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
            }
        })

        recyclerAutoCompleteSearch!!.setOnTouchListener(View.OnTouchListener { view: View?, motionEvent: MotionEvent? ->
            Utils.hideKeyboard(this@HomeActivity)
            false
        })

        imgSetOnMapDestination!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                setOnMapDestinationClick()
            }
        })

        imgSetOnMapSource!!.setOnClickListener(View.OnClickListener { view: View? -> setOnMapSourceClick() })

        editTextSearchDestInitial!!.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun afterTextChanged(s: Editable) {
                if (s.toString() != "") {
                    Preferences.saveBool(mContext, Preferences.KEY_IS_DEST_LOCATION_EDIT, true)
                    topBehaviour!!.setState(TopSheetBehavior.STATE_EXPANDED)
                    if (s.toString() != "") {
                        imgCloseDestination!!.visibility = View.VISIBLE

                        if (s.toString().length > 3) {
                            Log.e("SearchView", "Visibile")
                            llSearchView!!.visibility = View.VISIBLE
                            linearRecentView!!.visibility = View.GONE
                            if (s.toString().length % 2 == 0) {
                                // TODO NEEDTOWORK
                                // callGoogleMapAutoCompleteApi(s.toString(), "destination");
                                filterSearchAutocompleteApi(s.toString(), "destination")
                            }
                        }
                    } else {
                        imgCloseDestination!!.visibility = View.GONE
                        llSearchView!!.visibility = View.GONE
                        //   linearRecentView.setVisibility(View.VISIBLE);
                        //  setvisibilityRecentList();
                    }
                } else {
                    imgCloseDestination!!.visibility = View.GONE
                    imgCloseDestination!!.visibility = View.GONE
                    llSearchView!!.visibility = View.GONE
                    //  linearRecentView.setVisibility(View.VISIBLE);
                    // setvisibilityRecentList();
                }
            }
        })

        editTextSearchInitial!!.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun afterTextChanged(s: Editable) {
                if (s.toString() != "") {
                    //topBehaviour.setState(TopSheetBehavior.STATE_EXPANDED);

                    if (s.toString() != "" && s.toString() != getString(R.string.current_location)) {
                        Log.e(
                            "SELECTED_PLACE_editTextSearchInitial",
                            editTextSearchInitial!!.text.length.toString() + ""
                        )
                        Log.e(
                            "SELECTED_PLACE",
                            Preferences.get(mContext, Preferences.SELECTED_PLACE) + ""
                        )
                        Log.e(
                            "SELECTED_PLACE_LEN",
                            Preferences.getInt(mContext, Preferences.SELECTED_PLACE_LENGTH)
                                .toString() + ""
                        )
                        if (Preferences.get(mContext, Preferences.SELECTED_PLACE) != "" ||
                            Preferences.get(mContext, Preferences.SELECTED_PLACE) == "PLACE_CLICK"
                        ) {
                            if (editTextSearchInitial!!.text.length != Preferences.getInt(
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
                            if (editTextSearchInitial!!.text.length != Preferences.getInt(
                                    mContext,
                                    Preferences.SELECTED_PLACE_LENGTH
                                )
                            ) {
                                llSearchView!!.visibility = View.VISIBLE
                                linearRecentView!!.visibility = View.GONE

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
                        imgCloseSource!!.visibility = View.VISIBLE
                    } else {
                        imgCloseSource!!.visibility = View.GONE
                    }
                } else {
                    imgCloseSource!!.visibility = View.GONE
                    llSearchView!!.visibility = View.GONE
                }
            }
        })


        editTextSearchDestInitial!!.onFocusChangeListener = object : OnFocusChangeListener {
            override fun onFocusChange(view: View?, b: Boolean) {
                if (b) {
                    if (isScheduleON) {
                        textScheduleTimeDate!!.text = scheduleDateTime
                    } else {
                        textScheduleTimeDate!!.text = getString(R.string.assigning_state_edit_text_hint)
                    }
                }

                if (!isBackButtonPress) {
                    this@HomeActivity.currentEditFocus = false
                    textViewTitleWhere!!.text = mContext.getString(R.string.assigning_state_edit_text_hint)

                    //relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                    relSourceWhereTo!!.background = getDrawable(R.drawable.bg_grey_corner)
                    relDestinationWhereTo!!.background = getDrawable(R.drawable.bg_menu_item_color_black)

                    Log.e(
                        "setLocation",
                        "D-1" + Preferences.get(mContext, Preferences.SELECTED_PLACE)
                    )

                    EventBus.getDefault().post(MessageEvent("DESTINATION"))

                    imgSetOnMapDestination!!.visibility = View.VISIBLE
                    imgSetOnMapSource!!.visibility = View.GONE
                    imageViewSearchGPSIcon!!.setImageResource(R.drawable.ic_source_front)
                    imageViewSearchInital!!.setImageResource(R.drawable.ic_search_black)

                    Log.e("setLocation", "D-2-" + editTextSearchInitial!!.text.toString())
                    if (editTextSearchInitial!!.text.toString() == "") {
                        editTextSearchInitial!!.setText(getString(R.string.current_location))
                    } else {
                        if (editTextSearchInitial!!.text.toString() == Preferences.get(
                                mContext,
                                Preferences.KEY_CURRENT_LOCATION
                            )
                        ) {
                            editTextSearchInitial!!.setText(getString(R.string.current_location))
                        } else if (editTextSearchInitial!!.text
                                .toString() == getString(R.string.current_location)
                        ) {
                            editTextSearchInitial!!.setText(getString(R.string.current_location))
                        } else {
                            Handler().postDelayed(object : Runnable {
                                override fun run() {
                                    if (Preferences.get(
                                            mContext,
                                            Preferences.SELECTED_PLACE
                                        ) == "SEARCHING"
                                    ) {
                                        editTextSearchInitial!!.setText(getString(R.string.current_location))
                                    }
                                }
                            }, 500)
                        }
                    }
                }
            }
        }

        //AmanFocus
        editTextSearchInitial!!.onFocusChangeListener = object : OnFocusChangeListener {
            override fun onFocusChange(view: View?, b: Boolean) {
                if (b) {
                    if (isScheduleON) {
                        textScheduleTimeDate!!.text = scheduleDateTime
                    } else {
                        textScheduleTimeDate!!.text = getString(R.string.set_pickup_location)
                    }
                }
                EventBus.getDefault().post(MessageEvent("PICKUPPPP"))
                this@HomeActivity.currentEditFocus = true
                textViewTitleWhere!!.text = mContext.getString(R.string.set_pickup_location)
                //relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                relDestinationWhereTo!!.background = getDrawable(R.drawable.bg_grey_corner)
                relSourceWhereTo!!.background = getDrawable(R.drawable.bg_menu_item_color_black)

                imgSetOnMapDestination!!.visibility = View.GONE
                imgSetOnMapSource!!.visibility = View.VISIBLE
                imageViewSearchGPSIcon!!.setImageResource(R.drawable.ic_search_black)
                imageViewSearchInital!!.setImageResource(R.drawable.ic_destination_front)

                // Hide bottom search list when focus change
                Handler().postDelayed(object : Runnable {
                    override fun run() {
                        editTextSearchDestInitial!!.setText("")
                        //editTextSearchDestInitial.clearFocus();
                        llSearchView!!.visibility = View.GONE
                    }
                }, 500)

                //llSearchView.setVisibility(View.GONE);
                if (editTextSearchInitial!!.text.toString() == "") {
                    editTextSearchInitial!!.setText("")
                } else {
                    if (editTextSearchInitial!!.text
                            .toString() == getString(R.string.current_location)
                    ) {
                        editTextSearchInitial!!.setText("")
                    }
                }
            }
        }

        imgCloseSource!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                editTextSearchInitial!!.setText("")
            }
        })

        imgCloseDestination!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                editTextSearchDestInitial!!.setText("")
            }
        })

        llWhereTo!!.setOnClickListener(View.OnClickListener { v: View? ->
            manageState = ApiResponseFlags.OPEN_WHERE_TO
            // openWhereToBotoomSheet();
            behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)
        })

        imgCollepseSheet!!.setOnClickListener(object : View.OnClickListener {
            @SuppressLint("WrongConstant")
            override fun onClick(view: View?) {
                try {
                    val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(
                        imgCollepseSheet!!.windowToken,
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
        })

        behaviorInitial!!.isDraggable = true
        slidingLayoutInital!!.setOnDragListener(object : OnDragListener {
            override fun onDrag(view: View?, dragEvent: DragEvent?): Boolean {
                Log.e("Aman--", "dragEvent+ " + dragEvent)
                return false
            }
        })

        topBehaviour!!.setTopSheetCallback(object : TopSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                Log.d("TopBehavioue", newState.toString() + "")
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
            }
        })

        if (intent.getBooleanExtra("isFromRatingScreen", false)) {
            try {
                Handler().postDelayed(object : Runnable {
                    override fun run() {
                        behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                        topBehaviour!!.setState(TopSheetBehavior.STATE_COLLAPSED)
                    }
                }, 100)
            } catch (e12: Exception) {
                e12.printStackTrace()
            }
        }

        behaviorInitial!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    Log.e("BottomSheetBehavior", "STATE_COLLAPSED")

                    fromDriver = false
                    TransitionManager.beginDelayedTransition(llWhereTo, AutoTransition())
                    llWhereTo!!.animate().alpha(1.0f).start()
                    llWhereDestinationForBottom!!.animate().alpha(0.0f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.0f).start()
                    imgCollepseSheet!!.animate().alpha(0.0f).start()
                    textScheduleTimeDate!!.animate().alpha(0.0f).start()
                    Utils.hideKeyboard(this@HomeActivity)
                    llWhereTo!!.visibility = View.VISIBLE
                    vvLineinitial12!!.visibility = View.VISIBLE
                    //  imgCurrentLocation.setVisibility(View.VISIBLE);
                    llWhereSourceForBottom!!.visibility = View.GONE
                    llWhereDestinationForBottom!!.visibility = View.GONE
                    editTextSearchDestInitial!!.clearFocus()
                    editTextSearchDestInitial!!.setText("")
                    if (isScheduleON) {
                        textScheduleTimeDate!!.text = scheduleDateTime
                    } else {
                        textScheduleTimeDate!!.text = getString(R.string.assigning_state_edit_text_hint)
                    }
                    TransitionManager.beginDelayedTransition(
                        llWhereDestinationForBottom,
                        AutoTransition()
                    )
                    TransitionManager.beginDelayedTransition(
                        llWhereSourceForBottom,
                        AutoTransition()
                    )
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    Log.e("BottomSheetBehavior", "STATE_EXPANDED")

                    TransitionManager.beginDelayedTransition(llWhereTo, AutoTransition())
                    TransitionManager.beginDelayedTransition(
                        llWhereDestinationForBottom,
                        AutoTransition()
                    )
                    TransitionManager.beginDelayedTransition(
                        llWhereSourceForBottom,
                        AutoTransition()
                    )

                    llWhereTo!!.animate().alpha(0.0f).start()
                    llWhereDestinationForBottom!!.animate().alpha(1.0f).start()
                    llWhereSourceForBottom!!.animate().alpha(1.0f).start()
                    imgCollepseSheet!!.animate().alpha(1.0f).start()
                    textScheduleTimeDate!!.animate().alpha(1.0f).start()

                    llWhereTo!!.visibility = View.GONE
                    vvLineinitial12!!.visibility = View.GONE
                    llWhereSourceForBottom!!.visibility = View.VISIBLE
                    llWhereDestinationForBottom!!.visibility = View.VISIBLE
                    editTextSearchDestInitial!!.requestFocus()
                    Utils.showKeyboard(this@HomeActivity, editTextSearchDestInitial)
                }
            }

            @SuppressLint("WrongConstant")
            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                if (slideOffset > 0.8) {
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.plan_rounded_dialog)
                } else if (slideOffset > 0.7) {
                    llWhereTo!!.alpha = 0f
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.plan_rounded_dialog)
                    llWhereDestinationForBottom!!.animate().alpha(1f).start()
                    llWhereSourceForBottom!!.animate().alpha(1f).start()
                    imgCollepseSheet!!.animate().alpha(1f).start()
                    textScheduleTimeDate!!.animate().alpha(1f).start()
                } else if (slideOffset > 0.6) {
                    llWhereTo!!.visibility = View.GONE
                    vvLineinitial12!!.visibility = View.GONE
                    llWhereDestinationForBottom!!.visibility = View.VISIBLE
                    llWhereSourceForBottom!!.visibility = View.VISIBLE
                    imgCollepseSheet!!.visibility = View.VISIBLE
                    textScheduleTimeDate!!.visibility = View.VISIBLE
                    try {
                        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                        imm.hideSoftInputFromWindow(
                            imgCollepseSheet!!.windowToken,
                            InputMethodManager.RESULT_UNCHANGED_SHOWN
                        )
                    } catch (e: Exception) {
                    }
                    llWhereTo!!.alpha = 0.3f
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.rounded_dialog)
                    llWhereDestinationForBottom!!.animate().alpha(0.5f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.5f).start()
                    imgCollepseSheet!!.animate().alpha(0.5f).start()
                    textScheduleTimeDate!!.animate().alpha(0.5f).start()
                } else if (slideOffset > 0.5) {
                    llWhereTo!!.alpha = 0.5f
                    llWhereDestinationForBottom!!.animate().alpha(0.5f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.5f).start()
                    imgCollepseSheet!!.animate().alpha(0.5f).start()
                    textScheduleTimeDate!!.animate().alpha(0.5f).start()
                } else if (slideOffset > 0.4) {
                    llWhereTo!!.alpha = 0.7f
                    llWhereDestinationForBottom!!.animate().alpha(0.4f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.4f).start()
                    imgCollepseSheet!!.animate().alpha(0.4f).start()
                    textScheduleTimeDate!!.animate().alpha(0.4f).start()
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.rounded_dialog)
                } else if (slideOffset > 0.2) {
                    llWhereTo!!.alpha = 1f
                    llWhereDestinationForBottom!!.animate().alpha(0.2f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.2f).start()
                    imgCollepseSheet!!.animate().alpha(0.2f).start()
                    textScheduleTimeDate!!.animate().alpha(0.2f).start()
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.rounded_dialog)
                } else if (slideOffset.toDouble() == 0.0) {
                    llWhereTo!!.animate().alpha(1f)
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.rounded_dialog)
                    llWhereDestinationForBottom!!.animate().alpha(0f).start()
                    llWhereSourceForBottom!!.animate().alpha(0f).start()
                    imgCollepseSheet!!.animate().alpha(0f).start()
                    textScheduleTimeDate!!.animate().alpha(0f).start()
                    fromDriver = false
                }
            }
        })

        behaviorInitial!!.removeBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    TransitionManager.beginDelayedTransition(llWhereTo, AutoTransition())
                    llWhereTo!!.animate().alpha(1.0f).start()
                    llWhereDestinationForBottom!!.animate().alpha(0.0f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.0f).start()
                    imgCollepseSheet!!.animate().alpha(0.0f).start()
                    textScheduleTimeDate!!.animate().alpha(0.0f).start()
                    Utils.hideKeyboard(this@HomeActivity)
                    llWhereTo!!.visibility = View.VISIBLE
                    llWhereSourceForBottom!!.visibility = View.GONE
                    llWhereDestinationForBottom!!.visibility = View.GONE
                    editTextSearchDestInitial!!.clearFocus()
                    Log.e("editTextSearchDestInitial2 KeyboardFocus", "clear")
                    editTextSearchDestInitial!!.setText("")

                    TransitionManager.beginDelayedTransition(
                        llWhereDestinationForBottom,
                        AutoTransition()
                    )
                    TransitionManager.beginDelayedTransition(
                        llWhereSourceForBottom,
                        AutoTransition()
                    )
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    TransitionManager.beginDelayedTransition(llWhereTo, AutoTransition())
                    TransitionManager.beginDelayedTransition(
                        llWhereDestinationForBottom,
                        AutoTransition()
                    )
                    TransitionManager.beginDelayedTransition(
                        llWhereSourceForBottom,
                        AutoTransition()
                    )

                    llWhereTo!!.animate().alpha(0.0f).start()
                    llWhereDestinationForBottom!!.animate().alpha(1.0f).start()
                    llWhereSourceForBottom!!.animate().alpha(1.0f).start()
                    imgCollepseSheet!!.animate().alpha(1.0f).start()
                    textScheduleTimeDate!!.animate().alpha(1.0f).start()

                    llWhereTo!!.visibility = View.GONE
                    llWhereSourceForBottom!!.visibility = View.VISIBLE
                    llWhereDestinationForBottom!!.visibility = View.VISIBLE
                    editTextSearchDestInitial!!.requestFocus()
                    Utils.showKeyboard(this@HomeActivity, editTextSearchDestInitial)
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                if (slideOffset > 0.8) {
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.plan_rounded_dialog)
                } else if (slideOffset > 0.7) {
                    llWhereTo!!.alpha = 0f
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.plan_rounded_dialog)
                    llWhereDestinationForBottom!!.animate().alpha(1f).start()
                    llWhereSourceForBottom!!.animate().alpha(1f).start()
                    imgCollepseSheet!!.animate().alpha(1f).start()
                    textScheduleTimeDate!!.animate().alpha(1f).start()
                } else if (slideOffset > 0.6) {
                    llWhereTo!!.visibility = View.GONE
                    llWhereDestinationForBottom!!.visibility = View.VISIBLE
                    llWhereSourceForBottom!!.visibility = View.VISIBLE
                    imgCollepseSheet!!.visibility = View.VISIBLE
                    textScheduleTimeDate!!.visibility = View.VISIBLE

                    llWhereTo!!.alpha = 0.3f
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.rounded_dialog)
                    llWhereDestinationForBottom!!.animate().alpha(0.5f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.5f).start()
                    imgCollepseSheet!!.animate().alpha(0.5f).start()
                    textScheduleTimeDate!!.animate().alpha(0.5f).start()
                } else if (slideOffset > 0.5) {
                    llWhereTo!!.alpha = 0.5f
                    llWhereDestinationForBottom!!.animate().alpha(0.5f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.5f).start()
                    imgCollepseSheet!!.animate().alpha(0.5f).start()
                    textScheduleTimeDate!!.animate().alpha(0.5f).start()
                } else if (slideOffset > 0.4) {
                    llWhereTo!!.alpha = 0.7f
                    llWhereDestinationForBottom!!.animate().alpha(0.4f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.4f).start()
                    imgCollepseSheet!!.animate().alpha(0.4f).start()
                    textScheduleTimeDate!!.animate().alpha(0.4f).start()
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.rounded_dialog)
                } else if (slideOffset > 0.2) {
                    llWhereTo!!.alpha = 1f
                    llWhereDestinationForBottom!!.animate().alpha(0.2f).start()
                    llWhereSourceForBottom!!.animate().alpha(0.2f).start()
                    imgCollepseSheet!!.animate().alpha(0.2f).start()
                    textScheduleTimeDate!!.animate().alpha(0.2f).start()
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.rounded_dialog)
                } else if (slideOffset.toDouble() == 0.0) {
                    llWhereTo!!.animate().alpha(1f)
                    rr_whereTOBackground!!.background = getDrawable(R.drawable.rounded_dialog)
                    llWhereDestinationForBottom!!.animate().alpha(0f).start()
                    llWhereSourceForBottom!!.animate().alpha(0f).start()
                    imgCollepseSheet!!.animate().alpha(0f).start()
                    textScheduleTimeDate!!.animate().alpha(0f).start()
                }
            }
        })

        imageViewBackSearch!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (isBackPress) {
                } else {
                    isBackPress = true
                    onBackPressed()
                }
            }
        })

        //aman schedule
        ll_schedule!!.setOnClickListener(View.OnClickListener { v: View? ->
            /*Intent i = new Intent(mContext, AndroidDatabaseManager.class);
            startActivity(i);*/
            if (singleClickScheduleRIde) {
                singleClickScheduleRIde = false
                openScheduleDialog()
            }
        })
        ll_finddriver_scheduleride!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (singleClickScheduleRIde) {
                singleClickScheduleRIde = false
                openScheduleDialogFromFindDriver()
            }
        })

        callHandler()

        ll_instagram!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val uri = Uri.parse(Constants.instagram)
                val likeIng = Intent(Intent.ACTION_VIEW, uri)
                likeIng.setPackage("com.instagram.android")
                try {
                    startActivity(likeIng)
                } catch (e: ActivityNotFoundException) {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(Constants.instagram)
                        )
                    )
                }
            }
        })
        //  ll_twitter= binding.llTwitter;
        ll_facebook!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                openFacebookPage()
            }
        })

        ll_twitter!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                openTwitterProfile()
            }
        })

        llRideCancelledStatus = binding!!.includeFindDriver.relativeFindDriver
        //Ride Cancel
        isRideCancelByUser = intent.getStringExtra("RideCancel")
        if (isRideCancelByUser != null && !isRideCancelByUser.equals("", ignoreCase = true)) {
            openFindADriverScreen("isRideCancelByUser")
            llRideCancelledStatus!!.visibility = View.VISIBLE
            llRideCancelledStatus!!.postDelayed(object : Runnable {
                override fun run() {
                    llRideCancelledStatus!!.visibility = View.GONE
                }
            }, 3000)
        }
    }

    fun openTwitterProfile() {
        val twitterUsername = Constants.twitter
        try {
            // Try opening in Twitter/X app first
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("twitter://user?screen_name=" + twitterUsername)
            )
            mContext.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Twitter app not installed, open in browser
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(twitterUsername))
            mContext.startActivity(intent)
        }
    }

    fun openFacebookPage() {
        val facebookUrl = Constants.facebook_link
        try {
            // Try opening in Facebook app first
            val intent =
                Intent(Intent.ACTION_VIEW, Uri.parse("fb://facewebmodal/f?href=" + facebookUrl))
            mContext.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Facebook app not installed or can't handle intent, open in browser
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(facebookUrl))
            mContext.startActivity(intent)
        }
    }

    fun isAppInstalled(context: Context, packageName: String): Boolean {
        val pm = context.packageManager
        try {
            pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
            return true
        } catch (e: PackageManager.NameNotFoundException) {
            return false
        }
    }


    //aman time
    fun getTimeDiffForMarketing(scheduleDate: String): Long {
        val currentdate = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        val start_date = cdate
        val end_date = scheduleDate

        val sdf = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a")
        try {
            val d1 = sdf.parse(start_date)
            val d2 = sdf.parse(end_date)
            val difference_In_Time = d2!!.time - d1!!.time
            // Calculate time difference in
            // seconds, minutes, hours, years,
            // and days
            (difference_In_Time / (1000 * 60)) % 60
            val difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24
            (difference_In_Time / (1000L * 60 * 60 * 24 * 365))
            (difference_In_Time / (1000 * 60 * 60 * 24)) % 365
            return difference_In_Hours
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return 0
    }

    fun getDayDiffForMarketing(scheduleDate: String): Long {
        val currentdate = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        val start_date = cdate
        val end_date = scheduleDate

        val sdf = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a")
        try {
            val d1 = sdf.parse(start_date)
            val d2 = sdf.parse(end_date)
            val difference_In_Time = d2!!.time - d1!!.time
            // Calculate time difference in
            // seconds, minutes, hours, years,
            // and days
            (difference_In_Time / (1000 * 60)) % 60
            (difference_In_Time / (1000 * 60 * 60)) % 24
            (difference_In_Time / (1000L * 60 * 60 * 24 * 365))
            val difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365
            return difference_In_Days
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return 0
    }

    fun ShowMarketingPopup() {
        val currentdate = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        Preferences.save(mContext, Preferences.KEY_LAST_SYNC_TIME, cdate)

        if (Preferences.get(mContext, Preferences.POPUP_URL) != "" &&
            !Preferences.getBool(this, Preferences.IS_POPUP_DISPLAYED)
        ) {
            Preferences.saveBool(this, Preferences.IS_POPUP_DISPLAYED, false)
            val dialog = Dialog(mContext, android.R.style.Theme_Translucent_NoTitleBar)
            dialog.setContentView(R.layout.popup_from_api)
            //dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            val imagefromAPi = dialog.findViewById<ImageView?>(R.id.iv_image)
            dialog.findViewById<ImageView?>(R.id.imgBack)
            //   RoundedImageView nav_imageProfile = dialog.binding.includeNavHeader.navImageProfile;
            val relativePp = dialog.findViewById<RelativeLayout>(R.id.relativePp)

            //RelativeLayout relative_Popup=dialog.findViewById(R.id.relative_Popup);
            relativePp.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View?) {
                    val url = Preferences.get(mContext, Preferences.GOTO_URL)

                    if (!url.equals("", ignoreCase = true)) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW)
                            intent.data = Uri.parse(url)
                            startActivity(intent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        Handler().postDelayed(object : Runnable {
                            override fun run() {
                                dialog.dismiss()
                            }
                        }, 600)
                    } else {
                        dialog.dismiss()
                    }
                }
            })

            Log.e("POPUP_URL", Preferences.get(mContext, Preferences.POPUP_URL))

            Picasso.get().load(Preferences.get(mContext, Preferences.POPUP_URL)).into(imagefromAPi)
            //   Picasso.get().load(Preferences.get(mContext, Preferences.POPUP_URL)).into(nav_imageProfile);
            dialog.show()
        }
    }

    fun openScheduleDialog() {
        SchedulebottomSheetDialog = BottomSheetDialog(this)
        SchedulebottomSheetDialog!!.setContentView(R.layout.schedule_dialog_layout)
        SchedulebottomSheetDialog!!.setCancelable(false)
        //new Date picker and set 2 hours later time
        val currentdate = Date()
        val calendar = Calendar.getInstance()
        calendar.setTime(currentdate)
        calendar.add(Calendar.HOUR, 2)
        val currentDate = calendar.getTime()
        val singleDateAndTimePicker =
            SchedulebottomSheetDialog!!.findViewById<SingleDateAndTimePicker?>(R.id.single_day_picker)
        singleDateAndTimePicker!!.setCustomLocale(Locale.forLanguageTag("EN"))
        singleDateAndTimePicker.setDefaultDate(currentDate)
        singleDateAndTimePicker.setMinDate(currentDate)


        val changeListener =
            SingleDateAndTimePicker.OnDateChangedListener { displayed: String?, date: Date? ->
                display(date!!)
            }

        singleDateAndTimePicker.addOnDateChangedListener(changeListener)


        buttonScheduleTime =
            SchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.buttonScheduleTime)
        cancelTxtView = SchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.cancelTxtView)
        if (isScheduleON) {
            cancelTxtView!!.text = getString(R.string.set_current_date)
        } else {
            cancelTxtView!!.text = getString(R.string.cancel)
        }

        cancelTxtView!!.setOnClickListener(View.OnClickListener { v: View? ->
            isScheduleON = false
            scheduleDateTime = ""
            scheduleDateTimeFormate = ""
            SchedulebottomSheetDialog!!.dismiss()

            slidingLayoutInital!!.visibility = View.VISIBLE
            txt_newScheduleView!!.visibility = View.VISIBLE
            txt_scheduleTimeView!!.visibility = View.GONE
            singleClickScheduleRIde = true
        })

        buttonScheduleTime!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (!scheduleDateTime.equals("", ignoreCase = true)) {
                try {
                    Log.e("scheduleDateTime===", scheduleDateTime)
                    val outputFormat = "yyyy-MM-dd HH:mm:ss"
                    // Parse input date
                    val inputFormatter = SimpleDateFormat("EEE dd MMM H:mm", Locale.ENGLISH)
                    var date = inputFormatter.parse(scheduleDateTime)
                    // Get the current year
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    // Set the current year to the parsed date
                    val ScheduleCalendar = Calendar.getInstance()
                    ScheduleCalendar.setTime(date)
                    ScheduleCalendar.set(Calendar.YEAR, currentYear)
                    date = ScheduleCalendar.getTime()

                    // Format the date to the desired output format
                    val outputFormatter = SimpleDateFormat(outputFormat, Locale.ENGLISH)
                    val outputDate = outputFormatter.format(date)

                    scheduleDateTimeFormate = outputDate
                    Log.i("Current Date+", scheduleDateTimeFormate)
                } catch (e: ParseException) {
                    e.printStackTrace()
                }
                txt_newScheduleView!!.visibility = View.GONE
                txt_scheduleTimeView!!.visibility = View.VISIBLE
                txt_scheduleTimeView!!.text = scheduleDateTime
                isScheduleON = true
                SchedulebottomSheetDialog!!.dismiss()
                slidingLayoutInital!!.visibility = View.VISIBLE
                singleClickScheduleRIde = true
                getCurretDateAndTimeForRide(scheduleDateTime)

                /* long timeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
                if (timeDifference>=2){
                    txt_newScheduleView.setVisibility(View.GONE);
                    txt_scheduleTimeView.setVisibility(View.VISIBLE);
                    txt_scheduleTimeView.setText(scheduleDateTime);
                    isScheduleON = true;
                    dialogSchedule.dismiss();
                    slidingLayoutInital.setVisibility(View.VISIBLE);
                    long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
                }else{

                }*/

                /* Intent i = new Intent(mContext, ScheduleSearchPickupPlaceActivity.class);
                i.putExtra("ScheduleTime", scheduleDateTime);
                startActivity(i);
                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);*/
            }
        })
        SchedulebottomSheetDialog!!.show()
    }


    fun openScheduleDialogFromFindDriver() {
        SchedulebottomSheetDialog = BottomSheetDialog(this)
        SchedulebottomSheetDialog!!.setContentView(R.layout.schedule_dialog_layout)
        SchedulebottomSheetDialog!!.setCancelable(false)
        SchedulebottomSheetDialog!!.window!!.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
        )
        SchedulebottomSheetDialog!!.getBehavior().isDraggable = false
        SchedulebottomSheetDialog!!.getBehavior().maxHeight = 600 * 3


        //new Date picker and set 2 hours later time
        val currentdate = Date()
        val calendar = Calendar.getInstance()
        calendar.setTime(currentdate)
        calendar.add(Calendar.HOUR, 2)
        val currentDateWith2Hour = calendar.getTime()
        val singleDateAndTimePicker =
            SchedulebottomSheetDialog!!.findViewById<SingleDateAndTimePicker?>(R.id.single_day_picker)
        singleDateAndTimePicker!!.setDefaultDate(currentDateWith2Hour)
        singleDateAndTimePicker.setMinDate(currentDateWith2Hour)
        singleDateAndTimePicker.setCustomLocale(Locale.ENGLISH)
        val changeListener =
            SingleDateAndTimePicker.OnDateChangedListener { displayed: String?, date: Date? ->
                display(date!!)
            }

        singleDateAndTimePicker.addOnDateChangedListener(changeListener)
        buttonScheduleTime =
            SchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.buttonScheduleTime)
        cancelTxtView = SchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.cancelTxtView)
        if (isScheduleON) {
            cancelTxtView!!.text = getString(R.string.set_current_date)
        } else {
            cancelTxtView!!.text = getString(R.string.cancel)
        }

        cancelTxtView!!.setOnClickListener(View.OnClickListener { v: View? ->
            isScheduleON = false
            singleClickScheduleRIde = true
            scheduleDateTime = ""
            scheduleDateTimeFormate = ""
            txt_newScheduleView!!.visibility = View.VISIBLE
            txt_scheduleTimeView!!.visibility = View.GONE
            SchedulebottomSheetDialog!!.dismiss()
            ll_now_findD_schedule!!.visibility = View.VISIBLE
            txtfindDriverScheduleTime!!.visibility = View.GONE
            callApiGetRegionFareFromSchedule()
        })

        buttonScheduleTime!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (!scheduleDateTime.equals("", ignoreCase = true)) {
                try {
                    val outputFormat = "yyyy-MM-dd HH:mm:ss"
                    // Parse input date
                    val inputFormatter = SimpleDateFormat("EEE dd MMM h:mm a", Locale.ENGLISH)
                    var date = inputFormatter.parse(scheduleDateTime)
                    // Get the current year
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    // Set the current year to the parsed date
                    val ScheduleCalendar = Calendar.getInstance()
                    ScheduleCalendar.setTime(date)
                    ScheduleCalendar.set(Calendar.YEAR, currentYear)
                    date = ScheduleCalendar.getTime()

                    // Format the date to the desired output format
                    val outputFormatter = SimpleDateFormat(outputFormat, Locale.ENGLISH)
                    val outputDate = outputFormatter.format(date)

                    scheduleDateTimeFormate = outputDate
                    Log.i("Current Date+", scheduleDateTimeFormate)
                } catch (e: ParseException) {
                    e.printStackTrace()
                }


                ll_now_findD_schedule!!.visibility = View.GONE
                txtfindDriverScheduleTime!!.visibility = View.VISIBLE
                txtfindDriverScheduleTime!!.text = scheduleDateTime
                isScheduleON = true
                SchedulebottomSheetDialog!!.dismiss()
                getCurretDateAndTimeForRide(scheduleDateTime)
                singleClickScheduleRIde = true
                callApiGetRegionFareFromSchedule()

                /* long timeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
                if (timeDifference>=2){
                    txt_newScheduleView.setVisibility(View.GONE);
                    txt_scheduleTimeView.setVisibility(View.VISIBLE);
                    txt_scheduleTimeView.setText(scheduleDateTime);
                    isScheduleON = true;
                    dialogSchedule.dismiss();
                    slidingLayoutInital.setVisibility(View.VISIBLE);
                    long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
                }else{

                }*/

                /* Intent i = new Intent(mContext, ScheduleSearchPickupPlaceActivity.class);
                i.putExtra("ScheduleTime", scheduleDateTime);
                startActivity(i);
                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);*/
            }
        })
        SchedulebottomSheetDialog!!.show()
    }

    //new Schedule aman
    fun ConfirmScheduleDialog(response: Response<ScheduleNewModel?>) {
        RR_Loader!!.visibility = View.GONE
        buttonConfirmSchedule!!.isClickable = true
        buttonConfirmSchedule!!.isEnabled = true
        ConfirmSchedulebottomSheetDialog = BottomSheetDialog(this)
        ConfirmSchedulebottomSheetDialog!!.setContentView(R.layout.confirm_schedule_dialog_layout)
        ConfirmSchedulebottomSheetDialog!!.setCancelable(false)
        val buttonManaegRide =
            ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.buttonManaegRide)
        val ok = ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.ok)
        val txt_scheduleTime =
            ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.txt_scheduleTime)
        val tvPickup2 = ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.tvPickup2)
        val tvDropLoc = ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.tvDropLoc)
        txt_scheduleTime!!.text = scheduleDateTime
        tvPickup2!!.text = response.body()!!.data.pickupLocationAddress
        tvDropLoc!!.text = response.body()!!.data.dropLocationAddress


        ok!!.setOnClickListener(View.OnClickListener { v: View? ->
            ConfirmSchedulebottomSheetDialog!!.dismiss()
            isScheduleON = false
            scheduleDateTime = ""
            scheduleDateTimeFormate = ""
            txt_newScheduleView!!.visibility = View.VISIBLE
            txt_scheduleTimeView!!.visibility = View.GONE
            imgDestinationBack!!.performClick()
        })

        buttonManaegRide!!.setOnClickListener(View.OnClickListener { v: View? ->
            scheduleDateTime = ""
            scheduleDateTimeFormate = ""
            txt_newScheduleView!!.visibility = View.VISIBLE
            txt_scheduleTimeView!!.visibility = View.GONE
            imgDestinationBack!!.performClick()
            ConfirmSchedulebottomSheetDialog!!.dismiss()
            val `in` = Intent(mContext, RideTransactionsActivityNew::class.java)
            `in`.putExtra("type", "2")
            startActivity(`in`)
        })
        ConfirmSchedulebottomSheetDialog!!.show()
    }

    fun gotoOfferFareActivity(mRegionFromFare: Region?) {
        val gson = Gson()
        val selectedRegionData = gson.toJson(mRegionFromFare)

        val i = Intent(mContext, OfferYourFareActivity::class.java)
        i.putExtra("latitude", sourceLatitude)
        i.putExtra("longitude", sourceLongitude)
        i.putExtra("op_drop_latitude", destinationLatitude)
        i.putExtra("op_drop_longitude", destinationLongitude)
        i.putExtra("currency", mCurrency)
        i.putExtra("selectedRegionData", selectedRegionData)
        startActivityForResult(i, 1001)
    }

    fun getCurretDateAndTimeForRide(scheduleDate: String?): Long {
        val currentdate = SimpleDateFormat("yyyy-MM-dd HH:mm a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        val start_date: String = getFormattedCurrentDateTime(cdate)
        val end_date: String = getFormattedDateTime(scheduleDate)
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm")
        try {
            val d1 = sdf.parse(start_date)
            val d2 = sdf.parse(end_date)
            val difference_In_Time = d2!!.time - d1!!.time

            // Calculate time difference in
            // seconds, minutes, hours, years,
            // and days
            (difference_In_Time / (1000 * 60)) % 60

            val difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24

            (difference_In_Time / (1000L * 60 * 60 * 24 * 365))

            (difference_In_Time / (1000 * 60 * 60 * 24)) % 365

            // Print the date difference in
            // years, in days, in hours, in
            // minutes, and in seconds
            return difference_In_Hours
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return 0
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
                if (!r.contains(rawX, rawY)) {
                    //view.clearFocus();
                    Log.e("view KeyboardFocus", "clear")
                    //hideKeyboard(view);
                }
            }

            if (behaviorConfirm!!.getState() == BottomSheetBehavior.STATE_EXPANDED) {
                val outRect = Rect()
                slidingLayoutConfirm!!.getGlobalVisibleRect(outRect)

                if (!outRect.contains(
                        ev.rawX.toInt(),
                        ev.rawY.toInt()
                    )
                ) behaviorConfirm!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    fun hideKeyboard(view: View) {
        val inputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun callHandler() {
        Handler().postDelayed(object : Runnable {
            override fun run() {
                showLocation(false)
                callHandler()
            }
        }, 5000)
    }

    private fun display(date: Date) {
        // Toast.makeText(this, toDisplay, Toast.LENGTH_SHORT).show();

        val sdf = SimpleDateFormat("EEE dd MMM H:mm a", Locale.ENGLISH)
        scheduleDateTime = sdf.format(date)
        //  scheduleDateTime = toDisplay;
    }


    private fun referralDialog(title: String?, description: String?) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_user_changelocation)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val txt_referrelTitle = dialog.findViewById<TextView>(R.id.lblCancelRequest)
        val txt_referrelDesc = dialog.findViewById<TextView>(R.id.tvCancelRequestMessage)
        txt_referrelTitle.text = title
        txt_referrelDesc.text = description

        val btnBack = dialog.findViewById<TextView>(R.id.btnBack)
        btnBack.visibility = View.GONE
        btnBack.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                dialog.dismiss()
            }
        })

        val brnOK = dialog.findViewById<TextView>(R.id.brnOK)

        brnOK.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                dialog.dismiss()
            }
        })

        dialog.show()
    }

    fun backFromSearchToInitial() {
        try {
            setUpTopAndBottomBehaviourPeekHght()
            Handler().postDelayed(object : Runnable {
                override fun run() {
                    llSearchView!!.visibility = View.GONE
                    linearRecentView!!.visibility = View.GONE
                }
            }, 100)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun setUpTopAndBottomBehaviourPeekHght() {
        Handler().postDelayed(object : Runnable {
            override fun run() {
                val totalHght = slidingLayoutInital!!.measuredHeight
                val totalPeekHeight: Int = behaviorInitial!!.peekHeight
                val finalDefaultHgt = totalHght - totalPeekHeight

                val mVal = topBarAnimation!!.measuredHeight - finalDefaultHgt
                val calcualtePerce = ((screenHeight / 100.0f) * 22).toDouble()
                val mValWithPlus = mVal + calcualtePerce
                Log.d("MMMMMM", mValWithPlus.toString() + "")
                topBehaviour!!.setPeekHeight(0)

                behaviorInitial!!.peekHeight = totalPeekHeight

                Handler().postDelayed(object : Runnable {
                    override fun run() {
                        behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                        topBehaviour!!.setState(TopSheetBehavior.STATE_COLLAPSED)
                    }
                }, 100)


                topBarAnimation!!.requestLayout()
            }
        }, 100)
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
        relPromoCodeView!!.visibility = View.GONE

        //checkPromoAppliedStrip();
        isFromDriver = true
        if (isScheduleON) {
            ll_now_findD_schedule!!.visibility = View.GONE
            txtfindDriverScheduleTime!!.visibility = View.VISIBLE
            txtfindDriverScheduleTime!!.text = scheduleDateTime
        } else {
            ll_now_findD_schedule!!.visibility = View.VISIBLE
            txtfindDriverScheduleTime!!.text = ""
            txtfindDriverScheduleTime!!.visibility = View.GONE
        }

        if (Preferences.getInt(mContext, Preferences.KEY_IS_HOURLY_RIDE) == 1) {
            ll_hourly_ride!!.visibility = View.VISIBLE
            tvRideDetail!!.visibility = View.GONE
        } else {
            ll_hourly_ride!!.visibility = View.GONE
            tvRideDetail!!.visibility = View.GONE // Need to be visible
        }


        ll_hourly_back!!.visibility = View.GONE
        ll_finddriver_scheduleride!!.visibility = View.VISIBLE
        regions!!.clear()
        Oldregions!!.clear()
        Secondregions!!.clear()

        if (mDriverList!!.size > 0) {
            for (i in mDriverList!!.indices) {
                if (mDriverList != null && mDriverList!!.get(i)!!.marker != null) {
                    mDriverList!!.get(i)!!.marker.remove()
                }
            }
        }
        mDriverList!!.clear()
        if (isRideCancelByUser != null && !isRideCancelByUser.equals("", ignoreCase = true)) {
        } else {
            mMap!!.clear()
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
            mMap!!.isMyLocationEnabled = false
        }

        if (vehiclesRegionAdapter != null) {
            vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
            vehiclesRegionAdapter!!.notifyDataSetChanged()
        }

        whereToLayout!!.setVisibility(View.GONE)
        menuImgView!!.visibility = View.GONE
        txt_main_heading!!.visibility = View.GONE
        menuImgViewForNoInternet!!.visibility = View.GONE
        relativeFindDriver!!.visibility = View.VISIBLE

        if (isFrom.equals("BOOK_AGAIN", ignoreCase = true)) {
            sourceLatitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDouble()
            sourceLongitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDouble()
            destinationLatitude = intent.getDoubleExtra(
                "dropLatitude",
                Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDouble()
            )
            destinationLongitude = intent.getDoubleExtra(
                "dropLongitude",
                Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDouble()
            )
            Log.e("BOOKAGAIN-sourceLatitude", sourceLatitude.toString() + "")
            Log.e("BOOKAGAIN-sourceLongitude", sourceLongitude.toString() + "")
            Log.e("BOOKAGAIN-destinationLatitude", destinationLatitude.toString() + "")
            Log.e("BOOKAGAIN-destinationLongitude", destinationLongitude.toString() + "")
        } else {
            sourceLatitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDouble()
            sourceLongitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDouble()
            destinationLatitude = Preferences.get(this, Preferences.KEY_DESTINATION_LAT).toDouble()
            destinationLongitude =
                Preferences.get(this, Preferences.KEY_DESTINATION_LONG).toDouble()
        }

        val destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME)
        Preferences.get(this, Preferences.KEY_SOURCE_NAME)
        if (isFrom.equals("HOMEADAPTER", ignoreCase = true)) {
            textViewDestSearchNew!!.text = Preferences.get(
                this,
                Preferences.KEY_DESTINATION_NAME_DISPLAY
            )
        } else {
            textViewDestSearchNew!!.text = destinationName
        }

        if (relativeFindDriver!!.visibility == View.VISIBLE) {
            callApiGetRegionFare()
        }

        setupGoogleMap(800)

        Handler().postDelayed(object : Runnable {
            override fun run() {
                if (relativeFindDriver!!.visibility == View.VISIBLE) {
                    filterPolylineData()
                }
            }
        }, 1500)

        behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
    }

    fun setupCurrentLocationButton() {
        if (whereToLayout!!.visibility == View.VISIBLE) {
            val paramsGoogleImage = google_logo!!.layoutParams as RelativeLayout.LayoutParams
            val updatedBottomMarginGoogle = bottomGoogleLogo

            paramsGoogleImage.setMargins(
                paramsGoogleImage.leftMargin,
                paramsGoogleImage.topMargin,
                paramsGoogleImage.rightMargin,
                updatedBottomMarginGoogle
            )

            google_logo!!.layoutParams = paramsGoogleImage

            val params =
                imgCurrentLocation!!.layoutParams as RelativeLayout.LayoutParams

            params.bottomMargin = bottomCurrentLocation
            imgCurrentLocation!!.layoutParams = params
        } else {
            var marginPect = 5
            if (relPromoCodeView!!.visibility == View.VISIBLE) {
                marginPect = (screenHeight / 100.0f).toInt() * 60
                Log.e("relPromoCodeView1", marginPect.toString() + "")
            } else {
                marginPect = (screenHeight / 100.0f).toInt() * 55
                Log.e("relPromoCodeView2", marginPect.toString() + "")
            }

            val paramsGoogleImage = google_logo!!.layoutParams as RelativeLayout.LayoutParams
            val updatedBottomMarginGoogle = marginPect

            paramsGoogleImage.setMargins(
                paramsGoogleImage.leftMargin,
                paramsGoogleImage.topMargin,
                paramsGoogleImage.rightMargin,
                updatedBottomMarginGoogle
            )

            google_logo!!.layoutParams = paramsGoogleImage
            val params =
                imgCurrentLocation!!.layoutParams as RelativeLayout.LayoutParams

            params.bottomMargin = marginPect
            imgCurrentLocation!!.layoutParams = params
        }
    }

    fun setupGoogleMap(durationMS: Int) {
        var bottom = 30
        val top = (screenHeight / 100.0f).toInt() * 11
        if (relPromoCodeView!!.visibility == View.VISIBLE) {
            bottom = (screenHeight / 100.0f).toInt() * 52
            Log.e("sdfdssdfds1", bottom.toString() + "")
        } else {
            bottom = (screenHeight / 100.0f).toInt() * 40
            Log.e("sdfdssdfds2", bottom.toString() + "")
        }

        val sourceLocation = LatLng(sourceLatitude, sourceLongitude)
        val destinationLocation = LatLng(destinationLatitude, destinationLongitude)

        val builder = LatLngBounds.Builder()
        builder.include(sourceLocation).include(destinationLocation)

        val padding = (screenHeight / 100.0f).toInt() * 11
        if (mMap != null) {
            mMap!!.setPadding(60, top, 60, bottom)
            mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngBounds(builder.build(), padding),
                durationMS,
                null
            )
        }
    }

    private fun filterPolylineData() {
        val gson = Gson()
        val mapSequenceData = Preferences.get(mContext, Preferences.KEY_MAP_SEQUANCE)
        if (!mapSequenceData.equals("", ignoreCase = true)) {
            //  String jsonResponse = "[{\"priorityOrder\": 2,\"mapName\": \"OPENSTREET\",\"info\": {\"URL\": \"https://nominatim.openstreetmap.org/reverse?\",\"paramList\": [\"lat\",\"lon\"]}},{\"priorityOrder\": 1,\"mapName\": \"SELFSERVER\",\"info\": {\"URL\": \"http://maps.in-ride.com:8080/ors/v2/directions/driving-car?\",\"paramList\": [\"start\",\"end\"]}},{\"priorityOrder\": 3,\"mapName\": \"GOOGLE\",\"info\": {\"URL\": \"https://maps.googleapis.com/maps/api/geocode/json?\",\"paramList\": [\"latlng\",\"key\"]}}]";
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority?>?>() {
            }.type
            val mapPolylineList =
                gson.fromJson<ArrayList<MapPriority?>>(mapSequenceData, mapPriorityListType)
            val modify =
                gson.fromJson<ArrayList<MapPriority?>>(mapSequenceData, mapPriorityListType)
            for (i in mapPolylineList.indices) {
                val priorityOrder = mapPolylineList.get(i)!!.priorityOrder
                modify.set(priorityOrder - 1, mapPolylineList.get(i))
            }
            val linePosition = 0

            if (modify.size > 0) {
                val mapName = mapPolylineList.get(0)!!.mapName
                if (mapName.equals("GOOGLE", ignoreCase = true)) {
                    //aman line
                    val google_key = Preferences.get(mContext, Preferences.KEY_GOOGLE_MAP_KEY)
                    val urlTopass = com.inride.client.Utils.Utils.makeURL(
                        google_key,
                        sourceLatitude,
                        sourceLongitude,
                        destinationLatitude,
                        destinationLongitude
                    )
                    callGoogleDirection(urlTopass, linePosition, modify)
                    Log.e("GoogleAPIURL", "-" + urlTopass)
                } else if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                    callApiOpenStreetPolyline(linePosition, modify)
                } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                    //Self_URL
                    val selfServerUrl = mapPolylineList.get(0)!!.info.url
                    val urlTopass = com.inride.client.Utils.Utils.makeURLForSelf(
                        selfServerUrl,
                        sourceLatitude,
                        sourceLongitude,
                        destinationLatitude,
                        destinationLongitude
                    )
                    callSelfDirection(urlTopass, linePosition, modify)
                    Log.e("SelfAPIURL", "-" + urlTopass)
                }
            }
        }
    }

    private fun callPolylineAterFail(linePosition: Int, modify: ArrayList<MapPriority?>) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            println("Position is greater than the list size.")
        } else {
            val mapName = modify.get(updatePosition)!!.mapName
            if (mapName.equals("GOOGLE", ignoreCase = true)) {
                val google_key = Preferences.get(mContext, Preferences.KEY_GOOGLE_MAP_KEY)
                val urlTopass = com.inride.client.Utils.Utils.makeURL(
                    google_key,
                    sourceLatitude,
                    sourceLongitude,
                    destinationLatitude,
                    destinationLongitude
                )
                callGoogleDirection(urlTopass, updatePosition, modify)
                Log.e("GoogleAPIURL", "-" + urlTopass)
            } else if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                callApiOpenStreetPolyline(updatePosition, modify)
            } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                //Self_URL
                val selfServerUrl = modify.get(updatePosition)!!.info.url
                val urlTopass = com.inride.client.Utils.Utils.makeURLForSelf(
                    selfServerUrl,
                    sourceLatitude,
                    sourceLongitude,
                    destinationLatitude,
                    destinationLongitude
                )
                callSelfDirection(urlTopass, updatePosition, modify)
                Log.e("SelfAPIURL", "-" + urlTopass)
            }
        }
    }

    private fun openWhereToBotoomSheet() {
        try {
            no_regionDriver_info_layout!!.visibility = View.GONE
            this@HomeActivity.currentEditFocus = false
            isBottomSheetSlide = true
            behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)
            editTextSearchDestInitial!!.setText("")

            Handler().post(object : Runnable {
                override fun run() {
                    Log.e("AmanRajhans", "llWhereTo")
                    topBehaviour!!.setPeekHeight(topBarAnimation!!.measuredHeight)
                    topBarAnimation!!.requestLayout()
                }
            })
        } catch (e12: Exception) {
            e12.printStackTrace()
        }
    }

    fun whereToInitialScreen() {
        //amnchange
        fromDriver = false
        appliedPromo = 0
        whereToLayout!!.setVisibility(View.VISIBLE)
        menuImgView!!.visibility = View.VISIBLE
        txt_main_heading!!.visibility = View.VISIBLE
        relativeFindDriver!!.visibility = View.GONE
        no_regionDriver_info_layout!!.visibility = View.GONE
        rr_blur_toolbar!!.visibility = View.VISIBLE

        if (pathToDropLocationPolyline != null) {
            pathToDropLocationPolyline!!.remove()
        }
        clearCustomerMarkers()
        mMap!!.clear()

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
        mMap!!.isMyLocationEnabled = true

        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
            currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
            currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
        }
        val currentLocation = LatLng(currentLatitude, currentLongitude)
        mMap!!.moveCamera(CameraUpdateFactory.newLatLng(currentLocation))
        mMap!!.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null)

        /*new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (pathToDropLocationPolyline != null) {
                    pathToDropLocationPolyline.remove();
                }
                mMap.clear();
                clearCustomerMarkers();
                mMap.setMyLocationEnabled(true);

                if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
                    currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                    currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
                }
                LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 14.0f), 800, null);
            }
        },800);*/
    }

    // Open Place Picket Layout
    fun openPlacePicker() {
        showLocation(false)
        whereToLayout!!.setVisibility(View.GONE)
        menuImgView!!.visibility = View.GONE
        txt_main_heading!!.visibility = View.GONE
        llPlacePickerMain!!.visibility = View.VISIBLE

        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
            currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
            currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
        }
        val currentLocation = LatLng(currentLatitude, currentLongitude)
        if (this@HomeActivity.currentEditFocus) {
            mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16f))
            mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f),
                800,
                null
            )
            markerImage!!.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source))
            btnConfirmDestinationOnSetOnMap!!.text = getString(R.string.confirm_location)
            btnConfirmNoRegionOnSetOnMap!!.text = getString(R.string.confirm_location)
        } else {
            mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 18f))
            mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngZoom(currentLocation, 15.0f),
                800,
                null
            )

            markerImage!!.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination))
            btnConfirmDestinationOnSetOnMap!!.text = getString(R.string.confirm_destination)
            btnConfirmNoRegionOnSetOnMap!!.text = getString(R.string.confirm_destination)
        }
    }

    fun setOnMapSourceClick() {
        Log.e("MapPadding", "4")
        mMap!!.setPadding(0, 0, 0, 0)

        if (pathToDropLocationPolyline != null) {
            pathToDropLocationPolyline!!.remove()
        }
        clearCustomerMarkers()
        isFromMarkerClick = false
        imgCurrentLocation!!.visibility = View.GONE
        google_logo!!.visibility = View.GONE
        rr_blur_toolbar!!.visibility = View.GONE
        manageState = ApiResponseFlags.OPEN_PLACE_SOURCE
        // Open Set on Map click on source

        Utils.hideKeyboard(this@HomeActivity)
        this@HomeActivity.currentEditFocus = true
        openPlacePicker()
    }

    fun setOnMapDestinationClick() {
        Log.e("MapPadding", "5")
        mMap!!.setPadding(0, 0, 0, 0)


        if (pathToDropLocationPolyline != null) {
            pathToDropLocationPolyline!!.remove()
        }
        clearCustomerMarkers()
        isFromMarkerClick = false
        //drawerLayout.setFitsSystemWindows(false);
        imgCurrentLocation!!.visibility = View.GONE
        google_logo!!.visibility = View.GONE
        rr_blur_toolbar!!.visibility = View.GONE
        manageState = ApiResponseFlags.OPEN_PLACE_DEST // Open Set on Map click on destination
        Utils.hideKeyboard(this@HomeActivity)
        this@HomeActivity.currentEditFocus = false
        openPlacePicker()
    }




    private fun setMarkerBounce(marker: Marker) {
        val handler = Handler()
        val startTime = SystemClock.uptimeMillis()
        val duration: Long = 2000
        val interpolator: Interpolator = BounceInterpolator()
        handler.post(object : Runnable {
            override fun run() {
                val elapsed = SystemClock.uptimeMillis() - startTime
                val t = max(1 - interpolator.getInterpolation(elapsed.toFloat() / duration), 0f)
                marker.setAnchor(0.5f, 1.0f + t)

                if (t > 0.0) {
                    handler.postDelayed(this, 16)
                } else {
                    setMarkerBounce(marker)
                }
            }
        })
    }

    var findDriverETATimer: Timer? = null
    var findDriverETATimerTaskETA: TimerTask? = null

    fun findDriverETATimerStart() {
        //  cancelFindDriverETATime();
        try {
            findDriverETATimer = Timer()
            findDriverETATimerTaskETA = object : TimerTask() {
                override fun run() {
                    try {
                        if (rideTime == "") {
                            runOnUiThread(object : Runnable {
                                override fun run() {
                                    callApiWhereToDriverLookUpLoop()
                                }
                            })
                        } else {
                            if (llPlacePickerMain!!.visibility != View.VISIBLE) {
                                callGetDriverLookUpLoop()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            findDriverETATimer!!.scheduleAtFixedRate(findDriverETATimerTaskETA, 10000, 10000)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelFindDriverETATime() {
        try {
            if (findDriverETATimerTaskETA != null) {
                findDriverETATimerTaskETA!!.cancel()
                findDriverETATimerTaskETA = null
            }
            if (findDriverETATimer != null) {
                findDriverETATimer!!.cancel()
                findDriverETATimer!!.purge()
                findDriverETATimer = null
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        cancelDriveStatusETATime()
    }


    private fun addCarMarkerAndGet(latLng: LatLng): Marker? {
        val var10000 = BitmapDescriptorFactory.fromBitmap(getCarBitmap(this as Context))
        Intrinsics.checkNotNullExpressionValue(
            var10000,
            "BitmapDescriptorFactory.…Utils.getCarBitmap(this))"
        )
        val bitmapDescriptor = var10000
        val var3 = this.mMap
        if (var3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("googleMap")
        }

        return var3!!.addMarker(
            (MarkerOptions()).position(latLng).flat(true).icon(bitmapDescriptor)
        )
    }

    private fun updateBusLocation(
        type: String?,
        pastLatLng: LatLng,
        newLatLng: LatLng,
        marker: Marker
    ) {
        tvLogs!!.append("Type---" + type)
        val dist = FloatArray(1)
        Location.distanceBetween(
            pastLatLng.latitude,
            pastLatLng.longitude,
            newLatLng.latitude,
            newLatLng.longitude,
            dist
        )
        if ((dist[0] < 50)) {
            return
        }
        Log.d("MAPS", "Distance" + dist[0])
        val valueAnimator = carAnimator()
        valueAnimator.addUpdateListener((object : AnimatorUpdateListener {
            override fun onAnimationUpdate(va: ValueAnimator) {
                if (newLatLng != null && pastLatLng != null) {
                    val multiplier = va.animatedFraction
                    val nextLocation = LatLng(
                        multiplier.toDouble() * newLatLng.latitude + (1 - multiplier) * pastLatLng.latitude,
                        multiplier * newLatLng.longitude + (1 - multiplier) * pastLatLng.longitude
                    )
                    marker.position = nextLocation
                    val rotation = ZoomIcon.getRotation(pastLatLng, nextLocation)
                    if (!rotation.isNaN()) {
                        marker.rotation = rotation
                    }
                    marker.setAnchor(0.5f, 0.5f)
                    marker.showInfoWindow()
                }
            }
        }) as AnimatorUpdateListener)
        valueAnimator.start()
    }


    fun setProfileData() {
        val userName = Preferences.get(this@HomeActivity, Preferences.USER_NAME)
        val userImage = Preferences.get(this@HomeActivity, Preferences.USER_IMAGE)
        val userRating = Preferences.get(this@HomeActivity, Preferences.USER_RATING)

        if (!TextUtils.isEmpty(userName)) {
            if (txt_TextUserName != null) {
                txt_TextUserName!!.visibility = View.VISIBLE
                txt_TextUserName!!.text = userName
            }
        } else {
            txt_TextUserName!!.visibility = View.GONE
        }

        // Update rating in nav header
        val txtRating = binding?.includeNavHeader?.txtUserRating
        if (!userRating.isNullOrEmpty() && userRating != "0.0") {
            txtRating?.text = userRating
        } else {
            txtRating?.text = "0.0"
        }

        if (!"".equals(userImage, ignoreCase = true) && userImage != null) {
            Picasso.get()
                .load(userImage)
                .error(R.drawable.ic_driver)
                .placeholder(R.drawable.ic_driver)
                .into(RIUserImage)
        } else {
            RIUserImage!!.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_driver))
        }
    }


    override fun onResume() {
        super.onResume()

        // Hide keyboard and clear EditText focus when returning from any sub-activity
        // Using post{} to ensure this runs AFTER the view hierarchy is fully laid out,
        // otherwise the keyboard can reappear after onResume completes
        window.decorView.post {
            val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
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
        Log.e("testestest", type)
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE))
                params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE))
                HomeUtil().putDefaultParams(params)
                Log.i("CallFetchAddeess-Req", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.fetchUserAddressNew(params)
                resultCall.enqueue(object : Callback<FetchAddress?> {
                    override fun onResponse(
                        call: Call<FetchAddress?>,
                        response: Response<FetchAddress?>
                    ) {
                        try {
                            Log.i("CallFetchAddeess-Res", "" + response.body().toString())
                            if (response.body()!!.flag == 401 || response.body()!!
                                    .flag == 101
                            ) {
                                logoutUser()
                            } else {
                                if (response.body()!!.flag == 200) {
                                    val timeStampFormat = SimpleDateFormat("dd/MM/yyyy")
                                    val myDate = Date()
                                    val currentDate = timeStampFormat.format(myDate)
                                    Preferences.save(
                                        mContext,
                                        Preferences.KEY_LAST_SYNC_DATE,
                                        currentDate
                                    )
                                    Log.d("rajuuuuu", currentDate)


                                    // Clear home tab list
                                    homeTabListModel!!.clear()
                                    Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, "")
                                    setupRecentLocationOnHome(
                                        response.body()!!.data.savedAddress,
                                        response.body()!!.data.recent
                                    )
                                } else if (response.body()!!.flag == 401) {
                                    logoutUser()
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                                ) {
                                    if (!isDialodShow) {
                                        somethingWentWrongDialog()
                                    }
                                } else {
                                    callHomeTabList()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<FetchAddress?>, t: Throwable) {
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun setupRecentLocationOnHome(
        mSavedAddress: MutableList<SavedAddress?>,
        mRecentUsed: MutableList<Recent?>
    ) {
        ArrayList<Datum?>()

        if (mSavedAddress.size > 0) {
            val mSavedAddressModel = Datum()
            mSavedAddressModel.typeId = -2
            mSavedAddressModel.typeName = getString(R.string.saved)
            val mHomeList = ArrayList<List?>()

            for (i in mSavedAddress.indices) {
                val mList = List()
                mList.addressDes = mSavedAddress.get(i)!!.instr
                mList.addressName = mSavedAddress.get(i)!!.addr
                mList.latitude = mSavedAddress.get(i)!!.lat
                mList.longitude = mSavedAddress.get(i)!!.lng
                mList.addressID = mSavedAddress.get(i)!!.id
                mList.favorite = true
                mHomeList.add(mList)
            }
            mSavedAddressModel.list = mHomeList
            homeTabListModel!!.add(0, mSavedAddressModel)
        }

        if (mRecentUsed.size > 0) {
            val recentSearchModel = Datum()
            recentSearchModel.typeId = -1
            recentSearchModel.typeName = getString(R.string.recent)

            val mHomeList = ArrayList<List?>()
            for (i in mRecentUsed.indices) {
                val mList = List()
                mList.addressDes = mRecentUsed.get(i)!!.instr
                mList.addressName = mRecentUsed.get(i)!!.addr
                mList.latitude = mRecentUsed.get(i)!!.lat
                mList.longitude = mRecentUsed.get(i)!!.lng
                mList.addressID = mRecentUsed.get(i)!!.id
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
        shimmer_view_home!!.startShimmer()
        shimmer_view_home!!.visibility = View.VISIBLE
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE))
                params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE))
                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.callHomeTabList(params)
                resultCall.enqueue(object : Callback<HomeTabListModel?> {
                    override fun onResponse(
                        call: Call<HomeTabListModel?>,
                        response: Response<HomeTabListModel?>
                    ) {
                        try {
                            if (response.code() == 401 || response.code() == 401) {
                                logoutUser()
                            } else {
                                if (response.body()!!.flag == 200) {
                                    // Add home tab list
                                    shimmer_view_home!!.stopShimmer()
                                    shimmer_view_home!!.visibility = View.GONE
                                    homeTabListModel!!.addAll(response.body()!!.data)

                                    if (homeTabListModel != null && homeTabListModel!!.size > 0) {
                                        for (i in homeTabListModel!!.indices) {
                                            val mHomeTabInside =
                                                homeTabListModel!!.get(i)!!.list
                                            val mTabList = List()
                                            mTabList.addressName = getString(R.string.current_location)
                                            mTabList.addressDes = "Set your current location"
                                            mHomeTabInside.add(0, mTabList)

                                            val mTabList1 = List()
                                            mTabList1.addressName = "Set On Map"
                                            mTabList1.addressDes = "Set location on map"
                                            mHomeTabInside.add(1, mTabList1)

                                            //                                            for (int j=0;j<homeTabListModel.get(i).getList().size();j++){
//                                                homeTabListModel.get(i).setList(homeTabListModel.get(i).getList());
//                                            }
                                        }
                                    }
                                    val gson = GsonBuilder().create()
                                    val myJson = gson.toJson(homeTabListModel)
                                    Preferences.save(
                                        mContext,
                                        Preferences.KEY_HOME_TAB_LIST,
                                        myJson
                                    )

                                    // tabLayout.setupWithViewPager(viewPager);
                                    viewPagerAdapter = ViewPager2Adapter(
                                        mContext,
                                        supportFragmentManager,
                                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                                        homeTabListModel!!.size,
                                        homeTabListModel,
                                        "1",
                                        lifecycle
                                    )

                                    for (i in 0..<viewPagerAdapter!!.itemCount) {
                                        tabLayout!!.addTab(
                                            tabLayout!!.newTab()
                                                .setText(homeTabListModel!!.get(i)!!.typeName)
                                        )
                                    }

                                    tabLayout!!.setTabGravity(TabLayout.GRAVITY_FILL)
                                    viewPager!!.setAdapter(viewPagerAdapter)

                                    viewPagerAdapterInside = ViewPager2Adapter(
                                        mContext,
                                        supportFragmentManager,
                                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                                        homeTabListModel!!.size,
                                        homeTabListModel,
                                        "2",
                                        lifecycle
                                    )

                                    for (i in 0..<viewPagerAdapterInside!!.itemCount) {
                                        tabsInside!!.addTab(
                                            tabsInside!!.newTab()
                                                .setText(homeTabListModel!!.get(i)!!.typeName)
                                        )
                                    }
                                    tabsInside!!.setTabGravity(TabLayout.GRAVITY_FILL)
                                    viewPagerInside!!.setAdapter(viewPagerAdapterInside)
                                } else if (response.body()!!.flag == 401) {
                                    logoutUser()
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                                ) {
                                    if (!isDialodShow) {
                                        somethingWentWrongDialog()
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<HomeTabListModel?>, t: Throwable) {
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun callGetSetting() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE))
                params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE))
                HomeUtil().putDefaultParams(params)
                Log.i("callGetSetting-params", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.getSetting(params)
                resultCall.enqueue(object : Callback<SettingResponse?> {
                    override fun onResponse(
                        call: Call<SettingResponse?>,
                        response: Response<SettingResponse?>
                    ) {
                        try {
                            if (response.body()!!.flag == 200) {
                                val gson2 = Gson()
                                if (Preferences.get(mContext, Preferences.ENCRYPTION_URLS)
                                        .contains("get_settings")
                                ) {
                                    val decryptedData =
                                        EncryptionUtils.decrypt(response.body()!!.encryptData)
                                    val settingResponse =
                                        gson2.fromJson<Data?>(decryptedData, Data::class.java)
                                    Log.e("EVIPP===", decryptedData + "")
                                    //decryptedDataGetCurrentUserStatus(mDataResponse);
                                    response.body()!!.data = settingResponse
                                }


                                Preferences.save(
                                    mContext,
                                    Preferences.KEY_GOOGLE_MAP_KEY,
                                    response.body()!!.data.mapKey
                                )


                                val g_son = GsonBuilder().create()
                                val myJson = g_son.toJson(response.body())
                                Log.i("RegionCarResponse", "" + myJson)
                                //amanmenu
                                newMenu.clear()
                                mUserMenu = response.body()!!.data.sideMenus
                                regionImages = response.body()!!.data.regionImages

                                Log.i("RegionCarResponse", "" + mUserMenu!!.size + "")

                                var last_message: String? = ""
                                var un_read_message_count = ""
                                if (response.body()!!.data.last_message != null) {
                                    last_message = response.body()!!.data.last_message
                                }
                                if (response.body()!!.data
                                        .un_read_message_count != null
                                ) {
                                    un_read_message_count =
                                        response.body()!!.data.un_read_message_count
                                }

                                Preferences.save(mContext, Preferences.LAST_MESSAGE, last_message)


                                if (mUserMenu != null && mUserMenu!!.size > 0) {
                                    for (i in mUserMenu!!.indices) {
                                        val menuTag = mUserMenu!!.get(i)!!.tag
                                        if (menuTag != "call_support") {
                                            newMenu.add(mUserMenu!!.get(i))
                                        }
                                        newMenu.get(i)!!.setNotificationShow(false)
                                        if (menuTag == "tickets") {
                                            if (!un_read_message_count.equals(
                                                    "",
                                                    ignoreCase = true
                                                ) && !un_read_message_count.equals(
                                                    "0",
                                                    ignoreCase = true
                                                )
                                            ) {
                                                newMenu.get(i)!!.setNotificationShow(true)
                                            }
                                        }
                                    }
                                    val menuListAdapter =
                                        MenuListAdapter(newMenu, mContext, drawerLayout)
                                    recyclerMenuList!!.setAdapter(menuListAdapter)
                                }
                                Preferences.save(
                                    mContext,
                                    Preferences.CURRENCY,
                                    response.body()!!.data.cityData.currency
                                )
                                Preferences.save(
                                    mContext,
                                    Preferences.SharingUrl,
                                    response.body()!!.data.sharingUrl
                                )

                                val gson = Gson()
                                val bidMessage =
                                    gson.toJson(response.body()!!.data.biddingText)
                                Preferences.save(mContext, Preferences.BID_MESAGE, bidMessage)
                                val cancellationReason =
                                    gson.toJson(response.body()!!.data.cancellation)
                                Preferences.save(
                                    mContext,
                                    Preferences.CANCELATION_REASON,
                                    cancellationReason
                                )


                                regionHourlyRate = response.body()!!.data
                                    .cityHourlyRateList as ArrayList<CityHourlyRate?>?
                                val gsonList = GsonBuilder().create()
                                val hourlyRateList = gsonList.toJson(
                                    response.body()!!.data.cityHourlyRateList
                                )
                                Preferences.save(mContext, Preferences.HOURLY_LIST, hourlyRateList)


                                if (response.body()!!.data.cityData != null) {
                                    Preferences.save(
                                        mContext,
                                        Preferences.CusetomerSupportNumber,
                                        response.body()!!.data.cityData
                                            .customer_support_number
                                    )
                                    Preferences.save(
                                        mContext,
                                        Preferences.Support_Chat,
                                        response.body()!!.data.cityData
                                            .whatApp_chat_number
                                    )
                                    try {
                                        val jObj = JSONObject(
                                            response.body()!!.data.cityData
                                                .social_links
                                        )
                                        val support_email = jObj.getString("support_email")
                                        Preferences.save(
                                            mContext,
                                            Preferences.Support_Email,
                                            support_email
                                        )
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            } else if (response.body()!!
                                    .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body()!!
                                    .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                com.inride.client.Utils.Utils.logoutUser(
                                    mContext,
                                    this@HomeActivity
                                )
                            } else if (response.body()!!
                                    .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                            ) {
                                if (!isDialodShow) {
                                    somethingWentWrongDialog()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<SettingResponse?>, t: Throwable) {
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun callGoogleMapAutoCompleteApi(searchKey: String?, sourceType: String?) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                val langugage = Preferences.get(this, Preferences.KEY_LANGUAGE)
                val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                val apiInterface =
                    ApiClient.getGoogleMapClient().create<ApiInterface>(ApiInterface::class.java)

                val location = lat + "," + longt
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())

                val resultCall = apiInterface.getAutoCompleteApi(
                    searchKey,
                    location,
                    "100",
                    langugage,
                    googleMapKey,
                    local
                )
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val g_son = GsonBuilder().create()
                            val myJson = g_son.toJson(mObj.toString())
                            Log.i("SearchResponse", "" + myJson)
                            val placesAutocompleteResponse =
                                GsonBuilder().create().fromJson<PlacesAutocompleteResponse>(
                                    mObj.toString(),
                                    PlacesAutocompleteResponse::class.java
                                )

                            val googleMapAutocompleteAdapter = GoogleMapAutocompleteAdapter(
                                mContext,
                                placesAutocompleteResponse.predictions as ArrayList<Prediction?>?,
                                sourceType
                            )
                            recyclerAutoCompleteSearch!!.setAdapter(googleMapAutocompleteAdapter)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()

                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }

                        // Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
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
            editTextSearchInitial!!.setText(source)

            Log.e("", "3")
            editTextSearchDestInitial!!.requestFocus()
        } else {
            editTextSearchDestInitial!!.setText(source)
            Utils.hideKeyboard(this@HomeActivity)
            //       behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        Log.e("resultCode", resultCode.toString() + "==" + requestCode)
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
            editTextSearchInitial!!.setText(fullAddress)
            editTextSearchDestInitial!!.requestFocus()
        } else if (resultCode != 0 && requestCode == 1001) {
            tvNoRegionTitle!!.text = data!!.getStringExtra("msg")
            llNoRegionFound!!.visibility = View.VISIBLE
            llNoRegionFound!!.postDelayed(object : Runnable {
                override fun run() {
                    llNoRegionFound!!.visibility = View.GONE
                }
            }, 3000)
        } else if (resultCode != 0 && requestCode == 1011) {
            paymentPrereference = data!!.getStringExtra("paymentPreference")
            Preferences.save(mContext, Preferences.KEY_PAYMENT_PREFERENCE, paymentPrereference)
            if (paymentPrereference == "1") {
                textViewPaymentModeValueConfirm!!.text = getString(R.string.cash_payment)
            } else {
                textViewPaymentModeValueConfirm!!.text = getString(R.string.wallet_payment)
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
        if (relativeFindDriver!!.visibility == View.VISIBLE) {
            isFromDriver = false
            clearCustomerMarkers()

            rideTime = ""
            rideDistance = ""
            // For avoiding double car image for single location
            if (mDriverList != null && mDriverList!!.size > 0) {
                mDriverList!!.clear()
            }

            whereToInitialScreen()
            behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString() + "")
            Preferences.save(
                mContext,
                Preferences.KEY_SOURCE_LONG,
                currentLongitude.toString() + ""
            )
            //callCurrentLocation();
            //callCurrentLocationFromSelfServer();
            filterReverseGeoCodeData(false, false)
        } else {
            isBackButtonPress = true
            Handler().postDelayed(object : Runnable {
                override fun run() {
                    isBackPress = false
                    isBackButtonPress = false
                }
            }, 300)
            Utils.hideKeyboard(this@HomeActivity)
            editTextSearchDestInitial!!.clearFocus()

            if (llPlacePickerMain!!.visibility == View.VISIBLE) {
                imgCurrentLocation!!.visibility = View.GONE
                google_logo!!.visibility = View.GONE

                val padding = (screenHeight / 100.0f).toInt() * 40
                mMap!!.setPadding(0, 0, 0, padding)
            } else {
                imgCurrentLocation!!.visibility = View.VISIBLE
                google_logo!!.visibility = View.VISIBLE
            }

            Log.e("editTextSearchDestInitial3 KeyboardFocus", "clear")
            if (behaviorInitial!!.getState() == BottomSheetBehavior.STATE_EXPANDED || topBehaviour!!.state == TopSheetBehavior.STATE_EXPANDED) {
                backFromSearchToInitial()
            } else {
                super.onBackPressed()
            }
        }
    }


    private fun filterReverseGeoCodeData(fromOnResume: Boolean, isFromSetOnMap: Boolean) {
        if (isFromSetOnMap) {
            shimmer_view_dialog!!.visibility = View.VISIBLE
        }
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(mContext, Preferences.KEY_Reverse_SEQUANCE)
        if (!geoCodeSequenceData.equals("", ignoreCase = true)) {
            val reversePriorityListType = object : TypeToken<ArrayList<ReverseApiPriority?>?>() {
            }.type
            // ArrayList<ReverseApiPriority> mapPolylineList = gson.fromJson(geoCodeSequenceData, reversePriorityListType);
            val modify = gson.fromJson<ArrayList<ReverseApiPriority?>>(
                geoCodeSequenceData,
                reversePriorityListType
            )

            val linePosition = 0
            if (modify.size > 0) {
                val mapName = modify.get(0)!!.mapName
                if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                    Log.e("GeoCodeAPI", "OPENSTREET")
                    callApiOpenStreetGeoCode(linePosition, fromOnResume, modify, isFromSetOnMap)
                } else if (mapName.equals("GOOGLE", ignoreCase = true)) {
                    Log.e("GeoCodeAPI", "GoogleAPI-Home")
                    callGoogleGeoCodeApi(linePosition, fromOnResume, modify, isFromSetOnMap)
                } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                    callApiOpenStreetGeoCodeSelfServer(
                        linePosition,
                        fromOnResume,
                        modify,
                        isFromSetOnMap
                    )
                    Log.e("GeoCodeAPI", "SELFAPI")
                }
            }
        }
    }

    private fun callGoogleGeoCodeApi(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                var lat = ""
                var longt = ""
                if (isFromSetOnMap) {
                    lat = selectedLatSetOnMap.toString()
                    longt = selectedLongSetOnMap.toString()
                } else {
                    lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                    longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                }

                val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                val apiInterface =
                    ApiClient.getGoogleMapClient().create<ApiInterface>(ApiInterface::class.java)

                val location = lat + "," + longt
                LocaleHelper.getLanguage(MyApplication.getInstance())

                val resultCall = apiInterface.GeoCodeApi(location, googleMapKey)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val jsonArrayResult = mObj.getJSONArray("results")
                            if (jsonArrayResult.length() > 0) {
                                val jsonObject = jsonArrayResult.getJSONObject(0)

                                if (isFromResume) {
                                    val splitName = jsonObject.getString("formatted_address")
                                    Preferences.save(
                                        mContext,
                                        Preferences.KEY_CURRENT_LOCATION,
                                        splitName
                                    )
                                    Preferences.save(
                                        mContext,
                                        Preferences.KEY_SOURCE_NAME,
                                        jsonObject.getString("formatted_address")
                                    )
                                } else {
                                    if (isFromSetOnMap) {
                                        val splitName = jsonObject.getString("formatted_address")

                                        shimmer_view_dialog!!.visibility = View.GONE
                                        llDataFounOnSetOnMap!!.visibility = View.VISIBLE
                                        llNoLocationOnSetOnMap!!.visibility = View.GONE
                                        if (this@HomeActivity.currentEditFocus) {
                                            markerImage!!.setImageDrawable(
                                                getResources().getDrawable(
                                                    R.drawable.ic_setmap_source
                                                )
                                            )
                                            tvPlaceNameOnSetOnMap!!.text = mContext.getString(R.string.conf_pickup_loc)
                                            tvPlaceAddressOnSetOnMapText!!.text = mContext.getString(
                                                R.string.pick_uploc
                                            )
                                            selectedPlaceSetOnMap = splitName
                                            Preferences.save(
                                                mContext,
                                                Preferences.KEY_SOURCE_NAME,
                                                splitName
                                            )
                                        } else {
                                            markerImage!!.setImageDrawable(
                                                getResources().getDrawable(
                                                    R.drawable.ic_setmap_destination
                                                )
                                            )
                                            tvPlaceNameOnSetOnMap!!.text = mContext.getString(R.string.cnf_drop)
                                            tvPlaceAddressOnSetOnMapText!!.text = mContext.getString(
                                                R.string.destination
                                            )
                                            selectedPlaceSetOnMap = splitName
                                            Preferences.save(
                                                mContext,
                                                Preferences.KEY_DESTINATION_NAME,
                                                splitName
                                            )
                                        }
                                    } else {
                                        val splitName = jsonObject.getString("formatted_address")
                                        Preferences.save(
                                            mContext,
                                            Preferences.KEY_CURRENT_LOCATION,
                                            splitName
                                        )
                                        editTextSearchInitial!!.setText(getString(R.string.current_location))
                                        editTextSearchDestInitial!!.requestFocus()
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
            }
        }
    }

    private fun callApiOpenStreetGeoCode(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                var lat = ""
                var longt = ""
                if (isFromSetOnMap) {
                    lat = selectedLatSetOnMap.toString()
                    longt = selectedLongSetOnMap.toString()
                } else {
                    lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                    longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                }
                val apiInterface =
                    ApiClient.getOpenStreetClient().create<ApiInterface>(ApiInterface::class.java)
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())

                val resultCall = apiInterface.geoCodeNew("json", lat, longt, local)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())

                            Log.e("DISPLAYNAME===", mObj.getString("display_name"))

                            if (isFromResume) {
                                val splitName = mObj.getString("display_name")
                                Preferences.save(
                                    mContext,
                                    Preferences.KEY_CURRENT_LOCATION,
                                    splitName
                                )
                                Preferences.save(
                                    mContext,
                                    Preferences.KEY_SOURCE_NAME,
                                    mObj.getString("display_name")
                                )
                            } else {
                                if (isFromSetOnMap) {
                                    val splitName = mObj.getString("display_name")

                                    shimmer_view_dialog!!.visibility = View.GONE
                                    llDataFounOnSetOnMap!!.visibility = View.VISIBLE
                                    llNoLocationOnSetOnMap!!.visibility = View.GONE

                                    if (this@HomeActivity.currentEditFocus) {
                                        markerImage!!.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source))
                                        tvPlaceNameOnSetOnMap!!.text = splitName
                                        tvPlaceAddressOnSetOnMapText!!.text = mContext.getString(R.string.pick_uploc)
                                        selectedPlaceSetOnMap = splitName
                                        Preferences.save(
                                            mContext,
                                            Preferences.KEY_SOURCE_NAME,
                                            splitName
                                        )


                                        Preferences.save(
                                            mContext,
                                            Preferences.KEY_SOURCE_NAME_SHORT,
                                            ""
                                        )
                                        // Short Name
                                        val nameOnly = mObj.getString("name")
                                        var suburbOrNeighbour = ""
                                        val addressObj =
                                            mObj.optJSONObject("address") // get nested address
                                        if (addressObj != null) {
                                            var road = addressObj.optString("road", "")
                                            val neighbourhood =
                                                addressObj.optString("neighbourhood", "")
                                            val suburb = addressObj.optString("suburb", "")
                                            val state = addressObj.optString("state", "")

                                            // Example usage
                                            Log.d("LOCATION", "Road: " + road)
                                            Log.d("LOCATION", "Suburb: " + suburb)
                                            Log.d("LOCATION", "neighbourhood: " + neighbourhood)
                                            Log.d("LOCATION", "State: " + state)

                                            if (road.equals("", ignoreCase = true)) {
                                                road = nameOnly
                                            }

                                            if (suburb.equals("", ignoreCase = true)) {
                                                suburbOrNeighbour = neighbourhood
                                            } else if (neighbourhood.equals(
                                                    "",
                                                    ignoreCase = true
                                                )
                                            ) {
                                                suburbOrNeighbour = suburb
                                            }

                                            if (suburbOrNeighbour.equals("", ignoreCase = true)) {
                                                Preferences.save(
                                                    mContext,
                                                    Preferences.KEY_SOURCE_NAME_SHORT,
                                                    splitName
                                                )
                                            } else {
                                                val locationSummary =
                                                    road + ", " + suburbOrNeighbour + ", " + state
                                                Preferences.save(
                                                    mContext,
                                                    Preferences.KEY_SOURCE_NAME_SHORT,
                                                    locationSummary
                                                )
                                            }
                                        } else {
                                            Log.e("LOCATION", "No address object in response")
                                            Preferences.save(
                                                mContext,
                                                Preferences.KEY_SOURCE_NAME_SHORT,
                                                splitName
                                            )
                                        }
                                    } else {
                                        markerImage!!.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination))
                                        tvPlaceNameOnSetOnMap!!.text = splitName
                                        tvPlaceAddressOnSetOnMapText!!.text = mContext.getString(R.string.destination)
                                        selectedPlaceSetOnMap = splitName
                                        textViewDestSearchNew!!.text = splitName
                                        Preferences.save(
                                            mContext,
                                            Preferences.KEY_DESTINATION_NAME,
                                            splitName
                                        )

                                        Preferences.save(
                                            mContext,
                                            Preferences.KEY_DESTINATION_NAME_SHORT,
                                            ""
                                        )
                                        // Short Name
                                        val nameOnly = mObj.getString("name")
                                        var suburbOrNeighbour = ""
                                        val addressObj =
                                            mObj.optJSONObject("address") // get nested address
                                        if (addressObj != null) {
                                            var road = addressObj.optString("road", "")
                                            val neighbourhood =
                                                addressObj.optString("neighbourhood", "")
                                            val suburb = addressObj.optString("suburb", "")
                                            val state = addressObj.optString("state", "")

                                            // Example usage
                                            Log.d("LOCATION", "Road: " + road)
                                            Log.d("LOCATION", "Suburb: " + suburb)
                                            Log.d("LOCATION", "neighbourhood: " + neighbourhood)
                                            Log.d("LOCATION", "State: " + state)

                                            if (road.equals("", ignoreCase = true)) {
                                                road = nameOnly
                                            }

                                            if (suburb.equals("", ignoreCase = true)) {
                                                suburbOrNeighbour = neighbourhood
                                            } else if (neighbourhood.equals(
                                                    "",
                                                    ignoreCase = true
                                                )
                                            ) {
                                                suburbOrNeighbour = suburb
                                            }

                                            if (suburbOrNeighbour.equals("", ignoreCase = true)) {
                                                Preferences.save(
                                                    mContext,
                                                    Preferences.KEY_DESTINATION_NAME_SHORT,
                                                    splitName
                                                )
                                            } else {
                                                val locationSummary =
                                                    road + ", " + suburbOrNeighbour + ", " + state
                                                Preferences.save(
                                                    mContext,
                                                    Preferences.KEY_DESTINATION_NAME_SHORT,
                                                    locationSummary
                                                )
                                            }
                                        } else {
                                            Log.e("LOCATION", "No address object in response")
                                            Preferences.save(
                                                mContext,
                                                Preferences.KEY_DESTINATION_NAME_SHORT,
                                                splitName
                                            )
                                        }
                                    }
                                } else {
                                    val splitName = mObj.getString("display_name")
                                    Preferences.save(
                                        mContext,
                                        Preferences.KEY_CURRENT_LOCATION,
                                        splitName
                                    )
                                    editTextSearchInitial!!.setText(getString(R.string.current_location))
                                    editTextSearchDestInitial!!.requestFocus()
                                }
                            }

                            // callApiFindDriver();
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                })
            } catch (e: Exception) {
                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                e.printStackTrace()
            }
        }
    }

    private fun callGeoCodeAterFail(
        linePosition: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            println("Position is greater than the list size.")
        } else {
            val mapName = modify.get(updatePosition)!!.mapName
            if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                Log.e("GeoCodeAPI", "OPENSTREET")
                callApiOpenStreetGeoCode(updatePosition, isFromResume, modify, isFromSetOnMap)
            } else if (mapName.equals("GOOGLE", ignoreCase = true)) {
                Log.e("GeoCodeAPI", "GoogleAPI-Home2")
                callGoogleGeoCodeApi(linePosition, isFromResume, modify, isFromSetOnMap)
            } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                callApiOpenStreetGeoCodeSelfServer(
                    updatePosition,
                    isFromResume,
                    modify,
                    isFromSetOnMap
                )
                Log.e("GeoCodeAPI", "SELFAPI")
            }
        }
    }

    private fun callApiOpenStreetGeoCodeSelfServer(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())
                val apiInterface =
                    ApiClient.getOpenStreetClient().create<ApiInterface>(ApiInterface::class.java)

                val urlForSelf =
                    "http://157.175.112.169/nominatim/reverse.php?lat=" + lat + "&lon=" + longt + "&zoom=18&format=jsonv2&accept-language=" + local
                val resultCall = apiInterface.getGoogleDirection(urlForSelf)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            if (mObj.has("error")) {
                                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                            } else {
                                if (isFromResume) {
                                    val splitName = mObj.getString("display_name")
                                    Preferences.save(
                                        mContext,
                                        Preferences.KEY_CURRENT_LOCATION,
                                        splitName
                                    )
                                    Preferences.save(
                                        mContext,
                                        Preferences.KEY_SOURCE_NAME,
                                        mObj.getString("display_name")
                                    )
                                } else {
                                    if (isFromSetOnMap) {
                                        val splitName = mObj.getString("display_name")

                                        shimmer_view_dialog!!.visibility = View.GONE
                                        llDataFounOnSetOnMap!!.visibility = View.VISIBLE
                                        llNoLocationOnSetOnMap!!.visibility = View.GONE
                                        if (this@HomeActivity.currentEditFocus) {
                                            markerImage!!.setImageDrawable(
                                                getResources().getDrawable(
                                                    R.drawable.ic_setmap_source
                                                )
                                            )
                                            tvPlaceNameOnSetOnMap!!.text = splitName
                                            tvPlaceAddressOnSetOnMapText!!.text = mContext.getString(
                                                R.string.pick_uploc
                                            )
                                            selectedPlaceSetOnMap = splitName
                                            Preferences.save(
                                                mContext,
                                                Preferences.KEY_SOURCE_NAME,
                                                splitName
                                            )
                                        } else {
                                            markerImage!!.setImageDrawable(
                                                getResources().getDrawable(
                                                    R.drawable.ic_setmap_destination
                                                )
                                            )
                                            tvPlaceNameOnSetOnMap!!.text = splitName
                                            tvPlaceAddressOnSetOnMapText!!.text = mContext.getString(
                                                R.string.destination
                                            )
                                            selectedPlaceSetOnMap = splitName
                                            Preferences.save(
                                                mContext,
                                                Preferences.KEY_DESTINATION_NAME,
                                                splitName
                                            )
                                            textViewDestSearchNew!!.text = splitName
                                        }
                                    } else {
                                        val splitName = mObj.getString("display_name")
                                        Preferences.save(
                                            mContext,
                                            Preferences.KEY_CURRENT_LOCATION,
                                            splitName
                                        )
                                        editTextSearchInitial!!.setText(getString(R.string.current_location))
                                        editTextSearchDestInitial!!.requestFocus()
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                })
            } catch (e: Exception) {
                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                e.printStackTrace()
            }
        }
    }

    private fun callCurrentLocation() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                val apiInterface =
                    ApiClient.getOpenStreetClient().create<ApiInterface>(ApiInterface::class.java)
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())

                val resultCall = apiInterface.geoCodeNew("json", lat, longt, local)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val splitName: Array<String?> =
                                mObj.getString("display_name").split(",".toRegex())
                                    .dropLastWhile { it.isEmpty() }.toTypedArray()
                            Preferences.save(
                                mContext,
                                Preferences.KEY_CURRENT_LOCATION,
                                splitName!![0]
                            )
                            editTextSearchInitial!!.setText(getString(R.string.current_location))
                            editTextSearchDestInitial!!.requestFocus()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun callCurrentLocationFromSelfServer() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val urlForSelf = "http://157.175.112.169/nominatim/reverse.php?lat=" + lat +
                        "&lon=" + longt + "&zoom=18&format=jsonv2&accept-language=" + local
                val resultCall = apiInterface.getGoogleDirection(urlForSelf)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val splitName: Array<String?> =
                                mObj.getString("display_name").split(",".toRegex())
                                    .dropLastWhile { it.isEmpty() }.toTypedArray()
                            Preferences.save(
                                mContext,
                                Preferences.KEY_CURRENT_LOCATION,
                                splitName!![0]
                            )
                            editTextSearchInitial!!.setText(getString(R.string.current_location))
                            editTextSearchDestInitial!!.requestFocus()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun showLocation(isApiCall: Boolean) {
        if (ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        fusedLocationClient!!.lastLocation
            .addOnSuccessListener(this, OnSuccessListener { location: Location? ->
                if (location != null) {
                    if (location.longitude != 0.0) {
                        Preferences.save(
                            this,
                            Preferences.KEY_LATITUDE,
                            location.latitude.toString()
                        )
                        Preferences.save(
                            this,
                            Preferences.KEY_LONGITUDE,
                            location.longitude.toString()
                        )
                        if (isApiCall) {
                            //callCurrentLocation();
                            //callCurrentLocationFromSelfServer();
                            filterReverseGeoCodeData(false, false)
                        }

                        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                            currentLatitude =
                                Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                            currentLongitude =
                                Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
                        }
                        LatLng(currentLatitude, currentLongitude)

                        clearCurrentLocationMarker()

                        // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
                    } else {
                        Toast.makeText(
                            mContext,
                            "Unable to fetch your location",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
                    if (locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        if (ActivityCompat.checkSelfPermission(
                                this,
                                permission.ACCESS_FINE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                                this,
                                permission.ACCESS_COARSE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            return@OnSuccessListener
                        }
                        locationManager!!.requestSingleUpdate(criteria, this, null)
                    } else if (locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        locationManager!!.requestSingleUpdate(criteria, this, null)
                    } else {
                        Toast.makeText(this, "Please enable GPS", Toast.LENGTH_SHORT).show()
                        startActivityForResult(
                            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
                            155
                        )
                    }
                }
            })
    }

    fun showCurrentLocationAndCenter() {
        if (ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        fusedLocationClient!!.lastLocation
            .addOnSuccessListener(this, OnSuccessListener { location: Location? ->
                if (location != null) {
                    if (location.longitude != 0.0) {
                        currentLatitude = location.latitude
                        currentLongitude = location.longitude
                        Preferences.save(
                            this,
                            Preferences.KEY_LATITUDE,
                            location.latitude.toString()
                        )
                        Preferences.save(
                            this,
                            Preferences.KEY_LONGITUDE,
                            location.longitude.toString()
                        )

                        val currentLocation = LatLng(currentLatitude, currentLongitude)
                        mMap!!.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(
                                currentLocation,
                                16.0f
                            ), 900, null
                        )
                        //mapFragment.getMapAsync(this);
                    } else {
                        Toast.makeText(
                            mContext,
                            "Unable to fetch your location",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
                    if (locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        if (ActivityCompat.checkSelfPermission(
                                this,
                                permission.ACCESS_FINE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                                this,
                                permission.ACCESS_COARSE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            return@OnSuccessListener
                        }
                        locationManager!!.requestSingleUpdate(criteria, this, null)
                    } else if (locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        locationManager!!.requestSingleUpdate(criteria, this, null)
                    } else {
                        Toast.makeText(this, "Please enable GPS", Toast.LENGTH_SHORT).show()
                        startActivityForResult(
                            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
                            155
                        )
                    }
                }
            })
    }

    override fun onLocationChanged(location: Location) {
        Log.e("--", "lll" + location.latitude)
        if (location != null) {
            Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
            Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
            //mapFragment.getMapAsync(this);
            //callCurrentLocation();
            // callCurrentLocationFromSelfServer();
            filterReverseGeoCodeData(false, false)

            if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
                currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
                currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
            }
            LatLng(currentLatitude, currentLongitude)

            clearCurrentLocationMarker()

            // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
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
    }

    override fun onDrawerOpened(drawerView: View) {
        window.navigationBarColor = Color.WHITE
    }

    override fun onDrawerClosed(drawerView: View) {
        //getWindow().setNavigationBarColor(Color.GREEN);
    }

    override fun onDrawerStateChanged(newState: Int) {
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

    private fun displayNotification(context: Context, title: String?, message: String?) {
        Log.v("SHUBHAMmessage111", "Inn" + MyApplication.appMinimized)

        try {
            val `when` = System.currentTimeMillis()

            val notificationManager = GCMIntentService.getNotificationManager(
                this,
                NotificationConstant.NOTIF_CHANNEL_DEFAULT
            )

            val notificationIntent: Intent?
            if (Preferences.get(mContext, Preferences.ACCESS_TOKEN) != "") {
                notificationIntent = Intent()
            } else {
                notificationIntent = Intent(mContext, ChooseLoginActivityNew::class.java)
            }
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                mContext,
                0,
                notificationIntent,
                PendingIntent.FLAG_IMMUTABLE
            )
            val builder =
                NotificationCompat.Builder(mContext, NotificationConstant.NOTIF_CHANNEL_DEFAULT)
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
            Log.v("SHUBHAMmessage111", "Inn" + MyApplication.appMinimized)
            if (MyApplication.appMinimized) {
                if (notificationManager != null) {
                    Log.v("SHUBHAMmessage111", "20902090")
                    notificationManager.notify(2090, notification)
                }
            } else {
                Log.v("SHUBHAMmessage1110", "Inn" + MyApplication.appActivity)

                if (MyApplication.appActivity == "com.inride.client.activity.ArrvingDriverActivity") {
                } else {
                    Log.v("SHUBHAMmessage2222", "Inn")
                    if (notificationManager != null) {
                        notificationManager.notify(101, notification)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: CustomerRequestSocket) {
        Log.e("DheerajJi-HomeSocket", "" + data.getMessage())
        try {
            val jObj = JSONObject(data.getMessage())
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 21) {
                val title = jObj.optString("title", getResources().getString(R.string.app_name))
                val message1 = jObj.optString("message", "")
                displayNotification(mContext, title, message1)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
            shimmer_view_home!!.visibility = View.GONE

            if (viewPagerAdapter == null) {
                viewPagerAdapter = ViewPager2Adapter(
                    mContext, supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    homeTabListModel!!.size, homeTabListModel, "1", lifecycle
                )

                for (i in 0..<viewPagerAdapter!!.itemCount) {
                    tabLayout!!.addTab(
                        tabLayout!!.newTab().setText(homeTabListModel!!.get(i)!!.typeName)
                    )
                }
                tabLayout!!.setTabGravity(TabLayout.GRAVITY_FILL)
                viewPager!!.setAdapter(viewPagerAdapter)
                if (homeTabListModel!!.size > 0) {
                    viewPager!!.setOffscreenPageLimit(homeTabListModel!!.size)
                }
            } else {
                viewPager!!.isSaveFromParentEnabled = false
                viewPagerAdapter = null
                tabLayout!!.removeAllTabs()

                viewPagerAdapter = ViewPager2Adapter(
                    mContext, supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    homeTabListModel!!.size, homeTabListModel, "1", lifecycle
                )


                for (i in 0..<viewPagerAdapter!!.itemCount) {
                    tabLayout!!.addTab(
                        tabLayout!!.newTab().setText(homeTabListModel!!.get(i)!!.typeName)
                    )
                }
                viewPager!!.setAdapter(viewPagerAdapter)
                viewPager!!.setOffscreenPageLimit(homeTabListModel!!.size)
            }


            if (viewPagerAdapterInside == null) {
                viewPagerAdapterInside = ViewPager2Adapter(
                    mContext, supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    homeTabListModel!!.size, homeTabListModel, "2", lifecycle
                )

                for (i in 0..<viewPagerAdapterInside!!.itemCount) {
                    tabsInside!!.addTab(
                        tabsInside!!.newTab().setText(homeTabListModel!!.get(i)!!.typeName)
                    )
                }
                tabsInside!!.setTabGravity(TabLayout.GRAVITY_FILL)
                viewPagerInside!!.setAdapter(viewPagerAdapterInside)
                viewPagerInside!!.setOffscreenPageLimit(homeTabListModel!!.size)
            } else {
                viewPagerInside!!.isSaveFromParentEnabled = false
                viewPagerAdapterInside = null
                tabsInside!!.removeAllTabs()

                viewPagerAdapterInside = ViewPager2Adapter(
                    mContext, supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    homeTabListModel!!.size, homeTabListModel, "2", lifecycle
                )


                for (i in 0..<viewPagerAdapterInside!!.itemCount) {
                    tabsInside!!.addTab(
                        tabsInside!!.newTab().setText(homeTabListModel!!.get(i)!!.typeName)
                    )
                }
                viewPagerInside!!.setAdapter(viewPagerAdapterInside)
                viewPagerInside!!.setOffscreenPageLimit(homeTabListModel!!.size)
            }
        }
    }


    /** ////// ************** Find a Driver ******************////////////// */
    private fun callApiOpenStreetPolyline(linePosition: Int, modify: ArrayList<MapPriority?>) {
        Log.e("callApiOpenStreetPolyline", "callApiOpenStreetPolyline")
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.getOpenStreetPolylineClient()
                    .create<ApiInterface>(ApiInterface::class.java)
                LocaleHelper.getLanguage(MyApplication.getInstance())
                Log.e("ForPolyLine", "Open street")
                val resultCall = apiInterface.createPolyLine(
                    sourceLongitude.toString() + "", sourceLatitude.toString() + "",
                    destinationLongitude.toString() + "", destinationLatitude.toString() + "",
                    "false", "polyline", "true"
                )
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            if (isFromDriver) {
                                if (!isToLong) {
                                    if (response.code() == 400) {
                                        val mObj = JSONObject(response.errorBody()!!.string())
                                        if (mObj.getString("code") == "NoRoute") {
                                            // BottomSheetNoRegionDialog bottomSheetNoRegionDialog = new BottomSheetNoRegionDialog(mContext, HomeActivity.this);
                                            // bottomSheetNoRegionDialog.setCancelable(false);
                                            //  bottomSheetNoRegionDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
                                        } else {
                                            Toast.makeText(
                                                mContext,
                                                response.errorBody()!!.string(),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        //for polyline
                                        callPolylineAterFail(linePosition, modify)
                                    } else {
                                        val mObj = JSONObject(response.body().toString())
                                        if (mObj.getString("code") == "NoRoute") {
                                            Toast.makeText(
                                                mContext,
                                                mObj.getString("message"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            //for polyline
                                            callPolylineAterFail(linePosition, modify)
                                        } else {
                                            val mArray = mObj.getJSONArray("routes")
                                            mArray.getJSONObject(0)

                                            val mLatLongListForPolyline =
                                                com.inride.client.Utils.Utils.getLatLngListFromOSM(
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

                                                            pathToDropLocationPolylineOptions!!.color(
                                                                ContextCompat.getColor(
                                                                    mContext,
                                                                    R.color.dark_blue
                                                                )
                                                            )
                                                                .geodesic(true).zIndex(0f)

                                                            pathToDropLocationPolylineOptions!!.width(
                                                                10f
                                                            )

                                                            for (z in mLatLongListForPolyline.indices) {
                                                                pathToDropLocationPolylineOptions!!.add(
                                                                    mLatLongListForPolyline.get(z)!!
                                                                )
                                                            }

                                                            if (pathToDropLocationPolyline != null) {
                                                                pathToDropLocationPolyline!!.remove()
                                                            }
                                                            pathToDropLocationPolyline =
                                                                mMap!!.addPolyline(
                                                                    pathToDropLocationPolylineOptions!!
                                                                )

                                                            builder = LatLngBounds.Builder()
                                                            builder!!.include(
                                                                mLatLongListForPolyline.get(0)!!
                                                            ).include(
                                                                mLatLongListForPolyline.get(
                                                                    mLatLongListForPolyline.size - 1
                                                                )!!
                                                            )

                                                            setupGoogleMap(800)
                                                        } catch (e: Exception) {
                                                            callPolylineAterFail(
                                                                linePosition,
                                                                modify
                                                            )
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                })
                                            } else {
                                                //for polyline
                                                callPolylineAterFail(linePosition, modify)
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            //for polyline
                            callPolylineAterFail(linePosition, modify)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        callPolylineAterFail(linePosition, modify)
                        if (t.message!!.lowercase(Locale.getDefault())
                                .contains("failed to connect")
                        ) {
                            Toast.makeText(
                                mContext,
                                getString(R.string.some_error_occured),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                mContext,
                                getString(R.string.we_are_unable_to_process_your_request),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                callPolylineAterFail(linePosition, modify)
            }
        }
    }

    private fun callSelfDirection(
        url: String?,
        linePosition: Int,
        modify: ArrayList<MapPriority?>
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.getGoogleDirection(url)
                Log.e("ForPolyLine", "Self Server")

                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val gsons = Gson()
                            val successResponses = gsons.toJson(response.body())
                            Log.e("SelfServer", successResponses)
                            if (isFromDriver) {
                                if (!isToLong) {
                                    if (response.code() == 400) {
                                        //for polyline
                                        callPolylineAterFail(linePosition, modify)
                                    } else if (response.code() == 200) {
                                        try {
                                            val jsonObject = JSONObject(response.body().toString())
                                            if (jsonObject.has("features")) {
                                                val featuresArray =
                                                    jsonObject.getJSONArray("features")
                                                if (featuresArray.length() > 0) {
                                                    val mLatLongListForPolyline =
                                                        com.inride.client.Utils.Utils.extractLatLngFromSelfServer(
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

                                                                    pathToDropLocationPolylineOptions!!.color(
                                                                        ContextCompat.getColor(
                                                                            mContext,
                                                                            R.color.dark_blue
                                                                        )
                                                                    )
                                                                        .geodesic(true).zIndex(0f)

                                                                    pathToDropLocationPolylineOptions!!.width(
                                                                        10f
                                                                    )

                                                                    for (z in mLatLongListForPolyline.indices) {
                                                                        pathToDropLocationPolylineOptions!!.add(
                                                                            mLatLongListForPolyline.get(
                                                                                z
                                                                            )!!
                                                                        )
                                                                    }

                                                                    if (pathToDropLocationPolyline != null) {
                                                                        pathToDropLocationPolyline!!.remove()
                                                                    }
                                                                    pathToDropLocationPolyline =
                                                                        mMap!!.addPolyline(
                                                                            pathToDropLocationPolylineOptions!!
                                                                        )

                                                                    builder = LatLngBounds.Builder()
                                                                    builder!!.include(
                                                                        mLatLongListForPolyline.get(
                                                                            0
                                                                        )!!
                                                                    ).include(
                                                                        mLatLongListForPolyline.get(
                                                                            mLatLongListForPolyline.size - 1
                                                                        )!!
                                                                    )

                                                                    setupGoogleMap(800)
                                                                } catch (e: Exception) {
                                                                    e.printStackTrace()
                                                                }
                                                            }
                                                        })
                                                    } else {
                                                        //for polyline
                                                        callPolylineAterFail(linePosition, modify)
                                                    }
                                                } else {
                                                    //for polyline
                                                    callPolylineAterFail(linePosition, modify)
                                                }
                                            } else {
                                                //for polyline
                                                callPolylineAterFail(linePosition, modify)
                                            }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                            //for polyline
                                            callPolylineAterFail(linePosition, modify)
                                        }
                                    } else {
                                        //for polyline
                                        callPolylineAterFail(linePosition, modify)
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            //for polyline
                            callPolylineAterFail(linePosition, modify)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        Log.e("Fail_poliline", "Fail")
                        callPolylineAterFail(linePosition, modify)
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("Fail_poliline", "Fail")
                callPolylineAterFail(linePosition, modify)
            }
        }
    }

    private fun callGoogleDirection(
        url: String?,
        linePosition: Int,
        modify: ArrayList<MapPriority?>
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                Log.e("ForPolyLine", "Google")
                val resultCall = apiInterface.getGoogleDirection(url)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            if (isFromDriver) {
                                if (!isToLong) {
                                    if (response.code() == 400) {
                                        val mObj = JSONObject(response.errorBody()!!.string())
                                        if (mObj.getString("code") == "NoRoute") {
                                            // BottomSheetNoRegionDialog bottomSheetNoRegionDialog = new BottomSheetNoRegionDialog(mContext, HomeActivity.this);
                                            // bottomSheetNoRegionDialog.setCancelable(false);
                                            //  bottomSheetNoRegionDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
                                        } else {
                                            Toast.makeText(
                                                mContext,
                                                response.errorBody()!!.string(),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        //for polyline
                                        callPolylineAterFail(linePosition, modify)
                                    } else {
                                        try {
                                            // Tranform the string into a json object
                                            val json = JSONObject(response.body().toString())
                                            val routeArray = json.getJSONArray("routes")
                                            if (routeArray.length() > 0) {
                                                val routes = routeArray.getJSONObject(0)

                                                val overviewPolylines = routes
                                                    .getJSONObject("overview_polyline")
                                                val encodedString =
                                                    overviewPolylines.getString("points")
                                                // List<LatLng> list = decodePoly(encodedString);
                                                val mLatLongListForPolyline =
                                                    com.inride.client.Utils.Utils.decodePoly(
                                                        encodedString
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

                                                                pathToDropLocationPolylineOptions!!.color(
                                                                    ContextCompat.getColor(
                                                                        mContext,
                                                                        R.color.dark_blue
                                                                    )
                                                                )
                                                                    .geodesic(true).zIndex(0f)

                                                                pathToDropLocationPolylineOptions!!.width(
                                                                    10f
                                                                )

                                                                for (z in mLatLongListForPolyline.indices) {
                                                                    pathToDropLocationPolylineOptions!!.add(
                                                                        mLatLongListForPolyline.get(
                                                                            z
                                                                        )!!
                                                                    )
                                                                }

                                                                if (pathToDropLocationPolyline != null) {
                                                                    pathToDropLocationPolyline!!.remove()
                                                                }
                                                                pathToDropLocationPolyline =
                                                                    mMap!!.addPolyline(
                                                                        pathToDropLocationPolylineOptions!!
                                                                    )

                                                                builder = LatLngBounds.Builder()
                                                                builder!!.include(
                                                                    mLatLongListForPolyline.get(0)!!
                                                                ).include(
                                                                    mLatLongListForPolyline.get(
                                                                        mLatLongListForPolyline.size - 1
                                                                    )!!
                                                                )

                                                                setupGoogleMap(800)
                                                            } catch (e: Exception) {
                                                                e.printStackTrace()
                                                                //for polyline
                                                                callPolylineAterFail(
                                                                    linePosition,
                                                                    modify
                                                                )
                                                            }
                                                        }
                                                    })
                                                } else {
                                                    //for polyline
                                                    callPolylineAterFail(linePosition, modify)
                                                }
                                            } else {
                                                callPolylineAterFail(linePosition, modify)
                                            }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                            //for polyline
                                            callPolylineAterFail(linePosition, modify)
                                        }
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callPolylineAterFail(linePosition, modify)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        //for polyline
                        callPolylineAterFail(linePosition, modify)
                    }
                })
            } catch (e: Exception) {
                callPolylineAterFail(linePosition, modify)
            }
        }
    }


    private fun showCurvedPolyline(p1: LatLng, p2: LatLng, k: Double) {
        //Calculate distance and heading between two points
        val d = SphericalUtil.computeDistanceBetween(p1, p2)
        val h = SphericalUtil.computeHeading(p1, p2)

        //Midpoint position
        val p = SphericalUtil.computeOffset(p1, d * 0.5, h)

        //Apply some mathematics to calculate position of the circle center
        val x = (1 - k * k) * d * 0.5 / (2 * k)
        val r = (1 + k * k) * d * 0.5 / (2 * k)

        val c = SphericalUtil.computeOffset(p, x, h + 90.0)

        //Polyline options
        val options = PolylineOptions()
        val pattern = Arrays.asList<PatternItem?>(Dash(1f), Gap(0f))

        //Calculate heading between circle center and two points
        val h1 = SphericalUtil.computeHeading(c, p1)
        val h2 = SphericalUtil.computeHeading(c, p2)

        //Calculate positions of points on circle border and add them to polyline options
        val numpoints = 100
        val step = (h2 - h1) / numpoints

        for (i in 0..<numpoints) {
            val pi = SphericalUtil.computeOffset(c, r, h1 + i * step)
            options.add(pi)
        }
        mMap!!.clear()
        //Draw polyline
        addCustomerPointNoneA(mMap!!, p1)
        addCustomerPointNoneB(mMap!!, p2)
        val builder = LatLngBounds.Builder()
        builder.include(p1).include(p2)
        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
        //  Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
        val bottom = 650
        Log.e("MapPadding", "8")
        mMap!!.setPadding(150, 150, 150, bottom)


        Log.e("Google-Animater", "11")
        mMap!!.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null)
        mMap!!.addPolyline(
            options.width(10f).color(getColor(R.color.dark_blue)).geodesic(false).pattern(pattern)
        )
        //aman poly
    }

    fun ConvertInUtc(dateTime: String): String {
        val inputDateString = dateTime
        // Define input and output date formats
        val inputDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
        val outputDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)
        outputDateFormat.timeZone = TimeZone.getTimeZone("UTC") // Set output timezone to UTC

        try {
            // Parse input string to Date
            val date = inputDateFormat.parse(inputDateString)

            // Format date to output format
            val outputDateString = outputDateFormat.format(date)

            println("Input Date: " + inputDateString)
            println("Output Date: " + outputDateString)
            return outputDateString
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return ""
    }


    private fun callScheduleRideApi(vehiclesRegionAdapter: VehiclesRegionAdapter) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                RR_Loader!!.visibility = View.VISIBLE
                buttonConfirmSchedule!!.isClickable = false
                buttonConfirmSchedule!!.isEnabled = false
                Log.i("scheduleDateTime", "" + scheduleDateTimeFormate)

                val utcScheduleDateTime = ConvertInUtc(scheduleDateTimeFormate)
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("latitude", sourceLatitude.toString() + "")
                params.put("op_drop_latitude", destinationLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME)
                )
                params.put("promo_to_apply", "-1")
                params.put("pickup_time", utcScheduleDateTime)
                params.put("op_drop_longitude", destinationLongitude.toString() + "")
                params.put("longitude", sourceLongitude.toString() + "")
                params.put(
                    "region_id",
                    vehiclesRegionAdapter.selectedRegion.regionId.toString() + ""
                )
                params.put("preferred_payment_mode", "1")
                params.put(
                    "ride_distance",
                    "" + vehiclesRegionAdapter.selectedRegion.rideDistance
                )
                params.put(
                    "vehicle_type",
                    "" + vehiclesRegionAdapter.selectedRegion.vehicleType
                )
                params.put("fare", "" + vehiclesRegionAdapter.selectedRegion.fare)

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-ScheduleRide", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.scheduleNewRide(params)
                resultCall.enqueue(object : Callback<ScheduleNewModel?> {
                    override fun onResponse(
                        call: Call<ScheduleNewModel?>,
                        response: Response<ScheduleNewModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        Log.i("INsretSchedule-Response", "" + selectedRegionData)
                        if (response.body()!!.flag == 143) {
                            isScheduleON = false
                            ConfirmScheduleDialog(response)
                        } else if (response.body()!!.flag == 103) {
                            errorDialog("Fail", response.body()!!.error)
                        } else if (response.body()!!
                                .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            response.body()!!
                                .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            com.inride.client.Utils.Utils.logoutUser(mContext, this@HomeActivity)
                            cancelFindDriverETATime()
                        } else if (response.body()!!
                                .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                        ) {
                            RR_Loader!!.visibility = View.GONE
                            buttonConfirmSchedule!!.isClickable = true
                            buttonConfirmSchedule!!.isEnabled = true

                            if (!isDialodShow) {
                                somethingWentWrongDialog()
                            }
                        } else {
                            RR_Loader!!.visibility = View.GONE
                            buttonConfirmSchedule!!.isClickable = true
                            buttonConfirmSchedule!!.isEnabled = true
                            if (!isDialodShow) {
                                somethingWentWrongDialog()
                            }
                        }
                    }

                    override fun onFailure(call: Call<ScheduleNewModel?>, t: Throwable) {
                        RR_Loader!!.visibility = View.GONE
                        buttonConfirmSchedule!!.isClickable = true
                        buttonConfirmSchedule!!.isEnabled = true
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                e.printStackTrace()
            }
        }
    }

    private fun callApiWhereToNearMe() {
        Log.w("IMRAN", "callApiWhereToNearMeaa")
        mMap!!.clear()
        clearCustomerMarkers()

        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("ride_distance", "0")
                params.put("latitude", currentLatitude.toString() + "")
                params.put("op_drop_latitude", currentLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME)
                )
                params.put("promo_to_apply", "-1")
                params.put("ride_time", "0")
                params.put("requestType", "SEARCH")
                params.put("op_drop_longitude", currentLongitude.toString() + "")
                params.put("longitude", currentLongitude.toString() + "")

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-callApiWhereToNearMe", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.getRegionFare(params)
                resultCall.enqueue(object : Callback<RegionFareModel?> {
                    override fun onResponse(
                        call: Call<RegionFareModel?>,
                        response: Response<RegionFareModel?>
                    ) {
                        if (!isFromDriver) {
                            try {
                                if (response.body()!!.flag == 200) {
                                    val zoomLevel = mMap!!.cameraPosition.zoom.toInt()
                                    if (response.body()!!.cashback != null) {
                                        if (response.body()!!.cashback.title != null) {
                                            swipe_layout!!.visibility = View.VISIBLE
                                            llCashBack!!.visibility = View.VISIBLE

                                            val params =
                                                imgCurrentLocation!!.layoutParams as RelativeLayout.LayoutParams
                                            val updatedBottomMargin = params.bottomMargin + 200

                                            params.setMargins(
                                                params.leftMargin,
                                                params.topMargin,
                                                params.rightMargin,
                                                updatedBottomMargin
                                            )

                                            imgCurrentLocation!!.layoutParams = params

                                            val paramsGoogleImage =
                                                google_logo!!.layoutParams as RelativeLayout.LayoutParams
                                            val updatedBottomMarginGoogle =
                                                paramsGoogleImage.bottomMargin + 250

                                            paramsGoogleImage.setMargins(
                                                paramsGoogleImage.leftMargin,
                                                paramsGoogleImage.topMargin,
                                                paramsGoogleImage.rightMargin,
                                                updatedBottomMarginGoogle
                                            )


                                            google_logo!!.layoutParams = paramsGoogleImage


                                            txt_cashbackTitle!!.text = response.body()!!.cashback.title
                                            txt_description!!.text = response.body()!!.cashback.subDesc

                                            if (response.body()!!.cashback
                                                    .cashbackeyList.size > 0
                                            ) {
                                                for (i in response.body()!!.cashback
                                                    .cashbackeyList.indices) {
                                                    if (response.body()!!.cashback
                                                            .cashbackeyList.get(i)
                                                            .key == "Ride Left"
                                                    ) {
                                                        txt_ride_left!!.text = response.body()!!.cashback
                                                            .cashbackeyList.get(i)
                                                            .values
                                                    }
                                                }
                                            }
                                        } else {
                                            swipe_layout!!.visibility = View.GONE
                                            llCashBack!!.visibility = View.GONE
                                            txt_cashbackTitle!!.text = ""
                                            txt_description!!.text = ""
                                            txt_ride_left!!.text = ""
                                        }
                                    } else {
                                        Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip1")

                                        checkPromoAppliedStrip()
                                        swipe_layout!!.visibility = View.GONE
                                        llCashBack!!.visibility = View.GONE
                                        txt_cashbackTitle!!.text = ""
                                        txt_description!!.text = ""
                                        txt_ride_left!!.text = ""
                                    }


                                    if (mDriverList != null && mDriverList!!.size == 0) {
                                        val mDriverListTemp =
                                            response.body()!!.drivers as ArrayList<Driver?>
                                        for (i in mDriverListTemp.indices) {
                                            if (mDriverListTemp.get(i)!!
                                                    .vehicleType === mDriverListTemp.get(0)!!
                                                    .vehicleType
                                            ) {
                                                mDriverList!!.add(mDriverListTemp.get(i))
                                                mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                                                    LatLng(
                                                        response.body()!!.drivers.get(i)
                                                            .latitude,
                                                        response.body()!!.drivers.get(i)
                                                            .longitude
                                                    )
                                                )
                                                ZoomIcon.setIconAsPerZoomLevelCategory(
                                                    "2",
                                                    mContext,
                                                    zoomLevel,
                                                    mDriverList!!.get(i),
                                                    null,
                                                    null
                                                )
                                            }
                                        }
                                    } else {
                                        Log.e("callApiFindDriverNearMe", "" + mDriverList!!.size)
                                        for (i in mDriverList!!.indices) {
                                            for (j in response.body()!!.drivers.indices) {
                                                if (mDriverList!!.get(i)!!
                                                        .driverId == response.body()!!
                                                        .drivers.get(j).driverId
                                                ) {
                                                    //Log.e("CarMoveee","chall");
                                                    pastLatLngRide = LatLng(
                                                        mDriverList!!.get(i)!!.latitude,
                                                        mDriverList!!.get(i)!!.longitude
                                                    )

                                                    val sdf = SimpleDateFormat(
                                                        "HH:mm:ss",
                                                        Locale.getDefault()
                                                    )
                                                    val currentDateandTime = sdf.format(Date())

                                                    //append the new text to the bottom of the TextView
                                                    tvLogs!!.append(
                                                        currentDateandTime + " ~ pastLatLng = " + mDriverList!!.get(
                                                            i
                                                        )!!.latitude + "," +
                                                                mDriverList!!.get(i)!!
                                                                    .longitude + "\n**********************\n"
                                                    )


                                                    newLatLngRide = LatLng(
                                                        response.body()!!.drivers.get(j)
                                                            .latitude,
                                                        response.body()!!.drivers.get(j)
                                                            .longitude
                                                    )
                                                    updateBusLocation(
                                                        "3",
                                                        pastLatLngRide!!,
                                                        newLatLngRide!!,
                                                        mDriverList!!.get(i)!!.marker
                                                    )
                                                    mDriverList!!.get(i)!!.latitude = response.body()!!.drivers.get(j)
                                                        .latitude
                                                    mDriverList!!.get(i)!!.longitude = response.body()!!.drivers.get(j)
                                                        .longitude
                                                }
                                            }
                                        }
                                    }
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body()!!
                                        .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    com.inride.client.Utils.Utils.logoutUser(
                                        mContext,
                                        this@HomeActivity
                                    )
                                    cancelFindDriverETATime()
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                                ) {
                                    if (!isDialodShow) {
                                        somethingWentWrongDialog()
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }

                    override fun onFailure(call: Call<RegionFareModel?>, t: Throwable) {
                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                e.printStackTrace()
            }
        }
    }

    private fun callApiWhereToDriverLookUpLoop() {
        //mMap.clear();
        clearCustomerMarkers()
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("ride_distance", "0")
                params.put("latitude", currentLatitude.toString() + "")
                params.put("op_drop_latitude", currentLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME)
                )
                params.put("promo_to_apply", "-1")
                params.put("ride_time", "0")
                params.put("requestType", "LOOP")
                params.put("op_drop_longitude", currentLongitude.toString() + "")
                params.put("longitude", currentLongitude.toString() + "")
                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-callApiWhereToNearMeLoop", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.getDriverLookUp(params)
                resultCall.enqueue(object : Callback<DriverLookUpModel?> {
                    override fun onResponse(
                        call: Call<DriverLookUpModel?>,
                        response: Response<DriverLookUpModel?>
                    ) {
                        if (!isFromDriver) {
                            val zoomLevel = mMap!!.cameraPosition.zoom.toInt()

                            try {
                                if (response.body()!!.flag == 200) {
                                    if (mDriverList != null && mDriverList!!.size == 0) {
                                        if (response.body()!!.data.drivers.size > 0) {
                                            for (i in response.body()!!.data
                                                .drivers.indices) {
                                                val mRegionDriver = Driver()
                                                mRegionDriver.bearing = response.body()!!.data.drivers.get(i)
                                                    .bearing
                                                mRegionDriver.driverId = response.body()!!.data.drivers.get(i)
                                                    .driverId
                                                mRegionDriver.distance = response.body()!!.data.drivers.get(i)
                                                    .distance
                                                mRegionDriver.region_id = response.body()!!.data.drivers.get(i)
                                                    .regionId
                                                mRegionDriver.historyIcon = response.body()!!.data.drivers.get(i)
                                                    .historyIcon
                                                mRegionDriver.latitude = response.body()!!.data.drivers.get(i)
                                                    .latitude
                                                mRegionDriver.longitude = response.body()!!.data.drivers.get(i)
                                                    .longitude
                                                mRegionDriver.vehicleType = response.body()!!.data.drivers.get(i)
                                                    .vehicleType
                                                mDriverList!!.add(mRegionDriver)
                                            }
                                        }


                                        for (i in mDriverList!!.indices) {
                                            if (mDriverList!!.get(i)!!
                                                    .vehicleType === mDriverList!!.get(0)!!
                                                    .vehicleType
                                            ) {
                                                mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                                                    LatLng(
                                                        mDriverList!!.get(i)!!.latitude,
                                                        mDriverList!!.get(i)!!.longitude
                                                    )
                                                )
                                                ZoomIcon.setIconAsPerZoomLevelCategory(
                                                    "3",
                                                    mContext,
                                                    zoomLevel,
                                                    mDriverList!!.get(i),
                                                    null,
                                                    null
                                                )
                                            }
                                        }
                                    } else {
                                        val mCurrentList = ArrayList<Driver?>()
                                        mCurrentList.clear()

                                        if (response.body()!!.data.drivers.size > 0) {
                                            for (i in response.body()!!.data
                                                .drivers.indices) {
                                                if (response.body()!!.data.drivers.get(i)
                                                        .vehicleType === response.body()!!
                                                        .data.drivers.get(0)
                                                        .vehicleType
                                                ) {
                                                    val mRegionDriver = Driver()
                                                    mRegionDriver.bearing = response.body()!!.data.drivers
                                                        .get(i).bearing
                                                    mRegionDriver.driverId = response.body()!!.data.drivers
                                                        .get(i).driverId
                                                    mRegionDriver.distance = response.body()!!.data.drivers
                                                        .get(i).distance
                                                    mRegionDriver.region_id = response.body()!!.data.drivers
                                                        .get(i).regionId
                                                    mRegionDriver.historyIcon = response.body()!!.data.drivers
                                                        .get(i).historyIcon
                                                    mRegionDriver.latitude = response.body()!!.data.drivers
                                                        .get(i).latitude
                                                    mRegionDriver.longitude = response.body()!!.data.drivers
                                                        .get(i).longitude
                                                    mRegionDriver.vehicleType = response.body()!!.data.drivers
                                                        .get(i).vehicleType

                                                    mRegionDriver.marker = addCarMarkerAndGet(
                                                        LatLng(
                                                            response.body()!!.data
                                                                .drivers.get(i)
                                                                .latitude,
                                                            response.body()!!.data
                                                                .drivers.get(i)
                                                                .longitude
                                                        )
                                                    )
                                                    mRegionDriver.marker.isVisible = false
                                                    mRegionDriver.marker.alpha = 0f
                                                    mCurrentList.add(mRegionDriver)
                                                }
                                            }
                                        }


                                        // Remove current marker
                                        for (i in mDriverList!!.indices) {
                                            var isAvailable = false
                                            for (j in mCurrentList.indices) {
                                                if (mDriverList!!.get(i)!!
                                                        .driverId == mCurrentList.get(j)!!
                                                        .driverId
                                                ) {
                                                    isAvailable = true

                                                    pastLatLngRide = LatLng(
                                                        mDriverList!!.get(i)!!.latitude,
                                                        mDriverList!!.get(i)!!.longitude
                                                    )

                                                    newLatLngRide = LatLng(
                                                        mCurrentList.get(j)!!.latitude,
                                                        mCurrentList.get(j)!!.longitude
                                                    )
                                                    updateBusLocation(
                                                        "3",
                                                        pastLatLngRide!!,
                                                        newLatLngRide!!,
                                                        mDriverList!!.get(i)!!.marker
                                                    )
                                                    mDriverList!!.get(i)!!.latitude = mCurrentList.get(j)!!.latitude
                                                    mDriverList!!.get(i)!!.longitude = mCurrentList.get(j)!!.longitude
                                                }
                                            }
                                            if (isAvailable) {
                                                Log.e("Priyanshu", "1")
                                                mDriverList!!.get(i)!!.marker.isVisible = true
                                                mDriverList!!.get(i)!!.marker.alpha = 1f
                                            } else {
                                                Log.e("Priyanshu", "2")
                                                val animator: Animator = ObjectAnimator.ofFloat(
                                                    mDriverList!!.get(i)!!.marker,
                                                    "alpha",
                                                    1f,
                                                    0f
                                                )
                                                val finalI = i
                                                animator.addListener(object :
                                                    Animator.AnimatorListener {
                                                    override fun onAnimationEnd(animator: Animator) {
                                                        if (mDriverList!!.get(finalI)!!
                                                                .marker != null
                                                        ) {
                                                            mDriverList!!.get(finalI)!!.marker.isVisible =
                                                                false
                                                            mDriverList!!.get(finalI)!!.marker.alpha =
                                                                0f
                                                        }
                                                    }

                                                    override fun onAnimationStart(animator: Animator) {
                                                    }

                                                    override fun onAnimationCancel(animator: Animator) {
                                                    }

                                                    override fun onAnimationRepeat(animator: Animator) {
                                                    }
                                                })
                                                animator.setDuration(500).start()
                                            }
                                        }

                                        // Add New Marker
                                        for (i in mCurrentList.indices) {
                                            var isAvailable = false
                                            for (j in mDriverList!!.indices) {
                                                if (mDriverList!!.get(j)!!
                                                        .driverId == mCurrentList.get(i)!!
                                                        .driverId
                                                ) {
                                                    isAvailable = true
                                                }
                                            }
                                            if (!isAvailable) {
                                                Log.e("Priyanshu", "3")
                                                mDriverList!!.add(mCurrentList.get(i))
                                                ObjectAnimator.ofFloat(
                                                    mCurrentList.get(i)!!.marker,
                                                    "alpha",
                                                    0f,
                                                    1f
                                                )
                                            }
                                        }
                                    }
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body()!!
                                        .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    com.inride.client.Utils.Utils.logoutUser(
                                        mContext,
                                        this@HomeActivity
                                    )
                                    cancelFindDriverETATime()
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                                ) {
                                    if (!isDialodShow) {
                                        somethingWentWrongDialog()
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }

                    override fun onFailure(call: Call<DriverLookUpModel?>, t: Throwable) {
                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                        Log.e("AithFailure", "500")
                        t.printStackTrace()
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun callApiGetRegionFare() {
        //mMap.clear();
        //clearCustomerMarkers();
        isPromoVisible = false
        if (MyApplication.getInstance().isOnline()) {
            shimmerLayout!!.visibility = View.VISIBLE
            shimmer_view_container_car_list!!.visibility = View.VISIBLE
            shimmer_view_container_car_list!!.startShimmer()
            shimmer_view_container_two!!.startShimmer()
            shimmer_view_dialogFindDriverConfirm!!.visibility = View.VISIBLE
            recyclerViewVehicle!!.visibility = View.GONE
            recyclerViewVehicleSecond!!.visibility = View.GONE
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put("ride_distance", "0")

                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("latitude", sourceLatitude.toString() + "")
                params.put("op_drop_latitude", destinationLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME)
                )
                params.put("op_drop_longitude", destinationLongitude.toString() + "")
                params.put("longitude", sourceLongitude.toString() + "")

                params.put("ride_time", "0")
                params.put("requestType", "SEARCH")

                if (isScheduleON) {
                    params.put("start_date", scheduleDateTimeFormate)
                    params.put("promo_to_apply", "-1")
                    params.put("promo_applied", "0")
                } else {
                    if (appliedPromo != 0) {
                        params.put("promo_to_apply", appliedPromo.toString() + "")
                        params.put("promo_applied", "1")
                    } else {
                        params.put("promo_to_apply", "-1")
                        params.put("promo_applied", "0")
                    }
                }

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-callApiGetRegionFare", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.getRegionFare(params)
                resultCall.enqueue(object : Callback<RegionFareModel?> {
                    override fun onResponse(
                        call: Call<RegionFareModel?>,
                        response: Response<RegionFareModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        Log.i("FindADriver-Response", "" + selectedRegionData)

                        if (isFromDriver) {
                            shimmerLayout!!.stopShimmer()
                            shimmer_view_container_car_list!!.stopShimmer()
                            shimmer_view_container_two!!.stopShimmer()

                            shimmerLayout!!.visibility = View.GONE
                            shimmer_view_container_car_list!!.visibility = View.GONE
                            shimmer_view_dialogFindDriverConfirm!!.visibility = View.GONE
                            val gsons = Gson()
                            val successResponses = gsons.toJson(response.body())
                            Log.i("ResionFare", successResponses)

                            //AmanShimmer
                            try {
                                if (response.body()!!.flag == 200) {
                                    imgCurrentLocation!!.visibility = View.VISIBLE
                                    google_logo!!.visibility = View.VISIBLE
                                    // Gson gson = new Gson();
                                    //String successResponse = gson.toJson(response.body());
                                    rideTime =
                                        response.body()!!.customerrideTime.toString() + ""
                                    rideDistance =
                                        response.body()!!.customerRideDistance.toString() + ""
                                    mCurrency = response.body()!!.currency
                                    recyclerViewVehicle!!.visibility = View.GONE
                                    recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                                    rr_paymentView!!.visibility = View.VISIBLE

                                    if (response.body()!!.cashback != null) {
                                        if (response.body()!!.cashback.title != null) {
                                            isPromoVisible = true
                                            swipe_layout_driver!!.visibility = View.VISIBLE
                                            llCashBackDriver!!.visibility = View.VISIBLE

                                            txt_cashbackTitle_driver!!.text = response.body()!!.cashback.title
                                            txt_description_driver!!.text = response.body()!!.cashback.subDesc

                                            if (response.body()!!.cashback
                                                    .cashbackeyList.size > 0
                                            ) {
                                                for (i in response.body()!!.cashback
                                                    .cashbackeyList.indices) {
                                                    if (response.body()!!.cashback
                                                            .cashbackeyList.get(i)
                                                            .key == "Ride Left"
                                                    ) {
                                                        txt_ride_left_driver!!.text = response.body()!!.cashback
                                                            .cashbackeyList.get(i)
                                                            .values
                                                    }
                                                }
                                            }
                                        } else {
                                            swipe_layout_driver!!.visibility = View.GONE
                                            llCashBackDriver!!.visibility = View.GONE
                                            txt_cashbackTitle_driver!!.text = ""
                                            txt_description_driver!!.text = ""
                                            txt_ride_left_driver!!.text = ""
                                        }
                                    } else {
                                        swipe_layout_driver!!.visibility = View.GONE
                                        llCashBackDriver!!.visibility = View.GONE
                                        txt_cashbackTitle_driver!!.text = ""
                                        txt_description_driver!!.text = ""
                                        txt_ride_left_driver!!.text = ""
                                    }

                                    if (response.body()!!.regions.size > 0) {
                                        if (regions!!.size > 0) {
                                            for (i in regions.indices) {
                                                val regId = regions.get(i)!!.regionId
                                                val isOldSelected = regions.get(i)!!.isSelected

                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta

                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }

                                                    if (regId == id) {
                                                        regions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        regions.get(i)!!.rideTime = rideTime
                                                        regions.get(i)!!.maxPeople = maxppl
                                                        regions.get(i)!!.fare = fare
                                                        regions.get(i)!!.minFare = fare_min
                                                        regions.get(i)!!.maxFare = fare_max
                                                        regions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        regions!!.get(i)!!.after_promo_fare =
                                                            promo_fare

                                                        if (resionCar == 0) {
                                                            regions.get(i)!!.isBusy = true
                                                            regions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            regions.get(i)!!.isBusy = false
                                                            regions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            vehiclesRegionAdapter!!.notifyDataSetChanged()
                                        }
                                        if (Oldregions!!.size > 0) {
                                            for (i in Oldregions.indices) {
                                                val regId = Oldregions.get(i)!!.regionId
                                                val isOldSelected =
                                                    Oldregions!!.get(i)!!.isSelected
                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta

                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }


                                                    if (regId == id) {
                                                        Oldregions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        Oldregions.get(i)!!.rideTime = rideTime

                                                        Oldregions.get(i)!!.maxPeople = maxppl
                                                        Oldregions.get(i)!!.fare = fare
                                                        Oldregions.get(i)!!.minFare = fare_min
                                                        Oldregions.get(i)!!.maxFare = fare_max
                                                        Oldregions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        Oldregions!!.get(i)!!.after_promo_fare =
                                                            promo_fare


                                                        if (resionCar == 0) {
                                                            Oldregions.get(i)!!.isBusy = true
                                                            Oldregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            Oldregions.get(i)!!.isBusy = false
                                                            Oldregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            // vehiclesRegionAdapter.notifyDataSetChanged();
                                        }
                                        if (Secondregions!!.size > 0) {
                                            for (i in Secondregions.indices) {
                                                val regId = Secondregions.get(i)!!.regionId
                                                val isOldSelected =
                                                    Secondregions!!.get(i)!!.isSelected
                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta


                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }


                                                    if (regId == id) {
                                                        Secondregions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        Secondregions!!.get(i)!!.rideTime = rideTime

                                                        Secondregions!!.get(i)!!.maxPeople = maxppl
                                                        Secondregions.get(i)!!.fare = fare
                                                        Secondregions!!.get(i)!!.minFare = fare_min
                                                        Secondregions!!.get(i)!!.maxFare = fare_max
                                                        Secondregions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        Secondregions!!.get(i)!!.after_promo_fare =
                                                            promo_fare


                                                        if (resionCar == 0) {
                                                            Secondregions.get(i)!!.isBusy = true
                                                            Secondregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            Secondregions.get(i)!!.isBusy = false
                                                            Secondregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                                        }

                                        if (Oldregions.size == 0) {
                                            for (i in response.body()!!.regions.indices) {
                                                Oldregions!!.add(
                                                    i,
                                                    response.body()!!.regions.get(i)
                                                )
                                                regions!!.add(
                                                    i,
                                                    response.body()!!.regions.get(i)
                                                )
                                            }

                                            for (i in response.body()!!.regions.indices) {
                                                if (i <= 1) {
                                                    Secondregions!!.add(
                                                        i,
                                                        response.body()!!.regions.get(i)
                                                    )
                                                }
                                            }

                                            vehiclesSecondRegionAdapter =
                                                VehiclesSecondRegionAdapter(
                                                    mContext,
                                                    supportFragmentManager,
                                                    Secondregions,
                                                    response.body()!!.currency,
                                                    behaviorConfirm,
                                                    Oldregions,
                                                    regions,
                                                    isScheduleON
                                                )
                                            vehiclesRegionAdapter = VehiclesRegionAdapter(
                                                mContext,
                                                supportFragmentManager,
                                                regions,
                                                response.body()!!.currency,
                                                behaviorConfirm,
                                                Oldregions,
                                                Secondregions,
                                                vehiclesSecondRegionAdapter,
                                                isScheduleON
                                            )

                                            recyclerViewVehicle!!.setAdapter(vehiclesRegionAdapter)
                                            recyclerViewVehicleSecond!!.setAdapter(
                                                vehiclesSecondRegionAdapter
                                            )
                                        }
                                    }

                                    btnConfirmRequestDisabled!!.visibility = View.GONE
                                    if (isScheduleON) {
                                        buttonConfirmSchedule!!.visibility = View.VISIBLE
                                        buttonConfirmRequest!!.visibility = View.GONE
                                    } else {
                                        buttonConfirmRequest!!.visibility = View.VISIBLE
                                        buttonConfirmSchedule!!.visibility = View.GONE
                                    }

                                    changeTimeInMarkerRegion("1", response.body()!!.regions, 0)
                                    val zoomLevel = mMap!!.cameraPosition.zoom.toInt()

                                    Log.i("mDriverListSize", "" + mDriverList!!.size)


                                    if (mDriverList != null && mDriverList!!.size == 0) {
                                        mDriverList =
                                            response.body()!!.drivers as ArrayList<Driver?>?
                                        for (i in mDriverList!!.indices) {
                                            mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                                                LatLng(
                                                    response.body()!!.drivers.get(i)
                                                        .latitude,
                                                    response.body()!!.drivers.get(i)
                                                        .longitude
                                                )
                                            )
                                            ZoomIcon.setIconAsPerZoomLevelCategory(
                                                "4",
                                                mContext,
                                                zoomLevel,
                                                mDriverList!!.get(i),
                                                null,
                                                null
                                            )
                                        }
                                    }
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body()!!
                                        .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    com.inride.client.Utils.Utils.logoutUser(
                                        mContext,
                                        this@HomeActivity
                                    )
                                    cancelFindDriverETATime()
                                } else if (response.body()!!.flag == 204 || response.body()!!
                                        .flag == 205 || response.body()!!.flag == 206
                                ) {
                                    isToLong = true
                                    no_regionDriver_info_layout!!.visibility = View.VISIBLE
                                    imgCurrentLocation!!.visibility = View.GONE
                                    tvNodriver_Title!!.text = response.body()!!.message
                                    val sydney1 = LatLng(sourceLatitude, sourceLongitude)
                                    val sydney2 = LatLng(destinationLatitude, destinationLongitude)
                                    showCurvedPolyline(sydney1, sydney2, 5.0)
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                                ) {
                                    if (!isDialodShow) {
                                        somethingWentWrongDialog()
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }

                    override fun onFailure(call: Call<RegionFareModel?>, t: Throwable) {
                        shimmerLayout!!.stopShimmer()
                        shimmerLayout!!.visibility = View.GONE
                        shimmer_view_dialogFindDriverConfirm!!.visibility = View.GONE
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun callApiGetRegionFareFromSchedule() {
        //mMap.clear();
        //clearCustomerMarkers();

        if (MyApplication.getInstance().isOnline()) {
            /* shimmerLayout.setVisibility(View.VISIBLE);
            shimmer_view_container_car_list.setVisibility(View.VISIBLE);
            shimmer_view_container_car_list.startShimmer();
            shimmer_view_container_two.startShimmer();
            shimmer_view_dialogFindDriverConfirm.setVisibility(View.VISIBLE);
            recyclerViewVehicle.setVisibility(View.GONE);
            recyclerViewVehicleSecond.setVisibility(View.GONE);*/
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("ride_distance", "0")
                params.put("latitude", sourceLatitude.toString() + "")
                params.put("op_drop_latitude", destinationLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME)
                )
                params.put("ride_time", "0")
                params.put("requestType", "SEARCH")

                if (isScheduleON) {
                    params.put("start_date", scheduleDateTimeFormate)
                    params.put("promo_to_apply", "-1")
                    params.put("promo_applied", "0")
                } else {
                    if (appliedPromo != 0) {
                        params.put("promo_to_apply", appliedPromo.toString() + "")
                        params.put("promo_applied", "1")
                    } else {
                        params.put("promo_to_apply", "-1")
                        params.put("promo_applied", "0")
                    }
                }

                params.put("op_drop_longitude", destinationLongitude.toString() + "")
                params.put("longitude", sourceLongitude.toString() + "")

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-callApiGetRegionFare", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.getRegionFare(params)
                resultCall.enqueue(object : Callback<RegionFareModel?> {
                    override fun onResponse(
                        call: Call<RegionFareModel?>,
                        response: Response<RegionFareModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        Log.i("FindADriver-Response", "" + selectedRegionData)

                        if (isFromDriver) {
                            regions!!.clear()
                            Oldregions!!.clear()
                            Secondregions!!.clear()
                            shimmerLayout!!.stopShimmer()
                            shimmer_view_container_car_list!!.stopShimmer()
                            shimmer_view_container_two!!.stopShimmer()

                            shimmerLayout!!.visibility = View.GONE
                            shimmer_view_container_car_list!!.visibility = View.GONE
                            shimmer_view_dialogFindDriverConfirm!!.visibility = View.GONE
                            val gsons = Gson()
                            val successResponses = gsons.toJson(response.body())
                            Log.i("ResionFare", successResponses)

                            //AmanShimmer
                            try {
                                if (response.body()!!.flag == 200) {
                                    if (mDriverList!!.size > 0) {
                                        for (i in mDriverList!!.indices) {
                                            mDriverList!!.get(i)!!.marker.remove()
                                        }
                                    }
                                    mDriverList!!.clear()


                                    imgCurrentLocation!!.visibility = View.VISIBLE
                                    google_logo!!.visibility = View.VISIBLE
                                    // Gson gson = new Gson();
                                    //String successResponse = gson.toJson(response.body());
                                    rideTime =
                                        response.body()!!.customerrideTime.toString() + ""
                                    rideDistance =
                                        response.body()!!.customerRideDistance.toString() + ""
                                    mCurrency = response.body()!!.currency
                                    recyclerViewVehicle!!.visibility = View.GONE
                                    recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                                    rr_paymentView!!.visibility = View.VISIBLE


                                    if (response.body()!!.regions.size > 0) {
                                        if (regions.size > 0) {
                                            for (i in regions.indices) {
                                                val regId = regions.get(i)!!.regionId
                                                val isOldSelected = regions.get(i)!!.isSelected

                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta

                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }

                                                    if (regId == id) {
                                                        regions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        regions.get(i)!!.rideTime = rideTime
                                                        regions.get(i)!!.maxPeople = maxppl
                                                        regions.get(i)!!.fare = fare
                                                        regions.get(i)!!.minFare = fare_min
                                                        regions.get(i)!!.maxFare = fare_max
                                                        regions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        regions!!.get(i)!!.after_promo_fare =
                                                            promo_fare

                                                        if (resionCar == 0) {
                                                            regions.get(i)!!.isBusy = true
                                                            regions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            regions.get(i)!!.isBusy = false
                                                            regions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            vehiclesRegionAdapter!!.notifyDataSetChanged()
                                        }

                                        if (Oldregions.size > 0) {
                                            for (i in Oldregions.indices) {
                                                val regId = Oldregions.get(i)!!.regionId
                                                val isOldSelected =
                                                    Oldregions!!.get(i)!!.isSelected
                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta

                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }

                                                    if (regId == id) {
                                                        Oldregions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        Oldregions.get(i)!!.rideTime = rideTime

                                                        Oldregions.get(i)!!.maxPeople = maxppl
                                                        Oldregions.get(i)!!.fare = fare
                                                        Oldregions.get(i)!!.minFare = fare_min
                                                        Oldregions.get(i)!!.maxFare = fare_max
                                                        Oldregions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        Oldregions!!.get(i)!!.after_promo_fare =
                                                            promo_fare


                                                        if (resionCar == 0) {
                                                            Oldregions.get(i)!!.isBusy = true
                                                            Oldregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            Oldregions.get(i)!!.isBusy = false
                                                            Oldregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            // vehiclesRegionAdapter.notifyDataSetChanged();
                                        }
                                        if (Secondregions.size > 0) {
                                            for (i in Secondregions.indices) {
                                                val regId = Secondregions.get(i)!!.regionId
                                                val isOldSelected =
                                                    Secondregions!!.get(i)!!.isSelected
                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta


                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }

                                                    if (regId == id) {
                                                        Secondregions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        Secondregions!!.get(i)!!.rideTime = rideTime

                                                        Secondregions!!.get(i)!!.maxPeople = maxppl
                                                        Secondregions.get(i)!!.fare = fare
                                                        Secondregions!!.get(i)!!.minFare = fare_min
                                                        Secondregions!!.get(i)!!.maxFare = fare_max
                                                        Secondregions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        Secondregions!!.get(i)!!.after_promo_fare =
                                                            promo_fare


                                                        if (resionCar == 0) {
                                                            Secondregions.get(i)!!.isBusy = true
                                                            Secondregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            Secondregions.get(i)!!.isBusy = false
                                                            Secondregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                                        }
                                        if (Oldregions.size == 0) {
                                            for (i in response.body()!!.regions.indices) {
                                                Oldregions!!.add(
                                                    i,
                                                    response.body()!!.regions.get(i)
                                                )
                                                regions!!.add(
                                                    i,
                                                    response.body()!!.regions.get(i)
                                                )
                                            }

                                            for (i in response.body()!!.regions.indices) {
                                                if (i <= 2) {
                                                    Secondregions!!.add(
                                                        i,
                                                        response.body()!!.regions.get(i)
                                                    )
                                                }
                                            }

                                            vehiclesSecondRegionAdapter =
                                                VehiclesSecondRegionAdapter(
                                                    mContext,
                                                    supportFragmentManager,
                                                    Secondregions,
                                                    response.body()!!.currency,
                                                    behaviorConfirm,
                                                    Oldregions,
                                                    regions,
                                                    isScheduleON
                                                )
                                            vehiclesRegionAdapter = VehiclesRegionAdapter(
                                                mContext,
                                                supportFragmentManager,
                                                regions,
                                                response.body()!!.currency,
                                                behaviorConfirm,
                                                Oldregions,
                                                Secondregions,
                                                vehiclesSecondRegionAdapter,
                                                isScheduleON
                                            )

                                            recyclerViewVehicle!!.setAdapter(vehiclesRegionAdapter)
                                            recyclerViewVehicleSecond!!.setAdapter(
                                                vehiclesSecondRegionAdapter
                                            )
                                        }
                                    }

                                    btnConfirmRequestDisabled!!.visibility = View.GONE
                                    if (isScheduleON) {
                                        buttonConfirmSchedule!!.visibility = View.VISIBLE
                                        buttonConfirmRequest!!.visibility = View.GONE
                                    } else {
                                        buttonConfirmRequest!!.visibility = View.VISIBLE
                                        buttonConfirmSchedule!!.visibility = View.GONE
                                    }

                                    changeTimeInMarkerRegion("2", response.body()!!.regions, 0)
                                    val zoomLevel = mMap!!.cameraPosition.zoom.toInt()

                                    Log.i("mDriverListSize", "" + mDriverList!!.size)


                                    if (mDriverList != null && mDriverList!!.size == 0) {
                                        mDriverList =
                                            response.body()!!.drivers as ArrayList<Driver?>?
                                        for (i in mDriverList!!.indices) {
                                            mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                                                LatLng(
                                                    response.body()!!.drivers.get(i)
                                                        .latitude,
                                                    response.body()!!.drivers.get(i)
                                                        .longitude
                                                )
                                            )
                                            ZoomIcon.setIconAsPerZoomLevelCategory(
                                                "4",
                                                mContext,
                                                zoomLevel,
                                                mDriverList!!.get(i),
                                                null,
                                                null
                                            )
                                        }
                                    }
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body()!!
                                        .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    com.inride.client.Utils.Utils.logoutUser(
                                        mContext,
                                        this@HomeActivity
                                    )
                                    cancelFindDriverETATime()
                                } else if (response.body()!!.flag == 204 || response.body()!!
                                        .flag == 205 || response.body()!!.flag == 206
                                ) {
                                    isToLong = true
                                    no_regionDriver_info_layout!!.visibility = View.VISIBLE
                                    imgCurrentLocation!!.visibility = View.GONE
                                    tvNodriver_Title!!.text = response.body()!!.message
                                    val sydney1 = LatLng(sourceLatitude, sourceLongitude)
                                    val sydney2 = LatLng(destinationLatitude, destinationLongitude)
                                    showCurvedPolyline(sydney1, sydney2, 5.0)
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                                ) {
                                    if (!isDialodShow) {
                                        somethingWentWrongDialog()
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }

                    override fun onFailure(call: Call<RegionFareModel?>, t: Throwable) {
                        shimmerLayout!!.stopShimmer()
                        shimmerLayout!!.visibility = View.GONE
                        shimmer_view_dialogFindDriverConfirm!!.visibility = View.GONE
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun callGetDriverLookUpLoop() {
        Log.w("IMRAN", "callGetRegionFareLoop")

        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("ride_distance", rideDistance)
                params.put("latitude", sourceLatitude.toString() + "")
                params.put("op_drop_latitude", destinationLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME)
                )
                params.put("ride_time", rideTime)
                params.put("requestType", "LOOP")
                params.put("op_drop_longitude", destinationLongitude.toString() + "")
                params.put("longitude", sourceLongitude.toString() + "")

                if (isScheduleON) {
                    params.put("start_date", scheduleDateTimeFormate)
                    params.put("promo_to_apply", "-1")
                    params.put("promo_applied", "0")
                } else {
                    if (appliedPromo != 0) {
                        params.put("promo_to_apply", appliedPromo.toString() + "")
                        params.put("promo_applied", "1")
                    } else {
                        params.put("promo_to_apply", "-1")
                        params.put("promo_applied", "0")
                    }
                }

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams-Aman", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.getDriverLookUp(params)
                resultCall.enqueue(object : Callback<DriverLookUpModel?> {
                    override fun onResponse(
                        call: Call<DriverLookUpModel?>,
                        response: Response<DriverLookUpModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        Log.i("FindADriver-Response-Aman", "" + selectedRegionData)
                        if (isFromDriver) {
                            try {
                                if (response.body()!!.flag == 200) {
                                    if (response.body()!!.data.activeRegions.size > 0) {
                                        if (regions!!.size > 0) {
                                            for (i in regions.indices) {
                                                val regId = regions.get(i)!!.regionId
                                                val isOldSelected = regions.get(i)!!.isSelected

                                                for (j in response.body()!!.data
                                                    .activeRegions.indices) {
                                                    val id = response.body()!!.data
                                                        .activeRegions.get(j).regionId
                                                    val resionCar = response.body()!!.data
                                                        .activeRegions.get(j)
                                                        .nearestDriverEta

                                                    if (regId == id) {
                                                        regions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        if (resionCar == 0) {
                                                            regions.get(i)!!.isBusy = true
                                                            regions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            regions.get(i)!!.isBusy = false
                                                            regions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            vehiclesRegionAdapter!!.notifyDataSetChanged()
                                        }
                                        if (Oldregions!!.size > 0) {
                                            for (i in Oldregions.indices) {
                                                val regId = Oldregions.get(i)!!.regionId
                                                val isOldSelected =
                                                    Oldregions!!.get(i)!!.isSelected
                                                for (j in response.body()!!.data
                                                    .activeRegions.indices) {
                                                    val id = response.body()!!.data
                                                        .activeRegions.get(j).regionId
                                                    val resionCar = response.body()!!.data
                                                        .activeRegions.get(j)
                                                        .nearestDriverEta

                                                    if (regId == id) {
                                                        Oldregions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        if (resionCar == 0) {
                                                            Oldregions.get(i)!!.isBusy = true
                                                            Oldregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            Oldregions.get(i)!!.isBusy = false
                                                            Oldregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            // vehiclesRegionAdapter.notifyDataSetChanged();
                                        }
                                        if (Secondregions!!.size > 0) {
                                            for (i in Secondregions.indices) {
                                                val regId = Secondregions.get(i)!!.regionId
                                                val isOldSelected =
                                                    Secondregions!!.get(i)!!.isSelected
                                                for (j in response.body()!!.data
                                                    .activeRegions.indices) {
                                                    val id = response.body()!!.data
                                                        .activeRegions.get(j).regionId
                                                    val resionCar = response.body()!!.data
                                                        .activeRegions.get(j)
                                                        .nearestDriverEta

                                                    if (regId == id) {
                                                        Secondregions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        if (resionCar == 0) {
                                                            Secondregions.get(i)!!.isBusy = true
                                                            Secondregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            Secondregions.get(i)!!.isBusy = false
                                                            Secondregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                                        }
                                    } else {
                                        if (regions != null && regions.size > 0) {
                                            for (i in regions.indices) {
                                                regions.get(i)!!.nearestDriverEta = 0
                                                regions.get(i)!!.isBusy = true
                                            }
                                            if (vehiclesRegionAdapter != null) {
                                                vehiclesRegionAdapter!!.notifyDataSetChanged()
                                                vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                                            }
                                        }
                                    }
                                    btnConfirmRequestDisabled!!.visibility = View.GONE
                                    if (isScheduleON) {
                                        buttonConfirmSchedule!!.visibility = View.VISIBLE
                                        buttonConfirmRequest!!.visibility = View.GONE
                                    } else {
                                        buttonConfirmRequest!!.visibility = View.VISIBLE
                                        buttonConfirmSchedule!!.visibility = View.GONE
                                    }

                                    if (pathToDropLocationPolyline != null && pathToDropLocationPolyline!!.isVisible) {
                                        Log.e("pathToDropLocationPolyline", "1")
                                    } else {
                                        Log.e("pathToDropLocationPolyline", "4")
                                    }


                                    //changeTimeInMarkerRegion(response.body().getRegions(),0);
                                    val zoomLevel = mMap!!.cameraPosition.zoom.toInt()
                                    //callApiOpenStreetPolyline();
                                    if (mDriverList != null && mDriverList!!.size == 0) {
                                        if (response.body()!!.data.drivers.size > 0) {
                                            for (i in response.body()!!.data
                                                .drivers.indices) {
                                                val mRegionDriver = Driver()
                                                mRegionDriver.bearing = response.body()!!.data.drivers.get(i)
                                                    .bearing
                                                mRegionDriver.driverId = response.body()!!.data.drivers.get(i)
                                                    .driverId
                                                mRegionDriver.distance = response.body()!!.data.drivers.get(i)
                                                    .distance
                                                mRegionDriver.region_id = response.body()!!.data.drivers.get(i)
                                                    .regionId
                                                mRegionDriver.historyIcon = response.body()!!.data.drivers.get(i)
                                                    .historyIcon
                                                mRegionDriver.latitude = response.body()!!.data.drivers.get(i)
                                                    .latitude
                                                mRegionDriver.longitude = response.body()!!.data.drivers.get(i)
                                                    .longitude
                                                mRegionDriver.vehicleType = response.body()!!.data.drivers.get(i)
                                                    .vehicleType
                                                mDriverList!!.add(mRegionDriver)
                                            }
                                        }


                                        for (i in mDriverList!!.indices) {
                                            if (mDriverList!!.get(i)!!
                                                    .vehicleType === mDriverList!!.get(0)!!
                                                    .vehicleType
                                            ) {
                                                mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                                                    LatLng(
                                                        mDriverList!!.get(i)!!.latitude,
                                                        mDriverList!!.get(i)!!.longitude
                                                    )
                                                )
                                                ZoomIcon.setIconAsPerZoomLevelCategory(
                                                    "3",
                                                    mContext,
                                                    zoomLevel,
                                                    mDriverList!!.get(i),
                                                    null,
                                                    null
                                                )
                                            }
                                        }
                                    } else {
                                        val mCurrentList = ArrayList<Driver?>()
                                        mCurrentList.clear()

                                        if (response.body()!!.data.drivers.size > 0) {
                                            for (i in response.body()!!.data
                                                .drivers.indices) {
                                                if (response.body()!!.data.drivers.get(i)
                                                        .vehicleType === response.body()!!
                                                        .data.drivers.get(0)
                                                        .vehicleType
                                                ) {
                                                    val mRegionDriver = Driver()
                                                    mRegionDriver.bearing = response.body()!!.data.drivers
                                                        .get(i).bearing
                                                    mRegionDriver.driverId = response.body()!!.data.drivers
                                                        .get(i).driverId
                                                    mRegionDriver.distance = response.body()!!.data.drivers
                                                        .get(i).distance
                                                    mRegionDriver.region_id = response.body()!!.data.drivers
                                                        .get(i).regionId
                                                    mRegionDriver.historyIcon = response.body()!!.data.drivers
                                                        .get(i).historyIcon
                                                    mRegionDriver.latitude = response.body()!!.data.drivers
                                                        .get(i).latitude
                                                    mRegionDriver.longitude = response.body()!!.data.drivers
                                                        .get(i).longitude
                                                    mRegionDriver.vehicleType = response.body()!!.data.drivers
                                                        .get(i).vehicleType

                                                    mRegionDriver.marker = addCarMarkerAndGet(
                                                        LatLng(
                                                            response.body()!!.data
                                                                .drivers.get(i)
                                                                .latitude,
                                                            response.body()!!.data
                                                                .drivers.get(i)
                                                                .longitude
                                                        )
                                                    )
                                                    mRegionDriver.marker.isVisible = false
                                                    mRegionDriver.marker.alpha = 0f
                                                    mCurrentList.add(mRegionDriver)
                                                }
                                            }
                                        }


                                        // Remove current marker
                                        for (i in mDriverList!!.indices) {
                                            var isAvailable = false
                                            for (j in mCurrentList.indices) {
                                                if (mDriverList!!.get(i)!!
                                                        .driverId == mCurrentList.get(j)!!
                                                        .driverId
                                                ) {
                                                    isAvailable = true

                                                    pastLatLngRide = LatLng(
                                                        mDriverList!!.get(i)!!.latitude,
                                                        mDriverList!!.get(i)!!.longitude
                                                    )

                                                    newLatLngRide = LatLng(
                                                        mCurrentList.get(j)!!.latitude,
                                                        mCurrentList.get(j)!!.longitude
                                                    )
                                                    updateBusLocation(
                                                        "3",
                                                        pastLatLngRide!!,
                                                        newLatLngRide!!,
                                                        mDriverList!!.get(i)!!.marker
                                                    )
                                                    mDriverList!!.get(i)!!.latitude = mCurrentList.get(j)!!.latitude
                                                    mDriverList!!.get(i)!!.longitude = mCurrentList.get(j)!!.longitude
                                                }
                                            }
                                            if (isAvailable) {
                                                Log.e("Priyanshu", "1")
                                                mDriverList!!.get(i)!!.marker.isVisible = true
                                                mDriverList!!.get(i)!!.marker.alpha = 1f
                                            } else {
                                                Log.e("Priyanshu", "2")
                                                val animator: Animator = ObjectAnimator.ofFloat(
                                                    mDriverList!!.get(i)!!.marker,
                                                    "alpha",
                                                    1f,
                                                    0f
                                                )
                                                val finalI = i
                                                animator.addListener(object :
                                                    Animator.AnimatorListener {
                                                    override fun onAnimationEnd(animator: Animator) {
                                                        if (mDriverList!!.get(finalI)!!
                                                                .marker != null
                                                        ) {
                                                            mDriverList!!.get(finalI)!!.marker.isVisible =
                                                                false
                                                            mDriverList!!.get(finalI)!!.marker.alpha =
                                                                0f
                                                        }
                                                    }

                                                    override fun onAnimationStart(animator: Animator) {
                                                    }

                                                    override fun onAnimationCancel(animator: Animator) {
                                                    }

                                                    override fun onAnimationRepeat(animator: Animator) {
                                                    }
                                                })
                                                animator.setDuration(500).start()
                                            }
                                        }

                                        // Add New Marker
                                        for (i in mCurrentList.indices) {
                                            var isAvailable = false
                                            for (j in mDriverList!!.indices) {
                                                if (mDriverList!!.get(j)!!
                                                        .driverId == mCurrentList.get(i)!!
                                                        .driverId
                                                ) {
                                                    isAvailable = true
                                                }
                                            }
                                            if (!isAvailable) {
                                                Log.e("Priyanshu", "3")
                                                mDriverList!!.add(mCurrentList.get(i))
                                                ObjectAnimator.ofFloat(
                                                    mCurrentList.get(i)!!.marker,
                                                    "alpha",
                                                    0f,
                                                    1f
                                                )
                                            }
                                        }
                                    }
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body()!!
                                        .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    com.inride.client.Utils.Utils.logoutUser(
                                        mContext,
                                        this@HomeActivity
                                    )
                                    cancelFindDriverETATime()
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                                ) {
                                    Log.e("AUTHFAIL", "500")
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }

                    override fun onFailure(call: Call<DriverLookUpModel?>, t: Throwable) {
                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                e.printStackTrace()
            }
        }
    }


    private fun regionFareOLD() {
        Log.w("IMRAN", "callGetRegionFareLoop")

        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("ride_distance", rideDistance)
                params.put("latitude", sourceLatitude.toString() + "")
                params.put("op_drop_latitude", destinationLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME)
                )
                params.put("ride_time", rideTime)
                params.put("requestType", "LOOP")
                params.put("op_drop_longitude", destinationLongitude.toString() + "")
                params.put("longitude", sourceLongitude.toString() + "")

                if (isScheduleON) {
                    params.put("start_date", scheduleDateTimeFormate)
                    params.put("promo_to_apply", "-1")
                    params.put("promo_applied", "0")
                } else {
                    if (appliedPromo != 0) {
                        params.put("promo_to_apply", appliedPromo.toString() + "")
                        params.put("promo_applied", "1")
                    } else {
                        params.put("promo_to_apply", "-1")
                        params.put("promo_applied", "0")
                    }
                }

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams-Aman", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.getRegionFare(params)
                resultCall.enqueue(object : Callback<RegionFareModel?> {
                    override fun onResponse(
                        call: Call<RegionFareModel?>,
                        response: Response<RegionFareModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        Log.i("FindADriver-Response-Aman", "" + selectedRegionData)
                        if (isFromDriver) {
                            try {
                                if (response.body()!!.flag == 200) {
                                    if (response.body()!!.cashback != null) {
                                        if (response.body()!!.cashback.title != null) {
                                            swipe_layout_driver!!.visibility = View.VISIBLE
                                            llCashBackDriver!!.visibility = View.VISIBLE
                                            txt_cashbackTitle_driver!!.text = response.body()!!.cashback.title
                                            txt_description_driver!!.text = response.body()!!.cashback.subDesc

                                            if (response.body()!!.cashback
                                                    .cashbackeyList.size > 0
                                            ) {
                                                for (i in response.body()!!.cashback
                                                    .cashbackeyList.indices) {
                                                    if (response.body()!!.cashback
                                                            .cashbackeyList.get(i)
                                                            .key == "Ride Left"
                                                    ) {
                                                        txt_ride_left_driver!!.text = response.body()!!.cashback
                                                            .cashbackeyList.get(i)
                                                            .values
                                                    }
                                                }
                                            }
                                        } else {
                                            swipe_layout_driver!!.visibility = View.GONE
                                            llCashBackDriver!!.visibility = View.GONE
                                            txt_cashbackTitle_driver!!.text = ""
                                            txt_description_driver!!.text = ""
                                            txt_ride_left_driver!!.text = ""
                                        }
                                    } else {
                                        swipe_layout_driver!!.visibility = View.GONE
                                        llCashBackDriver!!.visibility = View.GONE
                                        txt_cashbackTitle_driver!!.text = ""
                                        txt_description_driver!!.text = ""
                                        txt_ride_left_driver!!.text = ""
                                    }


                                    if (response.body()!!.regions.size > 0) {
                                        if (regions!!.size > 0) {
                                            for (i in regions.indices) {
                                                val regId = regions.get(i)!!.regionId
                                                val isOldSelected = regions.get(i)!!.isSelected

                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta


                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }


                                                    if (regId == id) {
                                                        regions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        regions.get(i)!!.rideTime = rideTime

                                                        regions.get(i)!!.maxPeople = maxppl
                                                        regions.get(i)!!.fare = fare
                                                        regions.get(i)!!.minFare = fare_min
                                                        regions.get(i)!!.maxFare = fare_max
                                                        regions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        regions!!.get(i)!!.after_promo_fare =
                                                            promo_fare

                                                        if (resionCar == 0) {
                                                            regions.get(i)!!.isBusy = true
                                                            regions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            regions.get(i)!!.isBusy = false
                                                            regions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            vehiclesRegionAdapter!!.notifyDataSetChanged()
                                        }
                                        if (Oldregions!!.size > 0) {
                                            for (i in Oldregions.indices) {
                                                val regId = Oldregions.get(i)!!.regionId
                                                val isOldSelected =
                                                    Oldregions!!.get(i)!!.isSelected
                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta


                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }

                                                    if (regId == id) {
                                                        Oldregions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        Oldregions.get(i)!!.rideTime = rideTime

                                                        Oldregions.get(i)!!.maxPeople = maxppl
                                                        Oldregions.get(i)!!.fare = fare
                                                        Oldregions.get(i)!!.minFare = fare_min
                                                        Oldregions.get(i)!!.maxFare = fare_max
                                                        Oldregions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        Oldregions!!.get(i)!!.after_promo_fare =
                                                            promo_fare


                                                        if (resionCar == 0) {
                                                            Oldregions.get(i)!!.isBusy = true
                                                            Oldregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            Oldregions.get(i)!!.isBusy = false
                                                            Oldregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            // vehiclesRegionAdapter.notifyDataSetChanged();
                                        }
                                        if (Secondregions!!.size > 0) {
                                            for (i in Secondregions.indices) {
                                                val regId = Secondregions.get(i)!!.regionId
                                                val isOldSelected =
                                                    Secondregions!!.get(i)!!.isSelected
                                                for (j in response.body()!!.regions.indices) {
                                                    val id = response.body()!!.regions.get(j)
                                                        .regionId
                                                    val rideTime =
                                                        response.body()!!.regions.get(j)
                                                            .rideTime
                                                    val resionCar =
                                                        response.body()!!.regions.get(j)
                                                            .nearestDriverEta

                                                    val maxppl =
                                                        response.body()!!.regions.get(j)
                                                            .maxPeople
                                                    val fare = response.body()!!.regions.get(j)
                                                        .fare
                                                    val fare_min =
                                                        response.body()!!.regions.get(j)
                                                            .minFare
                                                    val fare_max =
                                                        response.body()!!.regions.get(j)
                                                            .maxFare
                                                    val promo_applied =
                                                        response.body()!!.regions.get(j)
                                                            .promo_applied
                                                    var promo_fare = 0.0
                                                    if (response.body()!!.regions.get(j)
                                                            .after_promo_fare != null
                                                    ) {
                                                        promo_fare =
                                                            response.body()!!.regions.get(j)
                                                                .after_promo_fare
                                                    }


                                                    if (regId == id) {
                                                        Secondregions!!.get(i)!!.isSelected =
                                                            isOldSelected
                                                        Secondregions!!.get(i)!!.rideTime = rideTime
                                                        Secondregions!!.get(i)!!.maxPeople = maxppl
                                                        Secondregions.get(i)!!.fare = fare
                                                        Secondregions!!.get(i)!!.minFare = fare_min
                                                        Secondregions!!.get(i)!!.maxFare = fare_max
                                                        Secondregions!!.get(i)!!.promo_applied =
                                                            promo_applied
                                                        Secondregions!!.get(i)!!.after_promo_fare =
                                                            promo_fare

                                                        if (resionCar == 0) {
                                                            Secondregions.get(i)!!.isBusy = true
                                                            Secondregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        } else {
                                                            Secondregions.get(i)!!.isBusy = false
                                                            Secondregions!!.get(i)!!.nearestDriverEta =
                                                                resionCar
                                                        }
                                                    }
                                                }
                                            }
                                            vehiclesSecondRegionAdapter!!.notifyDataSetChanged()
                                        }

                                        if (regions.size == 0) {
                                            for (i in response.body()!!.regions.indices) {
                                                Oldregions!!.add(
                                                    i,
                                                    response.body()!!.regions.get(i)
                                                )
                                                regions!!.add(
                                                    i,
                                                    response.body()!!.regions.get(i)
                                                )
                                            }
                                            for (i in response.body()!!.regions.indices) {
                                                if (i <= 2) {
                                                    Secondregions!!.add(
                                                        i,
                                                        response.body()!!.regions.get(i)
                                                    )
                                                }
                                            }


                                            vehiclesSecondRegionAdapter =
                                                VehiclesSecondRegionAdapter(
                                                    mContext,
                                                    supportFragmentManager,
                                                    regions,
                                                    response.body()!!.currency,
                                                    behaviorConfirm,
                                                    Oldregions,
                                                    regions,
                                                    isScheduleON
                                                )

                                            vehiclesRegionAdapter = VehiclesRegionAdapter(
                                                mContext,
                                                supportFragmentManager,
                                                regions,
                                                response.body()!!.currency,
                                                behaviorConfirm,
                                                Oldregions,
                                                Secondregions,
                                                vehiclesSecondRegionAdapter,
                                                isScheduleON
                                            )

                                            recyclerViewVehicle!!.setAdapter(vehiclesRegionAdapter)
                                            recyclerViewVehicleSecond!!.setAdapter(
                                                vehiclesSecondRegionAdapter
                                            )
                                        }
                                    }

                                    btnConfirmRequestDisabled!!.visibility = View.GONE
                                    if (isScheduleON) {
                                        buttonConfirmSchedule!!.visibility = View.VISIBLE
                                        buttonConfirmRequest!!.visibility = View.GONE
                                    } else {
                                        buttonConfirmRequest!!.visibility = View.VISIBLE
                                        buttonConfirmSchedule!!.visibility = View.GONE
                                    }

                                    if (pathToDropLocationPolyline != null && pathToDropLocationPolyline!!.isVisible) {
                                        Log.e("pathToDropLocationPolyline", "1")
                                    } else {
                                        Log.e("pathToDropLocationPolyline", "4")
                                    }


                                    //changeTimeInMarkerRegion(response.body().getRegions(),0);
                                    val zoomLevel = mMap!!.cameraPosition.zoom.toInt()
                                    //callApiOpenStreetPolyline();
                                    if (mDriverList != null && mDriverList!!.size == 0) {
                                        mDriverList =
                                            response.body()!!.drivers as ArrayList<Driver?>?
                                        for (i in mDriverList!!.indices) {
                                            mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                                                LatLng(
                                                    response.body()!!.drivers.get(i)
                                                        .latitude,
                                                    response.body()!!.drivers.get(i)
                                                        .longitude
                                                )
                                            )
                                            ZoomIcon.setIconAsPerZoomLevelCategory(
                                                "5",
                                                mContext,
                                                zoomLevel,
                                                mDriverList!!.get(i),
                                                null,
                                                null
                                            )
                                        }
                                    } else {
                                        val mCurrentList = ArrayList<Driver?>()
                                        mCurrentList.clear()
                                        for (i in response.body()!!.drivers.indices) {
                                            if (vehiclesRegionAdapter!!.selectedRegion
                                                    .vehicleType == response.body()!!
                                                    .drivers.get(i).vehicleType
                                            ) {
                                                response.body()!!.drivers.get(i).marker =
                                                    addCarMarkerAndGet(
                                                        LatLng(
                                                            response.body()!!.drivers.get(i)
                                                                .latitude,
                                                            response.body()!!.drivers.get(i)
                                                                .longitude
                                                        )
                                                    )
                                                response.body()!!.drivers.get(i).marker.isVisible =
                                                    false
                                                response.body()!!.drivers.get(i).marker.alpha =
                                                    0f

                                                mCurrentList.add(
                                                    response.body()!!.drivers.get(i)
                                                )
                                            }
                                        }

                                        // Remove current marker
                                        for (i in mDriverList!!.indices) {
                                            var isAvailable = false
                                            if (vehiclesRegionAdapter!!.selectedRegion
                                                    .vehicleType == mDriverList!!.get(i)!!
                                                    .vehicleType
                                            ) {
                                                for (j in mCurrentList.indices) {
                                                    if (mDriverList!!.get(i)!!
                                                            .driverId == mCurrentList.get(j)!!
                                                            .driverId
                                                    ) {
                                                        isAvailable = true
                                                        pastLatLngRide = LatLng(
                                                            mDriverList!!.get(i)!!.latitude,
                                                            mDriverList!!.get(i)!!.longitude
                                                        )

                                                        newLatLngRide = LatLng(
                                                            response.body()!!.drivers.get(j)
                                                                .latitude,
                                                            response.body()!!.drivers.get(j)
                                                                .longitude
                                                        )
                                                        updateBusLocation(
                                                            "3",
                                                            pastLatLngRide!!,
                                                            newLatLngRide!!,
                                                            mDriverList!!.get(i)!!.marker
                                                        )
                                                        mDriverList!!.get(i)!!.latitude = response.body()!!.drivers.get(j)
                                                            .latitude
                                                        mDriverList!!.get(i)!!.longitude = response.body()!!.drivers.get(j)
                                                            .longitude
                                                    }
                                                }
                                            }
                                            if (isAvailable) {
                                                Log.e("Priyanshu", "1")
                                                mDriverList!!.get(i)!!.marker.isVisible = true
                                                mDriverList!!.get(i)!!.marker.alpha = 1f
                                            } else {
                                                Log.e("Priyanshu", "2")
                                                val animator: Animator = ObjectAnimator.ofFloat(
                                                    mDriverList!!.get(i)!!.marker,
                                                    "alpha",
                                                    1f,
                                                    0f
                                                )
                                                val finalI = i
                                                animator.addListener(object :
                                                    Animator.AnimatorListener {
                                                    override fun onAnimationEnd(animator: Animator) {
                                                        try {
                                                            if (mDriverList!!.get(finalI)!!
                                                                    .marker != null
                                                            ) {
                                                                mDriverList!!.get(finalI)!!
                                                                    .marker.isVisible = false
                                                                mDriverList!!.get(finalI)!!
                                                                    .marker.alpha = 0f
                                                            }
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }

                                                    override fun onAnimationStart(animator: Animator) {
                                                    }

                                                    override fun onAnimationCancel(animator: Animator) {
                                                    }

                                                    override fun onAnimationRepeat(animator: Animator) {
                                                    }
                                                })
                                                animator.setDuration(500).start()
                                            }
                                        }

                                        // Add New Marker
                                        for (i in mCurrentList.indices) {
                                            var isAvailable = false
                                            for (j in mDriverList!!.indices) {
                                                if (vehiclesRegionAdapter!!.selectedRegion
                                                        .vehicleType == mCurrentList.get(j)!!
                                                        .vehicleType
                                                ) {
                                                    isAvailable = true
                                                }
                                            }
                                            if (!isAvailable) {
                                                Log.e("Priyanshu", "3")
                                                mDriverList!!.add(mCurrentList.get(i))
                                                ObjectAnimator.ofFloat(
                                                    mCurrentList.get(i)!!.marker,
                                                    "alpha",
                                                    0f,
                                                    1f
                                                )
                                            }
                                        }

                                        /*Log.e("InsideLoopp","1");
                                    for (int i = 0; i < mDriverList.size(); i++) {
                                        if(Objects.equals(vehiclesRegionAdapter.getSelectedRegion().getVehicleType(), mDriverList.get(i).getVehicleType())){
                                            Log.e("InsideLoopp","2");
                                            for (int j = 0; j < response.body().getDrivers().size(); j++) {
                                                if(Objects.equals(mDriverList.get(i).getDriverId(), response.body().getDrivers().get(j).getDriverId())){

                                                    Log.e("InsideLoopp","3");
                                                    pastLatLngRide = new LatLng(mDriverList.get(i).getLatitude(),
                                                            mDriverList.get(i).getLongitude());

                                                    newLatLngRide = new LatLng( response.body().getDrivers().get(j).getLatitude(),
                                                            response.body().getDrivers().get(j).getLongitude());
                                                    updateBusLocation("3",pastLatLngRide, newLatLngRide,mDriverList.get(i).getMarker());
                                                    mDriverList.get(i).setLatitude(response.body().getDrivers().get(j).getLatitude());
                                                    mDriverList.get(i).setLongitude(response.body().getDrivers().get(j).getLongitude());
                                                }
                                            }
                                        }
                                        else{
                                            Log.e("Insidee Loop 4779" ,mDriverList.get(i).getVehicleType()+"");
                                            mDriverList.get(i).getMarker().setVisible(false);
                                            mDriverList.get(i).getMarker().setAlpha(0);
                                        }
                                    }*/
                                    }
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body()!!
                                        .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    com.inride.client.Utils.Utils.logoutUser(
                                        mContext,
                                        this@HomeActivity
                                    )
                                    cancelFindDriverETATime()
                                } else if (response.body()!!
                                        .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                                ) {
                                    if (!isDialodShow) {
                                        somethingWentWrongDialog()
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }

                    override fun onFailure(call: Call<RegionFareModel?>, t: Throwable) {
                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                e.printStackTrace()
            }
        }
    }


    private fun hideMarker(v: View, duration: Int) {
        v.animate().alpha(0f).duration = duration.toLong()
    }

    private fun showMarker(v: View, duration: Int) {
        v.animate().alpha(1f).duration = duration.toLong()
    }


    fun updateDriverMarker() {
        Log.e("dsfddsdfds", recyclerViewVehicle!!.visibility.toString() + "")
        Log.e("dsfddsdfds222", recyclerViewVehicleSecond!!.visibility.toString() + "")
        val zoomLevel = mMap!!.cameraPosition.zoom.toInt()
        if (vehiclesRegionAdapter != null) {
            val selectedRegion = vehiclesRegionAdapter!!.selectedRegion

            if (mDriverList!!.size > 0 && selectedRegion.regionName != null) {
                for (i in mDriverList!!.indices) {
                    if (selectedRegion != null && selectedRegion.vehicleType == mDriverList!!.get(
                            i
                        )!!.vehicleType
                    ) {
                        mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                            LatLng(
                                mDriverList!!.get(i)!!.latitude,
                                mDriverList!!.get(i)!!.longitude
                            )
                        )

                        ZoomIcon.setIconAsPerZoomLevelCategory(
                            "6",
                            mContext,
                            zoomLevel,
                            mDriverList!!.get(i),
                            pastLatLngRide,
                            newLatLngRide
                        )
                        // Fade In Fade Out Car Marker
                        ObjectAnimator.ofFloat(mDriverList!!.get(i)!!.marker, "alpha", 0f, 1f)
                            .setDuration(500).start()
                    } else {
                        // Fade Out Car Marker
                        val animator: Animator = ObjectAnimator.ofFloat(
                            mDriverList!!.get(i)!!.marker,
                            "alpha",
                            1f,
                            0f
                        )
                        val finalI = i
                        animator.addListener(object : Animator.AnimatorListener {
                            override fun onAnimationEnd(animator: Animator) {
                                if (mDriverList!!.get(finalI)!!.marker != null) {
                                    mDriverList!!.get(finalI)!!.marker.remove()
                                }
                            }

                            override fun onAnimationStart(animator: Animator) {
                            }

                            override fun onAnimationCancel(animator: Animator) {
                            }

                            override fun onAnimationRepeat(animator: Animator) {
                            }
                        })
                        animator.setDuration(500).start()

                        //ObjectAnimator.ofFloat(mDriverList.get(i).getMarker(), "alpha", 0f, 1f).setDuration(500).start();
                    }
                }
            } else {
                for (i in mDriverList!!.indices) {
                    mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                        LatLng(
                            mDriverList!!.get(i)!!.latitude,
                            mDriverList!!.get(i)!!.longitude
                        )
                    )


                    ZoomIcon.setIconAsPerZoomLevelCategory(
                        "7",
                        mContext,
                        zoomLevel,
                        mDriverList!!.get(i),
                        null,
                        null
                    )
                    val pastLatLng = LatLng(
                        mDriverList!!.get(i)!!.latitude,
                        mDriverList!!.get(i)!!.longitude
                    )

                    mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(pastLatLng)

                    for (j in mDriverList!!.indices) {
                        if (mDriverList!!.get(i)!!.driverId === mDriverList!!.get(j)!!
                                .driverId
                        ) {
                            //Log.e("CarMoveee","chall");
                            val newLatLng = LatLng(
                                mDriverList!!.get(j)!!.latitude,
                                mDriverList!!.get(j)!!.longitude
                            )

                            updateBusLocation(
                                "2",
                                pastLatLng,
                                newLatLng,
                                mDriverList!!.get(i)!!.marker
                            )
                        }
                    }
                }
            }
        }
    }

    fun changeTimeInMarkerRegion(type: String, regions: MutableList<Region?>?, pos: Int) {
        Log.e("changeTimeInMarkerRegion", type)
        val currentLocationz = LatLng(sourceLatitude, sourceLongitude)
        val destLoc = LatLng(destinationLatitude, destinationLongitude)
        var timeToReachCustomer = 0
        var timeToReachDestination = 0
        if (regions != null && regions.size > 0) {
            for (i in regions.indices) {
                if (i == pos) {
                    timeToReachCustomer = regions.get(i)!!.nearestDriverEta
                    timeToReachDestination = regions.get(i)!!.rideTime
                    break
                }
            }
            clearCustomerMarkers()
            if (!isScheduleON) {
                if (regions.get(pos)!!.busy) {
                    addCustomerMarker("1", addCustomerPointNoneA(mMap!!, currentLocationz))
                    addCustomerMarker("2", addCustomerPointNoneB(mMap!!, destLoc))
                } else {
                    addCustomerMarker(
                        "3",
                        addCustomerPointA(mMap!!, currentLocationz, "" + timeToReachCustomer)
                    )

                    val currentTimeNow = Calendar.getInstance()
                    println("Current time now : " + currentTimeNow.getTime())
                    currentTimeNow.add(
                        Calendar.MINUTE,
                        (timeToReachCustomer + timeToReachDestination)
                    )
                    val tenMinsFromNow = currentTimeNow.getTime()
                    val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
                    val currentDateandTime = sdf.format(tenMinsFromNow)
                    addCustomerMarker("4", addCustomerPointB(mMap!!, destLoc, currentDateandTime))
                }
            } else {
                // new Marker aman
                addCustomerMarker(
                    "5",
                    addCustomerSchedulePointA(mMap!!, currentLocationz, "" + timeToReachCustomer)
                )
                val currentTimeNow = Calendar.getInstance()
                println("Current time now : " + currentTimeNow.getTime())
                currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer + timeToReachDestination))
                val tenMinsFromNow = currentTimeNow.getTime()
                val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
                val currentDateandTime = sdf.format(tenMinsFromNow)
                addCustomerMarker("6", addCustomerPointB(mMap!!, destLoc, currentDateandTime))
            }

            //setMarkerBounce(markersCustomers.get(0));
        } else {
            addCustomerMarker("7", addCustomerPointA(mMap!!, currentLocationz, "NA"))
            addCustomerMarker("8", addCustomerPointB(mMap!!, destLoc, "NA"))
        }
    }

    fun changeMarkerRegion(regions: MutableList<Region?>, pos: Int) {
        LatLng(sourceLatitude, sourceLongitude)
        LatLng(destinationLatitude, destinationLongitude)
        var timeToReachCustomer = 0
        var timeToReachDestination = 0
        for (i in regions.indices) {
            if (i == pos) {
                timeToReachCustomer = regions.get(i)!!.nearestDriverEta
                timeToReachDestination = regions.get(i)!!.rideTime
                break
            }
        }
        clearCustomerMarkers()

        /*if(regions.get(pos).getBusy()){
                    addCustomerMarker(addCustomerPointNoneA(mMap,currentLocationz));
                    addCustomerMarker(addCustomerPointNoneB(mMap,destLoc));
                }else{
                    addCustomerMarker(addCustomerPointA(mMap,currentLocationz,""+timeToReachCustomer));
                    Calendar currentTimeNow = Calendar.getInstance();
                    System.out.println("Current time now : " + currentTimeNow.getTime());
                    currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer+timeToReachDestination) );
                    Date tenMinsFromNow = currentTimeNow.getTime();
                    SimpleDateFormat sdf = new SimpleDateFormat("hh:mm", Locale.getDefault());
                    String currentDateandTime = sdf.format(tenMinsFromNow);
                    addCustomerMarker(addCustomerPointB(mMap,destLoc,currentDateandTime));
                }*/
    }


    fun addCustomerPointB(map: GoogleMap, latLng: LatLng, time: String?): Marker? {
        val poolMarkerOptionEnd = MarkerOptions()
        poolMarkerOptionEnd.title("End")
        poolMarkerOptionEnd.position(latLng)
        poolMarkerOptionEnd.zIndex(2.0f)
        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
        poolMarkerOptionEnd.icon(
            BitmapDescriptorFactory.fromBitmap(
                getArriveTextBitmapSvg(
                    mContext,
                    mContext.getString(R.string.arrived_by) + "" + time,
                    15
                )
            )
        )

        return map.addMarker(poolMarkerOptionEnd)
    }

    fun addCustomerSchedulePointA(map: GoogleMap, latLng: LatLng, time: String?): Marker? {
        val poolMarkerOptionEnd = MarkerOptions()
        poolMarkerOptionEnd.title("Start")
        poolMarkerOptionEnd.position(latLng)
        poolMarkerOptionEnd.zIndex(2.0f)
        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
        poolMarkerOptionEnd.icon(
            BitmapDescriptorFactory.fromBitmap(
                getScheduleDateTextBitmapSvg(mContext, scheduleDateTime, 15)
            )
        )

        return map.addMarker(poolMarkerOptionEnd)
    }

    fun addCustomerPointA(map: GoogleMap, latLng: LatLng, time: String?): Marker? {
        val poolMarkerOptionStart = MarkerOptions()
        poolMarkerOptionStart.title("Pickup location")
        poolMarkerOptionStart.position(latLng)
        poolMarkerOptionStart.zIndex(2.0f)
        // poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, time, 16)));
        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(time)))
        return map.addMarker(poolMarkerOptionStart)
    }

    fun addCustomerPointNoneA(map: GoogleMap, latLng: LatLng): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .title(getString(R.string.current_location))
            .snippet("Thinking of finding some thing...")
            .icon(bitmapDescriptorFromVector(mContext, R.drawable.ic_source_no_driver))

        return map.addMarker(markerOptions)
    }

    fun addSourceSetOnMapMarker(map: GoogleMap, latLng: LatLng): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .icon(bitmapDescriptorFromVector(mContext, R.drawable.ic_setmap_source))

        return map.addMarker(markerOptions)
    }

    fun addCurrentLocationMarker(map: GoogleMap, latLng: LatLng): Marker? {
        Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latLng.latitude.toString() + "")
        Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, latLng.longitude.toString() + "")


        val markerOptions = MarkerOptions().position(latLng)
            .title(getString(R.string.current_location))
            .snippet("Current")
            .icon(bitmapDescriptorFromVector(mContext, R.drawable.current_location_pin))
        return map.addMarker(markerOptions)
    }

    private fun bitmapDescriptorFromVector(context: Context, vectorResId: Int): BitmapDescriptor {
        val vectorDrawable = ContextCompat.getDrawable(mContext, vectorResId)
        vectorDrawable!!.setBounds(
            0,
            0,
            vectorDrawable!!.intrinsicWidth,
            vectorDrawable!!.intrinsicHeight
        )
        val bitmap = Bitmap.createBitmap(
            vectorDrawable!!.intrinsicWidth,
            vectorDrawable!!.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        vectorDrawable.draw(canvas)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    fun addCustomerPointNoneB(map: GoogleMap, latLng: LatLng): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .title(getString(R.string.current_location))
            .snippet("Thinking of finding some thing...")
            .icon(bitmapDescriptorFromVector(mContext, R.drawable.ic_destination_no_driver))

        return map.addMarker(markerOptions)
    }

    private val markersCustomers: ArrayList<Marker> = ArrayList<Marker>()

    fun clearCustomerMarkers() {
        for (marker in markersCustomers!!) {
            marker.remove()
        }
        markersCustomers.clear()
    }

    private fun addCustomerMarker(type: String?, marker: Marker?) {
        Log.e("MarkerAdd", "ADD---" + type)
        markersCustomers!!.add(marker!!)
    }

    private val markersCurrentLocation = ArrayList<Marker>()

    private fun clearCurrentLocationMarker() {
        for (marker in markersCurrentLocation) {
            marker.remove()
        }
        markersCurrentLocation.clear()
    }

    private fun addCurrentLocationList(marker: Marker?) {
        markersCurrentLocation.add(marker!!)
    }


    fun getTextBitmap(context: Context, text: String?, fontSize: Int): Bitmap {
// ic_centre_pin_big
        min(ASSL.Xscale(), ASSL.Yscale())
        val textView = TextView(context)
        val textToWrite = if (text == null) "--" else text
        textView.text = textToWrite

        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (2 * fontSize.toFloat()).toInt().toFloat())
        val typeface = ResourcesCompat.getFont(mContext, R.font.poppins_semibold)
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

        //amnmarker
        val shape = context.resources.getDrawable(R.drawable.marker_newpink)
        shape.setBounds(0, 0, bmpText.width, bmpText.height)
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

    private fun createStoreMarker(time: String?): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.store_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        val markerRating = markerLayout.findViewById<View?>(R.id.marker_text) as TextView
        markerImage.setImageResource(R.drawable.marker_newpink)
        markerRating.text = time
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

    private fun getScheduleDateTextBitmapSvg(
        context: Context?,
        text: String?,
        fontSize: Int
    ): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.schedule_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        val markerRating = markerLayout.findViewById<View?>(R.id.marker_text) as TextView
        markerImage.setImageResource(R.drawable.ic_schedule_marker)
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
        val typeface = ResourcesCompat.getFont(mContext, R.font.poppins_semibold)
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

    fun changeConfirmButtonName(name: String?) {
        if (!isScheduleON) {
            buttonConfirmRequest!!.text = getResources().getString(R.string.select) + " " + name
            llPaymentDialog!!.visibility = View.VISIBLE
            llPromoCode!!.visibility = View.VISIBLE
            Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip2")
            checkPromoAppliedStrip()
            setupCurrentLocationButton()
            updateDriverMarker()
        } else {
            buttonConfirmSchedule!!.text = getResources().getString(R.string.Now) + " " + name
            llPaymentDialog!!.visibility = View.VISIBLE
            llPromoCode!!.visibility = View.GONE
            relPromoCodeView!!.visibility = View.GONE
            updateDriverMarker()
        }
    }

    private fun checkPromoAppliedStrip() {
        if (Preferences.get(mContext, Preferences.KEY_PROMO_SETTING) != "") {
            val gsonpromo = GsonBuilder().create()
            val promoSetting = gsonpromo.fromJson<PromoSetting>(
                Preferences.get(
                    mContext,
                    Preferences.KEY_PROMO_SETTING
                ), object : TypeToken<PromoSetting?>() {
                }.type
            )

            if (promoSetting.promo_id != 0) {
                appliedPromo = 0
                relPromoCodeView!!.visibility = View.VISIBLE
                tvEnterCode!!.text = mContext.getString(R.string.enter_code)
                tvCouponCodeTitle!!.text = promoSetting.promo_title
                tvCouponCodeDesc!!.text = promoSetting.promo_desc
                if (promoSetting.promo_icon != null && promoSetting.promo_icon != "") {
                    Picasso.get().load(promoSetting.promo_icon)
                        .placeholder(R.drawable.discount)
                        .into(imgPromoIcon)
                } else {
                    Picasso.get().load(R.drawable.discount)
                        .placeholder(R.drawable.discount)
                        .into(imgPromoIcon)
                }
                tvCouponCodeDesc!!.text = promoSetting.promo_desc
                setupGoogleMap(800)
            } else {
                relPromoCodeView!!.visibility = View.GONE
            }
        }
    }

    /** ////// ************** Place Picker ******************////////////// */
    private fun callGetCityApiOnSetOnMap(selectedLat: Double, selectLong: Double) {
        selectedLatSetOnMap = selectedLat
        selectedLongSetOnMap = selectLong

        filterReverseGeoCodeData(false, true)
    }

    fun addSetOnMapMarker(latLng: LatLng): Marker? {
        val poolMarkerOptionStart = MarkerOptions()
        poolMarkerOptionStart.title("Pickup location")
        poolMarkerOptionStart.position(latLng)
        poolMarkerOptionStart.zIndex(2.0f)
        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker_marker))

        return mMap!!.addMarker(poolMarkerOptionStart)
    }

    fun openSourcePickerFroFindDriverScreen() {
        //addSourceSetOnMapMarker(mMap,markersCustomers.get(0).getPosition());

        isFromMarkerClick = true
        this@HomeActivity.currentEditFocus = true
        manageState =
            ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER // Open Set on Map click on source
        /*clearCustomerMarkers();
        if(pathToDropLocationPolyline!= null){
            pathToDropLocationPolyline.remove();
        }*/
        if (markersCustomers != null && markersCustomers.size > 0) {
            markersCustomers.get(0).isVisible = false
            markersCustomers.get(1).isVisible = false
        }
        if (pathToDropLocationPolyline != null) {
            pathToDropLocationPolyline!!.isVisible = false
        }
        Log.e("MapPadding", "9")
        mMap!!.setPadding(0, 0, 0, 0)

        whereToLayout!!.setVisibility(View.GONE)
        menuImgView!!.visibility = View.GONE
        imgCurrentLocation!!.visibility = View.GONE
        google_logo!!.visibility = View.GONE
        txt_main_heading!!.visibility = View.GONE
        relativeFindDriver!!.visibility = View.GONE
        llPlacePickerMain!!.visibility = View.VISIBLE
        markerImage!!.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source))

        mMap!!.cameraPosition.zoom.toInt()
        val currentLocation = LatLng(sourceLatitude, sourceLongitude)
        //mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, zoomLevel));
        Handler().postDelayed(object : Runnable {
            override fun run() {
                mMap!!.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f),
                    500,
                    null
                )
            }
        }, 500)

        btnConfirmDestinationOnSetOnMap!!.text = getString(R.string.confirm_location)
    }

    fun openDestinationPickerFroFindDriverScreen() {
        isFromMarkerClick = true
        this@HomeActivity.currentEditFocus = false
        manageState = ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER
        // Open Set on Map click on destination


        if (markersCustomers != null && markersCustomers.size > 0) {
            markersCustomers.get(0).isVisible = false
            markersCustomers.get(1).isVisible = false
        }
        if (pathToDropLocationPolyline != null) {
            pathToDropLocationPolyline!!.isVisible = false
        }

        Log.e("MapPadding", "10")
        mMap!!.setPadding(0, 0, 0, 0)

        Log.e("longtitude", destinationLatitude.toString() + "")
        whereToLayout!!.setVisibility(View.GONE)
        imgCurrentLocation!!.visibility = View.GONE
        google_logo!!.visibility = View.GONE
        menuImgView!!.visibility = View.GONE
        txt_main_heading!!.visibility = View.GONE
        relativeFindDriver!!.visibility = View.GONE
        llPlacePickerMain!!.visibility = View.VISIBLE
        val currentLocation = LatLng(destinationLatitude, destinationLongitude)
        mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f))
        Handler().postDelayed(object : Runnable {
            override fun run() {
                mMap!!.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f),
                    500,
                    null
                )
            }
        }, 500)
        markerImage!!.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination))
        btnConfirmDestinationOnSetOnMap!!.text = getString(R.string.confirm_destination)
    }

    override fun onMarkerClick(marker: Marker): Boolean {
        if (markersCustomers != null && markersCustomers.size > 0 && markersCustomers.get(0) == marker) {
            openSourcePickerFroFindDriverScreen()
        } else if (markersCustomers != null && markersCustomers.size > 0 && markersCustomers.get(1) == marker) {
            openDestinationPickerFroFindDriverScreen()
        }
        return false
    }


    var checkDriveStatusTimer: Timer? = null
    var checkDriveStatusTimerTaskETA: TimerTask? = null

    fun checkDriveStatusTimerStart() {
        val timer = Preferences.get(mContext, Preferences.KEY_CUSTOMER_LOCATION_TIMER)
        val initialTimer = timer.toInt()
        try {
            checkDriveStatusTimer = Timer()
            checkDriveStatusTimerTaskETA = object : TimerTask() {
                override fun run() {
                    try {
                        callCheckStatus()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            checkDriveStatusTimer!!.scheduleAtFixedRate(
                checkDriveStatusTimerTaskETA,
                initialTimer.toLong(),
                initialTimer.toLong()
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelDriveStatusETATime() {
        try {
            if (checkDriveStatusTimerTaskETA != null) {
                checkDriveStatusTimerTaskETA!!.cancel()
                checkDriveStatusTimerTaskETA = null
            }
            if (checkDriveStatusTimer != null) {
                checkDriveStatusTimer!!.cancel()
                checkDriveStatusTimer!!.purge()
                checkDriveStatusTimer = null
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callCheckStatus() {
        Log.w("callCheckStatusAPI", "callCheckStatus")

        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put("latitude", currentLatitude.toString() + "")
                params.put("longitude", currentLongitude.toString() + "")

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.isInRide(params)
                resultCall.enqueue(object : Callback<IsInRideModel?> {
                    override fun onResponse(
                        call: Call<IsInRideModel?>,
                        response: Response<IsInRideModel?>
                    ) {
                        try {
                            if (response.body()!!.flag == 200) {
                                if (response.body()!!.data.isInRide) {
                                    callApiLoginAccessToken()
                                }
                            } else if (response.body()!!
                                    .flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body()!!
                                    .flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                com.inride.client.Utils.Utils.logoutUser(
                                    mContext,
                                    this@HomeActivity
                                )
                                cancelFindDriverETATime()
                            } else if (response.body()!!
                                    .flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()
                            ) {
                                if (!isDialodShow) {
                                    somethingWentWrongDialog()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<IsInRideModel?>, t: Throwable) {
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun callApiLoginAccessToken() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
                val params = HashMap<String, String>()
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("device_name", MyApplication.getInstance().deviceName())
                params.put("os_version", MyApplication.getInstance().osVersion())
                params.put("country", MyApplication.getInstance().country())
                params.put("latitude", "" + lat)
                params.put("longitude", "" + longt)
                // params.put("client_id", Config.getAutosClientId());
                params.put("login_type", "0")

                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));
                HomeUtil().putDefaultParams(params)
                Log.i("OTPparams", "" + JSONObject(params as Map<Any, Any>))
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val resultCall = apiInterface.getUserCurrentStatus(params)
                resultCall.enqueue(object : Callback<RideStatusResponse?> {
                    override fun onResponse(
                        call: Call<RideStatusResponse?>,
                        response: Response<RideStatusResponse?>
                    ) {
                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == response.body()!!
                                .flag
                        ) {
                            val gson = Gson()
                            gson.toJson(response.body())
                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
                            if (response.body()!!.lastEngagementInfo != null &&
                                (response.body()!!.flag == 132 || response.body()!!
                                    .flag == 105)
                            ) {
                                val lastEngagementInfo =
                                    response.body()!!.lastEngagementInfo.get(0)
                                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status || EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status) {
                                    cancelFindDriverETATime()
                                    Preferences.save(
                                        mContext,
                                        Preferences.LAST_ENGAGEMENT_DATA,
                                        mLastEngagmentData
                                    )
                                    val i = Intent(mContext, ArrvingDriverActivity::class.java)
                                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(i)
                                } else {
                                    cancelFindDriverETATime()
                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                    Handler().postDelayed(Runnable {
                                        val intent = Intent(mContext, HomeActivity::class.java)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        startActivity(intent)
                                    }, 1000)
                                }
                            } else if (response.body() != null &&
                                response.body()!!.flag == 134
                            ) {
                                cancelFindDriverETATime()
                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                val lastRide = response.body()!!.lastRide
                                val mLastRideData = gson.toJson(lastRide)
                                Preferences.save(
                                    mContext,
                                    Preferences.LAST_RIDE_DATA,
                                    mLastRideData
                                )

                                ArrvingDriverActivity.cancelETATime()
                                val intent = Intent(mContext, RatingScreenActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(intent)
                            } else {
                                cancelFindDriverETATime()
                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                Handler().postDelayed(Runnable {
                                    val intent = Intent(mContext, HomeActivity::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(intent)
                                }, 1000)
                            }
                        } else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == (if (response.body() != null) response.body()!!
                                .flag else null)
                        ) {
                            val gson = Gson()
                            if (Preferences.get(mContext, Preferences.ENCRYPTION_URLS)
                                    .contains("get_current_user_status")
                            ) {
                                val decryptedData =
                                    EncryptionUtils.decrypt(response.body()!!.encryptData)
                                val mDataResponse = gson.fromJson<RideStatusResponse>(
                                    decryptedData,
                                    RideStatusResponse::class.java
                                )
                                Log.e("EVI===", decryptedData + "")
                                decryptedDataGetCurrentUserStatus(mDataResponse)
                                //response.body().setData(mDataResponse);
                            }
                        } else if (response.body() != null &&
                            response.body()!!.flag == 134
                        ) {
                            cancelFindDriverETATime()
                            val gson = Gson()
                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                            val lastRide = response.body()!!.lastRide
                            val mLastRideData = gson.toJson(lastRide)
                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
                            ArrvingDriverActivity.cancelETATime()
                            val intent = Intent(mContext, RatingScreenActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                        } else if (response.body()!!.flag == 101 || response.body()!!
                                .flag == 401
                        ) {
                            cancelFindDriverETATime()
                            Toast.makeText(
                                mContext,
                                response.body()!!.error,
                                Toast.LENGTH_SHORT
                            ).show()
                            val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
                            intent.putExtra("no_anim", "yes")
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            mContext.startActivity(intent)
                        }
                    }

                    override fun onFailure(call: Call<RideStatusResponse?>, t: Throwable) {
                        t.printStackTrace()
                        //	Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    // Search Autocomplete
    private fun filterSearchAutocompleteApi(searchKey: String?, sourceType: String?) {
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(mContext, Preferences.KEY_SEARCH_SEQUANCE)
        if (!geoCodeSequenceData.equals("", ignoreCase = true)) {
            val reversePriorityListType = object : TypeToken<ArrayList<ReverseApiPriority?>?>() {
            }.type
            // ArrayList<ReverseApiPriority> mapPolylineList = gson.fromJson(geoCodeSequenceData, reversePriorityListType);
            val modify = gson.fromJson<ArrayList<ReverseApiPriority?>>(
                geoCodeSequenceData,
                reversePriorityListType
            )

            val linePosition = 0
            if (modify.size > 0) {
                val mapName = modify.get(0)!!.mapName
                var urlToCall = modify.get(0)!!.info.url
                if (mapName.equals("ONPREMISES", ignoreCase = true)) {
                    Log.e("filterSearch", "GOOGLE")
                    urlToCall = urlToCall + "" + searchKey
                    callSearchOpenPremises(linePosition, modify, urlToCall, sourceType)
                } else if (mapName.equals("GOOGLE", ignoreCase = true)) {
                    Log.e("filterSearch", "GoogleAPI")
                    val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                    val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                    val langugage = Preferences.get(this, Preferences.KEY_LANGUAGE)
                    val googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY)
                    val location = lat + "," + longt

                    urlToCall =
                        urlToCall + "input=" + searchKey + "&location=" + location + "&radius=100&language=" + langugage + "&key=" + googleMapKey
                    callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType)
                } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                    urlToCall = urlToCall + "" + searchKey
                    callSearchSelfServer(linePosition, modify, urlToCall, sourceType)
                    Log.e("filterSearch", "SELFAPI")
                }
            }
        }
    }

    private fun callSearchOpenPremises(
        position: Int, modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?, sourceType: String?
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.searchAutoCompleteOpenPremises(urlToCall)

                resultCall.enqueue(object : Callback<JsonArray?> {
                    override fun onResponse(
                        call: Call<JsonArray?>,
                        response: Response<JsonArray?>
                    ) {
                        try {
                            val jsonArray = JSONArray(response.body().toString())
                            val selfServerSearchList = ArrayList<SelfServerSearchModel?>()
                            if (jsonArray.length() == 0) {
                            } else {
                                for (i in 0..<jsonArray.length()) {
                                    val jsonObject = jsonArray.getJSONObject(i)
                                    val selfServerSearchModel = SelfServerSearchModel()
                                    selfServerSearchModel.setAddress_name(jsonObject.getString("display_name"))
                                    selfServerSearchModel.setLat(jsonObject.getString("lat"))
                                    selfServerSearchModel.setLon(jsonObject.getString("lon"))
                                    selfServerSearchList.add(selfServerSearchModel)
                                }
                            }
                            val selfSearchAutocompleteAdapter = SelfSearchAutocompleteAdapter(
                                mContext,
                                selfServerSearchList,
                                sourceType
                            )
                            recyclerAutoCompleteSearch!!.setAdapter(selfSearchAutocompleteAdapter)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callSearchAfterFail(position, modify, urlToCall, sourceType)
                        }
                    }

                    override fun onFailure(call: Call<JsonArray?>, t: Throwable) {
                        Toast.makeText(
                            mContext,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                callSearchAfterFail(position, modify, urlToCall, sourceType)
            }
        }
    }

    private fun callSearchSelfServer(
        position: Int, modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?, sourceType: String?
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.searchAutoComplete(urlToCall)

                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val selfServerSearchList = ArrayList<SelfServerSearchModel?>()
                            val mObj = JSONObject(response.body().toString())
                            val jsonArray = mObj.getJSONArray("data")
                            if (jsonArray.length() == 0) {
                            } else {
                                for (i in 0..<jsonArray.length()) {
                                    val jsonObject = jsonArray.getJSONObject(i)
                                    val selfServerSearchModel = SelfServerSearchModel()
                                    selfServerSearchModel.setAddress_name(jsonObject.getString("display_name"))
                                    selfServerSearchModel.setLat(jsonObject.getString("lat"))
                                    selfServerSearchModel.setLon(jsonObject.getString("lon"))
                                    selfServerSearchList.add(selfServerSearchModel)
                                }
                            }
                            val selfSearchAutocompleteAdapter = SelfSearchAutocompleteAdapter(
                                mContext,
                                selfServerSearchList,
                                sourceType
                            )
                            recyclerAutoCompleteSearch!!.setAdapter(selfSearchAutocompleteAdapter)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callSearchAfterFail(position, modify, urlToCall, sourceType)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        Toast.makeText(
                            mContext,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                callSearchAfterFail(position, modify, urlToCall, sourceType)
            }
        }
    }

    private fun callSearchAfterFail(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            println("Position is greater than the list size.")
        } else {
            val mapName = modify.get(updatePosition)!!.mapName
            if (mapName.equals("ONPREMISES", ignoreCase = true)) {
                Log.e("filterSearch", "ONPREMISES")
                callSearchOpenPremises(updatePosition, modify, urlToCall, sourceType)
            } else if (mapName.equals("GOOGLE", ignoreCase = true)) {
                Log.e("filterSearch", "GoogleAPI")
                callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType)
            } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                callSearchSelfServer(updatePosition, modify, urlToCall, sourceType)
                Log.e("filterSearch", "SELFAPI")
            }
        }
    }

    private fun callGoogleMapAutoComplete(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getGoogleMapClient().create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.searchAutoComplete(urlToCall)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val g_son = GsonBuilder().create()
                            val myJson = g_son.toJson(mObj.toString())
                            Log.i("SearchResponse", "" + myJson)
                            val placesAutocompleteResponse =
                                GsonBuilder().create().fromJson<PlacesAutocompleteResponse>(
                                    mObj.toString(),
                                    PlacesAutocompleteResponse::class.java
                                )

                            val googleMapAutocompleteAdapter = GoogleMapAutocompleteAdapter(
                                mContext,
                                placesAutocompleteResponse.predictions as ArrayList<Prediction?>?,
                                sourceType
                            )
                            recyclerAutoCompleteSearch!!.setAdapter(googleMapAutocompleteAdapter)
                        } catch (e: Exception) {
                            callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                    }
                })
            } catch (e: Exception) {
                callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                e.printStackTrace()
            }
        }
    }

    private fun showPromoCode() {
        val bottomSheetDialogPromocode = BottomSheetDialog(this, R.style.DialogStyle)
        bottomSheetDialogPromocode.setContentView(R.layout.dialog_promo_code)
        val btnApplyCode = bottomSheetDialogPromocode.findViewById<TextView?>(R.id.btnApplyCode)
        val btnApplyCodeDisable =
            bottomSheetDialogPromocode.findViewById<TextView?>(R.id.btnApplyCodeDisable)
        val tvError = bottomSheetDialogPromocode.findViewById<TextView?>(R.id.tvError)
        val imgClose = bottomSheetDialogPromocode.findViewById<ImageView?>(R.id.imgClose)
        val etPromocode = bottomSheetDialogPromocode.findViewById<EditText?>(R.id.etPromocode)
        val pdLoading = bottomSheetDialogPromocode.findViewById<ProgressBar?>(R.id.pdLoading)

        etPromocode!!.requestFocus()
        bottomSheetDialogPromocode.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED)
        bottomSheetDialogPromocode.setCanceledOnTouchOutside(false)
        bottomSheetDialogPromocode.setCancelable(false)
        btnApplyCode!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (etPromocode.text.toString() == "") {
                    etPromocode.error = mContext.getString(R.string.enter_code)
                } else {
                    callApiEnterPromoCode(
                        bottomSheetDialogPromocode,
                        tvError!!,
                        pdLoading!!,
                        btnApplyCode!!,
                        etPromocode!!.text.toString()
                    )
                }
            }
        })
        etPromocode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
            }

            override fun afterTextChanged(editable: Editable) {
                if (editable.toString().length > 0) {
                    btnApplyCodeDisable!!.visibility = View.GONE
                    btnApplyCode.visibility = View.VISIBLE
                } else {
                    btnApplyCodeDisable!!.visibility = View.VISIBLE
                    btnApplyCode.visibility = View.GONE
                }
            }
        })
        imgClose!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                bottomSheetDialogPromocode.dismiss()
            }
        })
        bottomSheetDialogPromocode.show()
    }

    private fun showFireAnimation() {
        firework_new!!.visibility = View.VISIBLE
        Handler().postDelayed(object : Runnable {
            override fun run() {
                firework_new!!.visibility = View.GONE
            }
        }, 1500)
    }

    private fun callApiEnterPromoCode(
        bottomSheetDialog: BottomSheetDialog,
        tvError: TextView,
        progressBar: ProgressBar,
        btnApplyCode: TextView,
        mCode: String?
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                progressBar.visibility = View.VISIBLE
                btnApplyCode.visibility = View.GONE
                tvError.visibility = View.GONE
                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
                val params = HashMap<String, String>()
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("code", mCode ?: "")
                HomeUtil().putDefaultParams(params)
                Log.i("OTPparams", "" + JSONObject(params as Map<Any, Any>))
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val resultCall = apiInterface.enterPromoCode(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        progressBar.visibility = View.GONE
                        btnApplyCode.visibility = View.VISIBLE

                        try {
                            val jObj = JSONObject(response.body().toString())
                            if (jObj.getInt("flag") == 200) {
                                jObj.getString("message")
                                val jsonObject = jObj.getJSONObject("data")
                                appliedPromo = jsonObject.getInt("applied_promo_id")
                                tvEnterCode!!.text = mContext.getString(R.string.coupon_applied_new)
                                relPromoCodeView!!.visibility = View.GONE
                                tvError.setTextColor(mContext.getColor(R.color.green))
                                tvError.visibility = View.VISIBLE
                                tvError.text = jObj.getString("message")
                                bottomSheetDialog.dismiss()
                                showFireAnimation()
                                callApiGetRegionFare()
                            } else if (jObj.getInt("flag") == 103) {
                                tvError.setTextColor(mContext.getColor(R.color.red))
                                tvError.visibility = View.VISIBLE
                                tvError.text = jObj.getString("message")
                            } else if (jObj.getInt("flag") == 101 || jObj.getInt("flag") == 401) {
                                Toast.makeText(mContext, "Session expired", Toast.LENGTH_SHORT)
                                    .show()
                                val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
                                intent.putExtra("no_anim", "yes")
                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                mContext.startActivity(intent)
                            }
                        } catch (e: Exception) {
                            Toast.makeText(
                                mContext,
                                getString(R.string.some_error_occured),
                                Toast.LENGTH_SHORT
                            ).show()
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        progressBar.visibility = View.GONE
                        btnApplyCode.visibility = View.VISIBLE
                        t.printStackTrace()
                        //	Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    }
                })
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                btnApplyCode.visibility = View.VISIBLE
                e.printStackTrace()
            }
        }
    }

    private fun callApiStartBid(
        mRegionObj: Region,
        enteredAmount: Double?,
        buttonConfirmRequest: TextView
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("ride_distance", mRegionObj.rideDistance.toString() + "")
                params.put("latitude", sourceLatitude.toString() + "")
                params.put("op_drop_latitude", destinationLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + ""
                )

                if (Preferences.get(mContext, Preferences.KEY_SOURCE_NAME_SHORT)
                        .equals("", ignoreCase = true)
                ) {
                    params.put(
                        "short_picup_address",
                        Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + ""
                    )
                } else {
                    params.put(
                        "short_picup_address",
                        Preferences.get(mContext, Preferences.KEY_SOURCE_NAME_SHORT) + ""
                    )
                }


                if (Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_SHORT)
                        .equals("", ignoreCase = true)
                ) {
                    params.put(
                        "short_drop_address",
                        Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                    )
                } else {
                    params.put(
                        "short_drop_address",
                        Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_SHORT) + ""
                    )
                }


                if (appliedPromo != 0) {
                    params.put("promo_to_apply", appliedPromo.toString() + "")
                    params.put("promo_applied", "1")
                } else {
                    params.put("promo_to_apply", "-1")
                    params.put("promo_applied", "0")
                }
                params.put("ride_time", "20")
                params.put("op_drop_longitude", destinationLongitude.toString() + "")
                params.put("longitude", sourceLongitude.toString() + "")
                params.put("region_id", mRegionObj.regionId.toString() + "")
                params.put("customer_vat", mRegionObj.vehicleTax.toString() + "")
                params.put("fare", enteredAmount.toString() + "")
                params.put("customer_base_fare", mRegionObj.fare.toString() + "")
                params.put(
                    "current_latitude",
                    Preferences.get(mContext, Preferences.KEY_LATITUDE) + ""
                )
                params.put(
                    "current_longitude",
                    Preferences.get(mContext, Preferences.KEY_LONGITUDE) + ""
                )
                params.put(
                    "payment_preference",
                    Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE) + ""
                )
                if (mRegionObj.bidding_structure != null && mRegionObj.bidding_structure != "") {
                    params.put("bidding_structure", mRegionObj.bidding_structure + "")
                }

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.startBid(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())
                            if (jObj.getInt("flag") == 200) {
                                //dialogOffer.dismiss();
                                val mJSonObj = jObj.getJSONObject("data")
                                val sessionId = mJSonObj.getInt("session_id")

                                val i = Intent(mContext, StartBidActivity::class.java)
                                i.putExtra("isFromFindDriver", true)
                                i.putExtra("sessionId", sessionId)
                                i.putExtra(
                                    "drop_location_address",
                                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                                )
                                i.putExtra(
                                    "ride_distance",
                                    mRegionObj.rideDistance.toString() + ""
                                )
                                i.putExtra("latitude", sourceLatitude)
                                i.putExtra("op_drop_latitude", destinationLatitude)
                                i.putExtra(
                                    "pickup_location_address",
                                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + ""
                                )
                                i.putExtra("ride_time", mRegionObj.rideTime.toString() + "")
                                i.putExtra(
                                    "driver_eta_time",
                                    mRegionObj.nearestDriverEta.toString() + ""
                                )
                                i.putExtra("op_drop_longitude", destinationLongitude)
                                i.putExtra("longitude", sourceLongitude)
                                i.putExtra("maxFare", (mRegionObj.maxFare.toDouble()))
                                i.putExtra("minFare", (mRegionObj.minFare as Double))
                                i.putExtra("enteredAmount", enteredAmount)
                                i.putExtra("fare_interval", mRegionObj.fareInterval)
                                i.putExtra("mainFare", mRegionObj.fare.toString() + "")
                                i.putExtra("currency", mCurrency)
                                i.putExtra("region_id", mRegionObj.regionId)
                                if (appliedPromo != 0) {
                                    i.putExtra("promo_to_apply", appliedPromo.toString() + "")
                                    i.putExtra("promo_applied", "1")
                                } else {
                                    i.putExtra("promo_to_apply", "-1")
                                    i.putExtra("promo_applied", "0")
                                }

                                if (mRegionObj.bidding_structure != null && mRegionObj.bidding_structure != "") {
                                    i.putExtra(
                                        "bidding_structure",
                                        mRegionObj.bidding_structure
                                    )
                                }

                                startActivity(i)

                                // finish();
                                // bottomSheetDialog.dismiss();
                            } else if (jObj.getInt("flag") == 426) {
                                buttonConfirmRequest.visibility = View.VISIBLE
                                val `in` = Intent()
                                `in`.putExtra("msg", jObj.getString("message") + "")
                                setResult(1001, `in`)
                                //   finish();
                                //lowWalletDialog(jObj.getString("message"));
                            } else if (jObj.getInt("flag") == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                jObj.getInt("flag") == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                com.inride.client.Utils.Utils.logoutUser(
                                    mContext,
                                    this@HomeActivity
                                )
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                buttonConfirmRequest.visibility = View.VISIBLE
                                if (!isDialodShow) {
                                    somethingWentWrongDialog()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        buttonConfirmRequest.visibility = View.VISIBLE
                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                buttonConfirmRequest.visibility = View.VISIBLE
                e.printStackTrace()
                if (!isDialodShow) {
                    somethingWentWrongDialog()
                }
            }
        }
    }


    private fun callApiStartBidHourly(mRegionObj: Region, buttonConfirmRequest: TextView) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params.put("client_id", "EEBUOvQq7RRJBxJm")
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                params.put(
                    "drop_location_address",
                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                )
                params.put("ride_distance", mRegionObj.rideDistance.toString() + "")
                params.put("latitude", sourceLatitude.toString() + "")
                params.put("op_drop_latitude", destinationLatitude.toString() + "")
                params.put(
                    "pickup_location_address",
                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + ""
                )
                params.put("promo_to_apply", "-1")
                params.put("promo_applied", "0")

                params.put("ride_time", "20")
                params.put("op_drop_longitude", destinationLongitude.toString() + "")
                params.put("longitude", sourceLongitude.toString() + "")
                params.put("region_id", mRegionObj.regionId.toString() + "")
                params.put("customer_vat", mRegionObj.vehicleTax.toString() + "")
                params.put("customer_base_fare", mRegionObj.fare.toString() + "")
                params.put(
                    "current_latitude",
                    Preferences.get(mContext, Preferences.KEY_LATITUDE) + ""
                )
                params.put(
                    "current_longitude",
                    Preferences.get(mContext, Preferences.KEY_LONGITUDE) + ""
                )
                params.put(
                    "payment_preference",
                    Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE) + ""
                )
                if (mRegionObj.bidding_structure != null && mRegionObj.bidding_structure != "") {
                    params.put("bidding_structure", mRegionObj.bidding_structure + "")
                }

                params.put("fare", mRegionObj.slot_fare + "")
                params.put("slot_matched", mRegionObj.selected_slot_matched.toString() + "")
                params.put("slot_hour", mRegionObj.slot_hour + "")

                if (Preferences.get(mContext, Preferences.KEY_SOURCE_NAME_SHORT)
                        .equals("", ignoreCase = true)
                ) {
                    params.put(
                        "short_picup_address",
                        Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + ""
                    )
                } else {
                    params.put(
                        "short_picup_address",
                        Preferences.get(mContext, Preferences.KEY_SOURCE_NAME_SHORT) + ""
                    )
                }

                if (Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_SHORT)
                        .equals("", ignoreCase = true)
                ) {
                    params.put(
                        "short_drop_address",
                        Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                    )
                } else {
                    params.put(
                        "short_drop_address",
                        Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_SHORT) + ""
                    )
                }

                HomeUtil().putDefaultParams(params)
                Log.i("FindADriver-Prams", "" + JSONObject(params as Map<Any, Any>))

                val resultCall = apiInterface.startBid(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())
                            if (jObj.getInt("flag") == 200) {
                                //dialogOffer.dismiss();
                                val mJSonObj = jObj.getJSONObject("data")
                                val sessionId = mJSonObj.getInt("session_id")

                                val i = Intent(mContext, StartBidActivity::class.java)
                                i.putExtra("isFromFindDriver", true)
                                i.putExtra("sessionId", sessionId)
                                i.putExtra(
                                    "drop_location_address",
                                    Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + ""
                                )
                                i.putExtra(
                                    "ride_distance",
                                    mRegionObj.rideDistance.toString() + ""
                                )
                                i.putExtra("latitude", sourceLatitude)
                                i.putExtra("op_drop_latitude", destinationLatitude)
                                i.putExtra(
                                    "pickup_location_address",
                                    Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + ""
                                )
                                i.putExtra("ride_time", mRegionObj.rideTime.toString() + "")
                                i.putExtra(
                                    "driver_eta_time",
                                    mRegionObj.nearestDriverEta.toString() + ""
                                )
                                i.putExtra("op_drop_longitude", destinationLongitude)
                                i.putExtra("longitude", sourceLongitude)
                                i.putExtra("maxFare", (mRegionObj.maxFare.toDouble()))
                                i.putExtra("minFare", (mRegionObj.minFare as Double))
                                i.putExtra("enteredAmount", mRegionObj.slot_fare.toDouble())
                                i.putExtra("slot_matched", mRegionObj.selected_slot_matched)
                                i.putExtra("slot_hour", mRegionObj.slot_hour)

                                i.putExtra("fare_interval", mRegionObj.fareInterval)
                                i.putExtra("mainFare", mRegionObj.fare.toString() + "")
                                i.putExtra("currency", mCurrency)
                                i.putExtra("region_id", mRegionObj.regionId)
                                i.putExtra("promo_to_apply", "-1")
                                i.putExtra("promo_applied", "0")

                                if (mRegionObj.bidding_structure != null && mRegionObj.bidding_structure != "") {
                                    i.putExtra(
                                        "bidding_structure",
                                        mRegionObj.bidding_structure
                                    )
                                }

                                startActivity(i)

                                // finish();
                                // bottomSheetDialog.dismiss();
                            } else if (jObj.getInt("flag") == 426) {
                                buttonConfirmRequest.visibility = View.VISIBLE
                                val `in` = Intent()
                                `in`.putExtra("msg", jObj.getString("message") + "")
                                setResult(1001, `in`)
                                //   finish();
                                //lowWalletDialog(jObj.getString("message"));
                            } else if (jObj.getInt("flag") == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                jObj.getInt("flag") == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                com.inride.client.Utils.Utils.logoutUser(
                                    mContext,
                                    this@HomeActivity
                                )
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                buttonConfirmRequest.visibility = View.VISIBLE
                                if (!isDialodShow) {
                                    somethingWentWrongDialog()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        buttonConfirmRequest.visibility = View.VISIBLE
                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL)
                        t.printStackTrace()
                        if (!isDialodShow) {
                            somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                buttonConfirmRequest.visibility = View.VISIBLE
                e.printStackTrace()
                if (!isDialodShow) {
                    somethingWentWrongDialog()
                }
            }
        }
    }


    fun decryptedDataGetCurrentUserStatus(mDataResponse: RideStatusResponse) {
        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.flag) {
            val gson = Gson()
            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
            if (mDataResponse.lastEngagementInfo != null &&
                (mDataResponse.flag == 132 || mDataResponse.flag == 105)
            ) {
                val lastEngagementInfo = mDataResponse.lastEngagementInfo.get(0)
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
                        val intent = Intent(mContext, HomeActivity::class.java)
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
                val intent = Intent(mContext, RatingScreenActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } else {
                cancelFindDriverETATime()
                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                Handler().postDelayed(Runnable {
                    val intent = Intent(mContext, HomeActivity::class.java)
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
            val intent = Intent(mContext, RatingScreenActivity::class.java)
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
            if (MyApplication.getInstance().isOnline()) {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val access_token = Preferences.get(
                    mContext,
                    Preferences.ACCESS_TOKEN
                )
                val params =
                    HashMap<String?, String?>()
                params.put("access_token", access_token)
                params.put(
                    "latitude",
                    Preferences.get(
                        mContext,
                        Preferences.KEY_LATITUDE
                    )
                )
                params.put(
                    "longitude",
                    Preferences.get(
                        mContext,
                        Preferences.KEY_LONGITUDE
                    )
                )
                HomeUtil().putDefaultParams(params)
                val resultCall =
                    apiInterface.fetchWalletBalance(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())
                            if (jObj != null) {
                                val flag =
                                    jObj.optInt("flag", ApiResponseFlags.SUCCESS_FLAG.getOrdinal())

                                if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                                    val jObjData = jObj.getJSONObject("data")
                                    val walletBalance =
                                        jObjData.getDouble("wallet_balace")
                                    val walletBalanceFloat = walletBalance.toFloat()
                                    Preferences.saveFloat(
                                        mContext,
                                        Preferences.WALLET_BALANCE,
                                        walletBalanceFloat
                                    )
                                }
                            }
                        } catch (exception: Exception) {
                            exception.printStackTrace()
                        }
                    }

                    override fun onFailure(
                        call: Call<JsonObject?>,
                        t: Throwable
                    ) {
                    }
                })
            }
        }



    override fun onMapReady(p0: GoogleMap) {
        mMap = p0
        Log.e("screenHeight==", screenHeight.toString() + "")
        val padding = (screenHeight / 100.0f).toInt() * 42
        mMap!!.setPadding(0, 0, 0, padding)
        mMap!!.setOnMarkerClickListener(this)

        // Add a marker in Sydney and move the camera
        mMap!!.uiSettings.isMapToolbarEnabled = false

        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
            currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
            currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
        }
        val currentLocation = LatLng(currentLatitude, currentLongitude)

        clearCurrentLocationMarker()

        //addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
        mMap!!.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_json))

        //mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));
        mMap!!.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 900, null)

        mMap!!.uiSettings.isMyLocationButtonEnabled = false
        mMap!!.uiSettings.isCompassEnabled = false
        mMap!!.uiSettings.isRotateGesturesEnabled = false

        mMap!!.uiSettings.isScrollGesturesEnabled = false
        mMap!!.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = false

        Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude.toString() + "")
        Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude.toString() + "")
        callGetSetting()
        callApiWhereToNearMe()


        Handler().postDelayed(object : Runnable {
            override fun run() {
                updateTabAddress()
            }
        }, 500)


        object : MapStateListener(mMap, mapTouchFragment, this) {
            override fun onMapTouched() {
            }

            override fun onMapReleased() {
                // Map released
            }

            override fun onMapUnsettled() {
                // Map unsettled
            }

            override fun onMapSettled() {
                // Map settled

                val dis = Utils.distanceFrom_in_Km(
                    currentLatitude,
                    currentLongitude,
                    mMap!!.cameraPosition.target.latitude,
                    mMap!!.cameraPosition.target.longitude
                )
                Log.e("cameramoveeee", "testset" + dis)
                if (dis > 200) {
                    // imgCurrentLocation.setVisibility(View.VISIBLE);
                } else {
                    //  imgCurrentLocation.setVisibility(View.INVISIBLE);
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        mMap!!.isMyLocationEnabled = true

        mMap!!.setOnCameraMoveListener(object : OnCameraMoveListener {
            override fun onCameraMove() {
                if (llPlacePickerMain!!.visibility == View.VISIBLE) {
                    markerSadowImageView!!.visibility = View.VISIBLE
                }
            }
        })

        mMap!!.setOnCameraMoveListener(object : OnCameraMoveListener {
            override fun onCameraMove() {
                mMap!!.cameraPosition.zoom.toInt()
                if (previousZoomLevel != mMap!!.cameraPosition.zoom.toInt()) {
                    mMap!!.uiSettings.isScrollGesturesEnabled = false
                    mMap!!.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = false
                }
                previousZoomLevel = mMap!!.cameraPosition.zoom.toInt()
            }
        })

        mMap!!.setOnCameraIdleListener(object : OnCameraIdleListener {
            override fun onCameraIdle() {
                mMap!!.uiSettings.isScrollGesturesEnabled = true
                mMap!!.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = true

                val zoomLevel = mMap!!.cameraPosition.zoom.toInt()
                Log.e("shubham-zoomLevel-onCameraIdle", zoomLevel.toString() + "")

                if (mDriverList != null && mDriverList!!.size > 0) {
                    if (relativeFindDriver!!.visibility == View.VISIBLE && vehiclesRegionAdapter != null && vehiclesRegionAdapter!!.selectedRegion != null) {
                        for (i in mDriverList!!.indices) {
                            if (mDriverList!!.get(i)!!.marker != null) {
                                mDriverList!!.get(i)!!.marker.isVisible = false
                                mDriverList!!.get(i)!!.marker.alpha = 0f
                                mDriverList!!.get(i)!!.marker = addCarMarkerAndGet(
                                    LatLng(
                                        mDriverList!!.get(i)!!.latitude,
                                        mDriverList!!.get(i)!!.longitude
                                    )
                                )
                                if (vehiclesRegionAdapter!!.selectedRegion
                                        .vehicleType == mDriverList!!.get(i)!!.vehicleType
                                ) {
                                    ZoomIcon.setIconAsPerZoomLevelCategory(
                                        "1",
                                        mContext,
                                        zoomLevel,
                                        mDriverList!!.get(i),
                                        pastLatLngRide,
                                        newLatLngRide
                                    )
                                } else {
                                    mDriverList!!.get(i)!!.marker.isVisible = false
                                    mDriverList!!.get(i)!!.marker.alpha = 0f
                                }
                            }
                        }
                    } else {
                        Log.e("mDriverList--", mDriverList!!.size.toString() + "")
                        if (mDriverList != null) {
                            for (i in mDriverList!!.indices) {
                                if (mDriverList!!.get(i)!!.marker != null) {
//                                    mDriverList.get(i).getMarker().setVisible(false);
//                                    mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
//                                            mDriverList.get(i).getLongitude())));
                                    ZoomIcon.setIconAsPerZoomLevel(
                                        mContext,
                                        zoomLevel,
                                        mDriverList!!.get(i),
                                        pastLatLngRide,
                                        newLatLngRide
                                    )
                                }
                            }
                        }
                    }
                }

                if (llPlacePickerMain!!.visibility == View.VISIBLE) {
                    markerSadowImageView!!.visibility = View.GONE
                    val latLng = mMap!!.cameraPosition.target

                    callGetCityApiOnSetOnMap(latLng.latitude, latLng.longitude)
                    // Utils.vibration(mContext);
                }
            }
        })

        if (intent.getBooleanExtra("isFromBookAgain", false)) {
            openFindADriverScreen("BOOK_AGAIN")
        }
    }

    companion object {
        private const val ALL_PERMISSIONS_RESULT = 101
        var behaviorInitial: BottomSheetBehavior<*>? = null
        var whereToKeyboardMode: WhereToKeyboardMode? = null

        private fun getFormattedDateTime(scheduleDateTime: String?): String {
            val date = DateOperations.parseDateChange(scheduleDateTime)
            return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
        }

        private fun getFormattedCurrentDateTime(scheduleDateTime: String?): String {
            val date = DateOperations.CurrentDateChange(scheduleDateTime)
            return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
        }
    }
}