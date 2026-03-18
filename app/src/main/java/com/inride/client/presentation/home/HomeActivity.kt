//package com.inride.client.presentation.home
//
//import android.Manifest.permission
//import android.content.BroadcastReceiver
//import android.content.Intent
//import android.content.IntentFilter
//import android.content.pm.PackageManager
//import android.location.Location
//import android.net.ConnectivityManager
//import android.os.Bundle
//import android.text.Editable
//import android.text.TextWatcher
//import android.util.DisplayMetrics
//import android.util.Log
//import android.view.MotionEvent
//import android.view.View
//import android.view.inputmethod.InputMethodManager
//import android.widget.*
//import com.google.android.gms.tasks.OnSuccessListener
//import com.google.gson.Gson
//import com.inride.client.domain.models.regionfare.Region
//import androidx.activity.viewModels
//import androidx.core.app.ActivityCompat
//import androidx.drawerlayout.widget.DrawerLayout.DrawerListener
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.google.android.gms.location.FusedLocationProviderClient
//import com.google.android.gms.location.LocationCallback
//import com.google.android.gms.location.LocationRequest
//import com.google.android.gms.location.LocationResult
//import com.google.android.gms.location.LocationServices
//import com.google.android.gms.maps.GoogleMap
//import com.google.android.gms.maps.OnMapReadyCallback
//import com.google.android.gms.maps.SupportMapFragment
//import com.google.android.gms.maps.model.LatLng
//import com.google.android.gms.maps.model.Marker
//import com.google.android.material.bottomsheet.BottomSheetBehavior
//import com.google.android.material.tabs.TabLayout
//import com.google.gson.JsonObject
//import com.inride.client.domain.models.regionfare.RegionFareModel
//import com.inride.client.R
//import com.inride.client.core.util.MyApplication
//import com.inride.client.core.base.BaseActivity
//import com.inride.client.presentation.adapters.VehiclesRegionAdapter
//import com.inride.client.presentation.adapters.VehiclesSecondRegionAdapter
//import com.inride.client.presentation.adapters.ViewPager2Adapter
//import com.inride.client.core.common.Preferences
//import com.inride.client.core.common.TopSheetBehavior
//import com.inride.client.core.common.TouchableMapFragment
//import com.inride.client.core.common.Utils
//import com.inride.client.databinding.ActivityHomeBinding
//import com.inride.client.presentation.home.helper.*
//import com.inride.client.presentation.home.repository.HomeRepository
//import com.inride.client.presentation.home.repository.LocationRepository
//import com.inride.client.presentation.home.repository.RideRepository
//import com.inride.client.presentation.home.repository.SearchRepository
//import com.inride.client.presentation.home.viewmodel.HomeViewModel
//import com.inride.client.presentation.home.viewmodel.MapLocationViewModel
//import com.inride.client.presentation.home.viewmodel.RideViewModel
//import com.inride.client.presentation.home.viewmodel.SearchViewModel
//import com.inride.client.data.remote.response.driverLook.DriverLookUpModel
//import com.inride.client.core.network.retrofit.ApiResponseFlags
//import dagger.hilt.android.AndroidEntryPoint
//import org.greenrobot.eventbus.EventBus
//import org.greenrobot.eventbus.Subscribe
//import org.greenrobot.eventbus.ThreadMode
//import javax.inject.Inject
//
//
//@AndroidEntryPoint
//class HomeActivity : BaseActivity(), OnMapReadyCallback, DrawerListener,
//    GoogleMap.OnMarkerClickListener {
//
//    // ── ViewModels ──
//    private val homeViewModel: HomeViewModel by viewModels()
//    private val rideViewModel: RideViewModel by viewModels()
//    private val mapLocationViewModel: MapLocationViewModel by viewModels()
//    private val searchViewModel: SearchViewModel by viewModels()
//
//    // ── Repositories (injected for helper construction) ──
//    @Inject lateinit var homeRepository: HomeRepository
//    @Inject lateinit var rideRepository: RideRepository
//    @Inject lateinit var locationRepository: LocationRepository
//    @Inject lateinit var searchRepository: SearchRepository
//
//    // ── Helpers & Managers ──
//    private lateinit var mapHelper: MapHelper
//    private lateinit var markerFactory: MarkerFactory
//    private lateinit var locationHelper: LocationHelper
//    private lateinit var uiStateManager: UIStateManager
//    private lateinit var searchManager: SearchManager
//    private lateinit var rideBookingManager: RideBookingManager
//    private lateinit var scheduleManager: ScheduleManager
//    private lateinit var driverTrackingManager: DriverTrackingManager
//    private lateinit var promoManager: PromoManager
//
//    // ── Binding & Views ──
//    private var binding: ActivityHomeBinding? = null
//    private var mMap: GoogleMap? = null
//    private var mapFragment: SupportMapFragment? = null
//    private var fusedLocationClient: FusedLocationProviderClient? = null
//
//    // ── Adapters ──
//    var vehiclesRegionAdapter: VehiclesRegionAdapter? = null
//    var vehiclesSecondRegionAdapter: VehiclesSecondRegionAdapter? = null
//    var viewPagerAdapter: ViewPager2Adapter? = null
//
//    // ── Bottom Sheets ──
//    var behaviorInitial: BottomSheetBehavior<*>? = null
//    var behaviorConfirm: BottomSheetBehavior<*>? = null
//    var behaviorConfirmButton: BottomSheetBehavior<*>? = null
//    var topBehaviour: TopSheetBehavior<*>? = null
//
//    // ── State ──
//    var screenHeight: Int = 0
//    var bottomCurrentLocation: Int = 0
//    var bottomGoogleLogo: Int = 0
//    private var mReceiver: BroadcastReceiver? = null
//
//    // ──────────────────────────────────────────────
//    //  Lifecycle
//    // ──────────────────────────────────────────────
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        binding = ActivityHomeBinding.inflate(layoutInflater)
//        setContentView(binding!!.root)
//
//        initHelpers()
//        initViews()
//        setupMap()
//        setupLocationClient()
//        setupBottomSheets()
//        setupClickListeners()
//        setupTextWatchers()
//        observeViewModels()
//        fetchInitialData()
//    }
//
//    override fun onStart() {
//        super.onStart()
//        EventBus.getDefault().register(this)
//    }
//
//    override fun onStop() {
//        EventBus.getDefault().unregister(this)
//        super.onStop()
//    }
//
//    override fun onDestroy() {
//        driverTrackingManager.cancelFindDriverETATime()
//        driverTrackingManager.cancelDriveStatusETATime()
//        super.onDestroy()
//    }
//
//    // ──────────────────────────────────────────────
//    //  Initialization
//    // ──────────────────────────────────────────────
//
//    private fun initHelpers() {
//        mapHelper = MapHelper(this, locationRepository)
//        markerFactory = MarkerFactory(this)
//        locationHelper = LocationHelper(this, locationRepository)
//        uiStateManager = UIStateManager(this)
//        searchManager = SearchManager(this, searchRepository)
//        rideBookingManager = RideBookingManager(this, rideRepository)
//        scheduleManager = ScheduleManager(this, rideRepository)
//        driverTrackingManager = DriverTrackingManager(this, rideRepository)
//        promoManager = PromoManager(this, homeRepository)
//
//        // Set callbacks
//        rideBookingManager.callback = rideBookingCallback
//        scheduleManager.callback = scheduleCallback
//        driverTrackingManager.callback = driverTrackingCallback
//        promoManager.callback = promoCallback
//
//        // Screen metrics
//        val displayMetrics = DisplayMetrics()
//        windowManager.defaultDisplay.getMetrics(displayMetrics)
//        screenHeight = displayMetrics.heightPixels
//        uiStateManager.screenHeight = screenHeight
//    }
//
//    private fun initViews() {
//        // Map fragment
//        mapFragment = supportFragmentManager.findFragmentById(R.id.googleMap) as? SupportMapFragment
//        mapFragment?.getMapAsync(this)
//
//        // RecyclerViews setup
//        binding?.includeHomeInitial?.recyclerAutoCompleteSearch?.layoutManager = LinearLayoutManager(this)
//    }
//
//    private fun setupMap() {
//        mapFragment?.getMapAsync(this)
//    }
//
//    private fun setupLocationClient() {
//        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
//        requestLocationUpdates()
//    }
//
//    private fun requestLocationUpdates() {
//        if (ActivityCompat.checkSelfPermission(this, permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
//            ActivityCompat.checkSelfPermission(this, permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
//        ) {
//            return
//        }
//        val locationRequest = LocationRequest.create().apply {
//            interval = 10000
//            fastestInterval = 5000
//            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
//        }
//        fusedLocationClient?.requestLocationUpdates(locationRequest, object : LocationCallback() {
//            override fun onLocationResult(locationResult: LocationResult) {
//                val location = locationResult.lastLocation ?: return
//                mapLocationViewModel.updateCurrentLocation(location.latitude, location.longitude)
//                locationHelper.currentLatitude = location.latitude
//                locationHelper.currentLongitude = location.longitude
//                Preferences.save(this@HomeActivity, Preferences.KEY_LATITUDE, location.latitude.toString())
//                Preferences.save(this@HomeActivity, Preferences.KEY_LONGITUDE, location.longitude.toString())
//            }
//        }, mainLooper)
//    }
//
//    private fun setupBottomSheets() {
//        // Initialize bottom sheet behaviors from binding
//        // behaviorInitial = BottomSheetBehavior.from(binding!!.slidingLayoutInitial)
//        // behaviorConfirm = BottomSheetBehavior.from(binding!!.slidingLayoutConfirm)
//        // Setup callbacks for bottom sheet state changes
//    }
//
//    private fun setupClickListeners() {
//        // Menu button
//        binding?.menuImgView?.setOnClickListener {
//            binding?.drawerLayout?.openDrawer(androidx.core.view.GravityCompat.START)
//        }
//
//        // Current location button
//        binding?.includeMapIcon?.imgCurrentLocation?.setOnClickListener {
//            locationHelper.showCurrentLocationAndCenter(mMap)
//        }
//
//        // Set on map (source)
//        binding?.includeHomeInitial?.imgSetOnMapSource?.setOnClickListener {
//            uiStateManager.setEditFocus(true)
//            uiStateManager.manageState = ApiResponseFlags.OPEN_PLACE_SOURCE
//            Utils.hideKeyboard(this)
//            openPlacePicker()
//        }
//
//        // Set on map (destination)
//        binding?.includeHomeInitial?.imgSetOnMapDestination?.setOnClickListener {
//            uiStateManager.setEditFocus(false)
//            uiStateManager.manageState = ApiResponseFlags.OPEN_PLACE_DEST
//            Utils.hideKeyboard(this)
//            openPlacePicker()
//        }
//
//        // Confirm ride request
//        binding?.includeFindDriver?.buttonConfirmRequest?.setOnClickListener {
//            handleConfirmRequest()
//        }
//
//        // Schedule ride
//        binding?.includeFindDriver?.buttonConfirmSchedule?.setOnClickListener {
//            handleScheduleRide()
//        }
//
//        // Promo code
//        binding?.includeFindDriver?.llPromoCode?.setOnClickListener {
//            promoManager.showPromoCode {
//                refreshRegionFare()
//            }
//        }
//    }
//
//    private fun setupTextWatchers() {
//        // Source search text watcher
//        binding?.includeHomeInitial?.editTextSearchInitial?.addTextChangedListener(object : TextWatcher {
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
//            override fun afterTextChanged(editable: Editable) {
//                if (editable.length >= 3) {
//                    searchManager.filterSearchAutocomplete(
//                        editable.toString(), "source",
//                        binding?.includeHomeInitial?.recyclerAutoCompleteSearch
//                    )
//                }
//            }
//        })
//
//        // Destination search text watcher
//        binding?.includeHomeInitial?.editTextSearchDestInitial?.addTextChangedListener(object : TextWatcher {
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
//            override fun afterTextChanged(editable: Editable) {
//                if (editable.length >= 3) {
//                    searchManager.filterSearchAutocomplete(
//                        editable.toString(), "destination",
//                        binding?.includeHomeInitial?.recyclerAutoCompleteSearch
//                    )
//                }
//            }
//        })
//    }
//
//    // ──────────────────────────────────────────────
//    //  ViewModel Observers
//    // ──────────────────────────────────────────────
//
//    private fun observeViewModels() {
//        // Home tab list
//        homeViewModel.homeTabList.observe(this) { response ->
//            response?.let { setupHomeTabList(it) }
//        }
//
//        // Settings
//        homeViewModel.settings.observe(this) { response ->
//            response?.let { applySettings(it) }
//        }
//
//        // Fetch address
//        homeViewModel.fetchAddress.observe(this) { response ->
//            response?.let { handleFetchAddress(it) }
//        }
//
//        // Wallet balance
//        homeViewModel.walletBalance.observe(this) { response ->
//            response?.let { updateWalletBalance(it) }
//        }
//
//        // Location updates
//        mapLocationViewModel.currentLocation.observe(this) { location ->
//            location?.let { /* Update UI with new location */ }
//        }
//
//        // Region fare
//        rideViewModel.regionFareResponse.observe(this) { response ->
//            response?.let { handleRegionFareUI(it) }
//        }
//
//        // Errors
//        homeViewModel.error.observe(this) { error ->
//            error?.let { Log.e("HomeActivity", "Error: $it") }
//        }
//    }
//
//    private fun fetchInitialData() {
//        homeViewModel.fetchUserAddress(this)
//        homeViewModel.fetchHomeTabList(this)
//        homeViewModel.getSettings(this)
//    }
//
//    // ──────────────────────────────────────────────
//    //  Map Callbacks
//    // ──────────────────────────────────────────────
//
//    override fun onMapReady(googleMap: GoogleMap) {
//        mMap = googleMap
//        mMap?.setOnMarkerClickListener(this)
//        locationHelper.showLocation(mMap, false)
//        locationHelper.showCurrentLocationAndCenter(mMap)
//
//        // Load nearby drivers
//        if (MyApplication.getInstance().isOnline()) {
//            // callApiWhereToNearMe() logic delegated to rideBookingManager
//        }
//    }
//
//    override fun onMarkerClick(marker: Marker): Boolean {
//        val customerMarkers = markerFactory.getCustomerMarkers()
//        if (customerMarkers.size > 0 && customerMarkers[0] == marker) {
//            openSourcePickerFromFindDriverScreen()
//        } else if (customerMarkers.size > 0 && customerMarkers[1] == marker) {
//            openDestinationPickerFromFindDriverScreen()
//        }
//        return false
//    }
//
//    // ──────────────────────────────────────────────
//    //  Drawer Callbacks
//    // ──────────────────────────────────────────────
//
//    override fun onDrawerSlide(drawerView: View, slideOffset: Float) {}
//    override fun onDrawerOpened(drawerView: View) {}
//    override fun onDrawerClosed(drawerView: View) {}
//    override fun onDrawerStateChanged(newState: Int) {}
//
//    // ──────────────────────────────────────────────
//    //  Ride Booking Callback
//    // ──────────────────────────────────────────────
//
//    private val rideBookingCallback = object : RideBookingManager.RideBookingCallback {
//        override fun onRegionFareSuccess(response: RegionFareModel) {
//            runOnUiThread {
//                rideViewModel.rideTime = response.customerrideTime.toString()
//                rideViewModel.rideDistance = response.customerRideDistance.toString()
//                rideViewModel.mCurrency = response.currency
//                rideViewModel.updateRegionsFromResponse(response.regions)
//                rideViewModel.setRegionFare(response)
//                vehiclesRegionAdapter?.notifyDataSetChanged()
//                vehiclesSecondRegionAdapter?.notifyDataSetChanged()
//            }
//        }
//
//        override fun onRegionFareError(flag: Int, message: String?) {
//            runOnUiThread {
//                when (flag) {
//                    204, 205, 206 -> {
//                        rideViewModel.isToLong = true
//                        // Show no region info
//                        val src = LatLng(rideViewModel.sourceLatitude, rideViewModel.sourceLongitude)
//                        val dest = LatLng(rideViewModel.destinationLatitude, rideViewModel.destinationLongitude)
//                        mapHelper.showCurvedPolyline(mMap, src, dest, 5.0)
//                    }
//                }
//            }
//        }
//
//        override fun onRegionFareFailure(throwable: Throwable) {
//            runOnUiThread {
//                if (!isDialodShow) somethingWentWrongDialog()
//            }
//        }
//
//        override fun onStartBidSuccess(response: JsonObject) {
//            runOnUiThread { handleStartBidResponse(response) }
//        }
//
//        override fun onStartBidError(flag: Int, message: String?) {
//            runOnUiThread {
//                if (!isDialodShow) somethingWentWrongDialog()
//            }
//        }
//
//        override fun onStartBidFailure(throwable: Throwable) {
//            runOnUiThread {
//                if (!isDialodShow) somethingWentWrongDialog()
//            }
//        }
//
//        override fun onSessionExpired() {
//            runOnUiThread {
//                com.inride.client.core.util.Utils.logoutUser(this@HomeActivity, this@HomeActivity)
//                driverTrackingManager.cancelFindDriverETATime()
//            }
//        }
//    }
//
//    // ──────────────────────────────────────────────
//    //  Schedule Callback
//    // ──────────────────────────────────────────────
//
//    private val scheduleCallback = object : ScheduleManager.ScheduleCallback {
//        override fun onScheduleSuccess(response: retrofit2.Response<com.inride.client.presentation.schedule.ScheduleNewModel?>) {
//            runOnUiThread {
//                rideViewModel.isScheduleON = false
//                // Show confirm schedule dialog
//            }
//        }
//
//        override fun onScheduleError(flag: Int, message: String?) {
//            runOnUiThread {
//                if (!isDialodShow) errorDialog("Fail", message ?: "")
//            }
//        }
//
//        override fun onScheduleFailure(throwable: Throwable) {
//            runOnUiThread {
//                if (!isDialodShow) somethingWentWrongDialog()
//            }
//        }
//
//        override fun onSessionExpired() {
//            runOnUiThread {
//                com.inride.client.core.util.Utils.logoutUser(this@HomeActivity, this@HomeActivity)
//                driverTrackingManager.cancelFindDriverETATime()
//            }
//        }
//    }
//
//    // ──────────────────────────────────────────────
//    //  Driver Tracking Callback
//    // ──────────────────────────────────────────────
//
//    private val driverTrackingCallback = object : DriverTrackingManager.DriverTrackingCallback {
//        override fun onDriverLookUpSuccess(response: DriverLookUpModel) {
//            runOnUiThread {
//                // Update driver markers and region data from response
//                Log.i("HomeActivity", "Driver lookup success")
//            }
//        }
//
//        override fun onDriverLookUpError(flag: Int) {
//            runOnUiThread { Log.e("HomeActivity", "Driver lookup error: $flag") }
//        }
//
//        override fun onDriverLookUpFailure(throwable: Throwable) {
//            runOnUiThread {
//                if (!isDialodShow) somethingWentWrongDialog()
//            }
//        }
//
//        override fun onSessionExpired() {
//            runOnUiThread {
//                com.inride.client.core.util.Utils.logoutUser(this@HomeActivity, this@HomeActivity)
//                driverTrackingManager.cancelFindDriverETATime()
//            }
//        }
//    }
//
//    // ──────────────────────────────────────────────
//    //  Promo Callback
//    // ──────────────────────────────────────────────
//
//    private val promoCallback = object : PromoManager.PromoCallback {
//        override fun onPromoApplied(promoId: Int, message: String) {
//            runOnUiThread {
//                rideViewModel.appliedPromo = promoId
//                binding?.includeFindDriver?.tvEnterCode?.text = getString(R.string.coupon_applied_new)
//                binding?.includeFindDriver?.relPromoCodeView?.visibility = View.GONE
//                // Show fire animation
//            }
//        }
//
//        override fun onPromoError(message: String) {
//            runOnUiThread { Toast.makeText(this@HomeActivity, message, Toast.LENGTH_SHORT).show() }
//        }
//
//        override fun onSessionExpired() {
//            runOnUiThread {
//                com.inride.client.core.util.Utils.logoutUser(this@HomeActivity, this@HomeActivity)
//            }
//        }
//    }
//
//    // ──────────────────────────────────────────────
//    //  EventBus
//    // ──────────────────────────────────────────────
//
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    fun onMessageEvent(event: com.inride.client.domain.models.hometab.MessageEvent) {
//        // Handle EventBus messages (socket events, etc.)
//    }
//
//    // ──────────────────────────────────────────────
//    //  Private Helpers (thin delegation methods)
//    // ──────────────────────────────────────────────
//
//    private fun openPlacePicker() {
//        locationHelper.showLocation(mMap, false)
//        // Delegate place picker UI visibility to uiStateManager
//    }
//
//    private fun openSourcePickerFromFindDriverScreen() {
//        uiStateManager.isFromMarkerClick = true
//        uiStateManager.setEditFocus(true)
//        uiStateManager.manageState = ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER
//        // Hide polyline, show place picker
//    }
//
//    private fun openDestinationPickerFromFindDriverScreen() {
//        uiStateManager.isFromMarkerClick = true
//        uiStateManager.setEditFocus(false)
//        uiStateManager.manageState = ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER
//        // Hide polyline, show place picker
//    }
//
//    fun openFindADriverScreen(isFrom: String) {
//        uiStateManager.isFromDriver = true
//        // Setup find driver screen UI, start ETA timer
//        driverTrackingManager.findDriverETATimerStart(
//            rideViewModel.sourceLatitude, rideViewModel.sourceLongitude,
//            rideViewModel.destinationLatitude, rideViewModel.destinationLongitude,
//            rideViewModel.rideDistance, rideViewModel.rideTime,
//            rideViewModel.isScheduleON, rideViewModel.scheduleDateTimeFormate,
//            rideViewModel.appliedPromo
//        )
//        refreshRegionFare()
//    }
//
//    private fun refreshRegionFare() {
//        rideBookingManager.callApiGetRegionFare(
//            rideViewModel.sourceLatitude, rideViewModel.sourceLongitude,
//            rideViewModel.destinationLatitude, rideViewModel.destinationLongitude,
//            rideViewModel.isScheduleON, rideViewModel.scheduleDateTimeFormate,
//            rideViewModel.appliedPromo
//        )
//    }
//
//    private fun handleConfirmRequest() {
//        if (vehiclesRegionAdapter == null) return
//        val selectedRegion = vehiclesRegionAdapter!!.selectedRegion
//        rideBookingManager.callApiStartBid(
//            selectedRegion, selectedRegion.fare.toDouble(),
//            rideViewModel.sourceLatitude, rideViewModel.sourceLongitude,
//            rideViewModel.destinationLatitude, rideViewModel.destinationLongitude,
//            rideViewModel.appliedPromo, rideViewModel.paymentPreference
//        )
//    }
//
//    private fun handleScheduleRide() {
//        if (vehiclesRegionAdapter == null) return
//        scheduleManager.callScheduleRideApi(
//            vehiclesRegionAdapter!!,
//            rideViewModel.sourceLatitude, rideViewModel.sourceLongitude,
//            rideViewModel.destinationLatitude, rideViewModel.destinationLongitude,
//            rideViewModel.scheduleDateTimeFormate
//        )
//    }
//
//    private fun handleStartBidResponse(response: JsonObject) {
//        // Parse response and navigate to appropriate screen
//        Log.i("HomeActivity", "Start bid response: $response")
//    }
//
//    private fun setupHomeTabList(model: com.inride.client.domain.models.hometab.HomeTabListModel) {
//        // Setup ViewPager with home tab data
//    }
//
//    private fun applySettings(response: com.inride.client.domain.models.settingModel.SettingResponse) {
//        // Apply settings: menu, region images, promo settings, etc.
//    }
//
//    private fun handleFetchAddress(response: com.inride.client.domain.models.fetchaddress.FetchAddress) {
//        // Update recent addresses and saved addresses UI
//    }
//
//    private fun updateWalletBalance(response: JsonObject) {
//        // Update wallet balance display
//    }
//
//    private fun handleRegionFareUI(response: RegionFareModel) {
//        // Update UI with region fare data (shimmer stop, recycler visibility, etc.)
//    }
//
//    fun whereToInitialScreen() {
//        uiStateManager.whereToInitialScreen(
//            mMap,
//            binding?.includeHomeInitial?.whereToLayout,
//            binding?.menuImgView,
//            binding?.txtMainHeading,
//            binding?.includeFindDriver?.relativeFindDriver,
//            binding?.includeFindDriver?.noRegionDriverInfoLayout,
//            binding?.rrBlurToolbar,
//            mapHelper,
//            markerFactory
//        )
//    }
//
//    fun setupCurrentLocationButton() {
//        uiStateManager.setupCurrentLocationButton(
//            binding?.includeHomeInitial?.whereToLayout,
//            binding?.includeMapIcon?.imgCurrentLocation,
//            binding?.includeMapIcon?.googleLogo,
//            binding?.includeFindDriver?.relPromoCodeView,
//            bottomCurrentLocation,
//            bottomGoogleLogo
//        )
//    }
//
//    // ──────────────────────────────────────────────
//    //  Touch handling
//    // ──────────────────────────────────────────────
//
//    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
//        if (ev.action == MotionEvent.ACTION_DOWN) {
//            val v = currentFocus
//            if (v is EditText) {
//                val outRect = android.graphics.Rect()
//                v.getGlobalVisibleRect(outRect)
//                if (!outRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
//                    v.clearFocus()
//                    val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
//                    imm.hideSoftInputFromWindow(v.windowToken, 0)
//                }
//            }
//        }
//        return super.dispatchTouchEvent(ev)
//    }
//
//    // ──────────────────────────────────────────────
//    //  Broadcast Receiver
//    // ──────────────────────────────────────────────
//
//    fun broadcastIntent() {
//        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
//    }
//
//    // ──────────────────────────────────────────────
//    //  Public Adapter Methods (Java Compatibility)
//    // ──────────────────────────────────────────────
//
//    public fun changeConfirmButtonName(name: String?) {
//        try {
//            if (!rideViewModel.isScheduleON) {
//                binding?.includeFindDriver?.buttonConfirmRequest?.text =
//                    getString(R.string.select) + " " + (name ?: "")
//                binding?.includeFindDriver?.llPaymentDialog?.visibility = View.VISIBLE
//                binding?.includeFindDriver?.llPromoCode?.visibility = View.VISIBLE
//                Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip2")
//                setupCurrentLocationButton()
//            } else {
//                binding?.includeFindDriver?.buttonConfirmSchedule?.text =
//                    getString(R.string.Now) + " " + (name ?: "")
//                binding?.includeFindDriver?.llPaymentDialog?.visibility = View.VISIBLE
//                binding?.includeFindDriver?.llPromoCode?.visibility = View.GONE
//                binding?.includeFindDriver?.relPromoCodeView?.visibility = View.GONE
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    public fun changeTimeInMarkerRegion(type: String, regions: ArrayList<Region>?, pos: Int) {
//        try {
//            if (regions == null || regions.size == 0) {
//                Log.e("changeTimeInMarkerRegion", "Regions null or empty")
//                return
//            }
//
//            Log.e("changeTimeInMarkerRegion", type)
//            val currentLocationz = com.google.android.gms.maps.model.LatLng(
//                rideViewModel.sourceLatitude,
//                rideViewModel.sourceLongitude
//            )
//            val destLoc = com.google.android.gms.maps.model.LatLng(
//                rideViewModel.destinationLatitude,
//                rideViewModel.destinationLongitude
//            )
//
//            var timeToReachCustomer = 0
//            var timeToReachDestination = 0
//
//            for (i in regions.indices) {
//                if (i == pos) {
//                    timeToReachCustomer = regions[i]?.nearestDriverEta ?: 0
//                    timeToReachDestination = regions[i]?.rideTime ?: 0
//                    break
//                }
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    public fun gotoOfferFareActivity(mRegionFromFare: Region?) {
//        try {
//            val gson = Gson()
//            val selectedRegionData = gson.toJson(mRegionFromFare)
//
//            val i = Intent(this, com.inride.client.presentation.activity.OfferYourFareActivity::class.java)
//            i.putExtra("latitude", rideViewModel.sourceLatitude)
//            i.putExtra("longitude", rideViewModel.sourceLongitude)
//            i.putExtra("op_drop_latitude", rideViewModel.destinationLatitude)
//            i.putExtra("op_drop_longitude", rideViewModel.destinationLongitude)
//            i.putExtra("currency", rideViewModel.mCurrency)
//            i.putExtra("selectedRegionData", selectedRegionData)
//            startActivityForResult(i, 1001)
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    public fun getCurrentEditFocus(): Boolean {
//        return uiStateManager.currentEditFocus
//    }
//
//    public fun showLocation(isApiCall: Boolean) {
//        try {
//            if (ActivityCompat.checkSelfPermission(
//                    this,
//                    permission.ACCESS_FINE_LOCATION
//                ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
//                    this,
//                    permission.ACCESS_COARSE_LOCATION
//                ) != PackageManager.PERMISSION_GRANTED
//            ) {
//                return
//            }
//
//            fusedLocationClient?.lastLocation?.addOnSuccessListener(
//                this,
//                OnSuccessListener { location: Location? ->
//                    if (location != null && location.longitude != 0.0) {
//                        Preferences.save(
//                            this,
//                            Preferences.KEY_LATITUDE,
//                            location.latitude.toString()
//                        )
//                        Preferences.save(
//                            this,
//                            Preferences.KEY_LONGITUDE,
//                            location.longitude.toString()
//                        )
//
//                        if (isApiCall) {
//                            // Trigger reverse geocoding or API call if needed
//                        }
//                    }
//                }
//            )
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    public fun setOnMapDestinationClick() {
//        try {
//            Log.e("MapPadding", "5")
//            mMap?.setPadding(0, 0, 0, 0)
//
//            uiStateManager.isFromMarkerClick = false
//            uiStateManager.setEditFocus(false)
//            uiStateManager.manageState = ApiResponseFlags.OPEN_PLACE_DEST
//            Utils.hideKeyboard(this)
//            openPlacePicker()
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    public fun setSourceTextFromAdapter(source: String?, sourceType: String) {
//        try {
//            if (sourceType == "source") {
//                binding?.includeHomeInitial?.editTextSearchInitial?.setText(source)
//                binding?.includeHomeInitial?.editTextSearchDestInitial?.requestFocus()
//            } else {
//                binding?.includeHomeInitial?.editTextSearchDestInitial?.setText(source)
//                Utils.hideKeyboard(this)
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    public fun updateTabAddress() {
//        try {
//            val tabListJson = Preferences.get(this, Preferences.KEY_HOME_TAB_LIST)
//            if (tabListJson != "") {
//                val gson = com.google.gson.GsonBuilder().create()
//                val homeTabListModel = gson.fromJson<MutableList<com.inride.client.domain.models.hometab.Datum?>?>(
//                    tabListJson,
//                    object : com.google.gson.reflect.TypeToken<MutableList<com.inride.client.domain.models.hometab.Datum?>?>() {
//                    }.type
//                )
//
//                binding?.includeHomeInitial?.shimmerViewHome?.visibility = View.GONE
//
//                if (viewPagerAdapter == null && homeTabListModel != null) {
//                    viewPagerAdapter = ViewPager2Adapter(
//                        this,
//                        supportFragmentManager,
//                        androidx.fragment.app.FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
//                        homeTabListModel.size,
//                        homeTabListModel,
//                        "1",
//                        lifecycle
//                    )
//
//                    if (binding?.includeHomeInitial?.tabs != null) {
//                        for (i in 0 until viewPagerAdapter!!.itemCount) {
//                            binding?.includeHomeInitial?.tabs?.addTab(
//                                binding?.includeHomeInitial?.tabs!!.newTab()
//                                    .setText(homeTabListModel[i]?.typeName)
//                            )
//                        }
//                        binding?.includeHomeInitial?.tabs?.setTabGravity(TabLayout.GRAVITY_FILL)
//                        binding?.includeHomeInitial?.viewPager?.adapter = viewPagerAdapter
//
//                        if (homeTabListModel.size > 0) {
//                            binding?.includeHomeInitial?.viewPager?.setOffscreenPageLimit(homeTabListModel.size)
//                        }
//                    }
//                }
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    public fun logoutUser() {
//        try {
//            Preferences.clearPreference(this)
//
//            runOnUiThread {
//                val intent = Intent(this, com.inride.client.presentation.activity.SessionExpiredActivity::class.java)
//                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//                startActivity(intent)
//                finish()
//                overridePendingTransition(R.anim.left_in, R.anim.left_out)
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    public fun callFetchAddress(type: String) {
//        try {
//            Log.e("testestest", type)
//            if (MyApplication.getInstance().isOnline()) {
//                // Delegate to homeViewModel or repository to fetch address
//                homeViewModel.fetchUserAddress(this)
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//}