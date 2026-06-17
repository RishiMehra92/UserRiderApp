package com.inride.client.presentation.home.helper

import android.Manifest.permission
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.Handler
import android.os.SystemClock
import android.provider.Settings
import com.inride.client.core.util.AppLogger
import android.util.TypedValue
import android.view.View
import android.view.animation.BounceInterpolator
import android.view.animation.Interpolator
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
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
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.google.maps.android.SphericalUtil
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.verifyOTP.Info
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.core.util.MyApplication
import com.inride.client.R
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.util.ASSL
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.LocationRoutingPolicy
import com.inride.client.core.common.MapStateListener
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.ZoomIcon
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.Utils
import com.inride.client.data.cache.FindDriverSessionCache
import com.inride.client.presentation.home.HomeActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.lifecycleScope
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Arrays
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class MapHelper(val activity: HomeActivity) {
    private val logger = AppLogger.create<MapHelper>()

    // Debounce handler for place picker geocode calls on camera idle
    private val geocodeDebounceHandler = Handler(android.os.Looper.getMainLooper())
    private var geocodeDebounceRunnable: Runnable? = null
    private var inFlightRouteKey: String? = null
    private var lastSuccessfulRouteKey: String? = null
    private var placeholderRouteKey: String? = null
    private var placeholderPolyline: Polyline? = null
    private var isRouteCameraAnimating: Boolean = false
    private var isRouteDelayActive: Boolean = false
    private var cameraAnimationRouteKey: String? = null
    private var pendingFinalRouteKey: String? = null
    private var pendingFinalRoutePoints: List<LatLng>? = null

    // Debounce handler for Find Driver camera updates to prevent jumping/repeated loops
    private val findDriverCameraHandler = Handler(android.os.Looper.getMainLooper())
    private var findDriverCameraRunnable: Runnable? = null

    // 30-second inactivity timer and gesture tracking for auto-recenter
    private val autoRecenterHandler = Handler(android.os.Looper.getMainLooper())
    private var autoRecenterRunnable: Runnable? = null
    private var lastUserGestureTimeMs: Long = 0L

    fun onUserGesture() {
        lastUserGestureTimeMs = System.currentTimeMillis()
    }

    fun isGestureCooldownActive(): Boolean {
        return System.currentTimeMillis() - lastUserGestureTimeMs < 30_000L
    }

    fun resetGestureCooldown() {
        lastUserGestureTimeMs = 0L
    }

    companion object {
        /** Radius (metres) for the "Update Current Location" geofence circle. */
        const val GEOFENCE_RADIUS_METERS = 120.0

        // FIX 4: Cache Typeface so ResourcesCompat.getFont() only hits disk once per app session.
        // Previously it was called for every ETA marker drawn (could be called 5–10x per second
        // during driver list refresh).
        @Volatile
        private var cachedPoppinsTypeface: android.graphics.Typeface? = null

        fun getPoppinsTypeface(context: Context): android.graphics.Typeface? {
            return cachedPoppinsTypeface ?: synchronized(this) {
                cachedPoppinsTypeface ?: ResourcesCompat.getFont(context, R.font.poppins_semibold)
                    ?.also { cachedPoppinsTypeface = it }
            }
        }

        /** Call from HomeActivity.onDestroy() to avoid leaking a stale Context reference. */
        fun clearTypefaceCache() {
            cachedPoppinsTypeface = null
        }
    }

    fun setupGoogleMap(durationMS: Int) {
        if (activity.mMap == null) return

        // Post to ensure views are measured
        activity.binding?.includeFindDriver?.relativeFindDriver?.post {
            updateFindDriverCameraBounds("InitialSetup", durationMS = durationMS)
        }
    }

    /**
     * Centralized camera control for Find Driver screen.
     * Calculates dynamic bounds and padding based on UI element heights.
     */
    fun updateFindDriverCameraBounds(
        reason: String,
        durationMS: Int = 150,
        isImmediate: Boolean = false
    ) {
        if (reason != "AutoRecenterInactivity" && reason != "Manual" && reason != "InitialSetup" && isGestureCooldownActive()) {
            logger.d("MapCameraUpdate: skipped due to active gesture cooldown (30s) reason=$reason")
            return
        }

        val map = activity.mMap ?: return
        val binding = activity.binding ?: return
        val include = binding.includeFindDriver

        android.util.Log.d("CAMERA_FIND_DRIVER", "animate reason=$reason")

        // 1. Collect points for bounds
        val builder = LatLngBounds.Builder()
        var hasPoints = false

        val srcLat = activity.sourceLatitude
        val srcLng = activity.sourceLongitude
        val dstLat = activity.destinationLatitude
        val dstLng = activity.destinationLongitude

        if (srcLat != 0.0 && srcLng != 0.0) {
            builder.include(LatLng(srcLat, srcLng))
            hasPoints = true
        }
        if (dstLat != 0.0 && dstLng != 0.0) {
            builder.include(LatLng(dstLat, dstLng))
            hasPoints = true
        }

        // Include polyline points so curved routes aren't clipped
        activity.pathToDropLocationPolyline?.points?.forEach { point ->
            builder.include(point)
            hasPoints = true
        }

        if (!hasPoints) {
            logger.w("MapCameraUpdate: skipped - no valid coordinates")
            return
        }

        // Update padding dynamically
        updateFindDriverPadding()

        // 3. Apply Padding & Animate
        try {
            val dp = activity.resources.displayMetrics.density
            val boundsInternalPadding = (48 * dp).toInt()
            val bounds = builder.build()
            
            if (reason == "markers_plot" || isImmediate) {
                map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, boundsInternalPadding))
            } else {
                map.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(bounds, boundsInternalPadding),
                    durationMS,
                    null
                )
            }
        } catch (e: Exception) {
            logger.e("MapCameraUpdate: failed to animate bounds", e)
            if (srcLat != 0.0) {
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(srcLat, srcLng), 16f))
            }
        }
    }

    private fun updateFindDriverPadding() {
        val binding = activity.binding ?: return
        val include = binding.includeFindDriver
        val dp = activity.resources.displayMetrics.density
        val screenHeight = activity.screenHeight

        // --- Top Padding ---
        val statusBarHeight = getStatusBarHeight()
        var toolbarHeight = if (binding.rrBlurToolbar.visibility == View.VISIBLE) {
            if (binding.rrBlurToolbar.height > 0) binding.rrBlurToolbar.height else (53 * dp).toInt()
        } else 0
        
        // Final Top Padding Formula: statusBarHeight + toolbarHeight + 32dp margin
        var top = statusBarHeight + toolbarHeight + (50 * dp).toInt()

        // Account for Outstanding Balance banner if visible
        if (include.composeOutstandingTopBanner.visibility == View.VISIBLE) {
            top += if (include.composeOutstandingTopBanner.height > 0) include.composeOutstandingTopBanner.height else (40 * dp).toInt()
            top += (8 * dp).toInt() // small gap
        }

        // --- Bottom Padding ---
        // 1. Calculate Bottom Sheet Height
        val location = IntArray(2)
        include.slidingLayoutConfirm.getLocationOnScreen(location)
        val sheetTopOnScreen = location[1]
        
        val rootLocation = IntArray(2)
        activity.binding!!.root.getLocationOnScreen(rootLocation)
        val rootBottomOnScreen = rootLocation[1] + activity.binding!!.root.height

        val currentVisibleHeight = if (sheetTopOnScreen > 0 && sheetTopOnScreen < rootBottomOnScreen) {
            rootBottomOnScreen - sheetTopOnScreen
        } else 0

        val peekHeight = if (activity.behaviorConfirm != null && activity.behaviorConfirm!!.peekHeight > 0) {
            activity.behaviorConfirm!!.peekHeight
        } else {
            (screenHeight * 0.35f).toInt()
        }

        // Use the larger of the two to ensure we don't fit under an animating sheet
        var bottom = max(currentVisibleHeight, peekHeight)

        // 2. Add Promo banner height if visible
        if (include.composePromoBanner.visibility == View.VISIBLE || activity.promoBannerState.isVisible) {
            val promoHeight = if (include.composePromoBanner.height > 0) {
                include.composePromoBanner.height 
            } else {
                (70 * dp).toInt() // Fallback height for promo bar
            }
            bottom += promoHeight
            bottom += (8 * dp).toInt()
        }

        // 3. Add Busy/NoRegion banner height if visible
        if (include.llNoRegionFound.visibility == View.VISIBLE) {
            bottom += if (include.llNoRegionFound.height > 0) include.llNoRegionFound.height else (50 * dp).toInt()
            bottom += (8 * dp).toInt()
        }

        // 4. Add Bottom Safe Inset (Navigation Bar)
        bottom += getBottomSafeInset()

        // 5. Final extra safety margin
        bottom += (8 * dp).toInt()

        // Apply Padding
        logger.d("MapPadding: FindDriver top=$top, bottom=$bottom, statusBar=$statusBarHeight, toolbar=$toolbarHeight")
        // Use consistent horizontal padding (80px) to match triggerMapRecenter
        activity.mMap?.setPadding(80, top, 80, bottom)
    }

    private fun getStatusBarHeight(): Int {
        val resourceId = activity.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resourceId > 0) activity.resources.getDimensionPixelSize(resourceId) else 0
    }

    private fun getBottomSafeInset(): Int {
        val resourceId = activity.resources.getIdentifier("navigation_bar_height", "dimen", "android")
        return if (resourceId > 0) activity.resources.getDimensionPixelSize(resourceId) else 0
    }

    private fun isMapEdgeToEdge(): Boolean {
        val mapFragment = activity.supportFragmentManager.findFragmentById(R.id.googleMap)
        val mapView = mapFragment?.view ?: return false
        val location = IntArray(2)
        mapView.getLocationOnScreen(location)
        // If Y is 0, it starts at the very top of the screen (behind status bar)
        return location[1] == 0
    }

    fun updateFindDriverCameraBoundsDebounced(reason: String, durationMS: Int = 150) {
        findDriverCameraRunnable?.let { findDriverCameraHandler.removeCallbacks(it) }
        val newRunnable = Runnable {
            updateFindDriverCameraBounds(reason, durationMS)
        }
        findDriverCameraRunnable = newRunnable
        findDriverCameraHandler.postDelayed(newRunnable, 250)
    }

    private fun applyMapBoundsAndPadding(durationMS: Int) {
        updateFindDriverCameraBounds("LegacyApply", durationMS = durationMS)
    }

    fun setupCurrentLocationButton() {
        activity.updateMapOverlayPositions()
    }

    fun filterPolylineData() {
        // Reset the "too long" flag so polyline can be drawn for the new route
        activity.isToLong = false

        // Requirement Step 2: Plot markers immediately before starting polyline fetch
        plotFindDriverMarkersImmediate()

        // 1. Resolve Pickup Coordinates (Priority: Memory Model -> Memory Variable -> Disk Preference)
        var finalSrcLat = activity.selectedSourceLocation?.lat ?: activity.sourceLatitude
        var finalSrcLng = activity.selectedSourceLocation?.lng ?: activity.sourceLongitude
        
        if (finalSrcLat == 0.0) {
            // Fallback to manual source preferences, NEVER GPS fallback (KEY_LATITUDE) here 
            // because this is specifically for the route polyline.
            finalSrcLat = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_LAT).toDoubleOrNull() ?: 0.0
            finalSrcLng = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_LONG).toDoubleOrNull() ?: 0.0
        }

        // 2. Resolve Destination Coordinates
        var finalDstLat = activity.selectedDestinationLocation?.lat ?: activity.destinationLatitude
        var finalDstLng = activity.selectedDestinationLocation?.lng ?: activity.destinationLongitude
        
        if (finalDstLat == 0.0) {
            finalDstLat = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
            finalDstLng = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0
        }

        // Sync back to activity variables to ensure map markers and camera use the same values
        activity.sourceLatitude = finalSrcLat
        activity.sourceLongitude = finalSrcLng
        activity.destinationLatitude = finalDstLat
        activity.destinationLongitude = finalDstLng

        // 3. Validation
        if (finalSrcLat == 0.0 || finalDstLat == 0.0) {
            logger.e("filterPolylineData: ABORTED - missing coordinates src=$finalSrcLat, dst=$finalDstLat")
            return
        }

        val srcName = activity.selectedSourceLocation?.address ?: Preferences.get(activity.mContext, Preferences.KEY_SOURCE_NAME)
        val dstName = activity.selectedDestinationLocation?.address ?: Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME)

        logger.d("ROUTE_POLYLINE_REQUEST: caller='filterPolylineData', pickup='$srcName' ($finalSrcLat,$finalSrcLng), destination='$dstName' ($finalDstLat,$finalDstLng)")

        val routeKey = buildRouteKey(finalSrcLat, finalSrcLng, finalDstLat, finalDstLng)

        // Country-based polyline routing is centralized in LocationRoutingPolicy.
        val providerSelection = LocationRoutingPolicy.selectPolylineProvider(
            sourceLat = activity.sourceLatitude,
            sourceLng = activity.sourceLongitude,
            remotePolylineUrl = Constants.POLYLINE_URL,
            openStreetPolylineUrl = Constants.OPEN_STREET_POLYLINE_URL
        )

        val fallbackProviders = buildCountryPolylineFallback(
            isSaudiPickup = providerSelection.isSaudiPickup,
            remoteBaseUrl = providerSelection.remoteBaseUrl,
            hasRemotePolylineUrl = providerSelection.hasRemotePolylineUrl
        )

        val selectedProvider = providerSelection.selectedProvider
        val countryForLog = if (providerSelection.isSaudiPickup) "SA" else "NON_SA"
        logger.d(
            "filterPolylineData: country=$countryForLog, selectedProvider=$selectedProvider, routeKey=$routeKey"
        )

        if (shouldSkipDuplicateRoute(routeKey)) {
            logger.d("filterPolylineData: skipping duplicate request routeKey=$routeKey")
            return
        }

        val cachedPolylinePoints = FindDriverSessionCache.getPolyline(routeKey)
        if (!cachedPolylinePoints.isNullOrEmpty()) {
            logger.d(
                "filterPolylineData: polyline cache HIT routeKey=$routeKey provider=${FindDriverSessionCache.getPolylineProvider(routeKey)}"
            )
            startPolylineRequest(routeKey)
            handleResolvedPolyline(cachedPolylinePoints, routeKey)
            return
        }

        startPolylineRequest(routeKey)
        // Recenter immediately when polyline fetch starts to show markers properly
        updateFindDriverCameraBounds("RouteFetchStarted")

        if (providerSelection.isSaudiPickup && providerSelection.hasRemotePolylineUrl) {
            val urlToPass = com.inride.client.core.util.Utils.makeURLForSelf(
                providerSelection.remoteBaseUrl,
                activity.sourceLatitude,
                activity.sourceLongitude,
                activity.destinationLatitude,
                activity.destinationLongitude
            )
            logger.d("filterPolylineData: Saudi -> remote ORS url=$urlToPass")
            callSelfDirection(urlToPass, -1, fallbackProviders, routeKey)
        } else {
            logger.d("filterPolylineData: Non-Saudi or no remote ORS -> OSM routing first")
            callApiOpenStreetPolyline(-1, fallbackProviders, routeKey)
        }
    }

    private fun buildCountryPolylineFallback(
        isSaudiPickup: Boolean,
        remoteBaseUrl: String,
        hasRemotePolylineUrl: Boolean
    ): ArrayList<MapPriority?> {
        val providers = arrayListOf<MapPriority?>()
        if (isSaudiPickup) {
            if (hasRemotePolylineUrl) {
                providers.add(
                    MapPriority(
                        priorityOrder = 1,
                        mapName = "SELFSERVER",
                        info = Info(url = remoteBaseUrl)
                    )
                )
            }
            providers.add(MapPriority(priorityOrder = providers.size + 1, mapName = "OPENSTREET"))
        } else {
            // For non-Saudi requests, strictly use OSM and do not attempt ORS.
            providers.add(MapPriority(priorityOrder = 1, mapName = "OPENSTREET"))
        }
        return providers
    }

    fun callPolylineAterFail(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        routeKey: String = buildCurrentRouteKey()
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            logger.e("callPolylineAterFail: all providers exhausted (position=$updatePosition, size=${modify.size})")
            finishPolylineRequest(routeKey, success = false)
        } else {
            val mapName = modify[updatePosition]!!.mapName
            logger.d("callPolylineAterFail: trying next provider at position=$updatePosition, mapName=$mapName")
            if (mapName.equals("GOOGLE", ignoreCase = true)) {
                val google_key = Preferences.get(activity.mContext, Preferences.KEY_GOOGLE_MAP_KEY)
                val urlTopass = com.inride.client.core.util.Utils.makeURL(
                    google_key,
                    activity.sourceLatitude,
                    activity.sourceLongitude,
                    activity.destinationLatitude,
                    activity.destinationLongitude
                )
                logger.d("ROUTE_POLYLINE_REQUEST: caller='callPolylineAfterFail', provider='GOOGLE', url=$urlTopass")
                callGoogleDirection(urlTopass, updatePosition, modify, routeKey)
            } else if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                logger.d("ROUTE_POLYLINE_REQUEST: caller='callPolylineAfterFail', provider='OPENSTREET'")
                callApiOpenStreetPolyline(updatePosition, modify, routeKey)
            } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                val selfServerUrl = modify[updatePosition]?.info?.url ?: ""
                val urlTopass = com.inride.client.core.util.Utils.makeURLForSelf(
                    selfServerUrl,
                    activity.sourceLatitude,
                    activity.sourceLongitude,
                    activity.destinationLatitude,
                    activity.destinationLongitude
                )
                logger.d("ROUTE_POLYLINE_REQUEST: caller='callPolylineAfterFail', provider='SELFSERVER', url=$urlTopass")
                callSelfDirection(urlTopass, updatePosition, modify, routeKey)
            }
        }
    }

    fun resetPolylineRequestState() {
        inFlightRouteKey = null
        lastSuccessfulRouteKey = null
        placeholderRouteKey = null
        isRouteCameraAnimating = false
        isRouteDelayActive = false
        cameraAnimationRouteKey = null
        pendingFinalRouteKey = null
        pendingFinalRoutePoints = null
        placeholderPolyline?.remove()
        placeholderPolyline = null
    }

    fun openPlacePicker() {
        activity.showLocation(false)
        // Blue dot logic:
        // Always show the blue dot so the user can orient themselves, even for destination.
        if (ActivityCompat.checkSelfPermission(activity, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            activity.mMap?.isMyLocationEnabled = true
        }
        activity.binding!!.includeHomeInitial.whereToLayout.setVisibility(View.GONE)
        // Also hide the Compose Where-To card so it doesn't overlap the place picker
        activity.showComposeWhereToSheet(false)
        activity.menuImgView!!.visibility = View.GONE
        activity.binding!!.txtMainHeading.visibility = View.GONE
        activity.binding!!.includeFindDriver.relativeFindDriver.visibility = View.GONE

        // Hide customer markers & polyline so they don't show behind the picker
        if (activity.markersCustomers != null && activity.markersCustomers.isNotEmpty()) {
            for (marker in activity.markersCustomers) {
                marker.isVisible = false
            }
        }
        if (activity.pathToDropLocationPolyline != null) {
            activity.pathToDropLocationPolyline!!.isVisible = false
        }
        // Hide nearby driver markers from vehicle listing
        if (activity.mDriverList != null && activity.mDriverList!!.isNotEmpty()) {
            for (driver in activity.mDriverList!!) {
                driver?.marker?.isVisible = false
            }
        }

        activity.placePickerState.isNoRegion = false
        activity.binding!!.composePlacePicker.visibility = View.VISIBLE

        if (activity.currentLatitude == 0.0 && Preferences.get(activity.mContext, Preferences.KEY_LATITUDE) != "") {
            activity.currentLatitude = Preferences.get(activity.mContext, Preferences.KEY_LATITUDE).toDouble()
            activity.currentLongitude = Preferences.get(activity.mContext, Preferences.KEY_LONGITUDE).toDouble()
        }

        val isSource = !activity.currentEditFocus
        val savedName: String = if (isSource) {
            Preferences.get(activity.mContext, Preferences.KEY_SOURCE_NAME) ?: ""
        } else {
            Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
        }
        // Labels always set regardless of savedName
        val labelText = if (isSource) activity.getString(R.string.set_pickup_loc)
            else activity.getString(R.string.set_destination)
        val subtitleText = if (isSource) activity.getString(R.string.confirm_pickup_loc)
            else activity.getString(R.string.confirm_your_destination)

        activity.placePickerState.isVisible = true
        activity.placePickerState.isSource = isSource
        activity.placePickerState.buttonText = if (isSource)
            activity.getString(R.string.confirm_location)
        else activity.getString(R.string.confirm_destination)

        // Always set labels so the confirm text is visible from the start
        activity.placePickerState.placeName = labelText
        activity.placePickerState.placeAddress = subtitleText
        // Always show loading shimmer — we'll always trigger a fresh geocode
        activity.placePickerState.isLoading = true
        // Skip the first onCameraIdle geocode since we trigger one manually below
        activity.placePickerState.skipInitialShimmer = true
        // Fix coordinates handoff: check memory, then preferences before fallback
        val memoryLat = if (isSource) activity.sourceLatitude else activity.destinationLatitude
        val memoryLng = if (isSource) activity.sourceLongitude else activity.destinationLongitude
        
        val prefLatKey = if (isSource) Preferences.KEY_SOURCE_LAT else Preferences.KEY_DESTINATION_LAT
        val prefLngKey = if (isSource) Preferences.KEY_SOURCE_LONG else Preferences.KEY_DESTINATION_LONG

        val prefLat = Preferences.get(activity.mContext, prefLatKey).toDoubleOrNull() ?: 0.0
        val prefLng = Preferences.get(activity.mContext, prefLngKey).toDoubleOrNull() ?: 0.0

        val deviceLat = activity.currentLatitude
        val deviceLng = activity.currentLongitude

        val chosenSource: String
        val mapLat: Double
        val mapLng: Double

        if (memoryLat != 0.0 && memoryLng != 0.0) {
            mapLat = memoryLat
            mapLng = memoryLng
            chosenSource = "current_destination"
        } else if (prefLat != 0.0 && prefLng != 0.0) {
            mapLat = prefLat
            mapLng = prefLng
            chosenSource = "preferences"
        } else if (deviceLat != 0.0 && deviceLng != 0.0) {
            mapLat = deviceLat
            mapLng = deviceLng
            chosenSource = "default"
        } else {
            // Fallback to default coordinates
            mapLat = 22.572645 // Kolkata lat
            mapLng = 88.363895 // Kolkata lng
            chosenSource = "default"
        }

        val mapTargetLocation = LatLng(mapLat, mapLng)

        // Log point 5 (and 9 on subsequent opens): MAP_DEST_DEBUG: set_on_map_opened
        if (!isSource) {
            android.util.Log.d(
                "MAP_DEST_DEBUG",
                """
                set_on_map_opened - initial_camera_lat: $mapLat, initial_camera_lng: $mapLng, source_of_latlng: $chosenSource
                Detailed sources:
                - intentLatLng: not_passed
                - savedPreferenceLatLng: ($prefLat, $prefLng)
                - currentDestinationLatLng: ($memoryLat, $memoryLng)
                - lastConfirmedDestinationLatLng: ${Preferences.get(activity.mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME")}
                """.trimIndent()
            )
            android.util.Log.d(
                "MAP_DEST_DEBUG",
                "second_open_destination_source - chosen_source: $chosenSource, lat: $mapLat, lng: $mapLng"
            )
        }

        // Reset stale name so confirm won't send the previous session's address
        activity.selectedPlaceSetOnMap = ""
        activity.selectedLatSetOnMap = mapTargetLocation.latitude
        activity.selectedLongSetOnMap = mapTargetLocation.longitude

        if (isSource) {
            activity.mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(mapTargetLocation, 17.0f))
        } else {
            activity.mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(mapTargetLocation, 15.0f))
        }

        // ALWAYS trigger a fresh geocode — even if savedName exists from a previous pick.
        // The user's map position may have changed, so we need a fresh address.
        activity.filterReverseGeoCodeData(false, true)
    }

    fun setOnMapSourceClick() {
        logger.d("MapPadding: 4")
        val bottomPaddingPx = Utils.dpToPx(activity, 230)
        activity.mMap!!.setPadding(0, 0, 0, bottomPaddingPx)

        if (activity.pathToDropLocationPolyline != null) {
            activity.pathToDropLocationPolyline!!.remove()
        }
        MarkerHelper().clearCustomerMarkers(activity.markersCustomers)
        activity.isFromMarkerClick = false
        activity.updateNativeRecenterVisibility(false)
        activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
        activity.binding!!.rrBlurToolbar.visibility = View.GONE
        activity.manageState = ApiResponseFlags.OPEN_PLACE_SOURCE

        Utils.hideKeyboard(activity)
        activity.currentEditFocus = false

        // Always prefer active autocomplete results over potentially stale sourceLatitude.
        val firstResult = activity.whereToState.sourceSearchResults.firstOrNull()
        if (firstResult != null && firstResult.lat != 0.0 && firstResult.lng != 0.0) {
            activity.sourceLatitude = firstResult.lat
            activity.sourceLongitude = firstResult.lng
            logger.d("setOnMapSourceClick: seeding from autocomplete '${firstResult.primaryText}' (${firstResult.lat},${firstResult.lng})")
        } else if (activity.whereToState.sourceText.trim().isNotEmpty() && !activity.whereToState.isPickupUsingCurrentLocation) {
            if (activity.sourceLatitude == 0.0 || activity.sourceLongitude == 0.0) {
                try {
                    val geocoder = android.location.Geocoder(activity, java.util.Locale.getDefault())
                    val addresses = geocoder.getFromLocationName(activity.whereToState.sourceText.trim(), 1)
                    if (!addresses.isNullOrEmpty()) {
                        activity.sourceLatitude = addresses[0].latitude
                        activity.sourceLongitude = addresses[0].longitude
                        logger.d("setOnMapSourceClick: geocoded sourceText to (${activity.sourceLatitude},${activity.sourceLongitude})")
                    }
                } catch (e: Exception) {
                    logger.e("setOnMapSourceClick: Geocoding failed", e)
                }
            }
        } else {
            activity.sourceLatitude = 0.0
            activity.sourceLongitude = 0.0
            logger.d("setOnMapSourceClick: query empty or using current location, resetting source to current location")
        }

        openPlacePicker()
    }

    fun setOnMapDestinationClick() {
        val destLat = activity.destinationLatitude
        val destLng = activity.destinationLongitude
        android.util.Log.d(
            "MAP_DEST_DEBUG",
            "opening_set_destination - passed_lat: $destLat, passed_lng: $destLng"
        )
        logger.d("MapPadding: 5")
        val bottomPaddingPx = Utils.dpToPx(activity, 230)
        activity.mMap!!.setPadding(0, 0, 0, bottomPaddingPx)

        if (activity.pathToDropLocationPolyline != null) {
            activity.pathToDropLocationPolyline!!.remove()
        }
        MarkerHelper().clearCustomerMarkers(activity.markersCustomers)
        activity.isFromMarkerClick = false
        activity.updateNativeRecenterVisibility(false)
        activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
        activity.binding!!.rrBlurToolbar.visibility = View.GONE
        activity.manageState = ApiResponseFlags.OPEN_PLACE_DEST
        Utils.hideKeyboard(activity)
        activity.currentEditFocus = true

        // Always prefer active autocomplete results over potentially stale destinationLatitude.
        // Stale coords from a previous session can be 2-3km off the typed address.
        val firstResult = activity.whereToState.destinationSearchResults.firstOrNull()
        if (firstResult != null && firstResult.lat != 0.0 && firstResult.lng != 0.0) {
            activity.destinationLatitude = firstResult.lat
            activity.destinationLongitude = firstResult.lng
            logger.d("setOnMapDestinationClick: seeding from autocomplete '${firstResult.primaryText}' (${firstResult.lat},${firstResult.lng})")
        } else if (activity.whereToState.destinationText.trim().isNotEmpty()) {
            if (activity.destinationLatitude == 0.0 || activity.destinationLongitude == 0.0) {
                try {
                    val geocoder = android.location.Geocoder(activity, java.util.Locale.getDefault())
                    val addresses = geocoder.getFromLocationName(activity.whereToState.destinationText.trim(), 1)
                    if (!addresses.isNullOrEmpty()) {
                        activity.destinationLatitude = addresses[0].latitude
                        activity.destinationLongitude = addresses[0].longitude
                        logger.d("setOnMapDestinationClick: geocoded destinationText to (${activity.destinationLatitude},${activity.destinationLongitude})")
                    }
                } catch (e: Exception) {
                    logger.e("setOnMapDestinationClick: Geocoding failed", e)
                }
            }
        } else {
            activity.destinationLatitude = 0.0
            activity.destinationLongitude = 0.0
            logger.d("setOnMapDestinationClick: query empty, resetting destination to use current location")
        }

        openPlacePicker()
    }

    fun setMarkerBounce(marker: Marker) {
        @Suppress("DEPRECATION")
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

    fun showCurvedPolyline(p1: LatLng, p2: LatLng, k: Double) {
        val d = SphericalUtil.computeDistanceBetween(p1, p2)
        val h = SphericalUtil.computeHeading(p1, p2)

        val p = SphericalUtil.computeOffset(p1, d * 0.5, h)

        val x = (1 - k * k) * d * 0.5 / (2 * k)
        val r = (1 + k * k) * d * 0.5 / (2 * k)

        val c = SphericalUtil.computeOffset(p, x, h + 90.0)

        val options = PolylineOptions()
        val pattern = Arrays.asList<PatternItem?>(Dash(1f), Gap(0f))

        val h1 = SphericalUtil.computeHeading(c, p1)
        val h2 = SphericalUtil.computeHeading(c, p2)

        val numpoints = 100
        val step = (h2 - h1) / numpoints

        val builder = LatLngBounds.Builder()
        builder.include(p1).include(p2)
        
        // Include curve points in bounds so the whole arc is visible
        for (i in 0..<numpoints) {
            val pi = SphericalUtil.computeOffset(c, r, h1 + i * step)
            options.add(pi)
            builder.include(pi)
        }
        
        if (!activity.isSingleMapRidePanelActive()) {
            activity.mMap!!.clear()
            activity.activeRideMapHelper.resetMarkerReferences()
            activity.pathToDropLocationPolyline = null
            activity.resetLastRefreshedMarkerState()
        }
        val markerA = AddCustomerHelper().addCustomerPointNoneA(activity.mMap!!, p1, activity.mContext)
        val markerB = AddCustomerHelper().addCustomerPointNoneB(activity.mMap!!, p2, activity.mContext)
        
        // Track markers for cleanup
        if (markerA != null) activity.markersCustomers.add(markerA)
        if (markerB != null) activity.markersCustomers.add(markerB)

        val dp = activity.resources.displayMetrics.density
        // Use actual bottom sheet peek height for bottom padding
        val sheetPeek = if (activity.behaviorConfirm != null && activity.behaviorConfirm!!.peekHeight > 0) {
            activity.behaviorConfirm!!.peekHeight
        } else {
            (activity.screenHeight * 0.35f).toInt()
        }
        val bottom = sheetPeek + (12 * dp).toInt() 
        val horizontal = (50 * dp).toInt()
        val top = (150 * dp).toInt()

        logger.d("MapPadding: 8, bottom=$bottom")
        activity.mMap!!.setPadding(horizontal, top, horizontal, bottom)

        logger.d("Google-Animater: 11")
        activity.mMap!!.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), (40 * dp).toInt()), 800, null)
        
        // Store polyline reference for cleanup
        activity.pathToDropLocationPolyline = activity.mMap!!.addPolyline(
            options.width(10f).color(activity.getColor(R.color.dark_blue)).geodesic(false).pattern(pattern)
        )
    }

    private fun hideMarker(v: View, duration: Int) {
        v.animate().alpha(0f).duration = duration.toLong()
    }

    fun addCurrentLocationMarker(map: GoogleMap, latLng: LatLng): Marker? {
        Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LAT, latLng.latitude.toString() + "")
        Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LONG, latLng.longitude.toString() + "")

        val markerOptions = MarkerOptions().position(latLng)
            .title(activity.getString(R.string.current_location))
            .snippet("Current")
            .icon(bitmapDescriptorFromVector(activity.mContext, R.drawable.current_location_pin))
        return map.addMarker(markerOptions)
    }

    fun bitmapDescriptorFromVector(context: Context, vectorResId: Int): BitmapDescriptor {
        val vectorDrawable = ContextCompat.getDrawable(activity.mContext, vectorResId)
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

    @Suppress("UNCHECKED_CAST")
    @JvmOverloads
    fun changeTimeInMarkerRegion(
        type: String,
        regions: ArrayList<Region?>?,
        pos: Int,
        source: String = "GET_REGION_FARE/ETA_API/SOCKET"
    ) {
        MarkerHelper().changeTimeInMarkerRegion(
            type = type,
            regions = regions as? MutableList<Region?>?,
            pos = pos,
            sourceLatitude = activity.sourceLatitude,
            sourceLongitude = activity.sourceLongitude,
            destinationLatitude = activity.destinationLatitude,
            destinationLongitude = activity.destinationLongitude,
            isScheduleON = activity.isScheduleON,
            scheduleDateTime = activity.scheduleDateTime,
            mMap = activity.mMap,
            mContext = activity,
            markersCustomers = activity.markersCustomers,
            layoutInflater = activity.layoutInflater,
            source = source
        )
    }

    fun getTextBitmap(context: Context, text: String?, fontSize: Int): Bitmap {
        min(ASSL.Xscale(), ASSL.Yscale())
        val textView = TextView(context)
        val textToWrite = text ?: "--"
        textView.text = textToWrite

        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (2 * fontSize.toFloat()).toInt().toFloat())
        // FIX 4: Use cached typeface — avoids repeated disk reads on every marker draw.
        textView.typeface = getPoppinsTypeface(context)
        textView.setPadding(0, 5, 0, 0)
        val boundsText = Rect()
        val width = (57.0f * 0.85 * 2).toInt()
        val height = (95.0f * 0.85 * 2).toInt()

        val conf = Bitmap.Config.ARGB_8888
        val bmpText = Bitmap.createBitmap(width, height, conf)

        val paint: Paint = textView.paint
        val isArabic = com.inride.client.core.util.LocaleHelper.getLanguage(context) == "ar" || Locale.getDefault().language == "ar"
        if (isArabic) {
            paint.isFakeBoldText = true
            try {
                paint.typeface = android.graphics.Typeface.create(paint.typeface, android.graphics.Typeface.BOLD)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            paint.textSize *= 1.25f
        }
        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText)
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.WHITE

        val canvasText = Canvas(bmpText)

        val shape = context.resources.getDrawable(R.drawable.marker_newpink)
        shape.setBounds(0, 0, bmpText.width, bmpText.height)
        shape.draw(canvasText)
        if (text != null) {
            var minsText = context.getString(R.string.min).uppercase(Locale.getDefault())
            try {
                minsText =
                    if (text.toDouble().roundToInt() > 1) context.getString(R.string.mins).uppercase(
                        Locale.getDefault()
                    ) else context.getString(R.string.min).uppercase(Locale.getDefault())
            } catch (e: Exception) {
                e.printStackTrace()
            }
            val extraMargin = if (text.equals("-", ignoreCase = true)) (50f * 2).toInt() else 0

            // Increase text size for the min/mins label
            val originalTextSize = paint.textSize
            paint.textSize = originalTextSize * 2.0f
            canvasText.drawText(
                minsText,
                (canvasText.width / 2).toFloat(),
                ((23f * 2).toInt() + boundsText.height() + extraMargin).toFloat(),
                paint
            )
            // Restore original text size for the number
            paint.textSize = originalTextSize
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

    fun createArrivedMarker(): Bitmap {
        val markerLayout = activity.layoutInflater.inflate(R.layout.pink_marker_layout, null)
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

    fun getArriveTextBitmapSvg(context: Context?, text: String?, fontSize: Int): Bitmap {
        val markerLayout = activity.layoutInflater.inflate(R.layout.arrived_marker_layout, null)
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

    fun getScheduleDateTextBitmapSvg(context: Context?, text: String?, fontSize: Int): Bitmap {
        val markerLayout = activity.layoutInflater.inflate(R.layout.schedule_marker_layout, null)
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

    private fun callGetCityApiOnSetOnMap(selectedLat: Double, selectLong: Double) {
        activity.selectedLatSetOnMap = selectedLat
        activity.selectedLongSetOnMap = selectLong
        activity.filterReverseGeoCodeData(false, true)
    }

    fun addSetOnMapMarker(latLng: LatLng): Marker? {
        val poolMarkerOptionStart = MarkerOptions()
        poolMarkerOptionStart.title("Pickup location")
        poolMarkerOptionStart.position(latLng)
        poolMarkerOptionStart.zIndex(2.0f)
        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromResource(R.drawable.place_picker_marker))
       // poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker_marker))
        return activity.mMap!!.addMarker(poolMarkerOptionStart)
    }

    fun openSourcePickerFroFindDriverScreen() {
        activity.isFromMarkerClick = true
        activity.currentEditFocus = false
        activity.manageState =
            ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER

        if (activity.markersCustomers != null && activity.markersCustomers.isNotEmpty()) {
            activity.markersCustomers[0].isVisible = false
            activity.markersCustomers[1].isVisible = false
        }
        if (activity.pathToDropLocationPolyline != null) {
            activity.pathToDropLocationPolyline!!.isVisible = false
        }
        logger.d("MapPadding: 9")
        val density = activity.resources.displayMetrics.density
        val paddingPx = (230 * density).toInt()
        activity.mMap!!.setPadding(0, 0, 0, paddingPx)

        activity.binding!!.includeHomeInitial.whereToLayout.setVisibility(View.GONE)
        activity.menuImgView!!.visibility = View.GONE
        activity.updateNativeRecenterVisibility(false)
        activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
        activity.binding!!.txtMainHeading.visibility = View.GONE
        activity.binding!!.includeFindDriver.relativeFindDriver.visibility = View.GONE

        // Show Compose place picker overlay — always trigger fresh geocode
        activity.placePickerState.isNoRegion = false
        activity.placePickerState.isVisible = true
        activity.placePickerState.isSource = true
        activity.placePickerState.buttonText = activity.getString(R.string.confirm_location)
        activity.placePickerState.isLoading = true
        activity.placePickerState.skipInitialShimmer = true
        activity.placePickerState.placeName = activity.getString(R.string.conf_pickup_loc)
        activity.placePickerState.placeAddress = activity.getString(R.string.pick_uploc)
        activity.selectedPlaceSetOnMap = ""
        activity.selectedLatSetOnMap = activity.sourceLatitude
        activity.selectedLongSetOnMap = activity.sourceLongitude
        
        android.util.Log.d("SET_ON_MAP_OPENED_FROM_MARKER", "📍 target=SOURCE, currentSource='${activity.selectedSourceLocation?.address}', currentDestination='${activity.selectedDestinationLocation?.address}', markerLatLng=(${activity.sourceLatitude},${activity.sourceLongitude})")
        activity.editMapTarget = HomeActivity.EditMapTarget.SOURCE

        // Make the ComposeView visible (state alone isn't enough — the View must be VISIBLE)
        activity.binding!!.composePlacePicker.visibility = View.VISIBLE

        val currentLocation = LatLng(activity.sourceLatitude, activity.sourceLongitude)
        @Suppress("DEPRECATION")
        Handler().postDelayed({
            activity.mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f),
                500,
                null
            )
        }, 500)

        // Trigger fresh geocode for current position
        activity.filterReverseGeoCodeData(false, true)
    }

    fun openDestinationPickerFroFindDriverScreen() {
        activity.isFromMarkerClick = true
        activity.currentEditFocus = true
        activity.manageState = ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER

        if (activity.markersCustomers != null && activity.markersCustomers.isNotEmpty()) {
            activity.markersCustomers[0].isVisible = false
            activity.markersCustomers[1].isVisible = false
        }
        if (activity.pathToDropLocationPolyline != null) {
            activity.pathToDropLocationPolyline!!.isVisible = false
        }

        logger.d("MapPadding: 10")
        val density = activity.resources.displayMetrics.density
        val paddingPx = (230 * density).toInt()
        activity.mMap!!.setPadding(0, 0, 0, paddingPx)

        logger.d("longitude: ${activity.destinationLatitude}")
        activity.binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.GONE)
        activity.updateNativeRecenterVisibility(false)
        activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
        activity.menuImgView!!.visibility = View.GONE
        activity.binding!!.txtMainHeading!!.visibility = View.GONE
        activity.binding!!.includeFindDriver.relativeFindDriver!!.visibility = View.GONE

        // Show Compose place picker overlay — always trigger fresh geocode
        activity.placePickerState.isNoRegion = false
        activity.placePickerState.isVisible = true
        activity.placePickerState.isSource = false
        activity.placePickerState.buttonText = activity.getString(R.string.confirm_destination)
        activity.placePickerState.isLoading = true
        activity.placePickerState.skipInitialShimmer = true
        activity.placePickerState.placeName = activity.getString(R.string.cnf_drop)
        activity.placePickerState.placeAddress = activity.getString(R.string.destination)
        activity.selectedPlaceSetOnMap = ""
        activity.selectedLatSetOnMap = activity.destinationLatitude
        activity.selectedLongSetOnMap = activity.destinationLongitude
        
        android.util.Log.d("SET_ON_MAP_OPENED_FROM_MARKER", "📍 target=DESTINATION, currentSource='${activity.selectedSourceLocation?.address}', currentDestination='${activity.selectedDestinationLocation?.address}', markerLatLng=(${activity.destinationLatitude},${activity.destinationLongitude})")
        activity.editMapTarget = HomeActivity.EditMapTarget.DESTINATION

        // Make the ComposeView visible
        activity.binding!!.composePlacePicker.visibility = View.VISIBLE

        val currentLocation = LatLng(activity.destinationLatitude, activity.destinationLongitude)
        activity.mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f))
        @Suppress("DEPRECATION")
        Handler().postDelayed({
            activity.mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f),
                500,
                null
            )
        }, 500)

        // Trigger fresh geocode for current position
        activity.filterReverseGeoCodeData(false, true)
    }

    fun onMarkerClick(marker: Marker): Boolean {
        if (activity.markersCustomers.size >= 2) {
            when (marker) {
                activity.markersCustomers[0] -> {
                    openSourcePickerFroFindDriverScreen()
                    return true // consume click — prevent default info window & camera move
                }
                activity.markersCustomers[1] -> {
                    openDestinationPickerFroFindDriverScreen()
                    return true
                }
            }
        }
        return false
    }

    fun onMapReady(p0: GoogleMap) {
        activity.mMap = p0
        logger.e("screenHeight== ${activity.screenHeight}")
        val padding = (activity.screenHeight / 100.0f).toInt() * 42
        activity.mMap!!.setPadding(0, 0, 0, padding)
        activity.mMap!!.setOnMarkerClickListener(activity)

        activity.mMap!!.uiSettings.isMapToolbarEnabled = false

        if (Preferences.get(activity.mContext, Preferences.KEY_LATITUDE) != "") {
            activity.currentLatitude = Preferences.get(activity.mContext, Preferences.KEY_LATITUDE).toDouble()
            activity.currentLongitude = Preferences.get(activity.mContext, Preferences.KEY_LONGITUDE).toDouble()
        }
        val currentLocation = LatLng(activity.currentLatitude, activity.currentLongitude)

        MarkerHelper().clearCurrentLocationMarker(activity.markersCurrentLocation)

        // FIX 3: Load map style JSON off the main thread (it's 7KB / 30-element JSON).
        // loadRawResourceStyle() parses the file synchronously; doing it on Dispatchers.IO
        // frees the main thread for the first map frame to render sooner.
        activity.lifecycleScope.launch {
            val styleOptions = withContext(Dispatchers.IO) {
                MapStyleOptions.loadRawResourceStyle(activity, R.raw.map_style)
            }
            activity.mMap?.setMapStyle(styleOptions)
        }

        // FIX 1: Use moveCamera (instant) instead of animateCamera(900ms).
        // The 900ms animation was blocking onMapLoadedCallback from firing, keeping the
        // placeholder visible for an extra second minimum. The polyline setup later
        // (setupGoogleMap) already does a proper animated camera fit when a route is shown.
        val isFromBookAgain = activity.intent.getBooleanExtra("isFromBookAgain", false)
        if (isFromBookAgain) {
            val intentSrcLat = activity.intent.getDoubleExtra("pickupLatitude", 0.0)
            val intentSrcLng = activity.intent.getDoubleExtra("pickupLongitude", 0.0)
            val intentDropLat = activity.intent.getDoubleExtra("dropLatitude", 0.0)
            val intentDropLng = activity.intent.getDoubleExtra("dropLongitude", 0.0)
            
            if (intentSrcLat != 0.0 && intentSrcLng != 0.0) {
                val center = LatLng(intentSrcLat, intentSrcLng)
                activity.mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 12f))
            } else {
                activity.mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f))
            }

            // Fix: Re-trigger polyline and marker updates now that map is ready
            activity.filterPolylineData()
            activity.refreshDriverMarkers()
        } else {
            activity.mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f))
            activity.refreshDriverMarkers("MAP_READY_DEFAULT")
            activity.startDriverLookupPolling("MAP_READY_DEFAULT")
        }

        activity.mMap!!.uiSettings.isMyLocationButtonEnabled = false
        activity.mMap!!.uiSettings.isCompassEnabled = false
        activity.mMap!!.uiSettings.isRotateGesturesEnabled = false
        
        if (ActivityCompat.checkSelfPermission(activity, permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || 
            ActivityCompat.checkSelfPermission(activity, permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            if (!activity.isSingleMapRidePanelActive()) {
                activity.mMap!!.isMyLocationEnabled = true
            } else {
                activity.mMap!!.isMyLocationEnabled = false
            }
        }

        activity.mMap!!.uiSettings.isScrollGesturesEnabled = false
        activity.mMap!!.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = false

        Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString() + "")
        Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString() + "")
        // FIX 2: API calls moved to onMapLoadedCallback in HomeActivity so they don't
        // compete with tile network requests during the initial map render.
        // See HomeActivity.onMapReady() where callGetSetting/callApiWhereToNearMe are now called.

        @Suppress("DEPRECATION")
        Handler().postDelayed({ activity.updateTabAddress() }, 500)

        val mapTouchFragment = activity.mapTouchFragment
        if (mapTouchFragment != null) {
            val map = activity.mMap!!
            object : MapStateListener(map, mapTouchFragment, activity) {
                override fun onMapTouched() {
                }

                override fun onMapReleased() {
                }

                override fun onMapUnsettled() {
                }

                override fun onMapSettled() {
                    val dis = Utils.distanceFrom_in_Km(
                        activity.currentLatitude,
                        activity.currentLongitude,
                        activity.mMap!!.cameraPosition.target.latitude,
                        activity.mMap!!.cameraPosition.target.longitude
                    )
                    logger.e("cameramoveeee testset$dis")
                    if (dis > 200) {
                    } else {
                    }
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(
                activity,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                activity,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!activity.isSingleMapRidePanelActive()) {
            activity.mMap!!.isMyLocationEnabled = true
        } else {
            activity.mMap!!.isMyLocationEnabled = false
        }

        // Detect user-initiated map gestures to suppress auto-recentering for 30 seconds
        activity.mMap!!.setOnCameraMoveStartedListener { reason ->
            if (reason == com.google.android.gms.maps.GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) {
                // Cancel any existing recenter timer
                autoRecenterRunnable?.let { autoRecenterHandler.removeCallbacks(it) }
                
                onUserGesture()
                
                // Start a new 30-second countdown
                val newRunnable = Runnable {
                    activity.triggerMapRecenter("AutoRecenterInactivity")
                }
                autoRecenterRunnable = newRunnable
                autoRecenterHandler.postDelayed(newRunnable, 30_000L)

                if (activity.isSingleMapRidePanelActive()) {
                    activity.activeRideMapHelper.onUserGesture()
                }
            }
        }

        activity.mMap!!.setOnCameraMoveListener {
            // Place picker (Compose): show shadow during camera move.
            if (activity.placePickerState.isVisible) {
                activity.placePickerState.isShadowVisible = true
                // Clear stale address — user is dragging to a new location.
                // This prevents confirm from using the old geocoded address.
                // The new address will be set by onCameraIdle geocode, or
                // by fetchAddressSync() in onPlacePickerConfirmClick if needed.
                activity.selectedPlaceSetOnMap = ""

                // Geofence check: update confirm button enabled state in real-time while dragging.
                val geofenceCenter = activity.geofenceCenter
                if (geofenceCenter != null) {
                    val markerPos = activity.mMap!!.cameraPosition.target
                    val distanceMeters = SphericalUtil.computeDistanceBetween(geofenceCenter, markerPos)
                    activity.placePickerState.isConfirmEnabled = distanceMeters <= GEOFENCE_RADIUS_METERS
                }
            }
            // Zoom tracking for scroll gesture management
            activity.mMap!!.cameraPosition.zoom.toInt()
            if (activity.previousZoomLevel != activity.mMap!!.cameraPosition.zoom.toInt()) {
                activity.mMap!!.uiSettings.isScrollGesturesEnabled = false
                activity.mMap!!.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = false
            }
            activity.previousZoomLevel = activity.mMap!!.cameraPosition.zoom.toInt()
        }

        activity.mMap!!.setOnCameraIdleListener {
            activity.mMap!!.uiSettings.isScrollGesturesEnabled = true
            activity.mMap!!.uiSettings.isScrollGesturesEnabledDuringRotateOrZoom = true

            val zoomLevel = activity.mMap!!.cameraPosition.zoom.toInt()
            logger.e("shubham-zoomLevel-onCameraIdle $zoomLevel")

            if (activity.mDriverList != null && activity.mDriverList!!.isNotEmpty()) {
                if (activity.binding!!.includeFindDriver.relativeFindDriver!!.visibility == View.VISIBLE && activity.vehiclesRegionAdapter != null && activity.vehiclesRegionAdapter!!.selectedRegion != null) {
                    for (i in activity.mDriverList!!.indices) {
                        val driver = activity.mDriverList!![i] ?: continue
                        if (activity.vehiclesRegionAdapter!!.selectedRegion!!.vehicleType == driver.vehicleType) {
                            // If marker doesn't exist, create it. Otherwise just update icon/visibility.
                            if (driver.marker == null) {
                                driver.marker = MarkerHelper().addCarMarkerAndGet(
                                    LatLng(driver.latitude ?: 0.0, driver.longitude ?: 0.0),
                                    activity.mMap, activity.mContext
                                )
                            }
                            
                            driver.marker?.isVisible = true
                            driver.marker?.alpha = 1f
                            
                            ZoomIcon.setIconAsPerZoomLevelCategory(
                                "1",
                                activity.mContext,
                                zoomLevel,
                                driver,
                                activity.pastLatLngRide,
                                activity.newLatLngRide
                            )
                        } else {
                            // Hide non-matching vehicle types
                            driver.marker?.isVisible = false
                            driver.marker?.alpha = 0f
                        }
                    }
                } else {
                    logger.e("mDriverList-- ${activity.mDriverList!!.size}")
                    if (activity.mDriverList != null) {
                        for (i in activity.mDriverList!!.indices) {
                            val driver = activity.mDriverList!![i] ?: continue
                            if (driver.marker != null) {
                                ZoomIcon.setIconAsPerZoomLevel(
                                    activity.mContext,
                                    zoomLevel,
                                    driver,
                                    activity.pastLatLngRide,
                                    activity.newLatLngRide
                                )
                            }
                        }
                    }
                }
            }

            // Place picker (Compose): trigger reverse geocode on camera idle (debounced)
            if (activity.placePickerState.isVisible) {
                activity.placePickerState.isShadowVisible = false

                // Geofence check: update confirm button enabled state when camera settles.
                val geofenceCenter = activity.geofenceCenter
                if (geofenceCenter != null) {
                    val markerPos = activity.mMap!!.cameraPosition.target
                    val distanceMeters = SphericalUtil.computeDistanceBetween(geofenceCenter, markerPos)
                    activity.placePickerState.isConfirmEnabled = distanceMeters <= GEOFENCE_RADIUS_METERS
                    android.util.Log.d("GEOFENCE", "camera_idle_geofence_check: distance=${distanceMeters.toInt()}m, enabled=${activity.placePickerState.isConfirmEnabled}")
                }

                // Skip the first camera idle when address is already shown (e.g., opening
                // Set on Map with a saved address). Only geocode on subsequent map drags.
                if (activity.placePickerState.skipInitialShimmer) {
                    activity.placePickerState.skipInitialShimmer = false
                } else {
                    // FIX 6: Debounce increased from 150ms → 400ms.
                    // 150ms was too short — the initial moveCamera() in onMapReady would
                    // immediately trigger a reverse geocode API call on camera idle,
                    // adding another network request during map startup.
                    geocodeDebounceRunnable?.let { geocodeDebounceHandler.removeCallbacks(it) }
                    val latLng = activity.mMap!!.cameraPosition.target
                    geocodeDebounceRunnable = Runnable {
                        if (activity.placePickerState.isVisible) {
                            callGetCityApiOnSetOnMap(latLng.latitude, latLng.longitude)
                        }
                    }
                    geocodeDebounceHandler.postDelayed(geocodeDebounceRunnable!!, 400)
                }
            }
        }
 
        if (activity.binding!!.includeFindDriver.relativeFindDriver!!.visibility == View.VISIBLE) {
            plotFindDriverMarkersImmediate()
        }
    }

    fun showLocation(isApiCall: Boolean) {
        if (ActivityCompat.checkSelfPermission(
                activity,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                activity,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        activity.fusedLocationClient!!.lastLocation
            .addOnSuccessListener(activity, OnSuccessListener { location: Location? ->
                if (location != null) {
                    if (location.longitude != 0.0) {
                        Preferences.save(
                            activity,
                            Preferences.KEY_LATITUDE,
                            location.latitude.toString()
                        )
                        Preferences.save(
                            activity,
                            Preferences.KEY_LONGITUDE,
                            location.longitude.toString()
                        )
                        if (isApiCall) {
                            activity.filterReverseGeoCodeData(false, false)
                        }

                        if (Preferences.get(activity.mContext, Preferences.KEY_LATITUDE) != "") {
                            activity.currentLatitude =
                                Preferences.get(activity.mContext, Preferences.KEY_LATITUDE).toDouble()
                            activity.currentLongitude =
                                Preferences.get(activity.mContext, Preferences.KEY_LONGITUDE).toDouble()
                        }
                        LatLng(activity.currentLatitude, activity.currentLongitude)

                        MarkerHelper().clearCurrentLocationMarker(activity.markersCurrentLocation)
                    } else {
                        Toast.makeText(
                            activity.mContext,
                            "Unable to fetch your location",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    activity.locationManager = activity.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                    if (activity.locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        if (ActivityCompat.checkSelfPermission(
                                activity,
                                permission.ACCESS_FINE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                                activity,
                                permission.ACCESS_COARSE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            return@OnSuccessListener
                        }
                        activity.locationManager!!.requestSingleUpdate(criteria, activity, null)
                    } else if (activity.locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        activity.locationManager!!.requestSingleUpdate(criteria, activity, null)
                    } else {
                        Toast.makeText(activity, activity.getString(com.inride.client.R.string.please_enable_gps), Toast.LENGTH_SHORT).show()
                        activity.startActivityForResult(
                            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
                            155
                        )
                    }
                }
            })
    }

    fun showCurrentLocationAndCenter() {
        if (ActivityCompat.checkSelfPermission(
                activity,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                activity,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        activity.fusedLocationClient!!.lastLocation
            .addOnSuccessListener(activity, OnSuccessListener { location: Location? ->
                if (location != null) {
                    if (location.longitude != 0.0) {
                        activity.currentLatitude = location.latitude
                        activity.currentLongitude = location.longitude
                        Preferences.save(
                            activity,
                            Preferences.KEY_LATITUDE,
                            location.latitude.toString()
                        )
                        Preferences.save(
                            activity,
                            Preferences.KEY_LONGITUDE,
                            location.longitude.toString()
                        )

                        logger.d("HOME_MAP_AUTORECENTER: home_location_ready - lat=${location.latitude}, lng=${location.longitude}")

                        val currentLocation = LatLng(activity.currentLatitude, activity.currentLongitude)
                        activity.mMap!!.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(
                                currentLocation,
                                16.0f
                            ), 500, null
                        )
                    } else {
                        Toast.makeText(
                            activity.mContext,
                            "Unable to fetch your location",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    activity.locationManager = activity.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                    if (activity.locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        if (ActivityCompat.checkSelfPermission(
                                activity,
                                permission.ACCESS_FINE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                                activity,
                                permission.ACCESS_COARSE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            return@OnSuccessListener
                        }
                        activity.locationManager!!.requestSingleUpdate(criteria, activity, null)
                    } else if (activity.locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                        val criteria = Criteria()
                        criteria.accuracy = Criteria.ACCURACY_COARSE
                        activity.locationManager!!.requestSingleUpdate(criteria, activity, null)
                    } else {
                        Toast.makeText(activity, activity.getString(com.inride.client.R.string.please_enable_gps), Toast.LENGTH_SHORT).show()
                        activity.startActivityForResult(
                            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
                            155
                        )
                    }
                }
            })
    }

    fun callApiOpenStreetPolyline(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        routeKey: String = buildCurrentRouteKey()
    ) {
        if (!MyApplication.getInstance().isOnline()) {
            callPolylineAterFail(linePosition, modify, routeKey)
            return
        }
        try {
            val baseUrl = Constants.ensureTrailingSlash(Constants.OPEN_STREET_POLYLINE_URL)
            val fullUrl = "${baseUrl}routed-car/route/v1/driving/" +
                "${activity.sourceLongitude},${activity.sourceLatitude}" +
                ";${activity.destinationLongitude},${activity.destinationLatitude}" +
                "?overview=false&geometries=polyline&steps=true"
            logger.d("PolylineDebug OSM request routeKey=$routeKey url=$fullUrl")
            val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
            val resultCall = apiInterface.getGoogleDirection(fullUrl)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    logger.d("PolylineDebug OSM onResponse: code=${response.code()}, routeKey=$routeKey")
                    if (!response.isSuccessful || response.body() == null) {
                        callPolylineAterFail(linePosition, modify, routeKey)
                        return
                    }
                    val bodyString = response.body().toString()
                    activity.lifecycleScope.launch {
                        try {
                            android.util.Log.d("ANR_TRACE", "polyline_parse_start")
                            val parseStart = System.currentTimeMillis()
                            val points = withContext(Dispatchers.Default) {
                                val mObj = JSONObject(bodyString)
                                if (mObj.optString("code") == "NoRoute") {
                                    emptyList()
                                } else {
                                    when {
                                        mObj.has("routes") -> Utils.getLatLngListFromOSM(bodyString)
                                        mObj.has("features") -> Utils.extractLatLngFromSelfServer(bodyString)
                                        else -> emptyList()
                                    }
                                }
                            }
                            val parseDuration = System.currentTimeMillis() - parseStart
                            android.util.Log.d("ANR_TRACE", "polyline_parse_done durationMs=$parseDuration")
                            if (points.isNotEmpty()) {
                                handleResolvedPolyline(points, routeKey)
                            } else {
                                callPolylineAterFail(linePosition, modify, routeKey)
                            }
                        } catch (e: Exception) {
                            logger.e("PolylineDebug OSM parse failure", e)
                            callPolylineAterFail(linePosition, modify, routeKey)
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    logger.e("PolylineDebug OSM onFailure: ${t.message}")
                    callPolylineAterFail(linePosition, modify, routeKey)
                }
            })
        } catch (e: Exception) {
            logger.e("PolylineDebug OSM exception", e)
            callPolylineAterFail(linePosition, modify, routeKey)
        }
    }

    fun callGoogleDirection(
        url: String?,
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        routeKey: String = buildCurrentRouteKey()
    ) {
        if (!MyApplication.getInstance().isOnline()) {
            callPolylineAterFail(linePosition, modify, routeKey)
            return
        }
        try {
            val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
            logger.d("PolylineDebug Google request routeKey=$routeKey url=$url")
            val resultCall = apiInterface.getGoogleDirection(url)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    logger.d("PolylineDebug Google onResponse: code=${response.code()}, routeKey=$routeKey")
                    if (!response.isSuccessful || response.body() == null) {
                        callPolylineAterFail(linePosition, modify, routeKey)
                        return
                    }
                    val bodyString = response.body().toString()
                    activity.lifecycleScope.launch {
                        try {
                            android.util.Log.d("ANR_TRACE", "polyline_parse_start")
                            val parseStart = System.currentTimeMillis()
                            val points = withContext(Dispatchers.Default) {
                                val json = JSONObject(bodyString)
                                val routes = json.optJSONArray("routes")
                                if (routes == null || routes.length() == 0) {
                                    emptyList()
                                } else {
                                    val encoded = routes.getJSONObject(0)
                                        .optJSONObject("overview_polyline")
                                        ?.optString("points")
                                        .orEmpty()
                                    if (encoded.isNotEmpty()) Utils.decodePoly(encoded) else emptyList()
                                }
                            }
                            val parseDuration = System.currentTimeMillis() - parseStart
                            android.util.Log.d("ANR_TRACE", "polyline_parse_done durationMs=$parseDuration")
                            if (points.isNotEmpty()) {
                                handleResolvedPolyline(points, routeKey)
                            } else {
                                callPolylineAterFail(linePosition, modify, routeKey)
                            }
                        } catch (e: Exception) {
                            logger.e("PolylineDebug Google parse failure", e)
                            callPolylineAterFail(linePosition, modify, routeKey)
                        }
                    }
                }

                override fun onFailure(_call: Call<JsonObject?>, _t: Throwable) {
                    logger.e("PolylineDebug Google onFailure: ${_t.message}")
                    callPolylineAterFail(linePosition, modify, routeKey)
                }
            })
        } catch (e: Exception) {
            logger.e("PolylineDebug Google exception: ${e.message}")
            callPolylineAterFail(linePosition, modify, routeKey)
        }
    }

    fun callSelfDirection(
        url: String?,
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        routeKey: String = buildCurrentRouteKey()
    ) {
        if (!MyApplication.getInstance().isOnline()) {
            callPolylineAterFail(linePosition, modify, routeKey)
            return
        }
        try {
            val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
            logger.d("PolylineDebug ORS request routeKey=$routeKey url=$url")
            val resultCall = apiInterface.getGoogleDirection(url)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    logger.d("PolylineDebug ORS onResponse: code=${response.code()}, routeKey=$routeKey")
                    if (!response.isSuccessful || response.body() == null) {
                        callPolylineAterFail(linePosition, modify, routeKey)
                        return
                    }
                    val bodyString = response.body().toString()
                    activity.lifecycleScope.launch {
                        try {
                            android.util.Log.d("ANR_TRACE", "polyline_parse_start")
                            val parseStart = System.currentTimeMillis()
                            val points = withContext(Dispatchers.Default) {
                                val jsonObject = JSONObject(bodyString)
                                if (jsonObject.has("features")) {
                                    Utils.extractLatLngFromSelfServer(bodyString)
                                } else {
                                    emptyList()
                                }
                            }
                            val parseDuration = System.currentTimeMillis() - parseStart
                            android.util.Log.d("ANR_TRACE", "polyline_parse_done durationMs=$parseDuration")
                            if (points.isNotEmpty()) {
                                handleResolvedPolyline(points, routeKey)
                            } else {
                                callPolylineAterFail(linePosition, modify, routeKey)
                            }
                        } catch (e: Exception) {
                            logger.e("PolylineDebug ORS parse failure", e)
                            callPolylineAterFail(linePosition, modify, routeKey)
                        }
                    }
                }

                override fun onFailure(_call: Call<JsonObject?>, t: Throwable) {
                    logger.e("PolylineDebug ORS onFailure: ${t.message}")
                    callPolylineAterFail(linePosition, modify, routeKey)
                }
            })
        } catch (e: Exception) {
            logger.e("PolylineDebug ORS exception", e)
            callPolylineAterFail(linePosition, modify, routeKey)
        }
    }

    private fun plotFindDriverMarkersImmediate() {
        val map = activity.mMap ?: return

        // Only plot immediate placeholders if we don't have final regions/ETAs yet
        // (If regions are populated, changeTimeInMarkerRegion will handle the markers)
        if (activity.regions.isNotEmpty()) return

        // Clear previous markers (including placeholders from DriverHelper)
        activity.markersCustomers.forEach { it.remove() }
        activity.markersCustomers.clear()

        if (activity.sourceLatitude != 0.0 && activity.sourceLongitude != 0.0) {
            val markerA = if (activity.isScheduleON) {
                AddCustomerHelper().addCustomerSchedulePointA(map, LatLng(activity.sourceLatitude, activity.sourceLongitude), activity.scheduleDateTime, activity.layoutInflater)
            } else {
                AddCustomerHelper().addCustomerPointA(map, LatLng(activity.sourceLatitude, activity.sourceLongitude), "NA", activity.layoutInflater)
            }
            if (markerA != null) activity.markersCustomers.add(markerA)
        }
        if (activity.destinationLatitude != 0.0 && activity.destinationLongitude != 0.0) {
            val markerB = AddCustomerHelper().addCustomerPointB(activity.mContext, map, LatLng(activity.destinationLatitude, activity.destinationLongitude), "NA", activity.layoutInflater)
            if (markerB != null) activity.markersCustomers.add(markerB)
        }

        // Requirement Step 3: Animate to show initial markers smoothly
        updateFindDriverCameraBoundsDebounced("markers_initial")
    }

    private fun buildCurrentRouteKey(): String {
        return buildRouteKey(
            activity.sourceLatitude,
            activity.sourceLongitude,
            activity.destinationLatitude,
            activity.destinationLongitude
        )
    }

    private fun buildRouteKey(srcLat: Double, srcLng: Double, dstLat: Double, dstLng: Double): String {
        val pickupAddress = AddressUtil.getActualPickupAddress(activity.mContext)
        val dropAddress = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME)
            ?: activity.destinationSearchText
        return FindDriverSessionCache.buildRouteKey(
            sourceLat = srcLat,
            sourceLng = srcLng,
            destinationLat = dstLat,
            destinationLng = dstLng,
            pickupAddress = pickupAddress,
            dropAddress = dropAddress
        )
    }

    private fun shouldSkipDuplicateRoute(routeKey: String): Boolean {
        if (routeKey == inFlightRouteKey) return true
        if (routeKey == lastSuccessfulRouteKey && activity.pathToDropLocationPolyline?.isVisible == true) return true
        return false
    }

    private fun startPolylineRequest(routeKey: String) {
        inFlightRouteKey = routeKey
        pendingFinalRouteKey = null
        pendingFinalRoutePoints = null
    }

    private fun finishPolylineRequest(routeKey: String, success: Boolean) {
        if (inFlightRouteKey == routeKey) inFlightRouteKey = null
        if (success) {
            lastSuccessfulRouteKey = routeKey
        }
    }

    private fun drawOrUpdatePlaceholderPolyline(routeKey: String) {
        if (activity.mMap == null) return
        if (placeholderRouteKey == routeKey && placeholderPolyline != null) return
        if (lastSuccessfulRouteKey != routeKey) {
            activity.pathToDropLocationPolyline?.remove()
            activity.pathToDropLocationPolyline = null
        }
        placeholderPolyline?.remove()
        val src = LatLng(activity.sourceLatitude, activity.sourceLongitude)
        val dst = LatLng(activity.destinationLatitude, activity.destinationLongitude)
        val baseColor = ContextCompat.getColor(activity.mContext, R.color.dark_blue)
        val placeholderColor = Color.argb(
            120,
            Color.red(baseColor),
            Color.green(baseColor),
            Color.blue(baseColor)
        )
        val options = PolylineOptions()
            .add(src)
            .add(dst)
            .width(8f)
            .color(placeholderColor)
            .pattern(listOf(Dash(28f), Gap(18f)))
            .geodesic(true)
            .zIndex(0f)
        placeholderPolyline = activity.mMap!!.addPolyline(options)
        placeholderRouteKey = routeKey
    }

    private fun animateCameraForRoute(routeKey: String) {
        if (activity.mMap == null) return
        try {
            val dp = activity.resources.displayMetrics.density
            val sheetPeek = if (activity.behaviorConfirm != null && activity.behaviorConfirm!!.peekHeight > 0) {
                activity.behaviorConfirm!!.peekHeight
            } else {
                (activity.screenHeight * 0.35f).toInt()
            }
            val bottom = sheetPeek + (8 * dp).toInt()
            val destView = activity.binding?.includeFindDriver?.relativeLayoutConfirmBottom
            val measuredHeight = if (destView != null && destView.visibility == View.VISIBLE && destView.height > 0) {
                destView.height
            } else 0
            val top = maxOf(measuredHeight + (80 * dp).toInt(), (120 * dp).toInt())
            val horizontal = (40 * dp).toInt()

            val builder = LatLngBounds.Builder()
                .include(LatLng(activity.sourceLatitude, activity.sourceLongitude))
                .include(LatLng(activity.destinationLatitude, activity.destinationLongitude))
            val bounds = builder.build()
            
            activity.mMap!!.setPadding(horizontal, top, horizontal, bottom)
            isRouteCameraAnimating = true
            cameraAnimationRouteKey = routeKey
            
            val performCameraMove = {
                try {
                    activity.mMap!!.animateCamera(
                        CameraUpdateFactory.newLatLngBounds(bounds, (24 * dp).toInt()),
                        800,
                        object : GoogleMap.CancelableCallback {
                            override fun onFinish() {
                                onRouteCameraSettled(routeKey)
                            }
                            override fun onCancel() {
                                onRouteCameraSettled(routeKey)
                            }
                        }
                    )
                } catch (e: Exception) {
                    logger.e("animateCameraForRoute bounds failed, falling back to center zoom", e)
                    try {
                        val centerLat = (activity.sourceLatitude + activity.destinationLatitude) / 2.0
                        val centerLng = (activity.sourceLongitude + activity.destinationLongitude) / 2.0
                        val center = LatLng(centerLat, centerLng)
                        activity.mMap!!.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(center, 12f),
                            800,
                            object : GoogleMap.CancelableCallback {
                                override fun onFinish() { onRouteCameraSettled(routeKey) }
                                override fun onCancel() { onRouteCameraSettled(routeKey) }
                            }
                        )
                    } catch (e2: Exception) {
                        logger.e("animateCameraForRoute fallback failed", e2)
                        onRouteCameraSettled(routeKey)
                    }
                }
            }

            val mapFragment = activity.supportFragmentManager.findFragmentById(R.id.googleMap)
            val mapView = mapFragment?.view
            val mapWidth = mapView?.width ?: 0
            val mapHeight = mapView?.height ?: 0

            if (mapWidth > 0 && mapHeight > 0) {
                performCameraMove()
            } else if (mapView != null) {
                // Wait for layout using ViewTreeObserver
                mapView.viewTreeObserver.addOnGlobalLayoutListener(object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        if (mapView.width > 0 && mapView.height > 0) {
                            mapView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                            performCameraMove()
                        }
                    }
                })
            } else {
                // Fallback if view is null
                activity.mMap!!.setOnMapLoadedCallback {
                    performCameraMove()
                }
            }
        } catch (e: Exception) {
            logger.e("animateCameraForRoute failed", e)
            isRouteCameraAnimating = false
            cameraAnimationRouteKey = null
        }
    }

    private fun onRouteCameraSettled(routeKey: String) {
        if (cameraAnimationRouteKey != routeKey) return
        isRouteCameraAnimating = false
        
        // Start post-animation delay (Requirement: "delay to generate the polyline once the animate camera finished")
        isRouteDelayActive = true
        activity.lifecycleScope.launch {
            delay(500)
            isRouteDelayActive = false
            cameraAnimationRouteKey = null // Clear only after delay
            
            if (pendingFinalRouteKey == routeKey && !pendingFinalRoutePoints.isNullOrEmpty()) {
                drawFinalPolylineNow(pendingFinalRoutePoints!!, routeKey)
                pendingFinalRouteKey = null
                pendingFinalRoutePoints = null
            } else if (placeholderRouteKey == null && buildCurrentRouteKey() == routeKey) {
                // If final points haven't arrived yet, draw the placeholder
                drawOrUpdatePlaceholderPolyline(routeKey)
            }
        }
    }

    private fun handleResolvedPolyline(points: List<LatLng>, routeKey: String) {
        android.util.Log.i("BOOK_AGAIN_PERF", "polyline_api_completed: ${System.currentTimeMillis()}")

        if (points.isEmpty()) {
            finishPolylineRequest(routeKey, success = false)
            return
        }
        if (routeKey != buildCurrentRouteKey()) {
            logger.d("PolylineDebug: stale polyline response ignored routeKey=$routeKey")
            finishPolylineRequest(routeKey, success = false)
            return
        }
        if ((isRouteCameraAnimating || isRouteDelayActive) && cameraAnimationRouteKey == routeKey) {
            pendingFinalRouteKey = routeKey
            pendingFinalRoutePoints = points
            return
        }
        drawFinalPolylineNow(points, routeKey)
    }

    private fun drawFinalPolylineNow(points: List<LatLng>, routeKey: String) {
        if (activity.mMap == null) {
            finishPolylineRequest(routeKey, success = false)
            return
        }
        activity.runOnUiThread {
            try {
                android.util.Log.d("ANR_TRACE", "polyline_ui_draw_start")
                val drawStart = System.currentTimeMillis()
                
                placeholderPolyline?.remove()
                placeholderPolyline = null
                placeholderRouteKey = null
                activity.pathToDropLocationPolyline?.remove()
                val options = PolylineOptions()
                    .color(ContextCompat.getColor(activity.mContext, R.color.dark_blue))
                    .geodesic(true)
                    .zIndex(0f)
                    .width(10f)
                points.forEach { options.add(it) }
                activity.pathToDropLocationPolylineOptions = options
                activity.pathToDropLocationPolyline = activity.mMap!!.addPolyline(options)
                
                val drawDuration = System.currentTimeMillis() - drawStart
                android.util.Log.d("ANR_TRACE", "polyline_ui_draw_done durationMs=$drawDuration")
                
                val provider = when {
                    LocationRoutingPolicy.isSaudiArabiaCoordinate(activity.sourceLatitude, activity.sourceLongitude) -> "REMOTE_ORS_OR_FALLBACK"
                    else -> "OSM"
                }
                FindDriverSessionCache.putPolyline(routeKey, points, provider)
                finishPolylineRequest(routeKey, success = true)

                // Requirement Task 3: Automatically recenter/fit camera using the validated logic
                activity.triggerMapRecenter()
            } catch (e: Exception) {
                logger.e("drawFinalPolylineNow failed", e)
                finishPolylineRequest(routeKey, success = false)
            }
        }
    }
}
