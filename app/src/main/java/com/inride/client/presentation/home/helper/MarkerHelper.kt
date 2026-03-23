package com.inride.client.presentation.home.helper

import android.animation.Animator
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.drawToBitmap
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.inride.client.domain.models.driveNearby.MapUtils.getCarBitmap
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

    /**
     * Creates a map marker bitmap with time text overlaid on the pink pin icon.
     * Uses Compose rendering instead of XML layout inflation.
     */
    fun createStoreMarker(time: String?, context: Context): Bitmap {
        val composeView = ComposeView(context).apply {
            setContent {
                StoreMarkerContent(time = time ?: "")
            }
        }

        composeView.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        composeView.layout(0, 0, composeView.measuredWidth, composeView.measuredHeight)

        val bitmap = Bitmap.createBitmap(
            composeView.measuredWidth,
            composeView.measuredHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        composeView.draw(canvas)
        return bitmap
    }

    /** Backward-compatible overload that accepts LayoutInflater (delegates to Context version). */
    fun createStoreMarker(time: String?, layoutInflater: LayoutInflater): Bitmap {
        return createStoreMarker(time, layoutInflater.context)
    }

    fun addSourceSetOnMapMarker(map: GoogleMap, latLng: LatLng, mContext: Context): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .icon(ArriveHelper().bitmapDescriptorFromVector(mContext, R.drawable.ic_setmap_source))

        return map.addMarker(markerOptions)
    }

    fun addCurrentLocationMarker(map: GoogleMap, latLng: LatLng, mContext: Context): Marker? {
        Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latLng.latitude.toString() + "")
        Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, latLng.longitude.toString() + "")


        val markerOptions = MarkerOptions().position(latLng)
            .title(mContext.getString(R.string.current_location))
            .snippet("Current")
            .icon(ArriveHelper().bitmapDescriptorFromVector(mContext, R.drawable.current_location_pin))
        return map.addMarker(markerOptions)
    }

    fun clearCustomerMarkers(markersCustomers: ArrayList<Marker>) {
        for (marker in markersCustomers) {
            marker.remove()
        }
        markersCustomers.clear()
    }

    fun addCustomerMarker(
        type: String?,
        marker: Marker?,
        markersCustomers: ArrayList<Marker>
    ) {
        Log.e("MarkerAdd", "ADD---" + type)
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
        val var10000 = BitmapDescriptorFactory.fromBitmap(getCarBitmap(contextToUse))
        Intrinsics.checkNotNullExpressionValue(
            var10000,
            "BitmapDescriptorFactory.…Utils.getCarBitmap(this))"
        )
        val bitmapDescriptor = var10000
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
        tvLogs: TextView?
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
                    // Remove old marker if exists before creating new one
                    driver.marker?.remove()
                    driver.marker = MarkerHelper().addCarMarkerAndGet(
                        LatLng(driver.latitude ?: 0.0, driver.longitude ?: 0.0), mMap, mContext
                    )

                    ZoomIcon.setIconAsPerZoomLevelCategory(
                        "6", mContext, zoomLevel, driver, pastLatLngRide, newLatLngRide
                    )
                    // Fade in marker
                    ObjectAnimator.ofFloat(driver.marker, "alpha", 0f, 1f)
                        .setDuration(500).start()
                } else {
                    // Fade out non-matching marker
                    val markerToRemove = driver.marker
                    if (markerToRemove != null) {
                        driver.marker = null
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
            }
        } else {
            // No selected region — show all drivers
            for (i in mDriverList.indices) {
                val driver = mDriverList[i] ?: continue
                
                // Add removal to prevent orphaned duplicate car markers
                driver.marker?.remove()
                
                driver.marker = MarkerHelper().addCarMarkerAndGet(
                    LatLng(driver.latitude ?: 0.0, driver.longitude ?: 0.0), mMap, mContext
                )

                ZoomIcon.setIconAsPerZoomLevelCategory(
                    "7", mContext, zoomLevel, driver, null, null
                )
                val pastLatLng = LatLng(driver.latitude ?: 0.0, driver.longitude ?: 0.0)

                for (j in mDriverList.indices) {
                    val otherDriver = mDriverList[j] ?: continue
                    if (driver.driverId == otherDriver.driverId) {
                        val newLatLng = LatLng(otherDriver.latitude ?: 0.0, otherDriver.longitude ?: 0.0)
                        val currentMarker = driver.marker
                        if (currentMarker != null) {
                            AnnimationHelper().updateBusLocation(
                                "2", pastLatLng, newLatLng, currentMarker, tvLogs
                            )
                        }
                    }
                }
            }
        }
    }

    fun changeTimeInMarkerRegion(
        type: String,
        regions: MutableList<Region?>?,
        pos: Int,
        sourceLatitude: Double,
        sourceLongitude: Double,
        destinationLatitude: Double,
        destinationLongitude: Double,
        isScheduleON: Boolean,
        mMap: GoogleMap?,
        mContext: Context,
        markersCustomers: ArrayList<Marker>,
        layoutInflater: LayoutInflater
    ) {
         val currentLocationz = LatLng(sourceLatitude, sourceLongitude)
        val destLoc = LatLng(destinationLatitude, destinationLongitude)
        var timeToReachCustomer = 0
        var timeToReachDestination = 0
        if (regions != null && regions.size > 0) {
            for (i in regions.indices) {
                if (i == pos) {
                    timeToReachCustomer = regions.get(i)?.nearestDriverEta ?: 0
                    timeToReachDestination = regions.get(i)?.rideTime ?: 0
                    break
                }
            }
            clearCustomerMarkers(markersCustomers)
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
                }
            } else {
                // new Marker aman
                MarkerHelper().addCustomerMarker(
                    "5",
                    AddCustomerHelper().addCustomerSchedulePointA(
                        mMap!!, currentLocationz, "" + timeToReachCustomer,
                        layoutInflater = layoutInflater
                    ), markersCustomers
                )
                val currentTimeNow = Calendar.getInstance()
                println("Current time now : " + currentTimeNow.getTime())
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
            }

            //setMarkerBounce(markersCustomers.get(0));
        } else {
            MarkerHelper().addCustomerMarker(
                "7",
                AddCustomerHelper().addCustomerPointA(
                    mMap!!,
                    currentLocationz,
                    "NA",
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
                    "NA",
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

/**
 * Compose equivalent of R.layout.store_marker_layout:
 * Pink pin icon (marker_newpink) with ETA time and "min" text overlaid on the dark circle.
 */
@Composable
private fun StoreMarkerContent(time: String) {
    val poppinsRegular = FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal)
    )

    // marker_newpink is 49x82dp
    Box(
        modifier = Modifier.size(49.dp, 82.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Image(
            painter = painterResource(id = R.drawable.marker_newpink),
            contentDescription = null,
            modifier = Modifier.size(49.dp, 82.dp)
        )

        // Time text centered in the dark circle at the top of the pin
        Text(
            text = time.take(2),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 3.dp)
        )

        // "min" label below the time
        Text(
            text = " min",
            color = Color.White,
            fontSize = 10.sp,
            fontFamily = poppinsRegular,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 20.dp)
        )
    }
}