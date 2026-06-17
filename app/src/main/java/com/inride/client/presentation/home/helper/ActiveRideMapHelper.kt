package com.inride.client.presentation.home.helper

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.Property
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.gson.JsonObject
import com.inride.client.R
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.LocationRoutingPolicy
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.presentation.home.HomeActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Handles map operations during an active ride (arriving/arrived/started) on the HomeActivity map.
 * Reuses the same routing policy as Find Driver: Saudi -> remote config polyline URL first,
 * Non-Saudi -> OSM routing directly.
 */
class ActiveRideMapHelper(private val activity: HomeActivity) {

    private val logger = AppLogger.create<ActiveRideMapHelper>()

    private var driverMarker: Marker? = null
    private var pickupMarker: Marker? = null
    private var dropMarker: Marker? = null
    private var activeRidePolyline: Polyline? = null
    private var activeRidePolyline2: Polyline? = null
    private var lastPolylineSrc: LatLng? = null
    private var lastPolylineDst: LatLng? = null
    private var inFlightRouteKey: String? = null
    private var lastResolvedRouteKey: String? = null
    private var lastLoadedIconUrl: String? = null
    private var markerAnimator: android.animation.ValueAnimator? = null
    private var rotationAnimator: android.animation.ValueAnimator? = null

    // ROR Polyline caching & state
    private var lastRorParams: String? = null
    private var inFlightRor1RouteKey: String? = null
    private var inFlightRor2RouteKey: String? = null
    private var resolvedRor1RouteKey: String? = null
    private var resolvedRor2RouteKey: String? = null

    // ─── User gesture / recenter cooldown ───────────────────────────────
    private var lastUserGestureTimeMs: Long = 0L

    /** Call this whenever the user manually moves or zooms the map. */
    fun onUserGesture() {
        lastUserGestureTimeMs = System.currentTimeMillis()
    }

    /** Reset the cooldown so the next recenter call goes through immediately.
     *  Use for explicit "my location" button taps. */
    fun resetGestureCooldown() {
        lastUserGestureTimeMs = 0L
    }

    private fun isGestureCooldownActive(): Boolean {
        return System.currentTimeMillis() - lastUserGestureTimeMs < GESTURE_RECENTER_COOLDOWN_MS
    }

    fun updateDriverMarker(lat: Double, lng: Double, rotation: Float = 0f, iconUrl: String? = null, isSocketSource: Boolean = false) {
        if (lat == 0.0 && lng == 0.0) {
            android.util.Log.w("ETA_ANIMATION", "ETA_ANIMATION: skipped due to invalid location lat=$lat lng=$lng")
            return
        }
        val latLng = LatLng(lat, lng)
        val map = activity.mMap ?: return

        if (driverMarker == null) {
            android.util.Log.d("ETA_ANIMATION", "ETA_ANIMATION: marker created (first placement) lat=$lat lng=$lng isSocket=$isSocketSource")
            logger.d("ActiveRide updateDriverMarker: Creating new marker at lat=$lat lng=$lng")
            val markerOptions = MarkerOptions()
                .position(latLng)
                .flat(true)
                .rotation(rotation)
                .anchor(0.5f, 0.5f)
                .zIndex(100f)
                .icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_car_marker))
            driverMarker = map.addMarker(markerOptions)
            android.util.Log.d("DRIVER_MARKER_ANIMATION", "✨ DRIVER_MARKER_ANIMATION: marker_created lat=$lat lng=$lng")
            maybeLoadDriverIcon(iconUrl)
        } else {
            android.util.Log.d("ETA_ANIMATION", "ETA_ANIMATION: marker reused=true (existing marker)")
            val currentPos = driverMarker!!.position

            // Utils.distanceFrom_in_Km uses earthRadius=6371000m so it returns METERS.
            // Do NOT multiply by 1000 — doing so gives millimetres, which means every
            // real movement exceeds the threshold and the marker always snaps instead of animating.
            val distanceMeters = Utils.distanceFrom_in_Km(
                currentPos.latitude, currentPos.longitude,
                lat, lng
            ).toDouble()

            val duration = if (isSocketSource) 2000L else 9000L
            android.util.Log.d("DRIVER_MARKER_ANIMATION",
                "📐 DRIVER_MARKER_ANIMATION: distance=${distanceMeters.toInt()}m threshold=$SNAP_THRESHOLD_METERS isSocket=$isSocketSource"
            )

            if (distanceMeters > SNAP_THRESHOLD_METERS) {
                // Driver jumped far — app was likely backgrounded. Snap immediately.
                android.util.Log.w("DRIVER_MARKER_ANIMATION", "⚡ DRIVER_MARKER_ANIMATION: SNAP_JUMP jump=${distanceMeters.toInt()}m")
                markerAnimator?.cancel()
                rotationAnimator?.cancel()
                driverMarker!!.position = latLng
            } else {
                // Normal update — animate position and rotation together so they stay in sync.
                // Bearing is computed from the marker's current animated position to the new
                // target, so the car faces exactly the direction it is moving on screen.
                val computedBearing = computeBearingBetween(currentPos, latLng)
                android.util.Log.d("DRIVER_MARKER_ANIMATION", "🎞️ DRIVER_MARKER_ANIMATION: animation_started bearing=${computedBearing.toInt()}° duration=${duration}ms")
                animateMarkerSmoothly(
                    marker = driverMarker,
                    targetPosition = latLng,
                    targetBearing = computedBearing,
                    latLngInterpolator = MapInterpolator.LinearFixed(),
                    isSocketSource = isSocketSource
                )
            }

            // Periodically refresh icon if URL changed
            maybeLoadDriverIcon(iconUrl)
        }
    }

    /** Returns the driver marker's current position (mid-animation), or null if not yet placed. */
    fun getDriverMarkerPosition(): LatLng? = driverMarker?.position

    companion object {
        /**
         * If the new position is further than this from the current marker position, snap
         * immediately instead of animating. 500m covers highway speeds (120 km/h = 333m in 10s)
         * without triggering false snaps on every API poll update. The old 150m threshold caused
         * jumps at normal driving speeds because 60 km/h = 167m per 10s REST poll interval.
         */
        private const val SNAP_THRESHOLD_METERS = 500.0

        /** After a manual map gesture, suppress automatic recentering for this long. */
        private const val GESTURE_RECENTER_COOLDOWN_MS = 30_000L
    }

    /**
     * Compute the forward bearing (0–360°) from [from] to [to].
     * Used to orient the car marker toward its next target position.
     */
    private fun computeBearingBetween(from: LatLng, to: LatLng): Float {
        val phi1 = Math.toRadians(from.latitude)
        val phi2 = Math.toRadians(to.latitude)
        val deltaLambda = Math.toRadians(to.longitude - from.longitude)
        val y = Math.sin(deltaLambda) * Math.cos(phi2)
        val x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(deltaLambda)
        return ((Math.toDegrees(Math.atan2(y, x)) + 360) % 360).toFloat()
    }


    fun fitBoundsForActiveRide(
        driverLocation: LatLng?,
        pickupLocation: LatLng?,
        dropLocation: LatLng?,
        status: Int
    ) {
        fitBoundsForActiveRideWithRor(
            driverLocation = driverLocation,
            pickupLocation = pickupLocation,
            dropLocation = dropLocation,
            status = status,
            isRor = 0,
            activeTargetLocation = null
        )
    }

    fun fitBoundsForActiveRideWithRor(
        driverLocation: LatLng?,
        pickupLocation: LatLng?,
        dropLocation: LatLng?,
        status: Int,
        isRor: Int,
        activeTargetLocation: LatLng?
    ) {
        if (isGestureCooldownActive()) {
            logger.d("ActiveRide fitBounds skipped: user gestured ${System.currentTimeMillis() - lastUserGestureTimeMs}ms ago (cooldown=${GESTURE_RECENTER_COOLDOWN_MS}ms)")
            return
        }
        val map = activity.mMap ?: return
        val builder = LatLngBounds.Builder()
        var hasPoints = false

        if (isRor == 1) {
            if (driverLocation != null) {
                builder.include(driverLocation)
                hasPoints = true
            }
            if (activeTargetLocation != null) {
                builder.include(activeTargetLocation)
                hasPoints = true
            }
            if (dropLocation != null) {
                builder.include(dropLocation)
                hasPoints = true
            }
        } else {
            if (status == 1 || status == 20 || status == 14) {
                if (driverLocation != null) {
                    builder.include(driverLocation)
                    hasPoints = true
                }
                if (pickupLocation != null) {
                    builder.include(pickupLocation)
                    hasPoints = true
                }
            } else if (status == 2) {
                if (driverLocation != null) {
                    builder.include(driverLocation)
                    hasPoints = true
                }
                if (dropLocation != null) {
                    builder.include(dropLocation)
                    hasPoints = true
                }
            }
        }

        activeRidePolyline?.points?.forEach { point ->
            builder.include(point)
            hasPoints = true
        }
        activeRidePolyline2?.points?.forEach { point ->
            builder.include(point)
            hasPoints = true
        }

        if (!hasPoints) return

        try {
            val topPadding = (activity.screenHeight * 0.10f).toInt()
            val bottomPadding = (activity.screenHeight * 0.38f).toInt()
            val horizontalPadding = (activity.screenHeight * 0.05f).toInt()
            map.setPadding(horizontalPadding, topPadding, horizontalPadding, bottomPadding)
            val bounds = builder.build()
            map.animateCamera(
                CameraUpdateFactory.newLatLngBounds(bounds, (activity.screenHeight * 0.08f).toInt())
            )
        } catch (e: Exception) {
            logger.e("Error adjusting active ride bounds", e)
        }
    }

    fun clearActiveRideMapData() {
        logger.d("ActiveRide clearActiveRideMapData called by ${Thread.currentThread().stackTrace[3].methodName}")
        logger.d("ROR_POLYLINE: clearActiveRideMapData is REMOVING polylines!")
        driverMarker?.remove()
        driverMarker = null
        pickupMarker?.remove()
        pickupMarker = null
        dropMarker?.remove()
        dropMarker = null
        activeRidePolyline?.remove()
        activeRidePolyline = null
        activeRidePolyline2?.remove()
        activeRidePolyline2 = null
        lastPolylineSrc = null
        lastPolylineDst = null
        inFlightRouteKey = null
        lastResolvedRouteKey = null
        lastLoadedIconUrl = null
        lastRorParams = null
        lastRorDriverLoc = null
        inFlightRor1RouteKey = null
        inFlightRor2RouteKey = null
        resolvedRor1RouteKey = null
        resolvedRor2RouteKey = null
    }

    fun resetMarkerReferences() {
        logger.d("ActiveRide resetMarkerReferences: nulling out zombie markers")
        driverMarker = null
        pickupMarker = null
        dropMarker = null
        activeRidePolyline = null
        activeRidePolyline2 = null
        lastResolvedRouteKey = null
        inFlightRouteKey = null
        lastRorParams = null
        lastRorDriverLoc = null
        inFlightRor1RouteKey = null
        inFlightRor2RouteKey = null
        resolvedRor1RouteKey = null
        resolvedRor2RouteKey = null
    }

    private var lastRorDriverLoc: LatLng? = null

    fun updateRorPolylines(src1: LatLng, dst1: LatLng, src2: LatLng, dst2: LatLng) {
        logger.d("ROR_POLYLINE: Requesting ROR Polylines. Leg1(Driver->FirstDrop): $src1 -> $dst1, Leg2(Pickup->Drop): $src2 -> $dst2")
        if (lastRorDriverLoc != null) {
            val distKm = Utils.distanceFrom_in_Km(
                src1.latitude, src1.longitude,
                lastRorDriverLoc!!.latitude, lastRorDriverLoc!!.longitude
            )
            // If the marker moved very little and polylines already exist, skip redrawing
            if (distKm < 0.01 && activeRidePolyline != null && activeRidePolyline2 != null) {
                return
            }
        }
        lastRorDriverLoc = src1

        val rorKey = "${src1.latitude},${src1.longitude}_${dst1.latitude},${dst1.longitude}_${src2.latitude},${src2.longitude}_${dst2.latitude},${dst2.longitude}"
        logger.d("ROR_POLYLINE: Generated rorKey=$rorKey, lastRorParams=$lastRorParams")
        if (rorKey == lastRorParams) {
            if (activeRidePolyline != null && activeRidePolyline2 != null) {
                logger.d("ROR_POLYLINE: Both polylines already exist for rorKey, skipping.")
                return
            }
        }
        lastRorParams = rorKey

        // Fetch first leg: src1 -> dst1
        val ror1Key = "ror1_${buildRouteKey(src1, dst1)}"
        logger.d("ROR_POLYLINE: Checking Leg 1 (ror1Key=$ror1Key). inFlightRor1RouteKey=$inFlightRor1RouteKey, resolvedRor1RouteKey=$resolvedRor1RouteKey")
        if (ror1Key != inFlightRor1RouteKey && ror1Key != resolvedRor1RouteKey) {
            inFlightRor1RouteKey = ror1Key
            logger.d("ROR_POLYLINE: Fetching Leg 1")
            fetchLegPolyline(src1, dst1, isLeg1 = true, ror1Key)
        } else {
            logger.d("ROR_POLYLINE: Skipping fetch for Leg 1 (already in flight or resolved)")
        }

        // Fetch second leg: src2 -> dst2
        val ror2Key = "ror2_${buildRouteKey(src2, dst2)}"
        logger.d("ROR_POLYLINE: Checking Leg 2 (ror2Key=$ror2Key). inFlightRor2RouteKey=$inFlightRor2RouteKey, resolvedRor2RouteKey=$resolvedRor2RouteKey")
        if (ror2Key != inFlightRor2RouteKey && ror2Key != resolvedRor2RouteKey) {
            inFlightRor2RouteKey = ror2Key
            logger.d("ROR_POLYLINE: Fetching Leg 2")
            fetchLegPolyline(src2, dst2, isLeg1 = false, ror2Key)
        } else {
            logger.d("ROR_POLYLINE: Skipping fetch for Leg 2 (already in flight or resolved)")
        }
    }

    private fun fetchLegPolyline(src: LatLng, dst: LatLng, isLeg1: Boolean, rorKey: String) {
        val providerSelection = LocationRoutingPolicy.selectPolylineProvider(
            sourceLat = src.latitude,
            sourceLng = src.longitude,
            remotePolylineUrl = Constants.POLYLINE_URL,
            openStreetPolylineUrl = Constants.OPEN_STREET_POLYLINE_URL
        )
        val fallbackProviders = buildPolylineFallback(providerSelection)

        if (providerSelection.isSaudiPickup && providerSelection.hasRemotePolylineUrl) {
            val url = Utils.makeURLForSelf(
                providerSelection.remoteBaseUrl,
                src.latitude,
                src.longitude,
                dst.latitude,
                dst.longitude
            )
            callRorSelfDirection(url, -1, fallbackProviders, rorKey, isLeg1)
        } else {
            callRorApiOpenStreetPolyline(src, dst, -1, fallbackProviders, rorKey, isLeg1)
        }
    }

    private fun callRorApiOpenStreetPolyline(
        src: LatLng,
        dst: LatLng,
        linePosition: Int,
        providers: ArrayList<MapPriority?>,
        rorKey: String,
        isLeg1: Boolean
    ) {
        if (!MyApplication.getInstance().isOnline()) {
            callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
            return
        }

        val baseUrl = Constants.ensureTrailingSlash(Constants.OPEN_STREET_POLYLINE_URL)
        val fullUrl = "${baseUrl}routed-car/route/v1/driving/" +
            "${src.longitude},${src.latitude};${dst.longitude},${dst.latitude}" +
            "?overview=full&geometries=polyline&steps=true"

        ApiClient.client.create(ApiInterface::class.java)
            .getGoogleDirection(fullUrl)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    if (!response.isSuccessful || response.body() == null) {
                        callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
                        return
                    }

                    val bodyString = response.body().toString()
                    activity.lifecycleScope.launch {
                        try {
                            val points = withContext(Dispatchers.Default) {
                                val jsonObject = JSONObject(bodyString)
                                when {
                                    jsonObject.optString("code") == "NoRoute" -> emptyList()
                                    jsonObject.has("routes") -> {
                                        val routes = jsonObject.getJSONArray("routes")
                                        if (routes.length() > 0 && routes.getJSONObject(0).has("geometry")) {
                                            val geometry = routes.getJSONObject(0).getString("geometry")
                                            Utils.decodePoly(geometry)
                                        } else {
                                            Utils.getLatLngListFromOSM(bodyString)
                                        }
                                    }
                                    jsonObject.has("features") -> Utils.extractLatLngFromSelfServer(bodyString)
                                    else -> emptyList()
                                }
                            }
                            handleRorResolvedPolyline(rorKey, points, isLeg1)
                        } catch (e: Exception) {
                            logger.e("ActiveRide ROR OSM polyline parse failure", e)
                            callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    logger.e("ActiveRide ROR OSM polyline failure", t)
                    callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
                }
            })
    }

    private fun callRorSelfDirection(
        url: String,
        linePosition: Int,
        providers: ArrayList<MapPriority?>,
        rorKey: String,
        isLeg1: Boolean
    ) {
        if (!MyApplication.getInstance().isOnline()) {
            val src = if (isLeg1) lastPolylineSrc else lastPolylineDst
            val dst = lastPolylineDst
            if (src != null && dst != null) {
                callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
            }
            return
        }

        ApiClient.client.create(ApiInterface::class.java)
            .getGoogleDirection(url)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    if (!response.isSuccessful || response.body() == null) {
                        val src = if (isLeg1) lastPolylineSrc else lastPolylineDst
                        val dst = lastPolylineDst
                        if (src != null && dst != null) {
                            callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
                        }
                        return
                    }

                    val bodyString = response.body().toString()
                    activity.lifecycleScope.launch {
                        try {
                            val points = withContext(Dispatchers.Default) {
                                val jsonObject = JSONObject(bodyString)
                                if (jsonObject.has("features")) {
                                    Utils.extractLatLngFromSelfServer(bodyString)
                                } else {
                                    emptyList()
                                }
                            }
                            if (points.isNotEmpty()) {
                                handleRorResolvedPolyline(rorKey, points, isLeg1)
                            } else {
                                val src = if (isLeg1) lastPolylineSrc else lastPolylineDst
                                val dst = lastPolylineDst
                                if (src != null && dst != null) {
                                    callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("ActiveRide ROR Saudi polyline parse failure", e)
                            val src = if (isLeg1) lastPolylineSrc else lastPolylineDst
                            val dst = lastPolylineDst
                            if (src != null && dst != null) {
                                callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    logger.e("ActiveRide ROR Saudi polyline failure", t)
                    val src = if (isLeg1) lastPolylineSrc else lastPolylineDst
                    val dst = lastPolylineDst
                    if (src != null && dst != null) {
                        callRorPolylineAfterFail(src, dst, linePosition, providers, rorKey, isLeg1)
                    }
                }
            })
    }

    private fun callRorPolylineAfterFail(
        src: LatLng,
        dst: LatLng,
        linePosition: Int,
        providers: ArrayList<MapPriority?>,
        rorKey: String,
        isLeg1: Boolean
    ) {
        val nextPosition = linePosition + 1
        if (nextPosition >= providers.size) {
            logger.w("ActiveRide ROR polyline providers exhausted for rorKey=$rorKey")
            if (isLeg1) inFlightRor1RouteKey = null else inFlightRor2RouteKey = null
            return
        }

        when (providers[nextPosition]?.mapName?.uppercase()) {
            "SELFSERVER" -> {
                val remoteBaseUrl = providers[nextPosition]?.info?.url.orEmpty()
                val url = Utils.makeURLForSelf(
                    remoteBaseUrl,
                    src.latitude,
                    src.longitude,
                    dst.latitude,
                    dst.longitude
                )
                callRorSelfDirection(url, nextPosition, providers, rorKey, isLeg1)
            }
            else -> callRorApiOpenStreetPolyline(src, dst, nextPosition, providers, rorKey, isLeg1)
        }
    }

    private fun handleRorResolvedPolyline(rorKey: String, points: List<LatLng>, isLeg1: Boolean) {
        logger.d("ROR_POLYLINE: handleRorResolvedPolyline for isLeg1=$isLeg1 with ${points.size} points. rorKey=$rorKey")
        if (points.isEmpty()) {
            logger.w("ActiveRide ROR polyline resolved empty rorKey=$rorKey")
            if (isLeg1) inFlightRor1RouteKey = null else inFlightRor2RouteKey = null
            return
        }

        logger.d("ActiveRide ROR polyline resolved rorKey=$rorKey points=${points.size}")
        drawRorPolyline(points, isLeg1)
        if (isLeg1) {
            resolvedRor1RouteKey = rorKey
            inFlightRor1RouteKey = null
        } else {
            resolvedRor2RouteKey = rorKey
            inFlightRor2RouteKey = null
        }
    }

    private fun drawRorPolyline(points: List<LatLng>, isLeg1: Boolean) {
        logger.d("ROR_POLYLINE: Drawing polyline. isLeg1=$isLeg1, totalPoints=${points.size}")
        activity.runOnUiThread {
            val map = activity.mMap ?: return@runOnUiThread
            if (isLeg1) {
                activeRidePolyline?.remove()
                val options = PolylineOptions()
                    .color(ContextCompat.getColor(activity, R.color.dark_blue))
                    .width(10f)
                    .geodesic(true)
                    .zIndex(1f)
                points.forEach { options.add(it) }
                activeRidePolyline = map.addPolyline(options)
            } else {
                activeRidePolyline2?.remove()
                val options = PolylineOptions()
                    .color(ContextCompat.getColor(activity, R.color.metro_green))
                    .width(10f)
                    .geodesic(true)
                    .zIndex(1f)
                points.forEach { options.add(it) }
                activeRidePolyline2 = map.addPolyline(options)
            }

            if (!isGestureCooldownActive()) {
                activity.recenterActiveRideMap()
            }
        }
    }

    fun updateRidePolyline(src: LatLng?, dst: LatLng?) {
        if (src == null || dst == null) {
            logger.w("ActiveRide polyline skipped: src/dst null src=$src dst=$dst")
            return
        }
        if (src.latitude == 0.0 || src.longitude == 0.0) {
            logger.w("ActiveRide polyline skipped: invalid src=${src.latitude},${src.longitude}")
            return
        }
        if (dst.latitude == 0.0 || dst.longitude == 0.0) {
            logger.w("ActiveRide polyline skipped: invalid dst=${dst.latitude},${dst.longitude}")
            return
        }

        // ROR cleanup: If we transition back to a normal single polyline, remove polyline2
        logger.d("ROR_POLYLINE: updateRidePolyline called. Removing activeRidePolyline2 (Leg 2)!")
        activeRidePolyline2?.remove()
        activeRidePolyline2 = null
        lastRorParams = null

        val routeKey = buildRouteKey(src, dst)
        if (routeKey == inFlightRouteKey) {
            logger.d("ActiveRide polyline skipped: already in flight routeKey=$routeKey")
            return
        }
        if (routeKey == lastResolvedRouteKey && activeRidePolyline != null) {
            logger.d("ActiveRide polyline skipped: already rendered routeKey=$routeKey")
            return
        }

        if (lastPolylineSrc != null && lastPolylineDst != null) {
            val srcDistKm = Utils.distanceFrom_in_Km(
                src.latitude,
                src.longitude,
                lastPolylineSrc!!.latitude,
                lastPolylineSrc!!.longitude
            )
            val dstDistKm = Utils.distanceFrom_in_Km(
                dst.latitude,
                dst.longitude,
                lastPolylineDst!!.latitude,
                lastPolylineDst!!.longitude
            )
            if (srcDistKm < 0.01 && dstDistKm < 0.01 && activeRidePolyline != null) {
                logger.d("ActiveRide polyline skipped: movement below threshold srcDistKm=$srcDistKm dstDistKm=$dstDistKm")
                return
            }
        }

        lastPolylineSrc = src
        lastPolylineDst = dst
        inFlightRouteKey = routeKey

        val providerSelection = LocationRoutingPolicy.selectPolylineProvider(
            sourceLat = src.latitude,
            sourceLng = src.longitude,
            remotePolylineUrl = Constants.POLYLINE_URL,
            openStreetPolylineUrl = Constants.OPEN_STREET_POLYLINE_URL
        )
        val fallbackProviders = buildPolylineFallback(providerSelection)

        logger.d("ROUTE_POLYLINE_REQUEST: caller='updateRidePolyline', provider='${providerSelection.selectedProvider}', " +
                "pickup='${src.latitude},${src.longitude}', destination='${dst.latitude},${dst.longitude}'")

        if (providerSelection.isSaudiPickup && providerSelection.hasRemotePolylineUrl) {
            val url = Utils.makeURLForSelf(
                providerSelection.remoteBaseUrl,
                src.latitude,
                src.longitude,
                dst.latitude,
                dst.longitude
            )
            callSelfDirection(url, -1, fallbackProviders, routeKey)
        } else {
            callApiOpenStreetPolyline(src, dst, -1, fallbackProviders, routeKey)
        }
    }

    fun updatePickupMarker(location: LatLng?, etaText: String?) {
        val map = activity.mMap ?: return
        if (location == null || (location.latitude == 0.0 && location.longitude == 0.0)) {
            logger.w("ActiveRide pickupMarker skipped: invalid location=$location eta=$etaText")
            return
        }
        logger.d("ActiveRide updatePickupMarker location=${location.latitude},${location.longitude} eta=$etaText")

        pickupMarker?.remove()
        
        val markerOptions = MarkerOptions()
            .position(location)
            .zIndex(99f)
            
        if (etaText.isNullOrEmpty()) {
            val icon = com.inride.client.presentation.home.helper.ArriveHelper().bitmapDescriptorFromVector(activity, R.drawable.ic_source_no_driver)
            markerOptions.icon(icon)
            markerOptions.anchor(0.5f, 0.5f)
        } else {
            val markerBitmap = MarkerHelper().createStoreMarker(etaText, activity.layoutInflater)
            markerOptions.icon(BitmapDescriptorFactory.fromBitmap(markerBitmap))
            markerOptions.anchor(0.5f, 1f)
        }
        
        pickupMarker = map.addMarker(markerOptions)
        android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=active_pickup method=updatePickupMarker lat=${location.latitude} lng=${location.longitude} marker=${pickupMarker?.hashCode()} eta=$etaText")
        logger.d("ActiveRide pickupMarker recreated=${pickupMarker != null}")
    }

    fun updateReallocationMarkers(pickup: com.google.android.gms.maps.model.LatLng?, drop: com.google.android.gms.maps.model.LatLng?) {
        val map = activity.mMap ?: return

        // 1. Pickup Marker (drop_marker_round.png)
        if (pickup != null && (pickup.latitude != 0.0 || pickup.longitude != 0.0)) {
            pickupMarker?.remove()
            
            // Get base dimensions from the vector to scale the PNG
            val baseDrawable = androidx.core.content.ContextCompat.getDrawable(activity, com.inride.client.R.drawable.ic_bid_marker)
            val baseWidth = ((baseDrawable?.intrinsicWidth ?: 100) * com.inride.client.presentation.home.helper.MarkerHelper.PICKUP_DROP_MARKER_SCALE).toInt()
            val baseHeight = ((baseDrawable?.intrinsicHeight ?: 100) * com.inride.client.presentation.home.helper.MarkerHelper.PICKUP_DROP_MARKER_SCALE).toInt()

            // --- MANUAL ADJUSTMENT ---
            // Adjust this multiplier if the round marker is too big or too small.
            val markerScaleMultiplier = 0.65f 
            
            val pngWidth = (baseWidth * markerScaleMultiplier).toInt()
            val pngHeight = pngWidth // Force perfect square/circle so it doesn't stretch

            val pngBitmap = android.graphics.BitmapFactory.decodeResource(activity.resources, com.inride.client.R.drawable.drop_marker_round)
            val scaledPngBitmap = android.graphics.Bitmap.createScaledBitmap(pngBitmap, pngWidth, pngHeight, true)
            val pickupIcon = com.google.android.gms.maps.model.BitmapDescriptorFactory.fromBitmap(scaledPngBitmap)
            
            pickupMarker = map.addMarker(
                com.google.android.gms.maps.model.MarkerOptions()
                    .position(pickup)
                    .zIndex(99f)
                    .icon(pickupIcon)
                    .anchor(0.5f, 0.5f)
            )
        }

        // 2. Drop Marker (ic_destination_no_driver.xml)
        if (drop != null && (drop.latitude != 0.0 || drop.longitude != 0.0)) {
            dropMarker?.remove()
            val dropIcon = com.inride.client.presentation.home.helper.ArriveHelper().bitmapDescriptorFromVector(activity, com.inride.client.R.drawable.ic_destination_no_driver)
            dropMarker = map.addMarker(
                com.google.android.gms.maps.model.MarkerOptions()
                    .position(drop)
                    .zIndex(99f)
                    .icon(dropIcon)
                    .anchor(0.5f, 1.0f)
            )
        }
    }

    fun removePickupMarker() {
        android.util.Log.d("MAP_MARKER_TRACE", "REMOVE markerType=active_pickup method=removePickupMarker marker=${pickupMarker?.hashCode()}")
        pickupMarker?.remove()
        pickupMarker = null
    }

    fun updateDropMarker(location: LatLng?) {
        if (location == null) return
        val map = activity.mMap ?: return

        if (dropMarker == null) {
            val dropIcon = com.inride.client.presentation.home.helper.ArriveHelper().bitmapDescriptorFromVector(activity, R.drawable.ic_destination_no_driver)
            dropMarker = map.addMarker(
                MarkerOptions()
                    .position(location)
                    .icon(dropIcon)
                    .anchor(0.5f, 1.0f)
            )
            android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=active_drop method=updateDropMarker lat=${location.latitude} lng=${location.longitude} marker=${dropMarker?.hashCode()}")
        } else {
            dropMarker?.position = location
        }
    }

    fun removeDropMarker() {
        android.util.Log.d("MAP_MARKER_TRACE", "REMOVE markerType=active_drop method=removeDropMarker marker=${dropMarker?.hashCode()}")
        dropMarker?.remove()
        dropMarker = null
    }

    fun removeDriverMarker() {
        android.util.Log.d("MAP_MARKER_TRACE", "REMOVE markerType=active_driver method=removeDriverMarker marker=${driverMarker?.hashCode()}")
        driverMarker?.remove()
        driverMarker = null
    }

    fun removeActiveRidePolyline() {
        logger.d("ROR_POLYLINE: removeActiveRidePolyline is REMOVING activeRidePolyline!")
        activeRidePolyline?.remove()
        activeRidePolyline = null
        inFlightRouteKey = null
        lastResolvedRouteKey = null
    }

    private fun buildPolylineFallback(
        providerSelection: LocationRoutingPolicy.PolylineProviderSelection
    ): ArrayList<MapPriority?> {
        val providers = arrayListOf<MapPriority?>()
        if (providerSelection.isSaudiPickup) {
            if (providerSelection.hasRemotePolylineUrl) {
                providers.add(
                    MapPriority(
                        priorityOrder = 1,
                        mapName = "SELFSERVER",
                        info = com.inride.client.domain.models.verifyOTP.Info(
                            url = providerSelection.remoteBaseUrl
                        )
                    )
                )
            }
            providers.add(MapPriority(priorityOrder = providers.size + 1, mapName = "OPENSTREET"))
        } else {
            providers.add(MapPriority(priorityOrder = 1, mapName = "OPENSTREET"))
        }
        return providers
    }

    private fun callPolylineAfterFail(
        src: LatLng,
        dst: LatLng,
        linePosition: Int,
        providers: ArrayList<MapPriority?>,
        routeKey: String
    ) {
        val nextPosition = linePosition + 1
        if (nextPosition >= providers.size) {
            logger.w("ActiveRide polyline providers exhausted for routeKey=$routeKey")
            if (inFlightRouteKey == routeKey) {
                inFlightRouteKey = null
            }
            return
        }

        when (providers[nextPosition]?.mapName?.uppercase()) {
            "SELFSERVER" -> {
                val remoteBaseUrl = providers[nextPosition]?.info?.url.orEmpty()
                val url = Utils.makeURLForSelf(
                    remoteBaseUrl,
                    src.latitude,
                    src.longitude,
                    dst.latitude,
                    dst.longitude
                )
                callSelfDirection(url, nextPosition, providers, routeKey)
            }
            else -> callApiOpenStreetPolyline(src, dst, nextPosition, providers, routeKey)
        }
    }

    private fun callApiOpenStreetPolyline(
        src: LatLng,
        dst: LatLng,
        linePosition: Int,
        providers: ArrayList<MapPriority?>,
        routeKey: String
    ) {
        if (!MyApplication.getInstance().isOnline()) {
            callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
            return
        }

        val baseUrl = Constants.ensureTrailingSlash(Constants.OPEN_STREET_POLYLINE_URL)
        val fullUrl = "${baseUrl}routed-car/route/v1/driving/" +
            "${src.longitude},${src.latitude};${dst.longitude},${dst.latitude}" +
            "?overview=full&geometries=polyline&steps=true"

        ApiClient.client.create(ApiInterface::class.java)
            .getGoogleDirection(fullUrl)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    if (!response.isSuccessful || response.body() == null) {
                        callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
                        return
                    }

                    val bodyString = response.body().toString()
                    activity.lifecycleScope.launch {
                        try {
                            val points = withContext(Dispatchers.Default) {
                                val jsonObject = JSONObject(bodyString)
                                when {
                                    jsonObject.optString("code") == "NoRoute" -> emptyList()
                                    jsonObject.has("routes") -> {
                                        val routes = jsonObject.getJSONArray("routes")
                                        if (routes.length() > 0 && routes.getJSONObject(0).has("geometry")) {
                                            val geometry = routes.getJSONObject(0).getString("geometry")
                                            Utils.decodePoly(geometry)
                                        } else {
                                            Utils.getLatLngListFromOSM(bodyString)
                                        }
                                    }
                                    jsonObject.has("features") -> Utils.extractLatLngFromSelfServer(bodyString)
                                    else -> emptyList()
                                }
                            }
                            handleResolvedPolyline(routeKey, points)
                        } catch (e: Exception) {
                            logger.e("ActiveRide OSM polyline parse failure", e)
                            callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    logger.e("ActiveRide OSM polyline failure", t)
                    callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
                }
            })
    }

    private fun callSelfDirection(
        url: String,
        linePosition: Int,
        providers: ArrayList<MapPriority?>,
        routeKey: String
    ) {
        if (!MyApplication.getInstance().isOnline()) {
            val src = lastPolylineSrc ?: return
            val dst = lastPolylineDst ?: return
            callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
            return
        }

        ApiClient.client.create(ApiInterface::class.java)
            .getGoogleDirection(url)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    if (!response.isSuccessful || response.body() == null) {
                        val src = lastPolylineSrc ?: return
                        val dst = lastPolylineDst ?: return
                        callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
                        return
                    }

                    val bodyString = response.body().toString()
                    activity.lifecycleScope.launch {
                        try {
                            val points = withContext(Dispatchers.Default) {
                                val jsonObject = JSONObject(bodyString)
                                if (jsonObject.has("features")) {
                                    Utils.extractLatLngFromSelfServer(bodyString)
                                } else {
                                    emptyList()
                                }
                            }
                            if (points.isNotEmpty()) {
                                handleResolvedPolyline(routeKey, points)
                            } else {
                                val src = lastPolylineSrc ?: return@launch
                                val dst = lastPolylineDst ?: return@launch
                                callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
                            }
                        } catch (e: Exception) {
                            logger.e("ActiveRide Saudi polyline parse failure", e)
                            val src = lastPolylineSrc ?: return@launch
                            val dst = lastPolylineDst ?: return@launch
                            callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    logger.e("ActiveRide Saudi polyline failure", t)
                    val src = lastPolylineSrc ?: return
                    val dst = lastPolylineDst ?: return
                    callPolylineAfterFail(src, dst, linePosition, providers, routeKey)
                }
            })
    }

    private fun handleResolvedPolyline(routeKey: String, points: List<LatLng>) {
        if (routeKey != buildRouteKey(lastPolylineSrc, lastPolylineDst)) {
            logger.d("Ignoring stale active ride polyline for routeKey=$routeKey")
            if (inFlightRouteKey == routeKey) {
                inFlightRouteKey = null
            }
            return
        }
        if (points.isEmpty()) {
            logger.w("ActiveRide polyline resolved empty routeKey=$routeKey")
            if (inFlightRouteKey == routeKey) {
                inFlightRouteKey = null
            }
            return
        }

        logger.d("ActiveRide polyline resolved routeKey=$routeKey points=${points.size}")
        drawPolyline(points)
        lastResolvedRouteKey = routeKey
        if (inFlightRouteKey == routeKey) {
            inFlightRouteKey = null
        }
    }

    private fun drawPolyline(points: List<LatLng>) {
        activity.runOnUiThread {
            activeRidePolyline?.remove()
            val options = PolylineOptions()
                .color(ContextCompat.getColor(activity, R.color.dark_blue))
                .width(10f)
                .geodesic(true)
                .zIndex(1f)

            points.forEach { options.add(it) }
            activeRidePolyline = activity.mMap?.addPolyline(options)
            logger.d("ActiveRide polyline drawn points=${points.size} created=${activeRidePolyline != null}")
            if (!isGestureCooldownActive()) {
                activity.recenterActiveRideMap()
            } else {
                logger.d("ActiveRide polyline drawn — recenter suppressed (user gesture cooldown active)")
            }
        }
    }

    private fun maybeLoadDriverIcon(iconUrl: String?) {
        val normalizedUrl = iconUrl?.trim().orEmpty()
        if (normalizedUrl.isBlank()) {
            logger.d("ActiveRide driver icon: keeping default drawable because url is blank")
            return
        }
        if (normalizedUrl.contains("user.png", ignoreCase = true)) {
            logger.d("ActiveRide driver icon: keeping default drawable because url looks like placeholder image")
            return
        }
        if (normalizedUrl == lastLoadedIconUrl) return

        lastLoadedIconUrl = normalizedUrl
        Glide.with(activity)
            .asBitmap()
            .load(normalizedUrl)
            .into(object : CustomTarget<Bitmap>(60, 114) {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    logger.d("ActiveRide driver icon loaded from url")
                    driverMarker?.setIcon(BitmapDescriptorFactory.fromBitmap(resource))
                }

                override fun onLoadCleared(placeholder: Drawable?) = Unit
            })
    }

    private fun buildRouteKey(src: LatLng?, dst: LatLng?): String {
        if (src == null || dst == null) return ""
        return "${src.latitude},${src.longitude}->${dst.latitude},${dst.longitude}"
    }

    /**
     * Animate the marker position AND rotation together in a single ValueAnimator so they
     * are always in sync. Keeping them in separate animators (old approach) caused the car
     * to face one direction while visually moving in another because the two animations ran
     * at different speeds (9s position vs 2s rotation).
     *
     * Duration matches the expected update interval:
     *   Socket ~2-5s   → 3s animation (quick enough to track real-time position)
     *   REST API 10s   → 9s animation (fills the gap between slow polls)
     */
    private fun animateMarkerSmoothly(
        marker: Marker?,
        targetPosition: LatLng,
        targetBearing: Float,
        latLngInterpolator: MapInterpolator,
        isSocketSource: Boolean = false
    ) {
        if (marker == null) return
        val startPosition = marker.position
        val startBearing = marker.rotation

        // Shortest-path rotation delta so the car doesn't spin the long way round
        var bearingDelta = targetBearing - startBearing
        if (bearingDelta > 180f) bearingDelta -= 360f
        if (bearingDelta < -180f) bearingDelta += 360f

        // Duration: socket updates come every ~2-5s, so 2s animation keeps the car
        // tracking the driver tightly. API polling is every 10s, so 9s fills the gap.
        val animDuration = if (isSocketSource) 2000L else 9000L

        markerAnimator?.cancel()
        rotationAnimator?.cancel()
        markerAnimator = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            duration = animDuration
            addUpdateListener { animation ->
                val fraction = animation.animatedFraction
                marker.position = latLngInterpolator.interpolate(fraction, startPosition, targetPosition)
                marker.rotation = startBearing + bearingDelta * fraction
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    android.util.Log.d("DRIVER_MARKER_ANIMATION", "🏁 DRIVER_MARKER_ANIMATION: animation_completed")
                }
                override fun onAnimationCancel(animation: android.animation.Animator) {
                    android.util.Log.d("DRIVER_MARKER_ANIMATION", "🛑 DRIVER_MARKER_ANIMATION: animation_interrupted")
                }
            })
            start()
        }
    }


    interface MapInterpolator {
        fun interpolate(fraction: Float, a: LatLng, b: LatLng): LatLng

        class LinearFixed : MapInterpolator {
            override fun interpolate(fraction: Float, a: LatLng, b: LatLng): LatLng {
                val lat = (b.latitude - a.latitude) * fraction + a.latitude
                var lngDelta = b.longitude - a.longitude
                if (kotlin.math.abs(lngDelta) > 180) {
                    lngDelta -= kotlin.math.sign(lngDelta) * 360
                }
                val lng = lngDelta * fraction + a.longitude
                return LatLng(lat, lng)
            }
        }
    }
}
