package com.inride.client.presentation.home.helper

import android.animation.Animator
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import com.inride.client.core.util.AppLogger
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.inride.client.domain.models.driveNearby.MapUtils.getCarBitmap
import com.inride.client.domain.models.driveNearby.MapUtils.getCarDescriptor
import com.inride.client.domain.models.regionfare.Driver
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.R
import com.inride.client.presentation.adapters.VehiclesRegionAdapterHelper
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.ZoomIcon
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.jvm.internal.Intrinsics

class MarkerHelper {
    private val logger = AppLogger.create<MarkerHelper>()

    companion object {
        /** 
         * Scale factor for source/destination/no-driver markers.
         * INCREASE this value (e.g., 1.0f, 1.5f) to make the markers larger,
         * or DECREASE (e.g., 0.5f, 0.25f) to make them smaller.
         */
        const val MARKER_SCALE = 0.25f
        
        /** Scale factor specifically for Pickup/Drop markers */
        const val PICKUP_DROP_MARKER_SCALE = 0.55f
        
        /** Scale factor specifically for No-driver / Busy markers */
        const val NO_DRIVER_MARKER_SCALE = 0.55f
        
        /** Scale factor for ETA timer markers */
        const val TIMER_MARKER_SCALE = 0.60f
        /** Scale factor for arrived/schedule text markers (slightly larger for readability) */
        const val MARKER_SCALE_ARRIVED = 0.9f

        // Cache ETA marker bitmaps by time string — values like "5", "8", "12" repeat
        // on every 3-second watcher tick and every vehicle selection change.
        private val storeMarkerCache = HashMap<String, Bitmap>()

        /** Call from HomeActivity.onDestroy() to free cached bitmaps. */
        fun clearCaches() {
            storeMarkerCache.clear()
            ArriveHelper.clearCaches()
        }
    }

    fun createStoreMarker(time: String?, layoutInflater: LayoutInflater): Bitmap {
        val cacheKey = time.orEmpty()
        storeMarkerCache[cacheKey]?.let { return it }
        val markerLayout = layoutInflater.inflate(R.layout.store_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        val markerRating = markerLayout.findViewById<View?>(R.id.marker_text) as TextView
        val markerMin = markerLayout.findViewById<TextView>(R.id.timemin)
        val isValidEta = time != null && time != "NA" && time != "" && (time.toIntOrNull() ?: -1) >= 0
        
        if (isValidEta) {
            logger.d("eta_marker_updated: value=$time")
            markerRating.text = if (time == "0") "..." else time
            markerRating.visibility = View.VISIBLE
            markerMin.visibility = if (time == "0") View.GONE else View.VISIBLE
        } else {
            if (time == null || time == "NA") {
                logger.d("eta_marker_loading")
            } else {
                logger.d("eta_invalid_value_received: value=$time")
            }
            logger.d("eta_marker_empty_state")
            markerRating.text = ""
            markerRating.visibility = View.GONE
            markerMin.visibility = View.GONE
        }

        // Increase text sizes for better readability after MARKER_SCALE is applied
        markerRating.textSize = 24f  // was 15dp in XML
        markerMin.textSize = 16f     // was 10dp in XML
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            markerMin.typeface = android.graphics.Typeface.create(markerMin.typeface, 500, false)
        } else {
            markerMin.setTypeface(markerMin.typeface, android.graphics.Typeface.BOLD)
        }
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
        // Scale down the marker
        val scaledWidth = (bitmap.width * TIMER_MARKER_SCALE).toInt()
        val scaledHeight = (bitmap.height * TIMER_MARKER_SCALE).toInt()
        val result = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)
        storeMarkerCache[cacheKey] = result
        return result
    }

    fun addSourceSetOnMapMarker(map: GoogleMap, latLng: LatLng, mContext: Context): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .icon(ArriveHelper().bitmapDescriptorFromVector(mContext, R.drawable.ic_setmap_source))

        return map.addMarker(markerOptions)
    }

    fun addCurrentLocationMarker(map: GoogleMap, latLng: LatLng, mContext: Context, panel: String = "UNKNOWN"): Marker? {
        Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latLng.latitude.toString() + "")
        Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, latLng.longitude.toString() + "")


        val markerOptions = MarkerOptions().position(latLng)
            .title(mContext.getString(R.string.current_location))
            .snippet("Current")
            .icon(ArriveHelper().bitmapDescriptorFromVector(mContext, R.drawable.current_location_pin))
        val marker = map.addMarker(markerOptions)
        android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=current_location method=addCurrentLocationMarker panel=$panel lat=${latLng.latitude} lng=${latLng.longitude} marker=${marker?.hashCode()}")
        return marker
    }

    fun clearCustomerMarkers(markersCustomers: ArrayList<Marker>, panel: String = "UNKNOWN") {
        for (marker in markersCustomers) {
            android.util.Log.d("MAP_MARKER_TRACE", "REMOVE markerType=customer method=clearCustomerMarkers panel=$panel marker=${marker?.hashCode()}")
            marker?.remove()
        }
        markersCustomers.clear()
    }

    fun addCustomerMarker(
        type: String?,
        marker: Marker?,
        markersCustomers: ArrayList<Marker>,
        panel: String = "UNKNOWN"
    ) {
        android.util.Log.d("MAP_MARKER_TRACE", "TRACK markerType=customer type=$type method=addCustomerMarker panel=$panel marker=${marker?.hashCode()}")
        markersCustomers.add(marker!!)
    }
      fun clearCurrentLocationMarker(markersCurrentLocation: ArrayList<Marker>) {
        for (marker in markersCurrentLocation) {
            marker.remove()
        }
        markersCurrentLocation.clear()
    }

//    fun addSetOnMapMarker(latLng: LatLng): Marker? {
//        val poolMarkerOptionStart = MarkerOptions()
//        poolMarkerOptionStart.title("Pickup location")
//        poolMarkerOptionStart.position(latLng)
//        poolMarkerOptionStart.zIndex(2.0f)
//        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker_marker))
//
//        return mMap!!.addMarker(poolMarkerOptionStart)
//    }

      fun addCarMarkerAndGet(latLng: LatLng, mMap: GoogleMap?, mContext: Context? = null): Marker? {
        val contextToUse = mContext ?: (this as? Context) ?: throw IllegalStateException("addCarMarkerAndGet requires a Context")
        // FIX 5: Use cached BitmapDescriptor — avoids decoding + scaling the car bitmap
        // on every driver marker add/update (was called per-driver on every 3s watcher tick).
        val bitmapDescriptor = getCarDescriptor(contextToUse)
        val var3 = mMap
        if (var3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("googleMap")
        }

        return var3!!.addMarker(
            (MarkerOptions()).position(latLng).flat(true).icon(bitmapDescriptor)
        )
    }

    private fun showMarker(v: View, duration: Int) {
        v.animate().alpha(1f).duration = duration.toLong()
    }


    /**
     * Legacy overload — delegates to the new method by extracting selectedRegion from adapter.
     */
    fun updateDriverMarker(
        mMap: GoogleMap?,
        vehiclesRegionAdapter: VehiclesRegionAdapterHelper?,
        mDriverList: ArrayList<Driver?>?,
        mContext: Context,
        pastLatLngRide: LatLng?,
        newLatLngRide: LatLng?,
        tvLogs: TextView?
    ) {
        val selectedRegion = vehiclesRegionAdapter?.selectedRegion
        updateDriverMarkerForRegion(
            mMap, selectedRegion, mDriverList, mContext, pastLatLngRide, newLatLngRide, tvLogs
        )
    }

    /**
     * Updates driver markers on the map based on the selected region.
     * - If selectedRegion is busy (isBusy=true), hides all driver markers.
     * - If selectedRegion is set, only shows drivers matching its vehicleType.
     * - If selectedRegion is null, shows all drivers.
     */
    fun updateDriverMarkerForRegion(
        mMap: GoogleMap?,
        selectedRegion: Region?,
        mDriverList: ArrayList<Driver?>?,
        mContext: Context,
        pastLatLngRide: LatLng?,
        newLatLngRide: LatLng?,
        tvLogs: TextView?,
        panel: String = "UNKNOWN"
    ) {
        if (mMap == null || mDriverList == null) return

        val zoomLevel = mMap.cameraPosition.zoom.toInt()

        // If the selected region is busy, hide all driver markers
        if (selectedRegion != null && selectedRegion.busy) {
            for (i in mDriverList.indices) {
                val driver = mDriverList[i] ?: continue
                val markerToRemove = driver.marker // Capture reference now, safe from list repopulation
                if (markerToRemove != null) {
                    driver.marker = null // Clear immediately so next cycle won't reference it
                    val animator = ObjectAnimator.ofFloat(markerToRemove, "alpha", 1f, 0f)
                    animator.addListener(object : Animator.AnimatorListener {
                        override fun onAnimationEnd(animator: Animator) {
                            markerToRemove.remove()
                        }
                        override fun onAnimationStart(animator: Animator) {}
                        override fun onAnimationCancel(animator: Animator) {}
                        override fun onAnimationRepeat(animator: Animator) {}
                    })
                    animator.setDuration(500).start()
                }
            }
            return
        }

        if (selectedRegion != null && selectedRegion.regionName != null && mDriverList.isNotEmpty()) {
            for (i in mDriverList.indices) {
                val driver = mDriverList[i] ?: continue
                if (selectedRegion.vehicleType == driver.vehicleType) {
                    val lat = driver.latitude ?: 0.0
                    val lng = driver.longitude ?: 0.0
                    val pos = LatLng(lat, lng)

                    // Reuse marker if exists, otherwise create
                    if (driver.marker == null) {
                        driver.marker = MarkerHelper().addCarMarkerAndGet(pos, mMap, mContext)
                        android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=driver method=updateDriverMarkerForRegion panel=$panel lat=${pos.latitude} lng=${pos.longitude} marker=${driver.marker?.hashCode()}")
                    } else {
                        driver.marker?.position = pos
                    }

                    ZoomIcon.setIconAsPerZoomLevelCategory(
                        "6", mContext, zoomLevel, driver, pastLatLngRide, newLatLngRide
                    )
                    // Fade in marker if it was hidden or just created
                    if (driver.marker?.alpha ?: 0f < 1f) {
                        ObjectAnimator.ofFloat(driver.marker, "alpha", driver.marker?.alpha ?: 0f, 1f)
                            .setDuration(500).start()
                    }
                } else {
                    // Fade out non-matching marker
                    val markerToRemove = driver.marker
                    if (markerToRemove != null && markerToRemove.alpha > 0f) {
                        val animator = ObjectAnimator.ofFloat(markerToRemove, "alpha", markerToRemove.alpha, 0f)
                        animator.addListener(object : Animator.AnimatorListener {
                            override fun onAnimationEnd(animator: Animator) {
                                markerToRemove.remove()
                                driver.marker = null
                            }
                            override fun onAnimationStart(animator: Animator) {}
                            override fun onAnimationCancel(animator: Animator) {}
                            override fun onAnimationRepeat(animator: Animator) {}
                        })
                        animator.setDuration(500).start()
                    }
                }
            }
        } else {
            // No selected region — show all drivers
            for (i in mDriverList.indices) {
                val driver = mDriverList[i] ?: continue
                val lat = driver.latitude ?: 0.0
                val lng = driver.longitude ?: 0.0
                val pos = LatLng(lat, lng)

                if (driver.marker == null) {
                    driver.marker = MarkerHelper().addCarMarkerAndGet(pos, mMap, mContext)
                    android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=driver_all method=updateDriverMarkerForRegion panel=$panel lat=${pos.latitude} lng=${pos.longitude} marker=${driver.marker?.hashCode()}")
                } else {
                    driver.marker?.position = pos
                }

                ZoomIcon.setIconAsPerZoomLevelCategory(
                    "7", mContext, zoomLevel, driver, null, null
                )

                val currentMarker = driver.marker
                if (currentMarker != null) {
                    AnnimationHelper().updateBusLocation(
                        "2", currentMarker.position, pos, currentMarker, tvLogs
                    )
                }
            }
        }
    }

    @JvmOverloads
    fun changeTimeInMarkerRegion(
        type: String,
        regions: MutableList<Region?>?,
        pos: Int,
        sourceLatitude: Double,
        sourceLongitude: Double,
        destinationLatitude: Double,
        destinationLongitude: Double,
        isScheduleON: Boolean,
        scheduleDateTime: String = "",
        mMap: GoogleMap?,
        mContext: Context,
        markersCustomers: ArrayList<Marker>,
        layoutInflater: LayoutInflater,
        panel: String = "UNKNOWN",
        source: String = "GET_REGION_FARE/ETA_API/SOCKET"
    ) {
        logger.d("changeTimeInMarkerRegion called - type=$type, pos=$pos, srcLat=$sourceLatitude, srcLng=$sourceLongitude, destLat=$destinationLatitude, destLng=$destinationLongitude, isSchedule=$isScheduleON, mapNull=${mMap == null}, regionsSize=${regions?.size}")
         val currentLocationz = LatLng(sourceLatitude, sourceLongitude)
        val destLoc = LatLng(destinationLatitude, destinationLongitude)
        var timeToReachCustomer = 0
        var timeToReachDestination = 0
        if (regions != null && regions.isNotEmpty()) {
            for (i in regions.indices) {
                if (i == pos) {
                    timeToReachCustomer = regions[i]?.nearestDriverEta ?: 0
                    (regions.get(i)?.rideTime ?: 0).also { timeToReachDestination = it }
                    break
                }
            }
            clearCustomerMarkers(markersCustomers, "CHANGE_TIME_$panel")
            if (!isScheduleON) {
                if (regions[pos]?.busy == true) {
                    MarkerHelper().addCustomerMarker(
                        "1",
                        AddCustomerHelper().addCustomerPointNoneA(
                            mMap!!,
                            currentLocationz,
                            mContext
                        ),
                        markersCustomers
                    )
                    MarkerHelper().addCustomerMarker(
                        "2",
                        AddCustomerHelper().addCustomerPointNoneB(mMap, destLoc, mContext),
                        markersCustomers
                    )
                    logger.d("Added busy markers (no-driver) at src=$currentLocationz, dest=$destLoc, markersCount=${markersCustomers.size}")
                } else {
                    MarkerHelper().addCustomerMarker(
                        "3",
                        AddCustomerHelper().addCustomerPointA(
                            mMap!!,
                            currentLocationz,
                            "" + timeToReachCustomer,
                            layoutInflater
                        ), markersCustomers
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
                    MarkerHelper().addCustomerMarker(
                        "4",
                        AddCustomerHelper().addCustomerPointB(
                            mContext,
                            mMap,
                            destLoc,
                            currentDateandTime,
                            layoutInflater
                        ),
                        markersCustomers
                    )
                    android.util.Log.d(
                        "FIND_DRIVER_MARKER_ETA_UPDATE",
                        "ride_time=$timeToReachDestination\narrival_time=$currentDateandTime\nmarker_time_updated=true\nsource=$source"
                    )
                    logger.d("Added ETA markers at src=$currentLocationz, dest=$destLoc, eta=$timeToReachCustomer, arriveBy=$currentDateandTime, markersCount=${markersCustomers.size}")
                }
            } else {
                // Schedule ride marker logic:
                // Marker style follows real driver availability (from driver_lookup socket state),
                // NOT the ride type. Schedule API eta=0 does not mean "no drivers available."
                val isVehicleAvailable = regions[pos]?.busy != true
                android.util.Log.d("SCHEDULE_MARKER_STATE", "selected_vehicle_available: isAvailable=$isVehicleAvailable, regionBusy=${regions[pos]?.busy}, pos=$pos")

                if (isVehicleAvailable) {
                    // Drivers are available — show schedule date/time marker (available style)
                    android.util.Log.d("SCHEDULE_MARKER_STATE", "schedule_available_marker_applied: showing schedule marker with dateTime=$scheduleDateTime")
                    MarkerHelper().addCustomerMarker(
                        "5",
                        AddCustomerHelper().addCustomerSchedulePointA(
                            mMap!!, currentLocationz, scheduleDateTime,
                            layoutInflater = layoutInflater
                        ), markersCustomers
                    )
                    val currentTimeNow = Calendar.getInstance()
                    currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer + timeToReachDestination))
                    val tenMinsFromNow = currentTimeNow.getTime()
                    val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
                    val currentDateandTime = sdf.format(tenMinsFromNow)
                    MarkerHelper().addCustomerMarker(
                        "6",
                        AddCustomerHelper().addCustomerPointB(
                            mContext,
                            mMap,
                            destLoc,
                            currentDateandTime,
                            layoutInflater
                        ),
                        markersCustomers
                    )
                    android.util.Log.d(
                        "FIND_DRIVER_MARKER_ETA_UPDATE",
                        "ride_time=$timeToReachDestination\narrival_time=$currentDateandTime\nmarker_time_updated=true\nsource=$source"
                    )
                } else {
                    // No drivers available — busy marker applies even for schedule mode
                    android.util.Log.d("SCHEDULE_MARKER_STATE", "schedule_busy_marker_applied_no_vehicle: no drivers available, showing busy markers")
                    MarkerHelper().addCustomerMarker(
                        "5b",
                        AddCustomerHelper().addCustomerPointNoneA(mMap!!, currentLocationz, mContext),
                        markersCustomers
                    )
                    MarkerHelper().addCustomerMarker(
                        "6b",
                        AddCustomerHelper().addCustomerPointNoneB(mMap, destLoc, mContext),
                        markersCustomers
                    )
                }
            }

            //setMarkerBounce(markersCustomers.get(0));
        } else {
            MarkerHelper().addCustomerMarker(
                "7",
                AddCustomerHelper().addCustomerPointA(
                    mMap!!,
                    currentLocationz,
                    "",
                    layoutInflater
                ),
                markersCustomers
            )
            MarkerHelper().addCustomerMarker(
                "8",
                AddCustomerHelper().addCustomerPointB(
                    mContext,
                    mMap,
                    destLoc,
                    "",
                    layoutInflater
                ),
                markersCustomers
            )
        }
    }



    fun changeMarkerRegion(regions: MutableList<Region?>, pos: Int) {
//        LatLng(sourceLatitude, sourceLongitude)
//        LatLng(destinationLatitude, destinationLongitude)
//        var timeToReachCustomer = 0
//        var timeToReachDestination = 0
//        for (i in regions.indices) {
//            if (i == pos) {
//                timeToReachCustomer = regions.get(i)!!.nearestDriverEta
//                timeToReachDestination = regions.get(i)!!.rideTime
//                break
//            }
//        }
//        clearCustomerMarkers()
    }

}
